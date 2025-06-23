package authorization;

import helpers.UserLoader;
import models.user.User;
import org.slf4j.Logger;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

import static config.ConfigHelper.getAuthorizationURL;
import static config.ConfigHelper.getClientSecret;
import static helpers.UserLoader.getUserLogin;
import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.URLENC;
import static java.util.Objects.requireNonNull;
import static org.slf4j.LoggerFactory.getLogger;

public class TokenProvider {

    private static final Map<Integer, String> tokenCache = new HashMap<>();
    private static final Logger logger = getLogger(TokenProvider.class);
    private static final String CLIENT_ID = "app-cdp";
    private static final String REALM = "smart";
    private static final String TOKEN_ENDPOINT = "/iam/auth/realms/" + REALM + "/protocol/openid-connect/token";

    public static String getBearerTokenForUser(int userId) {
        if (!tokenCache.containsKey(userId)) {
            tokenCache.put(userId, loadTokenForUser(userId));
        } else {
            logger.info("Возвращение существующего токена для пользователя с ID {}", userId);
        }
        return "Bearer " + tokenCache.get(userId);
    }

    private static String loadTokenForUser(int userId) {
        logger.info("Загрузка тестового пользователя с ID {}", userId);

        User user = User.loadUser(userId)
                .orElseThrow(() -> {
                    logger.error("Тестовый пользователь с ID {} не найден", userId);
                    return new AuthorizationException("User не определен", null, "User не определен");
                });

        String data = buildAuthorizationData(user);
        logger.debug("Данные авторизации сформированы");

        String response = performAuthorizationRequest(data);
        logger.info("Запрос авторизации выполнен");

        return response;
    }

    private static String buildAuthorizationData(User user) {
        String clientSecret = getClientSecret();
        requireNonNull(clientSecret, "Отсутствует client secret");
        requireNonNull(user.login(), "Отсутствует логин пользователя");
        requireNonNull(user.password(), "Отсутствует пароль пользователя");

        return "grant_type=password" +
                "&username=" + user.login() +
                "&password=" + user.password() +
                "&client_id=" + CLIENT_ID +
                "&client_secret=" + getClientSecret();
    }

    private static String performAuthorizationRequest(String data) {
        try {
            URI authorizationUri = new URI(getAuthorizationURL() + TOKEN_ENDPOINT);

            String accessToken = given()
                    .contentType(URLENC)
                    .body(data)
                    .when()
                    .post(authorizationUri)
                    .then()
                    .statusCode(200)
                    .extract()
                    .path("access_token");

            System.out.println("Access Token: " + accessToken);
            return accessToken;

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

