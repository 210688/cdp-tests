package helpers;

import config.ConfigHelper;

public class SwitchCurrentEnvironment {

    public enum Environment {
        STAGE("stage"),
        PREPROD("preprod"),
        PROD("prod"),
        PREPROD_CDP2("preprodcdpv2"),
        PROD_CDP2("prodcdpv2");

        private final String value;

        Environment(String value) {
            this.value = value;
        }

        public static Environment from(String env) {
            for (Environment e : values()) {
                if (e.value.equalsIgnoreCase(env)) {
                    return e;
                }
            }
            throw new IllegalArgumentException("Неизвестное окружение: " + env);
        }
    }

    public static Environment getCurrentEnvironment() {
        return Environment.from(ConfigHelper.getEnvironment());
    }
}