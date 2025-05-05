package helpers;

import helpers.SwitchCurrentEnvironment.Environment;

import java.util.Map;

import static helpers.SwitchCurrentEnvironment.Environment.*;
import static helpers.SwitchCurrentEnvironment.Environment.STAGE;
import static helpers.SwitchCurrentEnvironment.getCurrentEnvironment;

public class DataValueProvider {
    private static final Map<String, String> stageValues = Map.of(
            "USER_ROLES", "filesForTests/userForRoles/stage/userRoles.json",
            "LIST_OBJECT_PLATFORM", "filesForTests/listObjectPlatform/stage/listObject.json"
    );

    private static final Map<String, String> preprodValues = Map.of(
            "USER_ROLES", "filesForTests/userForRoles/preprod/userRoles.json",
            "LIST_OBJECT_PLATFORM", "filesForTests/listObjectPlatform/preprod/listObject.json"
    );

    private static final Map<String, String> prodValues = Map.of(
            "USER_ROLES", "filesForTests/userForRoles/prod/userRoles.json",
            "LIST_OBJECT_PLATFORM", "filesForTests/listObjectPlatform/prod/listObject.json"
    );

    private static final  Map<Environment, Map<String, String>> ENV_VALUES = Map.of(
            STAGE, stageValues,
            PREPROD, preprodValues,
            PROD, prodValues
    );

    public static String getDataValues(String key) {
        Environment env = getCurrentEnvironment();
        Map<String, String> values = ENV_VALUES.get(env);

        if (values == null || !values.containsKey(key)) {
            throw new IllegalArgumentException("Ключ " + key + " не найден для окружения " + env);
        }

        return values.get(key);
    }
}
