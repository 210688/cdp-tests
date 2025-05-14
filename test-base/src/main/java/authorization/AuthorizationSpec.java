//package authorization;
//
//import io.qameta.allure.Step;
//import io.restassured.http.ContentType;
//import io.restassured.specification.RequestSpecification;
//import org.openqa.selenium.Cookie;
//
//import java.util.Base64;
//import java.util.Map;
//import java.util.NoSuchElementException;
//import java.util.Optional;
//import java.util.concurrent.ExecutionException;
//import java.util.concurrent.TimeoutException;
//
//import static com.codeborne.selenide.Selenide.open;
//import static com.codeborne.selenide.WebDriverRunner.getWebDriver;
//import static config.ConfigHelper.*;
//import static io.qameta.allure.Allure.step;
//import static io.restassured.http.ContentType.JSON;
//import static io.restassured.RestAssured.given;
//
//public class AuthorizationSpec {
//
//    private static final String AUTHORIZATION_HEADER = "Authorization";
//    public static final String APPLICATION_URL = getApplicationUrl();
//    private static final String ACCESS_TOKEN = getAccessToken();
//    private static final String ACCESS_TOKEN_ = getAccessTokenAuthUser();
//    private static final String WEB_URL = getWebUrl();
//    private static final String redirectUrl = getWebUrlCdp2();
//
//
//    private static void setCookies(Map<String, String> cookiesMap) {
//        //open("/reg/favicon.ico");
//        cookiesMap.forEach((k, v) -> getWebDriver().manage().addCookie(new Cookie(k, v)));
//        open(redirectUrl);
//    }
//
//    public static RequestSpecification baseSpec() {
//        return given()
//                .filter(new CdpJsonAllureRestAssuredFilter());
////                .filter(filters()
////                        .withCustomTemplates());
//    }
//
//    private static RequestSpecification commonSpec(String baseUrl) {
//        return baseSpec()
//                .contentType(ContentType.JSON)
//                .baseUri(baseUrl)
//                .log().uri();
//    }
//
//    @Step("Получить 'Cookie' для авторизации в 'Конструктор Форм' ")
//    public static RequestSpecification getAuthCookieForConstructorForm() {
//        return given()
//                .spec(authCookieForConstructorForm());
//    }
//
//    public static RequestSpecification authCookieForConstructorForm() {
//        try {
//            var lcsAuthorization = new CookieAuthorization();
//            var cookies = lcsAuthorization.getLcsAuthCookie();
//
//            return commonSpec(getWebUrl())
//                    .cookies(cookies);
//        } catch (ExecutionException | InterruptedException | TimeoutException e) {
//            throw new RuntimeException("Ошибка получения авторизационных cookie", e);
//        }
//    }
//
//    public static void openUrlWithAuthorizationAPI(String login, String password) {
//        step("Авторизоваться на портале используя учетную запись", (step) -> {
//            step.parameter("Login", login);
//            AuthorizationCdp2_0 authorization = new AuthorizationCdp2_0();
//            setCookies(authorization.getAuthCookie(login, password));
//        });
//    }
//
//    private static String formatBearerToken() {
//        return "Bearer " + ACCESS_TOKEN;
//    }
//
//    private static String getTokenForAuthUser() {
//        return "Bearer " + ACCESS_TOKEN_;
//    }
//
//    @Step("Получить токен для авторизации")
//    public static RequestSpecification getAuthorizationToken() {
//        return given()
//                .spec(getTokenBearer());
//    }
//
//    @Step("Получить Bearer token для авторизации не сервисного юзера")
//    public static RequestSpecification getAuthorizationTokenNotServiceUser() {
//        return given()
//                .spec(getTokenBearerNotServiceUser());
//    }
//
//    @Step("Получить запрос без авторизации")
//    public static RequestSpecification requestWithoutAuthorization() {
//        return given();
//    }
//
//    public static RequestSpecification getTokenBearer() {
//        return baseSpec()
//                .contentType(JSON)
//                .baseUri(APPLICATION_URL)
//                .log().uri()
//                .header(AUTHORIZATION_HEADER, formatBearerToken())
//                .when();
//    }
//
//    public static RequestSpecification getTokenBearerNotServiceUser() {
//        return baseSpec()
//                .contentType(JSON)
//                .baseUri(APPLICATION_URL)
//                .log().uri()
//                .header(AUTHORIZATION_HEADER, getTokenForAuthUser())
//                .when();
//    }
//
//
//    public static RequestSpecification getRequestTokenLcs() {
//        return step("Получить токен для работы с конструктором форм", AuthorizationSpecification::getTokenLcs);
//    }
//
//    public static RequestSpecification getTokenLcs() {
//        return baseSpec()
//                .contentType(JSON)
//                .baseUri(getWebUrl())
//                .log().uri()
//                .cookies(LcsApiAuthCookie.INSTANCE.getAuthCookie())
//                .when();
//    }
//
//    public RequestSpecification getTokenBasicAutorization() {
//        Optional<User> optionalUser = User.loadUser(1);
//        if (optionalUser.isPresent()) {
//            User user = optionalUser.get();
//
//            return baseSpec()
//                    .baseUri(WEB_URL)
//                    .auth()
//                    .preemptive()
//                    .basic(user.login(), user.password())
//                    .when();
//        } else {
//            throw new NoSuchElementException("Пользователь с указанным идентификатором не найден");
//        }
//    }
//
//    public RequestSpecification getTokenGeoserver() {
//        Optional<User> optionalUser = User.loadUser(5);
//        if (optionalUser.isPresent()) {
//            User user = optionalUser.get();
//
//            return baseSpec()
//                    .baseUri(WEB_URL)
//                    .auth()
//                    .preemptive()
//                    .basic(user.login(), user.password())
//                    .log().uri()
//                    .when();
//        } else {
//            throw new NoSuchElementException("Пользователь с указанным идентификатором не найден");
//        }
//    }
//
//    @Step("Авторизация base64")
//    public static RequestSpecification getAuthorizationBase64() {
//        String auth = "1";
//
//        byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes());
//        String authHeader = "Basic " + new String(encodedAuth);
//        return given().header("Authorization", authHeader);
//    }
//}
