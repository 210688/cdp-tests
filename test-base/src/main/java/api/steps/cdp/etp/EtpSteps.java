package api.steps.cdp.etp;

import io.restassured.response.Response;
import models.cdp.erknm.ErknmData;
import models.cdp.etp.*;
import models.cdp.eventmanager.EventmanagerCrud;
import models.cdp.unom.UnomDoc;
import org.assertj.core.api.Assertions;

import java.util.List;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.Endpoints.MSGLOG_ENDPOINT;
import static data.endpoints.EtpEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.FileUtils.readStringFromFile;
import static utils.JsonUtils.jsonStringToListObjects;


public class EtpSteps {

    public static EtpData acceptanceOfPSUStatusAccordingToVersion(String messageId, int httpStatusCode) {
        return step("Прием статуса ПГУ по версии 6.1 с некорректным телом сообщения", () -> {
            Response response = givenServiceUser()
                    .body("d")
                    .post(ETP_ENDPOINT.getUrl() + "/status/upload/sys_StatusForPgu6.1/{messageId}", messageId)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(EtpData.class);
        });
    }

    public static void uploadStatusForPgu6_1(String messageId, String serviceNumber, int httpStatusCode) {
        step("Прием статуса ПГУ по версии 6.1", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("MESSAGE_FOR_PGU"));
            requestMessage = requestMessage.replace("{SERVICE_NUMBER}", serviceNumber);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ETP_ENDPOINT.getUrl() + "/status/upload/sys_StatusForPgu6.1/{messageId}", messageId)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static ResponseStatusForPguItem[] findEventsMessageType(StatusWrapper pguAttributes, String messageType, int httpStatusCode) {
        return step("Поиск сообщений заданного типа по узлам JSON", () -> {
            Response response = givenServiceUser()
                    .body(pguAttributes)
                    .post(MSGLOG_ENDPOINT.getUrl() + "/event/findEvents/{messageType}", messageType)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ResponseStatusForPguItem[].class);
        });
    }

    public static void checkErrorMessagePgu(EtpData errorMessagePgu, String expectedErrorMessagePgu) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению " + expectedErrorMessagePgu, () -> {
            String actualErrorMessage = errorMessagePgu.getMessage();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessagePgu, actualErrorMessage)
                    .contains(expectedErrorMessagePgu);
        });
    }

    public static void checkDoc(UnomDoc[] actualAddressesModel, String expectedAddressesModelJson) {
        step("Проверить, что тело ответа содержит ожидаемую модель " + expectedAddressesModelJson, () -> {
            List<UnomDoc> expectedAddressesModel = jsonStringToListObjects(expectedAddressesModelJson, UnomDoc.class);
            assertThat(actualAddressesModel)
                    .as("Ожидаемый unom - %s, фактический unom - %s", expectedAddressesModel, actualAddressesModel)
                    .containsExactlyElementsOf(expectedAddressesModel);
        });
    }

    public static Response updateDocumentDataOfTheGivenTypeStatusForPguStateViaJsonPatchPartialPutWithXml(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"STATUS-FOR-PGU-STATE\" через метод PUT c изменённым xml \"Prepared1\"", () -> {
            String requestBody = readStringFromFile(getDocumentValue("ETP_CRUD_PATCH_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(ETP_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheGivenTypeStatusForPguStateViaJsonPatchPartialPutWithWithModifiedXml(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"STATUS-FOR-PGU-STATE\" через метод PUT c изменённым xml \"Prepared!\"", () -> {
            String requestBody = readStringFromFile(getDocumentValue("ETP_CRUD_PATCH_ID_REQUEST_XML"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(ETP_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaJsonPatchPatch(List<EtpCrudItem> attributesEtp, String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Частично обновить документ типа \"STATUS-FOR-PGU-V61\" методом Patch", () -> {
            Response response = givenServiceUser()
                    .body(attributesEtp)
                    .patch(ETP_CRUD_PATCH_ID_CONTROLLER.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentOfSpecifiedTypeStatusForPguStateFull(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить документ заданного типа \"STATUS-FOR-PGU-STATE\" (полное)", () -> {
            String requestBody = readStringFromFile(getDocumentValue("ETP_CRUD_UPDATE_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(ETP_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentOfGivenTypeStatusForPguStateFullWithChangedParameterCurrentAttemptNumber(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить документ заданного типа \"STATUS-FOR-PGU-STATE\" (полное) с изменным параметром \"currentAttemptNumber\"", () -> {
            String requestBody = readStringFromFile(getDocumentValue("ETP_CRUD_UPDATE_ID_REQUEST_CHANGE"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(ETP_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response searchForDocumentsOfTheGivenTypeStatusForPguV61ByJsonNodes(String anyDocumentTypeCode, int expectedHttpStatusCode) {
        return step("Поиск документов заданного типа \"STATUS-FOR-PGU-V61\"", () -> {
            String requestBody = readStringFromFile(getDocumentValue("ETP_CRUD_FIND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(ETP_CRUD_FIND.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response getDescriptionOfDocumentTypePguStatusV60(int httpStatusCode) {
        return step("Получить описание типа документа \"PGU-STATUS-V60\" по сервису \"ETP\"", () -> {
            Response response = givenServiceUser()
                    .get(ETP_DOCUMENT_TYPES_PGU_STATUS_V60.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getLogRecordsOfDocumentVirtualEntityOfCertainType(String anyDocumentTypeCode, String docId,
                                                                             String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа", () -> {
            String url = String.format("%s%s/%s/%s/", ETP_LOG_DOC_ID.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getLogEntriesOfDocumentAndVirtualEntitiesWithTheSameIdEtp(String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа и виртуальных сущностей с тем же идентификатором в etp", () -> {
            String url = String.format("%s%s/%s/%s/", ETP_LOG_DOC_ID.getUrl(), docId, "allTypes", sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDocumentsOfTheSpecifiedTypeByArrayOfIdentifiers(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить документы заданного типа \"STATUS-FOR-PGU-STATE\" по массиву идентификаторов", () -> {
            String url = String.format("%s%s/", ETP_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ETP_CRUD_FETCH_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDocumentsOfTheSpecifiedTypeByIdentifier(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Получить документы заданного \"STATUS-FOR-PGU-STATE\" типа по идентификатору", () -> {
            String url = String.format("%s%s/%s/", ETP_CRUD_FETCH.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getFullLogEntryInformationForDocumentVirtualEntity(String logId, int httpStatusCode) {
        return step("Получить полную информацию записи лога документа в ETP", () -> {
            String url = String.format("%s%s/", ETP_LOG_ROW.getUrl(), logId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getTheNumberOfDocumentsOfTheSpecifiedTypeStatusForPguV61(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов заданного типа \"STATUS-FOR-PGU-V61\"", () -> {
            String url = String.format("%s%s/", ETP_CRUD_COUNT.getUrl(), anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getPageByPageDocumentsOfTheSpecifiedType(String anyDocumentTypeCode, String pageNum,
                                                                    String pageSize, int httpStatusCode) {
        return step("Получить постраничное документы заданного типа \"STATUS-FOR-PGU-STATE\"", () -> {
            String url = String.format("%s%s/", ETP_CRUD_FETCH.getUrl(), anyDocumentTypeCode + "/pageNum/" + pageNum + "/pageSize/" + pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkTheNumberOfDocumentsOfTheSpecifiedType(Response response) {
        step("Проверить, что получаем количество документов заданного типа \"STATUS-FOR-PGU-V61\"", () -> {
            Assertions.assertThat(response)
                    .as("В ответе должно приходить числовое значение")
                    .isNotNull();
        });
    }

    public static EtpStatusForPguRoot createDocumentOfTheSpecifiedTypeStatusForPguV61(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать документ заданного типа \"STATUS-FOR-PGU-V61\"", () -> {
            String url = String.format("%s/%s?flagReindex=true", ETP_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ETP_CRUD_FIND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(EtpStatusForPguRoot.class);
        });
    }

    public static void checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedVersion(EtpStatusForPguRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendVersion) {
        step("Проверить, что создаётся version документа заданного типа" + expectedSubscriptionTypeCodeSendVersion, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getVersion();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeCodeSendVersion, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeCodeSendVersion);
        });
    }

    public static void checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedService(EtpStatusForPguRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendService) {
        step("Проверить, что создаётся service документа заданного типа" + expectedSubscriptionTypeCodeSendService, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getService();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeCodeSendService, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeCodeSendService);
        });
    }

    public static void checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedStatusCode(EtpStatusForPguRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendStatusCode) {
        step("Проверить, что создаётся statusCode документа заданного типа" + expectedSubscriptionTypeCodeSendStatusCode, () -> {
            String actualSendSubscriptionTypeCodeValue = String.valueOf(actualDocumentSend.getStatusCode());
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeCodeSendStatusCode, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeCodeSendStatusCode);
        });
    }

    public static void verifyThatDocumentOfTheSpecifiedTypeStatusForPguV61IsBeingCreated(EtpStatusForPguRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendVersion, String expectedSubscriptionTypeCodeSendService, String expectedSubscriptionTypeCodeSendStatusCode) {
        step("Проверить, что создаётся документ заданного типа \"STATUS-FOR-PGU-V61\"", () -> {
            checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedVersion(actualDocumentSend, expectedSubscriptionTypeCodeSendVersion);
            checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedService(actualDocumentSend, expectedSubscriptionTypeCodeSendService);
            checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedStatusCode(actualDocumentSend, expectedSubscriptionTypeCodeSendStatusCode);
        });
    }

    public static EtpStatusForPguRoot deleteDocumentOfTheSpecifiedTypeStatusForPguV61(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"STATUS-FOR-PGU-V61\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", ETP_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(EtpStatusForPguRoot.class);
        });
    }

    public static void verifyThatDocumentOfTheSpecifiedTypeStatusForPguV61IsBeingDelete(EtpStatusForPguRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendVersion, String expectedSubscriptionTypeCodeSendService, String expectedSubscriptionTypeCodeSendStatusCode) {
        step("Проверить, что удаляется документ заданного типа \"STATUS-FOR-PGU-V61\"", () -> {
            checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedVersion(actualDocumentSend, expectedSubscriptionTypeCodeSendVersion);
            checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedService(actualDocumentSend, expectedSubscriptionTypeCodeSendService);
            checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedStatusCode(actualDocumentSend, expectedSubscriptionTypeCodeSendStatusCode);
        });
    }

    public static EtpStatusForPguRoot deleteAgainDocumentOfTheSpecifiedTypeStatusForPguV61(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить повторно документ заданного типа \"STATUS-FOR-PGU-V61\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", ETP_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(EtpStatusForPguRoot.class);
        });
    }

    public static void verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeStatusForPguV61(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что документ действительно удалился для заданного типа \"STATUS-FOR-PGU-V61\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }
}
