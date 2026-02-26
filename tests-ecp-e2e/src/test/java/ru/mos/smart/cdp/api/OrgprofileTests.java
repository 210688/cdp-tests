package ru.mos.smart.cdp.api;

import api.steps.cdp.orgprofile.OrgprofileApiSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Defect;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageAndLcsOnly;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.erknm.ErknmData;
import models.cdp.orgprofile.OrgProfileRoot;
import models.cdp.orgprofile.OrgprofileAtribut;
import models.cdp.orgprofile.OrgprofileUpdate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static api.steps.cdp.orgprofile.OrgprofileApiSteps.updateDocumentDataOfTheSpecifiedTypeOrgprofileViaJsonPatchPartialPutParentCode;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static utils.AssertionUtils.JsonAssertions.*;
import static utils.ErrorMessage.DELETE_DOCUMENT_ORGPROFILE;
import static utils.FileUtils.readStringFromFile;


@Epic("OASI")
@Feature("CDP")
@Story("ORGPROFILE")
public class OrgprofileTests {
    @Test
    @Defect({"https://itpm.mos.ru/browse/CDP-1484"})
    @OnPreprodAndStageAndLcsOnly
    @AllureId("24858")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("onlyStageAndPreprod"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Cоздать профиль по организациям из LDAP")
    @Description("Проверить, что создаётся профиль по организациям из LDAP")
    void createAProfileByOrganizationFromLdap() {
        OrgprofileApiSteps.checkThatProfileIsCreatedForOrganizationsFromLdap(SC_OK);
    }

    @Test
    @AllureId("24828")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа \"ORGPROFILE\" через JSON Patch (частичное) PATCH")
    @Description("Проверить, что обновляются данные документа заданного типа \"ORGPROFILE\" через JSON Patch (частичное) PATCH")
    void updateDocumentDataOfTheSpecifiedTypeOrgprofileViaJsonPatchPartialPatch() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ORGPROFILE_CRUD_PATCH_ID_RESPONSE"));
        Response response = OrgprofileApiSteps.updateDocumentDataOfTheSpecifiedTypeOrgprofileViaJsonPatchPartialPatch
                ("ORGPROFILE", getDocumentValue("ORGPROFILE_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа \"ORGPROFILE\" через" +
                " JSON Patch (частичное) PATCH", expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("ORGPROFILE_CRUD_PATCH_ID_RESPONSE_PARENTCODE"));
        Response responses = OrgprofileApiSteps.updateDocumentDataOfTheSpecifiedTypeOrgprofileViaJsonPatchPartialPatchParentCode
                ("ORGPROFILE", getDocumentValue("ORGPROFILE_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа \"ORGPROFILE\" через" +
                " JSON Patch (частичное) PATCH c изменённым значением parentCode", expectedResponses, responses);
    }

    @Test
    @AllureId("24827")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа \"ORGPROFILE\" через метод PUT с изменнём параметром parentCode \"AO_AEREKO!\"")
    @Description("Проверить, что обновляются данные документа заданного типа \"ORGPROFILE\" через метод PUT с изменнём параметром parentCode \"AO_AEREKO!\"")
    void updateDocumentDataOfTheSpecifiedTypeOrgprofileViaJsonPatchPartialPut() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ORGPROFILE_CRUD_PATCH_ID_RESPONSE"));
        Response response = OrgprofileApiSteps.updateDocumentDataOfTheSpecifiedTypeOrgprofileViaJsonPatchPartialPut
                ("ORGPROFILE", getDocumentValue("ORGPROFILE_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа \"ORGPROFILE\" через метод PUT с изменнём параметром parentCode \"AO_AEREKO!\"", expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("ORGPROFILE_CRUD_PATCH_ID_RESPONSE_PARENTCODE"));
        Response responses = updateDocumentDataOfTheSpecifiedTypeOrgprofileViaJsonPatchPartialPutParentCode
                ("ORGPROFILE", getDocumentValue("ORGPROFILE_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа \"ORGPROFILE\" через" +
                " метод PUT с изменнём параметром parentCode \"123\"", expectedResponses, responses);
    }

    @Test
    @AllureId("24863")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить xsd-схемы по имени схемы \"orgprofile\"")
    @Description("Проверить, что получаем xsd-схемы по имени схемы \"orgprofile\"")
    void getXsdSchemasBySchemaNameOrgprofile() throws IOException {
        String expectedResponses = readStringFromFile(getDocumentValue("ORGPROFILE_SCHEMA_BY_XSD_RESPONSE"));
        Response responses = OrgprofileApiSteps.getXsdSchemasBySchemaNameOrgprofile("orgprofile", SC_OK);
        checkXmlEquality("Проверить, что получаем xsd-схемы по имени схемы \"orgprofile\"", expectedResponses, responses);
    }

    @Test
    @AllureId("24852")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Поиск документов заданного типа \"ORGPROFILE\" по узлам JSON")
    @Description("Получить поиск документов заданного типа \"ORGPROFILE\" по узлам JSON")
    void searchForDocumentsOfTheSpecifiedTypeOrgprofileByJsonNodes() throws IOException {
        String expectedResponses = readStringFromFile(getDocumentValue("ORGPROFILE_CRUD_FIND_RESPONSE"));
        Response responses = OrgprofileApiSteps.searchForDocumentsOfTheSpecifiedTypeOrgprofileByJsonNodes("ORGPROFILE", SC_OK);
        checkJsonEquality("Проверить, что получаем поиск документов заданного типа \"ORGPROFILE\" по узлам" +
                " JSON", expectedResponses, responses);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2335")
    @AllureId("24867")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"),
    @Tag("defect")})
    @DisplayName("Получить данные профиля организации по имени схемы \"orgprofile\"")
    @Description("Проверить, что получаем данные профиля организации по имени схемы \"orgprofile\"")
    void getOrGenerateJsonExampleBySchemaName() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ORGPROFILE_SCHEMA_SAMPLE_BY_XSD_RESPONSE"));
        Response response = OrgprofileApiSteps.getOrGenerateJsonExampleBySchemaName("orgprofile", SC_OK);
        checkJsonEquality("Проверить, что получаем данные профиля организации по имени схемы \"orgprofile\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24864")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить описание xsd-схемы в json-формате по типу документа \"ORGPROFILE\"")
    @Description("Проверить, что получаем описание xsd-схемы в json-формате по типу документа \"ORGPROFILE\"")
    void getOrGenerateXsdSchemaDescriptionInJsonFormatByDocumentTypeOrgprofile() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ORGPROFILE_SCHEMA_JSON_REPRESENTATION_RESPONSE"));
        Response response = OrgprofileApiSteps.getOrGenerateXsdSchemaDescriptionInJsonFormatByDocumentTypeOrgprofile("ORGPROFILE", SC_OK);
        checkJsonEquality("Проверить, что получаем описание xsd-схемы в json-формате по типу документа \"ORGPROFILE\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24865")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить описание xsd-схемы в json-формате по имени схемы \"orgprofile\"")
    @Description("Проверить, что получаем описание xsd-схемы в json-формате по имени схемы \"orgprofile\"")
    void getOrGenerateXsdSchemaDescriptionInJsonFormatBySchemaNameOrgprofile() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ORGPROFILE_SCHEMA_JSON_REPRESENTATION_RESPONSE"));
        Response response = OrgprofileApiSteps.getOrGenerateXsdSchemaDescriptionInJsonFormatBySchemaNameOrgprofile("orgprofile", SC_OK);
        checkJsonEquality("Проверить, что получаем описание xsd-схемы в json-формате по имени схемы \"orgprofile\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24866")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить json-пример по типу документа \"ORGPROFILE\"")
    @Description("Проверить, что получаем json-пример по типу документа \"ORGPROFILE\"")
    void getOrGenerateJsonExampleByDocumentTypeOrgprofile() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ORGPROFILE_SCHEMA_JSON_REPRESENTATION_RESPONSE"));
        Response response = OrgprofileApiSteps.getOrGenerateJsonExampleByDocumentTypeOrgprofile("ORGPROFILE", SC_OK);
        checkJsonEquality("Проверить, что получаем json-пример по типу документа \"ORGPROFILE\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24829")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Обновить документ заданного типа \"ORGPROFILE\" (полное)")
    @Description("Проверить, что обновляем документ заданного типа \"ORGPROFILE\" (полное) с изменнёным параметром code")
    void refactoringUpdateDocumentOfSpecifiedTypeOrgprofileFull() throws IOException {
        String documentId = getDocumentValue("ORGPROFILE_CRUD_UPDATE_ID");
        updateDocumentAndCheck(documentId, "ORGPROFILE_CRUD_UPDATE_CODE", "ORGPROFILE_CRUD_UPDATE_RESPONSE",
                "Проверить, что обновляем документ заданного типа \"ORGPROFILE\" (полное)");
        updateDocumentAndCheck(documentId, "ORGPROFILE_CRUD_UPDATE_CODE_RENAME", "ORGPROFILE_CRUD_UPDATE_RESPONSE_RENAME",
                "Проверить, что обновляем документ заданного типа \"ORGPROFILE\" (полное) с изначальным параметром code");
    }

    @Test
    @AllureId("24854")
    @Owner("Kozlov")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить описание типов документов \"MAIL\", \"ORGPROFILE\" по модулю \"ORGPROFILE\"")
    @Description("Проверить получение описания типов документов \"MAIL\", \"ORGPROFILE\" по модулю \"ORGPROFILE\"")
    void getDescriptionAllTypesOfOrgprofileDocuments() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ORGPROFILE_DOCUMENT_TYPES_ALL_RESPONSE"));
        Response response = OrgprofileApiSteps.getDescriptionAllTypesOfOrgprofileDocuments(SC_OK);
        checkJsonEquality("Проверить получение описания типов документов \"MAIL\", \"ORGPROFILE\" по модулю \"ORGPROFILE\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24853")
    @Owner("Kozlov")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить описание типа документа \"ORGPROFILE\" по модулю \"ORGPROFILE\"")
    @Description("Проверить получение описания типа документа \"ORGPROFILE\" по модулю \"ORGPROFILE\"")
    void getDescriptionOfDocumentTypeOrgprofile() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ORGPROFILE_DOCUMENT_TYPES_ORGPROFILE_RESPONSE"));
        Response response = OrgprofileApiSteps.getDescriptionOfDocumentTypeOrgprofile(SC_OK);
        checkJsonEquality("Проверить получение описания типа документа \"ORGPROFILE\" по модулю \"ORGPROFILE\"",
                expectedResponse, response);
    }

    private void updateDocumentAndCheck(String documentId, String codeKey, String responseFileKey, String checkMessage) throws IOException {
        OrgprofileAtribut orgprofileAttribute = createOrgprofileAtribut(documentId, getDocumentValue(codeKey));
        performUpdateAndCheck(orgprofileAttribute, responseFileKey, checkMessage, documentId);
    }

    private OrgprofileAtribut createOrgprofileAtribut(String documentId, String code) {
        OrgprofileUpdate orgprofileUpdate = new OrgprofileUpdate()
                .setDocumentId(documentId)
                .setCode(code);
        return new OrgprofileAtribut()
                .setOrgprofile(orgprofileUpdate)
                .setId(documentId);
    }

    private void performUpdateAndCheck(OrgprofileAtribut orgprofileAtribut, String responseFileKey, String checkMessage, String documentId) throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue(responseFileKey));
        OrgprofileAtribut response = OrgprofileApiSteps.updateDocumentOfSpecifiedTypeOrgprofileFull(
                orgprofileAtribut, "ORGPROFILE", documentId, 200
        );
        checkJsonEquality(checkMessage, expectedResponse, response);
    }

    @Test
    @AllureId("24860")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить профиль организации по коду \"KL\"")
    @Description("Проверить, что получаем профиль организации по коду \"KL\"")
    void getOrganizationProfileByCodeKrlb() throws IOException {
        List<String> codes = Arrays.asList("KL");
        String expectedResponse = readStringFromFile(getDocumentValue("ORGPROFILE_GET_ORGPROFILES_BY_CODES_RESPONSE"));
        Response response = OrgprofileApiSteps.getOrganizationProfileByCodeKrlb(codes, SC_OK);
        checkJsonEquality("Проверить, что получаем профиль организации по коду \"KL\"",
                expectedResponse, response);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-1661")
    @AllureId("24861")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"),
            @Tag("defect")})
    @DisplayName("Отправить уведомления о результатах настройки синонимии")
    @Description("Проверить, что отправяляются уведомления о результатах настройки синонимии")
    void sendNotificationsAboutSynonymySettingsResults() {
        OrgprofileApiSteps.sendNotificationsAboutSynonymySettingsResults("!", SC_NOT_FOUND);
    }

    @Test
    @AllureId("24830")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить записи лога документа/виртуальной сущности типа \"ORGPROFILE\"")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности типа \"ORGPROFILE\"")
    void getLogRecordsOfDocumentVirtualEntityOfTypeOrgprofile() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ORGPROFILE_LOG_DOC_ID_RESPONSE"));
        Response response = OrgprofileApiSteps.getLogRecordsOfDocumentVirtualEntityOfTypeOrgprofile("ORGPROFILE",
                getDocumentValue("ORGPROFILE_CRUD_PATCH_ID"), "ASC", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем записи лога документа/виртуальной сущности типа \"ORGPROFILE\"",
                expectedResponse,
                response,
                "id",
                getDocumentValue("ORGPROFILE_LOG_ID"));
    }

    @Test
    @AllureId("24831")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить записи лога документа \"ORGPROFILE\" с тем же идентификатором")
    @Description("Проверить, что получаем записи лога документа \"ORGPROFILE\" с тем же идентификатором")
    void getLogRecordsOfDocumentOrgprofileWithTheSameId() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ORGPROFILE_LOG_DOC_ID_ALL_TYPES_RESPONSE"));
        Response response = OrgprofileApiSteps.getLogRecordsOfDocumentOrgprofileWithTheSameId(getDocumentValue("ORGPROFILE_LOG_DOC_ID_ALL_TYPES"),
                "ASC", SC_OK);
        checkJsonEquality("Проверить, что получаем записи лога документа" +
                        " \"ORGPROFILE\" с тем же идентификатором",
                expectedResponse, response);
    }

    @Test
    @AllureId("24849")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить документы заданного типа \"ORGPROFILE\" по массиву идентификаторов")
    @Description("Проверить, что получаем документы заданного типа \"ORGPROFILE\" по массиву идентификаторов")
    void getDocumentsOfTheSpecifiedTypeOrgprofileByArrayOfIdentifiers() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ORGPROFILE_CRUD_FETCH_RESPONSE"));
        Response response = OrgprofileApiSteps.getDocumentsOfTheSpecifiedTypeOrgprofileByArrayOfIdentifiers("ORGPROFILE", SC_OK);
        checkJsonEquality("Проверить, что получаем документы заданного типа \"ORGPROFILE\" по массиву идентификаторов",
                expectedResponse, response);
    }

    @Test
    @AllureId("24850")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить документ заданного типа \"ORGPROFILE\"по идентификатору")
    @Description("Проверить, что получаем документ заданного типа \"ORGPROFILE\"по идентификатору")
    void getDocumentOfTheSpecifiedTypeOrprofileByIdentifier() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ORGPROFILE_CRUD_FETCH_ID_RESPONSE"));
        Response response = OrgprofileApiSteps.getDocumentOfTheSpecifiedTypeOrprofileByIdentifier("ORGPROFILE",
                getDocumentValue("ORGPROFILE_CRUD_FETCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем документ заданного типа \"ORGPROFILE\"по идентификатору",
                expectedResponse, response);
    }

    @Test
    @AllureId("24848")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить количество документов заданного типа \"ORGPROFILE\"")
    @Description("Проверить, что получаем количество документов заданного типа \"ORGPROFILE\"")
    void getTheNumberOfDocumentsOfTheSpecifiedTypeOrgprofile() {
        Response response = OrgprofileApiSteps.getTheNumberOfDocumentsOfTheSpecifiedTypeOrgprofile("ORGPROFILE", SC_OK);
        OrgprofileApiSteps.verifyThatWeReceiveTheNumberOfDocumentsOfTheSpecifiedTypeOrgprofile(response);
    }

    @Test
    @AllureId("24833")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Получить полную информацию записи лога документа в orgprofile")
    @Description("Проверить, что получаем полную информацию записи лога документа в orgprofile")
    void getFullDetailsOfDocumentVirtualEntityLogEntryInOrgprofile() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ORGPROFILE_LOG_ID_RESPONSE"));
        Response response = OrgprofileApiSteps.getFullDetailsOfDocumentVirtualEntityLogEntryInOrgprofile(getDocumentValue("ORGPROFILE_LOG_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем полную информацию записи лога документа в orgprofile",
                expectedResponse, response);
    }

    @Test
    @AllureId("24851")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Постраничное получение документов заданного типа \"ORGPROFILE\"")
    @Description("Проверить, что приходят постранично документы заданного типа \"ORGPROFILE\"")
    void pageByPageRetrievalOfDocumentsOfTheSpecifiedOrgprofileType() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ORGPROFILE_CRUD_FETCH_ID_PAGE_NUM_RESPONSE"));
        Response response = OrgprofileApiSteps.pageByPageRetrievalOfDocumentsOfTheSpecifiedOrgprofileType("ORGPROFILE",
                "1", "16", SC_OK);
        checkJsonBlockEquality("Проверить, что приходят постранично документы заданного типа \"ORGPROFILE\"",
                expectedResponse,
                response,
                "id",
                getDocumentValue("ORGPROFILE_CRUD_FETCH_PAGE_NUM_ID"));
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2251")
    @AllureId("24857")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform"),
            @Tag("drfect")})
    @DisplayName("Создать профиль организаций")
    @Description("Проверить, что создаётся профиль организаций")
    void createAnOrganizationProfile() {
        OrgprofileApiSteps.createAnOrganizationProfile("!", SC_OK);
    }

    @Test
    @OnPreprodAndStageAndLcsOnly
    @Comment(description = "Нельзя создавать документы на проде для orgprofile")
    @AllureId("24826")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("orgprofile"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
            @Tag("onPreprodAndStageOnly")})
    @DisplayName("Создать документ заданного типа \"ORGPROFILE\"")
    @Description("Проверить, что создаётся документ заданного типа \"ORGPROFILE\"")
    void createDocumentOfTheSpecifiedTypeOrgprofile() {
        OrgProfileRoot actualDocumentSend = OrgprofileApiSteps.createDocumentOfTheSpecifiedTypeOrgprofile("ORGPROFILE", SC_OK);
        OrgprofileApiSteps.verifyThatDocumentOfTheSpecifiedTypeOrgprofileIsBeingCreated(actualDocumentSend,
                "123", "PREFEKTURA_SEVERO-VOSTOCHNOGO_ADMINISTRATIVNOGO_OKRUGA_GORODA_MOSKVY");
        String eventId = actualDocumentSend.getId();
        OrgProfileRoot documentDelete = OrgprofileApiSteps.deleteDocumentOfTheSpecifiedTypeOrgprofile(eventId, "ORGPROFILE", SC_OK);
        OrgprofileApiSteps.verifyThatDocumentOfTheSpecifiedTypeOrgprofileIsBeingDelete(documentDelete,
                "123", "PREFEKTURA_SEVERO-VOSTOCHNOGO_ADMINISTRATIVNOGO_OKRUGA_GORODA_MOSKVY");
        ErknmData errorMessage = OrgprofileApiSteps.deleteAgainDocumentOfTheSpecifiedTypeOrgprofile(eventId, "ORGPROFILE", SC_NOT_FOUND);
        OrgprofileApiSteps.verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeOrgprofile(errorMessage, DELETE_DOCUMENT_ORGPROFILE.content);
    }
}


