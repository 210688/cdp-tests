package helper.junit;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static helper.AllureAttachments.attachPageSource;
import static helper.AllureAttachments.attachScreenshot;

public class CustomListener implements TestWatcher {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomListener.class);

    @Override
    public void testFailed(ExtensionContext context, Throwable throwable) {
        attachScreenshot("Failed screenshot");
        attachPageSource();
        closeWebDriver();
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        closeWebDriver();
    }
}

