package api.steps.cdp.erknm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import ru.mos.smart.models.erknm.ErknmData;
import ru.mos.smart.models.erknm.inspectionDecision;

import java.util.List;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationToken;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.Endpoints.ERKNM_ENDPOINT;
import static ru.mos.smart.data.enums.Endpoints.*;

public class ErknmApiSteps {

    public static inspectionDecision sendInspectionDecisionInErknm(String inspectionDecision, int httpStatusCode) {
        return step("Отправить паспорт проверки в \"ЕРКНМ\" ", () -> {
            Response response = getAuthorizationToken()
                    .post(ERKNM_ENDPOINT + inspectionDecision + "/inspectionDecisionCreateRequest")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ru.mos.smart.models.erknm.inspectionDecision.class);
        });
    }

    public static void checkGetTaskNumber(inspectionDecision actualTaskNumber, String expectedTaskNumber) {
        step("Проверить, что получен \"taskNumber\" отправки запроса в ЕРКНМ " + expectedTaskNumber, () -> {
            String actualTaskNumberValue = actualTaskNumber.inspectionDecision().erknmInfo().taskNumber();
            char lastChar = expectedTaskNumber.charAt(expectedTaskNumber.length() - 1);
            int lastDigit = Character.getNumericValue(lastChar);
            lastDigit++;
            String newExpectedTaskNumber = expectedTaskNumber.substring(0, expectedTaskNumber.length() - 1) + lastDigit;
            assertThat(actualTaskNumberValue)
                    .as("Проверить получение \"taskNumber\"")
                    .withFailMessage("Ожидаемый taskNumber - %s, фактический - %s", expectedTaskNumber, actualTaskNumberValue)
                    .isEqualTo(newExpectedTaskNumber);
        });
    }

    public static void checkCodeSendInErknm(inspectionDecision actualCodeSend, String expectedCodeSend) {
        step("Проверить, что отображаемый код отправки паспорта проверки в ЕРКНМ содержит статус \"sent\" " +
                "и соответствует ожидаемому значению" + expectedCodeSend, () -> {
            String actualSendCodeValue = actualCodeSend.inspectionDecision().erknmInfo().erknmSendStatus().code();
            assertThat(actualSendCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]", expectedCodeSend, actualSendCodeValue)
                    .isEqualTo(expectedCodeSend);
        });
    }

    public static void checkingTheResponseFromTheServer(String expectedResponse, Response response) {
        step("Проверить модель данных", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJsonModel = mapper.readTree(expectedResponse);
            JsonNode actualJsonResponse = mapper.readTree(response.asString());
            assertEquals(actualJsonResponse, expectedJsonModel);
        });
    }


    public static ErknmData receivingIncomingPSOMessages(String messageId, String messageType, int httpStatusCode) {
        return step("Выполнить прием входящих сообщений ПСО", () -> {
            Response response = getAuthorizationToken()
                    .body("{}")
                    .post(RECEIVING_INCOMING_PSO_MESSAGES.getUrl(), messageId, messageType)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData submitInitialPassportVerification(int httpStatusCode) {
      String documentId = "0d7bde2c-0262-440e-b415-1b173f7ff1";
        return step("Передать первичную проверку паспорта", () -> {
            Response response = getAuthorizationToken()
                    .post(ERKNM_ENDPOINT + documentId + "/inspectionDecisionCreateRequest")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkMessageFromServer(ErknmData errorMessage, String expectedErrorMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkUserMessageError(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }
    public static Response getAllQuantitiesOfDocumentsOfTheGivenTypeRequest(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить все количества документов заданного типа \"REQUEST\"", () -> {
            Response response = getAuthorizationToken()
                    .get(ERHNM_CRUD_COUNT.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static void checkWeReceiveAllTheQuantitiesOfDocumentsOfTheGivenTypeRequest(Response response) {
        step("Проверить, получаем все количества документов заданного типа \"REQUEST\"", () -> {
                assertThat(response)
                        .as("В ответе должно приходить числовое значение")
                        .isNotNull();
        });
    }

    public static Response getDescriptionsOfAllDocumentTypes(int httpStatusCode) {
        return step("Получить описания всех типов документов", () -> {
            Response response = getAuthorizationToken()
                    .get(ERHNM_DOCUMENT_TYPES_ALL.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getADocumentOfTheSpecifiedTypeRequestByIdentifier(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Получить документ заданного типа \"REQUEST\" по идентификатору", () -> {
            Response response = getAuthorizationToken()
                    .get(ERHNM_CRUD_FETCH_ID.getUrl() + anyDocumentTypeCode + "/" + id)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}