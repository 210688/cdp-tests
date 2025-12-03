package api.steps.cdp.erknm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import models.cdp.erknm.ErknmData;
import models.cdp.erknm.ErknmRoot;
import models.cdp.erknm.inspectionDecision;

import java.util.List;

import static authorization.spec.AuthSpec.givenAuthUser;
import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.Endpoints.*;
import static data.endpoints.ErknmEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static utils.FileUtils.readStringFromFile;

public class ErknmApiSteps {

    public static inspectionDecision sendInspectionDecisionInErknm(String inspectionDecision, int httpStatusCode) {
        return step("Отправить паспорт проверки в \"ЕРКНМ\" ", () -> {
            Response response = givenServiceUser()
                    .post(ERKNM_ENDPOINT.getUrl() + inspectionDecision + "/inspectionDecisionCreateRequest")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(inspectionDecision.class);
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

    public static void checkStatusSent(inspectionDecision actualNameSend, String expectedNameSend) {
        step("Проверить, что отображаемый код отправки паспорта проверки в ЕРКНМ содержит статус \"Отправлено\" " +
                "и соответствует ожидаемому значению" + expectedNameSend, () -> {
            String actualSendCodeValue = actualNameSend.inspectionDecision().erknmInfo().erknmSendStatus().name();
            assertThat(actualSendCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]", expectedNameSend, actualSendCodeValue)
                    .isEqualTo(expectedNameSend);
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
            Response response = givenServiceUser()
                    .body("{}")
                    .post(RECEIVING_INCOMING_PSO_MESSAGES.getUrl(), messageId, messageType)
                    .then()
                    .log().all()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData submitInitialPassportVerification(int httpStatusCode) {
        String documentId = "0d7bde2c-0262-440e-b415-1b173f7ff1";
        return step("Первичная передача паспорта проверки c id \"0d7bde2c-0262-440e-b415-1b173f7ff1\"", () -> {
            Response response = givenServiceUser()
                    .post(ERKNM_ENDPOINT.getUrl() + documentId + "/inspectionDecisionCreateRequest")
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
            Response response = givenServiceUser()
                    .get(ERKNM_CRUD_COUNT.getUrl() + anyDocumentTypeCode)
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
            Response response = givenServiceUser()
                    .get(ERKNM_DOCUMENT_TYPES_ALL.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getADocumentOfTheSpecifiedTypeRequestByIdentifier(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Получить документ заданного типа \"REQUEST\" по идентификатору", () -> {
            Response response = givenServiceUser()
                    .get(ERKNM_CRUD_FETCH_ID.getUrl() + anyDocumentTypeCode + "/" + id)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static ErknmRoot createNewDocumentToVerifySubmissionToTheErcnm(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать новый документ для проверки отправки в ЕРКНМ", () -> {
            String url = String.format("%s/%s?flagReindex=true", ERKNM_RINRIF_NADZOR_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ERKNM_RINRIF_NADZOR_CRUD_CREATE_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmRoot.class);
        });
    }

    public static void verifyThatAnInspectionDecisionIdOfDocumentOfTheSpecifiedTypeIsCreated(ErknmRoot actualDocumentInspectionDecisionIDSend, String
            expectedSubscriptionTypeCodeSend) {
        step("Проверить, что создаётся InspectionDecisionID документа заданного типа" + expectedSubscriptionTypeCodeSend, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentInspectionDecisionIDSend.getInspectionDecision().getInspectionDecisionID();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeCodeSend, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeCodeSend);
        });
    }

    public static void verifyThatAnDocKeyOfDocumentOfTheSpecifiedTypeIsCreated(ErknmRoot actualDocumentDocKeySend, String
            expectedSubscriptionTypeCodeSend) {
        step("Проверить, что создаётся docKey документа заданного типа" + expectedSubscriptionTypeCodeSend, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentDocKeySend.getInspectionDecision().getDocKey();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeCodeSend, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeCodeSend);
        });
    }

    public static void verifyThatAnObjectIdOfDocumentOfTheSpecifiedTypeIsCreated(ErknmRoot actualDocumentObjectIdSend, String
            expectedSubscriptionTypeCodeSend) {
        step("Проверить, что создаётся docKey документа заданного типа" + expectedSubscriptionTypeCodeSend, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentObjectIdSend.getInspectionDecision().getObjectId();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeCodeSend, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeCodeSend);
        });
    }

    public static void checkThatWeReceiveNewDocumentToVerifyTheSubmissionToTheErknm(ErknmRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSend, String expectedSubscriberCodeSend, String expectedFileIdSend) {
        step("Проверить, что получаем новый документ для проверки отправки в ЕРКНМ", () -> {
            verifyThatAnInspectionDecisionIdOfDocumentOfTheSpecifiedTypeIsCreated(actualDocumentSend, expectedSubscriptionTypeCodeSend);
            verifyThatAnDocKeyOfDocumentOfTheSpecifiedTypeIsCreated(actualDocumentSend, expectedSubscriberCodeSend);
            verifyThatAnObjectIdOfDocumentOfTheSpecifiedTypeIsCreated(actualDocumentSend, expectedFileIdSend);
        });
    }

    public static ErknmRoot deleteDocumentOfTheSpecifiedTypeInspection(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"INSPECTIONDECISION\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", ERKNM_RINRIF_NADZOR_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenAuthUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmRoot.class);
        });
    }
    public static void deleteDocumentForGivenTypeInspection(ErknmRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSend, String expectedSubscriberCodeSend, String expectedFileIdSend) {
        step("Удалить документ для заданного типа \"INSPECTIONDECISION\"", () -> {
            verifyThatAnInspectionDecisionIdOfDocumentOfTheSpecifiedTypeIsCreated(actualDocumentSend, expectedSubscriptionTypeCodeSend);
            verifyThatAnDocKeyOfDocumentOfTheSpecifiedTypeIsCreated(actualDocumentSend, expectedSubscriberCodeSend);
            verifyThatAnObjectIdOfDocumentOfTheSpecifiedTypeIsCreated(actualDocumentSend, expectedFileIdSend);
        });
    }

    public static ErknmData deleteSecondTimeDocumentOfTheSpecifiedTypeInspection(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить второй раз документ заданного типа \"INSPECTIONDECISION\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", ERKNM_RINRIF_NADZOR_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenAuthUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }
//    public static void verifyThatTheDocumentIsDeletedForTheGivenTypeInspection(ErknmData errorMessage, List<String> expectedMessages) {
//        step("Проверить, что документ удаляется для заданного типа \"INSPECTIONDECISION\"", () -> {
//            List<String> actualMessages = errorMessage.getUserMessages();
//            assertThat(actualMessages)
//                    .as("Ожидаемые сообщения об ошибке - %s, фактические - %s", expectedMessages, actualMessages)
//                    .isEqualTo(expectedMessages);
//        });
//    }

    public static void verifyThatTheDocumentIsDeletedForTheGivenTypeInspection(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что документ удаляется для заданного типа \"INSPECTIONDECISION\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }
}



