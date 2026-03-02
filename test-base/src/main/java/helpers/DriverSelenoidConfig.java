package helpers;

import com.codeborne.selenide.Configuration;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.util.logging.Level;

import static config.ConfigHelper.getWebUrl;
import static config.ConfigHelper.projectConfig;

/**
 * Конфигурация Selenide WebDriver для локального и удалённого запуска.
 *
 * <p>Режим запуска задаётся через параметр:</p>
 * <pre>-DrunMode=remote</pre>
 *
 * <p>URL удалённого драйвера задаётся через:</p>
 * <pre>-DremoteDriverUrl=<a href="http://host:4444/wd/hub">...</a></pre>
 *
 * <p>Если {@code runMode=remote}, но URL не передан/некорректен — конфигурация упадает fail-fast.</p>
 */
public class DriverSelenoidConfig {

    private static final Logger LOG = LoggerFactory.getLogger(DriverSelenoidConfig.class);
    private static final String DEFAULT_USER_AGENT = "Selenoid";
    private static final String RUN_MODE_REMOTE = "remote";

    /**
     * Основной метод конфигурации.
     *
     * <p>Настраиваем:</p>
     * <ul>
     *   <li>baseUrl</li>
     *   <li>таймауты</li>
     *   <li>режим remote/local</li>
     *   <li>браузер и capabilities</li>
     * </ul>
     *
     * <p>Должны вызвать до старта тестов.</p>
     *
     * @throws RuntimeException если конфигурация не может быть выполнена
     */
    public static void configureSelenoid() {
        try {
            final String runMode = System.getProperty("runMode", "local");
            final boolean isRemote = RUN_MODE_REMOTE.equalsIgnoreCase(runMode);

            // Базовые настройки
            Configuration.baseUrl = getWebUrl();
            Configuration.browserSize = projectConfig().browserSize();
            Configuration.pageLoadTimeout = 60_000;
            Configuration.timeout = 10_000;

            // remote url: sysprop > env
            final String remoteUrl = isRemote
                    ? nonBlank(System.getProperty("remoteDriverUrl"), System.getenv("REMOTE_DRIVER_URL"))
                    : null;

            // Диагностируем входные параметры
            LOG.info("==== SYSTEM PROPERTIES DEBUG ====");
            LOG.info("runMode               = {}", System.getProperty("runMode"));
            LOG.info("remoteDriverUrl       = {}", System.getProperty("remoteDriverUrl"));
            LOG.info("selenide.remote       = {}", System.getProperty("selenide.remote"));
            LOG.info("selenide.baseUrl  = {}", System.getProperty("selenide.baseUrl"));
            LOG.info("Configuration.baseUrl      = {}", Configuration.baseUrl);
            LOG.info("================================");

            //Лог итоговой конфигурации
            LOG.info("============================================================");
            LOG.info("Инициализация WebDriver");
            LOG.info("------------------------------------------------------------");
            LOG.info("Mode        : {}", runMode);
            LOG.info("Environment : {}", projectConfig().environment());
            LOG.info("Base URL    : {}", Configuration.baseUrl);
            LOG.info("Browser     : {} {}", projectConfig().browserName(), projectConfig().browserVersion());
            LOG.info("Window Size : {}", Configuration.browserSize);
            LOG.info("Remote URL  : {}", isRemote ? remoteUrl : "N/A (LOCAL)");
            LOG.info("============================================================");

            // Remote/Local режим
            if (isRemote) {
                if (isBlank(remoteUrl)) {
                    throw new IllegalStateException(
                            """
                                    runMode=remote, но remote URL ЗАБЫЛИ ПЕРЕДАТЬ.
                                    Ожидали:
                                     -DremoteDriverUrl=http://host:port/wd/hub
                                    или
                                     ENV REMOTE_DRIVER_URL=http://host:port/wd/hub"""
                    );
                }

                validateRemoteUrl(remoteUrl);
                Configuration.remote = remoteUrl;
                LOG.info("Запуск в REMOTE режиме: {}", remoteUrl);
            } else {
                Configuration.remote = null;
                LOG.info("Запуск в LOCAL режиме");
            }

            String browserName = projectConfig().browserName();
            String browserVersion = projectConfig().browserVersion();
            if (browserName == null) browserName = "chrome";

            switch (browserName.toLowerCase()) {
                case "chrome":
                    configureChrome(browserName, browserVersion);
                    break;
                case "firefox":
                    configureFirefox(browserName, browserVersion);
                    break;
                default:
                    LOG.warn("Неизвестный браузер: {}. Используем Chrome.", browserName);
                    configureChrome("chrome", browserVersion);
            }

            LOG.info("Конфигурация WebDriver завершена: remote={}, browser={}, version={}, baseUrl={}",
                    Configuration.remote,
                    Configuration.browser,
                    Configuration.browserVersion,
                    Configuration.baseUrl);

        } catch (Exception e) {
            LOG.error("Ошибка конфигурации WebDriver", e);
            throw new RuntimeException("Не удалось настроить WebDriver", e);
        }
    }

    /**
     * Валидация корректности remote URL.
     *
     * <p>Проверяем:</p>
     * <ul>
     *   <li>схему (http/https)</li>
     *   <li>host</li>
     *   <li>порт</li>
     * </ul>
     *
     * @param remoteUrl URL удалённого WebDriver
     * @throws IllegalArgumentException если URL некорректен
     */
    private static void validateRemoteUrl(String remoteUrl) {
        URI uri = URI.create(remoteUrl);

        String scheme = uri.getScheme();
        if ((!"http".equals(scheme) && !"https".equals(scheme))) {
            throw new IllegalArgumentException(
                    "remoteDriverUrl должен начинаться с http:// или https:// : " + remoteUrl
            );
        }

        if (uri.getHost() == null || uri.getHost().isBlank()) {
            throw new IllegalArgumentException("remoteDriverUrl без host: " + remoteUrl);
        }

        if (uri.getPort() == -1) {
            throw new IllegalArgumentException("remoteDriverUrl без порта: " + remoteUrl);
        }
    }

    /**
     * Настройка Chrome WebDriver.
     */
    private static void configureChrome(String browserName, String browserVersion) {
        Configuration.browser = browserName;
        Configuration.browserVersion = browserVersion;

        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addArguments(
                "--disable-gpu",
                "--disable-extensions",
                "--start-maximized",
                "--user-agent=" + DEFAULT_USER_AGENT
        );

        LoggingPreferences logs = new LoggingPreferences();
        logs.enable(LogType.BROWSER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        Configuration.browserCapabilities = options;
    }

    /**
     * Настройка Firefox WebDriver.
     */
    private static void configureFirefox(String browserName, String browserVersion) {
        Configuration.browser = browserName;
        Configuration.browserVersion = browserVersion;

        FirefoxOptions options = new FirefoxOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addPreference("general.user agent.override", DEFAULT_USER_AGENT);

        Configuration.browserCapabilities = options;
    }


    private static String nonBlank(String... values) {
        for (String v : values) {
            if (!isBlank(v)) return v;
        }
        return null;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}