package helpers.junit.extension;

import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.opentest4j.TestAbortedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;

import static config.ConfigHelper.projectConfig;

public class RunTestOnPreprodOrStageOnlyExtension implements BeforeEachCallback, BeforeAllCallback {

    private final Logger log =
            LoggerFactory.getLogger(RunTestOnPreprodOrStageOnlyExtension.class);

    private static final Set<String> ALLOWED_ENVIRONMENTS = Set.of("preprod", "stage", "preprodCdpV2");

    private void checkEnvironment() {
        String environment = projectConfig().environment();

        if (!ALLOWED_ENVIRONMENTS.contains(environment)) {
            String message = "Тест должен запускаться только на preprod, stage ЕЦП или preprod Конструктора форм! "
                    + "Текущее окружение: " + environment;
            log.info(message);
            throw new TestAbortedException(message);
        }
    }

    @Override
    public void beforeEach(ExtensionContext context) {
        checkEnvironment();
    }

    @Override
    public void beforeAll(ExtensionContext context) {
        checkEnvironment();
    }
}

//    @Override
//    public void beforeEach(ExtensionContext context) {
//        String environment = projectConfig().environment();
//        if (!("preprod".equals(environment) || "stage".equals(environment))) {
//            {
//                String exceptionMessage = "Тест должен запускаться только на stage или preprod!";
//                log.info(exceptionMessage);
//                throw new TestAbortedException(exceptionMessage);
//            }
//        }
//    }
//
//    @Override
//    public void beforeAll(ExtensionContext context) {
//        String environment = projectConfig().environment();
//        if (!("preprod".equals(environment) || "stage".equals(environment))) {
//            String exceptionMessage = "Тест должен запускаться только на stage или preprod!";
//            log.info(exceptionMessage);
//            throw new TestAbortedException(exceptionMessage);
//        }
//    }
//
//    @Override
//    public void beforeEach(ExtensionContext context) {
//        String environment = projectConfig().environment();
//        if (!("preprodCdpV2".equals(environment))) {
//            {
//                String exceptionMessage = "Тест должен запускаться только на stage или preprod!";
//                log.info(exceptionMessage);
//                throw new TestAbortedException(exceptionMessage);
//            }
//        }
//    }
//
//    @Override
//    public void beforeAll(ExtensionContext context) {
//        String environment = projectConfig().environment();
//        if (!("preprodCdpV2".equals(environment))) {
//            String exceptionMessage = "Тест должен запускаться только на stage или preprod!";
//            log.info(exceptionMessage);
//            throw new TestAbortedException(exceptionMessage);
//        }
//    }
//}