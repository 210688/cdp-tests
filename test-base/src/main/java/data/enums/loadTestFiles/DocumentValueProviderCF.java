package data.enums.loadTestFiles;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

import static helpers.EnvironmentHelper.*;
import static java.util.Collections.emptyMap;


public class DocumentValueProviderCF {
    private static final Logger logger = LoggerFactory.getLogger(DocumentValueProviderCF.class);
    private static final String DEFAULT_KEY_VALUE = "DEFAULT_KEY_VALUE";

    private static final Map<String, Map<String, String>> documentValuesMap = new HashMap<>();
    private static String loggedEnvironment = null;

    static {
        Map<String, String> stageValues = new HashMap<>();
        stageValues.put("ADD_FORM_BUTTON_DOCUMENT", "");
        documentValuesMap.put("STAGE", stageValues);

        Map<String, String> preProdValues = new HashMap<>();
        preProdValues.put("ADD_FORM_BUTTON_DOCUMENT", "filesForTests/constructor_form/add_button_in_form/preprod/form-template.json");
        preProdValues.put("ADD_CONNECTION_IN_EXTERNAL_DICTIONARY", "filesForTests/constructor_form/add_connection/preprod/form-template.json");
        preProdValues.put("CONNECTION_RESPONSE", "filesForTests/constructor_form/add_connection/response_templates/preprod/response.json");
        documentValuesMap.put("PREPROD", preProdValues);


        Map<String, String> prodValues = new HashMap<>();
        prodValues.put("REPORTER_V1_MORPHER_GET_DECLINATION_REQUEST", "filesForTests/reporter/v1_morpher_get_declination/request/request.json");
        documentValuesMap.put("STAGE", stageValues);
        documentValuesMap.put("PREPROD", preProdValues);
        documentValuesMap.put("PROD", prodValues);
    }

    public static String getDocumentValueCF(String key) {
        String environmentKey = getCurrentEnvironmentKey();
        return documentValuesMap.getOrDefault(environmentKey, emptyMap())
                .getOrDefault(key, DEFAULT_KEY_VALUE);
    }

    private static String getCurrentEnvironmentKey() {
        if (isStage()) {
            logOnce("STAGE");
            return "STAGE";
        } else if (isPreprod()) {
            logOnce("PREPROD");
            return "PREPROD";
        } else if (isProd()) {
            logOnce("PROD");
            return "PROD";
        }

        if (loggedEnvironment == null) {
            logger.warn("Неизвестное окружение, возвращаем значение по умолчанию.");
            loggedEnvironment = "UNKNOWN_ENVIRONMENT";
        }
        return "UNKNOWN_ENVIRONMENT";
    }

    private static void logOnce(String environment) {
        if (!environment.equals(loggedEnvironment)) {
            logger.info("Текущее окружение: {}", environment);
            loggedEnvironment = environment;
        }
    }
}
