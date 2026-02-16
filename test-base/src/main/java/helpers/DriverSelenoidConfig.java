package helpers;

import com.codeborne.selenide.Configuration;
import config.ConfigHelper;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static config.ConfigHelper.getWebUrl;
import static config.ConfigHelper.projectConfig;


public class DriverSelenoidConfig {

    private static final Logger LOG = LoggerFactory.getLogger(DriverSelenoidConfig.class);
    private static final String DEFAULT_USER_AGENT = "Selenoid";


    public static void configureSelenoid() {
        try {
            LOG.info("Инициализация конфигурации:");
            LOG.info("Окружение: {}", projectConfig().environment());
            LOG.info("IP Selenoid: {}", ConfigHelper.getSelenoidUrl());
            LOG.info("Количество потоков: {}", projectConfig().threads());
            LOG.info("URL удалённого драйвера: {}", projectConfig().remoteDriverUrl());
            LOG.info("Базовый URL: {}", getWebUrl());
            LOG.info("Имя браузера: {}", projectConfig().browserName());
            LOG.info("Версия браузера: {}", projectConfig().browserVersion());
            LOG.info("Размер окна браузера: {}", projectConfig().browserSize());
            LOG.info("User-Agent: {}", DEFAULT_USER_AGENT);

            Configuration.baseUrl = getWebUrl();
            Configuration.browserSize = projectConfig().browserSize();
            Configuration.pageLoadTimeout = 60000;
            Configuration.timeout = 10000;

            if (!projectConfig().remoteDriverUrl().isEmpty()) {
                Configuration.remote = projectConfig().remoteDriverUrl();
                LOG.info("Используем удалённый драйвер: {}", Configuration.remote);
            } else {
                LOG.info("Используем локальный драйвер");
            }
            switch (projectConfig().browserName().toLowerCase()) {
                case "chrome":
                    configurationChrome();
                    break;
                case "firefox":
                    configurationFirefox();
                    break;
                default:
                    LOG.warn("Неизвестный браузер: {}. Используем Chrome по умолчанию.", projectConfig().browserName());
                    configurationChrome();
            }

            LOG.info("Конфигурация успешно завершена");
        } catch (Exception e) {
            LOG.error("Ошибка при конфигурации", e);
            throw new RuntimeException("Не удалось настроить конфигурацию", e);
        }
    }

    private static void configurationChrome() {
        LOG.info("Настройка опций для Chrome");
        Configuration.browser = projectConfig().browserName();
        Configuration.browserVersion = projectConfig().browserVersion();

        ChromeOptions chromeOptions = new ChromeOptions();
        chromeOptions.setPageLoadStrategy(PageLoadStrategy.EAGER);
        chromeOptions.addArguments("--disable-gpu");
        chromeOptions.addArguments("--disable-extensions");
        chromeOptions.addArguments("--start-maximized");
        chromeOptions.addArguments("--user-agent=" + DEFAULT_USER_AGENT);

        //chromeOptions.setCapability("enableVNC", true);
        //chromeOptions.setCapability("enableVideo", true);

        Configuration.browserCapabilities = chromeOptions;
        LOG.info("Настройка Chrome: {}", chromeOptions);
    }

    private static void configurationFirefox() {
        LOG.info("Настройка опций для Firefox");
        Configuration.browser = projectConfig().browserName();
        Configuration.browserVersion = projectConfig().browserVersion();

        FirefoxOptions firefoxOptions = new FirefoxOptions();
        firefoxOptions.setPageLoadStrategy(PageLoadStrategy.EAGER);
        firefoxOptions.addPreference("general.user agent.override", DEFAULT_USER_AGENT);
        firefoxOptions.addPreference("browser.startup.homepage", getWebUrl());

        LOG.debug("Опции Firefox: {}", firefoxOptions);
        Configuration.browserCapabilities = firefoxOptions;
    }
}



