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
        stageValues.put("CONNECTION_RESPONSE", "filesForTests/constructor_form/add_connection/prod/addConnectionExternalDictionaryShablon.json");
        documentValuesMap.put("STAGE", stageValues);

        Map<String, String> preProdValues = new HashMap<>();
        preProdValues.put("ADD_FORM_BUTTON_DOCUMENT", "filesForTests/constructor_form/add_button_in_form/preprod/form-template.json");
        preProdValues.put("ADD_CONNECTION_IN_EXTERNAL_DICTIONARY", "filesForTests/constructor_form/add_connection/preprod/form-template.json");
        preProdValues.put("CONNECTION_RESPONSE", "filesForTests/constructor_form/add_connection/prod/addConnectionExternalDictionaryShablon.json");
        documentValuesMap.put("PREPROD", preProdValues);

        Map<String, String> preprodCdpV2Values = new HashMap<>();
        preprodCdpV2Values.put("ADD_FORM_BUTTON_DOCUMENT", "filesForTests/constructor_form/form-template.json");
        preprodCdpV2Values.put("MODEL_DICTIONARY_SHABLON", "filesForTests/constructor_form/objectShablon/base-dictionary.json");
        preprodCdpV2Values.put("MODEL_DICTIONARY_SHABLON_ADD_ATTRIBUTES", "filesForTests/constructor_form/preprod/base-dictionary-attributes.json");
        preprodCdpV2Values.put("MODEL_REPORT_SHABLON", "filesForTests/constructor_form/preprod/modelObjectReport.json");
        preprodCdpV2Values.put("MODEL_REPORT_SHABLON_FROM_FILTER", "filesForTests/constructor_form/preprod/report/report_filter.json");
        preprodCdpV2Values.put("MODEL_DICTIONARY_SHABLON_ATTRIBUTE", "filesForTests/constructor_form/objectShablon/modeObjectDictionaryAttribute.json");
        preprodCdpV2Values.put("MODEL_FORM_SHABLON", "filesForTests/constructor_form/objectShablon/modelObjectForm.json");
        preprodCdpV2Values.put("MODEL_FORM_ADD_SOURCE", "filesForTests/constructor_form/preprod/addSource.json");
        preprodCdpV2Values.put("MODEL_EXTERNAL_DICTIONARY_SHABLON", "filesForTests/constructor_form/preprod/external_dictionary_base_shablon.json");
        preprodCdpV2Values.put("ATTRIBUTE_SHABLON", "filesForTests/constructor_form/objectShablon/attributeShablon.json");
        preprodCdpV2Values.put("IMAGE", "ea055f97-82f2-467d-a51c-0eca09aefa39");
        preprodCdpV2Values.put("USER_INFO_BY_ID", "filesForTests/constructor_form/userInfoById/preprodCdp2/userInfo.json");
        preprodCdpV2Values.put("CONNECTION_RESPONSE", "filesForTests/constructor_form/add_connection/preprod/addConnectionExternalDictionaryShablon.json");
        preprodCdpV2Values.put("USER_ROLES", "filesForTests/constructor_form/preprod/user_roles_from_user.json");
        preprodCdpV2Values.put("VALIDATE_SCHEMA", "filesForTests/constructor_form/preprod/validate_schema.json");
        preprodCdpV2Values.put("VALIDATE_SCHEMA_REPORT", "filesForTests/constructor_form/preprod/validate_schema_report.json");
        preprodCdpV2Values.put("VALIDATE_SCHEMA_COMPOSITE_FILTER", "filesForTests/constructor_form/preprod/validate_schema_composite_filters.json");
        preprodCdpV2Values.put("VALIDATE_SCHEMA_CHANGE_REPORT", "filesForTests/constructor_form/preprod/report_change_schema.json");
        preprodCdpV2Values.put("NUMBERING", "filesForTests/constructor_form/numbering/returnOrHidingNumber.json");
        preprodCdpV2Values.put("ADD_FILTERS_AND", "filesForTests/constructor_form/report/preprod/addFiltersAnd.json");
        preprodCdpV2Values.put("VALIDATE_SCHEMA_INDICATOR", "filesForTests/constructor_form/indicator/preprod/indicator_shablon.json");
        documentValuesMap.put("PREPRODCDPV2", preprodCdpV2Values);

        Map<String, String> prodCdpV2Values = new HashMap<>();
        prodCdpV2Values.put("MODEL_DICTIONARY_SHABLON", "filesForTests/constructor_form/objectShablon/base-dictionary.json");
        prodCdpV2Values.put("MODEL_DICTIONARY_SHABLON_ADD_ATTRIBUTES", "filesForTests/constructor_form/prod/base-dictionary-attributes.json");
        prodCdpV2Values.put("MODEL_DICTIONARY_SHABLON_ATTRIBUTE", "filesForTests/constructor_form/objectShablon/modeObjectDictionaryAttribute.json");
        prodCdpV2Values.put("MODEL_FORM_SHABLON", "filesForTests/constructor_form/objectShablon/modelObjectForm.json");
        prodCdpV2Values.put("MODEL_REPORT_SHABLON", "filesForTests/constructor_form/prod/modelObjectReport.json");
        prodCdpV2Values.put("MODEL_REPORT_SHABLON_FROM_FILTER", "filesForTests/constructor_form/preprod/report/report_filter.json");
        prodCdpV2Values.put("MODEL_FORM_ADD_SOURCE", "filesForTests/constructor_form/prod/addSource.json");
        prodCdpV2Values.put("MODEL_EXTERNAL_DICTIONARY_SHABLON", "filesForTests/constructor_form/prod/external_dictionary_base_shablon.json");
        prodCdpV2Values.put("ATTRIBUTE_SHABLON", "filesForTests/constructor_form/objectShablon/attributeShablon.json");
        prodCdpV2Values.put("CONNECTION_RESPONSE", "filesForTests/constructor_form/add_connection/prod/addConnectionExternalDictionaryShablon.json");
        prodCdpV2Values.put("USER_ROLES", "filesForTests/constructor_form/prod/user_roles_from_user.json");
        prodCdpV2Values.put("VALIDATE_SCHEMA", "filesForTests/constructor_form/prod/validate_schema.json");
        prodCdpV2Values.put("VALIDATE_SCHEMA_REPORT", "filesForTests/constructor_form/prod/validate_schema_report.json");
        prodCdpV2Values.put("VALIDATE_SCHEMA_COMPOSITE_FILTER", "filesForTests/constructor_form/prod/validate_schema_composite filters.json");
        prodCdpV2Values.put("VALIDATE_SCHEMA_CHANGE_REPORT", "filesForTests/constructor_form/prod/report_change_schema.json");
        prodCdpV2Values.put("NUMBERING", "filesForTests/constructor_form/numbering/returnOrHidingNumber.json");
        preprodCdpV2Values.put("ADD_FILTERS_AND", "filesForTests/constructor_form/report/prod/addFiltersAnd.json");
        documentValuesMap.put("PRODCDPV2", prodCdpV2Values);


        Map<String, String> prodValues = new HashMap<>();
        prodValues.put("REPORTER_V1_MORPHER_GET_DECLINATION_REQUEST", "filesForTests/reporter/v1_morpher_get_declination/request/request.json");
        prodValues.put("CONNECTION_RESPONSE", "filesForTests/constructor_form/add_connection/prod/addConnectionExternalDictionaryShablon.json");


        documentValuesMap.put("STAGE", stageValues);
        documentValuesMap.put("PREPROD", preProdValues);
        documentValuesMap.put("PROD", prodValues);
        documentValuesMap.put("PREPRODCDPV2", preprodCdpV2Values);
        documentValuesMap.put("PRODCDPV2", prodCdpV2Values);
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
        } else if (isPreprodCdpV2()) {
            logOnce("PREPRODCDPV2");
            return "PREPRODCDPV2";
        } else if (isProdCdpV2()) {
            logOnce("PRODCDPV2");
            return "PRODCDPV2";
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
