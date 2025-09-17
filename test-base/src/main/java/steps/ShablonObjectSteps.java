package steps;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import io.restassured.response.Response;

import java.io.IOException;

import static authorization.spec.AuthSpec.givenServiceUserCdpV2;
import static data.endpoints.ConstructorFormEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProviderCF.getDocumentValueCF;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static utils.FileUtils.readStringFromFile;

public class ShablonObjectSteps {

    public static void createModelDictionary_new(String dictId, String code, boolean withFileAttribute, int httpStatusCode) {
        step(format("Создать модель тестового справочника c dictId=%s", dictId), () -> {
            try {
                String url = SAVE_OBJECT_MODEL_DICTIONARY.getUrlWithValue(dictId);
                String template = readStringFromFile(getDocumentValueCF("MODEL_DICTIONARY_SHABLON"));

                String filledJson = template
                        .replace("{{code}}", code)
                        .replace("{{dictId}}", dictId);

                if (!withFileAttribute) {
                    filledJson = removeFileAttribute(filledJson);
                }

                new ObjectMapper().readTree(filledJson);

                Response response = givenServiceUserCdpV2()
                        .body(filledJson)
                        .post(url)
                        .then()
                        .log().all()
                        .extract()
                        .response();

                checkStatusCode(response.statusCode(), httpStatusCode);
                return response;

            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении или парсинге JSON шаблона", e);
            }
        });
    }

    public static void createModelDictionary(String dictId, String code, int httpStatusCode) {
        step(format("Создать модель тестового справочника c dictId=%s", dictId), () -> {
            try {
                String url = SAVE_OBJECT_MODEL_DICTIONARY.getUrlWithValue(dictId);
                String template = readStringFromFile(getDocumentValueCF("MODEL_DICTIONARY_SHABLON"));

                String filledJson = template
                        .replace("{{code}}", code)
                        .replace("{{dictId}}", dictId);

                new ObjectMapper().readTree(filledJson);

                Response response = givenServiceUserCdpV2()
                        .body(filledJson)
                        .post(url)
                        .then()
                        .log().all()
                        .extract()
                        .response();

                checkStatusCode(response.statusCode(), httpStatusCode);
                return response;

            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении или парсинге JSON шаблона", e);
            }
        });
    }

    public static void createModelReport(String reportId, String code, int httpStatusCode) {
        step(format("Создать модель тестового отчета c reportId=%s", reportId), () -> {
            try {
                String url = SAVE_OBJECT_PIVOT_ENDPOINT.getUrlWithValue(reportId);
                String template = readStringFromFile(getDocumentValueCF("MODEL_REPORT_SHABLON"));

                String filledJson = template
                        .replace("{{code}}", code)
                        .replace("{{reportId}}", reportId);

                new ObjectMapper().readTree(filledJson);

                Response response = givenServiceUserCdpV2()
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
                        String url = SAVE_OBJECT_MODEL_DICTIONARY.getUrlWithValue(dictId);
                        String template = readStringFromFile(getDocumentValueCF("MODEL_DICTIONARY_SHABLON_ATTRIBUTE"));

                        String filledJson = template
                                .replace("{{code}}", code)
                                .replace("{{dictId}}", dictId);

                        new ObjectMapper().readTree(filledJson);

                        Response response = givenServiceUserCdpV2()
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

    public static void saveModelForm(String formId, String code, String objectVersion, int httpStatusCode) {
        step("Сохранить модель тестовой формы", () -> {
            try {
                String url = SAVE_OBJECT_MODEL_FORM.getUrlWithValue(formId);
                String template = readStringFromFile(getDocumentValueCF("MODEL_FORM_SHABLON"));
                String filledJson = template
                        .replace("{{code}}", code)
                        .replace("{{formId}}", formId)
                        .replace("{{objectVersion}}", objectVersion);

                Response response = givenServiceUserCdpV2()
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
            return json; // Если ошибка - возвращаем исходный JSON
        }
    }
}
