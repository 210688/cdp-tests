package helpers.junit.extension;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

public class CustomListener implements TestWatcher {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomListener.class);

    @Override
    public void testFailed(ExtensionContext context, Throwable throwable) {
        LOGGER.error("[ТЕСТ НЕ ПРОЙДЕН] {}: {}",
                context.getDisplayName(),
                throwable.getMessage(),
                throwable
        );

        // !!! Диагностика всегда делаем даже если браузер не поднялся !!!
        safe("attachEnvironmentDiagnostics", CustomListener::attachEnvironmentDiagnostics);

        // Если есть WebDriver делаем
        safe("attachScreenshot", () -> {
            if (!WebDriverRunner.hasWebDriverStarted()) return;
            attachScreenshotPng("Screenshot on fail");
        });

        safe("attachPageSource", () -> {
            if (!WebDriverRunner.hasWebDriverStarted()) return;
            attachHtml("Page Source on fail", WebDriverRunner.source());
        });

        safe("attachBrowserConsoleLogs", () -> {
            if (!WebDriverRunner.hasWebDriverStarted()) return;
            attachBrowserConsoleLogs();
        });

        safe("closeWebDriver", () -> {
            if (WebDriverRunner.hasWebDriverStarted()) {
                Selenide.closeWebDriver();
            }
        });
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        safe("closeWebDriver", () -> {
            if (WebDriverRunner.hasWebDriverStarted()) {
                Selenide.closeWebDriver();
            }
        });
    }

    // ---------- Attachments ----------
    private static void attachScreenshotPng(String name) {
        byte[] png = Selenide.screenshot(OutputType.BYTES);
        if (png == null || png.length == 0) return;

        Allure.getLifecycle().addAttachment(
                name,
                "image/png",
                "png",
                new ByteArrayInputStream(png)
        );
    }

    private static void attachHtml(String name, String html) {
        if (html == null) html = "";
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);

        Allure.getLifecycle().addAttachment(
                name,
                "text/html",
                "html",
                new ByteArrayInputStream(bytes)
        );
    }

    private static void attachText(String name, String text) {
        if (text == null) text = "";
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);

        Allure.getLifecycle().addAttachment(
                name,
                "text/plain",
                "txt",
                new ByteArrayInputStream(bytes)
        );
    }

    private static void attachEnvironmentDiagnostics() {
        String diagnostics =
                "=== SYSTEM PROPERTIES ===\n" +
                        "runMode                = " + System.getProperty("runMode", "local") + "\n" +
                        "remoteDriverUrl        = " + System.getProperty("remoteDriverUrl") + "\n" +
                        "selenide.remote        = " + System.getProperty("selenide.remote") + "\n" +
                        "selenide.baseUrl       = " + System.getProperty("selenide.baseUrl") + "\n" +
                        "\n==== ENVIRONMENT ====\n" +
                        "RUN_MODE               = " + System.getenv("RUN_MODE") + "\n" +
                        "REMOTE_DRIVER_URL      = " + System.getenv("REMOTE_DRIVER_URL") + "\n" +
                        "\n==== SELENIDE CONFIG ====\n" +
                        "Configuration.remote   = " + Configuration.remote + "\n" +
                        "Configuration.baseUrl  = " + Configuration.baseUrl + "\n" +
                        "Configuration.browser  = " + Configuration.browser + "\n" +
                        "Configuration.version  = " + Configuration.browserVersion + "\n" +
                        "Configuration.size     = " + Configuration.browserSize + "\n" +
                        "timeout(ms)            = " + Configuration.timeout + "\n" +
                        "pageLoadTimeout(ms)    = " + Configuration.pageLoadTimeout + "\n";

        attachText("Диагностика Environment", diagnostics);
    }

    private static void attachBrowserConsoleLogs() {
        try {
            LogEntries logs = WebDriverRunner.getWebDriver()
                    .manage()
                    .logs()
                    .get(LogType.BROWSER);

            StringBuilder sb = new StringBuilder();
            logs.forEach(entry -> sb
                    .append(entry.getLevel()).append(" ")
                    .append(entry.getTimestamp()).append(" ")
                    .append(entry.getMessage()).append("\n"));

            if (sb.length() == 0) {
                sb.append("(no browser console logs)\n");
            }

            attachText("Browser console", sb.toString());
        } catch (Exception e) {
            attachText("Browser console", "Cannot fetch browser logs: " + e);
        }
    }

    private static void safe(String step, Runnable r) {
        try {
            r.run();
        } catch (Exception e) {
            LOGGER.warn("Listener step '{}' failed", step, e);
        }
    }
}