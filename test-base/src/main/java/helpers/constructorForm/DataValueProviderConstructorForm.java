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
        PREPROD_CDP2_VALUES.put(DataKey.DICTIONARY_ID, "7955");


        PROD_CDP2_VALUES.put(DataKey.MODEL_REQUEST, "filesForTests/constructor_form/constructorForm2/prod/modelRequest.json");
        PROD_CDP2_VALUES.put(DataKey.DICTIONARY_ID, "4055");


        // --- PREPROD ---
        // PREPROD_CDP2_VALUES.put(DataKey.SOME_KEY, "path/to/file.json");

        // --- PROD ---
        // PROD_CDP2_VALUES.put(DataKey.SOME_KEY, "path/to/file.json");

        validateCoverage(Environment.PREPROD_CDP2, PREPROD_CDP2_VALUES);
        validateCoverage(Environment.PROD_CDP2, PROD_CDP2_VALUES);

        validateAllFilesExist(Environment.PREPROD_CDP2, PREPROD_CDP2_VALUES);
        validateAllFilesExist(Environment.PROD_CDP2, PROD_CDP2_VALUES);
    }

    private static final Map<Environment, EnumMap<DataKey, String>> ENV_VALUES = Map.of(
            Environment.PREPROD_CDP2, PREPROD_CDP2_VALUES,
            Environment.PROD_CDP2, PROD_CDP2_VALUES
    );

    /**
     * Возвращает содержимое json/resource по ключу,
     * где значение в map — путь (String).
     */
    public static String json(DataKey key) {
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

        return ClasspathResources.readAsString(path);
    }

    public static int intValue(DataKey key) {
        Environment env = getCurrentEnvironment();
        EnumMap<DataKey, String> values = ENV_VALUES.get(env);

        if (values == null) {
            throw new IllegalStateException(
                    "Поддерживаются только PREPROD_CDP2 и PROD_CDP2. Текущее: " + env
            );
        }

        String v = values.get(key);
        if (v == null) {
            throw new IllegalStateException(
                    "Не задано значение для ключа " + key + " в окружении " + env
            );
        }

        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException e) {
            throw new IllegalStateException(
                    "Для ключа " + key + " ожидалось число, но лежит: '" + v + "' (env=" + env + ")",
                    e
            );
        }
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

    private static void validateAllFilesExist(Environment env, EnumMap<DataKey, String> values) {
        for (Map.Entry<DataKey, String> e : values.entrySet()) {
            String value = e.getValue();

            if (value == null) {
                continue;
            }

            // Проверяем только json-файлы
            if (value.endsWith(".json") && !ClasspathResources.exists(value)) {
                throw new IllegalStateException(
                        "Файл не найден в resources для " + env +
                                ", key=" + e.getKey() +
                                ", path=" + value
                );
            }
        }
    }
}