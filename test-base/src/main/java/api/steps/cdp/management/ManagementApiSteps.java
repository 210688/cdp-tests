package api.steps.cdp.management;

import io.restassured.response.Response;
import models.cdp.erknm.ErknmData;
import models.cdp.management.AccessRoot;
import models.cdp.management.ManagementAttribute;
import models.cdp.management.ManagementDocumentRoot;

import java.util.List;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.ManagementEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.FileUtils.readStringFromFile;

public class ManagementApiSteps {
    public static Response updateDocumentDataOfAGivenTypeViaPartial(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"USER-REG-REQUEST\" через JSON Patch (частичное)", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("MANAGEMENT_CRUD_PATCH_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(MANAGEMENT_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaPartialLdap(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"USER-REG-REQUEST\" через JSON Patch (частичное) с другим пареметром ldap", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("MANAGEMENT_CRUD_PATCH_ID_REQUEST_LDAP"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(MANAGEMENT_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static ManagementAttribute updateDocumentOfSpecifiedTypeUserRegRequestFull(ManagementAttribute atributManagement, String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа \"USER-REG-REQUEST\" (полное)", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true&skipUnchanged=false", MANAGEMENT_CRUD_UPDATE.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .body(atributManagement)
                    .put(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ManagementAttribute.class);
        });
    }

    public static Response sendANoticeOfAccessRightsDenialInAccordanceWithTheRequest(String documentId, int httpStatusCode) {
        return step("Отправить уведомление об отказе в правах доступа в соответствии с заявкой", () -> {
            String url = String.format("%s/%s/", MANAGEMENT_API_ACCESS_SEND_NOT, documentId);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getLogEntriesOfDocumentVirtualEntityOfCertainTypeUserRegRequest(String anyDocumentTypeCode,
                                                                                           String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа \"USER-REG-REQUEST\"", () -> {
            String url = String.format("%s/%s/%s/%s", MANAGEMENT_LOG.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getFullDetailsOfVirtualEntityDocumentLogEntryInManagement(String logId, int httpStatusCode) {
        return step("Получить полную информацию записи лога документа в management", () -> {
            String url = String.format("%s/%s/", MANAGEMENT_LOG_ROW.getUrl(), logId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response createFolderForTheSpecifiedDocumentInManagement(String documentId, int httpStatusCode) {
        return step("Создать папку для указанного документа в management", () -> {
            String url = String.format("%s/%s/", MANAGEMENT_API_ACCESS_CREATE_FOLDER.getUrl(), documentId);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeReceiveTheFolderIdForTheSpecifiedDocumentInManagement(Response response, String expectedValue) {
        step("Проверить, что получаем id папки для указанного документа в management", () -> {
            String actualValue = response.getBody().asString().trim();
            assertThat(actualValue)
                    .as("В ответе должен приходить id папки для указанного документа")
                    .isEqualTo(expectedValue);
        });
    }

    public static AccessRoot createDocumentWithTheAccessType(int httpStatusCode) {
        return step("Создать документ с типом \"ACCESS\"", () -> {
            String url = String.format("%s/", MANAGEMENT_API_DOCUMENT_ACCESS_CREATE.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("MANAGEMENT_API_DOCUMENT_ACCESS_CREATE"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AccessRoot.class);
        });
    }

    public static void checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedCode(AccessRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendCode) {
        step("Проверить, что создаётся code документа заданного типа" + expectedSubscriptionTypeCodeSendCode, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getAccess().getStatus().getCode();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeCodeSendCode, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeCodeSendCode);
        });
    }

    public static void checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedName(AccessRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendName) {
        step("Проверить, что создаётся name документа заданного типа" + expectedSubscriptionTypeCodeSendName, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getAccess().getStatus().getName();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeCodeSendName, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeCodeSendName);
        });
    }

    public static void checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedColor(AccessRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendColor) {
        step("Проверить, что создаётся color документа заданного типа" + expectedSubscriptionTypeCodeSendColor, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getAccess().getStatus().getColor();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeCodeSendColor, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeCodeSendColor);
        });
    }

    public static void verifyThatDocumentOfTheAccessTypeIsBeingCreated(AccessRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendCode, String expectedSubscriptionTypeCodeSendName, String expectedSubscriptionTypeCodeSendColor) {
        step("Проверить, что получаем документ с типом \"ACCESS\"", () -> {
            checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedCode(actualDocumentSend, expectedSubscriptionTypeCodeSendCode);
            checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedName(actualDocumentSend, expectedSubscriptionTypeCodeSendName);
            checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedColor(actualDocumentSend, expectedSubscriptionTypeCodeSendColor);
        });
    }

    public static AccessRoot deleteFolderForTheSpecifiedDocumentInAccess(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ с типом \"ACCESS\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", MANAGEMENT_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AccessRoot.class);
        });
    }

    public static void verifyThatDocumentOfTheAccessTypeIsBeingDelete(AccessRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendCode, String expectedSubscriptionTypeCodeSendName, String expectedSubscriptionTypeCodeSendColor) {
        step("Проверить, что удаляется документ с типом \"ACCESS\"", () -> {
            checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedCode(actualDocumentSend, expectedSubscriptionTypeCodeSendCode);
            checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedName(actualDocumentSend, expectedSubscriptionTypeCodeSendName);
            checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedColor(actualDocumentSend, expectedSubscriptionTypeCodeSendColor);
        });
    }

    public static ErknmData deleteAgainFolderForTheSpecifiedDocumentInAccess(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить  повторно документ с типом \"ACCESS\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", MANAGEMENT_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }
    public static void verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeAccess(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что документ действительно удалился для заданного типа \"ACCESS\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }
    public static ManagementDocumentRoot createDocumentOfTheSpecifiedTypeUserRegRequest(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать документ заданного типа \"USER-REG-REQUEST\"", () -> {
            String url = String.format("%s/%s?flagReindex=true", MANAGEMENT_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("MANAGEMENT_CRUD_CREATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ManagementDocumentRoot.class);
        });
    }

    public static void checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedCodeUser(ManagementDocumentRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendCode) {
        step("Проверить, что создаётся code документа заданного типа \"USER-REG-REQUEST\"" + expectedSubscriptionTypeCodeSendCode, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getDocument().getStatus().getCode();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeCodeSendCode, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeCodeSendCode);
        });
    }

    public static void checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedNameUser(ManagementDocumentRoot actualDocumentSend, String
            expectedSubscriptionTypeNameSendCode) {
        step("Проверить, что создаётся name документа заданного типа \"USER-REG-REQUEST\"" + expectedSubscriptionTypeNameSendCode, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getDocument().getStatus().getName();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeNameSendCode, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeNameSendCode);
        });
    }

    public static void checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedColorUser(ManagementDocumentRoot actualDocumentSend, String
            expectedSubscriptionTypeColorSendCode) {
        step("Проверить, что создаётся color документа заданного типа \"USER-REG-REQUEST\"" + expectedSubscriptionTypeColorSendCode, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getDocument().getStatus().getColor();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeColorSendCode, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeColorSendCode);
        });
    }

    public static void verifyThatDocumentOfTheSpecifiedTypeUserRegRequestIsBeingCreated(ManagementDocumentRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendCode, String expectedSubscriptionTypeNameSendCode, String expectedSubscriptionTypeColorSendCode) {
        step("Проверить, что создаётся документ заданного типа \"USER-REG-REQUEST\"", () -> {
            checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedCodeUser(actualDocumentSend, expectedSubscriptionTypeCodeSendCode);
            checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedNameUser(actualDocumentSend, expectedSubscriptionTypeNameSendCode);
            checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedColorUser(actualDocumentSend, expectedSubscriptionTypeColorSendCode);
        });
    }

    public static ManagementDocumentRoot deleteDocumentOfTheSpecifiedTypeUserRegRequest(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"USER-REG-REQUEST\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", MANAGEMENT_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ManagementDocumentRoot.class);
        });
    }

    public static void verifyThatDocumentOfTheSpecifiedTypeUserRegRequestIsBeingDelete(ManagementDocumentRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendCode, String expectedSubscriptionTypeNameSendCode, String expectedSubscriptionTypeColorSendCode) {
        step("Проверить, что удаляется документ заданного типа \"USER-REG-REQUEST\"", () -> {
            checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedCodeUser(actualDocumentSend, expectedSubscriptionTypeCodeSendCode);
            checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedNameUser(actualDocumentSend, expectedSubscriptionTypeNameSendCode);
            checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedColorUser(actualDocumentSend, expectedSubscriptionTypeColorSendCode);
        });
    }

    public static ErknmData deleteAgainDocumentOfTheSpecifiedTypeUserRegRequest(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить повторно документ заданного типа \"USER-REG-REQUEST\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", MANAGEMENT_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeUserRegRequest(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что документ действительно удалился для заданного типа \"USER-REG-REQUEST\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response setAccessRightsAccordingToTheApplication(String documentId, int httpStatusCode) {
        return step("Установить права доступа в соответствии с заявкой", () -> {
            String url = String.format("%s/%s/", MANAGEMENT_API_ACCESS_SET.getUrl(), documentId);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static ErknmData setAccessRightsAccordingToRequestNotOfTypeAccess(String documentId, int httpStatusCode) {
        return step("Установить права доступа в соответствии с заявкой не с типом \"ACCESS\"", () -> {
            String url = String.format("%s/%s/", MANAGEMENT_API_ACCESS_SET.getUrl(), documentId);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreReceivingAccessRightsWithTheAccessType(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем права доступа с типом \"ACCESS\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }
}


