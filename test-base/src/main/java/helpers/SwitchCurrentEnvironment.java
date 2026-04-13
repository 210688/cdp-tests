package helpers;

import config.ConfigHelper;

import java.util.Arrays;
import java.util.stream.Collectors;

public class SwitchCurrentEnvironment {

    public enum Environment {
        PROD("prod"),
        PREPROD("preprod"),
        STAGE("stage"),
        PREPROD_CDP2("preprodcdpv2"),
        PROD_CDP2("prodcdpv2");

        private final String value;

        Environment(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static Environment from(String env) {
            if (env == null || env.isBlank()) {
                throw new IllegalArgumentException(
                        "Параметр environment не задан. Допустимые значения: [" + availableValues() + "]"
                );
            }

            String normalizedEnv = env.trim();

            for (Environment e : values()) {
                if (e.value.equalsIgnoreCase(normalizedEnv)) {
                    return e;
                }
            }

            throw new IllegalArgumentException(
                    "Неизвестное окружение: '" + env + "'. Допустимые значения: [" + availableValues() + "]"
            );
        }

        private static String availableValues() {
            return Arrays.stream(values())
                    .map(Environment::getValue)
                    .collect(Collectors.joining(", "));
        }
    }

    public static Environment getCurrentEnvironment() {
        return Environment.from(ConfigHelper.getEnvironment());
    }
}