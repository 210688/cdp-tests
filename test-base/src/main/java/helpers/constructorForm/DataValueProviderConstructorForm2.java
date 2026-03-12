package helpers.constructorForm;

import data.enums.constructorForm2.DataKey;
import helpers.SwitchCurrentEnvironment.Environment;
import utils.Resources;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;

import static helpers.SwitchCurrentEnvironment.getCurrentEnvironment;
import static utils.Resources.read;

public class DataValueProviderConstructorForm2 {

    private static final EnumMap<DataKey, String> PREPROD_VALUES = new EnumMap<>(DataKey.class);
    private static final EnumMap<DataKey, String> PROD_VALUES = new EnumMap<>(DataKey.class);

    static {
        PREPROD_VALUES.put(DataKey.MODEL_REQUEST, "filesForTests/constructor_form/constructorForm2/preprod/modelRequest.json");
        PREPROD_VALUES.put(DataKey.DICTIONARY_ID, "7955");
        PREPROD_VALUES.put(DataKey.USER_SCHEMA, "filesForTests/constructor_form/constructorForm2/preprod/user_schema.json");

        PROD_VALUES.put(DataKey.MODEL_REQUEST, "filesForTests/constructor_form/constructorForm2/prod/modelRequest.json");
        PROD_VALUES.put(DataKey.DICTIONARY_ID, "4055");
        PROD_VALUES.put(DataKey.USER_SCHEMA, "filesForTests/constructor_form/constructorForm2/prod/user_schema.json");

        validateCoverage(Environment.PREPROD_CDP2, PREPROD_VALUES);
        validateCoverage(Environment.PROD_CDP2, PROD_VALUES);

        validateAllFilesExist(Environment.PREPROD_CDP2, PREPROD_VALUES);
        validateAllFilesExist(Environment.PROD_CDP2, PROD_VALUES);
    }

    private static final Map<Environment, EnumMap<DataKey, String>> ENV_VALUES = Map.of(
            Environment.PREPROD_CDP2, PREPROD_VALUES,
            Environment.PROD_CDP2, PROD_VALUES
    );

    /**
     * Возвращаем содержимое json/resource по ключу, где значение в map — путь (String).
     */
    public static String json(DataKey key) {
        return read(getValue(key));
    }

    public static String path(DataKey key) {
        return getValue(key);
    }

    public static int intValue(DataKey key) {
        String value = getValue(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalStateException(
                    "Для ключа " + key + " ожидалось число, но лежит: '" + value + "'",
                    e
            );
        }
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
            String value = e.getValue();
            if (value == null) continue;

            //Проверяем только если файл содержит расширение json-файлы
            if (value.endsWith(".json")) {
                if (!Resources.exists(value)) {
                    throw new IllegalStateException("Файл не найден в resources для " + env
                            + ", key=" + e.getKey() + ", path=" + value);
                }
            }
        }
    }

    private static String getValue(DataKey key) {
        Environment env = getCurrentEnvironment();
        EnumMap<DataKey, String> values = ENV_VALUES.get(env);

        if (values == null) {
            throw new IllegalStateException(
                    "Поддерживаются только PREPROD_CDP2 и PROD_CDP2. Текущее: " + env
            );
        }

        String value = values.get(key);
        if (value == null) {
            throw new IllegalStateException(
                    "Не задано значение для ключа " + key + " в окружении " + env
            );
        }

        return value;
    }
}