package helpers;

import static config.ConfigHelper.projectConfig;
import static helpers.EnvironmentHelper.Environment.*;

public class EnvironmentHelper {

    public enum Environment {
        STAGE, PREPROD, PROD, PREPRODCDPV2, PRODCDPV2
    }

    /**
     * Определяет текущее окружение на основе projectConfig().environment().
     * Бросает исключение, если окружение неизвестно.
     */
    public static Environment getCurrentEnvironment() {
        String environment = projectConfig().environment();

        return switch (environment) {
            case "stage" -> STAGE;
            case "preprod" -> PREPROD;
            case "preprodCdpV2" -> PREPRODCDPV2;
            case "prodCdpV2" -> PRODCDPV2;
            case "prod" -> PROD;
            default -> throw new IllegalArgumentException("Неизвестное окружение: " + environment);
        };
    }

    /**
     * Удобные методы-флаги
     */

    public static boolean isStage() {
        return getCurrentEnvironment() == Environment.STAGE;
    }

    public static boolean isPreprod() {
        return getCurrentEnvironment() == Environment.PREPROD;
    }

    public static boolean isProd() {
        return getCurrentEnvironment() == Environment.PROD;
    }

    public static boolean isPreprodCdpV2() {
        return getCurrentEnvironment() == PREPRODCDPV2;
    }

    public static boolean isProdCdpV2() {
        return getCurrentEnvironment() == Environment.PRODCDPV2;
    }

}
