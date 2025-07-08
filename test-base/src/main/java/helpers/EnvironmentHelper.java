package helpers;

import static config.ConfigHelper.projectConfig;
import static helpers.EnvironmentHelper.Environment.*;

public class EnvironmentHelper {

    public enum Environment {
        STAGE, PREPROD, PROD
    }

    /**
     * Определяет текущее окружение на основе projectConfig().environment().
     * Бросает исключение, если окружение неизвестно.
     */
    public static Environment getCurrentEnvironment() {
        String environment = projectConfig().environment().toLowerCase();

        return switch (environment) {
            case "stage" -> STAGE;
            case "preprod" -> PREPROD;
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
}
