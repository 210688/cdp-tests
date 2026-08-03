package ru.mos.smart.cdp.api;

import api.steps.cdp.addresses.AddressesSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Defect;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageAndLcsOnly;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.access.RolesList;
import models.cdp.addresses.AddressRoot;
import models.cdp.addresses.AddressesBuildingRoot;
import models.cdp.addresses.AddressesLandRoot;
import models.cdp.addresses.AddressesModel;
import models.cdp.addresses.addressesUpdate.AddressesAtribut;
import models.cdp.addresses.addressesUpdate.BuildingUpdate;
import models.cdp.addresses.doc.Address;
import models.cdp.addresses.doc.CreateAddressDocument;
import models.cdp.erknm.ErknmData;
import models.cdp.unom.UnomDoc;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static api.steps.cdp.addresses.AddressesSteps.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.*;
import static utils.AssertionUtils.JsonAssertions.checkJsonBlockEquality;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.ErrorMessageApi.*;
import static utils.FileUtils.readStringFromFile;

@Epic("OASI")
@Feature("CDP")
@Story("ADDRESSES")
public class AddressesTests {

    @Test
    @AllureId("21158")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform"), @Tag("negative")})
    @DisplayName("Поиск документов по невалидному номеру \"unom\"")
    @Description("Проверить, что отправке номера \"5067830000\", приходит пустой массив")
    void functionalityOfReceivingListsOfUsers() {
        UnomDoc[] document = getAddressesDocument("5067830000", SC_OK);
        getAnEmptyArray(document);
    }

    @Test
    @AllureId("20371")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Поиск документов по номеру \"unom\"")
    @Description("Проверить, что сервис отдает запись документа о предоставляемом в запросе дома по номеру \"unom\"")
    void checkServiceUnom() throws IOException {
        String expectedResponse = readStringFromFile("filesForTests/addresses/response/unomResponseBody.json");
        UnomDoc[] document = getAddressesDocument("5067830", SC_OK);
        checkDoc(document, expectedResponse);
        checkUnom(document, "5067830");
    }


    @Test
    @OnPreprodAndStageAndLcsOnly
    @Comment(description = "Запрещено создание документов на продуктивной среде")
    @AllureId("22308")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("onlyStageAndPreprod"), @Tag("ci")})
    @DisplayName("Получить документ")
    @Description("Проверить, что при отправке документа в ответе id документа")
    void getDocument() {
        Address address = new Address();
        CreateAddressDocument regRequestDataDocuments = new CreateAddressDocument()
                .setAddress(address)
                .setFolderId("")
                .setId("");
        AddressesModel createdDocument = createDocument(regRequestDataDocuments, SC_OK);
        String createdDocumentId = createdDocument.getId();
        AddressesModel addressesModel = AddressesSteps.getDocument(createdDocumentId, SC_OK);
        checkWhatsComingId(addressesModel, createdDocumentId);
    }

    @Test
    @AllureId("22312")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Получить описание типа документа")
    @Description("Проверить, что приходит ответ всех типов документов")
    void getDocumentTypeDescription() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_ENDPOINT_RESPONSE"));
        Response response = getAllDocumentType(SC_OK);
        checkJsonBlockEquality("Проверить, что приходит ответ всех типов документов", expectedResponse,
                response, "code", "CATALOG");
    }

    @Test
    @AllureId("24974")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Импорт документов адресов из ресурса")
    @Description("Проверить, что происходит импорт документов адресов из ресурса")
    void importingAddressDocumentsFromAResource() {
        Response response = AddressesSteps.importingAddressDocumentsFromAResource(SC_OK);
        checkThatTheImportOfAddressDocumentsFromTheResourceIsInProgress(response.getBody().asString());
    }

    @Test
    @AllureId("24947")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform"), @Tag("ci")})
    @DisplayName("Обновить данные документа \"1262964122\"")
    @Description("Проверить, что обновляются данные документы \"1262964122\" с value \"Тест\"")
    void updateDocumentData() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_UPDATE_ID_RESPONSE"));
        Response response = AddressesSteps.updateDocumentData("1262964122", SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документы \"1262964122\" с value \"Тест\"",
                expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("ADDRESSES_UPDATE_ID_RESPONSE_BY_DEFAULT"));
        Response responses = AddressesSteps.updateDocumentDataAgain("1262964122", SC_OK);
        checkJsonEquality("Проверить, что обновляются данные  документы \"1262964122\" с value \"внутригородская" +
                        " территория поселение Краснопахорское\"",
                expectedResponses, responses);
    }

    @Test
    @AllureId("24956")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Обновить данные документа через building")
    @Description("Проверить, что обновляются данные документы value дата через building")
    void updateDocumentDataViaBuilding() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_ID_RESPONSE"));
        Response response = AddressesSteps.updateDocumentDataViaBuilding(getDocumentValue("ADDRESSES_BUILDING_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документы value дата через building",
                expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_ID_RESPONSE_YEAR"));
        Response responses = refreshDocumentDataViaBuildingAgain(getDocumentValue("ADDRESSES_BUILDING_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документы constructionYear через building",
                expectedResponses, responses);
    }

    @Test
    @AllureId("24977")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа \"ADDRESS\" через JSON Patch (частичное) Patch в addresses")
    @Description("Проверить, что обновляются документа заданного типа \"ADDRESS\" для wkt через JSON Patch (частичное) Patch")
    void updateDocumentDataOfAGivenTypeViaJsonPatchPartialPatchAddresses() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_RESPONSE_WKT"));
        Response response = AddressesSteps.updateDocumentDataOfAGivenTypeViaJsonPatchPartialPatch("ADDRESS", "645668116", SC_OK);
        checkJsonEquality("Проверить, что обновляются документа заданного типа \"ADDRESS\" для wkt через JSON Patch (частичное) Patch",
                expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_RESPONSE_WKID"));
        Response responses = updateDocumentDataOfAGivenTypeViaJsonPatchPartialPatchAgain("ADDRESS", "645668116", SC_OK);
        checkJsonEquality("Проверить, что обновляются документа заданного типа \"ADDRESS\" для wkid через JSON Patch (частичное) Patch",
                expectedResponses, responses);
    }

    @Test
    @AllureId("24995")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Поиск документов заданного типа \"BUILDING\" по узлам JSON")
    @Description("Получить поиск документов заданного типа \"BUILDING\" по узлам JSON")
    void searchForDocumentsOfTheGivenTypeBuildingByJsonNodes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_RESPONSE"));
        Response response = AddressesSteps.searchForDocumentsOfTheGivenTypeBuildingByJsonNodes("BUILDING", SC_OK);
        checkJsonEquality("Проверить, что происходит поиск документов заданного типа \"BUILDING\" по узлам JSON",
                expectedResponse, response);
    }

    @Test
    @AllureId("24952")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Поиск документов \"ADDRESS\" по номеру БТИ")
    @Description("Проверить, что происходит поиск документов \"ADDRESS\" по номеру БТИ")
    void searchForDocumentsAddressesByBtiNumber() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_FIND_BY_UNOM_RESPONSE"));
        Response response = AddressesSteps.searchForDocumentsAddressesByBtiNumber("67205", SC_OK);
        checkJsonEquality("Проверить, что происходит поиск документов \"ADDRESS\" по номеру БТИ",
                expectedResponse, response);
    }

    @Test
    @AllureId("24978")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Обновить документ заданного типа \"BUILDING\" (полное)")
    @Description("Проверить, что обновляется документ заданного типа \"BUILDING\" (полное)")
    void updateDocumentOfSpecifiedTypeBuildingFull() throws IOException {
        String documentId1 = "2ed4f600-0205-44ae-8f54-a26558d99d77";
        String unom1 = "5038112";
        updateBuildingDocumentAndCheck(documentId1, unom1, "ADDRESSES_CRUD_UPDATE_RESPONSE",
                "Проверить, что обновляется документ заданного типа \"BUILDING\" (полное)");
        String documentId2 = "02fde784-3668-42bf-b309-d827dfdc5f92";
        String unom2 = "5110928";
        updateBuildingDocumentAndCheck(documentId2, unom2, "ADDRESSES_CRUD_UPDATE_RESPONSE_RENAME",
                "Проверить, что обновляется документ заданного типа \"BUILDING\" (полное) с другим телом запроса");

    }

    @Test
    @AllureId("24996")
    @Owner("Kozlov")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Получить описание типа документа \"BUILDING\" по приложению \"ADDRESSES\"")
    @Description("Проверить получение описания типа документа \"BUILDING\" по приложению \"ADDRESSES\"")
    void getDescriptionOfDocumentTypeAddresses() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_DOCUMENT_TYPES_BUILDING_RESPONSE"));
        Response response = AddressesSteps.getDescriptionOfDocumentTypeAddresses("BUILDING", SC_OK);
        checkJsonEquality("Проверить получение описания типа документа \"BUILDING\" по приложению \"ADDRESSES\"",
                expectedResponse, response);
    }

    private AddressesAtribut createAddressesAtribut(String documentId, String unom) {
        BuildingUpdate buildingUpdate = new BuildingUpdate()
                .setDocumentId(documentId)
                .setUnom(unom);

        return new AddressesAtribut()
                .setId(documentId)
                .setBuilding(buildingUpdate);
    }

    private void updateBuildingDocumentAndCheck(String documentId, String unom, String responseFileKey, String checkMessage) throws IOException {
        AddressesAtribut addressesAtribut = createAddressesAtribut(documentId, unom);
        AddressesAtribut response = AddressesSteps.updateDocumentOfSpecifiedTypeBuildingFull(
                addressesAtribut, "BUILDING", documentId, 200
        );
        String expectedResponse = readStringFromFile(getDocumentValue(responseFileKey));
        checkJsonEquality(checkMessage, expectedResponse, response);
    }

    @Test
    @AllureId("24949")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Получить документы по идентификаторам")
    @Description("Проверить, что получаем документы по идентификаторам")
    void getDocumentsByIdentifiers() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_FIND_BY_GLOBAL_IDS_RESPONSE"));
        Response response = AddressesSteps.getDocumentsByIdentifiers(SC_OK);
        checkJsonEquality("Проверить, что получаем документы по идентификаторам",
                expectedResponse, response);
    }

    @Test
    @AllureId("24953")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Получить документ по номеру БТИ")
    @Description("Проверить, что получаем документ по номеру БТИ")
    void getDocumentByBtiNumber() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_FETCH_BY_UNOM_RESPONSE"));
        Response response = AddressesSteps.getDocumentByBtiNumber("1", SC_OK);
        checkJsonEquality("Проверить, что получаем документ по номеру БТИ",
                expectedResponse, response);
    }

    @Test
    @AllureId("24967")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"),
            @Tag("platform")})
    @DisplayName("Получить документы по номерам БТИ")
    @Description("Проверить, что получаем документы по номерам БТИ")
    void obtainDocumentsByBtiNumbers() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_FIND_BY_UNOM_RESPONSE"));
        Response response = AddressesSteps.obtainDocumentsByBtiNumbers(SC_OK);
        checkJsonEquality("Проверить, что получаем документы по номерам БТИ",
                expectedResponse, response);
    }

    @Test
    @AllureId("24968")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Получить документ по назначениям \"бойлерная,тепловой пункт\"")
    @Description("Проверить, что получаем документ по назначениям \"бойлерная,тепловой пункт\"")
    void getDocumentOnTheAssignmentsBoilerRoomHeatingPoint() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_FIND_BY_USES_RESPONSE"));
        Response response = AddressesSteps.getDocumentOnTheAssignmentsBoilerRoomHeatingPoint(SC_OK);
        checkJsonBlockEquality("Проверить, что получаем документ по назначениям \"бойлерная,тепловой пункт\"",
                expectedResponse, response,
                "id",
                getDocumentValue("ADDRESSES_BUILDING_FIND_BY_USES_ID"));
    }

    @Test
    @Comment(description = "Нужен рестарт сервиса, долго отрабатывает запрос, завели задачу в пф")
    @AllureId("24979")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"),
            @Tag("platform"), @Tag("flaky")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа \"BUILDING\"")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"BUILDING\"")
    void getLogRecordsOfDocumentVirtualEntityOfCertainTypeBuilding() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_LOG_RESPONSE"));
        Response response = AddressesSteps.getLogRecordsOfDocumentVirtualEntityOfCertainTypeBuilding("BUILDING",
                "765bef38-49af-4d19-8dc8-4af2ffb69d9e", "ASC", SC_OK);
        checkJsonEquality("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"BUILDING\"",
                expectedResponse, response);
    }

    @Test
    @Comment(description = "Нужен рестарт сервиса, долго отрабатывает запрос, завели задачу в пф - https://mosdit.planfix.ru/task/112252")
    @AllureId("24988")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"),
            @Tag("platform"), @Tag("flaky")})
    @DisplayName("Получить записи лога документа и виртуальных сущностей с тем же идентификатором")
    @Description("Проверить, что получаем записи лога документа и виртуальных сущностей с тем же идентификатором")
    void getLogEntriesOfDocumentAndVirtualEntitiesWithTheSameId() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_LOG_RESPONSE"));
        Response response = AddressesSteps.getLogEntriesOfDocumentAndVirtualEntitiesWithTheSameId("765bef38-49af-4d19-8dc8-4af2ffb69d9e",
                "ASC", SC_OK);
        checkJsonEquality("Проверить, что получаем записи лога документа и виртуальных сущностей с тем же идентификатором",
                expectedResponse, response);
    }

    @Test
    @AllureId("24992")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Получить документы заданного типа \"BUILDING\" по массиву идентификаторов")
    @Description("Проверить, что получаем документы заданного типа \"BUILDING\" по массиву идентификаторов")
    void getDocumentsOfTheSpecifiedTypeBuidingByArrayOfIdentifiers() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FETCH_RESPONSE"));
        Response response = AddressesSteps.getDocumentsOfTheSpecifiedTypeBuidingByArrayOfIdentifiers("BUILDING", SC_OK);
        checkJsonEquality("Проверить, что получаем документы заданного типа \"BUILDING\" по массиву идентификаторов",
                expectedResponse, response);
    }

    @Test
    @AllureId("24993")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Получить документ заданного типа \"BUILDING\" по идентификатору")
    @Description("Проверить, что получаем документ заданного типа \"BUILDING\" по идентификатору")
    void getDocumentOfTheSpecifiedTypeBuildingByIdentifier() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FETCH_ID_RESPONSE"));
        Response response = AddressesSteps.getDocumentOfTheSpecifiedTypeBuildingByIdentifier("BUILDING",
                "765bef38-49af-4d19-8dc8-4af2ffb69d9e", SC_OK);
        checkJsonEquality("Проверить, что получаем документ заданного типа \"BUILDING\" по идентификатору",
                expectedResponse, response);
    }

    @Test
    @AllureId("24955")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Получить документ building")
    @Description("Проверить, что получаем документ building")
    void getTheBuildingDocument() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_RESPONSE"));
        Response response = AddressesSteps.getTheBuildingDocument(getDocumentValue("ADDRESSES_BUILDING_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем документ building", expectedResponse, response);

    }

    @Test
    @AllureId("25011")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Получить документ LAND")
    @Description("Проверить, что получаем документ LAND")
    void getLandDocument() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_LAND_ID_RESPONSE"));
        Response response = AddressesSteps.getLandDocument(getDocumentValue("ADDRESSES_LAND_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем документ LAND", expectedResponse, response);
    }

    @Test
    @AllureId("24990")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Получить полную информацию записи лога документа в addresses")
    @Description("Проверить, что получаем полную информацию записи лога документа в addresses")
    void getFullDetailsOfTheVirtualEntityDocumentLogEntryInAddresses() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_LOG_ROW_ID_RESPONSE"));
        Response response = AddressesSteps.getFullDetailsOfTheVirtualEntityDocumentLogEntryInAddresses(getDocumentValue("ADDRESSES_LOG_ROW_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем полную информацию записи лога документа в addresses",
                expectedResponse, response);
    }

    @Test
    @AllureId("24991")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Получить количество документов заданного типа \"BUILDING\"")
    @Description("Проверить, что получаем количество документов заданного типа \"BUILDING\"")
    void getTheNumberOfDocumentsOfTheSpecifiedTypeBuilding() {
        Response response = AddressesSteps.getTheNumberOfDocumentsOfTheSpecifiedTypeBuilding("BUILDING", SC_OK);
        AddressesSteps.verifyThatWeReceiveTheNumberOfDocumentsOfTheSpecifiedTypeBuilding(response);
    }

    @Test
    @AllureId("24994")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Постраничное получение документов заданного типа \"BUILDING\"")
    @Description("Проверить, что получаем документы заданного типа \"BUILDING\"")
    void pageByPageRetrievalOfDocumentsOfTheSpecifiedTypeBuilding() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_RESPONSE"));
        Response response = AddressesSteps.pageByPageRetrievalOfDocumentsOfTheSpecifiedTypeBuilding("BUILDING", "1",
                "16", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем документы заданного типа \"BUILDING\"",
                expectedResponse, response, "id", getDocumentValue("ADDRESSES_CRUD_ID_RESPONSE"));
    }

    @Test
    @Comment(description = "На проде нельзя создавать документы для addresses")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("24966")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform"),
            @Tag("onPreprodAndStageOnly")})
    @DisplayName("Создать документ с типом \"BUILDING\"")
    @Description("Проверить, что создаётся документ с типом \"BUILDING\"")
    void createDocumentWithTheBuildingType() {
        AddressesBuildingRoot actualDocumentSend = AddressesSteps.createDocumentWithTheBuildingType(SC_OK);
        AddressesSteps.checkThatTheDocumentIsCreatedForTheSpecifiedTypeBuilding(actualDocumentSend, "жилое строение",
                "деревянные", "3");
        String eventId = actualDocumentSend.getId();
        AddressesBuildingRoot documentDelete = AddressesSteps.deleteDocumentWithTheBuildingType(eventId, SC_OK);
        AddressesSteps.checkThatTheDocumentIsDeleteForTheSpecifiedTypeBuilding(documentDelete, "жилое строение",
                "деревянные", "3");
        ErknmData errorMessage = AddressesSteps.deleteAgainDocumentWithTheBuildingType(eventId, SC_NOT_FOUND);
        AddressesSteps.verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeBuilding(errorMessage, DELETE_DOCUMENT_BUILDING.content);
    }

    @Test
    @Comment(description = "На проде нельзя создавать документы для addresses")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("24976")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform"),
            @Tag("onPreprodAndStageOnly")})
    @DisplayName("Создать документ заданного типа \"BUILDING\"")
    @Description("Проверить, что создаётся документ заданного типа \"BUILDING\"")
    void createDocumentOfTheSpecifiedTypeBuilding() {
        AddressesBuildingRoot actualDocumentSend = AddressesSteps.createDocumentOfTheSpecifiedTypeBuilding("BUILDING", SC_OK);
        AddressesSteps.verifyThatDocumentOfTheSpecifiedTypeBuildingIsBeingCreated(actualDocumentSend, "жилое строение",
                "деревянные", "3");
        String eventId = actualDocumentSend.getId();
        AddressesBuildingRoot documentDelete = AddressesSteps.deleteDocumentOfSpecifiedBuildingType(eventId, "BUILDING", SC_OK);
        AddressesSteps.verifyThatDocumentOfTheSpecifiedTypeBuildingIsBeingDelete(documentDelete, "жилое строение",
                "деревянные", "3");
        ErknmData errorMessage = AddressesSteps.deleteAgainDocumentOfSpecifiedBuildingType(eventId, "BUILDING", SC_NOT_FOUND);
        AddressesSteps.verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeBuilding(errorMessage, DELETE_DOCUMENT_BUILDING_TYPE.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2763")
    @Comment(description = "На проде нельзя создавать документы для addresses")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("25013")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform"),
            @Tag("onPreprodAndStageOnly"), @Tag("defect")})
    @DisplayName("Создать документ с типом \"LAND\"")
    @Description("Проверить, что создаётся документ с типом \"LAND\"")
    void createDocumentWithTheLandType() {
        AddressesLandRoot actualDocumentSend = AddressesSteps.createDocumentWithTheLandType(SC_OK);
        AddressesSteps.verifyThatDocumentOfTheSpecifiedTypeLandIsBeingCreate(actualDocumentSend,
                "30000", getDocumentValue("ODOPM_ID"));
        String eventId = actualDocumentSend.getId();
        AddressesSteps.deleteDocumentWithTheLandType(eventId, SC_OK);
        AddressesSteps.verifyThatDocumentOfTheSpecifiedTypeLandIsBeingDelete(actualDocumentSend,
                "30000", getDocumentValue("ODOPM_ID"));
        ErknmData errorMessage = AddressesSteps.deleteAgainDocumentWithTheLandType(eventId, SC_NOT_FOUND);
        AddressesSteps.verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeLand(errorMessage, DELETE_DOCUMENT_LAND.content);
    }

    @Test
    @Comment(description = "На проде нельзя создавать документы для address")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("24948")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"),
            @Tag("platform"), @Tag("onPreprodAndStageOnly")})
    @DisplayName("Создать документ с типом \"ADDRESS\"")
    @Description("Проверить, что создаётся документ с типом \"ADDRESS\"")
    void createDocumentWithTheAddressType() {
        AddressRoot actualDocumentSend = AddressesSteps.createDocumentWithTheAddressType(SC_OK);
        AddressesSteps.verifyThatDocumentOfTheAddressTypeIsBeingCreated(actualDocumentSend,
                "1040352711", "1040352711", "5261735");
        String eventId = actualDocumentSend.getId();
        AddressRoot documentDelete = AddressesSteps.deleteDocumentWithTheAddressType(eventId, SC_OK);
        AddressesSteps.verifyThatDocumentOfTheAddressTypeIsBeingDeleted(documentDelete,
                "1040352711", "1040352711", "5261735");
        ErknmData errorMessage = AddressesSteps.deleteAgainDocumentWithTheAddressType(eventId, SC_NOT_FOUND);
        AddressesSteps.verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeDownload(errorMessage, DELETE_DOCUMENT_ADDRESS.content);
    }

    @Test
    @AllureId("34148")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Создать документ с одним пустым полем \"document\"")
    @Description("Проверить, что создаётся документ с одним пустым полем \"document\"")
    void createDocumentWithOneEmptyDocumentField() {
        ErknmData errorMessage = AddressesSteps.createDocumentWithOneEmptyDocumentField(SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatDocumentIsCreatedWithOneEmptyDocumentField(errorMessage, CREATING_DOCUMENT_INTERNAL_SERVER_ERROR.content);
    }

    @Test
    @AllureId("34149")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Создать документ c неправильным типом поля \"document\"")
    @Description("Проверить, что создаётся документ c неправильным типом поля \"document\"")
    void createDocumentWithInvalidFieldTypeDocument() {
        ErknmData errorMessage = AddressesSteps.createDocumentWithInvalidFieldTypeDocument(SC_BAD_REQUEST);
        AddressesSteps.verifyThatDocumentIsCreatedWithInvalidFieldTypeDocument(errorMessage, INVALID_TYPE_IN_DOCUMENT_STRING.content);
    }

    @Test
    @AllureId("34150")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Создать документ с недостающими правами")
    @Description("Проверить, что создаётся документ с недостающими правами")
    void createDocumentWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.createDocumentWithMissingRights(SC_FORBIDDEN);
        AddressesSteps.verifyThatDocumentIsCreatedWithMissingRights(errorMessage, DOCUMENT_CREATION_ACCESS_DENIED.content);
    }

    @Test
    @AllureId("34151")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Создать документ c методом get")
    @Description("Проверить, что создаётся документ c методом get")
    void createDocumentWithTheGetMethod() {
        ErknmData errorMessage = AddressesSteps.createDocumentWithTheGetMethod(SC_NOT_FOUND);
        AddressesSteps.verifyThatDocumentIsCreatedWithTheGetMethod(errorMessage, DOCUMENT_NOT_FOUND_ADDRESSES.content);
    }

    @Test
    @AllureId("34152")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Получить документ по идентификаторам с одним пустым полем \"globalIds\"")
    @Description("Проверить, что получаем документ по идентификаторам с одним пустым полем \"globalIds\"")
    void getDocumentByIdsWithOneEmptyGlobalIdsField() {
        ErknmData errorMessage = AddressesSteps.getDocumentByIdsWithOneEmptyGlobalIdsField(SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeAreReceivingDocumentByIdentifiersWithOneEmptyGlobalIdsField(errorMessage, DOCUMENT_NULL_ADDRESSES.content);
    }

    @Test
    @AllureId("34153")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Получить документ по идентификаторам c неправильным типом поля \"globalIds\"")
    @Description("Проверить, что получаем документ по идентификаторам c неправильным типом поля \"globalIds\"")
    void getDocumentByIdsWithInvalidFieldTypeGlobalIds() {
        ErknmData errorMessage = AddressesSteps.getDocumentByIdsWithInvalidFieldTypeGlobalIds(SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeAreReceivingDocumentByIdentifiersWithInvalidFieldTypeGlobalIds(errorMessage, DOCUMENT_NULL_ADDRESSES.content);
    }

    @Test
    @AllureId("34156")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск документов по номеру БТИ с одним пустым полем \"unom\"")
    @Description("Проверить, что находим документ по номеру БТИ с одним пустым полем \"unom\"")
    void searchForDocumentsByBtiNumberWithOneEmptyFieldUnom() {
        UnomDoc[] document = AddressesSteps.searchForDocumentsByBtiNumberWithOneEmptyFieldUnom
                ("NULL", SC_OK);
        verifyThatWeAreFindingDocumentByBtiNumberWithOneEmptyFieldUnom(document);
    }

    @Test
    @AllureId("34157")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск документов по номеру БТИ c двумя \"unom\"")
    @Description("Проверить, что находим документ по номеру БТИ c двумя \"unom\"")
    void searchForDocumentsByBtiNumberWithTwoUnom() {
        UnomDoc[] document = AddressesSteps.searchForDocumentsByBtiNumberWithTwoUnom
                ("67205", "67205", SC_OK);
        verifyThatWeAreFindingDocumentByBtiNumberWithTwoUnom(document);
    }

    @Test
    @AllureId("34158")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск документов по номеру БТИ из спецсимволов")
    @Description("Проверить, что находим документ по номеру БТИ из спецсимволов")
    void searchForDocumentsByBtiNumberFromSpecialCharacters() {
        UnomDoc[] document = AddressesSteps.searchForDocumentsByBtiNumberFromSpecialCharacters
                ("!", SC_OK);
        verifyThatWeAreFindingDocumentByBtiNumberFromSpecialCharacters(document);
    }

    @Test
    @AllureId("34159")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск документов по номеру БТИ на неподдерживаемый \"unom\"")
    @Description("Проверить, что находим документ по номеру БТИ на неподдерживаемый \"unom\"")
    void searchForDocumentsByBtiNumberToTheUnsupportedUnom() {
        UnomDoc[] document = AddressesSteps.searchForDocumentsByBtiNumberToTheUnsupportedUnom
                ("67!", SC_OK);
        verifyThatWeAreFindingDocumentByBtiNumberToTheUnsupportedUnom(document);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2641")
    @AllureId("34160")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Поиск документов по номеру БТИ с недостающими правами")
    @Description("Проверить, что находим документ по номеру БТИ с недостающими правами")
    void searchForDocumentsByBtiNumberWithMissingRights() {
        UnomDoc[] document = AddressesSteps.searchForDocumentsByBtiNumberWithMissingRights
                ("67205", SC_FORBIDDEN);
    }

    @Test
    @AllureId("34161")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск документов по номеру БТИ c методом post")
    @Description("Проверить, что находим документ по номеру БТИ c методом post")
    void searchForDocumentsByBtiNumberWithThePostMethod() {
        ErknmData errorMessage = AddressesSteps.searchForDocumentsByBtiNumberWithThePostMethod
                ("67205", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatWeAreFindingDocumentByBtiNumberWithThePostMethod(errorMessage, REQUEST_METHOD_POST.content);
    }

    @Test
    @AllureId("34129")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Обновить данные документа со всеми пустыми полями в addresses")
    @Description("Проверить, что обновляются данные документа со всеми пустыми полями в addresses")
    void updateDocumentDataWithAllEmptyFieldsAddresses() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataWithAllEmptyFields("NULL", SC_BAD_REQUEST);
        AddressesSteps.verifyThatTheDocumentDataIsUpdatedWithAllEmptyFields(errorMessage, JSON_PARSE_ERROR.content);
    }

    @Test
    @AllureId("34130")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Обновить данные документа с одним пустым полем \"id\" в addresses")
    @Description("Проверить, что обновляются данные документа с одним пустым полем \"id\" в addresses")
    void updateDocumentDataWithOneEmptyIdFieldInAddresses() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataWithOneEmptyIdFieldInAddresses("NULL", SC_NOT_FOUND);
        AddressesSteps.verifyThatTheDocumentDataIsUpdatedWithOneEmptyIdFieldInAddresses(errorMessage, UPDATEDOCUMENT_DATA_RESOURCE_NOT_FOUND.content);
    }

    @Test
    @AllureId("34131")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Обновить данные документа с одним пустым полем \"jsonPatch\" в addresses")
    @Description("Проверить, что обновляются данные документа с одним пустым полем \"jsonPatch\" в addresses")
    void updateDocumentDataWithOneEmptyFieldJsonPatchAddresses() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataWithOneEmptyFieldJsonPatchAddresses("1262964122", SC_BAD_REQUEST);
        AddressesSteps.verifyThatTheDocumentWithOneEmptyFieldJsonPatchAddresses(errorMessage, JSON_PARSE_ERROR.content);
    }

    @Test
    @AllureId("34132")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Обновить данные документа с флагами true в addresses")
    @Description("Проверить, что обновляются данные документа с флагами true в addresses")
    void updateDocumentDataWithTrueFlagsAddresses() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_UPDATE_ID_TRUE_RESPONSE"));
        Response response = AddressesSteps.updateDocumentDataWithTrueFlagsAddresses("1262964122", SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа с флагами true в addresses",
                expectedResponse, response);
    }

    @Test
    @AllureId("34133")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Обновить данные документа с флагами -- в addresses")
    @Description("Проверить, что обновляются данные документа с флагами -- в addresses")
    void updateDocumentDataWithEmptyFlagsAddresses() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_UPDATE_ID_TRUE_RESPONSE"));
        Response response = AddressesSteps.updateDocumentDataWithEmptyFlagsAddresses("1262964122", SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа с флагами -- в addresses",
                expectedResponse, response);
    }

    @Test
    @AllureId("34134")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Обновить данные документа c двумя id в addresses")
    @Description("Проверить, что обновляются данные документа c двумя id в addresses")
    void updateDocumentDataWithTwoIdsAddresses() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataWithTwoIdsAddresses("1262964122", "1262964122", SC_NOT_FOUND);
        AddressesSteps.verifyThatTheDocumentDataIsUpdatedWithTwoIdsAddresses(errorMessage, UPDATEDOCUMENT_DATA_RESOURCE_NOT_FOUND.content);
    }

    @Test
    @AllureId("34135")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Обновить данные документа на неподдерживаемый id в addresses")
    @Description("Проверить, что обновляются данные документа на неподдерживаемый id в addresses")
    void updateDocumentDataToAnUnsupportedIdAddresses() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataToAnUnsupportedIdAddresses("1262964122!", SC_NOT_FOUND);
        AddressesSteps.verifyThatTheDocumentDataIsUpdatedToAnUnsupportedIdAddresses(errorMessage, UPDATEDOCUMENT_DATA_RESOURCE_NOT_FOUND.content);
    }

    @Test
    @AllureId("34117")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Получить документ с одним пустым полем \"id\"")
    @Description("Проверить, что получаем документ с одним пустым полем \"id\"")
    void getDocumentWithOneEmptyIdField() {
        ErknmData errorMessage = AddressesSteps.getDocumentWithOneEmptyIdField("NULL", SC_NOT_FOUND);
        AddressesSteps.checkThatWeReceiveDocumentWithOneEmptyIdField(errorMessage, ERROR_RECEIVING_DOCUMENT_ADDRESS.content);
    }

    @Test
    @AllureId("34118")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Получить документ из спецсимволов")
    @Description("Проверить, что получаем документ из спецсимволов")
    void getDocumentFromSpecialCharacters() {
        ErknmData errorMessage = AddressesSteps.getDocumentFromSpecialCharacters("!", SC_NOT_FOUND);
        AddressesSteps.checkThatWeReceiveDocumentFromSpecialCharacters(errorMessage, ERROR_RECEIVING_DOCUMENT_ADDRESS.content);
    }

    @Test
    @AllureId("34119")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Получить документ c двумя id")
    @Description("Проверить, что получаем документ c двумя id")
    void getDocumentTwoIds() {
        ErknmData errorMessage = AddressesSteps.getDocumentTwoIds("02c57a02-86ac-424b-a839-3004642788e5", "02c57a02-86ac-424b-a839-3004642788e5", SC_NOT_FOUND);
        AddressesSteps.checkThatWeReceiveDocumentTwoIds(errorMessage, ERROR_RECEIVING_DOCUMENT_ADDRESS.content);
    }

    @Test
    @AllureId("34120")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Получить документ на неподдерживаемый id")
    @Description("Проверить, что получаем документ на неподдерживаемый id")
    void getDocumentToAnUnsupportedId() {
        ErknmData errorMessage = AddressesSteps.getDocumentToAnUnsupportedId("02c57a02-86ac-424b-a839-3004642788e5!", SC_NOT_FOUND);
        AddressesSteps.checkThatWeReceiveDocumentToAnUnsupportedId(errorMessage, ERROR_RECEIVING_DOCUMENT_ADDRESS.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2623")
    @AllureId("34154")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить документ по идентификаторам с недостающими правами")
    @Description("Проверить, что получаем документ по идентификаторам с недостающими правами")
    void getDocumentByIdsWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.getDocumentByIdsWithMissingRights(SC_FORBIDDEN);
    }

    @Test
    @AllureId("34155")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ по идентификаторам c методом get")
    @Description("Проверить, что получаем документ по идентификаторам c методом get")
    void getDocumentByIdsWithTheGetMethod() {
        ErknmData errorMessage = AddressesSteps.getDocumentByIdsWithTheGetMethod(SC_NOT_FOUND);
        AddressesSteps.verifyThatWeAreReceivingDocumentByIdentifiersWithTheGetMethod(errorMessage, DOCUMENT_NOT_FOUND_ADDRESSES.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2623")
    @AllureId("34136")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Обновить данные документа с недостающими правами в addresses")
    @Description("Проверить, что обновляются данные документа с недостающими правами в addresses")
    void updateDocumentDataWithMissingRightsAddresses() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataWithMissingRightsAddresses("1262964122", SC_FORBIDDEN);
    }

    @Test
    @AllureId("34137")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Обновить данные документа c методом post в addresses")
    @Description("Проверить, что обновляются данные документа c методом post в addresses")
    void updateDocumentDataWithThePostMethodAddresses() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataWithThePostMethodAddresses("1262964122", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatTheDocumentDataWithThePostMethodAddresses(errorMessage, REQUEST_METHOD_POST.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2627")
    @AllureId("34121")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить документ с недостающими правами")
    @Description("Проверить, что получаем документ с недостающими правами")
    void getDocumentWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.getDocumentWithMissingRights("02c57a02-86ac-424b-a839-3004642788e5", SC_FORBIDDEN);
        AddressesSteps.checkThatWeReceiveDocumentWithMissingRights(errorMessage, DOCUMENT_NOT_FOUND_MISSING_RIGHTS.content);
    }

    @Test
    @AllureId("34122")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Получить документ c методом post")
    @Description("Проверить, что получаем документ c методом post")
    void getDocumentWithThePostMethod() {
        ErknmData errorMessage = AddressesSteps.getDocumentWithThePostMethod("02c57a02-86ac-424b-a839-3004642788e5", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatWeReceiveListsOfRolesForGrantingAccessRightsWithThePostMethod(errorMessage, REQUEST_METHOD_POST_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34123")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Удалить документ с одним пустым полем \"id\"")
    @Description("Проверить, что удаляем документ с одним пустым полем \"id\"")
    void deleteDocumentWithOneEmptyIdField() {
        ErknmData errorMessage = AddressesSteps.deleteDocumentWithOneEmptyIdField("NULL", SC_NOT_FOUND);
        AddressesSteps.makeSureWeAreDeletingDocumentWithOneEmptyIdField(errorMessage, ERROR_RECEIVING_DOCUMENT_ADDRESS_DELETE.content);
    }

    @Test
    @AllureId("34124")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Удалить документ из спецсимволов")
    @Description("Проверить, что удаляем документ из спецсимволов")
    void deleteDocumentFromSpecialCharacters() {
        ErknmData errorMessage = AddressesSteps.deleteDocumentFromSpecialCharacters("!", SC_NOT_FOUND);
        AddressesSteps.makeSureWeAreDeletingDocumentFromSpecialCharacters(errorMessage, ERROR_RECEIVING_DOCUMENT_ADDRESS_DELETE.content);
    }

    @Test
    @AllureId("34125")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Удалить документ c двумя id")
    @Description("Проверить, что удаляем документ c двумя id")
    void deleteDocumentWithTwoIds() {
        ErknmData errorMessage = AddressesSteps.deleteDocumentWithTwoIds("02c57a02-86ac-424b-a839-3004642788e5",
                "02c57a02-86ac-424b-a839-3004642788e5", SC_NOT_FOUND);
        AddressesSteps.makeSureWeAreDeletingDocumentWithTwoIds(errorMessage, ERROR_RECEIVING_DOCUMENT_ADDRESS_DELETE.content);
    }

    @Test
    @AllureId("34126")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Удалить документ на неподдерживаемый id")
    @Description("Проверить, что удаляем документ на неподдерживаемый id")
    void deleteDocumentWithUnsupportedId() {
        ErknmData errorMessage = AddressesSteps.deleteDocumentWithUnsupportedId("02c57a02-86ac-424b-a839-3004642788e5!",
                SC_NOT_FOUND);
        AddressesSteps.makeSureWeAreDeletingDocumentToAnUnsupportedId(errorMessage, ERROR_RECEIVING_DOCUMENT_ADDRESS_DELETE.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2614")
    @AllureId("34127")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Удалить документ с недостающими правами")
    @Description("Проверить, что удаляем документ с недостающими правами")
    void deleteDocumentWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.deleteDocumentWithMissingRights("02c57a02-86ac-424b-a839-3004642788e5!",
                SC_FORBIDDEN);
        AddressesSteps.makeSureYouAreDeletingTheDocumentWithMissingPermissions(errorMessage, REQUEST_METHOD_POST.content);
    }

    @Test
    @AllureId("34128")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"), @Tag("platform")})
    @DisplayName("Удалить документ c методом post")
    @Description("Проверить, что удаляем документ c методом post")
    void deleteDocumentWithThePostMethod() {
        ErknmData errorMessage = AddressesSteps.deleteDocumentWithThePostMethod("02c57a02-86ac-424b-a839-3004642788e5!",
                SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatWeAreDeletingDocumentUsingThePostMethod(errorMessage, REQUEST_METHOD_POST_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34178")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документы по номерам БТИ с одним пустым полем \"unoms\"")
    @Description("Проверить, что получаем документы по номерам БТИ с одним пустым полем \"unoms\"")
    void obtainDocumentsByBtiNumbersWithOneEmptyUnomsField() {
        ErknmData errorMessage = AddressesSteps.obtainDocumentsByBtiNumbersWithOneEmptyUnomsField(SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeReceiveDocumentsByBtiNumbersWithOneEmptyUnomsField(errorMessage, JSON_PARSE_ERROR_REQUEST.content);
    }

    @Test
    @AllureId("34179")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документы по номерам БТИ c неправильным типом поля \"unoms\"")
    @Description("Проверить, что получаем документы по номерам БТИ c неправильным типом поля \"unoms\"")
    void obtainDocumentsByBtiNumbersWithInvalidFieldTypeUnoms() {
        ErknmData errorMessage = AddressesSteps.obtainDocumentsByBtiNumbersWithInvalidFieldTypeUnoms(SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeReceiveDocumentsByBtiNumbersWithInvalidFieldTypeUnoms(errorMessage, JSON_PARSE_ERROR_REQUEST.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2665")
    @AllureId("34180")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить документы по номерам БТИ с недостающими правами")
    @Description("Проверить, что получаем документы по номерам БТИ с недостающими правами")
    void obtainDocumentsByBtiNumbersWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.obtainDocumentsByBtiNumbersWithMissingRights(SC_FORBIDDEN);
        AddressesSteps.verifyThatWeReceiveDocumentsByBtiNumbersWithMissingRights(errorMessage, JSON_PARSE_ERROR_REQUEST.content);
    }

    @Test
    @AllureId("34181")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документы по номерам БТИ c методом get")
    @Description("Проверить, что получаем документы по номерам БТИ c методом get")
    void obtainDocumentsByBtiNumbersWithTheGetMethod() {
        ErknmData errorMessage = AddressesSteps.obtainDocumentsByBtiNumbersWithTheGetMethod(SC_NOT_FOUND);
        AddressesSteps.verifyThatWeReceiveDocumentsByBtiNumbersWithTheGetMethod(errorMessage, ERROR_RECEIVING_DOCUMENT_ADDRESS.content);
    }

    @Test
    @AllureId("34182")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документы по номерам БТИ из спецсимволов")
    @Description("Проверить, что получаем документы по номерам БТИ из спецсимволов")
    void obtainDocumentsByBtiNumbersFromSpecialCharacters() {
        RolesList.RolesListItem[] document = AddressesSteps.obtainDocumentsByBtiNumbersFromSpecialCharacters(SC_OK);
        verifyThatWeReceiveDocumentsByBtiNumbersFromSpecialCharacters(document);
    }

    @Test
    @AllureId("34184")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"),
            @Tag("platform")})
    @DisplayName("Получить документы по номерам БТИ в addresses")
    @Description("Проверить, что получаем документы по номерам БТИ в addresses")
    void obtainDocumentsByBtiNumbersInAddresses() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_ADDRESS_FIND_BY_UNOMS_RESPONSE"));
        Response response = AddressesSteps.obtainDocumentsByBtiNumbersInAddresses(SC_OK);
        checkJsonEquality("Проверить, что получаем документы по номерам БТИ в addresses",
                expectedResponse, response);
    }

    @Test
    @AllureId("34222")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Удалить документ building с одним пустым полем \"id\"")
    @Description("Проверить, что удаляется документ building с одним пустым полем \"id\"")
    void deleteTheBuildingDocumentWithOneEmptyIdField() {
        ErknmData errorMessage = AddressesSteps.deleteTheBuildingDocumentWithOneEmptyIdField("NULL", SC_NOT_FOUND);
        AddressesSteps.verifyThatTheBuildingDocumentWithOneEmptyIdField(errorMessage, DELETING_DOCUMENT_RESOURCE_NOT_FOUND_BUILDING.content);
    }

    @Test
    @AllureId("34207")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ building с одним пустым полем \"id\"")
    @Description("Проверить, что получаем документ building с одним пустым полем \"id\"")
    void getBuildingDocumentWithOneEmptyIdField() {
        ErknmData errorMessage = AddressesSteps.getBuildingDocumentWithOneEmptyIdField("NULL", SC_NOT_FOUND);
        AddressesSteps.checkThatWeReceiveBuildingDocumentWithOneEmptyIdField(errorMessage, ERROR_RECEIVING_DOCUMENT_CHARACTERISTICS.content);
    }

    @Test
    @AllureId("34224")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Удалить документ building c несуществующим \"id\"")
    @Description("Проверить, что удаляется документ building c несуществующим \"id\"")
    void deleteTheBuildingDocumentWithNonExistentId() {
        ErknmData errorMessage = AddressesSteps.deleteTheBuildingDocumentWithNonExistentId("40df6d67-44af-422a-8fde-84f5d7123886!", SC_NOT_FOUND);
        AddressesSteps.verifyThatTheBuildingDocumentWithNonExistentIdIsBeingDeleted(errorMessage, DELETING_DOCUMENT_RESOURCE_NOT_FOUND_BUILDING.content);
    }

    @Test
    @AllureId("34208")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ building c несуществующим \"id\"")
    @Description("Проверить, что получаем документ building c несуществующим \"id\"")
    void getBuildingDocumentWithNonExistentId() {
        ErknmData errorMessage = AddressesSteps.getBuildingDocumentWithNonExistentId("40df6d67-44af-422a-8fde-84f5d7123886!", SC_NOT_FOUND);
        AddressesSteps.checkThatWeReceiveBuildingDocumentWithNonExistentId(errorMessage, ERROR_RECEIVING_DOCUMENT_CHARACTERISTICS.content);
    }

    @Test
    @AllureId("34225")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Удалить документ building c cпецсимволом")
    @Description("Проверить, что удаляется документ building c cпецсимволом")
    void deleteTheBuildingDocumentWithSpecialCharacter() {
        ErknmData errorMessage = AddressesSteps.deleteTheBuildingDocumentWithSpecialCharacter("!", SC_NOT_FOUND);
        AddressesSteps.verifyThatTheBuildingDocumentWithSpecialCharacter(errorMessage, DELETING_DOCUMENT_RESOURCE_NOT_FOUND_BUILDING.content);
    }

    @Test
    @AllureId("34209")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ building c cпецсимволом")
    @Description("Проверить, что получаем документ building c cпецсимволом")
    void getBuildingDocumentWithSpecialCharacter() {
        ErknmData errorMessage = AddressesSteps.getBuildingDocumentWithSpecialCharacter("!", SC_NOT_FOUND);
        AddressesSteps.checkThatWeReceiveBuildingDocumentWithSpecialCharacter(errorMessage, ERROR_RECEIVING_DOCUMENT_CHARACTERISTICS.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2678")
    @AllureId("34226")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Удалить документ building с недостающими правами")
    @Description("Проверить, что удаляется документ building с недостающими правами")
    void deleteTheBuildingDocumentWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.deleteTheBuildingDocumentWithMissingRights("40df6d67-44af-422a-8fde-84f5d7123886", SC_FORBIDDEN);
        AddressesSteps.verifyThatTheBuildingDocumentWithMissingRights(errorMessage, DELETING_DOCUMENT_RESOURCE_NOT_FOUND_BUILDING.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2678")
    @AllureId("34210")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить документ building с недостающими правами")
    @Description("Проверить, что получаем документ building с недостающими правами")
    void getBuildingDocumentWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.getBuildingDocumentWithMissingRights("40df6d67-44af-422a-8fde-84f5d7123886", SC_FORBIDDEN);
        AddressesSteps.checkThatWeReceiveBuildingDocumentWithMissingRights(errorMessage, ERROR_RECEIVING_DOCUMENT_CHARACTERISTICS.content);
    }

    @Test
    @AllureId("34227")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Удалить документ building c методом post")
    @Description("Проверить, что удаляется документ building c методом post")
    void deleteTheBuildingDocumentWithThePostMethod() {
        ErknmData errorMessage = AddressesSteps.deleteTheBuildingDocumentWithThePostMethod("40df6d67-44af-422a-8fde-84f5d7123886", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatTheBuildingDocumentWithThePostMethod(errorMessage, REQUEST_METHOD_POST.content);
    }

    @Test
    @AllureId("34228")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Создать документ building с одним пустым полем \"document\"")
    @Description("Проверить, что создается документ building с одним пустым полем \"document\"")
    void createBuildingDocumentWithOneEmptyDocumentField() {
        ErknmData errorMessage = AddressesSteps.createBuildingDocumentWithOneEmptyDocumentField(SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatTheBuildingDocumentIsCreatedWithOneEmptyDocumentField(errorMessage, CREATING_DOCUMENT_INTERNAL_SERVER_ERRORS.content);
    }

    @Test
    @AllureId("34229")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Создать документ building c неверным форматом тела поля \"document\"")
    @Description("Проверить, что создается документ building c неверным форматом тела поля \"document\"")
    void createBuildingDocumentWithAnInvalidFormatForTheDocumentFieldBody() {
        ErknmData errorMessage = AddressesSteps.createBuildingDocumentWithAnInvalidFormatForTheDocumentFieldBody(SC_BAD_REQUEST);
        AddressesSteps.verifyThatTheBuildingDocumentIsCreatedWithAnInvalidFormatForTheDocumentFieldBody(errorMessage, JSON_PARSE_ERROR_BUILDING.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2686")
    @AllureId("34230")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Создать документ building с недостающими правами")
    @Description("Проверить, что создается документ building с недостающими правами")
    void createBuildingDocumentWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.createBuildingDocumentWithMissingRights(SC_FORBIDDEN);
        AddressesSteps.verifyThatTheBuildingDocumentIsCreatedWithMissingRights(errorMessage, JSON_PARSE_ERROR_BUILDING.content);
    }

    @Test
    @AllureId("34231")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Создать документ building c методом get")
    @Description("Проверить, что создается документ building c методом get")
    void createBuildingDocumentWithTheGetMethod() {
        ErknmData errorMessage = AddressesSteps.createBuildingDocumentWithTheGetMethod(SC_NOT_FOUND);
        AddressesSteps.verifyThatTheBuildingDocumentIsCreatedWithTheGetMethod(errorMessage, DOCUMENT_NOT_FOUND_BUILDING.content);
    }

    @Test
    @AllureId("34211")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ building c методом post")
    @Description("Проверить, что получаем документ building c методом post")
    void getBuildingDocumentWithThePostMethod() {
        ErknmData errorMessage = AddressesSteps.getBuildingDocumentWithThePostMethod("40df6d67-44af-422a-8fde-84f5d7123886", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.checkThatWeReceiveBuildingDocumentWithThePostMethod(errorMessage, REQUEST_METHOD_POST_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34239")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ building по номеру БТИ с одним пустым полем \"unom\"")
    @Description("Проверить, что получаем документ building по номеру БТИ с одним пустым полем \"unom\"")
    void obtainBuildingDocumentByBtiNumberWithOneEmptyFieldUnom() {
        ErknmData errorMessage = AddressesSteps.obtainBuildingDocumentByBtiNumberWithOneEmptyFieldUnom("NULL", SC_NOT_FOUND);
        AddressesSteps.verifyThatWeReceiveBuildingDocumentByBtiNumberWithOneEmptyFieldUnom(errorMessage, DOCUMENT_NOT_FOUND_BUILDINGS.content);
    }

    @Test
    @AllureId("34240")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ building по номеру БТИ с двумя \"unom\"")
    @Description("Проверить, что получаем документ building по номеру БТИ с двумя \"unom\"")
    void obtainBuildingDocumentByBtiNumberWithTwoUnom() {
        ErknmData errorMessage = AddressesSteps.obtainBuildingDocumentByBtiNumberWithTwoUnom("1", "1", SC_NOT_FOUND);
        AddressesSteps.verifyThatWeReceiveBuildingDocumentByBtiNumberWithTwoUnom(errorMessage, DOCUMENT_NOT_FOUND_BUILDINGS.content);
    }

    @Test
    @AllureId("34241")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ building по номеру БТИ из спецсимволов")
    @Description("Проверить, что получаем документ building по номеру БТИ из спецсимволов")
    void obtainBuildingDocumentByBtiNumberFromSpecialCharacters() {
        ErknmData errorMessage = AddressesSteps.obtainBuildingDocumentByBtiNumberFromSpecialCharacters("!", SC_NOT_FOUND);
        AddressesSteps.verifyThatWeReceiveBuildingDocumentByBtiNumberFromSpecialCharacters(errorMessage, DOCUMENT_NOT_FOUND_BUILDINGS.content);
    }

    @Test
    @AllureId("34242")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ building по номеру БТИ на неподдерживаемый \"unom\"")
    @Description("Проверить, что получаем документ building по номеру БТИ на неподдерживаемый \"unom\"")
    void obtainBuildingDocumentByBtiNumberToTheUnsupportedUnom() {
        ErknmData errorMessage = AddressesSteps.obtainBuildingDocumentByBtiNumberToTheUnsupportedUnom("1!", SC_NOT_FOUND);
        AddressesSteps.verifyThatWeReceiveBuildingDocumentByBtiNumberToTheUnsupportedUnom(errorMessage, DOCUMENT_NOT_FOUND_BUILDINGS.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2690")
    @AllureId("34243")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить документ building по номеру БТИ с недостающими правами")
    @Description("Проверить, что не приходит документ building по номеру БТИ с недостающими правами")
    void obtainBuildingDocumentByBtiNumberWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.obtainBuildingDocumentByBtiNumberWithMissingRights("1", SC_FORBIDDEN);
        AddressesSteps.checkThatTheBuildingDocumentIsNotArrivingWithMissingRightsUsingTheBtiNumber(errorMessage, DOCUMENT_NOT_FOUND_BUILDINGS.content);
    }

    @Test
    @AllureId("34244")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ building по номеру БТИ c методом post")
    @Description("Проверить, что получаем документ building по номеру БТИ c методом post")
    void obtainBuildingDocumentByBtiNumberWithThePostMethod() {
        ErknmData errorMessage = AddressesSteps.obtainBuildingDocumentByBtiNumberWithThePostMethod("1", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatWeReceiveBuildingDocumentByBtiNumberWithThePostMethod(errorMessage, REQUEST_METHOD_POST_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34246")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документы building по номерам БТИ с одним пустым полем \"unoms\"")
    @Description("Проверить, что получаем документы building по номерам БТИ с одним пустым полем \"unoms\"")
    void obtainBuildingDocumentsUsingBtiNumbersWithOneEmptyUnomsField() {
        RolesList.RolesListItem[] document = AddressesSteps.obtainBuildingDocumentsUsingBtiNumbersWithOneEmptyUnomsField(SC_OK);
        AddressesSteps.verifyThatWeReceiveBuildingDocumentsByBtiNumbersWithOneEmptyUnomsField(document);
    }

    @Test
    @AllureId("34247")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документы building по номерам БТИ c неверным форматом тела запроса")
    @Description("Проверить, что получаем документы building по номерам БТИ c неверным форматом тела запроса")
    void obtainBuildingDocumentsUsingBtiNumbersWithAnInvalidRequestBodyFormat() {
        ErknmData errorMessage = AddressesSteps.obtainBuildingDocumentsUsingBtiNumbersWithAnInvalidRequestBodyFormat(SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeReceiveBuildingDocumentsByBtiNumbersWithAnInvalidRequestBodyFormat(errorMessage, JSON_PARSE_ERROR_REQUEST.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2694")
    @AllureId("34248")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить документы building по номерам БТИ с недостающими правами")
    @Description("Проверить, что получаем документы building по номерам БТИ с недостающими правами")
    void obtainBuildingDocumentsUsingBtiNumbersWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.obtainBuildingDocumentsUsingBtiNumbersWithMissingRights(SC_FORBIDDEN);
        AddressesSteps.verifyThatWeReceiveBuildingDocumentsByBtiNumbersWithMissingRights(errorMessage, JSON_PARSE_ERROR_REQUEST.content);
    }

    @Test
    @AllureId("34249")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документы building по номерам БТИ c методом get")
    @Description("Проверить, что получаем документы building по номерам БТИ c методом get")
    void obtainBuildingDocumentsUsingBtiNumbersWithTheGetMethod() {
        ErknmData errorMessage = AddressesSteps.obtainBuildingDocumentsUsingBtiNumbersWithTheGetMethod(SC_NOT_FOUND);
        AddressesSteps.verifyThatWeReceiveBuildingDocumentsByBtiNumbersWithTheGetMethod(errorMessage, ERROR_RECEIVING_DOCUMENT_CHARACTERISTICS.content);
    }

    @Test
    @AllureId("34254")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документы building по назначениям с одним пустым полем \"uses\"")
    @Description("Проверить, что получаем документы building с одним пустым полем \"uses\"")
    void getBuildingDocumentsByPurposeWithOneEmptyUsesField() {
        RolesList.RolesListItem[] document = AddressesSteps.getBuildingDocumentsByPurposeWithOneEmptyUsesField(SC_OK);
        verifyThatWeReceiveBuildingDocumentsWithOneEmptyUsesField(document);
    }

    @Test
    @AllureId("34255")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документы building по назначениям c неверным форматом тела запроса")
    @Description("Проверить, что получаем документы building c неверным форматом тела запроса")
    void getBuildingDocumentsByPurposeWithAnInvalidRequestBodyFormat() {
        ErknmData errorMessage = AddressesSteps.getBuildingDocumentsByPurposeWithAnInvalidRequestBodyFormat(SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeReceiveBuildingDocumentsWithAnInvalidRequestBodyFormat(errorMessage, JSON_PARSE_ERROR_REQUEST.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2695")
    @AllureId("34256")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить документы building по назначениям с недостающими правами")
    @Description("Проверить, что получаем документы building с недостающими правами")
    void getBuildingDocumentsByPurposeWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.getBuildingDocumentsByPurposeWithMissingRights(SC_FORBIDDEN);
        AddressesSteps.verifyThatWeReceiveBuildingDocumentsWithMissingRights(errorMessage, JSON_PARSE_ERROR_REQUEST.content);
    }

    @Test
    @AllureId("34257")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документы building по назначениям c методом get")
    @Description("Проверить, что получаем документы building c методом get")
    void getBuildingDocumentsByPurposeWithTheGetMethod() {
        ErknmData errorMessage = AddressesSteps.getBuildingDocumentsByPurposeWithTheGetMethod(SC_NOT_FOUND);
        AddressesSteps.verifyThatWeReceiveBuildingDocumentsWithTheGetMethod(errorMessage, ERROR_RECEIVING_DOCUMENT_CHARACTERISTICS.content);
    }

    @Test
    @Comment(description = "На проде нельзя создавать документы для addresses")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("34258")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform"),
            @Tag("onPreprodAndStageOnly")})
    @DisplayName("Создать документ building заданного типа c флагом false")
    @Description("Проверить, что создаётся документ building заданного типа c флагом false")
    void createBuildingDocumentOfTheGivenTypeWithTheFalseFlag() {
        AddressesBuildingRoot actualDocumentSend = AddressesSteps.createBuildingDocumentOfTheGivenTypeWithTheFalseFlag("BUILDING", SC_OK);
        AddressesSteps.verifyThatDocumentOfTheSpecifiedTypeBuildingIsBeingCreated(actualDocumentSend, "жилое строение",
                "деревянные", "3");
        String eventId = actualDocumentSend.getId();
        AddressesBuildingRoot documentDelete = AddressesSteps.deleteDocumentOfSpecifiedBuildingType(eventId, "BUILDING", SC_OK);
        AddressesSteps.verifyThatDocumentOfTheSpecifiedTypeBuildingIsBeingDelete(documentDelete, "жилое строение",
                "деревянные", "3");
        ErknmData errorMessage = AddressesSteps.deleteAgainDocumentOfSpecifiedBuildingType(eventId, "BUILDING", SC_NOT_FOUND);
        AddressesSteps.verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeBuilding(errorMessage, DELETE_DOCUMENT_BUILDING_TYPE.content);
    }

    @Test
    @Comment(description = "На проде нельзя создавать документы для addresses")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("34259")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"), @Tag("platform"),
            @Tag("onPreprodAndStageOnly")})
    @DisplayName("Создать документ building заданного типа c флагом --")
    @Description("Проверить, что создаётся документ building заданного типа c флагом --")
    void createBuildingDocumentOfTheGivenTypeWithTheEmptyFlag() {
        AddressesBuildingRoot actualDocumentSend = AddressesSteps.createBuildingDocumentOfTheGivenTypeWithTheEmptyFlag("BUILDING", SC_OK);
        AddressesSteps.verifyThatDocumentOfTheSpecifiedTypeBuildingIsBeingCreated(actualDocumentSend, "жилое строение",
                "деревянные", "3");
        String eventId = actualDocumentSend.getId();
        AddressesBuildingRoot documentDelete = AddressesSteps.deleteDocumentOfSpecifiedBuildingType(eventId, "BUILDING", SC_OK);
        AddressesSteps.verifyThatDocumentOfTheSpecifiedTypeBuildingIsBeingDelete(documentDelete, "жилое строение",
                "деревянные", "3");
        ErknmData errorMessage = AddressesSteps.deleteAgainDocumentOfSpecifiedBuildingType(eventId, "BUILDING", SC_NOT_FOUND);
        AddressesSteps.verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeBuilding(errorMessage, DELETE_DOCUMENT_BUILDING_TYPE.content);
    }

    @Test
    @AllureId("34375")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа через JSON Patch (частичное) в addresses с одним пустым полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) в addresses с одним пустым полем \"anyDocumentTypeCode\"")
    void updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithOneEmptyFieldAnyDocumentTypeCode() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithOneEmptyFieldAnyDocumentTypeCode
                ("NULL", "645668116", SC_NOT_FOUND);
        AddressesSteps.verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPatchPartialInAddressesWithOneEmptyFieldAnyDocumentTypeCode(errorMessage, DOCUMENTS_TYPE_IS_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34376")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа через JSON Patch (частичное) в addresses с одним пустым полем \"id\"")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) в addresses с одним пустым полем \"id\"")
    void updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithOneEmptyFieldId() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithOneEmptyFieldId
                ("ADDRESS", "NULL", SC_NOT_FOUND);
        AddressesSteps.verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPatchPartialInAddressesWithOneEmptyFieldId(errorMessage, UPDATEDOCUMENT_DATA_RESOURCE_ADDRESS_NOT_FOUND.content);
    }

    @Test
    @AllureId("34377")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа через JSON Patch (частичное) в addresses с одним пустым полем \"jsonPatch\"")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) в addresses с одним пустым полем \"jsonPatch\"")
    void updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithOneEmptyFieldJsonPatch() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithOneEmptyFieldJsonPatch
                ("ADDRESS", "645668116", SC_BAD_REQUEST);
        AddressesSteps.verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPatchPartialInAddressesWithOneEmptyFieldJsonPatch(errorMessage, JSON_PARSE_ERROR.content);
    }

    @Test
    @AllureId("34378")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа через JSON Patch (частичное) в addresses со всеми пустыми полями")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) в addresses со всеми пустыми полями")
    void updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithAllFieldsEmpty() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithAllFieldsEmpty
                ("NULL", "NULL", SC_BAD_REQUEST);
        AddressesSteps.verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPatchPartialInAddressesWithAllFieldsEmpty(errorMessage, JSON_PARSE_ERROR.content);
    }

    @Test
    @AllureId("34480")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Добавить записи лога виртуальной сущности с пустым полем \"documentLogAppendRequest\"")
    @Description("Проверить, что добавляются записи лога виртуальной сущности с пустым полем \"documentLogAppendRequest\"")
    void addVirtualEntityLogEntriesWithAnEmptyDocumentLogAppendRequestField() {
        ErknmData errorMessage = AddressesSteps.addVirtualEntityLogEntriesWithAnEmptyDocumentLogAppendRequestField(SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatVirtualEntityLogEntriesAreAddedWithAnEmptyDocumentLogAppendRequestField(errorMessage, ERROR_CALCULATING_SHORT_DOCUMENT_TYPE_CODES.content);
    }

    @Test
    @AllureId("34452")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить документ заданного типа (полное) в addresses c неверным форматом тела запроса")
    @Description("Проверить, что обновляются документ заданного типа (полное) в addresses c неверным форматом тела запроса")
    void updateDocumentOfTheGivenTypeFullInAddressesWithAnInvalidRequestBodyFormat() {
        ErknmData errorMessage = AddressesSteps.updateDocumentOfTheGivenTypeFullInAddressesWithAnInvalidRequestBodyFormat
                ("ADDRESS", "645668116", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.checkThatTheDocumentOfTheSpecifiedTypeFullIsUpdatedInAddressesWithAnInvalidRequestBodyFormat(errorMessage, UNABLE_TO_DESERIALIZE_JSON_STRING.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2729")
    @AllureId("34453")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Обновить документ заданного типа (полное) в addresses с недостающими правами")
    @Description("Проверить, что обновляются документ заданного типа (полное) в addresses с недостающими правами")
    void updateDocumentOfTheGivenTypeFullInAddressesWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.updateDocumentOfTheGivenTypeFullInAddressesWithMissingRights
                ("ADDRESS", "645668116", SC_FORBIDDEN);
        AddressesSteps.checkThatTheDocumentOfTheSpecifiedTypeFullIsUpdatedInAddressesWithMissingRights(errorMessage, UNABLE_TO_DESERIALIZE_JSON_STRING.content);
    }

    @Test
    @AllureId("34441")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа через JSON Put (частичное) в addresses c неверным форматом тела запроса")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Put (частичное) в addresses c неверным форматом тела запроса")
    void updateDocumentDataOfTheSpecifiedTypeViaJsonPutPartialToAddressesWithAnInvalidRequestBodyFormat() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataOfTheSpecifiedTypeViaJsonPutPartialToAddressesWithAnInvalidRequestBodyFormat
                ("ADDRESS", "645668116", SC_BAD_REQUEST);
        AddressesSteps.checkThatTheDocumentDataOfTheGivenTypeIsUpdatedViaJsonPutPartialInAddressesWithAnIncorrectRequestBodyFormat(errorMessage, UNRECOGNIZED_TOKEN.content);
    }

    @Test
    @AllureId("34481")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Добавить записи лога виртуальной сущности с методом get")
    @Description("Проверить, что добавляются записи лога виртуальной сущности с методом get")
    void addVirtualEntityLogEntriesWithTheGetMethod() {
        ErknmData errorMessage = AddressesSteps.addVirtualEntityLogEntriesWithTheGetMethod(SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatVirtualEntityLogEntriesAreAddedWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34418")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа через JSON Patch (частичное) в addresses c неверным форматом тела запроса")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) в addresses c неверным форматом тела запроса")
    void updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithAnInvalidRequestBodyFormat() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithAnInvalidRequestBodyFormat
                ("ADDRESS", "645668116", SC_BAD_REQUEST);
        AddressesSteps.verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPatchPartialInAddressesWithAnInvalidRequestBodyFormat(errorMessage, UNRECOGNIZED_TOKEN.content);
    }

    @Test
    @AllureId("34482")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить полную информацию записи лога документа/виртуальной сущности с пустым полем \"logId\"")
    @Description("Проверить, что получаем полную информацию записи лога документа/виртуальной сущности с пустым полем \"logId\"")
    void getFullLogEntryInformationForDocumentVirtualEntityWithAnEmptyLogIdField() {
        Response errorMessage = AddressesSteps.getFullLogEntryInformationForDocumentVirtualEntityWithAnEmptyLogIdField("", SC_NOT_FOUND);
        AddressesSteps.verifyThatWeReceiveCompleteInformationAboutTheDocumentVirtualEntityLogEntryWithAnEmptyLogIdField(errorMessage);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2732")
    @AllureId("34483")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить полную информацию записи лога документа/виртуальной сущности с недостающими правами")
    @Description("Проверить, что получаем полную информацию записи лога документа/виртуальной сущности с недостающими правами")
    void getFullLogEntryInformationForDocumentVirtualEntityWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.getFullLogEntryInformationForDocumentVirtualEntityWithMissingRights
                (getDocumentValue("ADDRESSES_LOG_ROW_ID"), SC_FORBIDDEN);
        AddressesSteps.verifyThatWeReceiveCompleteInformationAboutTheDocumentVirtualEntityLogEntryWithMissingRights(errorMessage, ERROR_RETRIEVING_LOG_ENTRY.content);
    }

    @Test
    @AllureId("34442")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа через JSON Put (частичное) в addresses с недостающими правами")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Put (частичное) в addresses с недостающими правами")
    void updateDocumentDataOfTheSpecifiedTypeViaJsonPutPartialToAddressesWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataOfTheSpecifiedTypeViaJsonPutPartialToAddressesWithMissingRights
                ("ADDRESS", "645668116", SC_FORBIDDEN);
        AddressesSteps.checkThatTheDocumentDataOfTheGivenTypeIsUpdatedViaJsonPutPartialInAddressesWithMissingRights(errorMessage, ADDRESSES_DENIES_UPDATE.content);
    }

    @Test
    @AllureId("34484")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить полную информацию записи лога документа/виртуальной сущности с методом post")
    @Description("Проверить, что получаем полную информацию записи лога документа/виртуальной сущности с методом post")
    void getFullLogEntryInformationForDocumentVirtualEntityWithThePostMethod() {
        ErknmData errorMessage = AddressesSteps.getFullLogEntryInformationForDocumentVirtualEntityWithThePostMethod
                (getDocumentValue("ADDRESSES_LOG_ROW_ID"), SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatWeReceiveCompleteInformationAboutTheDocumentVirtualEntityLogEntryWithThePostMethod(errorMessage, REQUEST_METHOD_POST.content);
    }

    @Test
    @AllureId("34454")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить документ заданного типа (полное) в addresses c методом get")
    @Description("Проверить, что обновляются документ заданного типа (полное) в addresses c методом get")
    void updateDocumentOfTheGivenTypeFullInAddressesWithTheGetMethod() {
        ErknmData errorMessage = AddressesSteps.updateDocumentOfTheGivenTypeFullInAddressesWithTheGetMethod
                ("ADDRESS", "645668116", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.checkThatTheDocumentOfTheSpecifiedTypeFullIsUpdatedInAddressesWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34419")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа через JSON Patch (частичное) в addresses с недостающими правами")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) в addresses с недостающими правами")
    void updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithMissingRights
                ("ADDRESS", "645668116", SC_FORBIDDEN);
        AddressesSteps.verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPatchPartialInAddressesWithMissingRights(errorMessage, ADDRESSES_DENIES_UPDATE.content);
    }

    @Test
    @AllureId("34485")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить полную информацию записи лога документа/виртуальной сущности с двумя \"logId\"")
    @Description("Проверить, что получаем полную информацию записи лога документа/виртуальной сущности с двумя \"logId\"")
    void getFullLogEntryInformationForDocumentVirtualEntityWithTwoLogId() {
        ErknmData errorMessage = AddressesSteps.getFullLogEntryInformationForDocumentVirtualEntityWithTwoLogId
                ("1", "1", SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeReceiveCompleteInformationAboutTheDocumentVirtualEntityLogEntryWithTwoLogId(errorMessage, ERROR_CALCULATING_DOCUMENT_TYPE.content);
    }

    @Test
    @AllureId("34443")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа через JSON Put (частичное) в addresses c методом get")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Put (частичное) в addresses c методом get")
    void updateDocumentDataOfTheSpecifiedTypeViaJsonPutPartialToAddressesWithTheGetMethod() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataOfTheSpecifiedTypeViaJsonPutPartialToAddressesWithTheGetMethod
                ("ADDRESS", "645668116", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.checkThatTheDocumentDataOfTheGivenTypeIsUpdatedViaJsonPutPartialInAddressesWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34486")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить количество документов заданного типа с одним полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем количество документов заданного типа с одним полем \"anyDocumentTypeCode\"")
    void getTheNumberOfDocumentsOfGivenTypeWithSingleAnyDocumentTypeCodeField() {
        Response errorMessage = AddressesSteps.getTheNumberOfDocumentsOfGivenTypeWithSingleAnyDocumentTypeCodeField
                ("", SC_NOT_FOUND);
        AddressesSteps.verifyThatWeReceiveTheNumberOfDocumentsOfGivenTypeWithOneAnyDocumentTypeCodeField(errorMessage);
    }

    @Test
    @AllureId("34455")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Обновить документ заданного типа (полное) в addresses с двумя типами \"anyDocumentTypeCode\"")
    @Description("Проверить, что обновляются документ заданного типа (полное) в addresses с двумя типами \"anyDocumentTypeCode\"")
    void updateDocumentOfTheGivenTypeFullInAddressesWithTwoTypesAnyDocumentTypeCode() {
        ErknmData errorMessage = AddressesSteps.updateDocumentOfTheGivenTypeFullInAddressesWithTwoTypesAnyDocumentTypeCode
                ("ADDRESS", "ADDRESS", "645668116", SC_BAD_REQUEST);
        AddressesSteps.checkThatTheDocumentOfTheSpecifiedTypeFullIsUpdatedInAddressesWithTwoTypesAnyDocumentTypeCode(errorMessage, INVALID_DOCUMENT_ADDRESS.content);
    }

    @Test
    @AllureId("34422")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Обновить данные документа заданного типа через JSON Patch (частичное) в addresses c методом get")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) в addresses c методом get")
    void updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithTheGetMethod() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithTheGetMethod
                ("ADDRESS", "645668116", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPatchPartialInAddressesWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34487")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить количество документов заданного типа с двумя типами \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем количество документов заданного типа с двумя типами \"anyDocumentTypeCode\"")
    void getTheNumberOfDocumentsOfGivenTypeWithTwoTypesAnyDocumentTypeCode() {
        Response errorMessage = AddressesSteps.getTheNumberOfDocumentsOfGivenTypeWithTwoTypesAnyDocumentTypeCode
                ("BUILDING", "BUILDING", SC_NOT_FOUND);
        verifyThatWeReceiveTheNumberOfDocumentsOfGivenTypeWithTwoTypesAnyDocumentTypeCode(errorMessage);
    }

    @Test
    @AllureId("34444")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа через JSON Put (частичное) в addresses с двумя типами \"anyDocumentTypeCode\"")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Put (частичное) в addresses с двумя типами \"anyDocumentTypeCode\"")
    void updateDocumentDataOfTheSpecifiedTypeViaJsonPutPartialToAddressesWithTwoTypesAnyDocumentTypeCode() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataOfTheSpecifiedTypeViaJsonPutPartialToAddressesWithTwoTypesAnyDocumentTypeCode
                ("ADDRESS", "ADDRESS", "645668116", SC_BAD_REQUEST);
        AddressesSteps.checkThatTheDocumentDataOfTheGivenTypeIsUpdatedViaJsonPutPartialInAddressesWithTwoTypesAnyDocumentTypeCode(errorMessage, INVALID_DOCUMENT_TYPE_SHORT_CODE_ADDRESS.content);
    }

    @Test
    @AllureId("34456")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа в addresses с одним пустым полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа в addresses с одним пустым полем \"anyDocumentTypeCode\"")
    void getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithOneEmptyFieldAnyDocumentTypeCode() {
        ErknmData errorMessage = AddressesSteps.getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithOneEmptyFieldAnyDocumentTypeCode
                ("NULL", "765bef38-49af-4d19-8dc8-4af2ffb69d9e", "ASC", SC_NOT_FOUND);
        AddressesSteps.verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfCertainTypeInAddressesWithOneEmptyFieldAnyDocumentTypeCode(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34423")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа через JSON Patch (частичное) в addresses с двумя типами \"anyDocumentTypeCode\"")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) в addresses с двумя типами \"anyDocumentTypeCode\"")
    void updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithTwoTypesAnyDocumentTypeCode() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithTwoTypesAnyDocumentTypeCode
                ("ADDRESS", "ADDRESS", "645668116", SC_BAD_REQUEST);
        AddressesSteps.verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPatchPartialInAddressesWithTwoTypesAnyDocumentTypeCode(errorMessage, INVALID_DOCUMENT_TYPE_SHORT_CODE_ADDRESS.content);
    }

    @Test
    @AllureId("34457")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа в addresses с одним пустым полем \"docId\"")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа в addresses с одним пустым полем \"docId\"")
    void getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithOneEmptyFieldDocId() {
        RolesList.RolesListItem[] errorMessage = AddressesSteps.getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithOneEmptyFieldDocId
                ("BUILDING", "NULL", "ASC", SC_OK);
        verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfCertainTypeInAddressesWithOneEmptyFieldDocId(errorMessage);
    }

    @Test
    @AllureId("34445")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить документ заданного типа (полное) в addresses с одним пустым полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что обновляются документ заданного типа (полное) в addresses с одним пустым полем \"anyDocumentTypeCode\"")
    void updateDocumentOfTheGivenTypeFullInAddressesWithOneEmptyFieldAnyDocumentTypeCode() {
        ErknmData errorMessage = AddressesSteps.updateDocumentOfTheGivenTypeFullInAddressesWithOneEmptyFieldAnyDocumentTypeCode
                ("NULL", "645668116", SC_NOT_FOUND);
        AddressesSteps.checkThatTheDocumentOfTheSpecifiedTypeFullIsUpdatedInAddressesWithOneEmptyFieldAnyDocumentTypeCode(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34458")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа в addresses с одним пустым полем \"sort\"")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа в addresses с одним пустым полем \"sort\"")
    void getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithOneEmptyFieldSort() {
        ErknmData errorMessage = AddressesSteps.getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithOneEmptyFieldSort
                ("BUILDING", "765bef38-49af-4d19-8dc8-4af2ffb69d9e", "NULL", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfCertainTypeInAddressesWithOneEmptyFieldSort(errorMessage, INVALID_VALUE_NULL.content);
    }

    @Test
    @AllureId("34426")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа через JSON Put (частичное) в addresses с одним пустым полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Put (частичное) в addresses с одним пустым полем \"anyDocumentTypeCode\"")
    void updateDocumentDataOfTheGivenTypeViaJsonPutPartialInAddressesWithOneEmptyFieldAnyDocumentTypeCode() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataOfTheGivenTypeViaJsonPutPartialInAddressesWithOneEmptyFieldAnyDocumentTypeCode
                ("NULL", "645668116", SC_NOT_FOUND);
        AddressesSteps.verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPutPartialInAddressesWithOneEmptyFieldAnyDocumentTypeCode(errorMessage, DOCUMENTS_TYPE_IS_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34459")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа в addresses со всеми пустыми полями")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа в addresses со всеми пустыми полями")
    void getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithAllFieldsEmpty() {
        ErknmData errorMessage = AddressesSteps.getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithAllFieldsEmpty
                ("NULL", "NULL", "NULL", SC_NOT_FOUND);
        AddressesSteps.verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfCertainTypeInAddressesWithAllFieldsEmpty(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34464")
    @Defect("https://itpm.mos.ru/browse/CDP-2730")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа в addresses с недостающими правами")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа в addresses с недостающими правами")
    void getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithMissingRights
                ("BUILDING", "765bef38-49af-4d19-8dc8-4af2ffb69d9e", "ASC", SC_FORBIDDEN);
        AddressesSteps.verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfCertainTypeInAddressesWithMissingRights(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34446")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить документ заданного типа (полное) в addresses с одним пустым полем \"id\"")
    @Description("Проверить, что обновляются документ заданного типа (полное) в addresses с одним пустым полем \"id\"")
    void updateDocumentOfTheGivenTypeFullInAddressesWithOneEmptyFieldId() {
        ErknmData errorMessage = AddressesSteps.updateDocumentOfTheGivenTypeFullInAddressesWithOneEmptyFieldId
                ("ADDRESS", "NULL", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.checkThatTheDocumentOfTheSpecifiedTypeFullIsUpdatedInAddressesWithOneEmptyFieldId(errorMessage, UNABLE_TO_DESERIALIZE_JSON_STRING.content);
    }

    @Test
    @AllureId("34465")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа в addresses с методом post")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа в addresses с методом post")
    void getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithThePostMethod() {
        ErknmData errorMessage = AddressesSteps.getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithThePostMethod
                ("BUILDING", "765bef38-49af-4d19-8dc8-4af2ffb69d9e", "ASC", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfCertainTypeInAddressesWithThePostMethod(errorMessage, REQUEST_METHOD_POST.content);
    }

    @Test
    @AllureId("34466")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа в addresses с двумя типами \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа в addresses с двумя типами \"anyDocumentTypeCode\"")
    void getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithTwoTypesAnyDocumentTypeCode() {
        Response response = AddressesSteps.getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithTwoTypesAnyDocumentTypeCode
                ("BUILDING", "BUILDING", "765bef38-49af-4d19-8dc8-4af2ffb69d9e", "ASC", SC_NOT_FOUND);
        verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfCertainTypeInAddressesWithTwoTypesAnyDocumentTypeCode(response);
    }

    @Test
    @AllureId("34447")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить документ заданного типа (полное) в addresses с одним пустым полем \"json\"")
    @Description("Проверить, что обновляются документ заданного типа (полное) в addresses с одним пустым полем \"json\"")
    void updateDocumentOfTheGivenTypeFullInAddressesWithOneEmptyFieldJson() {
        ErknmData errorMessage = AddressesSteps.updateDocumentOfTheGivenTypeFullInAddressesWithOneEmptyFieldJson
                ("ADDRESS", "645668116", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.checkThatTheDocumentOfTheSpecifiedTypeFullIsUpdatedInAddressesWithOneEmptyFieldJson(errorMessage, UNABLE_TO_DESERIALIZE_JSON_STRING.content);
    }

    @Test
    @AllureId("34467")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с одним пустым полем \"docId\"")
    @Description("Проверить, что получаем записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с одним пустым полем \"docId\"")
    void getDocumentLogEntriesAndVirtualEntitiesWithTheSameIdInAddressesWithOneEmptyDocIdField() {
        RolesList.RolesListItem[] errorMessage = AddressesSteps.getDocumentLogEntriesAndVirtualEntitiesWithTheSameIdInAddressesWithOneEmptyDocIdField
                ("NULL", "ASC", SC_OK);
        verifyThatWeReceiveLogEntriesForDocumentsAndVirtualEntitiesWithTheSameIdInAddressesWithOneEmptyDocIdField(errorMessage);
    }

    @Test
    @AllureId("34429")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа через JSON Put (частичное) в addresses с одним пустым полем \"jsonPatch\"")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Put (частичное) в addresses с одним пустым полем \"jsonPatch\"")
    void updateDocumentDataOfTheGivenTypeViaJsonPutPartialInAddressesWithOneEmptyFieldJsonPatch() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataOfTheGivenTypeViaJsonPutPartialInAddressesWithOneEmptyFieldJsonPatch
                ("ADDRESS", "645668116", SC_BAD_REQUEST);
        AddressesSteps.verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPutPartialInAddressesWithOneEmptyFieldJsonPatch(errorMessage, JSON_PARSE_ERROR.content);
    }

    @Test
    @AllureId("34468")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с одним пустым полем \"sort\"")
    @Description("Проверить, что получаем записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с одним пустым полем \"sort\"")
    void getDocumentLogEntriesAndVirtualEntitiesWithTheSameIdInAddressesWithOneEmptySortField() {
        ErknmData errorMessage = AddressesSteps.getDocumentLogEntriesAndVirtualEntitiesWithTheSameIdInAddressesWithOneEmptySortField
                ("765bef38-49af-4d19-8dc8-4af2ffb69d9e", "NULL", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatWeReceiveLogEntriesForDocumentsAndVirtualEntitiesWithTheSameIdInAddressesWithOneEmptySortField(errorMessage, INVALID_VALUE_NULL.content);
    }

    @Test
    @AllureId("34448")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить документ заданного типа (полное) в addresses со всеми пустыми полями")
    @Description("Проверить, что обновляются документ заданного типа (полное) в addresses со всеми пустыми полями")
    void updateDocumentOfTheGivenTypeFullInAddressesWithAllFieldsEmpty() {
        ErknmData errorMessage = AddressesSteps.updateDocumentOfTheGivenTypeFullInAddressesWithAllFieldsEmpty
                ("NULL", "NULL", SC_NOT_FOUND);
        AddressesSteps.checkThatTheDocumentOfTheSpecifiedTypeFullIsUpdatedInAddressesWithAllFieldsEmpty(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34469")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить записи лога документа и виртуальных сущностей с тем же идентификатором в addresses со всеми пустыми полями")
    @Description("Проверить, что получаем записи лога документа и виртуальных сущностей с тем же идентификатором в addresses со всеми пустыми полями")
    void getDocumentLogEntriesAndVirtualEntitiesWithTheSameIdInAddressesWithAllFieldsEmpty() {
        ErknmData errorMessage = AddressesSteps.getDocumentLogEntriesAndVirtualEntitiesWithTheSameIdInAddressesWithAllFieldsEmpty
                ("NULL", "NULL", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatWeReceiveLogEntriesForDocumentsAndVirtualEntitiesWithTheSameIdInAddressesWithAllFieldsEmpty(errorMessage, INVALID_VALUE_NULL.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2731")
    @AllureId("34470")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с недостающими правами")
    @Description("Проверить, что получаем записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с недостающими правами")
    void getDocumentLogEntriesAndVirtualEntitiesWithTheSameIdInAddressesWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.getDocumentLogEntriesAndVirtualEntitiesWithTheSameIdInAddressesWithMissingRights
                ("765bef38-49af-4d19-8dc8-4af2ffb69d9e", "ASC", SC_FORBIDDEN);
        AddressesSteps.verifyThatWeReceiveLogEntriesForDocumentsAndVirtualEntitiesWithTheSameIdInAddressesWithMissingRights(errorMessage, INVALID_VALUE_NULL.content);
    }

    @Test
    @AllureId("34471")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с методом post")
    @Description("Проверить, что получаем записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с методом post")
    void getDocumentLogEntriesAndVirtualEntitiesWithTheSameIdInAddressesWithThePostMethod() {
        ErknmData errorMessage = AddressesSteps.getDocumentLogEntriesAndVirtualEntitiesWithTheSameIdInAddressesWithThePostMethod
                ("765bef38-49af-4d19-8dc8-4af2ffb69d9e", "ASC", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatWeReceiveLogEntriesForDocumentsAndVirtualEntitiesWithTheSameIdInAddressesWithThePostMethod(errorMessage, REQUEST_METHOD_POST.content);
    }

    @Test
    @AllureId("34472")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с двумя типами \"docId\"")
    @Description("Проверить, что получаем записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с двумя типами \"docId\"")
    void getDocumentLogEntriesAndVirtualEntitiesWithTheSameIdInAddressesWithTwoTypesOfDocId() {
        Response response = AddressesSteps.getDocumentLogEntriesAndVirtualEntitiesWithTheSameIdInAddressesWithTwoTypesOfDocId
                ("765bef38-49af-4d19-8dc8-4af2ffb69d9e", "765bef38-49af-4d19-8dc8-4af2ffb69d9e", "ASC", SC_NOT_FOUND);
        verifyThatWeReceiveLogEntriesForDocumentsAndVirtualEntitiesWithTheSameIdInAddressesWithTwoTypesOfDocId(response);
    }

    @Test
    @AllureId("34431")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа через JSON Put (частичное) в addresses со всеми пустыми полями")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Put (частичное) в addresses со всеми пустыми полями")
    void updateDocumentDataOfTheGivenTypeViaJsonPutPartialInAddressesWithAllFieldsEmpty() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataOfTheGivenTypeViaJsonPutPartialInAddressesWithAllFieldsEmpty
                ("NULL", "NULL", SC_BAD_REQUEST);
        AddressesSteps.verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPutPartialInAddressesWithAllFieldsEmpty(errorMessage, JSON_PARSE_ERROR.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2750")
    @AllureId("34558")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить документы заданного типа по массиву идентификаторов с недостающими правами")
    @Description("Проверить, что получаем документы заданного типа по массиву идентификаторов с недостающими правами")
    void getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithMissingPermissions() {
        ErknmData errorMessage = AddressesSteps.getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithMissingPermissions
                ("BUILDING", SC_FORBIDDEN);
        AddressesSteps.checkThatWeReceiveDocumentsOfTheSpecifiedTypeByTheArrayOfIdentifiersWithMissingRights(errorMessage, JSON_PARSE_ERROR.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2748")
    @AllureId("34531")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить количество документов заданного типа с недостающими правами")
    @Description("Проверить, что получаем количество документов заданного типа с недостающими правами")
    void getTheNumberOfDocumentsOfGivenTypeWithMissingPermissions() {
        ErknmData errorMessage = AddressesSteps.getTheNumberOfDocumentsOfGivenTypeWithMissingPermissions
                ("BUILDING", SC_FORBIDDEN);
        AddressesSteps.checkThatWeReceiveTheNumberOfDocumentsOfGivenTypeWithMissingRights(errorMessage, JSON_PARSE_ERROR.content);
    }

    @Test
    @AllureId("34663")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить описание типа документа из спецсимволов")
    @Description("Проверить, что получаем описание типа документа из спецсимволов")
    void getDocumentTypeDescriptionFromSpecialCharacters() {
        ErknmData errorMessage = AddressesSteps.getDocumentTypeDescriptionFromSpecialCharacters
                ("!", SC_BAD_REQUEST);
        AddressesSteps.checkThatWeAreGettingDocumentTypeDescriptionFromSpecialCharacters(errorMessage, GETTING_DOCUMENT_TYPE_DESCRIPTION_INVALID_REQUEST_SHORT_CODE.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2764")
    @AllureId("34664")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить описание типа \"BUILDING\" документа с недостающими правами")
    @Description("Проверить, что получаем описание типа \"BUILDING\" документа с недостающими правами")
    void getDocumentTypeDescriptionWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.getDocumentTypeDescriptionWithMissingRights
                ("BUILDING", SC_FORBIDDEN);
        AddressesSteps.checkThatWeAreGettingDocumentTypeDescriptionWithMissingRights(errorMessage, GETTING_DOCUMENT_TYPE_DESCRIPTION_INVALID_REQUEST_SHORT_CODE.content);
    }

    @Test
    @AllureId("34559")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документы заданного типа по массиву идентификаторов с методом get")
    @Description("Проверить, что получаем документы заданного типа по массиву идентификаторов с методом get")
    void getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithTheGetMethod() {
        ErknmData errorMessage = AddressesSteps.getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithTheGetMethod
                ("BUILDING", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.checkThatWeReceiveDocumentsOfTheSpecifiedTypeByTheArrayOfIdentifiersWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34532")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить количество документов заданного типа с методом post")
    @Description("Проверить, что получаем количество документов заданного типа с методом post")
    void getTheNumberOfDocumentsOfGivenTypeWithThePostMethod() {
        ErknmData errorMessage = AddressesSteps.getTheNumberOfDocumentsOfGivenTypeWithThePostMethod
                ("BUILDING", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.checkThatWeReceiveTheNumberOfDocumentsOfGivenTypeWithThePostMethod(errorMessage, REQUEST_METHOD_POST.content);
    }

    @Test
    @AllureId("34560")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документы заданного типа по массиву идентификаторов из спецсимволов")
    @Description("Проверить, что получаем документы заданного типа по массиву идентификаторов из спецсимволов")
    void getDocumentsOfGivenTypeByAnArrayOfIdentifiersFromSpecialCharacters() {
        ErknmData errorMessage = AddressesSteps.getDocumentsOfGivenTypeByAnArrayOfIdentifiersFromSpecialCharacters
                ("!", SC_BAD_REQUEST);
        AddressesSteps.checkThatWeReceiveDocumentsOfTheSpecifiedTypeByTheArrayOfIdentifiersFromSpecialCharacters(errorMessage, RETRIEVING_DOCUMENTS_OF_GIVEN_TYPES.content);
    }

    @Test
    @AllureId("34665")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить описание типа документа с методом post")
    @Description("Проверить, что получаем описание типа документа с методом post")
    void getDocumentTypeDescriptionWithThePostMethod() {
        ErknmData errorMessage = AddressesSteps.getDocumentTypeDescriptionWithThePostMethod
                ("LAND", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.checkThatWeAreGettingDocumentTypeDescriptionWithThePostMethod(errorMessage, REQUEST_METHOD_POST_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34533")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить количество документов заданного типа из спецсимволов")
    @Description("Проверить, что получаем количество документов заданного типа из спецсимволов")
    void getTheNumberOfDocumentsOfGivenTypeFromSpecialCharacters() {
        ErknmData errorMessage = AddressesSteps.getTheNumberOfDocumentsOfGivenTypeFromSpecialCharacters
                ("!", SC_BAD_REQUEST);
        AddressesSteps.checkThatWeReceiveTheNumberOfDocumentsOfGivenTypeFromSpecialCharacters(errorMessage, INCCORECT_SHORT_CODE_FOR_DOCUMENT_TYPE_RECEIVED.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2819")
    @AllureId("34666")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить описание типа документа \"LAND\"")
    @Description("Проверить, что получаем описание типа документа \"LAND\"")
    void getDescriptionOfTheDocumentTypeLand() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_DOCUMENT_TYPES_LAND_RESPONSE"));
        Response response = AddressesSteps.getDescriptionOfTheDocumentTypeLand("LAND", SC_OK);
        checkJsonEquality("Проверить, что получаем описание типа документа \"LAND\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("34561")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"),
            @Tag("platform")})
    @DisplayName("Получить документы заданного типа по массиву идентификаторов с типом \"ADDRESS\"")
    @Description("Проверить, что получаем документы заданного типа по массиву идентификаторов с типом \"ADDRESS\"")
    void getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithTheTypeAddress() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FETCH_ADDRESS_RESPONSE"));
        Response response = AddressesSteps.getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithTheTypeAddress
                ("ADDRESS", SC_OK);
        checkJsonEquality("Проверить, что получаем документы заданного типа по массиву идентификаторов с типом \"ADDRESS\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("34534")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить количество документов заданного типа \"ADDRESS\"")
    @Description("Проверить, что получаем количество документов заданного типа \"ADDRESS\"")
    void getTheNumberOfDocumentsOfGivenTypeAddress() {
        Response response = AddressesSteps.getTheNumberOfDocumentsOfGivenTypeAddress("ADDRESS", SC_OK);
        AddressesSteps.checkThatWeReceiveTheNumberOfDocumentsOfGivenTypeAddress(response);
    }

    @Test
    @AllureId("34667")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"),
            @Tag("platform")})
    @DisplayName("Получить описание типа документа \"ADDRESS\"")
    @Description("Проверить, что получаем описание типа документа \"ADDRESS\"")
    void getDescriptionOfTheDocumentTypeAddress() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_DOCUMENT_TYPES_ADDRESS_RESPONSE"));
        Response response = AddressesSteps.getDescriptionOfTheDocumentTypeAddress("ADDRESS", SC_OK);
        checkJsonEquality("Проверить, что получаем описание типа документа \"ADDRESS\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("34562")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"),
            @Tag("platform")})
    @DisplayName("Получить документы заданного типа по массиву идентификаторов с типом \"LAND\"")
    @Description("Проверить, что получаем документы заданного типа по массиву идентификаторов с типом \"LAND\"")
    void getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithTheTypeLand() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FETCH_LAND_RESPONSE"));
        Response response = AddressesSteps.getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithTheTypeLand
                ("LAND", SC_OK);
        checkJsonEquality("Проверить, что получаем документы заданного типа по массиву идентификаторов с типом \"LAND\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("34535")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить количество документов заданного типа \"LAND\"")
    @Description("Проверить, что получаем количество документов заданного типа \"LAND\"")
    void getTheNumberOfDocumentsOfGivenTypeLand() {
        Response response = AddressesSteps.getTheNumberOfDocumentsOfGivenTypeLand("LAND", SC_OK);
        AddressesSteps.checkThatWeReceiveTheNumberOfDocumentsOfGivenTypeLand(response);
    }

    @Test
    @AllureId("34563")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ заданного типа по идентификатору с одним полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем документ заданного типа по идентификатору с одним полем \"anyDocumentTypeCode\"")
    void getDocumentOfGivenTypeByIdWithOneFieldAnyDocumentTypeCode() {
        ErknmData errorMessage = AddressesSteps.getDocumentOfGivenTypeByIdWithOneFieldAnyDocumentTypeCode
                ("NULL", "765bef38-49af-4d19-8dc8-4af2ffb69d9e", SC_NOT_FOUND);
        AddressesSteps.checkThatWeReceiveDocumentOfTheSpecifiedTypeByIdentifierWithOneFieldAnyDocumentTypeCode(errorMessage, RESOURCE_NOT_FOUND_DOCUMENT.content);
    }

    @Test
    @AllureId("34536")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документы заданного типа по массиву идентификаторов с одним полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем документы заданного типа по массиву идентификаторов с одним полем \"anyDocumentTypeCode\"")
    void getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithOneFieldAnyDocumentTypeCode() {
        ErknmData errorMessage = AddressesSteps.getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithOneFieldAnyDocumentTypeCode
                ("NULL", SC_NOT_FOUND);
        AddressesSteps.checkThatWeReceiveDocumentsOfGivenTypeByAnArrayOfIdentifiersWithOneFieldAnyDocumentTypeCode(errorMessage, RETRIEVING_DOCUMENTS_OF_GIVEN_TYPE.content);
    }

    @Test
    @AllureId("34564")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ заданного типа по идентификатору с одним полем \"id\"")
    @Description("Проверить, что получаем документ заданного типа по идентификатору с одним полем \"id\"")
    void getDocumentOfGivenTypeByIdWithOneFieldId() {
        ErknmData errorMessage = AddressesSteps.getDocumentOfGivenTypeByIdWithOneFieldId
                ("BUILDING", "NULL", SC_NOT_FOUND);
        AddressesSteps.checkThatWeReceiveDocumentOfTheSpecifiedTypeByIdentifierWithOneFieldId(errorMessage, ERROR_RECEIVING_DOCUMENT_CHARACTERISTICS_ADDRESS.content);
    }

    @Test
    @AllureId("34537")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документы заданного типа по массиву идентификаторов с одним полем \"ids\"")
    @Description("Проверить, что получаем документы заданного типа по массиву идентификаторов с одним полем \"ids\"")
    void getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithOneFieldIds() {
        RolesList.RolesListItem[] errorMessage = AddressesSteps.getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithOneFieldIds
                ("BUILDING", SC_OK);
        AddressesSteps.checkThatWeReceiveDocumentsOfGivenTypeByAnArrayOfIdentifiersWithOneIdsField(errorMessage);
    }

    @Test
    @AllureId("34565")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ заданного типа по идентификатору со всеми пустыми полями")
    @Description("Проверить, что получаем документ заданного типа по идентификатору со всеми пустыми полями")
    void getDocumentOfGivenTypeByIdWithAllFieldsEmpty() {
        ErknmData errorMessage = AddressesSteps.getDocumentOfGivenTypeByIdWithAllFieldsEmpty
                ("NULL", "NULL", SC_NOT_FOUND);
        AddressesSteps.checkThatWeReceiveDocumentOfTheSpecifiedTypeByIdentifierWithAllFieldsEmpty(errorMessage, RESOURCE_NOT_FOUND_DOCUMENT.content);
    }

    @Test
    @AllureId("34538")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документы заданного типа по массиву идентификаторов со всеми пустыми полями")
    @Description("Проверить, что получаем документы заданного типа по массиву идентификаторов со всеми пустыми полями")
    void getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithAllFieldsEmpty() {
        ErknmData errorMessage = AddressesSteps.getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithAllFieldsEmpty
                ("NULL", SC_NOT_FOUND);
        AddressesSteps.checkThatWeReceiveDocumentsOfGivenTypeByAnArrayOfIdentifiersWithAllFieldsEmpty(errorMessage, RETRIEVING_DOCUMENTS_OF_GIVEN_TYPE.content);
    }

    @Test
    @AllureId("34566")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ заданного типа по идентификатору с двумя типами \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем документ заданного типа по идентификатору с двумя типами \"anyDocumentTypeCode\"")
    void getDocumentOfGivenTypeByIdWithTwoTypesAnyDocumentTypeCode() {
        Response errorMessage = AddressesSteps.getDocumentOfGivenTypeByIdWithTwoTypesAnyDocumentTypeCode
                ("BUILDING", "BUILDING", "765bef38-49af-4d19-8dc8-4af2ffb69d9e", SC_NOT_FOUND);
        checkThatWeReceiveDocumentOfTheSpecifiedTypeByIdentifierWithTwoTypesAnyDocumentTypeCode(errorMessage);
    }

    @Test
    @AllureId("34539")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документы заданного типа по массиву идентификаторов с двумя типами \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем документы заданного типа по массиву идентификаторов с двумя типами \"anyDocumentTypeCode\"")
    void getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithTwoTypesAnyDocumentTypeCode() {
        ErknmData errorMessage = AddressesSteps.getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithTwoTypesAnyDocumentTypeCode
                ("BUILDING", "BUILDING", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.checkThatWeReceiveDocumentsOfGivenTypeByAnArrayOfIdentifiersWithTwoTypesAnyDocumentTypeCode(errorMessage, REQUEST_METHOD_POST.content);
    }

    @Test
    @AllureId("34567")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ заданного типа по идентификатору из спецсимволов")
    @Description("Проверить, что получаем документ заданного типа по идентификатору из спецсимволов")
    void getDocumentOfGivenTypeByIdFromSpecialCharacters() {
        ErknmData errorMessage = AddressesSteps.getDocumentOfGivenTypeByIdFromSpecialCharacters
                ("!", "765bef38-49af-4d19-8dc8-4af2ffb69d9e", SC_BAD_REQUEST);
        AddressesSteps.checkThatWeReceiveDocumentOfTheSpecifiedTypeByIdentifierFromSpecialCharacters(errorMessage, INVALID_DOCUMENT_TYPE_SHORT_CODE_RECEIVING.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2755")
    @AllureId("34570")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить описания всех типов документов с недостающими правами")
    @Description("Проверить, что получаем описание всех типов документов с недостающими правами")
    void getDescriptionsOfAllDocumentTypesWithMissingPermissions() {
        ErknmData errorMessage = AddressesSteps.getDescriptionsOfAllDocumentTypesWithMissingPermissions(SC_FORBIDDEN);
        AddressesSteps.verifyThatWeReceiveDescriptionOfAllTypesOfDocumentsWithMissingRights(errorMessage, REQUEST_METHOD_POST_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34672")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить документ заданного типа по идентификатору с недостающими правами")
    @Description("Проверить, что получаем документ заданного типа по идентификатору с недостающими правами")
    void getDocumentOfGivenTypeByIdWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.getDocumentOfGivenTypeByIdWithMissingRights
                ("BUILDING", "765bef38-49af-4d19-8dc8-4af2ffb69d9e", SC_FORBIDDEN);
        AddressesSteps.checkThatWeReceiveDocumentOfTheSpecifiedTypeByIdentifierWithMissingRights(errorMessage, INVALID_DOCUMENT_TYPE_SHORT_CODE_RECEIVING.content);
    }

    @Test
    @AllureId("34571")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить описания всех типов документов с методом post в address")
    @Description("Проверить, что получаем описание всех типов документов с методом post в address")
    void getDescriptionsOfAllDocumentTypesWithThePostMethodAddress() {
        ErknmData errorMessage = AddressesSteps.getDescriptionsOfAllDocumentTypesWithThePostMethod(SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatWeReceiveDescriptionOfAllTypesOfDocumentsWithThePostMethod(errorMessage, REQUEST_METHOD_POST_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34670")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ заданного типа по идентификатору с методом post")
    @Description("Проверить, что получаем документ заданного типа по идентификатору с методом post")
    void getDocumentOfGivenTypeByIdWithThePostMethod() {
        ErknmData errorMessage = AddressesSteps.getDocumentOfGivenTypeByIdWithThePostMethod
                ("BUILDING", "765bef38-49af-4d19-8dc8-4af2ffb69d9e", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.checkThatWeReceiveDocumentOfTheSpecifiedTypeByIdentifierWithThePostMethod(errorMessage, REQUEST_METHOD_POST_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34572")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"),
            @Tag("platform")})
    @DisplayName("Получить документ заданного типа по идентификатору с типом \"ADDRESS\"")
    @Description("Проверить, что получаем документ заданного типа по идентификатору с типом \"ADDRESS\"")
    void getDocumentOfGivenTypeByIdWithTheTypeAddress() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FETCH_ID_ADDRESS_RESPONSE"));
        Response response = AddressesSteps.getDocumentOfGivenTypeByIdWithTheTypeAddress("ADDRESS",
                "646372409", SC_OK);
        checkJsonEquality("Проверить, что получаем документ заданного типа по идентификатору с типом \"ADDRESS\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("34573")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"),
            @Tag("platform")})
    @DisplayName("Получить документ заданного типа по идентификатору с типом \"LAND\"")
    @Description("Проверить, что получаем документ заданного типа по идентификатору с типом \"LAND\"")
    void getDocumentOfGivenTypeByIdWithTheTypeLand() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FETCH_ID_LAND_RESPONSE"));
        Response response = AddressesSteps.getDocumentOfGivenTypeByIdWithTheTypeLand("LAND",
                getDocumentValue("ADDRESSES_CRUD_FETCH_ID_LAND_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем документ заданного типа по идентификатору с типом \"LAND\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("34703")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Импорт записей из конкретного файла c одним полем \"fileName\"")
    @Description("Проверить, что получаем импорт записей из конкретного файла c одним полем \"fileName\"")
    void importRecordsFromSpecificFileWithOneFileNameField() {
        Response errorMessage = AddressesSteps.importRecordsFromSpecificFileWithOneFileNameField("1", "", SC_NOT_FOUND);
        AddressesSteps.checkThatWeAreImportingRecordsFromSpecificFileWithOneFileNameField(errorMessage);
    }

    @Test
    @AllureId("34574")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить постранично документы заданного типа с одним полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем постранично документы заданного типа с одним полем \"anyDocumentTypeCode\"")
    void getPageByPageDocumentsOfGivenTypeWithOneAnyDocumentTypeCodeField() {
        ErknmData errorMessage = AddressesSteps.getPageByPageDocumentsOfGivenTypeWithOneAnyDocumentTypeCodeField
                ("NULL", "1", "16", SC_NOT_FOUND);
        AddressesSteps.verifyThatWeReceivePageByPageDocumentsOfGivenTypeWithOneAnyDocumentTypeCodeField(errorMessage, PAGE_BY_PAGE_RETRIEVING_DOCUMENTS_OF_GIVEN_TYPE.content);
    }

    @Test
    @AllureId("34575")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить постранично документы заданного типа с одним полем \"pageNum\"")
    @Description("Проверить, что получаем постранично документы заданного типа с одним полем \"pageNum\"")
    void getPageByPageDocumentsOfGivenTypeWithOnePageNumField() {
        ErknmData errorMessage = AddressesSteps.getPageByPageDocumentsOfGivenTypeWithOnePageNumField
                ("BUILDING", "NULL", "16", SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeReceivePageByPageDocumentsOfGivenTypeWithOnePageNumField(errorMessage, FOR_INPUT_STRING_NULL.content);
    }

    @Test
    @AllureId("34576")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить постранично документы заданного типа с одним полем \"pageSize\"")
    @Description("Проверить, что получаем постранично документы заданного типа с одним полем \"pageSize\"")
    void getPageByPageDocumentsOfGivenTypeWithOnePageSizeField() {
        ErknmData errorMessage = AddressesSteps.getPageByPageDocumentsOfGivenTypeWithOnePageSizeField
                ("BUILDING", "1", "NULL", SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeReceivePageByPageDocumentsOfGivenTypeWithOnePageSizeField(errorMessage, FOR_INPUT_STRING_NULL.content);
    }

    @Test
    @AllureId("34577")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить постранично документы заданного типа со всеми пустыми полями")
    @Description("Проверить, что получаем постранично документы заданного типа со всеми пустыми полями")
    void getPageByPageDocumentsOfGivenTypeWithAllFieldsEmpty() {
        ErknmData errorMessage = AddressesSteps.getPageByPageDocumentsOfGivenTypeWithAllFieldsEmpty
                ("NULL", "NULL", "NULL", SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeReceivePageByPageDocumentsOfGivenTypeWithAllFieldsEmpty(errorMessage, FOR_INPUT_STRING_NULL.content);
    }

    @Test
    @AllureId("34578")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить постранично документы заданного типа с двумя типами \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем постранично документы заданного типа с двумя типами \"anyDocumentTypeCode\"")
    void getPageByPageDocumentsOfGivenTypeWithTwoTypesAnyDocumentTypeCode() {
        Response errorMessage = AddressesSteps.getPageByPageDocumentsOfGivenTypeWithTwoTypesAnyDocumentTypeCode
                ("BUILDING", "BUILDING", "1", "16", SC_NOT_FOUND);
        verifyThatWeReceivePageByPageDocumentsOfGivenTypeWithTwoTypesAnyDocumentTypeCode(errorMessage);
    }

    @Test
    @AllureId("34579")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить постранично документы заданного типа из спецсимволов")
    @Description("Проверить, что получаем постранично документы заданного типа из спецсимволов")
    void getPageByPageDocumentsOfGivenTypeFromSpecialCharacters() {
        ErknmData errorMessage = AddressesSteps.getPageByPageDocumentsOfGivenTypeFromSpecialCharacters
                ("!", "1", "16", SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeReceivePageByPageDocumentsOfGivenTypeFromSpecialCharacters(errorMessage, PAGE_BY_PAGE_RETRIEVAL_OF_DOCUMENTS_OF_GIVEN_TYPE.content);
    }

    @Test
    @AllureId("34540")
    @Defect("https://itpm.mos.ru/browse/CDP-2758")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить постранично документы заданного типа с недостающими правами")
    @Description("Проверить, что получаем постранично документы заданного типа с недостающими правами")
    void getPageByPageDocumentsOfGivenTypeWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.getPageByPageDocumentsOfGivenTypeWithMissingRights
                ("BUILDING", "1", "16", SC_FORBIDDEN);
        AddressesSteps.verifyThatWeReceivePageByPageDocumentsOfGivenTypeWithMissingRights(errorMessage, PAGE_BY_PAGE_RETRIEVAL_OF_DOCUMENTS_OF_GIVEN_TYPE.content);

    }

    @Test
    @AllureId("34586")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить постранично документы заданного типа с методом post")
    @Description("Проверить, что получаем постранично документы заданного типа с методом post")
    void getPageByPageDocumentsOfGivenTypeWithThePostMethod() {
        ErknmData errorMessage = AddressesSteps.getPageByPageDocumentsOfGivenTypeWithThePostMethod
                ("BUILDING", "1", "16", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatWeReceivePageByPageDocumentsOfGivenTypeWithThePostMethod(errorMessage, REQUEST_METHOD_POST.content);
    }

    @Test
    @AllureId("34587")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"),
            @Tag("platform")})
    @DisplayName("Получить постранично документы заданного типа \"ADDRESS\"")
    @Description("Проверить, что получаем постранично документы заданного типа \"ADDRESS\"")
    void getPageByPageDocumentsOfGivenTypeAddress() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FETCH_ADDRESS_RESPONSES"));
        Response response = AddressesSteps.getPageByPageDocumentsOfGivenTypeAddress("ADDRESS", "1", "16", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем постранично документы заданного типа \"ADDRESS\"",
                expectedResponse, response, "id", getDocumentValue("ADDRESSES_CRUD_FETCH_ADDRESS_ID"));
    }

    @Test
    @AllureId("34588")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"),
            @Tag("platform")})
    @DisplayName("Получить постранично документы заданного типа \"LAND\"")
    @Description("Проверить, что получаем постранично документы заданного типа \"LAND\"")
    void getPageByPageDocumentsOfGivenTypeLand() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FETCH_LAND_RESPONSES"));
        Response response = AddressesSteps.getPageByPageDocumentsOfGivenTypeLand("LAND", "1", "16", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем постранично документы заданного типа \"LAND\"",
                expectedResponse, response, "id", getDocumentValue("ADDRESSES_CRUD_FETCH_LAND_ID"));
    }

    @Test
    @AllureId("34589")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск документов заданного типа по узлам JSON с одним полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем поиск документов заданного типа по узлам JSON с одним полем \"anyDocumentTypeCode\"")
    void searchForDocumentsOfGivenTypeByJsonNodesWithSingleAnyDocumentTypeCodeField() {
        ErknmData errorMessage = AddressesSteps.searchForDocumentsOfGivenTypeByJsonNodesWithSingleAnyDocumentTypeCodeField
                ("NULL", SC_NOT_FOUND);
        AddressesSteps.verifyThatWeAreGettingSearchForDocumentsOfGivenTypeByJsonNodesWithOneFieldAnyDocumentTypeCode(errorMessage, SEARCH_DOCUMENT_TYPE_IS_NOT_SUPPORTED_FOR_RECEIVED.content);
    }

    @Test
    @AllureId("34590")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск документов заданного типа по узлам JSON с одним полем \"queryNode\"")
    @Description("Проверить, что получаем поиск документов заданного типа по узлам JSON с одним полем \"queryNode\"")
    void searchForDocumentsOfGivenTypeByJsonNodesWithSingleQueryNode() {
        ErknmData errorMessage = AddressesSteps.searchForDocumentsOfGivenTypeByJsonNodesWithSingleQueryNode
                ("1", SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeAreGettingSearchForDocumentsOfGivenTypeByJsonNodesWithOneFieldQueryNode(errorMessage, SEARCH_FOR_DOCUMENTS_OF_GIVEN_TYPE_BY_NODES_ONE.content);
    }

    @Test
    @AllureId("34591")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск документов заданного типа по узлам JSON со всеми пустыми полями")
    @Description("Проверить, что получаем поиск документов заданного типа по узлам JSON со всеми пустыми полями")
    void searchForDocumentsOfGivenTypeByJsonNodesWithAllFieldsEmpty() {
        ErknmData errorMessage = AddressesSteps.searchForDocumentsOfGivenTypeByJsonNodesWithAllFieldsEmpty
                ("NULL", SC_NOT_FOUND);
        AddressesSteps.verifyThatWeAreGettingSearchForDocumentsOfGivenTypeByJsonNodesWithAllFieldsEmpty(errorMessage, SEARCH_DOCUMENT_TYPE_IS_NOT_SUPPORTED_FOR_RECEIVED.content);
    }

    @Test
    @AllureId("34592")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск документов заданного типа по узлам JSON с двумя типами \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем поиск документов заданного типа по узлам JSON с двумя типами \"anyDocumentTypeCode\"")
    void searchForDocumentsOfGivenTypeByJsonNodesWithTwoTypesAnyDocumentTypeCode() {
        ErknmData errorMessage = AddressesSteps.searchForDocumentsOfGivenTypeByJsonNodesWithTwoTypesAnyDocumentTypeCode
                ("BUILDING", "BUILDING", SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeAreGettingSearchForDocumentsOfGivenTypeByJsonNodesWithTwoTypesAnyDocumentTypeCode(errorMessage, SEARCH_FOR_DOCUMENTS_OF_GIVEN_TYPE_BY_NODES_BUILDING.content);
    }

    @Test
    @AllureId("34593")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск документов заданного типа по узлам JSON c неверным форматом тела запроса")
    @Description("Проверить, что получаем поиск документов заданного типа по узлам JSON c неверным форматом тела запроса")
    void searchForDocumentsOfGivenTypeByJsonNodesWithAnInvalidRequestBodyFormat() {
        ErknmData errorMessage = AddressesSteps.searchForDocumentsOfGivenTypeByJsonNodesWithAnInvalidRequestBodyFormat
                ("BUILDING", SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeAreGettingSearchForDocumentsOfGivenTypeByJsonNodesWithAnInvalidRequestBodyFormat(errorMessage, JSON_PARSE_ERROR_REQUEST_ADDRESS.content);
    }

    @Test
    @AllureId("34540")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документы заданного типа по массиву идентификаторов c неверным форматом тела запроса")
    @Description("Проверить, что получаем документы заданного типа по массиву идентификаторов c неверным форматом тела запроса")
    void getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithAnInvalidRequestBodyFormat() {
        ErknmData errorMessage = AddressesSteps.getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithAnInvalidRequestBodyFormat
                ("BUILDING", SC_BAD_REQUEST);
        AddressesSteps.checkThatWeReceiveDocumentsOfGivenTypeByAnArrayOfIdentifiersWithAnInvalidRequestBodyFormat(errorMessage, JSON_PARSE_ERROR_REQUEST.content);
    }

    @Test
    @AllureId("34594")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск документов заданного типа по узлам JSON из спецсимволов")
    @Description("Проверить, что получаем поиск документов заданного типа по узлам JSON из спецсимволов")
    void searchForDocumentsOfGivenTypeByJsonNodesFromSpecialCharacters() {
        ErknmData errorMessage = AddressesSteps.searchForDocumentsOfGivenTypeByJsonNodesFromSpecialCharacters
                ("!", SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeAreGettingSearchForDocumentsOfGivenTypeByJsonNodesFromSpecialCharacters(errorMessage, SEARCH_DOCUMENT_TYPE_IS_NOT_SUPPORTED_FOR_RECEIVED_ERRONEOUS_REQUEST.content);
    }


    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2760")
    @AllureId("34617")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Поиск документов заданного типа по узлам JSON с недостающими правами")
    @Description("Проверить, что получаем поиск документов заданного типа по узлам JSON с недостающими правами")
    void searchForDocumentsOfGivenTypeByJsonNodesWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.searchForDocumentsOfGivenTypeByJsonNodesWithMissingRights
                ("BUILDING", SC_FORBIDDEN);
        AddressesSteps.verifyThatWeAreGettingSearchForDocumentsOfGivenTypeByJsonNodesWithMissingRights(errorMessage, SEARCH_DOCUMENT_TYPE_IS_NOT_SUPPORTED_FOR_RECEIVED_ERRONEOUS_REQUEST.content);
    }

    @Test
    @AllureId("34618")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск документов заданного типа по узлам JSON с методом get")
    @Description("Проверить, что получаем поиск документов заданного типа по узлам JSON с методом get")
    void searchForDocumentsOfGivenTypeByJsonNodesWithTheGetMethod() {
        ErknmData errorMessage = AddressesSteps.searchForDocumentsOfGivenTypeByJsonNodesWithTheGetMethod
                ("BUILDING", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatWeAreGettingSearchForDocumentsOfGivenTypeByJsonNodesWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34619")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"),
            @Tag("platform")})
    @DisplayName("Поиск документов заданного типа \"LAND\" по узлам JSON")
    @Description("Проверить, что получаем поиск документов заданного типа \"LAND\" по узлам JSON")
    void searchForDocumentsOfTheSpecifiedTypeLandByJsonNodes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_LAND_RESPONSE"));
        Response response = AddressesSteps.searchForDocumentsOfTheSpecifiedTypeLandByJsonNodes
                ("LAND", SC_OK);
        checkJsonEquality("Проверить, что получаем поиск документов заданного типа \"LAND\" по узлам JSON",
                expectedResponse, response);
    }

    @Test
    @AllureId("34620")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"),
            @Tag("platform")})
    @DisplayName("Поиск документов заданного типа \"ADDRESS\" по узлам JSON")
    @Description("Проверить, что получаем поиск документов заданного типа \"ADDRESS\" по узлам JSON")
    void searchForDocumentsOfTheSpecifiedTypeAddressByJsonNodes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_ADDRESS_RESPONSE"));
        Response response = AddressesSteps.searchForDocumentsOfTheSpecifiedTypeAddressByJsonNodes
                ("ADDRESS", SC_OK);
        checkJsonEquality("Проверить, что получаем поиск документов заданного типа \"ADDRESS\" по узлам JSON",
                expectedResponse, response);
    }

    @Test
    @AllureId("34621")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск идентификаторов документов заданного типа по узлам JSON с одним полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем поиск идентификаторов документов заданного типа по узлам JSON с одним полем \"anyDocumentTypeCode\"")
    void searchForDocumentIdsOfGivenTypeByJsonNodesWithSingleAnyDocumentTypeCodeField() {
        ErknmData errorMessage = AddressesSteps.searchForDocumentIdsOfGivenTypeByJsonNodesWithSingleAnyDocumentTypeCodeField
                ("NULL", SC_NOT_FOUND);
        AddressesSteps.verifyThatWeAreGettingSearchForDocumentIdsOfGivenTypeAcrossJsonNodesWithSingleAnyDocumentTypeCodeField(errorMessage, SEARCH_DOCUMENT_TYPE_IS_NOT_JSON.content);
    }

    @Test
    @AllureId("34622")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск идентификаторов документов заданного типа по узлам JSON с одним полем \"queryNode\"")
    @Description("Проверить, что получаем поиск идентификаторов документов заданного типа по узлам JSON с одним полем \"queryNode\"")
    void searchForDocumentIdsOfGivenTypeByJsonNodesWithSingleQueryNodeField() {
        ErknmData errorMessage = AddressesSteps.searchForDocumentIdsOfGivenTypeByJsonNodesWithSingleQueryNodeField
                ("1", SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeAreGettingSearchForDocumentIdsOfGivenTypeAcrossJsonNodesWithSingleQueryNodeField(errorMessage, SEARCH_DOCUMENT_TYPE_IS_NOT_JSON_DOCUMENT_INVALID_DOCUMENT.content);
    }

    @Test
    @AllureId("34635")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск идентификаторов документов заданного типа по узлам JSON со всеми пустыми полями")
    @Description("Проверить, что получаем поиск идентификаторов документов заданного типа по узлам JSON со всеми пустыми полями")
    void searchForDocumentIdsOfGivenTypeByJsonNodesWithAllFieldsEmpty() {
        ErknmData errorMessage = AddressesSteps.searchForDocumentIdsOfGivenTypeByJsonNodesWithAllFieldsEmpty
                ("NULL", SC_NOT_FOUND);
        AddressesSteps.verifyThatWeAreGettingSearchForDocumentIdsOfGivenTypeAcrossJsonNodesWithAllFieldsEmpty(errorMessage, SEARCH_DOCUMENT_TYPE_IS_NOT_JSON.content);
    }

    @Test
    @AllureId("34636")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск идентификаторов документов заданного типа по узлам JSON с двумя типами \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем поиск идентификаторов документов заданного типа по узлам JSON с двумя типами \"anyDocumentTypeCode\"")
    void searchForDocumentIdsOfGivenTypeByJsonNodesWithTwoTypesAnyDocumentTypeCode() {
        ErknmData errorMessage = AddressesSteps.searchForDocumentIdsOfGivenTypeByJsonNodesWithTwoTypesAnyDocumentTypeCode
                ("LAND", "LAND", SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeAreGettingSearchForDocumentIdsOfGivenTypeAcrossJsonNodesWithTwoTypesAnyDocumentTypeCode(errorMessage, SEARCH_FOR_DOCUMENT_IDENTIFIERS_OF_GIVEN_TYPE_LAND.content);
    }

    @Test
    @AllureId("34637")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск идентификаторов документов заданного типа по узлам JSON c неверным форматом тела запроса")
    @Description("Проверить, что получаем поиск идентификаторов документов заданного типа по узлам JSON c неверным форматом тела запроса")
    void searchForDocumentIdsOfGivenTypeByJsonNodesWithAnInvalidRequestBodyFormat() {
        ErknmData errorMessage = AddressesSteps.searchForDocumentIdsOfGivenTypeByJsonNodesWithAnInvalidRequestBodyFormat
                ("LAND", SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeAreGettingSearchForDocumentsOfGivenTypeByJsonNodesWithAnIncorrectRequestBodyFormat(errorMessage, JSON_PARSE_ERROR_REQUEST_ADDRESS.content);
    }

    @Test
    @AllureId("34638")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск идентификаторов документов заданного типа по узлам JSON из спецсимволов")
    @Description("Проверить, что получаем поиск идентификаторов документов заданного типа по узлам JSON из спецсимволов")
    void searchForDocumentIdsOfGivenTypeByJsonNodesFromSpecialCharacters() {
        ErknmData errorMessage = AddressesSteps.searchForDocumentIdsOfGivenTypeByJsonNodesFromSpecialCharacters
                ("!", SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeAreGettingSearchForDocumentIdsOfGivenTypeAcrossJsonNodesFromSpecialCharacters(errorMessage, SEARCH_FOR_DOCUMENT_IDENTIFIERS_DOCUMENT_INVALID_DOCUMENT.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2762")
    @AllureId("34639")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Поиск идентификаторов документов заданного типа по узлам JSON с недостающими правами")
    @Description("Проверить, что получаем поиск идентификаторов документов заданного типа по узлам JSON с недостающими правами")
    void searchForDocumentIdsOfGivenTypeByJsonNodesWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.searchForDocumentIdsOfGivenTypeByJsonNodesWithMissingRights
                ("LAND", SC_FORBIDDEN);
        AddressesSteps.verifyThatWeAreGettingSearchForDocumentIdsOfGivenTypeAcrossJsonNodeWithMissingRights(errorMessage, SEARCH_FOR_DOCUMENT_IDENTIFIERS_DOCUMENT_INVALID_DOCUMENT.content);
    }

    @Test
    @AllureId("34640")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Поиск идентификаторов документов заданного типа по узлам JSON с методом get")
    @Description("Проверить, что получаем поиск идентификаторов документов заданного типа по узлам JSON с методом get")
    void searchForDocumentIdsOfGivenTypeByJsonNodesWithTheGetMethod() {
        ErknmData errorMessage = AddressesSteps.searchForDocumentIdsOfGivenTypeByJsonNodesWithTheGetMethod
                ("LAND", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatWeAreGettingSearchForDocumentIdsOfGivenTypeAcrossJsonNodeWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34641")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"),
            @Tag("platform")})
    @DisplayName("Поиск идентификаторов документов заданного типа \"LAND\" по узлам JSON")
    @Description("Проверить, что получаем поиск идентификаторов документов заданного типа \"LAND\" по узлам JSON")
    void searchForDocumentIdentifiersOfTheSpecifiedTypeLandByJsonNodes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_LAND_IDS_RESPONSE"));
        Response response = AddressesSteps.searchForDocumentIdentifiersOfTheSpecifiedTypeLandByJsonNodes("LAND", SC_OK);
        checkJsonEquality("Проверить, что получаем поиск идентификаторов документов заданного типа \"LAND\" по узлам JSON",
                expectedResponse, response);
    }

    @Test
    @AllureId("34642")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("positive"),
            @Tag("platform")})
    @DisplayName("Поиск идентификаторов документов заданного типа \"ADDRESS\" по узлам JSON")
    @Description("Проверить, что получаем поиск идентификаторов документов заданного типа \"ADDRESS\" по узлам JSON")
    void searchForDocumentIdentifiersOfTheSpecifiedTypeAddressByJsonNodes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_ADDRESS_IDS_RESPONSE"));
        Response response = AddressesSteps.searchForDocumentIdentifiersOfTheSpecifiedTypeAddressByJsonNodes("ADDRESS", SC_OK);
        checkJsonEquality("Проверить, что получаем поиск идентификаторов документов заданного типа \"ADDRESS\" по узлам JSON",
                expectedResponse, response);
    }

    @Test
    @AllureId("34643")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить описание типа документа с одним полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем описание типа документа с одним полем \"anyDocumentTypeCode\"")
    void getDocumentTypeDescriptionWithSingleFieldAnyDocumentTypeCode() {
        ErknmData errorMessage = AddressesSteps.getDocumentTypeDescriptionWithSingleFieldAnyDocumentTypeCode
                ("NULL", SC_NOT_FOUND);
        AddressesSteps.verifyThatWeReceiveDocumentTypeDescriptionWithOneFieldAnyDocumentTypeCode(errorMessage, GETTING_DOCUMENT_TYPE_DESCRIPTION_RESOURCE_NOT_FOUND.content);
    }

    @Test
    @AllureId("34644")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить описание типа документа с двумя типами \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем описание типа документа с двумя типами \"anyDocumentTypeCode\"")
    void getDocumentTypeDescriptionWithTwoTypesAnyDocumentTypeCode() {
        ErknmData errorMessage = AddressesSteps.getDocumentTypeDescriptionWithTwoTypesAnyDocumentTypeCode
                ("LAND", "LAND", SC_BAD_REQUEST);
        AddressesSteps.verifyThatWeReceiveDocumentTypeDescriptionWithTwoTypesAnyDocumentTypeCode(errorMessage, GETTING_DOCUMENT_TYPE_DESCRIPTION_INVALID_LAND.content);
    }

    @Test
    @AllureId("34427")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа через JSON Put (частичное) в addresses с одним пустым полем \"id\"")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Put (частичное) в addresses с одним пустым полем \"id\"")
    void updateDocumentDataOfTheGivenTypeViaJsonPutPartialInAddressesWithOneEmptyFieldId() {
        ErknmData errorMessage = AddressesSteps.updateDocumentDataOfTheGivenTypeViaJsonPutPartialInAddressesWithOneEmptyFieldId
                ("ADDRESS", "NULL", SC_NOT_FOUND);
        AddressesSteps.verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPutPartialInAddressesWithOneEmptyFieldId(errorMessage, UPDATEDOCUMENT_DATA_RESOURCE_ADDRESS_NOT_FOUND.content);
    }

    @Test
    @AllureId("34729")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа land с одним пустым полем \"id\"")
    @Description("Проверить, что обновляются данные документа land с одним пустым полем \"id\"")
    void updateLandDocumentDataWithOneEmptyIdField() {
        Response errorMessage = AddressesSteps.updateLandDocumentDataWithOneEmptyIdField
                ("", SC_NOT_FOUND);
        verifyThatTheLandDocumentDataIsUpdatedWithOneEmptyIdField(errorMessage);
    }

    @Test
    @AllureId("34745")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ land с одним пустым полем \"id\"")
    @Description("Проверить, что получаем документ land с одним пустым полем \"id\"")
    void getLandDocumentWithOneEmptyIdField() {
        Response errorMessage = AddressesSteps.getLandDocumentWithOneEmptyIdField
                ("", SC_NOT_FOUND);
        verifyThatWeReceiveLandDocumentWithOneEmptyIdField(errorMessage);
    }

    @Test
    @AllureId("34730")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа land с одним пустым полем \"jsonPatch\"")
    @Description("Проверить, что обновляются данные документа land с одним пустым полем \"jsonPatch\"")
    void updateLandDocumentDataWithOneEmptyJsonPatchField() {
        ErknmData errorMessage = AddressesSteps.updateLandDocumentDataWithOneEmptyJsonPatchField
                ("765bef38-49af-4d19-8dc8-4af2ffb69d9e", SC_BAD_REQUEST);
        AddressesSteps.verifyThatTheLandDocumentDataIsUpdatedWithOneEmptyJsonPatchField(errorMessage, JSON_PARSE_ERROR.content);
    }

    @Test
    @AllureId("34746")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Импорт записей из конкретного файла c одним пустым полем \"number\"")
    @Description("Проверить, что приходит импорт записей из конкретного файла c одним пустым полем \"number\"")
    void importRecordsFromSpecificFileWithOneNumberField() {
        Response errorMessage = AddressesSteps.importRecordsFromSpecificFileWithOneNumberField
                ("ADDRESS", "", SC_NOT_FOUND);
        checkThatTheImportOfRecordsComesFromSpecificFileWithOneNumberField(errorMessage);
    }

    @Test
    @AllureId("34698")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа land со всеми пустыми полями")
    @Description("Проверить, что обновляются данные документа land со всеми пустыми полями")
    void updateLandDocumentDataWithAllFieldsEmpty() {
        Response errorMessage = AddressesSteps.updateLandDocumentDataWithAllFieldsEmpty
                ("", SC_NOT_FOUND);
        verifyThatWeReceiveLogEntriesForDocumentsAndVirtualEntitiesWithAllFieldsEmpty(errorMessage);
    }

    @Test
    @AllureId("34747")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Создать документ land с одним пустым полем \"document\"")
    @Description("Проверить, что создаётся документ land с одним пустым полем \"document\"")
    void createLandDocumentWithOneEmptyDocumentField() {
        ErknmData errorMessage = AddressesSteps.createLandDocumentWithOneEmptyDocumentField(SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatLandDocumentIsCreatedWithOneEmptyDocumentField(errorMessage, TYPE_LAND_NOTES_NULL.content);
    }

    @Test
    @AllureId("34772")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа land c двумя \"id\"")
    @Description("Проверить, что обновляются данные документа land c двумя \"id\"")
    void updateLandDocumentDataWithTwoId() {
        ErknmData errorMessage = AddressesSteps.updateLandDocumentDataWithTwoId
                ("765bef38-49af-4d19-8dc8-4af2ffb69d9e", "765bef38-49af-4d19-8dc8-4af2ffb69d9e", SC_BAD_REQUEST);
        AddressesSteps.verifyThatTheLandDocumentDataIsUpdatedWithTwoId(errorMessage, JSON_PARSE_ERROR_ADDRESS_LAND.content);
    }

    @Test
    @AllureId("34748")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ land c двумя \"id\"")
    @Description("Проверить, что получаем документ land c двумя \"id\"")
    void getLandDocumentWithTwoId() {
        Response errorMessage = AddressesSteps.getLandDocumentWithTwoId
                (getDocumentValue("ADDRESSES_LAND_ID"), getDocumentValue("ADDRESSES_LAND_ID"), SC_NOT_FOUND);
        verifyThatWeReceiveLandDocumentWithTwoId(errorMessage);
    }

    @Test
    @AllureId("34731")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа land из спецсимволов")
    @Description("Проверить, что обновляются данные документа land из спецсимволов")
    void updateLandDocumentDataFromSpecialCharacters() {
        ErknmData errorMessage = AddressesSteps.updateLandDocumentDataFromSpecialCharacters
                ("!", SC_BAD_REQUEST);
        AddressesSteps.verifyThatTheLandDocumentDataIsUpdatedFromSpecialCharacters(errorMessage, JSON_PARSE_ERROR_ADDRESS_LAND.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2778")
    @AllureId("34749")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Импорт записей из конкретного файла со всеми пустыми полями")
    @Description("Проверить, что приходит импорт записей из конкретного файла со всеми пустыми полями")
    void importRecordsFromSpecificFileWithAllFieldsEmpty() {
        Response errorMessage = AddressesSteps.importRecordsFromSpecificFileWithAllFieldsEmpty
                ("", "", SC_NOT_FOUND);
        checkThatTheImportOfRecordsComesFromSpecificFileWithAllFieldsEmpty(errorMessage);
    }

    @Test
    @AllureId("34699")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Создать документ land c неверным форматом тела запроса")
    @Description("Проверить, что создаётся документ land c неверным форматом тела запроса")
    void createLandDocumentWithAnInvalidRequestBodyFormat() {
        ErknmData errorMessage = AddressesSteps.createLandDocumentWithAnInvalidRequestBodyFormat(SC_BAD_REQUEST);
        AddressesSteps.verifyThatLandDocumentIsCreatedWithAnInvalidRequestBodyFormat(errorMessage, JSON_PARSE_ERROR_LAND_ADDRESS.content);
    }

    @Test
    @AllureId("34773")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ land из спецсимволов")
    @Description("Проверить, что получаем документ land из спецсимволов")
    void getLandDocumentFromSpecialCharacters() {
        ErknmData errorMessage = AddressesSteps.getLandDocumentFromSpecialCharacters
                ("!", SC_NOT_FOUND);
        AddressesSteps.verifyThatWeReceiveLandDocumentFromSpecialCharacters(errorMessage, GETTING_DOCUMENT_RESOURCE_NOT_FOUND_ADDRESS.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2771")
    @AllureId("34732")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Импорт записей из конкретного файла с двумя файлами \"fileName\"")
    @Description("Проверить, что приходит импорт записей из конкретного файла с двумя файлами \"fileName\"")
    void importRecordsFromSpecificFileWithTwoFilesFileName() {
        ErknmData errorMessage = AddressesSteps.importRecordsFromSpecificFileWithTwoFilesFileName
                ("ADDRESS", "ADDRESS", "1", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.checkThatTheImportOfRecordsComesFromSpecificFileWithTwoFilesFileName(errorMessage, IMPORTING_RECORDS_FROM_SPECIFIC_FILE.content);
    }

    @Test
    @AllureId("34700")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Импорт записей из конкретного файла из спецсимволов")
    @Description("Проверить, что приходит импорт записей из конкретного файла из спецсимволов")
    void importRecordsFromSpecificFileFromSpecialCharacters() {
        ErknmData errorMessage = AddressesSteps.importRecordsFromSpecificFileFromSpecialCharacters
                ("!", "1", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.checkThatTheImportOfRecordsComesFromSpecificFileFromSpecialCharacters(errorMessage, IMPORTING_RECORDS_FROM_SPECIFIC_FILE.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2768")
    @AllureId("34701")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Создать документ land из спецсимволов")
    @Description("Проверить, что создаётся документ land из спецсимволов")
    void createLandDocumentFromSpecialCharacters() {
        ErknmData errorMessage = AddressesSteps.createLandDocumentFromSpecialCharacters(SC_BAD_REQUEST);
        AddressesSteps.verifyThatLandDocumentIsCreatedFromSpecialCharacters(errorMessage, JSON_PARSE_ERROR_LAND_CHARACTERS_ADDRESS.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2789")
    @AllureId("34774")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Обновить данные документа land с недостающими правами")
    @Description("Проверить, что обновляются данные документа land с недостающими правами")
    void updateLandDocumentDataWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.updateLandDocumentDataWithMissingRights
                ("765bef38-49af-4d19-8dc8-4af2ffb69d9e", SC_FORBIDDEN);
        AddressesSteps.verifyThatTheLandDocumentDataIsUpdatedWithMissingRights(errorMessage, JSON_PARSE_ERROR.content);
    }

    @Test
    @AllureId("34750")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ land с недостающими правами")
    @Description("Проверить, что получаем документ land с недостающими правами")
    void getLandDocumentWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.getLandDocumentWithMissingRights
                (getDocumentValue("ADDRESSES_LAND_ID"), SC_FORBIDDEN);
        AddressesSteps.verifyThatWeReceiveLandDocumentWithMissingRights(errorMessage, GETTING_DOCUMENT_RESOURCE_NOT_FOUND_ADDRESS.content);
    }

    @Test
    @AllureId("34733")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа land с методом get")
    @Description("Проверить, что обновляются данные документа land с методом get")
    void updateLandDocumentDataWithTheGetMethod() {
        ErknmData errorMessage = AddressesSteps.updateLandDocumentDataWithTheGetMethod
                ("1b55d6d2-dadb-468a-bb21-3b4791e660be", SC_NOT_FOUND);
        AddressesSteps.verifyThatTheLandDocumentDataIsUpdatedWithTheGetMethod(errorMessage, TYPE_LAND_ADDRESS.content);
    }

    @Test
    @AllureId("34701")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Импорт записей из конкретного файла с недостающими правами")
    @Description("Проверить, что приходит импорт записей из конкретного файла с недостающими правами")
    void importRecordsFromSpecificFileWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.importRecordsFromSpecificFileWithMissingRights
                ("ADDRESS", "1", SC_FORBIDDEN);
        AddressesSteps.checkThatTheImportOfRecordsComesFromSpecificFileWithMissingRights(errorMessage, IMPORTING_RECORDS_FROM_SPECIFIC_FILE.content);
    }

    @Test
    @AllureId("34702")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Создать документ land с недостающими правами")
    @Description("Проверить, что создаётся документ land с недостающими правами")
    void createLandDocumentWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.createLandDocumentWithMissingRights(SC_FORBIDDEN);
        AddressesSteps.verifyThatLandDocumentIsCreatedWithMissingRights(errorMessage, JSON_PARSE_ERROR_LAND_CHARACTERS_ADDRESS.content);
    }

    @Test
    @AllureId("34775")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Получить документ land с методом post")
    @Description("Проверить, что получаем документ land с методом post")
    void getLandDocumentWithThePostMethod() {
        ErknmData errorMessage = AddressesSteps.getLandDocumentWithThePostMethod
                (getDocumentValue("ADDRESSES_LAND_ID"), SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatWeReceiveLandDocumentWithThePostMethod(errorMessage, REQUEST_METHOD_POST.content);
    }

    @Test
    @AllureId("34734")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Импорт записей из конкретного файла с методом get")
    @Description("Проверить, что приходит импорт записей из конкретного файла с методом get")
    void importRecordsFromSpecificFileWithTheGetMethod() {
        ErknmData errorMessage = AddressesSteps.importRecordsFromSpecificFileWithTheGetMethod
                ("ADDRESS", "1", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.checkThatTheImportOfRecordsComesFromSpecificFileWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34703")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Создать документ land с методом get")
    @Description("Проверить, что создаётся документ land с методом get")
    void createLandDocumentWithTheGetMethod() {
        ErknmData errorMessage = AddressesSteps.createLandDocumentWithTheGetMethod(SC_NOT_FOUND);
        AddressesSteps.verifyThatLandDocumentIsCreatedWithTheGetMethod(errorMessage, ERROR_CREATE_TYPE_LAND.content);
    }

    @Test
    @AllureId("34776")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Удалить документ land с одним пустым полем \"id\"")
    @Description("Проверить, что удаляем документ land с одним пустым полем \"id\"")
    void deleteLandDocumentWithOneEmptyIdField() {
        Response errorMessage = AddressesSteps.deleteLandDocumentWithOneEmptyIdField
                ("", SC_NOT_FOUND);
        makeSureWeDeleteTheLandDocumentWithOneEmptyIdField(errorMessage);
    }

    @Test
    @AllureId("34735")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Импорт всех записей c одним пустым полем \"fileName\"")
    @Description("Проверить, что приходят все записи c одним пустым полем \"fileName\"")
    void importAllRecordsWithOneEmptyFileNameField() {
        ErknmData errorMessage = AddressesSteps.importAllRecordsWithOneEmptyFileNameField
                ("", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.checkThatAllRecordsAreReceivedWithOneEmptyFileNameField(errorMessage, IMPORTING_ALL_RECORDS.content);
    }

    @Test
    @AllureId("34704")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Информация о выполнении процесса с одним пустым полем \"processId\"")
    @Description("Проверить, что получаем информацию о выполнении процесса с одним пустым полем \"processId\"")
    void processExecutionInformationWithOneEmptyProcessIdField() {
        Response errorMessage = AddressesSteps.processExecutionInformationWithOneEmptyProcessIdField("", SC_NOT_FOUND);
        verifyThatWeReceiveInformationAboutTheExecutionOfProcessWithOneEmptyProcessIdField(errorMessage);
    }

    @Test
    @AllureId("34777")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Удалить документ land c двумя \"id\"")
    @Description("Проверить, что удаляем документ land c двумя \"id\"")
    void deleteLandDocumentWithTwoId() {
        Response errorMessage = AddressesSteps.deleteLandDocumentWithTwoId
                (getDocumentValue("ADDRESSES_LAND_ID"), getDocumentValue("ADDRESSES_LAND_ID"), SC_NOT_FOUND);
        makeSureWeDeleteTheLandDocumentWithTwoId(errorMessage);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2772")
    @AllureId("34736")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Импорт всех записей с двумя файлами \"fileName\"")
    @Description("Проверить, что приходят все записи с двумя файлами \"fileName\"")
    void importAllRecordsWithTwoFilesFileName() {
        ErknmData errorMessage = AddressesSteps.importAllRecordsWithTwoFilesFileName
                ("1", "1", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.checkThatAllRecordsAreReceivedWithTwoFilesFileName(errorMessage, IMPORTING_ALL_RECORDS.content);
    }

    @Test
    @AllureId("34705")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Информация о выполнении процесса c двумя \"processId\"")
    @Description("Проверить, что получаем информацию о выполнении процесса c двумя \"processId\"")
    void processExecutionInformationWithTwoProcessId() {
        ErknmData errorMessage = AddressesSteps.processExecutionInformationWithTwoProcessId("1", "1", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatWeReceiveInformationAboutTheExecutionOfProcessWithTwoProcessId(errorMessage, PROCESS_NOT_FOUND.content);
    }

    @Test
    @AllureId("34778")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Импорт всех записей из спецсимволов")
    @Description("Проверить, что приходят все записи из спецсимволов")
    void importAllRecordsFromSpecialCharacters() {
        ErknmData errorMessage = AddressesSteps.importAllRecordsFromSpecialCharacters
                ("!", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.checkThatAllRecordsAreReceivedFromSpecialCharacters(errorMessage, IMPORTING_ALL_RECORDS.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2769")
    @AllureId("34706")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Информация о выполнении процесса из спецсимволов")
    @Description("Проверить, что получаем информацию о выполнении процесса из спецсимволов")
    void processExecutionInformationFromSpecialCharacters() {
        ErknmData errorMessage = AddressesSteps.processExecutionInformationFromSpecialCharacters("!", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatWeReceiveInformationAboutTheExecutionOfProcessFromSpecialCharacters(errorMessage, PROCESS_NOT_FOUND_LAND.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2790")
    @AllureId("34779")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Удалить документ land из спецсимволов")
    @Description("Проверить, что удаляем документ land из спецсимволов")
    void deleteLandDocumentFromSpecialCharacters() {
        ErknmData errorMessage = AddressesSteps.deleteLandDocumentFromSpecialCharacters
                ("!", SC_NOT_FOUND);
        AddressesSteps.makeSureWeDeleteTheLandDocumentFromSpecialCharacters(errorMessage, DELETE_DOCUMENT_LAND.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2773")
    @AllureId("34737")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Удалить документ land с недостающими правами")
    @Description("Проверить, что удаляем документ land с недостающими правами")
    void deleteLandDocumentWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.deleteLandDocumentWithMissingRights
                (getDocumentValue("ADDRESSES_LAND_ID"), SC_FORBIDDEN);
        AddressesSteps.makeSureWeDeleteTheLandDocumentWithMissingRights(errorMessage, DELETE_DOCUMENT_LAND.content);
    }

    @Test
    @AllureId("34738")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Импорт всех записей с недостающими правами")
    @Description("Проверить, что приходят все записи с недостающими правами")
    void importAllRecordsWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.importAllRecordsWithMissingRights
                ("!", SC_FORBIDDEN);
        AddressesSteps.checkThatAllRecordsAreReceivedWithMissingRights(errorMessage, IMPORTING_ALL_RECORDS.content);
    }

    @Test
    @AllureId("34707")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Информация о выполнении процесса c недостающими правами")
    @Description("Проверить, что получаем информацию о выполнении процесса c недостающими правами")
    void processExecutionInformationWithMissingRights() {
        ErknmData errorMessage = AddressesSteps.processExecutionInformationWithMissingRights("1", SC_FORBIDDEN);
        AddressesSteps.verifyThatWeReceiveInformationAboutTheExecutionOfProcessWithMissingRights(errorMessage, PROCESS_NOT_FOUND_LAND.content);
    }

    @Test
    @AllureId("34738")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Удалить документ land с методом post")
    @Description("Проверить, что удаляем документ land с методом post")
    void deleteLandDocumentWithThePostMethod() {
        ErknmData errorMessage = AddressesSteps.deleteLandDocumentWithThePostMethod
                (getDocumentValue("ADDRESSES_LAND_ID"), SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.makeSureWeDeleteTheLandDocumentWithThePostMethod(errorMessage, REQUEST_METHOD_POST.content);
    }

    @Test
    @AllureId("34707")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Импорт всех записей с методом get")
    @Description("Проверить, что приходят все записи с методом get")
    void importAllRecordsWithTheGetMethod() {
        ErknmData errorMessage = AddressesSteps.importAllRecordsWithTheGetMethod
                ("1", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.checkThatAllRecordsAreReceivedWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34780")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("addresses"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ehd"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Информация о выполнении процесса с методом post")
    @Description("Проверить, что получаем информацию о выполнении процесса с методом post")
    void processExecutionInformationWithThePostMethod() {
        ErknmData errorMessage = AddressesSteps.processExecutionInformationWithThePostMethod("1", SC_INTERNAL_SERVER_ERROR);
        AddressesSteps.verifyThatWeReceiveInformationAboutTheExecutionOfProcessWithThePostMethod(errorMessage, REQUEST_METHOD_POST.content);
    }
}



