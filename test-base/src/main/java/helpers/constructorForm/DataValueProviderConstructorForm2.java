package helpers.constructorForm;

import data.enums.constructorForm2.DataKey;
import helpers.SwitchCurrentEnvironment.Environment;
import utils.Resources;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;

import static helpers.SwitchCurrentEnvironment.getCurrentEnvironment;

public class DataValueProviderConstructorForm2 {

    private static final EnumMap<DataKey, String> PREPROD_VALUES = new EnumMap<>(DataKey.class);
    private static final EnumMap<DataKey, String> PROD_VALUES = new EnumMap<>(DataKey.class);

    static {
        PREPROD_VALUES.put(DataKey.USER_ROLES, "filesForTests/constructor_form/constructorForm2/preprod/modelRequest.json");
        PROD_VALUES.put(DataKey.USER_ROLES, "filesForTests/userForRoles/prod/userRoles.json");

        validateCoverage(Environment.PREPROD_CDP2, PREPROD_VALUES);
        validateCoverage(Environment.PROD_CDP2, PROD_VALUES);

        validateAllFilesExist(Environment.PREPROD_CDP2, PREPROD_VALUES);
        validateAllFilesExist(Environment.PROD_CDP2, PROD_VALUES);
    }

    private static final Map<Environment, EnumMap<DataKey, String>> ENV_VALUES = Map.of(
            Environment.PREPROD_CDP2, PREPROD_VALUES,
            Environment.PROD_CDP2, PROD_VALUES
    );

    public static String json(DataKey key) {
        Environment env = getCurrentEnvironment();

        EnumMap<DataKey, String> values = ENV_VALUES.get(env);
        if (values == null) {
            throw new IllegalStateException("Поддерживаются только PREPROD_CDP2 и PROD_CDP2. Текущее: " + env);
        }

        String path = values.get(key);
        if (path == null) {
            throw new IllegalStateException("Не задан путь для ключа " + key + " в окружении " + env);
        }

        return Resources.read(path);
    }

    private static void validateCoverage(Environment env, EnumMap<DataKey, String> values) {
        EnumSet<DataKey> missing = EnumSet.allOf(DataKey.class);
        missing.removeAll(values.keySet());
        if (!missing.isEmpty()) {
            throw new IllegalStateException("Не заполнены DataKey для " + env + ": " + missing);
        }
    }

    private static void validateAllFilesExist(Environment env, EnumMap<DataKey, String> values) {
        for (Map.Entry<DataKey, String> e : values.entrySet()) {
            if (!Resources.exists(e.getValue())) {
                throw new IllegalStateException("Файл не найден в resources для " + env + ", key=" + e.getKey()
                        + ", path=" + e.getValue());
            }
        }
    }
}