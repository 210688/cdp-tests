package helpers;

import config.ConfigHelper;

public class SwitchCurrentEnvironment {

    public enum Environment {
        STAGE, PREPROD, PROD
    }

    public static Environment getCurrentEnvironment() {
        String environment = ConfigHelper.getEnvironment();

        return switch (environment.toLowerCase()) {
            case "stage" -> Environment.STAGE;
            case "preprod" -> Environment.PREPROD;
            case "prod" -> Environment.PROD;
            default -> throw new IllegalArgumentException("Неизвестное окружение: " + environment);
        };
    }
}
