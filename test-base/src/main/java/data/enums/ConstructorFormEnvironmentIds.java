package data.enums;

import java.util.Map;

import static helpers.EnvironmentHelper.*;

public class ConstructorFormEnvironmentIds {
    private static final Map<String, Map<String, Object>> ENV_CONFIG = Map.of(
            "STAGE", Map.of(
                    "DICT_ID", 5268,
                    "ADD_DICT_BUTTON_AND_REPORT", 5334
            ),
            "PREPROD", Map.of(
                    "DICT_ID", 2083,
                    "DICT_NUMERATION", 2026,
                    "DICT_LIMIT_CHARACTER", 2028,
                    "ADD_DICT_BUTTON_AND_REPORT", 2042,
                    "DICT_ADD_USER", 2046,
                    "CUT_ROWS", 2047,
                    "CONNECTION_DICTIONARY", 2063
            ),
            "PREPROD_CDP2", Map.of(
                    "USER_IDENTIFICATOR", "564aa035-479e-4ecd-ac77-bc668b1c9917",
                    "DEFAULT_FOLDER_AUTOTEST", 2729

            ),
            "PROD_CDP2", Map.of(
                    "USER_IDENTIFICATOR", "2c659d02-9eb0-42c0-ac87-4a23113cac63",
                    "DEFAULT_FOLDER_AUTOTEST", 2715
            )
    );

    public static String CURRENT_ENV =
            isStage() ? "STAGE" :
                    isPreprod() ? "PREPROD" :
                            isProd() ? "PROD" :
                                    isPreprodCdpV2() ? "PREPROD_CDP2" :
                                            isProdCdpV2() ? "PROD_CDP2" : "UNKNOWN";

    public static Integer getId(String key) {
        Object value = getValue(key);

        if (value instanceof Integer) {
            return (Integer) value;
        }
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        String.format("Значение для ключа '%s' не является числом: %s", key, value)
                );
            }
        }
        throw new IllegalArgumentException(
                String.format("Неподдерживаемый тип значения для ключа '%s': %s", key,
                        value.getClass().getSimpleName())
        );
    }

    public static String getStringValue(String key) {
        Object value = getValue(key);

        if (value instanceof String) {
            return (String) value;
        }
        if (value instanceof Integer) {
            return String.valueOf(value);
        }
        throw new IllegalArgumentException(
                String.format("Значение для ключа '%s' не является строкой: %s", key, value)
        );
    }

    private static Object getValue(String key) {
        Map<String, Object> config = ENV_CONFIG.get(CURRENT_ENV);
        if (config == null) {
            throw new IllegalStateException(
                    String.format("Нет настроек для окружения: %s", CURRENT_ENV)
            );
        }

        Object value = config.get(key);
        if (value == null) {
            throw new IllegalArgumentException(
                    String.format("Ключ '%s' не найден в окружении '%s'", key, CURRENT_ENV)
            );
        }
        return value;
    }
}