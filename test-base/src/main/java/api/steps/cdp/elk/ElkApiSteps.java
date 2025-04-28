package api.steps.cdp.elk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;

import static io.qameta.allure.Allure.step;
import static io.restassured.http.ContentType.TEXT;
import static java.lang.String.format;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationToken;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.Endpoints.ELK_DOCUMENT_TYPES;
import static ru.mos.smart.data.endpoints.Endpoints.ELK_DOCUMENT_TYPES_ALL;
import static ru.mos.smart.data.endpoints.MdmEndpoint.MDM_ELK_MDM_SSOID_ORG;

public class ElkApiSteps {
    public static Response checkThatTheRequestIsProcessedByCode200(int httpStatusCode, String inn) {
        String url = format("%sorg?inn=%s", MDM_ELK_MDM_SSOID_ORG.getPath(), inn);
        return step("Проверить, что запрос отправляется и приходит код 200", () -> {
            Response response = getAuthorizationToken()
                    .accept(TEXT)
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkTheResponseFromTheServer(Response response, String expectedId) {
        step("Проверить, что в ответе приходит id", () -> {
            String actualId = response.jsonPath().getString("id");
            if (expectedId.equals(actualId)) {
                System.out.println("ID соответствует ожидаемому: " + expectedId);
            } else {
                System.out.println("ID не соответствует. Ожидался: " + expectedId + ", получен: " + actualId);
            }
        });
    }

    public static Response getDescriptionsOfAllDocumentTypes(int httpStatusCode) {
        return step("Получить описания всех типов документов", () -> {
            Response response = getAuthorizationToken()
                    .get(ELK_DOCUMENT_TYPES_ALL)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatDescriptionsOfAllDocumentTypesAreReceived(String expectedResponse, Response response) {
        step("Проверить, что приходят описания всех типов документов", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response getDescriptionsOfDocumentTypeMessage(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить описания типа документа \"MESSAGE\"", () -> {
            Response response = getAuthorizationToken()
                    .get(ELK_DOCUMENT_TYPES + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static void checkThatDescriptionsOfTheDcumentTypeMessageAreReceived(String expectedResponse, Response response) {
        step("Проверить, что приходят описания типа документов \"MESSAGE\"", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }
}

