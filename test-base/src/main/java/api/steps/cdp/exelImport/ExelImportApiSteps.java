package api.steps.cdp.exelImport;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import ru.mos.smart.helpers.utils.FileUtils;

import static io.qameta.allure.Allure.step;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationToken;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.ExelEndpoint.*;
import static ru.mos.smart.data.enums.DocumentValueProvider.getDocumentValue;

public class ExelImportApiSteps {
    public static Response getDocumentTypes(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить описание типа документа", () -> {
            Response response = getAuthorizationToken()
                    .get(EXEL_IMPORT_DOCUMENT_TYPES.getPath() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatTheConfigurationForTheSpecifiedDocumentTypeIsUpdated(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что обновляется конфигурация для указанного типа документа", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }
    public static Response getTheConfigurationForTheSpecifiedDocumentType(int httpStatusCode) {
        return step("Получить конфигурацию для указанного типа документа", () -> {
            Response response = getAuthorizationToken()
                    .get(EXEL_CONFIG_CONTROLLER.getPath() + "?docType=" + "WORK&subsystem=" + "MR_PROGRAM&system=MR")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response updateConfigurationForTheSpecifiedDocumentType
            (String docType, String subsystem, String system, int httpStatusCode) {
        return step("Обновить конфигурацию для указанного типа документа", () -> {
            String requestBody = FileUtils.readStringFromFile(getDocumentValue("EXEL_RULES"));
            Response response = getAuthorizationToken()
                    .body(requestBody)
                    .put(EXEL_CONFIG_UPDATE.getPath() + "?docType=" + docType + "&subsystem=" + subsystem + "&system=" + system)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response getTheNumberOfDocumentsWithTheGivenTypeReport(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов с заданным типом \"REPORT\"", () -> {
            Response response = getAuthorizationToken()
                    .get(EXEL_IMPORT_CRUD_COUNT.getPath() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static void checkThatWeGetTheNumberOfDocumentsWithTheSpecifiedTypeReport(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что получаем количество документов с заданным типом \"REPORT\"", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }
    public static void checkThatWeReceiveTheConfigurationForTheSpecifiedDocumentType(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что получаем конфигурацию для указанного типа документа", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }
    public static void checkThatADescriptionOfTheDocumentTypeIsReceived(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что приходит описание типа документа", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }
}
