package authorization;

import models.user.LoadTestUserFromCdpV2;
import models.user.LoadUserFromCdpV2;
import org.slf4j.Logger;

import java.net.URI;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static config.ConfigHelper.*;
import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.URLENC;
import static java.util.Objects.requireNonNull;
import static org.slf4j.LoggerFactory.getLogger;

public class CdpV2TokenProvider {

    private static final Map<Integer,String> tokenCache = new ConcurrentHashMap<>();
    private static final Logger logger = getLogger(CdpV2TokenProvider.class);
    private static final String CLIENT_ID = getClientId();
    private static final String REALM = getRealm();
    private static final String TOKEN_ENDPOINT = "/auth/realms/" + REALM + "/protocol/openid-connect/token";

    public static String getTokenForUserCdpV2(int userId) {
        return "Bearer " + tokenCache.computeIfAbsent(userId, id -> {
            logger.info("Токен для пользователя с ID {} не найден в кеше, загружаем", id);
            return loadTokenForUser(id);
        });
    }

    public static String getTokenForUserCdpV2_1(int userId) {
        String token = loadTokenForUser_CDPv2(userId);
        return "Bearer " + token;
    }

    public static String loadTokenForUser_CDPv2 (int userId){
        logger.info("Загрузка пользователя с ID {}", userId);
        Optional<LoadUserFromCdpV2> optionalUser = LoadTestUserFromCdpV2.loadUserCdpV2(userId);
        /*if (optionalUser.isEmpty()) {
            logger.error("Тестовый пользователь с ID {} не найден", userId);
            throw new AuthorizationException("User не определен", null, "User не определен");
        }*/
        LoadUserFromCdpV2 user = optionalUser.get();

        String data = buildAuthorizationData(user);
        logger.debug("Данные авторизации сформированы");

        String response = performAuthorizationRequest(data);
        logger.info("Запрос авторизации выполнен");

        return response;
    }

    private static String loadTokenForUser(int userId) {
        logger.info("Загрузка пользователя с ID {}", userId);

        Optional<LoadUserFromCdpV2> optionalUser = LoadTestUserFromCdpV2.loadUserCdpV2(userId);
        if (optionalUser.isEmpty()) {
            logger.error("Тестовый пользователь с ID {} не найден", userId);
            throw new AuthorizationException("User не определен", null, "User не определен");
        }

        LoadUserFromCdpV2 user = optionalUser.get();

        String data = buildAuthorizationData(user);
        logger.debug("Данные авторизации сформированы");

        String response = performAuthorizationRequest(data);
        logger.info("Запрос авторизации выполнен");

        return response;
    }

    private static String buildAuthorizationData(LoadUserFromCdpV2 user) {
        String clientSecret = getClientSecretCdpV2();
        requireNonNull(clientSecret, "Отсутствует client secret");
        requireNonNull(user.login(), "Отсутствует логин пользователя");
        requireNonNull(user.password(), "Отсутствует пароль пользователя");

        return "grant_type=password" +
                "&username=" + user.login() +
                "&password=" + user.password() +
                "&client_id=" + CLIENT_ID +
                "&client_secret=" + getClientSecretCdpV2();
    }

    private static String performAuthorizationRequest(String data) {
        try {
            URI authorizationUri = new URI(getWebUrlCdpV2() + TOKEN_ENDPOINT);

            return given()
                    .contentType(URLENC)
                    .body(data)
                    .when()
                    .post(authorizationUri)
                    .then()
                    .statusCode(200)
                    .extract()
                    .path("access_token");

        } catch (Exception e) {
            logger.error("Ошибка при выполнении запроса авторизации", e);
            throw new AuthorizationException("Ошибка при выполнении запроса авторизации", e, "Не удалось получить access token");
        }
    }

    public static class AuthorizationException extends RuntimeException {
        public AuthorizationException(String message, Throwable cause, String additionalInfo) {
            super(message + ": " + additionalInfo, cause);
        }
    }
}

