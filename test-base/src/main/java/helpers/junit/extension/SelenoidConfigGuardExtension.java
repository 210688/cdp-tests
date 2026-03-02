package helpers.junit.extension;

import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicBoolean;

import static helpers.DriverSelenoidConfig.configureSelenoid;


public class SelenoidConfigGuardExtension implements BeforeAllCallback {

    private static final Logger LOG = LoggerFactory.getLogger(SelenoidConfigGuardExtension.class);
    private static final AtomicBoolean initialized = new AtomicBoolean(false);

    @Override
    public void beforeAll(ExtensionContext context) {
        if (!initialized.compareAndSet(false, true)) return;

        configureSelenoid();
        validateConfigure();

        LOG.info("[SELENOID-GUARD] OK: runMode={}, remoteDriverUrl={}, remote={}, baseUrl={}",
                System.getProperty("runMode", "local"),
                System.getProperty("remoteDriverUrl"),
                Configuration.remote,
                Configuration.baseUrl);
    }

    private static void validateConfigure() {
        String runMode = System.getProperty("runMode", "local");
        boolean isRemote = "remote".equalsIgnoreCase(runMode);

        if (isBlank(Configuration.baseUrl)) {
            throw new IllegalStateException(msg("Configuration.baseUrl пустой после configureSelenoid()"));
        }
        if (isBlank(Configuration.browser)) {
            throw new IllegalStateException(msg("Configuration.browser пустой после configureSelenoid()"));
        }

        if (isRemote) {
            String remoteDriverUrl = System.getProperty("remoteDriverUrl");

            if (isBlank(remoteDriverUrl)) {
                throw new IllegalStateException(msg("runMode=remote, но не задан -DremoteDriverUrl"));
            }
            if (isBlank(Configuration.remote)) {
                throw new IllegalStateException(msg("runMode=remote, но Configuration.remote пустой"));
            }
        } else {
            if (!isBlank(Configuration.remote)) {
                throw new IllegalStateException(msg("runMode=local, но Configuration.remote НЕ пустой"));
            }
        }
    }

    private static String msg(String problem) {
        return "\n[SELENOID-GUARD] " + problem + "\n" +
                "runMode=" + System.getProperty("runMode", "local") + "\n" +
                "remoteDriverUrl=" + System.getProperty("remoteDriverUrl") + "\n" +
                "selenide.remote=" + System.getProperty("selenide.remote") + "\n" +
                "selenide.baseUrl=" + System.getProperty("selenide.baseUrl") + "\n" +
                "Configuration.remote=" + Configuration.remote + "\n" +
                "Configuration.baseUrl=" + Configuration.baseUrl + "\n" +
                "Configuration.browser=" + Configuration.browser + "\n" +
                "Configuration.browserVersion=" + Configuration.browserVersion + "\n" +
                "Configuration.timeout=" + Configuration.timeout + "\n" +
                "Configuration.pageLoadTimeout=" + Configuration.pageLoadTimeout + "\n";
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}