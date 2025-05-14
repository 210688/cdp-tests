package helpers.junit;

import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.opentest4j.TestAbortedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static config.ConfigHelper.projectConfig;

public class RunTestOnPreprodOrStageOnlyExtension implements BeforeEachCallback, BeforeAllCallback {

    private final Logger log = LoggerFactory.getLogger(RunTestOnPreprodOrStageOnlyExtension.class);

    @Override
    public void beforeEach(ExtensionContext context) {
        String environment = projectConfig().environment();
        if (!("preprod".equals(environment) || "stage".equals(environment))) {
            {
                String exceptionMessage = "Тест должен запускаться только на stage или preprod!";
                log.info(exceptionMessage);
                throw new TestAbortedException(exceptionMessage);
            }
        }
    }

    @Override
    public void beforeAll(ExtensionContext context) {
        String environment = projectConfig().environment();
        if (!("preprod".equals(environment) || "stage".equals(environment))) {
            String exceptionMessage = "Тест должен запускаться только на stage или preprod!";
            log.info(exceptionMessage);
            throw new TestAbortedException(exceptionMessage);
        }
    }
}
