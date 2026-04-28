package steps;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import io.restassured.response.Response;
import models.constructorForm.SuccessObjectDto;
import models.constructorForm.attributes.Attribute;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;
import static data.endpoints.ConstructorFormEndpoint.*;
import static data.enums.constructorForm2.DataKey.VALIDATE_SCHEMA_INDICATOR;
import static data.enums.loadTestFiles.DocumentValueProviderCF.getDocumentValueCF;
import static helpers.BaseApiSteps.checkStatusCode;
import static helpers.constructorForm.DataValueProviderConstructorForm.jsonShablon;
import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static utils.FileUtils.readStringFromFile;

public class ShablonObjectSteps {

    public static void createModelDictionaryAttributes(String dictId, String code, String name, int httpStatusCode,
                                                       Attribute... additionalAttributes) {
        step(format("Создать модель тестового справочника c dictId=%s и аттрибутами", dictId), () -> {
            try {
                String url = SAVE_OBJECT_MODEL_DICTIONARY.getUrlWithParams(dictId);
                String template = readStringFromFile(getDocumentValueCF("MODEL_DICTIONARY_SHABLON_ADD_ATTRIBUTES"));

                String filledJson = template
                        .replace("{{code}}", code)
                        .replace("{{dictId}}", dictId)
                        .replace("{{name}}", name);

                if (additionalAttributes != null && additionalAttributes.length > 0) {
                    filledJson = addAttributes(filledJson, additionalAttributes);
                }

                new ObjectMapper().readTree(filledJson);

                Response response = givenAs()
                        .body(filledJson)
                        .post(url)
                        .then()
                        .extract()
                        .response();

                checkStatusCode(response.statusCode(), httpStatusCode);
                return response;

            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении или парсинге JSON шаблона", e);
            }
        });
    }

    public static void createExternalDictionary(String externalDictId, int httpStatusCode) {
        step(format("Создать модель тестового внешнего справочника c dictId=%s", externalDictId),
                () -> {
                    try {
                        String url = SAVE_OBJECT_MODEL_DICTIONARY.getUrlWithParams(externalDictId);
                        String template = readStringFromFile(getDocumentValueCF("MODEL_EXTERNAL_DICTIONARY_SHABLON"));
                        String filledJson = template
                                .replace("{{dictId}}", externalDictId);
                        new ObjectMapper().readTree(filledJson);
                        Response response = givenAs()
                                .body(filledJson)
                                .post(url)
                                .then()
                                .extract()
                                .response();
                        checkStatusCode(response.statusCode(), httpStatusCode);
                        return response;
                    } catch (IOException e) {
                        throw new RuntimeException("Ошибка при чтении или парсинге JSON шаблона", e);
                    }
                });
    }

    public static Response createObjectIndicator(String indicatorId, String dictId, String linkedAttributeDict, int httpStatusCode) {
        return step(format("Создать модель показателя c indicatorId=%s", indicatorId),
                () -> {
                    try {
                        String url = SAVE_OBJECT_INDICATOR.getUrlWithParams(indicatorId);
                        String template = jsonShablon(VALIDATE_SCHEMA_INDICATOR);
                        //String template = readStringFromFile(getDocumentValueCF("VALIDATE_SCHEMA_INDICATOR"));
                        String filledJson = template
                                .replace("{{indicatorId}}", indicatorId)
                                .replace("{{dictId}}", dictId)
                                .replace("{{linkedAttributeDict}}", linkedAttributeDict);
                        new ObjectMapper().readTree(filledJson);
                        Response response = givenAs()
                                .body(filledJson)
                                .post(url)
                                .then()
                                .extract().response();
                        checkStatusCode(response.statusCode(), httpStatusCode);
                        return response;
                    } catch (IOException e) {
                        throw new RuntimeException("Ошибка при чтении или парсинге JSON шаблона", e);
                    }
                });
    }

    public static void delete(String dictId, String code, String name, int httpStatusCode,
                              Attribute... additionalAttributes) {
        step(format("Создать модель тестового справочника c dictId=%s и аттрибутами", dictId), () -> {
            try {
                String url = SAVE_OBJECT_MODEL_DICTIONARY.getUrlWithParams(dictId);
                String template = readStringFromFile(getDocumentValueCF("MODEL_DICTIONARY_SHABLON_ADD_ATTRIBUTES"));

                String filledJson = template
                        .replace("{{code}}", code)
                        .replace("{{dictId}}", dictId)
                        .replace("{{name}}", name);

                if (additionalAttributes != null && additionalAttributes.length > 0) {
                    filledJson = addAttributes(filledJson, additionalAttributes);
                }

                new ObjectMapper().readTree(filledJson);

                Response response = givenAs()
                        .body(filledJson)
                        .post(url)
                        .then()
                        .extract()
                        .response();

                checkStatusCode(response.statusCode(), httpStatusCode);
                return response;

            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении или парсинге JSON шаблона", e);
            }
        });
    }

    public static Response createModelDictionaryFromAttribute(String dictId, String code, int httpStatusCode) {
        return step(format("Создать модель тестового справочника c dictId=%s, добавленными атрибутами", dictId),
                () -> {
                    try {
                        String url = SAVE_OBJECT_MODEL_DICTIONARY.getUrlWithParams(dictId);
                        String template = readStringFromFile(getDocumentValueCF("MODEL_DICTIONARY_SHABLON_ATTRIBUTE"));

                        String filledJson = template
                                .replace("{{code}}", code)
                                .replace("{{dictId}}", dictId);

                        new ObjectMapper().readTree(filledJson);

                        Response response = givenAs()
                                .body(filledJson)
                                .post(url)
                                .then()
                                .extract()
                                .response();

                        checkStatusCode(response.statusCode(), httpStatusCode);
                        return response;

                    } catch (IOException e) {
                        throw new RuntimeException("Ошибка при чтении или парсинге JSON шаблона", e);
                    }
                });
    }

    public static void createModelReportFromFilter(String reportId, String code, int dictionaryId, int httpStatusCode) {
        step(format("Создать модель тестового отчета c фильтром и reportId=%s", reportId), () -> {
            try {
                String url = SAVE_OBJECT_PIVOT_ENDPOINT.getUrlWithParams(reportId);
                String template = readStringFromFile(getDocumentValueCF("MODEL_REPORT_SHABLON_FROM_FILTER"));

                String filledJson = template
                        .replace("{{code}}", code)
                        .replace("{{reportId}}", reportId)
                        .replace("{{dictionaryId}}", String.valueOf(dictionaryId));

                new ObjectMapper().readTree(filledJson);

                Response response = givenAs()
                        .body(filledJson)
                        .post(url)
                        .then()
                        .extract()
                        .response();

                checkStatusCode(response.statusCode(), httpStatusCode);
                return response;

            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении или парсинге JSON шаблона", e);
            }
        });
    }

    public static void createModelReport(String reportId, String code, int dictionaryId, int httpStatusCode) {
        step(format("Создать модель тестового отчета c reportId=%s", reportId), () -> {
            try {
                String url = SAVE_OBJECT_PIVOT_ENDPOINT.getUrlWithParams(reportId);
                String template = readStringFromFile(getDocumentValueCF("MODEL_REPORT_SHABLON"));

                String filledJson = template
                        .replace("{{code}}", code)
                        .replace("{{reportId}}", reportId)
                        .replace("{{dictionaryId}}", String.valueOf(dictionaryId));

                new ObjectMapper().readTree(filledJson);

                Response response = givenAs()
                        .body(filledJson)
                        .post(url)
                        .then()
                        .extract()
                        .response();

                checkStatusCode(response.statusCode(), httpStatusCode);
                return response;

            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении или парсинге JSON шаблона", e);
            }
        });
    }

    public static SuccessObjectDto saveModelForm(String formId, String code, String objectVersion, int httpStatusCode) {
        return step("Сохранить модель тестовой формы", () -> {
            try {
                String url = SAVE_OBJECT_MODEL_FORM.getUrlWithParams(formId);
                String template = readStringFromFile(getDocumentValueCF("MODEL_FORM_SHABLON"));
                String filledJson = template
                        .replace("{{code}}", code)
                        .replace("{{formId}}", formId)
                        .replace("{{objectVersion}}", objectVersion);

                Response response = givenAs()
                        .body(filledJson)
                        .post(url)
                        .then()
                        .extract()
                        .response();

                checkStatusCode(response.statusCode(), httpStatusCode);
                return response.as(SuccessObjectDto.class);

            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении или парсинге JSON шаблона", e);
            }
        });
    }


    private static String removeFileAttribute(String json) {
        try {
            JsonNode rootNode = new ObjectMapper().readTree(json);
            JsonNode attributes = rootNode.path("dictionaryStructure").path("attributes");

            if (attributes.isArray()) {
                ArrayNode attributesArray = (ArrayNode) attributes;
                for (int i = 0; i < attributesArray.size(); i++) {
                    JsonNode attribute = attributesArray.get(i);
                    if (attribute.path("id").asInt() == 20) {
                        attributesArray.remove(i);
                        break;
                    }
                }
            }

            return new ObjectMapper().writeValueAsString(rootNode);
        } catch (IOException e) {
            return json;
        }
    }

    public static void createModelDictionary(String dictId, String code, int httpStatusCode) {
        step(format("Создать модель тестового справочника c dictId=%s", dictId), () -> {
            try {
                String url = SAVE_OBJECT_MODEL_DICTIONARY.getUrlWithParams(dictId);
                String template = readStringFromFile(getDocumentValueCF("MODEL_DICTIONARY_SHABLON"));

                String filledJson = template
                        .replace("{{code}}", code)
                        .replace("{{dictId}}", dictId);

                new ObjectMapper().readTree(filledJson);

                Response response = givenAs()
                        .body(filledJson)
                        .post(url)
                        .then()
                        .extract()
                        .response();

                checkStatusCode(response.statusCode(), httpStatusCode);
                return response;

            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении или парсинге JSON шаблона", e);
            }
        });
    }

    private static String addAttributes(String json, Attribute... newAttributes) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        Map<String, Object> jsonMap = mapper.readValue(json, new TypeReference<Map<String, Object>>() {
        });

        @SuppressWarnings("unchecked")
        Map<String, Object> dictionaryStructure = (Map<String, Object>) jsonMap.get("dictionaryStructure");

        if (dictionaryStructure == null) {
            throw new IOException("dictionaryStructure не существует в JSON");
        }

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> attributes = (List<Map<String, Object>>) dictionaryStructure.get("attributes");

        if (attributes == null) {
            attributes = new ArrayList<>();
            dictionaryStructure.put("attributes", attributes);
        }

        for (Attribute newAttr : newAttributes) {
            if (newAttr == null) continue;

            String newAttrCode = newAttr.getCode();
            if (newAttrCode == null) continue;

            boolean attributeExists = attributes.stream()
                    .filter(attr -> attr != null && attr.get("code") != null)
                    .anyMatch(attr -> newAttrCode.equals(attr.get("code")));

            if (!attributeExists) {
                Map<String, Object> attrMap = mapper.convertValue(newAttr, new TypeReference<Map<String, Object>>() {
                });
                attributes.add(attrMap);
            }
        }

        return mapper.writeValueAsString(jsonMap);
    }
}
