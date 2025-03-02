package authorization;

import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static authorization.BearerAuthService.getAccessToken;
import static config.ConfigHelper.getAuthorizationUrlEcp;
import static config.ConfigHelper.getWebUrl;
import static filter.LogFilter.filters;
import static io.restassured.RestAssured.given;

public class AuthorizationSpec {

    private static final String ACCESS_TOKEN = getAccessToken();
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String APPLICATION_URL = getAuthorizationUrlEcp();

    private static String formatBearerToken(String token) {
        return "Bearer " + token;
    }

    private static String formatBearerTokenCdp() {
        return "Bearer " + ACCESS_TOKEN;
    }

    private static RequestSpecification baseSpec() {
        return given()
                .filter(filters()
                        .withCustomTemplates());
    }

    private static RequestSpecification commonSpec(String baseUrl) {
        return baseSpec()
                .contentType(ContentType.JSON)
                .baseUri(baseUrl)
                .log().uri();
    }

    @Step("Получить 'Bearer' токен для авторизации в 'ECP 2.0' ")
    public static RequestSpecification getAuthorizationBearTokenForCdp() {
        return given()
                .spec(bearerTokenForCdp());
    }

    @Step("Получить 'Cookie' для авторизации в 'Конструктор Форм' ")
    public static RequestSpecification getAuthorizationCookieForConstructorForm() {
        return given()
                .spec(authorizationCookieConstructorForm());
    }

    public static RequestSpecification authorizationCookieConstructorForm() {
        try {
            var lcsAuthorization = new CookieAuthorization();
            var cookies = lcsAuthorization.getLcsAuthCookie();

            return commonSpec(getWebUrl())
                    .cookies(cookies);
        } catch (ExecutionException | InterruptedException | TimeoutException e) {
            throw new RuntimeException("Ошибка получения авторизационных cookie", e);
        }
    }

    public static RequestSpecification bearerTokenForCdp() {
        return commonSpec(APPLICATION_URL)
                .header(AUTHORIZATION_HEADER, formatBearerToken(ACCESS_TOKEN))
                .when();
    }
}
