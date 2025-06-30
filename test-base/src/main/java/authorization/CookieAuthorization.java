package authorization;

import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import models.user.LoadTestUser;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;

import static config.ConfigHelper.getWebUrl;
import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static io.restassured.http.ContentType.URLENC;
import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.SECONDS;

/*
Класс для получения cookie после авторизации на портале через логин и пароль
 */

public class CookieAuthorization {

    private static final Logger logger = LoggerFactory.getLogger(CookieAuthorization.class);
    private static final Map<String, Map<String, String>> authCookiesCollection = new ConcurrentHashMap<>();
    private static final Map<String, String> loginStatus = new ConcurrentHashMap<>();

    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/108.0.0.0 Safari/537.36";
    private static final String ACCEPT = "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8";
    private static final String ACCEPT_LANGUAGE = "en-US,en;q=0.5";
    private static final String CONNECTION = "close";
    private static final String DNT = "1";
    private static final String MAIN = "main";

    private ExtractableResponse<Response> getAutocloseResponse() {
        logger.debug("Отправка запроса для получения страницы автозакрытия");
        return given()
                .headers(createCommonHeaders())
                .baseUri(getWebUrl())
                .when()
                .get("/autoclose.html")
                .then()
                .extract();
    }

    private String getRequestUrl(String pageSource) {
        logger.debug("Парсинг страницы для получения формы логина");
        Element form = Jsoup.parse(pageSource).select("#kc-form-login").first();
        if (form == null) {
            logger.error("Форма логина не найдена на странице");
            throw new RuntimeException("Форма логина не найдена");
        }
        return form.attr("action");
    }

    private Map<String, String> authorize(String login, String password) {
        logger.info("Начало авторизации пользователя: {}", login);

        ExtractableResponse<Response> autocloseResponse = getAutocloseResponse();
        Map<String, String> allCookies = new HashMap<>(autocloseResponse.cookies());
        logger.debug("Первоначальные куки: {}", allCookies);

        String requestUrl = getRequestUrl(autocloseResponse.asString());

        logger.debug("Отправка POST запроса для авторизации пользователя: {}", login);
        ExtractableResponse<Response> authResponse = given()
                .cookies(allCookies)
                .contentType(URLENC)
                .headers(createCommonHeaders())
                .formParams("username", login, "password", password)
                .when()
                .post(requestUrl)
                .then()
                .extract();

        allCookies.putAll(authResponse.cookies());
        logger.debug("Куки после авторизации: {}", allCookies);

        if (authResponse.header("Location") != null) {
            ExtractableResponse<Response> redirectResponse = given()
                    .cookies(allCookies)
                    .headers(createCommonHeaders())
                    .redirects().follow(false)
                    .when()
                    .get(authResponse.header("Location"))
                    .then()
                    .extract();

            allCookies.putAll(redirectResponse.cookies());
            logger.debug("Куки после редиректа: {}", allCookies);
        }

        logger.info("Пользователь {} успешно авторизован", login);
        return allCookies;
    }

    public Map<String, String> getAuthCookie(String login, String password)
            throws InterruptedException, ExecutionException, TimeoutException {
        logger.info("Запрос cookies для аутентификации пользователя: {}", login);

        if (!loginStatus.containsKey(login)) {
            loginStatus.put(login, "Started");
            try {
                CompletableFuture<Map<String, String>> future = CompletableFuture.supplyAsync(
                        () -> authorize(login, password));

                Map<String, String> cookies = future.get(10, TimeUnit.SECONDS);
                authCookiesCollection.put(login, cookies);
                loginStatus.put(login, "Done");
                return cookies;
            } catch (Exception e) {
                loginStatus.remove(login);
                logger.error("Ошибка при авторизации пользователя {}", login, e);
                throw e;
            }
        }

        while ("Started".equals(loginStatus.get(login))) {
            logger.debug("Ожидание завершения авторизации для {}", login);
            TimeUnit.MILLISECONDS.sleep(100);
        }

        return authCookiesCollection.get(login);
    }

    public Map<String, String> getLcsAuthCookie() throws InterruptedException, ExecutionException, TimeoutException {
        logger.info("Запрос аутентификационных cookies для Конструктора форм");
        LoadTestUser user = new LoadTestUser(12);
        return getAuthCookie(user.getLogin(), user.getPassword());
    }

    private Map<String, String> createCommonHeaders() {
        Map<String, String> headers = new HashMap<>();
        //headers.put("Namespace", "Main");
        headers.put("Cache-Control", "no-cache, no-store, must-revalidate");
        headers.put("Pragma", "no-cache");
        headers.put("Expires", "0");
        headers.put("User-Agent", USER_AGENT);
        headers.put("Accept", ACCEPT);
        headers.put("Accept-Language", ACCEPT_LANGUAGE);
        headers.put("Connection", CONNECTION);
        headers.put("DNT", DNT);
        return headers;
    }
}