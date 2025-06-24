package authorization.spec;

import authorization.CookieAuthorization;
import data.enums.TestUser;
import io.qameta.allure.Step;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.specification.RequestSpecification;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static authorization.TokenProvider.getBearerTokenForUser;
import static authorization.spec.config.RestAssuredBaseSpec.baseSpec;
import static config.ConfigHelper.getApplicationUrl;
import static config.ConfigHelper.getWebUrl;
import static data.enums.TestUser.AUTH_USER;
import static data.enums.TestUser.SERVICE_USER;
import static io.restassured.RestAssured.given;
import static io.restassured.filter.log.LogDetail.*;
import static io.restassured.http.ContentType.JSON;
import static io.restassured.http.ContentType.MULTIPART;


public class AuthSpec {

    public static final String APPLICATION_URL = getApplicationUrl();
    private static final String AUTHORIZATION_HEADER = "Authorization";

    private static RequestSpecification specServiceUser;
    private static RequestSpecification specAuthUser;
    private static RequestSpecification specServiceUserMultipart;
    private static RequestSpecification specAuthUserMultipart;
    private static RequestSpecification specNoAuth;

    /**
     * Возвращает спецификацию запроса с авторизацией сервисного пользователя.
     * Можно использовать для вызовов, где требуется токен сервисного юзера.
     *
     * @return спецификация запроса с авторизацией
     */
    public static RequestSpecification givenServiceUser() {
        if (specServiceUser == null) {
            specServiceUser = createSpecForUser(SERVICE_USER.getUserId());
        }
        return given(specServiceUser);
    }

    /**
     * Возвращает спецификацию запроса с авторизацией пользователя.
     * Можно использовать для вызовов, где требуется токен пользователя.
     *
     * @return спецификация запроса с авторизацией
     */
    public static RequestSpecification givenAuthUser() {
        if (specAuthUser == null) {
            specAuthUser = createSpecForUser(AUTH_USER.getUserId());
        }
        return given(specAuthUser);
    }

    /**
     * Возвращает спецификацию запроса с авторизацией сервисного пользователя.
     * Можно использовать для вызовов, где требуется токен сервисного юзера, c contentType MULTIPART.
     *
     * @return спецификация запроса с авторизацией
     */
    public static RequestSpecification givenServiceUserMultipart() {
        if (specServiceUserMultipart == null) {
            specServiceUserMultipart  = createSpecForUser(SERVICE_USER.getUserId())
             .contentType(MULTIPART);
        }
        return given(specServiceUserMultipart);
    }

    /**
     * Возвращает спецификацию запроса с авторизацией сервисного пользователя.
     * Можно использовать для вызовов, где требуется токен сервисного юзера, c contentType MULTIPART.
     *
     * @return спецификация запроса с авторизацией
     */
    public static RequestSpecification givenAuthUserMultipart() {
        if (specAuthUserMultipart == null) {
            specAuthUserMultipart  = createSpecForUser(AUTH_USER.getUserId())
                    .contentType(MULTIPART);
        }
        return given(specAuthUserMultipart);
    }

    /**
     * Возвращает спецификацию запроса без авторизации.
     * Можно использовать для вызовов, где не требуется авторизация.
     *
     * @return спецификация запроса без авторизации
     */
    public static RequestSpecification givenNoAuth() {
        if (specNoAuth == null) {
            specNoAuth = createSpecWithoutAuth();
        }
        return given(specNoAuth);
    }

    public static RequestSpecification createSpecWithoutAuth() {
        RequestSpecification spec = new RequestSpecBuilder()
                .log(URI)
                .build();

        return baseSpec(spec);
    }

    private static RequestSpecification createSpecForUser(int userId) {
        RequestSpecification spec = new RequestSpecBuilder()
                .setBaseUri(APPLICATION_URL)
                .setContentType(JSON)
                .log(URI)
                .addHeader(AUTHORIZATION_HEADER, getBearerTokenForUser(userId))
                .build();

        return baseSpec(spec);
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
}
