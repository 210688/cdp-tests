package authorization;

import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import models.LoadTestUser;
import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static config.ConfigHelper.getWebUrl;
import static io.restassured.RestAssured.given;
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
    private static final String CONNECTION_UPGRADE = "Upgrade-Insecure-Requests";

    //Получение ответа с авто закрытием
    private ExtractableResponse<Response> getAutocloseResponse() {
        logger.debug("Отправим запрос для получения авто закрытия страницы");

        return given()
                .header("User-Agent", USER_AGENT)
                .header("Accept", ACCEPT)
                .header("Accept-Language", ACCEPT_LANGUAGE)
                .header("Connection", CONNECTION)
                .header("DNT", DNT)
                .header("Connection", CONNECTION_UPGRADE)
                .baseUri(getWebUrl())
                .when()
                .get("/autoclose.html")
                .then()
                .extract();
    }

    //Получаем URL форму
    private String getRequestUrl(String pageSource) {
        logger.debug("Парсинг страницы для получения формы логина");
        return Jsoup.parse(pageSource).select("#kc-form-login").first().attr("action");
    }

    //Пользователь авторизуется с логином и паролем
    private Map<String, String> authorize(String login, String password) {
        logger.info("Процесс авторизации пользователя: {}", login);

        var autocloseResponse = getAutocloseResponse();
        var requestUrl = getRequestUrl(autocloseResponse.asString());
        var autocloseCookies = autocloseResponse.cookies();
        var formParams = Map.of("username", login, "password", password);

        logger.debug("Отправить POST запрос с параметрами авторизации пользователя: {}", login);

        var response = given()
                .cookies(autocloseCookies)
                .contentType(URLENC)
                .header("User-Agent", USER_AGENT)
                .header("Accept", ACCEPT)
                .header("Accept-Language", ACCEPT_LANGUAGE)
                .header("Connection", CONNECTION)
                .header("DNT", DNT)
                .header("Connection", CONNECTION_UPGRADE)
                .formParams(formParams)
                .when()
                .post(requestUrl)
                .then()
                .extract();

        var cookies = new HashMap<>(response.cookies());
        cookies.putAll(given()
                .header("User-Agent", USER_AGENT)
                .header("Accept", ACCEPT)
                .header("Accept-Language", ACCEPT_LANGUAGE)
                .header("Connection", CONNECTION)
                .header("DNT", DNT)
                .header("Connection", CONNECTION_UPGRADE)
                .when()
                .redirects().follow(false)
                .get(response.header("Location"))
                .then()
                .extract().cookies());

        logger.info("Пользователь {} успешно авторизовался", login);
        return cookies;
    }

    //Получаем cookies для пользователя
    public Map<String, String> getAuthCookie(String login, String password) throws InterruptedException, ExecutionException, TimeoutException {
        logger.info("Запрос cookies для аутентификации пользователя: {}", login);

        if (loginStatus.get(login) == null) {
            loginStatus.put(login, "Started");
            var future = CompletableFuture.supplyAsync(() -> authorize(login, password));
            logger.debug("Запуск авторизации для пользователя {}", login);
            authCookiesCollection.put(login, future.get(10, SECONDS));
            loginStatus.put(login, "Done");
            logger.debug("Авторизация для пользователя {} завершена", login);
        }

        while ("Started".equals(loginStatus.get(login))) {
            logger.debug("Ожидаем завершения авторизации для пользователя {}", login);
            MILLISECONDS.sleep(100);
        }

        return authCookiesCollection.computeIfAbsent(login, k -> {
            try {
                return authorize(login, password);
            } catch (Exception e) {
                logger.error("Ошибка при авторизации для пользователя {}", login, e);
                throw new RuntimeException("Не удалось авторизоваться", e);
            }
        });
    }

    //Получаем cookies для авторизации пользователя для работы с Конструктором форм
    public Map<String, String> getLcsAuthCookie() throws InterruptedException, ExecutionException, TimeoutException {
        logger.info("Запрос аутентификационных cookies для работы с Конструктором форм");
        var user = new LoadTestUser(12);
        return getAuthCookie(user.getLogin(), user.getPassword());
    }
}

