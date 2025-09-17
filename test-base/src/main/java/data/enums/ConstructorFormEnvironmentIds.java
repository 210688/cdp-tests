package data.enums;

import java.util.Map;

import static helpers.EnvironmentHelper.*;

public class ConstructorFormEnvironmentIds {
    private static final Map<String, Map<String, Object>> ENVIRONMENT_VALUES = Map.of(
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
                    "USER_IDENTIFICATOR", "4038067d-d74d-4a21-b605-10f3b581661a",
                    "DEFAULT_FOLDER_AUTOTEST", 2729

            ),
            "PROD_CDP2", Map.of(
                    "USER_IDENTIFICATOR", "4038067d-d74d-4a21-b605-10f3b581661a",
                    "DEFAULT_FOLDER_AUTOTEST", 2715
            )
    );

    public static String getCurrentEnvironmentKey() {
        if (isStage()) return "STAGE";
        if (isPreprod()) return "PREPROD";
        if (isProd()) return "PROD";
        if (isPreprodCdpV2()) return "PREPROD_CDP2";
        if (isProdCdpV2()) return "PROD_CDP2";
        return "UNKNOWN_ENVIRONMENT";
    }

    public static Integer getId(String key) {
        String env = getCurrentEnvironmentKey();
        Map<String, Object> envMap = ENVIRONMENT_VALUES.get(env);
        if (envMap == null) {
            throw new IllegalStateException("Нет настроек для окружения: " + env);
        }
        Object value = envMap.get(key);
        if (value == null) {
            throw new IllegalArgumentException("Нет значения для ключа: " + key + " в окружении: " + env);
        }
        if (value instanceof Integer) {
            return (Integer) value;
        }
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Значение для ключа " + key + " не является числом: " + value);
            }
        }
        throw new IllegalArgumentException("Неподдерживаемый тип значения для ключа " + key + ": " + value.getClass());
    }

    public static String getStringValue(String key) {
        String env = getCurrentEnvironmentKey();
        Map<String, Object> envMap = ENVIRONMENT_VALUES.get(env);
        if (envMap == null) {
            throw new IllegalStateException("Нет настроек для окружения: " + env);
        }
        Object value = envMap.get(key);
        if (value == null) {
            throw new IllegalArgumentException("Нет значения для ключа: " + key + " в окружении: " + env);
        }
        if (value instanceof String) {
            return (String) value;
        }
        throw new IllegalArgumentException("Значение для ключа " + key + " не является строкой: " + value);
    }

}
