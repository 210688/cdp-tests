package data.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

import static config.ConfigHelper.projectConfig;

public class CFGetFormIdFromEnv {
    private static final Logger logger = LoggerFactory.getLogger(CFGetFormIdFromEnv.class);

    private static final String DICT_BUTTON_AND_REPORT_FORM_ID = "DICT_BUTTON_AND_REPORT_FORM_ID";
    private static final String IMAGE = "IMAGE";
    private static final String DOCUMENT = "DOCUMENT";
    private static final String FOLDER_TO_AUTOTEST = "FOLDER_TO_AUTOTEST";

    private enum Environment {
        STAGE, PREPROD, PROD
    }

    private static final Map<Environment, Map<String, String>> environmentIdValues = new HashMap<>();

    static {
        environmentIdValues.put(Environment.STAGE, createStageValues());
        environmentIdValues.put(Environment.PREPROD, createPreProdValues());
        environmentIdValues.put(Environment.PROD, createProdValues());
    }

    public static Map<String, String> createStageValues() {
        Map<String, String> values = new HashMap<>();
        values.put(DICT_BUTTON_AND_REPORT_FORM_ID, "63ed255c-94e3-40c9-a9ff-54d1412890b0");
        return Map.copyOf(values);
    }

    public static Map<String, String> createPreProdValues() {
        Map<String, String> values = new HashMap<>();
        values.put(DICT_BUTTON_AND_REPORT_FORM_ID, "0616e874-7bb2-4fa8-80f7-fae6f52a99c1");
        values.put(IMAGE, "2dc91d0b-ffe3-43e5-997f-211efdd76207");
        values.put(DOCUMENT, "f89e872d-1ede-477a-9b65-8b5d5e816491");
        values.put(FOLDER_TO_AUTOTEST, "2076");

        return Map.copyOf(values);
    }

    public static Map<String, String> createProdValues() {
        Map<String, String> values = new HashMap<>();
        values.put(DICT_BUTTON_AND_REPORT_FORM_ID, "");
        return Map.copyOf(values);
    }

    public static String getIdValueCf(String key) {
        String env = projectConfig().environment();
        Environment environment;

        try {
            environment = Environment.valueOf(env.toUpperCase());
        } catch (IllegalArgumentException e) {
            logger.error("Неизвестное окружение: {}", env);
            return "Окружение отсутствует";
        }

        Map<String, String> values = environmentIdValues.get(environment);

        if (values == null) {
            logger.error("Не найдены значения для окружения: {}", environment);
            return "Значения для окружения отсутствуют";
        }

        String value = values.get(key);
        if (value == null) {
            logger.warn("Ключ '{}' отсутствует в окружении '{}'", key, environment);
            return "Key отсутствует";
        }

        return value;
    }
}



