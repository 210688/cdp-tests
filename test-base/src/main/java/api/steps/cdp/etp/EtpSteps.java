package api.steps.cdp.etp;

import io.restassured.response.Response;
import models.cdp.etp.EtpCrudItem;
import models.cdp.etp.EtpData;
import models.cdp.etp.ResponseStatusForPguItem;
import models.cdp.etp.StatusWrapper;
import models.cdp.unom.UnomDoc;
import utils.FileUtils;


import java.io.File;
import java.nio.file.Files;
import java.util.List;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.Endpoints.*;
import static data.endpoints.EtpEndpoint.*;
import static data.endpoints.UserProfileEndpoint.USERPROFILE_DOCUMENT_TYPES_USERPROFILE;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.JsonUtils.jsonStringToListObjects;


public class EtpSteps {

    public static EtpData acceptanceOfPSUStatusAccordingToVersion(String messageId, int httpStatusCode) {
        return step("Прием статуса ПГУ по версии 6.1 с некорректным телом сообщения", () -> {
            Response response = givenServiceUser()
                    .body("d")
                    .post(ETP_ENDPOINT + "/status/upload/sys_StatusForPgu6.1/{messageId}", messageId)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(EtpData.class);
        });
    }

    public static void uploadStatusForPgu6_1(String messageId, String serviceNumber, int httpStatusCode) {
        step("Прием статуса ПГУ по версии 6.1", () -> {
            String requestMessage = FileUtils.readStringFromFile(getDocumentValue("MESSAGE_FOR_PGU"));
            requestMessage = requestMessage.replace("{SERVICE_NUMBER}", serviceNumber);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ETP_ENDPOINT + "/status/upload/sys_StatusForPgu6.1/{messageId}", messageId)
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
            String filePath = getDocumentValue("ETP_CRUD_PATCH_ID_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(ETP_CRUD_PATCH_ID + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }
    public static Response updateDocumentDataOfTheGivenTypeStatusForPguStateViaJsonPatchPartialPutWithWithModifiedXml(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"STATUS-FOR-PGU-STATE\" через метод PUT c изменённым xml \"Prepared!\"", () -> {
            String filePath = getDocumentValue("ETP_CRUD_PATCH_ID_REQUEST_XML");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(ETP_CRUD_PATCH_ID + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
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
                    .patch(ETP_CRUD_PATCH_ID_CONTROLLER + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentOfSpecifiedTypeStatusForPguStateFull(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить документ заданного типа \"STATUS-FOR-PGU-STATE\" (полное)", () -> {
            String filePath = getDocumentValue("ETP_CRUD_UPDATE_ID_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(ETP_CRUD_UPDATE_ID + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentOfGivenTypeStatusForPguStateFullWithChangedParameterCurrentAttemptNumber(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить документ заданного типа \"STATUS-FOR-PGU-STATE\" (полное) с изменным параметром \"currentAttemptNumber\"", () -> {
            String filePath = getDocumentValue("ETP_CRUD_UPDATE_ID_REQUEST_CHANGE");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(ETP_CRUD_UPDATE_ID + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response searchForDocumentsOfTheGivenTypeStatusForPguV61ByJsonNodes(String anyDocumentTypeCode, int expectedHttpStatusCode) {
        return step("Поиск документов заданного типа \"STATUS-FOR-PGU-V61\"", () -> {
            String filePath = getDocumentValue("ETP_CRUD_FIND_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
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

    public static Response getDescriptionOfDocumentTypePguStatusV60 (int httpStatusCode) {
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
}
