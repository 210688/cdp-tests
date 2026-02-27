package ru.mos.smart.cdp.api;

import api.steps.cdp.management.ManagementApiSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageAndLcsOnly;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.erknm.ErknmData;
import models.cdp.management.AccessRoot;
import models.cdp.management.ManagementAttribute;
import models.cdp.management.ManagementDocument;
import models.cdp.management.ManagementDocumentRoot;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static api.steps.cdp.management.ManagementApiSteps.updateDocumentDataOfAGivenTypeViaPartialLdap;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.ErrorMessageApi.*;
import static utils.FileUtils.readStringFromFile;


@Epic("OASI")
@Feature("CDP")
@Story("MANAGEMENT")
public class ManagementTests {
    @Test
    @AllureId("25362")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("management"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа \"USER-REG-REQUEST\" через JSON Patch (частичное)")
    @Description("Проверить, что обновляются данные документа заданного типа \"USER-REG-REQUEST\" через JSON Patch (частичное)")
    void updateDocumentDataOfAGivenTypeViaPartial() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MANAGEMENT_CRUD_PATCH_ID_RESPONSE"));
        Response response = ManagementApiSteps.updateDocumentDataOfAGivenTypeViaPartial
                ("USER-REG-REQUEST", getDocumentValue("MANAGEMENT_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа \"USER-REG-REQUEST\" " +
                "через JSON Patch (частичное)", expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("MANAGEMENT_CRUD_PATCH_ID_RESPONSE_LDAP"));
        Response responses = updateDocumentDataOfAGivenTypeViaPartialLdap
                ("USER-REG-REQUEST", getDocumentValue("MANAGEMENT_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа \"USER-REG-REQUEST\"" +
                " через JSON Patch (частичное) с другим пареметром ldap", expectedResponses, responses);
    }

    @Test
    @AllureId("25363")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("management"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Обновить документ заданного типа \"USER-REG-REQUEST\" (полное)")
    @Description("Проверить, что обновляется документ заданного типа \"USER-REG-REQUEST\" (полное)")
    void updateDocumentOfSpecifiedTypeUser() throws IOException {
        String documentId = getDocumentValue("MANAGEMENT_CRUD_UODATE_ID");
        updateDocumentAndCheck(documentId, getDocumentValue("MANAGEMENT_CRUD_UODATE_NUMBER"),
                "MANAGEMENT_CRUD_UODATE_RESPONSE",
                "Проверить, что обновляется документ заданного типа \"USER-REG-REQUEST\" (полное)");
        updateDocumentAndCheck(documentId, getDocumentValue("MANAGEMENT_CRUD_UODATE_NUMBER_RENAME"),
                "MANAGEMENT_CRUD_UODATE_RESPONSE_RENAME",
                "Проверить, что обновляется документ заданного типа \"USER-REG-REQUEST\" (полное) с изменённым documentNumber");
    }

    private void updateDocumentAndCheck(String documentId, String documentNumber, String responseFileKey, String checkMessage) throws IOException {
        ManagementAttribute managementAttribute = createManagementAttribute(documentId, documentNumber);
        performUpdateAndCheck(managementAttribute, responseFileKey, checkMessage);
    }

    private ManagementAttribute createManagementAttribute(String documentId, String documentNumber) {
        ManagementDocument managementDocument = new ManagementDocument()
                .setDocumentId(documentId)
                .setDocumentNumber(Integer.parseInt(documentNumber));

        return new ManagementAttribute()
                .setId(documentId)
                .setAccess(managementDocument);
    }

    private void performUpdateAndCheck(ManagementAttribute managementAttribute, String responseFileKey, String checkMessage) throws IOException {
        ManagementAttribute response = ManagementApiSteps.updateDocumentOfSpecifiedTypeUserRegRequestFull(
                managementAttribute, "ACCESS", managementAttribute.getId(), 200
        );
        String expectedResponse = readStringFromFile(getDocumentValue(responseFileKey));
        checkJsonEquality(checkMessage, expectedResponse, response);
    }

    @Test
    @AllureId("25364")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("management"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа \"USER-REG-REQUEST\"")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"USER-REG-REQUEST\"")
    void getLogEntriesOfDocumentVirtualEntityOfCertainTypeUserRegRequest() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MANAGEMENT_LOG_RESPONSE"));
        Response response = ManagementApiSteps.getLogEntriesOfDocumentVirtualEntityOfCertainTypeUserRegRequest("USER-REG-REQUEST",
                getDocumentValue("MANAGEMENT_LOG_ID"), "ASC", SC_OK);
        checkJsonEquality("Проверить, что получаем записи лога документа/виртуальной сущности определенного" +
                " типа \"USER-REG-REQUEST\"", expectedResponse, response);
    }

    @Test
    @AllureId("25366")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("management"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить полную информацию записи лога документа в management")
    @Description("Проверить, что получаем полную информацию записи лога документа в management")
    void getFullDetailsOfVirtualEntityDocumentLogEntryInManagement() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MANAGEMENT_LOG_ROW_RESPONSE"));
        Response response = ManagementApiSteps.getFullDetailsOfVirtualEntityDocumentLogEntryInManagement(getDocumentValue("MANAGEMENT_LOG_ROW_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем полную информацию записи лога документа в management",
                expectedResponse, response);
    }

    @Test
    @AllureId("25355")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("management"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Создать папку для указанного документа в management")
    @Description("Проверить, что получаем id папки для указанного документа в management")
    void createFolderForTheSpecifiedDocumentInManagement() {
        String expectedResponse = getDocumentValue("MANAGEMENT_API_ACCESS_CREATE_FOLDER_ID");
        Response response = ManagementApiSteps.createFolderForTheSpecifiedDocumentInManagement(getDocumentValue("MANAGEMENT_CRUD_UODATE_ID"), SC_OK);
        ManagementApiSteps.verifyThatWeReceiveTheFolderIdForTheSpecifiedDocumentInManagement(response, expectedResponse);
    }

    @Test
    @OnPreprodAndStageAndLcsOnly
    @Comment(description = "Нельзя создавать документы на проде для management")
    @AllureId("25360")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("management"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
            @Tag("onPreprodAndStageOnly")})
    @DisplayName("Создать документ заданного типа \"USER-REG-REQUEST\"")
    @Description("Проверить, что создаётся документ заданного типа \"USER-REG-REQUEST\"")
    void createDocumentOfTheSpecifiedTypeUserRegRequest() {
        ManagementDocumentRoot actualDocumentSend = ManagementApiSteps.createDocumentOfTheSpecifiedTypeUserRegRequest("USER-REG-REQUEST", SC_OK);
        ManagementApiSteps.verifyThatDocumentOfTheSpecifiedTypeUserRegRequestIsBeingCreated(actualDocumentSend, "new",
                "Заявка подана", "primary");
        String eventId = actualDocumentSend.getId();
        ManagementDocumentRoot documentDelete = ManagementApiSteps.deleteDocumentOfTheSpecifiedTypeUserRegRequest(eventId, "USER-REG-REQUEST", SC_OK);
        ManagementApiSteps.verifyThatDocumentOfTheSpecifiedTypeUserRegRequestIsBeingDelete(documentDelete, "new",
                "Заявка подана", "primary");
        ErknmData errorMessage = ManagementApiSteps.deleteAgainDocumentOfTheSpecifiedTypeUserRegRequest(eventId, "USER-REG-REQUEST", SC_NOT_FOUND);
        ManagementApiSteps.verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeUserRegRequest(errorMessage, DELETE_DOCUMENT_USER_REG_REQUEST.content);
    }

    @Test
    @OnPreprodAndStageAndLcsOnly
    @Comment(description = "Нельзя создавать документы на проде для management")
    @AllureId("25354")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("management"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
            @Tag("onPreprodAndStageOnly")})
    @DisplayName("Создать документ с типом \"ACCESS\"")
    @Description("Проверить, что получаем документ с типом \"ACCESS\"")
    void createDocumentWithTheAccessType() {
        AccessRoot actualDocumentSend = ManagementApiSteps.createDocumentWithTheAccessType(SC_OK);
        ManagementApiSteps.verifyThatDocumentOfTheAccessTypeIsBeingCreated(actualDocumentSend, "new",
                "Заявка подана", "primary");
        String eventId = actualDocumentSend.getId();
        AccessRoot documentDelete = ManagementApiSteps.deleteFolderForTheSpecifiedDocumentInAccess(eventId, "ACCESS", SC_OK);
        ManagementApiSteps.verifyThatDocumentOfTheAccessTypeIsBeingDelete(documentDelete, "new",
                "Заявка подана", "primary");
        ErknmData errorMessage = ManagementApiSteps.deleteAgainFolderForTheSpecifiedDocumentInAccess(eventId, "ACCESS", SC_NOT_FOUND);
        ManagementApiSteps.verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeAccess(errorMessage, DELETE_DOCUMENT_ACCESS.content);
    }

    @Test
    @AllureId("25359")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("management"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"), @Tag("prod")})
    @DisplayName("Установить права доступа в соответствии с заявкой")
    @Description("Проверить, что получаем права доступа с типом \"ACCESS\"")
    void setAccessRightsAccordingToTheApplication() {
        ManagementApiSteps.setAccessRightsAccordingToTheApplication(getDocumentValue("MANAGEMENT_CRUD_UODATE_ID"), SC_OK);
        ErknmData errorMessage = ManagementApiSteps.setAccessRightsAccordingToRequestNotOfTypeAccess("!", SC_NOT_FOUND);
        ManagementApiSteps.verifyThatWeAreReceivingAccessRightsWithTheAccessType(errorMessage, VERIFY_DOCUMENT_ACCESS.content);
    }
}

