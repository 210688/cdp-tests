package helpers;

import com.codeborne.selenide.Configuration;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;

import static config.ConfigHelper.*;

/**
 * Конфигурационный класс для настройки Selenide WebDriver.
 *
 * <p>Поддерживает два режима запуска:</p>
 *
 * <ul>
 *     <li><b>LOCAL</b> — используется локальный браузер (по умолчанию)</li>
 *     <li><b>REMOTE</b> — используется удалённый Selenoid</li>
 * </ul>
 *
 * <p>Переключение режима осуществляется через JVM-параметр:</p>
 *
 * <pre>
 * -DrunMode=remote
 * </pre>
 *
 * <p>URL удалённого драйвера передаётся через:</p>
 *
 * <pre>
 * -DremoteDriverUrl=http://host:4444/wd/hub
 * </pre>
 *
 * <p>Приоритет источников remoteDriverUrl:</p>
 * <ol>
 *     <li>System property (-DremoteDriverUrl)</li>
 *     <li>Значение из webConfig().remoteDriverUrl()</li>
 * </ol>
 *
 * <p>Если runMode=remote, но URL не передан — выбрасываем исключение.</p>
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
     *     <li>baseUrl</li>
     *     <li>таймауты</li>
     *     <li>режим remote/local</li>
     *     <li>браузер и его capabilities</li>
     * </ul>
     *
     * <p>Должны вызвать перед стартом тестов.</p>
     *
     * @throws RuntimeException если конфигурация не может быть выполнена
     */
    public static void configureSelenoid() {
        try {
            String runMode = System.getProperty("runMode", "local");

            String remoteUrl = System.getProperty(
                    "remoteDriverUrl",
                    webConfig().remoteDriverUrl()
            );

            boolean isRemote = "remote".equalsIgnoreCase(runMode);

            LOG.info("============================================================");
            LOG.info("Инициализация WebDriver");
            LOG.info("------------------------------------------------------------");
            LOG.info("Mode        : {}", runMode);
            LOG.info("Environment : {}", projectConfig().environment());
            LOG.info("Base URL    : {}", Configuration.baseUrl);
            LOG.info("Browser     : {} {}",
                    projectConfig().browserName(),
                    projectConfig().browserVersion());
            LOG.info("Window Size : {}", projectConfig().browserSize());
            LOG.info("Remote URL  : {}", isRemote ? remoteUrl : "N/A (LOCAL)");
            LOG.info("Timeouts    : pageLoad={}ms, default={}ms",
                    Configuration.pageLoadTimeout,
                    Configuration.timeout);
            LOG.info("Java        : {}", System.getProperty("java.version"));
            LOG.info("OS          : {} {}",
                    System.getProperty("os.name"),
                    System.getProperty("os.version"));
            LOG.info("============================================================");

            Configuration.baseUrl = getWebUrl();
            Configuration.browserSize = projectConfig().browserSize();
            Configuration.pageLoadTimeout = 60000;
            Configuration.timeout = 10000;

            if (RUN_MODE_REMOTE.equalsIgnoreCase(runMode)) {

                if (remoteUrl == null || remoteUrl.isBlank()) {
                    throw new IllegalStateException(
                            "runMode=remote, но remoteDriverUrl не передали"
                    );
                }

                validateRemoteUrl(remoteUrl);
                Configuration.remote = remoteUrl;

                LOG.info("Запуск в REMOTE режиме: {}", remoteUrl);

            } else {
                Configuration.remote = null;
                LOG.info("Запуск в LOCAL режиме");
            }

            switch (projectConfig().browserName().toLowerCase()) {
                case "chrome":
                    configureChrome();
                    break;
                case "firefox":
                    configureFirefox();
                    break;
                default:
                    LOG.warn("Неизвестный браузер: {}. Используем Chrome.",
                            projectConfig().browserName());
                    configureChrome();
            }

            LOG.info("=== Конфигурация WebDriver завершена ===");

        } catch (Exception e) {
            LOG.error("Ошибка конфигурации WebDriver", e);
            throw new RuntimeException("Не удалось настроить WebDriver", e);
        }
    }

    /**
     * Валидируем корректность remote URL.
     *
     * <p>Проверяем:</p>
     * <ul>
     *     <li>наличие схемы (http/https)</li>
     *     <li>наличие host</li>
     *     <li>наличие порта</li>
     * </ul>
     *
     * @param remoteUrl URL удалённого WebDriver
     * @throws IllegalArgumentException если URL некорректен
     */
    private static void validateRemoteUrl(String remoteUrl) {
        URI uri = URI.create(remoteUrl);

        if (uri.getScheme() == null ||
                (!uri.getScheme().equals("http") && !uri.getScheme().equals("https"))) {
            throw new IllegalArgumentException(
                    "remoteDriverUrl должен начинаться с http:// или https:// : " + remoteUrl
            );
        }

        if (uri.getHost() == null || uri.getHost().isBlank()) {
            throw new IllegalArgumentException(
                    "remoteDriverUrl без host: " + remoteUrl
            );
        }

        if (uri.getPort() == -1) {
            throw new IllegalArgumentException(
                    "remoteDriverUrl без порта (например :4444): " + remoteUrl
            );
        }
    }

    /**
     * Настройка Chrome WebDriver.
     *
     * <p>Устанавливаем:</p>
     * <ul>
     *     <li>PageLoadStrategy.EAGER</li>
     *     <li>User-Agent</li>
     *     <li>Базовые аргументы запуска</li>
     * </ul>
     */
    private static void configureChrome() {
        Configuration.browser = projectConfig().browserName();
        Configuration.browserVersion = projectConfig().browserVersion();

        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addArguments(
                "--disable-gpu",
                "--disable-extensions",
                "--start-maximized",
                "--user-agent=" + DEFAULT_USER_AGENT
        );

        Configuration.browserCapabilities = options;
    }

    /**
     * Firefox WebDriver.
     *
     * <p>Устанавливаем:</p>
     * <ul>
     *     <li>PageLoadStrategy.EAGER</li>
     *     <li>User-Agent</li>
     * </ul>
     */
    private static void configureFirefox() {
        Configuration.browser = projectConfig().browserName();
        Configuration.browserVersion = projectConfig().browserVersion();

        FirefoxOptions options = new FirefoxOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addPreference("general.user agent.override", DEFAULT_USER_AGENT);

        Configuration.browserCapabilities = options;
    }
}