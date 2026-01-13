package authorization;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.restassured.http.ContentType;
import models.auth.TokenState;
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

public class CdpV2TokenProviderbukk {

    private static final Logger logger = getLogger(CdpV2TokenProviderbukk.class);

    private static final Map<Integer, CdpV2TokenProviderbukk.TokenState> tokenCache = new ConcurrentHashMap<>();
    private static final Map<Integer, Object> userLocks = new ConcurrentHashMap<>();
    private static final String CLIENT_ID = getClientId();
    private static final String REALM = getRealm();
    private static final String TOKEN_ENDPOINT =
            "/auth/realms/" + REALM + "/protocol/openid-connect/token";

    /**
     * Запас, чтобы не поймать протухание ровно на границе
     */
    private static final long SKEW_MS = 20_000;

    public static String getTokenForUserCdpV2(int userId) {
        long now = System.currentTimeMillis();
        TokenState state = tokenCache.get(userId);

        if (state != null && state.isAccessValid(now)) {
            return "Bearer " + state.accessToken;
        }

        Object lock = userLocks.computeIfAbsent(userId, k -> new Object());
        synchronized (lock) {
            now = System.currentTimeMillis();
            state = tokenCache.get(userId);

            if (state != null && state.isAccessValid(now)) {
                return "Bearer " + state.accessToken;
            }

            if (state != null && state.isRefreshValid(now)) {
                try {
                    logger.info("userId={} access истёк -> refresh", userId);
                    CdpV2TokenProviderbukk.TokenResponse refreshed = refresh(state.refreshToken);
                    CdpV2TokenProviderbukk.TokenState newState = CdpV2TokenProviderbukk.TokenState.from(refreshed, now);
                    tokenCache.put(userId, newState);
                    return "Bearer " + newState.accessToken;
                } catch (Exception e) {
                    logger.warn("userId={} refresh не удался -> login заново. Причина: {}",
                            userId, e.toString());
                }
            }

            logger.info("userId={} токена нет/refresh истёк -> login", userId);
            CdpV2TokenProviderbukk.TokenResponse fresh = login(userId);
            CdpV2TokenProviderbukk.TokenState newState = CdpV2TokenProviderbukk.TokenState.from(fresh, now);
            tokenCache.put(userId, newState);
            return "Bearer " + newState.accessToken;
        }
    }

    public static void invalidateAccess(int userId) {
        tokenCache.computeIfPresent(userId, (id, st) -> {
            st.accessToken = null;
            st.accessExpMs = 0;
            return st;
        });
    }

    private static CdpV2TokenProviderbukk.TokenResponse login(int userId) {
        Optional<LoadUserFromCdpV2> optionalUser = LoadUserFromCdpV2.loadUserCdpV2(userId);
        if (optionalUser.isEmpty()) {
            logger.error("Тестовый пользователь с ID {} не найден", userId);
            throw new CdpV2TokenProviderbukk.AuthorizationException("User не определен", null, "User не определен");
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

    // -------------------- Refresh grant --------------------

    private static CdpV2TokenProviderbukk.TokenResponse refresh(String refreshToken) {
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

    // -------------------- Common token request --------------------

    private static CdpV2TokenProviderbukk.TokenResponse performTokenRequest(String data, String flow) {
        try {
            URI authorizationUri = new URI(getWebUrlCdpV2() + TOKEN_ENDPOINT);

            return given()
                    .contentType(ContentType.URLENC)
                    .body(data)
                    .when()
                    .post(authorizationUri)
                    .then()
                    .log().ifValidationFails()
                    .statusCode(200)
                    .extract()
                    .as(CdpV2TokenProviderbukk.TokenResponse.class);

        } catch (Exception e) {
            logger.error("Ошибка при выполнении запроса токена ({})", flow, e);
            throw new CdpV2TokenProviderbukk.AuthorizationException("Ошибка при выполнении запроса токена", e,
                    "Не удалось получить токены (" + flow + ")");
        }
    }
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TokenResponse {
        public String access_token;
        public long expires_in;               // 300
        public String refresh_token;
        public long refresh_expires_in;       // 1800
        public String token_type;
        public String scope;
    }

    /** То, что лежит в кеше */
    private static class TokenState {
        volatile String accessToken;
        volatile long accessExpMs;
        volatile String refreshToken;
        volatile long refreshExpMs;

        static CdpV2TokenProviderbukk.TokenState from(CdpV2TokenProviderbukk.TokenResponse tr, long nowMs) {
            CdpV2TokenProviderbukk.TokenState st = new CdpV2TokenProviderbukk.TokenState();
            st.accessToken = tr.access_token;
            st.accessExpMs = nowMs + tr.expires_in * 1000L;
            st.refreshToken = tr.refresh_token;
            st.refreshExpMs = nowMs + tr.refresh_expires_in * 1000L;
            return st;
        }

        boolean isAccessValid(long nowMs) {
            return accessToken != null && nowMs < (accessExpMs - SKEW_MS);
        }

        boolean isRefreshValid(long nowMs) {
            return refreshToken != null && nowMs < (refreshExpMs - SKEW_MS);
        }
    }

    public static class AuthorizationException extends RuntimeException {
        public AuthorizationException(String message, Throwable cause, String additionalInfo) {
            super(message + ": " + additionalInfo, cause);
        }
    }
}

