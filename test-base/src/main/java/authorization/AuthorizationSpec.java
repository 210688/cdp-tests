package authorization;

import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.openqa.selenium.Cookie;

import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.WebDriverRunner.getWebDriver;
import static config.ConfigHelper.*;
import static io.qameta.allure.Allure.step;
import static utils.filter.LogFilter.filters;
import static io.restassured.RestAssured.given;

public class AuthorizationSpec {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String redirectUrl = getAuthorizationUrlEcp();

    private static void setCookies(Map<String, String> cookiesMap) {
        //open("/reg/favicon.ico");
        cookiesMap.forEach((k, v) -> getWebDriver().manage().addCookie(new Cookie(k, v)));
        open(redirectUrl);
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

    @Step("Получить 'Cookie' для авторизации в 'Конструктор Форм' ")
    public static RequestSpecification getAuthCookieForConstructorForm() {
        return given()
                .spec(authCookieForConstructorForm());
    }

    public static RequestSpecification authCookieForConstructorForm() {
        try {
            var lcsAuthorization = new CookieAuthorization();
            var cookies = lcsAuthorization.getLcsAuthCookie();

            return commonSpec(getWebUrl())
                    .cookies(cookies);
        } catch (ExecutionException | InterruptedException | TimeoutException e) {
            throw new RuntimeException("Ошибка получения авторизационных cookie", e);
        }
    }

    public static void openUrlWithAuthorizationAPI(String login, String password) {
        step("Авторизоваться на портале используя учетную запись", (step) -> {
            step.parameter("Login", login);
            AuthorizationCdp2_0 authorization = new AuthorizationCdp2_0();
            setCookies(authorization.getAuthCookie(login, password));
        });
    }
}
