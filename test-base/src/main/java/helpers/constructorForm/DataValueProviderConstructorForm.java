package helpers.constructorForm;

import data.enums.constructorForm2.DataKey;
import helpers.SwitchCurrentEnvironment.Environment;
import utils.ClasspathResources;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;

import static helpers.SwitchCurrentEnvironment.getCurrentEnvironment;

public class DataValueProviderConstructorForm {
    private static final EnumMap<DataKey, String> PREPROD_CDP2_VALUES = new EnumMap<>(DataKey.class);
    private static final EnumMap<DataKey, String> PROD_CDP2_VALUES = new EnumMap<>(DataKey.class);

    static {
        PREPROD_CDP2_VALUES.put(DataKey.MODEL_REQUEST, "filesForTests/constructor_form/constructorForm2/preprod/modelRequest.json");
        PREPROD_CDP2_VALUES.put(DataKey.VALIDATE_SCHEMA_CHANGE_REPORT, "filesForTests/constructor_form/preprod/report_change_schema.json");
        PREPROD_CDP2_VALUES.put(DataKey.DICTIONARY_ID, "7955");
        PREPROD_CDP2_VALUES.put(DataKey.USER_IDENTIFICATOR, "2858aead-d23b-4971-83d9-5a30050990df");
        PREPROD_CDP2_VALUES.put(DataKey.VALIDATE_SCHEMA_INDICATOR, "filesForTests/constructor_form/indicator/preprod/indicator_shablon.json");


        PROD_CDP2_VALUES.put(DataKey.MODEL_REQUEST, "filesForTests/constructor_form/constructorForm2/prod/modelRequest.json");
        PROD_CDP2_VALUES.put(DataKey.VALIDATE_SCHEMA_CHANGE_REPORT, "filesForTests/constructor_form/constructorForm2/prod/modelRequest.json");
        PROD_CDP2_VALUES.put(DataKey.DICTIONARY_ID, "4055");
        PROD_CDP2_VALUES.put(DataKey.USER_IDENTIFICATOR, "e896c066-1c70-49c6-95e3-108f3973e291");
        PROD_CDP2_VALUES.put(DataKey.VALIDATE_SCHEMA_INDICATOR, "filesForTests/constructor_form/indicator/prod/indicator_shablon.json");

        validateCoverage(Environment.PREPROD_CDP2, PREPROD_CDP2_VALUES);
        validateCoverage(Environment.PROD_CDP2, PROD_CDP2_VALUES);
    }

    private static final Map<Environment, EnumMap<DataKey, String>> ENV_VALUES = Map.of(
            Environment.PREPROD_CDP2, PREPROD_CDP2_VALUES,
            Environment.PROD_CDP2, PROD_CDP2_VALUES
    );

    public static String jsonShablon(DataKey key) {
        Environment env = getCurrentEnvironment();
        EnumMap<DataKey, String> values = ENV_VALUES.get(env);

        if (values == null) {
            throw new IllegalStateException(
                    "Поддерживаются только PREPROD_CDP2 и PROD_CDP2. Текущее: " + env
            );
        }

        String path = values.get(key);
        if (path == null) {
            throw new IllegalStateException(
                    "Не задан путь для ключа " + key + " в окружении " + env
            );
        }

        if (!path.endsWith(".json")) {
            throw new IllegalStateException(
                    "Для ключа " + key + " ожидался путь к json, но лежит: " + path
            );
        }

        if (!ClasspathResources.exists(path)) {
            throw new IllegalStateException(
                    "Файл не найден в resources для " + env + ", key=" + key + ", path=" + path
            );
        }

        return ClasspathResources.readAsString(path);
    }

    public static int intValue(DataKey key) {
        Environment env = getCurrentEnvironment();
        EnumMap<DataKey, String> values = ENV_VALUES.get(env);

        if (values == null) {
            throw new IllegalStateException("Поддерживаются только PREPROD_CDP2 и PROD_CDP2. Текущее: " + env);
        }

        String value = values.get(key);
        if (value == null) {
            throw new IllegalStateException("Не задано значение для ключа " + key);
        }

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalStateException(
                    "Для ключа " + key + " ожидалось число, но лежит: '" + value + "'", e
            );
        }
    }

    public static String stringValue(DataKey key) {
        Environment env = getCurrentEnvironment();
        EnumMap<DataKey, String> values = ENV_VALUES.get(env);

        if (values == null) {
            throw new IllegalStateException("Поддерживаются только PREPROD_CDP2 и PROD_CDP2. Текущее: " + env);
        }

        String value = values.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Не задано значение для ключа " + key + " в окружении " + env
            );
        }

        return value;
    }

    private static void validateCoverage(Environment env, EnumMap<DataKey, String> values) {
        EnumSet<DataKey> missing = EnumSet.allOf(DataKey.class);
        missing.removeAll(values.keySet());

        if (!missing.isEmpty()) {
            throw new IllegalStateException(
                    "Не заполнены DataKey для " + env + ": " + missing
            );
        }
    }
}