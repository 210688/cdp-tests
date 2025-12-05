package api.steps.cdp.ched;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import models.cdp.ched.ChedData;
import models.cdp.ched.DownloadAsyncRoot;
import models.cdp.erknm.ErknmData;
import models.cdp.eventmanager.EventmanagerCrud;
import models.cdp.smev.SmevModel;
import org.apache.http.HttpStatus;

import java.util.List;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.ChedEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static utils.FileUtils.readStringFromFile;


public class ChedSteps {

    public static Response receivingADocument(String id, int httpStatusCode) {
        return step("Получить документ", () -> {
            Response response = givenServiceUser()
                    .get(CHED_ASYNC_STATUS_ID_DOWNLOAD.getUrl() + id + "/download")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkUploadFileInChed(ChedData errorMessageChed, String expectedErrorMessageChed) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessageChed, () -> {
            List<String> actualErrorMessageList = errorMessageChed.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorMessageChed.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }
    public static void checkingTheResponseFromTheServer(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что приходит ответ от сервера json сообщение с ошибкой: 'Получение документа: ресурс не найден, \" +\n" +
                "            \"Ошибка получения документа Загрузка файлов в ЦХЭД., Документ не найден.'", () -> {
            if (response.statusCode() == HttpStatus.SC_NOT_FOUND) {
                System.out.println("Ресурс не найден: " + response.getBody().asString());
                return;
            }
            JsonNode expectedJson = new ObjectMapper().readTree(expectedResponse);
            JsonNode actualJson = new ObjectMapper().readTree(response.getBody().asString());
            assertEquals(expectedJson, actualJson);
        });
    }
    public static Response uploadDocument(String id, int httpStatusCode) {
        return step("Загрузить документ с типом \"UPLOAD\"", () -> {
            Response response = givenServiceUser()
                    .get(CHED_ASYNC_ID_UPLOAD.getUrl() + id + "/upload")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response getADocumentWithTheTypeDownload(String id, int httpStatusCode) {
        return step("Получить документ с типом \"DOWNLOAD", () -> {
            Response response = givenServiceUser()
                    .get(CHED_ASYNC_ID_DOWNLOAD.getUrl() + id + "/download")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response requestForDownloadStatusesWithTypeDownload(String id, int httpStatusCode) {
        return step("Получить статус загрузки файла с типом \"DOWNLOAD\"", () -> {
            Response response = givenServiceUser()
                    .get(CHED_ASYNC_STATUS_ID_DOWNLOAD.getUrl() + id + "/download")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response requestForDownloadStatusesWithTypeUpload(String id, int httpStatusCode) {
        return step("Запрос статусов загрузки с типом \"DOWNLOAD\"", () -> {
            Response response = givenServiceUser()
                    .get(CHED_ASYNC_STATUS_ID_UPLOAD.getUrl() + id + "/upload")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response getFullInformationAboutTheLogEntryOfTheDowloadDocumentOfAVirtualEntity(String logId, int httpStatusCode) {
        return step("Получить полную информацию записи лога документа \"DOWNLOAD\" виртуальной сущности" +
                " (включая состояние документа до и после внесения изменений)", () -> {
            Response response = givenServiceUser()
                    .get(CHED_LOG_ROW_LOGID.getUrl() + logId)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeDownloadPartialPatch(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"DOWNLOAD\" (частичное) PATCH", () -> {
            String requestBody = readStringFromFile(getDocumentValue("CHED_CRUD_PATCH_REQUEST"));
            String url = String.format("%s/%s/%s?flagReindex=true&skipUnchanged=false", CHED_CRUD_PATCH.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .body(requestBody)
                    .patch(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeDownloadPartialPatchRename(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"DOWNLOAD\" (частичное) PATCH", () -> {
            String requestBody = readStringFromFile(getDocumentValue("CHED_CRUD_PATCH_REQUEST_RENAME"));
            String url = String.format("%s/%s/%s", CHED_CRUD_PATCH.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .body(requestBody)
                    .patch(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeDownloadPartialPut(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"DOWNLOAD\" (частичное) PUT", () -> {
            String requestBody = readStringFromFile(getDocumentValue("CHED_CRUD_PATCH_REQUEST"));
            String url = String.format("%s/%s/%s", CHED_CRUD_PATCH.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeDownloadPartialPutRename(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"DOWNLOAD\" (частичное) PUT", () -> {
            String requestBody = readStringFromFile(getDocumentValue("CHED_CRUD_PATCH_REQUEST_RENAME"));
            String url = String.format("%s/%s/%s", CHED_CRUD_PATCH.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeDownloadFull(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"DOWNLOAD\" (полное)", () -> {
            String requestBody = readStringFromFile(getDocumentValue("CHED_CRUD_UPDATE_REQUEST"));
            String url = String.format("%s/%s/%s?flagReindex=true&skipUnchanged=false", CHED_CRUD_UPDATE.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeDownloadFullRename(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"DOWNLOAD\" (полное)", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("CHED_CRUD_UPDATE_REQUEST_RENAME"));
            String url = String.format("%s/%s/%s?flagReindex=true&skipUnchanged=false", CHED_CRUD_UPDATE.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static void checkMessageFromServer(SmevModel errorMessage, String expectedErrorMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage();
            assertThat(actualErrorMessage)
                    .contains(expectedErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessage, actualErrorMessage);
        });
    }

    public static Response getDocumentWithTheTypeDownloadForAsynchronousFileDownloading(String id, int httpStatusCode) {
        return step("Получить документ с типом \"DOWNLOAD\" для асинхронной загрузки файлов", () -> {
            String url = String.format("%s/%s/", CHED_CRUD_UPDATE.getUrl(), id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static DownloadAsyncRoot createDocumentOfTheSpecifiedTypeDownload(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать документ заданного типа \"DOWNLOAD\"", () -> {
            String requestBody = readStringFromFile(getDocumentValue("CHED_CRUD_UPDATE_REQUEST"));
            String url = String.format("%s/%s?flagReindex=true", CHED_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(DownloadAsyncRoot.class);
        });
    }

    public static void checkThatTheFileIdOfDocumentOfTheGivenTypeIsCreated(DownloadAsyncRoot actualDocumentSend, String
            expectedSubscriptionTypeFileIdSend) {
        step("Проверить, что создаётся fileId документа заданного типа" + expectedSubscriptionTypeFileIdSend, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getDownloadAsync().getDownload().getFilesDownload().getFile().get(0).getFileId();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeFileIdSend, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeFileIdSend);
        });
    }

    public static void checkThatTheAsgufCodeOfDocumentOfTheGivenTypeIsCreated(DownloadAsyncRoot actualDocumentSend, String
            expectedSubscriptionTypeAsgufCodeSend) {
        step("Проверить, что создаётся asgufCode документа заданного типа" + expectedSubscriptionTypeAsgufCodeSend, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getDownloadAsync().getDownload().getFilesDownload().getFile().get(0).getAsgufCode();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeAsgufCodeSend, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeAsgufCodeSend);
        });
    }

    public static void checkThatTheExternalIdOfDocumentOfTheGivenTypeIsCreated(DownloadAsyncRoot actualDocumentSend, String
            expectedSubscriptionTypeExternalIdSend) {
        step("Проверить, что создаётся externalId документа заданного типа" + expectedSubscriptionTypeExternalIdSend, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getDownloadAsync().getDownload().getFilesDownload().getFile().get(0).getExternalId();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeExternalIdSend, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeExternalIdSend);
        });
    }

    public static void checkThatDocumentOfTheSpecifiedTypeDownloadIsBeingCreated(DownloadAsyncRoot actualDocumentSend, String
            expectedSubscriptionTypeFileIdSend, String expectedSubscriptionTypeAsgufCodeSend, String expectedSubscriptionTypeExternalIdSend) {
        step("Проверить, что создаётся документ заданного типа \"DOWNLOAD\"", () -> {
            checkThatTheFileIdOfDocumentOfTheGivenTypeIsCreated(actualDocumentSend, expectedSubscriptionTypeFileIdSend);
            checkThatTheAsgufCodeOfDocumentOfTheGivenTypeIsCreated(actualDocumentSend, expectedSubscriptionTypeAsgufCodeSend);
            checkThatTheExternalIdOfDocumentOfTheGivenTypeIsCreated(actualDocumentSend, expectedSubscriptionTypeExternalIdSend);
        });
    }

    public static DownloadAsyncRoot deleteDocumentOfSpecifiedTypeDownload(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"DOWNLOAD\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", CHED_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(DownloadAsyncRoot.class);
        });
    }

    public static void checkThatDocumentOfTheSpecifiedTypeDownloadIsBeingDelete(DownloadAsyncRoot actualDocumentSend, String
            expectedSubscriptionTypeFileIdSend, String expectedSubscriptionTypeAsgufCodeSend, String expectedSubscriptionTypeExternalIdSend) {
        step("Проверить, что удаляется документ заданного типа \"DOWNLOAD\"", () -> {
            checkThatTheFileIdOfDocumentOfTheGivenTypeIsCreated(actualDocumentSend, expectedSubscriptionTypeFileIdSend);
            checkThatTheAsgufCodeOfDocumentOfTheGivenTypeIsCreated(actualDocumentSend, expectedSubscriptionTypeAsgufCodeSend);
            checkThatTheExternalIdOfDocumentOfTheGivenTypeIsCreated(actualDocumentSend, expectedSubscriptionTypeExternalIdSend);
        });
    }

    public static DownloadAsyncRoot deleteSecondTimeDocumentOfSpecifiedTypeDownload(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить второй раз документ заданного типа \"DOWNLOAD\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", CHED_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(DownloadAsyncRoot.class);
        });
    }

    public static void verifyThatTheDocumentIsDeletedForTheGivenTypeDownload(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что документ удаляется для заданного типа \"DOWNLOAD\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }
}

