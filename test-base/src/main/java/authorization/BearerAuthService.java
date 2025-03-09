package authorization;

import io.restassured.http.ContentType;
import models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.URISyntaxException;

import static config.ConfigHelper.getAuthorizationUrlEcp;
import static config.ConfigHelper.getClientSecretEcp;
import static io.restassured.RestAssured.given;

public class BearerAuthService {

    private static final Logger logger = LoggerFactory.getLogger(BearerAuthService.class);

    private static final String REALM = "newsmart-stage";
    private static final String TOKEN_ENDPOINT = "/auth/realms/" + REALM + "/protocol/openid-connect/token";
    private static String accessToken;

    public static String getBearerTokenCdp() {
        if (accessToken == null) {
            accessToken = authorization();
        }
        return accessToken;
    }

    private static String authorization() {
        User user = new User(60);
        logger.info("Login: " + user.getLogin());
        logger.info("Password: " + user.getPassword());
        String data = buildAuthorizationData(user);
        return performAuthorizationRequest(data);
    }

    private static String buildAuthorizationData(User user) {
        String clientSecret = getClientSecretEcp();

        // Проверить клиентский секрет
        if (clientSecret == null || clientSecret.isEmpty()) {
            logger.error("Клиентский секрет отсутствует или пуст");
            throw new IllegalStateException("Клиентский секрет отсутствует или пуст");
        }

        // Проверить логин и пароль
        if (user.getLogin() == null || user.getPassword() == null) {
            logger.error("Логин или пароль отсутствуют");
            throw new IllegalStateException("Логин или пароль отсутствуют");
        }


        String CLIENT_ID = "newsmart-client";
        return "grant_type=client_credentials" +
                "&username=" + user.getLogin() +
                "&password=" + user.getPassword() +
                "&client_id=" + CLIENT_ID +
                "&client_secret=" + getClientSecretEcp();
    }

    private static String performAuthorizationRequest(String data) {
        try {
            URI authorizationUri = new URI(getAuthorizationUrlEcp() + TOKEN_ENDPOINT);

            return given()
                    .contentType(ContentType.URLENC)
                    .body(data)
                    .log().all()
                    .when()
                    .post(authorizationUri)
                    .then()
                    .statusCode(200)
                    .extract()
                    .path("access_token");

        } catch (URISyntaxException e) {
            logger.error("Не верный URI для авторизации", e);
            throw new RuntimeException("Не верный URI для авторизации", e);
        } catch (Exception e) {
            logger.error("Ошибка при выполнении запроса авторизации", e); // Логирование
            throw new RuntimeException("Ошибка при выполнении запроса авторизации", e);
        }
    }
}
