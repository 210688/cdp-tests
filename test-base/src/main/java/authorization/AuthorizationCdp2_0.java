//package authorization;
//
//import io.restassured.http.ContentType;
//import io.restassured.response.ExtractableResponse;
//import io.restassured.response.Response;
//import org.jsoup.Jsoup;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import java.util.HashMap;
//import java.util.Map;
//
//import static com.codeborne.selenide.Selenide.sleep;
//import static io.restassured.RestAssured.given;
//
//public class AuthorizationCdp2_0 {
//    static Map<String,Map<String,String>> authCookiesCollection = new HashMap<>();
//    static Map<String,String> loginStatus = new HashMap<>();
//
//    private static final Logger logger = LoggerFactory.getLogger(AuthorizationCdp2_0.class);
//
//    private ExtractableResponse<Response> getAutocloseResponse() {
//        return
//                given()
//                        .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:76.0) Gecko/20100101 Firefox/76.0")
//                        .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/108.0.0.0 Safari/537.36")
//                        .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
//                        .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.9")
//                        .header("Accept-Language", "ru-RU,ru;q=0.9")
//                        .header("Accept-Language", "en-US,en;q=0.5")
//                        .header("Connection", "close")
//                        .header("DNT", "1")
//                        .header("Connection", "Upgrade-Insecure-Requests")
//                        .when()
//                        .get()
//                        //.get("/app.html")
//                        .then()
//                        .extract();
//    }
//
//    private String getRequestUrl(String pageSource) {
//        return Jsoup.parse(pageSource).select("#kc-form-login").get(0).attr("action");
//    }
//
//    private Map<String,String> authorize(String login, String password) {
//        logger.info("Начинаем авторизацию за пользователя: {}", login);
//        ExtractableResponse<Response> autocloseResponse = getAutocloseResponse();
//
//        String requestUrl = getRequestUrl(autocloseResponse.asString());
//        logger.debug("URL для авторизации: {}", requestUrl);
//
//        Map<String,String> autocloseCookies = autocloseResponse.cookies();
//        Map<String,String> formParams = new HashMap<String,String>() {{
//            put("username", login);
//            put("password", password);
//        }};
//
//        ExtractableResponse<Response> response = given()
//                .cookies(autocloseCookies)
//                .contentType(ContentType.URLENC)
//                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:76.0) Gecko/20100101 Firefox/76.0")
//                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
//                .header("Accept-Language", "en-US,en;q=0.5")
//                .header("Connection", "close")
//                .header("DNT", "1")
//                .header("Connection", "Upgrade-Insecure-Requests")
//                .formParams(formParams)
//                .when()
//                .post(requestUrl)
//                .then()
//                .extract();
//
//        logger.info("Завершена авторизация, идет сбор кук");
//
//        Map<String,String> cookies = new HashMap<>(response.cookies());
//
//        String redirectUrl = response.header("Location");
//        if (redirectUrl != null) {
//            logger.debug("Редирект после авторизации: {}", redirectUrl);
//            cookies.putAll(given()
//                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:76.0) Gecko/20100101 Firefox/76.0")
//                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
//                    .header("Accept-Language", "en-US,en;q=0.5")
//                    .header("Connection", "close")
//                    .header("DNT", "1")
//                    .header("Connection", "Upgrade-Insecure-Requests")
//                    .when()
//                    .redirects().follow(false)
//                    .get(response.header("Location"))
//                    .then()
//                    .extract().cookies());
//        } else {
//            logger.warn("Редирект после авторизации отсутствует.");
//        }
//        return cookies;
//    }
//
//    public Map<String,String> getAuthCookie(String login, String password) {
//        logger.debug("Запрос авторизационных cookies для логина: {}", login);
//
//        if (loginStatus.get(login) == null) {
//            logger.info("Авторизация еще не начата для пользователя: {}", login);
//            loginStatus.put(login, "Started");
//            authCookiesCollection.put(login, authorize(login, password));
//            loginStatus.put(login, "Done");
//        }
//        int i = 0;
//        while ("Started".equals(loginStatus.get(login)) && i < 150) {
//            logger.debug("Ожидание завершения авторизации для логина: {} (попытка #{})", login, i);
//            i++;
//            sleep(200);
//        }
//
//        if (authCookiesCollection.get(login) == null) {
//            logger.warn("Авторизация не была завершена корректно, повторная попытка для логина: {}", login);
//            authCookiesCollection.put(login, authorize(login, password));
//        }
//        logger.info("Возвращаем cookies для пользователя: {}", login);
//        return authCookiesCollection.get(login);
//    }
//}
//TODO УДАЛИТЬ НЕАКТУАЛЬНО