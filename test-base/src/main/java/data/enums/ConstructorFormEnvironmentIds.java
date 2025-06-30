package data.enums;

import java.util.Map;

import static helpers.EnvironmentHelper.isPreprod;
import static helpers.EnvironmentHelper.isStage;
import static helpers.EnvironmentHelper.isProd;

public class ConstructorFormEnvironmentIds {
    private static final Map<String, Map<String, Integer>> ENVIRONMENT_VALUES = Map.of(
            "STAGE", Map.of(
                    "DICT_ID", 5268
            ),
            "PREPROD", Map.of(
                    "DICT_ID", 2020
            ),
            "PROD", Map.of(
                    "DICT_ID", 35874
            )
    );

    public static String getCurrentEnvironmentKey() {
        if (isStage()) return "STAGE";
        if (isPreprod()) return "PREPROD";
        if (isProd()) return "PROD";
        return "UNKNOWN_ENVIRONMENT";
    }

    public static Integer getId(String key) {
        String env = getCurrentEnvironmentKey();
        Map<String, Integer> envMap = ENVIRONMENT_VALUES.get(env);
        if (envMap == null) {
            throw new IllegalStateException("Нет настроек для окружения: " + env);
        }
        Integer value = envMap.get(key);
        if (value == null) {
            throw new IllegalArgumentException("Нет значения для ключа: " + key + " в окружении: " + env);
        }
        return value;
    }
}
