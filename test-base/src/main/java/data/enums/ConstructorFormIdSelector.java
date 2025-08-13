package data.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

import static config.ConfigHelper.projectConfig;

public class ConstructorFormIdSelector {
    private static final Logger logger = LoggerFactory.getLogger(ConstructorFormIdSelector.class);

    public enum FormIdKey {
        USER_IDENTIFICATOR,
        // Добавляй другие ключи по мере необходимости
        // FORM_TEMPLATE_ID, DICT_FOLDER_ID и т.д.
    }

    private enum Environment {
        STAGE, PREPROD, PROD, PREPROD_CDP_2, PROD_CDP_2
    }

    private static final Map<Environment, Map<FormIdKey, String>> ENVIRONMENT_ID_VALUES = Map.of(
            Environment.STAGE, createStageValues(),
            Environment.PREPROD, createPreProdValues(),
            Environment.PROD, createProdValues(),
            Environment.PREPROD_CDP_2, createPreprodCdp2Values(),
            Environment.PROD_CDP_2, createProdCdp2Values()
    );

    static {
        validateAllKeysPresent();
    }

    public static String getIdValueCf(FormIdKey key) {
        String envName = projectConfig().environment();

        Environment env;
        try {
            env = Environment.valueOf(envName);
        } catch (IllegalArgumentException e) {
            String errorMsg = "Неизвестное окружение: " + envName;
            logger.error(errorMsg);
            throw new IllegalStateException(errorMsg, e);
        }

        Map<FormIdKey, String> values = ENVIRONMENT_ID_VALUES.get(env);
        if (values == null || values.isEmpty()) {
            String errorMsg = "Значения ID не заданы для окружения: " + env;
            logger.error(errorMsg);
            throw new IllegalStateException(errorMsg);
        }

        String value = values.get(key);
        if (value == null || value.isBlank()) {
            String errorMsg = "Ключ '" + key + "' отсутствует или пуст в окружении: " + env;
            logger.error(errorMsg);
            throw new IllegalStateException(errorMsg);
        }

        return value;
    }

    private static Map<FormIdKey, String> createStageValues() {
        return Map.of(
                FormIdKey.USER_IDENTIFICATOR, "63ed255c-94e3-1412890b0"
        );
    }

    private static Map<FormIdKey, String> createPreProdValues() {
        return Map.of(
                FormIdKey.USER_IDENTIFICATOR, "0616e87-fae6f52a99c1"
        );
    }

    private static Map<FormIdKey, String> createProdValues() {
        return Map.of(
                FormIdKey.USER_IDENTIFICATOR, "prod-id-example"
        );
    }

    private static Map<FormIdKey, String> createPreprodCdp2Values() {
        return Map.of(
                FormIdKey.USER_IDENTIFICATOR, "4038067d-d74d-4a21-b605-10f3b581661a"
        );
    }

    private static Map<FormIdKey, String> createProdCdp2Values() {
        return Map.of(
                FormIdKey.USER_IDENTIFICATOR, "prod-cdp2-id-example"
        );
    }

    private static void validateAllKeysPresent() {
        for (Environment env : Environment.values()) {
            Map<FormIdKey, String> values = ENVIRONMENT_ID_VALUES.get(env);
            if (values == null) {
                throw new IllegalStateException("Окружение " + env + " не содержит конфигурации ID");
            }

            for (FormIdKey key : FormIdKey.values()) {
                if (!values.containsKey(key)) {
                    throw new IllegalStateException("Ключ " + key + " отсутствует в окружении " + env);
                }
                if (values.get(key) == null) {
                    throw new IllegalStateException("Ключ " + key + " в окружении " + env + " содержит null");
                }
            }
        }
        logger.info("Валидация конфигурации ID по окружениям прошла успешно");
    }
}






































    /*private static final Logger logger = LoggerFactory.getLogger(ConstructorFormIdSelector.class);

    private static final String DICT_BUTTON_AND_REPORT_FORM_ID = "DICT_BUTTON_AND_REPORT_FORM_ID";
    private static final String IMAGE = "IMAGE";
    private static final String DOCUMENT = "DOCUMENT";
    private static final String FOLDER_TO_AUTOTEST = "FOLDER_TO_AUTOTEST";

    private enum Environment {
        STAGE, PREPROD, PROD, PREPROD_CDP_2, PROD_CDP_2
    }

    private static final Map<Environment, Map<String, String>> ENVIRONMENT_ID_VALUES = Map.of(
            Environment.STAGE, createStageValues(),
            Environment.PREPROD, createPreProdValues(),
            Environment.PROD, createEmptyValues(),
            Environment.PREPROD_CDP_2, createEmptyValues(),
            Environment.PROD_CDP_2, createEmptyValues()
    );

    public static String getIdValueCf(String key) {
        String envName = projectConfig().environment();

        Environment env;
        try {
            env = Environment.valueOf(envName.toUpperCase());
        } catch (IllegalArgumentException e) {
            logger.error("Неизвестное окружение: {}", envName);
            return "Окружение отсутствует";
        }

        Map<String, String> values = ENVIRONMENT_ID_VALUES.get(env);
        if (values == null || values.isEmpty()) {
            logger.error("Значения ID не заданы для окружения: {}", env);
            return "Значения для окружения отсутствуют";
        }

        return Optional.ofNullable(values.get(key))
                .orElseGet(() -> {
                    logger.warn("Ключ '{}' отсутствует в окружении '{}'", key, env);
                    return "Key отсутствует";
                });
    }

    private static Map<String, String> createStageValues() {
        return Map.of(
                DICT_BUTTON_AND_REPORT_FORM_ID, "63ed255c-94e3-1412890b0"
        );
    }

    private static Map<String, String> createPreProdValues() {
        return Map.of(
                DICT_BUTTON_AND_REPORT_FORM_ID, "0616e87-fae6f52a99c1"
        );
    }

    private static Map<String, String> createEmptyValues() {
        return Map.of(
                DICT_BUTTON_AND_REPORT_FORM_ID, ""
        );
    }*/