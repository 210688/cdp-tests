package ru.mos.smart.cdp.api;

import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import ru.mos.smart.api.steps.cdp.management.ManagementApiSteps;
import ru.mos.smart.helpers.annotations.Layer;
import ru.mos.smart.models.management.ManagementAttribute;
import ru.mos.smart.models.management.ManagementDocument;

import static org.apache.http.HttpStatus.SC_OK;
import static ru.mos.smart.data.enums.DocumentValueProvider.getDocumentValue;
import static ru.mos.smart.helpers.utils.FileUtils.readStringFromFile;
import static ru.mos.smart.testutils.AssertionJsonUtils.JsonAssertions.checkJsonEquality;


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
    void updateDocumentDataOfAGivenTypeViaPartial() {
        String expectedResponse = readStringFromFile(getDocumentValue("MANAGEMENT_CRUD_PATCH_ID_RESPONSE"));
        Response response = ManagementApiSteps.updateDocumentDataOfAGivenTypeViaPartial
                ("USER-REG-REQUEST", getDocumentValue("MANAGEMENT_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа \"USER-REG-REQUEST\" " +
                "через JSON Patch (частичное)", expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("MANAGEMENT_CRUD_PATCH_ID_RESPONSE_LDAP"));
        Response responses = ManagementApiSteps.updateDocumentDataOfAGivenTypeViaPartialLdap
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
    void updateDocumentOfSpecifiedTypeUser() {
        String documentId = getDocumentValue("MANAGEMENT_CRUD_UODATE_ID");
        updateDocumentAndCheck(documentId, getDocumentValue("MANAGEMENT_CRUD_UODATE_NUMBER"),
                "MANAGEMENT_CRUD_UODATE_RESPONSE",
                "Проверить, что обновляется документ заданного типа \"USER-REG-REQUEST\" (полное)");
        updateDocumentAndCheck(documentId, getDocumentValue("MANAGEMENT_CRUD_UODATE_NUMBER_RENAME"),
                "MANAGEMENT_CRUD_UODATE_RESPONSE_RENAME",
                "Проверить, что обновляется документ заданного типа \"USER-REG-REQUEST\" (полное) с изменённым documentNumber");
    }

    private void updateDocumentAndCheck(String documentId, String documentNumber, String responseFileKey, String checkMessage) {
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

    private void performUpdateAndCheck(ManagementAttribute managementAttribute, String responseFileKey, String checkMessage) {
        ManagementAttribute response = ManagementApiSteps.updateDocumentOfSpecifiedTypeUserRegRequestFull(
                managementAttribute, "ACCESS", managementAttribute.getId(), 200
        );
        String expectedResponse = readStringFromFile(getDocumentValue(responseFileKey));
        checkJsonEquality(checkMessage, expectedResponse, response);
    }
}

