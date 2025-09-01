package helpers;

import config.ConfigHelper;

public class SwitchCurrentEnvironment {

    public enum Environment {
        STAGE, PREPROD, PROD, PREPRODCDP2, PRODCDP2
    }

    public static Environment getCurrentEnvironment() {
        String environment = ConfigHelper.getEnvironment();

        return switch (environment.toLowerCase()) {
            case "stage" -> Environment.STAGE;
            case "preprod" -> Environment.PREPROD;
            case "prod" -> Environment.PROD;
            case "preprodCdpV2" -> Environment.PREPRODCDP2;
            case "prodCdpV2" -> Environment.PRODCDP2;
            default -> throw new IllegalArgumentException("Неизвестное окружение: " + environment);
        };
    }
}
