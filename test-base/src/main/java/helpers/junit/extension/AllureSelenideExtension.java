package helpers.junit.extension;

import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicBoolean;

public class AllureSelenideExtension implements BeforeAllCallback, AfterAllCallback {

    private static final Logger LOG = LoggerFactory.getLogger(AllureSelenideExtension.class);
    private static final AtomicBoolean installed = new AtomicBoolean(false);
    private static final String LISTENER_NAME = "allure";

    @Override
    public void beforeAll(ExtensionContext context) {
        if (!installed.compareAndSet(false, true)) return;

        SelenideLogger.addListener(LISTENER_NAME, new AllureSelenide()
                .savePageSource(false)
                .screenshots(false)
                .includeSelenideSteps(true)
        );

        LOG.info("[ALLURE] Selenide listener инициализирован");
    }

    @Override
    public void afterAll(ExtensionContext context) {
        if (installed.compareAndSet(true, false)) {
            SelenideLogger.removeListener(LISTENER_NAME);
            LOG.info("[ALLURE] Selenide listener удален");
        }
    }
}