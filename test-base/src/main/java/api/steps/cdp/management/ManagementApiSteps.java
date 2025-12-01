package api.steps.cdp.management;

import io.restassured.response.Response;
import models.cdp.management.ManagementAttribute;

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
}


