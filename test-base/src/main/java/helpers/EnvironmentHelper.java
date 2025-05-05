package helpers;

import static config.ConfigHelper.projectConfig;

public class EnvironmentHelper {

    public enum Environment {
        STAGE, PREPROD, PROD
    }

    public static Environment getCurrentEnvironment() {
        String environment = projectConfig().environment();

        return switch (environment.toLowerCase()) {
            case "preprod" -> Environment.PREPROD;
            case "prod" -> Environment.PROD;
            default -> Environment.STAGE;
        };
    }

    public static final Boolean IS_STAGE = getCurrentEnvironment() == Environment.STAGE;
    public static final Boolean IS_PREPROD = getCurrentEnvironment() == Environment.PREPROD;
    public static final Boolean IS_PROD = getCurrentEnvironment() == Environment.PROD;
}
