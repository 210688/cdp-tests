package authorization.spec;

import authorization.CookieAuthorization;
import authorization.TokenProvider;
import io.qameta.allure.Step;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static authorization.TokenProvider.getBearerTokenForUser;
import static authorization.spec.config.RestAssuredBaseSpec.baseSpec;
import static config.ConfigHelper.getApplicationUrl;
import static config.ConfigHelper.getWebUrl;
import static io.restassured.RestAssured.given;
import static io.restassured.filter.log.LogDetail.*;
import static io.restassured.http.ContentType.JSON;
import static io.restassured.http.ContentType.MULTIPART;


public class AuthSpec {

    public static final String APPLICATION_URL = getApplicationUrl();
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String WEB_URL = getWebUrl();

    private static final RequestSpecification specServiceUser = getSpecWithUser(4);

    public static RequestSpecification givenServiceUser() {
        return given(specServiceUser);
    }


    private static RequestSpecification ConstructorFormSpec(String baseUrl) {
        var spec = new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setContentType(JSON)
                .log(URI)
                .build();
        return baseSpec(spec);
    }

    @Step("Получить 'Cookie' для авторизации в 'Конструктор Форм' ")
    public static RequestSpecification getAuthCookieForConstructorForm() {
        return given()
                .spec(authCookieForConstructorForm());
    }

    public static RequestSpecification authCookieForConstructorForm() {
        try {
            var lcsAuthorization = new CookieAuthorization();
            var cookies = lcsAuthorization.getLcsAuthCookie();

            return ConstructorFormSpec(getWebUrl())
                    .cookies(cookies);
        } catch (ExecutionException | InterruptedException | TimeoutException e) {
            throw new RuntimeException("Ошибка получения авторизационных cookie", e);
        }
    }

    public static RequestSpecification getSpecWithUser(int userId) {
        var spec = new RequestSpecBuilder()
                .setBaseUri(APPLICATION_URL)
                .setContentType(JSON)
                .log(URI)
                .addHeader(AUTHORIZATION_HEADER, getBearerTokenForUser(userId))
                .build();
        return baseSpec(spec);
    }
}
