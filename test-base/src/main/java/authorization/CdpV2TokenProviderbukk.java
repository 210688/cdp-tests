package authorization;

import io.restassured.http.ContentType;
import models.auth.TokenResponse;
import models.auth.TokenState;
import models.user.LoadUserFromCdpV2;
import org.slf4j.Logger;

import java.net.URI;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static config.ConfigHelper.*;
import static io.restassured.RestAssured.given;
import static java.util.Objects.requireNonNull;
import static org.slf4j.LoggerFactory.getLogger;

/**
 * Провайдер получения токенов для API-автотестов реализованных в рамках Конструктора Форм.
 * Обеспечивает получение и обновление токенов.
 * Автоматически продлевает access-token и реализует повторную авторизацию при истечении срока действия токенов.
 * Реализовам вместе с RestAssured Filter для авторизации HTTP-запросов без участия тестов.
 */
public class CdpV2TokenProviderbukk {

    private static final Logger logger = getLogger(CdpV2TokenProviderbukk.class);

    /** Кеш токенов */
    private static final Map<Integer, TokenState> tokenCache = new ConcurrentHashMap<>();

    /**
     * Лок userId для получения/обновления токенов.
     * Сделан для того, чтобы параллельные тесты не выполняли несколько запросов получения токена одновременно.
     */
    private static final Map<Integer, Object> userLocks = new ConcurrentHashMap<>();

    private static final String CLIENT_ID = getClientId();
    private static final String REALM = getRealm();

    /** endpoint для получения токенов. */
    private static final String TOKEN_ENDPOINT =
            "/auth/realms/" + REALM + "/protocol/openid-connect/token";

    /**
     * Временной буфер при проверке срока действия токена (в миллисекундах).
     *
     * Вычитаем значение из времени до истечения токена, чтобы мы могли считать токен
     * недействительным чуть раньше чем наступит момент его истечения.
     * Таким образом избегаем ошибки авторизации,которые могут быть вызванны:
     * - рассинхронизацией времени между клиентом и сервером;
     * - сетевыми задержками;
     * - задержками обработки запроса на стороне сервера.
     */
    private static final long TOKEN_EXPIRY_BUFFER_MS = 20_000;

    /**
     * Возвращаем актуальный Bearer-токен для указанного пользователя.
     *
     * Алгоритм работы:
     * Если access-token валиден — возвращается access-token.
     * Если access-token истёк, но refresh-token валиден — выполняем refresh.
     * Если refresh-token истёк или refresh не прошел — выполняем повторную авторизацию.
     *
     * Метод сделан потокобезопасным и синхронизируем его с userID.
     *
     * @param userId идентификатор тестового пользователя для получения токенов
     * @return получаем строку вида {"Bearer <access_token>"}
     */
    public static String getTokenForUserCdpV2(int userId) {
        long now = System.currentTimeMillis();
        TokenState state = tokenCache.get(userId);

        if (state != null && state.isAccessValid(now, TOKEN_EXPIRY_BUFFER_MS)) {
            return "Bearer " + state.getAccessToken();
        }

        //Блокируем обновление токена для конкретного пользователя,
        //Избегаем лишних запросов к сервису авторизации если есть параллельные тесты.
        Object lock = userLocks.computeIfAbsent(userId, k -> new Object());
        synchronized (lock) {
            now = System.currentTimeMillis();
            state = tokenCache.get(userId);

            if (state != null && state.isAccessValid(now, TOKEN_EXPIRY_BUFFER_MS)) {
                return "Bearer " + state.getAccessToken();
            }

            // Обновление access по refresh, если refresh ещё жив
            if (state != null && state.isRefreshValid(now, TOKEN_EXPIRY_BUFFER_MS)) {
                try {
                    logger.info("userId={} access-token истёк → выполняем refresh", userId);
                    TokenResponse refreshed = refresh(state.getRefreshToken());
                    TokenState newState = TokenState.from(refreshed, now);
                    tokenCache.put(userId, newState);
                    return "Bearer " + newState.getAccessToken();
                } catch (Exception e) {
                    logger.warn("userId={} refresh не удался → выполняем login заново. Причина: {}",
                            userId, e.toString());
                }
            }

            // Если refresh невозможен по какой-то причине — логин заново
            logger.info("userId={} токен отсутствует/refresh истёк → выполняем login", userId);
            TokenResponse fresh = login(userId);
            TokenState newState = TokenState.from(fresh, now);
            tokenCache.put(userId, newState);
            return "Bearer " + newState.getAccessToken();
        }
    }

    /**
     * Сбрасывание access-token для пользователя.
     * Используем если в ответе получили 401.
     * Refresh-token сохраняем, для того что-бы выполнить обновление access-token.
     * @param userId идентификатор пользователя
     */
    public static void invalidateAccess(int userId) {
        tokenCache.computeIfPresent(userId, (id, st) -> st.invalidateAccess());
    }

    /**
     * Получаем access-token и refresh-token по логину и паролю
     * @param userId идентификатор тестового пользователя
     * @return ответ token endpoint с access и refresh токенами
     */
    private static TokenResponse login(int userId) {
        Optional<LoadUserFromCdpV2> optionalUser = LoadUserFromCdpV2.loadUserCdpV2(userId);
        if (optionalUser.isEmpty()) {
            logger.error("Тестовый пользователь с ID {} не найден", userId);
            throw new AuthorizationException("User не определен", null, "User не определен");
        }

        LoadUserFromCdpV2 user = optionalUser.get();

        String clientSecret = getClientSecretCdpV2();
        requireNonNull(clientSecret, "Отсутствует client secret");
        requireNonNull(user.login(), "Отсутствует логин пользователя");
        requireNonNull(user.password(), "Отсутствует пароль пользователя");

        String data =
                "grant_type=password" +
                        "&username=" + user.login() +
                        "&password=" + user.password() +
                        "&client_id=" + CLIENT_ID +
                        "&client_secret=" + clientSecret;

        return performTokenRequest(data, "password");
    }

    /**
     * Выполняем обновление access-token по refresh-token
     * @param refreshToken refresh-token
     * @return ответ token endpoint с обновлёнными токенами
     */
    private static TokenResponse refresh(String refreshToken) {
        String clientSecret = getClientSecretCdpV2();
        requireNonNull(clientSecret, "Отсутствует client secret");
        requireNonNull(refreshToken, "Отсутствует refresh token");

        String data =
                "grant_type=refresh_token" +
                        "&refresh_token=" + refreshToken +
                        "&client_id=" + CLIENT_ID +
                        "&client_secret=" + clientSecret;

        return performTokenRequest(data, "refresh");
    }

    /**
     * Выполняем запрос к token endpoint.
     * Используем для password-grant, так и для refresh-grant.
     * @param data тело запроса в формате application/x-www-form-urlencoded
     * @param flow тип OAuth-сценария (password / refresh)
     * @return распарсенный ответ token endpoint
     */
    private static TokenResponse performTokenRequest(String data, String flow) {
        try {
            URI authorizationUri = new URI(getWebUrlCdpV2() + TOKEN_ENDPOINT);

            return given()
                    .contentType(ContentType.URLENC)
                    .body(data)
                    .when()
                    .post(authorizationUri)
                    .then()
                    .statusCode(200)
                    .extract()
                    .as(TokenResponse.class);

        } catch (Exception e) {
            logger.error("Ошибка при выполнении запроса токена ({})", flow, e);
            throw new AuthorizationException(
                    "Ошибка при выполнении запроса токена", e,
                    "Не удалось получить токены (" + flow + ")"
            );
        }
    }

    /**
     * Исключение, выбрасываем при ошибках авторизации или неможем получить токены.
     */
    public static class AuthorizationException extends RuntimeException {
        public AuthorizationException(String message, Throwable cause, String additionalInfo) {
            super(message + ": " + additionalInfo, cause);
        }
    }
}
