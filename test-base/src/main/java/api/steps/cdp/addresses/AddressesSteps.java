package api.steps.cdp.addresses;

import io.qameta.allure.Param;
import io.qameta.allure.internal.shadowed.jackson.databind.JsonNode;
import io.qameta.allure.internal.shadowed.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import models.cdp.access.RolesList;
import models.cdp.addresses.AddressRoot;
import models.cdp.addresses.AddressesBuildingRoot;
import models.cdp.addresses.AddressesLandRoot;
import models.cdp.addresses.AddressesModel;
import models.cdp.addresses.addressesUpdate.AddressesAtribut;
import models.cdp.addresses.doc.CreateAddressDocument;
import models.cdp.erknm.ErknmData;
import models.cdp.unom.UnomDoc;
import org.assertj.core.api.Assertions;

import java.util.Collections;
import java.util.List;

import static authorization.spec.AuthSpec.givenAuthUser;
import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.AddressesEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.FileUtils.readStringFromFile;
import static utils.JsonUtils.jsonStringToListObjects;

public class AddressesSteps {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static AddressesModel getDocument(String id, int httpStatusCode) {
        return step("Получить документ", () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_ENDPOINT.getUrl() + "/address/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AddressesModel.class);
        });
    }

    public static AddressesModel createDocument(CreateAddressDocument regRequestDataDocuments, int httpStatusCode) {
        return step("Создать документ", () -> {
            Response response = givenServiceUser()
                    .body(regRequestDataDocuments)
                    .post(ADDRESSES_ENDPOINT.getUrl() + "/address/create")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AddressesModel.class);
        });
    }

    public static Response getAllDocumentType(int expectedHttpStatusCode) {
        return step("Получить все типы описания документов", () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_ENDPOINT.getUrl() + "documentTypes/all")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static UnomDoc[] getAddressesDocument(String numberBti, int httpStatusCode) {
        return step(format("Получить информацию о документе по номеру БТИ '%s'", numberBti), () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_ENDPOINT.getUrl() + "/address/findByUnom/{numberBti}", numberBti)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(UnomDoc[].class);
        });
    }

    public static String getADocumentRecordByUnomNumber(String unom, int httpStatusCode) {
        final String[] responseBody = {"[]"};
        step("Получить информацию о документе по невалидному номеру БТИ", () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_ENDPOINT + "/address/findByUnom/" + unom)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            responseBody[0] = response.getBody().asString();
        });
        return responseBody[0];
    }

    public static void checkWhatsComingId(AddressesModel responseMessage, String expectedResponseMessage) {
        step("Проверить, что в ответе приходит id документа " + expectedResponseMessage, () -> {
            String actualResponseMessage = responseMessage.getId();
            assertThat(actualResponseMessage)
                    .contains(expectedResponseMessage)
                    .as("Ожидаемый id документа - %s, фактический - %s", expectedResponseMessage, actualResponseMessage);
        });
    }

    public static void getAnEmptyArray(UnomDoc[] document) {
        step("Получить пустой массив", () -> {
            assertThat(document).isEqualTo(new UnomDoc[0]);
        });
    }

    public static void checkUnom(
            @Param(mode = HIDDEN) UnomDoc[] actualAddressesModel,
            @Param(mode = HIDDEN) String expectedAddressesModel) {
        step("Проверить, что тело ответа содержит ожидаемый код unom " + expectedAddressesModel, () -> {
            String actualUnomCodeValue = actualAddressesModel[0].address().unom();
            assertThat(actualUnomCodeValue)
                    .as("Ожидаемый unom - %s, фактический unom - %s", expectedAddressesModel, actualUnomCodeValue)
                    .isEqualTo(expectedAddressesModel);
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

    public static void checkingResponseAllTypeDocument(String expectedResponseDocumentsModel, Response response) {
        step("Проверить, что тело ответа содержит ожидаемые типы всех документов " + expectedResponseDocumentsModel, () -> {
            JsonNode actualJsonDocuments = mapper.readTree(response.asString());
            JsonNode expectedJsonDocumentsModel = mapper.readTree(expectedResponseDocumentsModel);
            assertThat(actualJsonDocuments)
                    .as("Ожидаемый ответ - %s, фактический ответ - %s", expectedJsonDocumentsModel, actualJsonDocuments)
                    .isEqualTo(expectedJsonDocumentsModel);
        });
    }

    public static Response importingAddressDocumentsFromAResource(int expectedHttpStatusCode) {
        return step("Импорт документов адресов из ресурса", () -> {
            Response response = givenServiceUser()
                    .post(ADDRESSES_IMPORTER_ADDRESS.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static void checkThatTheImportOfAddressDocumentsFromTheResourceIsInProgress(String response) {
        step("Проверить, что происходит импорт документов адресов из ресурса", () -> {
            assertThat(response)
                    .as("В ответе должно приходить большие латинские буквы из пяти штук, получено: " + response)
                    .matches("^[A-Z]{5}$");
        });
    }

    public static Response updateDocumentData(String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа \"1262964122\"", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_UPDATE_ID_REQUEST"));
            String url = String.format("%s/%s?reindex=false&skipUnchanged=false", ADDRESSES_UPDATE_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataAgain(String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа \"1262964122\" повторно", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_UPDATE_ID_REQUEST_BY_DEFAULT"));
            String url = String.format("%s/%s?reindex=false&skipUnchanged=false", ADDRESSES_UPDATE_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataViaBuilding(String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа через building", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(ADDRESSES_BUILDING_ID.getUrl() + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response refreshDocumentDataViaBuildingAgain(String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа через building повторно", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_ID_REQUEST_YEAR"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(ADDRESSES_BUILDING_ID.getUrl() + id + "?reindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaJsonPatchPartialPatch(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"ADDRESS\" через JSON Patch (частичное) Patch", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKT"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(ADDRESSES_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaJsonPatchPartialPatchAgain(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"ADDRESS\" через JSON Patch (частичное) Patch повторно", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKID"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(ADDRESSES_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response searchForDocumentsOfTheGivenTypeBuildingByJsonNodes(String anyDocumentTypeCode, int expectedHttpStatusCode) {
        return step("Поиск документов заданного типа \"BUILDING\" по узлам JSON", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response searchForDocumentsAddressesByBtiNumber(String unom, int expectedHttpStatusCode) {
        return step("Поиск документов \"ADDRESS\" по номеру БТИ", () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_FIND_BY_UNOM.getUrl() + unom)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static AddressesAtribut updateDocumentOfSpecifiedTypeBuildingFull(AddressesAtribut updateAtribut, String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа \"BUILDING\" (полное)", () -> {
            Response response = givenServiceUser()
                    .body(updateAtribut)
                    .put(ADDRESSES_CRUD_UPDATE.getUrl() + anyDocumentTypeCode + "/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AddressesAtribut.class);
        });
    }

    public static AddressesAtribut updateDocumentOfSpecifiedTypeBuildingFullWithDifferentRequestBody(AddressesAtribut updateAtribut, String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа \"BUILDING\" (полное) c другим телом запроса", () -> {
            Response response = givenServiceUser()
                    .body(updateAtribut)
                    .put(ADDRESSES_CRUD_UPDATE + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AddressesAtribut.class);
        });
    }

    public static Response getDescriptionOfDocumentTypeAddresses(String anyDocumentTypeCode, int expectedHttpStatusCode) {
        return step("Получить описание типа документа \"BUILDING\" по приложению \"ADDRESSES\"", () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_DOCUMENT_TYPES.getUrl() + anyDocumentTypeCode)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response getDocumentsByIdentifiers(int httpStatusCode) {
        return step("Получить документы по идентификаторам", () -> {
            String url = String.format("%s/", ADDRESSES_FIND_BY_GLOBAL_IDS.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_FIND_BY_GLOBAL_IDS_REQUEST"));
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

    public static Response getDocumentByBtiNumber(String unom, int httpStatusCode) {
        return step("Получить документ по номеру БТИ", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING_FETCH_BY_UNOM.getUrl(), unom);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response obtainDocumentsByBtiNumbers(int httpStatusCode) {
        return step("Получить документы по номерам БТИ", () -> {
            String url = String.format("%s/", ADDRESSES_BUILDING_FIND_BY_UNOM.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_FIND_BY_UNOM_REQUEST"));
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

    public static Response getDocumentOnTheAssignmentsBoilerRoomHeatingPoint(int httpStatusCode) {
        return step("Получить документ по назначениям \"бойлерная,тепловой пункт\"", () -> {
            String url = String.format("%s/", ADDRESSES_BUILDING_FIND_BY_USES.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_FIND_BY_USES_REQUEST"));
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

    public static Response getLogRecordsOfDocumentVirtualEntityOfCertainTypeBuilding(String anyDocumentTypeCode, String
            docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа \"BUILDING\"", () -> {
            String url = String.format("%s/%s/%s/%s/", ADDRESSES_LOG.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getLogEntriesOfDocumentAndVirtualEntitiesWithTheSameId(String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа и виртуальных сущностей с тем же идентификатором", () -> {
            String url = String.format("%s/%s/%s/%s/", ADDRESSES_LOG.getUrl(), docId, "allTypes", sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDocumentsOfTheSpecifiedTypeBuidingByArrayOfIdentifiers(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить документы заданного типа \"BUILDING\" по массиву идентификаторов", () -> {
            String url = String.format("%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FETCH_REQUEST"));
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

    public static Response getDocumentOfTheSpecifiedTypeBuildingByIdentifier(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Получить документ заданного типа \"BUILDING\" по идентификатору", () -> {
            String url = String.format("%s/%s/%s/", ADDRESSES_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getTheBuildingDocument(String id, int httpStatusCode) {
        return step("Получить документ building", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getLandDocument(String id, int httpStatusCode) {
        return step("Получить документ LAND", () -> {
            String url = String.format("%s/%s", ADDRESSES_LAND_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getFullDetailsOfTheVirtualEntityDocumentLogEntryInAddresses(String logId, int httpStatusCode) {
        return step("Получить полную информацию записи лога документа в addresses", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LOG_ROW.getUrl(), logId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getTheNumberOfDocumentsOfTheSpecifiedTypeBuilding(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов заданного типа \"BUILDING\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_CRUD_COUNT.getUrl(), anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeReceiveTheNumberOfDocumentsOfTheSpecifiedTypeBuilding(Response response) {
        step("Проверить, что получаем количество документов заданного типа \"BUILDING\"", () -> {
            Assertions.assertThat(response)
                    .as("В ответе должно приходить числовое значение")
                    .isNotNull();
        });
    }

    public static Response pageByPageRetrievalOfDocumentsOfTheSpecifiedTypeBuilding(String anyDocumentTypeCode, String pageNum,
                                                                                    String pageSize, int httpStatusCode) {
        return step("Постранично получить документы заданного типа \"BUILDING\"", () -> {
            String url = String.format("%s/%s/%s/%s/%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum/", pageNum, "/pageSize/", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static AddressesBuildingRoot createDocumentWithTheBuildingType(int httpStatusCode) {
        return step("Создать документ с типом \"BUILDING\"", () -> {
            String url = String.format("%s/", ADDRESSES_BUILDING_CREATE.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_CREATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AddressesBuildingRoot.class);
        });
    }

    public static AddressRoot createDocumentWithTheAddressType(int httpStatusCode) {
        return step("Создать документ с типом \"ADDRESS\"", () -> {
            String url = String.format("%s/", ADDRESSES_ADDRESS_CREATE.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_ADDRESS_CREATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AddressRoot.class);
        });
    }

    public static void checkThatAsubscriberCodeOfTheFileOdopmIdIsCreated(AddressesLandRoot actualDocumentSend, String
            expectedFileOdopmIdSend) {
        step("Проверить, что создаётся odopmId документа заданного типа" + expectedFileOdopmIdSend, () -> {
            String actualSendFileIdValue = actualDocumentSend.getLand().getOdopm().getOdopmId();
            assertThat(actualSendFileIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedFileOdopmIdSend, actualSendFileIdValue)
                    .isEqualTo(expectedFileOdopmIdSend);
        });
    }

    public static void verifyThatDocumentOfTheSpecifiedTypeLandIsBeingCreate(AddressesLandRoot actualDocumentSend, String
            expectedFileOdopmDatasetIdSend, String expectedFileOdopmIdSend) {
        step("Проверить, что создаётся документ с типом \"LAND\"", () -> {
            checkThatAsubscriberCodeOfTheFileOdopmDatasetIdIsCreated(actualDocumentSend, expectedFileOdopmDatasetIdSend);
            checkThatAsubscriberCodeOfTheFileOdopmIdIsCreated(actualDocumentSend, expectedFileOdopmIdSend);
        });
    }

    public static AddressesLandRoot deleteDocumentWithTheLandType(String id, int httpStatusCode) {
        return step("Удалить документ с типом \"LAND\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LAND.getUrl(), id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AddressesLandRoot.class);
        });
    }

    public static void checkThatAsubscriberCodeOfTheFileUseIsCreated(AddressesBuildingRoot actualDocumentSend, String
            expectedFileUseSend) {
        step("Проверить, что создаётся use документа заданного типа" + expectedFileUseSend, () -> {
            String actualSendFileIdValue = actualDocumentSend.getBuilding().getUse();
            assertThat(actualSendFileIdValue)
                    .as("Ожидаемый код отправки - [%s], фактический код отправки - [%s]",
                            expectedFileUseSend, actualSendFileIdValue)
                    .isEqualTo(expectedFileUseSend);
        });
    }

    public static void checkThatAsubscriberCodeOfTheFileWallMaterialIsCreated(AddressesBuildingRoot actualDocumentSend, String
            expectedFileWallMaterialSend) {
        step("Проверить, что создаётся wallMaterial документа заданного типа" + expectedFileWallMaterialSend, () -> {
            String actualSendFileIdValue = actualDocumentSend.getBuilding().getWallMaterial();
            assertThat(actualSendFileIdValue)
                    .as("Ожидаемый код отправки - [%s], фактический код отправки - [%s]",
                            expectedFileWallMaterialSend, actualSendFileIdValue)
                    .isEqualTo(expectedFileWallMaterialSend);
        });
    }

    public static void checkThatAsubscriberCodeOfTheFileFloorIsCreated(AddressesBuildingRoot actualDocumentSend, String
            expectedFileFloorSend) {
        step("Проверить, что создаётся floor документа заданного типа" + expectedFileFloorSend, () -> {
            String actualSendFileIdValue = String.valueOf(actualDocumentSend.getBuilding().getFloor());
            assertThat(actualSendFileIdValue)
                    .as("Ожидаемый код отправки - [%s], фактический код отправки - [%s]",
                            expectedFileFloorSend, actualSendFileIdValue)
                    .isEqualTo(expectedFileFloorSend);
        });
    }

    public static void checkThatTheDocumentIsCreatedForTheSpecifiedTypeBuilding(AddressesBuildingRoot actualDocumentSend, String
            expectedFileUseSend, String expectedFileWallMaterialSend, String expectedFileFloorSend) {
        step("Проверить, что создаётся документ с типом \"BUILDING\"", () -> {
            checkThatAsubscriberCodeOfTheFileUseIsCreated(actualDocumentSend, expectedFileUseSend);
            checkThatAsubscriberCodeOfTheFileWallMaterialIsCreated(actualDocumentSend, expectedFileWallMaterialSend);
            checkThatAsubscriberCodeOfTheFileFloorIsCreated(actualDocumentSend, expectedFileFloorSend);
        });
    }

    public static AddressesBuildingRoot deleteDocumentWithTheBuildingType(String id, int httpStatusCode) {
        return step("Удалить документ с типом \"BUILDING\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING.getUrl(), id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AddressesBuildingRoot.class);
        });
    }

    public static void checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedDocumentId(AddressRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendDocumentId) {
        step("Проверить, что создаётся documentId документа заданного типа" + expectedSubscriptionTypeCodeSendDocumentId, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getAddress().getDocumentId();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeCodeSendDocumentId, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeCodeSendDocumentId);
        });
    }

    public static void checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedGlobalId(AddressRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendGlobalId) {
        step("Проверить, что создаётся globalId документа заданного типа" + expectedSubscriptionTypeCodeSendGlobalId, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getAddress().getGlobalId();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeCodeSendGlobalId, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeCodeSendGlobalId);
        });
    }

    public static void checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedUnom(AddressRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendUnom) {
        step("Проверить, что создаётся unom документа заданного типа" + expectedSubscriptionTypeCodeSendUnom, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getAddress().getUnom();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeCodeSendUnom, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeCodeSendUnom);
        });
    }

    public static void verifyThatDocumentOfTheAddressTypeIsBeingCreated(AddressRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendDocumentId, String expectedSubscriptionTypeCodeSendGlobalId, String expectedSubscriptionTypeCodeSendUnom) {
        step("Проверить, что создаётся документ с типом \"ADDRESS\"", () -> {
            checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedDocumentId(actualDocumentSend, expectedSubscriptionTypeCodeSendDocumentId);
            checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedGlobalId(actualDocumentSend, expectedSubscriptionTypeCodeSendGlobalId);
            checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedUnom(actualDocumentSend, expectedSubscriptionTypeCodeSendUnom);
        });
    }

    public static AddressRoot deleteDocumentWithTheAddressType(String id, int httpStatusCode) {
        return step("Удалить документ с типом \"ADDRESS\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_ADDRESS.getUrl(), id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AddressRoot.class);
        });
    }


    public static void verifyThatDocumentOfTheSpecifiedTypeLandIsBeingDelete(AddressesLandRoot actualDocumentSend, String
            expectedFileOdopmDatasetIdSend, String expectedFileOdopmIdSend) {
        step("Проверить, что удаляется документ с типом \"LAND\"", () -> {
            checkThatAsubscriberCodeOfTheFileOdopmDatasetIdIsCreated(actualDocumentSend, expectedFileOdopmDatasetIdSend);
            checkThatAsubscriberCodeOfTheFileOdopmIdIsCreated(actualDocumentSend, expectedFileOdopmIdSend);
        });
    }

    public static ErknmData deleteAgainDocumentWithTheLandType(String id, int httpStatusCode) {
        return step("Удалить повторно документ с типом \"LAND\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LAND.getUrl(), id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatTheDocumentIsDeleteForTheSpecifiedTypeBuilding(AddressesBuildingRoot actualDocumentSend, String
            expectedFileUseSend, String expectedFileWallMaterialSend, String expectedFileFloorSend) {
        step("Проверить, что удаляется документ с типом \"BUILDING\"", () -> {
            checkThatAsubscriberCodeOfTheFileUseIsCreated(actualDocumentSend, expectedFileUseSend);
            checkThatAsubscriberCodeOfTheFileWallMaterialIsCreated(actualDocumentSend, expectedFileWallMaterialSend);
            checkThatAsubscriberCodeOfTheFileFloorIsCreated(actualDocumentSend, expectedFileFloorSend);
        });
    }

    public static ErknmData deleteAgainDocumentWithTheBuildingType(String id, int httpStatusCode) {
        return step("Удалить повторно документ с типом \"BUILDING\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING.getUrl(), id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData deleteAgainDocumentWithTheAddressType(String id, int httpStatusCode) {
        return step("Удалить повторно документ с типом \"ADDRESS\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_ADDRESS.getUrl(), id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeLand(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что документ действительно удалился для заданного типа \"LAND\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeBuilding(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что документ действительно удалился для заданного типа \"BUILDING\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatDocumentOfTheAddressTypeIsBeingDeleted(AddressRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendDocumentId, String expectedSubscriptionTypeCodeSendGlobalId, String expectedSubscriptionTypeCodeSendUnom) {
        step("Проверить, что удаляется документ с типом \"ADDRESS\"", () -> {
            checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedDocumentId(actualDocumentSend, expectedSubscriptionTypeCodeSendDocumentId);
            checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedGlobalId(actualDocumentSend, expectedSubscriptionTypeCodeSendGlobalId);
            checkThatSubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedUnom(actualDocumentSend, expectedSubscriptionTypeCodeSendUnom);
        });
    }

    public static void verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeDownload(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что документ действительно удалился для заданного типа \"ADDRESS\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }


    public static AddressesBuildingRoot createDocumentOfTheSpecifiedTypeBuilding(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать документ заданного типа \"BUILDING\"", () -> {
            String url = String.format("%s/%s?flagReindex=true", ADDRESSES_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_CREATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AddressesBuildingRoot.class);
        });
    }

    public static void verifyThatDocumentOfTheSpecifiedTypeBuildingIsBeingCreated(AddressesBuildingRoot actualDocumentSend, String
            expectedFileUseSend, String expectedFileWallMaterialSend, String expectedFileFloorSend) {
        step("Проверить, что создаётся документ заданного типа \"BUILDING\"", () -> {
            checkThatAsubscriberCodeOfTheFileUseIsCreated(actualDocumentSend, expectedFileUseSend);
            checkThatAsubscriberCodeOfTheFileWallMaterialIsCreated(actualDocumentSend, expectedFileWallMaterialSend);
            checkThatAsubscriberCodeOfTheFileFloorIsCreated(actualDocumentSend, expectedFileFloorSend);
        });
    }

    public static AddressesBuildingRoot deleteDocumentOfSpecifiedBuildingType(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"BUILDING\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", ADDRESSES_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AddressesBuildingRoot.class);
        });
    }

    public static void verifyThatDocumentOfTheSpecifiedTypeBuildingIsBeingDelete(AddressesBuildingRoot actualDocumentSend, String
            expectedFileUseSend, String expectedFileWallMaterialSend, String expectedFileFloorSend) {
        step("Проверить, что удаляется документ заданного типа \"BUILDING\"", () -> {
            checkThatAsubscriberCodeOfTheFileUseIsCreated(actualDocumentSend, expectedFileUseSend);
            checkThatAsubscriberCodeOfTheFileWallMaterialIsCreated(actualDocumentSend, expectedFileWallMaterialSend);
            checkThatAsubscriberCodeOfTheFileFloorIsCreated(actualDocumentSend, expectedFileFloorSend);
        });
    }

    public static ErknmData deleteAgainDocumentOfSpecifiedBuildingType(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить повторно документ заданного типа \"BUILDING\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", ADDRESSES_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static AddressesLandRoot createDocumentWithTheLandType(int httpStatusCode) {
        return step("Создать документ с типом \"LAND\"", () -> {
            String url = String.format("%s/", ADDRESSES_LAND_CREATE.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_LAND_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AddressesLandRoot.class);
        });
    }

    public static void checkThatAsubscriberCodeOfTheFileOdopmDatasetIdIsCreated(AddressesLandRoot actualDocumentSend, String
            expectedFileOdopmDatasetIdSend) {
        step("Проверить, что создаётся odopmDatasetId документа заданного типа" + expectedFileOdopmDatasetIdSend, () -> {
            String actualSendFileIdValue = actualDocumentSend.getLand().getOdopm().getOdopmDatasetId();
            assertThat(actualSendFileIdValue)
                    .as("Ожидаемый код отправки - [%s], фактический код отправки - [%s]",
                            expectedFileOdopmDatasetIdSend, actualSendFileIdValue)
                    .isEqualTo(expectedFileOdopmDatasetIdSend);
        });
    }

    public static ErknmData createDocumentWithOneEmptyDocumentField(int httpStatusCode) {
        return step("Создать документ с одним пустым полем \"document\"", () -> {
            String url = String.format("%s/", ADDRESSES_ADDRESS_CREATE.getUrl());
            String requestBody = "{}";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static UnomDoc[] searchForDocumentsByBtiNumberWithOneEmptyFieldUnom(String unom, int expectedHttpStatusCode) {
        return step("Поиск документов по номеру БТИ с одним пустым полем \"unom\"", () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_FIND_BY_UNOM.getUrl() + unom)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(UnomDoc[].class);
        });
    }

    public static ErknmData updateDocumentDataWithAllEmptyFields(String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа со всеми пустыми полями", () -> {
            String requestMessage = "{}";
            String url = String.format("%s/%s?reindex=false&skipUnchanged=false", ADDRESSES_UPDATE_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }


    public static void verifyThatWeAreFindingDocumentByBtiNumberWithOneEmptyFieldUnom(UnomDoc[] document) {
        step("Проверить, что находим документ по номеру БТИ с одним пустым полем \"unom\"", () -> {
            assertThat(document).isEqualTo(new UnomDoc[0]);
        });
    }

    public static UnomDoc[] searchForDocumentsByBtiNumberWithTwoUnom(String unom, String unoms, int expectedHttpStatusCode) {
        return step("Поиск документов по номеру БТИ c двумя \"unom\"", () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_FIND_BY_UNOM.getUrl() + unom + "," + unoms)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(UnomDoc[].class);
        });
    }

    public static void verifyThatWeAreFindingDocumentByBtiNumberWithTwoUnom(UnomDoc[] document) {
        step("Проверить, что находим документ по номеру БТИ c двумя \"unom\"", () -> {
            assertThat(document).isEqualTo(new UnomDoc[0]);
        });
    }

    public static UnomDoc[] searchForDocumentsByBtiNumberFromSpecialCharacters(String unom, int expectedHttpStatusCode) {
        return step("Поиск документов по номеру БТИ из спецсимволов", () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_FIND_BY_UNOM.getUrl() + unom)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(UnomDoc[].class);
        });
    }

    public static void verifyThatWeAreFindingDocumentByBtiNumberFromSpecialCharacters(UnomDoc[] document) {
        step("Проверить, что находим документ по номеру БТИ из спецсимволов", () -> {
            assertThat(document).isEqualTo(new UnomDoc[0]);
        });
    }

    public static UnomDoc[] searchForDocumentsByBtiNumberToTheUnsupportedUnom(String unom, int expectedHttpStatusCode) {
        return step("Поиск документов по номеру БТИ на неподдерживаемый \"unom\"", () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_FIND_BY_UNOM.getUrl() + unom)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(UnomDoc[].class);
        });
    }

    public static void verifyThatWeAreFindingDocumentByBtiNumberToTheUnsupportedUnom(UnomDoc[] document) {
        step("Проверить, что находим документ по номеру БТИ на неподдерживаемый \"unom\"в", () -> {
            assertThat(document).isEqualTo(new UnomDoc[0]);
        });
    }

    public static UnomDoc[] searchForDocumentsByBtiNumberWithMissingRights(String unom, int expectedHttpStatusCode) {
        return step("Поиск документов по номеру БТИ с недостающими правами", () -> {
            Response response = givenAuthUser()
                    .get(ADDRESSES_FIND_BY_UNOM.getUrl() + unom)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(UnomDoc[].class);
        });
    }

    public static ErknmData searchForDocumentsByBtiNumberWithThePostMethod(String unom, int expectedHttpStatusCode) {
        return step("Поиск документов по номеру БТИ c методом post", () -> {
            Response response = givenServiceUser()
                    .post(ADDRESSES_FIND_BY_UNOM.getUrl() + unom)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreFindingDocumentByBtiNumberWithThePostMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что находим документ по номеру БТИ c методом post", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentWithOneEmptyIdField(String id, int httpStatusCode) {
        return step("Получить документ с одним пустым полем \"id\"", () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_ENDPOINT.getUrl() + "/address/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatDocumentIsCreatedWithOneEmptyDocumentField(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что создаётся документ с одним пустым полем \"document\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatTheDocumentDataIsUpdatedWithAllEmptyFields(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа со всеми пустыми полями", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentDataWithOneEmptyIdFieldInAddresses(String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа с одним пустым полем \"id\" в addresses", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_UPDATE_ID_REQUEST_BY_DEFAULT"));
            String url = String.format("%s/%s?reindex=false&skipUnchanged=false", ADDRESSES_UPDATE_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheDocumentDataIsUpdatedWithOneEmptyIdFieldInAddresses(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа с одним пустым полем \"id\" в addresses", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatWeReceiveDocumentWithOneEmptyIdField(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ с одним пустым полем \"id\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData createDocumentWithInvalidFieldTypeDocument(int httpStatusCode) {
        return step("Создать документ c неправильным типом поля \"document\"", () -> {
            String url = String.format("%s/", ADDRESSES_ADDRESS_CREATE.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_ADDRESS_CREATE_ERROR_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }


    public static ErknmData updateDocumentDataWithOneEmptyFieldJsonPatchAddresses(String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа с одним пустым полем \"jsonPatch\" в addresses", () -> {
            String requestMessage = "{}";
            String url = String.format("%s/%s?reindex=false&skipUnchanged=false", ADDRESSES_UPDATE_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getDocumentFromSpecialCharacters(String id, int httpStatusCode) {
        return step("Получить документ из спецсимволов", () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_ENDPOINT.getUrl() + "/address/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatDocumentIsCreatedWithInvalidFieldTypeDocument(ErknmData errorMessage,
                                                                               String expectedErrorUserMessage) {
        step("Проверить, что создаётся документ с неправильным типом поля \"document\": ", () -> {
            String fullMessage = errorMessage.getMessage(); // Полное сообщение исключения
            // Удаляем динамическую часть: " at [Source: ...]" и всё после
            String cleanedMessage = fullMessage.replaceAll("\\s+at \\[Source:.*$", "").trim();
            // Нормализуем пробелы (убираем множественные пробелы и переводы строк)
            String actualMessage = cleanedMessage.replaceAll("\\s+", " ").trim();
            String expectedMessage = expectedErrorUserMessage.trim();
            assertThat(actualMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedMessage, actualMessage)
                    .isEqualTo(expectedMessage);
        });
    }

    public static ErknmData createDocumentWithMissingRights(int httpStatusCode) {
        return step("Создать документ с недостающими правами", () -> {
            String url = String.format("%s/", ADDRESSES_ADDRESS_CREATE.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_ADDRESS_CREATE_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheDocumentWithOneEmptyFieldJsonPatchAddresses(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа с одним пустым полем \"jsonPatch\" в addresses", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response updateDocumentDataWithTrueFlagsAddresses(String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа с флагами true в addresses", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_UPDATE_ID_REQUEST_BY_DEFAULT"));
            String url = String.format("%s/%s?reindex=true&skipUnchanged=true", ADDRESSES_UPDATE_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataWithEmptyFlagsAddresses(String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа с флагами -- в addresses", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_UPDATE_ID_REQUEST_BY_DEFAULT"));
            String url = String.format("%s/%s", ADDRESSES_UPDATE_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static ErknmData updateDocumentDataWithTwoIdsAddresses(String id, String ids, int expectedHttpStatusCode) {
        return step("Обновить данные документа c двумя id в addresses", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_UPDATE_ID_REQUEST_BY_DEFAULT"));
            String url = String.format("%s/%s?reindex=false&skipUnchanged=false", ADDRESSES_UPDATE_ID.getUrl(), id + "," + ids);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheDocumentDataIsUpdatedWithTwoIdsAddresses(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа c двумя id в addresses", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatWeReceiveDocumentFromSpecialCharacters(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ из спецсимволов", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentDataToAnUnsupportedIdAddresses(String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа на неподдерживаемый id в addresses", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_UPDATE_ID_REQUEST_BY_DEFAULT"));
            String url = String.format("%s/%s?reindex=false&skipUnchanged=false", ADDRESSES_UPDATE_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getDocumentTwoIds(String id, String ids, int httpStatusCode) {
        return step("Получить документ c двумя id", () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_ENDPOINT.getUrl() + "/address/" + id + "," + ids)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheDocumentDataIsUpdatedToAnUnsupportedIdAddresses(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа на неподдерживаемый id в addresses", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatWeReceiveDocumentTwoIds(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ c двумя id", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentDataWithMissingRightsAddresses(String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа с недостающими правами в addresses", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_UPDATE_ID_REQUEST_BY_DEFAULT"));
            String url = String.format("%s/%s?reindex=false&skipUnchanged=false", ADDRESSES_UPDATE_ID.getUrl(), id);
            Response response = givenAuthUser()
                    .body(requestMessage)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getDocumentToAnUnsupportedId(String id, int httpStatusCode) {
        return step("Получить документ на неподдерживаемый id", () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_ENDPOINT.getUrl() + "/address/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveDocumentToAnUnsupportedId(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ на неподдерживаемый id", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentWithMissingRights(String id, int httpStatusCode) {
        return step("Получить документ с недостающими правами", () -> {
            Response response = givenAuthUser()
                    .get(ADDRESSES_ENDPOINT.getUrl() + "/address/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatDocumentIsCreatedWithMissingRights(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что создаётся документ с недостающими правами", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData createDocumentWithTheGetMethod(int httpStatusCode) {
        return step("Создать документ c методом get", () -> {
            String url = String.format("%s/", ADDRESSES_ADDRESS_CREATE.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_ADDRESS_CREATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatDocumentIsCreatedWithTheGetMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что создаётся документ c методом get", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentByIdsWithOneEmptyGlobalIdsField(int httpStatusCode) {
        return step("Получить документ по идентификаторам с одним пустым полем \"globalIds\"", () -> {
            String url = String.format("%s/", ADDRESSES_FIND_BY_GLOBAL_IDS.getUrl());
            String requestBody = "{}";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData updateDocumentDataWithThePostMethodAddresses(String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа c методом post в addresses", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_UPDATE_ID_REQUEST_BY_DEFAULT"));
            String url = String.format("%s/%s?reindex=false&skipUnchanged=false", ADDRESSES_UPDATE_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreReceivingDocumentByIdentifiersWithOneEmptyGlobalIdsField(ErknmData errorMessage,
                                                                                               String expectedErrorUserMessage) {
        step("Проверить, что получаем документ по идентификаторам с одним пустым полем \"globalIds\": ", () -> {
            String fullMessage = errorMessage.getMessage(); // Полное сообщение исключения
            // Удаляем динамическую часть: " at [Source: ...]" и всё после
            String cleanedMessage = fullMessage.replaceAll("\\s+at \\[Source:.*$", "").trim();
            // Нормализуем пробелы (убираем множественные пробелы и переводы строк)
            String actualMessage = cleanedMessage.replaceAll("\\s+", " ").trim();
            String expectedMessage = expectedErrorUserMessage.trim();
            assertThat(actualMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedMessage, actualMessage)
                    .isEqualTo(expectedMessage);
        });
    }

    public static ErknmData getDocumentByIdsWithInvalidFieldTypeGlobalIds(int httpStatusCode) {
        return step("Получить документ по идентификаторам c неправильным типом поля \"globalIds\"", () -> {
            String url = String.format("%s/", ADDRESSES_FIND_BY_GLOBAL_IDS.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_FIND_BY_GLOBAL_IDS_ERROR_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreReceivingDocumentByIdentifiersWithInvalidFieldTypeGlobalIds(ErknmData errorMessage,
                                                                                                  String expectedErrorUserMessage) {
        step("Проверить, что получаем документ по идентификаторам c неправильным типом поля \"globalIds\": ", () -> {
            String fullMessage = errorMessage.getMessage(); // Полное сообщение исключения
            // Удаляем динамическую часть: " at [Source: ...]" и всё после
            String cleanedMessage = fullMessage.replaceAll("\\s+at \\[Source:.*$", "").trim();
            // Нормализуем пробелы (убираем множественные пробелы и переводы строк)
            String actualMessage = cleanedMessage.replaceAll("\\s+", " ").trim();
            String expectedMessage = expectedErrorUserMessage.trim();
            assertThat(actualMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedMessage, actualMessage)
                    .isEqualTo(expectedMessage);
        });
    }

    public static ErknmData getDocumentByIdsWithMissingRights(int httpStatusCode) {
        return step("Получить документ по идентификаторам с недостающими правами", () -> {
            String url = String.format("%s/", ADDRESSES_FIND_BY_GLOBAL_IDS.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_FIND_BY_GLOBAL_IDS_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getDocumentByIdsWithTheGetMethod(int httpStatusCode) {
        return step("Получить документ по идентификаторам c методом get", () -> {
            String url = String.format("%s/", ADDRESSES_FIND_BY_GLOBAL_IDS.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_FIND_BY_GLOBAL_IDS_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreReceivingDocumentByIdentifiersWithTheGetMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ по идентификаторам c методом get", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentWithThePostMethod(String id, int httpStatusCode) {
        return step("Получить документ c методом post", () -> {
            Response response = givenServiceUser()
                    .post(ADDRESSES_ENDPOINT.getUrl() + "/address/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }


    public static void verifyThatTheDocumentDataWithThePostMethodAddresses(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа c методом post в addresses", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void makeSureYouAreDeletingTheDocumentWithMissingPermissions(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляем документ с недостающими правами", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatWeReceiveDocumentWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ с недостающими правами", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveListsOfRolesForGrantingAccessRightsWithThePostMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Получить документ c методом post", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData deleteDocumentWithOneEmptyIdField(String id, int httpStatusCode) {
        return step("Удалить документ с одним пустым полем \"id\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_ADDRESS.getUrl(), id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void makeSureWeAreDeletingDocumentWithOneEmptyIdField(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляем документ с одним пустым полем \"id\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData deleteDocumentFromSpecialCharacters(String id, int httpStatusCode) {
        return step("Удалить документ из спецсимволов", () -> {
            String url = String.format("%s/%s/", ADDRESSES_ADDRESS.getUrl(), id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void makeSureWeAreDeletingDocumentFromSpecialCharacters(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляем документ из спецсимволов", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData deleteDocumentWithTwoIds(String id, String ids, int httpStatusCode) {
        return step("Удалить документ c двумя id", () -> {
            String url = String.format("%s/%s/", ADDRESSES_ADDRESS.getUrl(), id + "," + ids);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void makeSureWeAreDeletingDocumentWithTwoIds(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляем документ c двумя id", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData deleteDocumentToAnUnsupportedId(String id, int httpStatusCode) {
        return step("Удалить документ c двумя id", () -> {
            String url = String.format("%s/%s/", ADDRESSES_ADDRESS.getUrl(), id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData deleteDocumentWithUnsupportedId(String id, int httpStatusCode) {
        return step("Удалить документ на неподдерживаемый id", () -> {
            String url = String.format("%s/%s/", ADDRESSES_ADDRESS.getUrl(), id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void makeSureWeAreDeletingDocumentToAnUnsupportedId(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляем документ на неподдерживаемый id", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData deleteDocumentWithMissingRights(String id, int httpStatusCode) {
        return step("Удалить документ с недостающими правами", () -> {
            String url = String.format("%s/%s/", ADDRESSES_ADDRESS.getUrl(), id);
            Response response = givenAuthUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData deleteDocumentWithThePostMethod(String id, int httpStatusCode) {
        return step("Удалить документ c методом post", () -> {
            String url = String.format("%s/%s/", ADDRESSES_ADDRESS.getUrl(), id);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreDeletingDocumentUsingThePostMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляем документ c методом post", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData obtainDocumentsByBtiNumbersWithOneEmptyUnomsField(int httpStatusCode) {
        return step("Получить документы по номерам БТИ с одним пустым полем \"unoms\"", () -> {
            String url = String.format("%s/", ADDRESSES_ADDRESS_FIND_BY_UNOMS.getUrl());
            String requestBody = "{}";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveDocumentsByBtiNumbersWithOneEmptyUnomsField
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы по номерам БТИ с одним пустым полем \"unoms\"", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData obtainDocumentsByBtiNumbersWithInvalidFieldTypeUnoms(int httpStatusCode) {
        return step("Получить документы по номерам БТИ c неправильным типом поля \"unoms\"", () -> {
            String url = String.format("%s/", ADDRESSES_ADDRESS_FIND_BY_UNOMS.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_ADDRESS_FIND_BY_UNOMS_ERROR_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveDocumentsByBtiNumbersWithInvalidFieldTypeUnoms
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы по номерам БТИ c неправильным типом поля \"unoms\"", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData obtainDocumentsByBtiNumbersWithMissingRights(int httpStatusCode) {
        return step("Получить документы по номерам БТИ с недостающими правами", () -> {
            String url = String.format("%s/", ADDRESSES_ADDRESS_FIND_BY_UNOMS.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_ADDRESS_FIND_BY_UNOMS_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveDocumentsByBtiNumbersWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы по номерам БТИ с недостающими правами", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData obtainDocumentsByBtiNumbersWithTheGetMethod(int httpStatusCode) {
        return step("Получить документы по номерам БТИ c методом get", () -> {
            String url = String.format("%s/", ADDRESSES_ADDRESS_FIND_BY_UNOMS.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_ADDRESS_FIND_BY_UNOMS_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveDocumentsByBtiNumbersWithTheGetMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ c методом get", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static RolesList.RolesListItem[] obtainDocumentsByBtiNumbersFromSpecialCharacters(int httpStatusCode) {
        return step("Получить документы по номерам БТИ из спецсимволов", () -> {
            String url = String.format("%s/", ADDRESSES_ADDRESS_FIND_BY_UNOMS.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_ADDRESS_FIND_BY_UNOMS_CHARACTERS_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RolesList.RolesListItem[].class);
        });
    }

    public static void verifyThatWeReceiveDocumentsByBtiNumbersFromSpecialCharacters(RolesList.RolesListItem[] document) {
        step("Проверить, что получаем документы по номерам БТИ из спецсимволов", () -> {
            assertThat(document).isEqualTo(new RolesList.RolesListItem[0]);
        });
    }

    public static Response obtainDocumentsByBtiNumbersInAddresses(int httpStatusCode) {
        return step("Получить документы по номерам БТИ в addresses ", () -> {
            String url = String.format("%s/", ADDRESSES_ADDRESS_FIND_BY_UNOMS.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_ADDRESS_FIND_BY_UNOMS_REQUEST"));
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

    public static ErknmData deleteTheBuildingDocumentWithOneEmptyIdField(String id, int httpStatusCode) {
        return step("Удалить документ building с одним пустым полем \"id\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING.getUrl(), id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheBuildingDocumentWithOneEmptyIdField(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Удалить документ building с одним пустым полем \"id\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData deleteTheBuildingDocumentWithNonExistentId(String id, int httpStatusCode) {
        return step("Удалить документ building c несуществующим \"id\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING.getUrl(), id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheBuildingDocumentWithNonExistentIdIsBeingDeleted(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляется документ building c несуществующим \"id\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData deleteTheBuildingDocumentWithSpecialCharacter(String id, int httpStatusCode) {
        return step("Удалить документ building c cпецсимволом", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING.getUrl(), id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheBuildingDocumentWithSpecialCharacter(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляется документ building c cпецсимволом", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData deleteTheBuildingDocumentWithMissingRights(String id, int httpStatusCode) {
        return step("Удалить документ building с недостающими правами", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING.getUrl(), id);
            Response response = givenAuthUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheBuildingDocumentWithMissingRights(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляется документ building с недостающими правами", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData deleteTheBuildingDocumentWithThePostMethod(String id, int httpStatusCode) {
        return step("Удалить документ building c методом post", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING.getUrl(), id);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheBuildingDocumentWithThePostMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляется документ building c методом post", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData createBuildingDocumentWithOneEmptyDocumentField(int httpStatusCode) {
        return step("Создать документ building с одним пустым полем \"document\"", () -> {
            String url = String.format("%s/", ADDRESSES_BUILDING_CREATE.getUrl());
            String requestBody = "{}";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheBuildingDocumentIsCreatedWithOneEmptyDocumentField
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что создается документ building с одним пустым полем \"document\"" , () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData createBuildingDocumentWithAnInvalidFormatForTheDocumentFieldBody(int httpStatusCode) {
        return step("Создать документ building c неверным форматом тела поля \"document\"", () -> {
            String url = String.format("%s/", ADDRESSES_BUILDING_CREATE.getUrl());
            String requestBody = "[]";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheBuildingDocumentIsCreatedWithAnInvalidFormatForTheDocumentFieldBody(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что создается документ building c неверным форматом тела поля \"document\"", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData createBuildingDocumentWithMissingRights(int httpStatusCode) {
        return step("Создать документ building с недостающими правами", () -> {
            String url = String.format("%s/", ADDRESSES_BUILDING_CREATE.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_CREATE_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheBuildingDocumentIsCreatedWithMissingRights(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что создается документ building с недостающими правами", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData createBuildingDocumentWithTheGetMethod(int httpStatusCode) {
        return step("Создать документ building c методом get", () -> {
            String url = String.format("%s/", ADDRESSES_BUILDING_CREATE.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_CREATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getBuildingDocumentWithOneEmptyIdField(String id, int httpStatusCode) {
        return step("Получить документ building с одним пустым полем \"id\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheBuildingDocumentIsCreatedWithTheGetMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что создается документ building c методом get", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatWeReceiveBuildingDocumentWithOneEmptyIdField(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ building с одним пустым полем \"id\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getBuildingDocumentWithNonExistentId(String id, int httpStatusCode) {
        return step("Получить документ building c несуществующим \"id\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveBuildingDocumentWithNonExistentId(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ building c несуществующим \"id\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getBuildingDocumentWithSpecialCharacter(String id, int httpStatusCode) {
        return step("Получить документ building c cпецсимволом", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveBuildingDocumentWithSpecialCharacter(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ building c cпецсимволом", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getBuildingDocumentWithMissingRights(String id, int httpStatusCode) {
        return step("Получить документ building с недостающими правами", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING_ID.getUrl(), id);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveBuildingDocumentWithMissingRights(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ building с недостающими правами", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getBuildingDocumentWithThePostMethod(String id, int httpStatusCode) {
        return step("Получить документ building c методом post", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveBuildingDocumentWithThePostMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ building c методом post", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData obtainBuildingDocumentByBtiNumberWithOneEmptyFieldUnom(String unom, int httpStatusCode) {
        return step("Получить документ building по номеру БТИ с одним пустым полем \"unom\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING_FETCH_BY_UNOM.getUrl(), unom);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveBuildingDocumentByBtiNumberWithOneEmptyFieldUnom
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ building по номеру БТИ с одним пустым полем \"unom\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData obtainBuildingDocumentByBtiNumberWithTwoUnom(String unom, String unom2, int httpStatusCode) {
        return step("Получить документ building по номеру БТИ с двумя \"unom\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING_FETCH_BY_UNOM.getUrl(), unom + "," + unom2);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveBuildingDocumentByBtiNumberWithTwoUnom
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ building по номеру БТИ с двумя \"unom\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData obtainBuildingDocumentByBtiNumberFromSpecialCharacters(String unom, int httpStatusCode) {
        return step("Получить документ building по номеру БТИ из спецсимволов", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING_FETCH_BY_UNOM.getUrl(), unom);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveBuildingDocumentByBtiNumberFromSpecialCharacters
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ building по номеру БТИ из спецсимволов", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData obtainBuildingDocumentByBtiNumberToTheUnsupportedUnom(String unom, int httpStatusCode) {
        return step("Получить документ building по номеру БТИ на неподдерживаемый \"unom\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING_FETCH_BY_UNOM.getUrl(), unom);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveBuildingDocumentByBtiNumberToTheUnsupportedUnom
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ building по номеру БТИ на неподдерживаемый \"unom\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData obtainBuildingDocumentByBtiNumberWithMissingRights(String unom, int httpStatusCode) {
        return step("Получить документ building по номеру БТИ с недостающими правами", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING_FETCH_BY_UNOM.getUrl(), unom);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatTheBuildingDocumentIsNotArrivingWithMissingRightsUsingTheBtiNumber
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что не приходит документ building по номеру БТИ с недостающими правами", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData obtainBuildingDocumentByBtiNumberWithThePostMethod(String unom, int httpStatusCode) {
        return step("Получить документ building по номеру БТИ c методом post", () -> {
            String url = String.format("%s/%s/", ADDRESSES_BUILDING_FETCH_BY_UNOM.getUrl(), unom);
            Response response = givenAuthUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveBuildingDocumentByBtiNumberWithThePostMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ building по номеру БТИ c методом post", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static RolesList.RolesListItem[] obtainBuildingDocumentsUsingBtiNumbersWithOneEmptyUnomsField(int httpStatusCode) {
        return step("Проверить, что получаем документы building по номерам БТИ с одним пустым полем \"unoms\"", () -> {
            String url = String.format("%s/", ADDRESSES_BUILDING_FIND_BY_UNOM.getUrl());
            String requestBody = "[]";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RolesList.RolesListItem[].class);
        });
    }

    public static void verifyThatWeReceiveBuildingDocumentsByBtiNumbersWithOneEmptyUnomsField(RolesList.RolesListItem[] document) {
        step("Проверить, что получаем документы building по номерам БТИ с одним пустым полем \"unoms\"", () -> {
            assertThat(document).isEqualTo(new RolesList.RolesListItem[0]);
        });
    }

    public static ErknmData obtainBuildingDocumentsUsingBtiNumbersWithAnInvalidRequestBodyFormat(int httpStatusCode) {
        return step("Проверить, что получаем документы building по номерам БТИ c неверным форматом тела запроса", () -> {
            String url = String.format("%s/", ADDRESSES_BUILDING_FIND_BY_UNOM.getUrl());
            String requestBody = "{}";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveBuildingDocumentsByBtiNumbersWithAnInvalidRequestBodyFormat
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы building по номерам БТИ c неверным форматом тела запроса", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData obtainBuildingDocumentsUsingBtiNumbersWithMissingRights(int httpStatusCode) {
        return step("Проверить, что получаем документы building по номерам БТИ с недостающими правами", () -> {
            String url = String.format("%s/", ADDRESSES_BUILDING_FIND_BY_UNOM.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_FIND_BY_UNOM_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveBuildingDocumentsByBtiNumbersWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы building по номерам БТИ с недостающими правами", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData obtainBuildingDocumentsUsingBtiNumbersWithTheGetMethod(int httpStatusCode) {
        return step("Проверить, что получаем документы building по номерам БТИ c методом get", () -> {
            String url = String.format("%s/", ADDRESSES_BUILDING_FIND_BY_UNOM.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_FIND_BY_UNOM_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveBuildingDocumentsByBtiNumbersWithTheGetMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы building по номерам БТИ c методом get", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static RolesList.RolesListItem[] getBuildingDocumentsByPurposeWithOneEmptyUsesField(int httpStatusCode) {
        return step("Получить документы building по назначениям с одним пустым полем \"uses\"", () -> {
            String url = String.format("%s/", ADDRESSES_BUILDING_FIND_BY_USES.getUrl());
            String requestBody = "[]";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RolesList.RolesListItem[].class);
        });
    }

    public static void verifyThatWeReceiveBuildingDocumentsWithOneEmptyUsesField(RolesList.RolesListItem[] document) {
        step("Проверить, что получаем документы building с одним пустым полем \"uses\"", () -> {
            assertThat(document).isEqualTo(new RolesList.RolesListItem[0]);
        });
    }

    public static ErknmData getBuildingDocumentsByPurposeWithAnInvalidRequestBodyFormat(int httpStatusCode) {
        return step("Получить документы building по назначениям c неверным форматом тела запроса", () -> {
            String url = String.format("%s/", ADDRESSES_BUILDING_FIND_BY_USES.getUrl());
            String requestBody = "{}";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveBuildingDocumentsWithAnInvalidRequestBodyFormat
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы building c неверным форматом тела запроса", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getBuildingDocumentsByPurposeWithMissingRights(int httpStatusCode) {
        return step("Получить документы building по назначениям с недостающими правами", () -> {
            String url = String.format("%s/", ADDRESSES_BUILDING_FIND_BY_USES.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_FIND_BY_USES_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveBuildingDocumentsWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы building с недостающими правами", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getBuildingDocumentsByPurposeWithTheGetMethod(int httpStatusCode) {
        return step("Получить документы building по назначениям c методом get", () -> {
            String url = String.format("%s/", ADDRESSES_BUILDING_FIND_BY_USES.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_FIND_BY_USES_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveBuildingDocumentsWithTheGetMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы building по номерам БТИ c методом get", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static AddressesBuildingRoot createBuildingDocumentOfTheGivenTypeWithTheFalseFlag(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать документ building заданного типа c флагом false", () -> {
            String url = String.format("%s/%s?flagReindex=false", ADDRESSES_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_CREATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AddressesBuildingRoot.class);
        });
    }

    public static AddressesBuildingRoot createBuildingDocumentOfTheGivenTypeWithTheEmptyFlag(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать документ building заданного типа c флагом --", () -> {
            String url = String.format("%s/%s", ADDRESSES_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_BUILDING_CREATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AddressesBuildingRoot.class);
        });
    }

    public static ErknmData updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithOneEmptyFieldAnyDocumentTypeCode(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Patch (частичное) в addresses с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKT"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(ADDRESSES_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPatchPartialInAddressesWithOneEmptyFieldAnyDocumentTypeCode
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) в addresses с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithOneEmptyFieldId(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Patch (частичное) в addresses с одним пустым полем \"id\"", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKT"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(ADDRESSES_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPatchPartialInAddressesWithOneEmptyFieldId
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) в addresses с одним пустым полем \"id\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithOneEmptyFieldJsonPatch(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Patch (частичное) в addresses с одним пустым полем \"jsonPatch\"", () -> {
            String requestMessage = "{}";
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(ADDRESSES_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPatchPartialInAddressesWithOneEmptyFieldJsonPatch(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) в addresses с одним пустым полем \"jsonPatch\"", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithAllFieldsEmpty(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Patch (частичное) в addresses со всеми пустыми полями", () -> {
            String requestMessage = "{}";
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(ADDRESSES_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPatchPartialInAddressesWithAllFieldsEmpty(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) в addresses со всеми пустыми полями", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfTheGivenTypeFullInAddressesWithAnInvalidRequestBodyFormat(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа (полное) в addresses с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String requestMessage = "()";
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ADDRESSES_CRUD_UPDATE.getUrl() + anyDocumentTypeCode + "/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData addVirtualEntityLogEntriesWithAnEmptyDocumentLogAppendRequestField(int expectedHttpStatusCode) {
        return step("Добавить записи лога виртуальной сущности с пустым полем \"documentLogAppendRequest\"", () -> {
            String requestMessage = "{}";
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_LOG_APPEND.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData updateDocumentDataOfTheSpecifiedTypeViaJsonPutPartialToAddressesWithAnInvalidRequestBodyFormat(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Put (частичное) в addresses c неверным форматом тела запроса", () -> {
            String requestMessage = "()";
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ADDRESSES_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithAnInvalidRequestBodyFormat(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Patch (частичное) в addresses c неверным форматом тела запроса", () -> {
            String requestMessage = "()";
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(ADDRESSES_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatVirtualEntityLogEntriesAreAddedWithAnEmptyDocumentLogAppendRequestField(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что добавляются записи лога виртуальной сущности с пустым полем \"documentLogAppendRequest\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatTheDocumentOfTheSpecifiedTypeFullIsUpdatedInAddressesWithAnIncorrectRequestBodyFormat(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются документ заданного типа (полное) в addresses c неверным форматом тела запроса", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPatchPartialInAddressesWithAnInvalidRequestBodyFormat(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) в addresses c неверным форматом тела запроса", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatTheDocumentOfTheSpecifiedTypeFullIsUpdatedInAddressesWithAnInvalidRequestBodyFormat(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются документ заданного типа (полное) в addresses c неверным форматом тела запроса", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatTheDocumentDataOfTheGivenTypeIsUpdatedViaJsonPutPartialInAddressesWithAnIncorrectRequestBodyFormat(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа заданного типа через JSON Put (частичное) в addresses c неверным форматом тела запроса", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfTheGivenTypeFullInAddressesWithMissingRights(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа (полное) в addresses с недостающими правами", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKT"));
            Response response = givenAuthUser()
                    .body(requestMessage)
                    .put(ADDRESSES_CRUD_UPDATE.getUrl() + anyDocumentTypeCode + "/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData updateDocumentDataOfTheSpecifiedTypeViaJsonPutPartialToAddressesWithMissingRights(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Put (частичное) в addresses с недостающими правами", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKT"));
            Response response = givenAuthUser()
                    .body(requestMessage)
                    .put(ADDRESSES_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithMissingRights(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Patch (частичное) в addresses с недостающими правами", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKT"));
            Response response = givenAuthUser()
                    .body(requestMessage)
                    .patch(ADDRESSES_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatTheDocumentDataOfTheGivenTypeIsUpdatedViaJsonPutPartialInAddressesWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа заданного типа через JSON Put (частичное) в addresses с недостающими правами", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPatchPartialInAddressesWithMissingRights(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Обновить данные документа заданного типа через JSON Patch (частичное) в addresses с недостающими правами", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData addVirtualEntityLogEntriesWithTheGetMethod(int expectedHttpStatusCode) {
        return step("Добавить записи лога виртуальной сущности с методом get", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKT"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .get(ADDRESSES_LOG_APPEND.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData updateDocumentDataOfTheSpecifiedTypeViaJsonPutPartialToAddressesWithTheGetMethod(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Put (частичное) в addresses c методом get", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKT"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .get(ADDRESSES_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithTheGetMethod(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Patch (частичное) в addresses c методом get", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKT"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .get(ADDRESSES_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatVirtualEntityLogEntriesAreAddedWithTheGetMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что добавляются записи лога виртуальной сущности с методом get", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatTheDocumentDataOfTheGivenTypeIsUpdatedViaJsonPutPartialInAddressesWithTheGetMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа заданного типа через JSON Put (частичное) в addresses c методом get", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPatchPartialInAddressesWithTheGetMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) в addresses c методом get", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response getFullLogEntryInformationForDocumentVirtualEntityWithAnEmptyLogIdField(String logId, int httpStatusCode) {
        return step("Получить полную информацию записи лога документа/виртуальной сущности с пустым полем \"logId\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LOG_ROW.getUrl(), logId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeReceiveCompleteInformationAboutTheDocumentVirtualEntityLogEntryWithAnEmptyLogIdField
            (Response response) {
        step("Проверить, что получаем полную информацию записи лога документа/виртуальной сущности с пустым полем \"logId\"", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }

    public static ErknmData updateDocumentDataOfTheSpecifiedTypeViaJsonPutPartialToAddressesWithTwoTypesAnyDocumentTypeCode(String anyDocumentTypeCode, String anyDocumentTypeCodes, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Put (частичное) в addresses с двумя типами \"anyDocumentTypeCode\"", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKT"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ADDRESSES_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "," + anyDocumentTypeCodes + "/" + id + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData updateDocumentDataOfTheGivenTypeViaJsonPatchPartialInAddressesWithTwoTypesAnyDocumentTypeCode(String anyDocumentTypeCode, String anyDocumentTypeCodes, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Patch (частичное) в addresses с двумя типами \"anyDocumentTypeCode\"", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKT"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(ADDRESSES_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "," + anyDocumentTypeCodes + "/" + id + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatTheDocumentDataOfTheGivenTypeIsUpdatedViaJsonPutPartialInAddressesWithTwoTypesAnyDocumentTypeCode
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа заданного типа через JSON Put (частичное) в addresses с двумя типами \"anyDocumentTypeCode\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getFullLogEntryInformationForDocumentVirtualEntityWithMissingRights(String logId, int httpStatusCode) {
        return step("Получить полную информацию записи лога документа/виртуальной сущности с недостающими правами", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LOG_ROW.getUrl(), logId);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPatchPartialInAddressesWithTwoTypesAnyDocumentTypeCode(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) в addresses с двумя типами \"anyDocumentTypeCode\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentDataOfTheGivenTypeViaJsonPutPartialInAddressesWithOneEmptyFieldAnyDocumentTypeCode(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Put (частичное) в addresses с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKT"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ADDRESSES_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveCompleteInformationAboutTheDocumentVirtualEntityLogEntryWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем полную информацию записи лога документа/виртуальной сущности с недостающими правами", () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPutPartialInAddressesWithOneEmptyFieldAnyDocumentTypeCode
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа заданного типа через JSON Put (частичное) в addresses с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getFullLogEntryInformationForDocumentVirtualEntityWithThePostMethod(String logId, int httpStatusCode) {
        return step("Получить полную информацию записи лога документа/виртуальной сущности с методом post", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LOG_ROW.getUrl(), logId);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData updateDocumentOfTheGivenTypeFullInAddressesWithOneEmptyFieldAnyDocumentTypeCode(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа (полное) в addresses с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKT"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ADDRESSES_CRUD_UPDATE.getUrl() + anyDocumentTypeCode + "/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveCompleteInformationAboutTheDocumentVirtualEntityLogEntryWithThePostMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем полную информацию записи лога документа/виртуальной сущности с методом post", () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatTheDocumentOfTheSpecifiedTypeFullIsUpdatedInAddressesWithMissingRights(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются документ заданного типа (полное) в addresses с недостающими правами", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatTheDocumentOfTheSpecifiedTypeFullIsUpdatedInAddressesWithOneEmptyFieldAnyDocumentTypeCode
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются документ заданного типа (полное) в addresses с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfTheGivenTypeFullInAddressesWithTheGetMethod(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа (полное) в addresses c методом get", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKT"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .get(ADDRESSES_CRUD_UPDATE.getUrl() + anyDocumentTypeCode + "/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatTheDocumentOfTheSpecifiedTypeFullIsUpdatedInAddressesWithTheGetMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются документ заданного типа (полное) в addresses c методом get", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentDataOfTheGivenTypeViaJsonPutPartialInAddressesWithOneEmptyFieldId(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Put (частичное) в addresses с одним пустым полем \"id\"", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKT"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ADDRESSES_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPutPartialInAddressesWithOneEmptyFieldId(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа заданного типа через JSON Put (частичное) в addresses с одним пустым полем \"id\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfTheGivenTypeFullInAddressesWithTwoTypesAnyDocumentTypeCode(String anyDocumentTypeCode, String anyDocumentTypeCodes, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа (полное) в addresses с двумя типами \"anyDocumentTypeCode\"", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKT"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ADDRESSES_CRUD_UPDATE.getUrl() + anyDocumentTypeCode + "," + anyDocumentTypeCodes + "/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData updateDocumentOfTheGivenTypeFullInAddressesWithOneEmptyFieldId(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа (полное) в addresses с одним пустым полем \"id\"", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKT"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ADDRESSES_CRUD_UPDATE.getUrl() + anyDocumentTypeCode + "/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }


    public static void checkThatTheDocumentOfTheSpecifiedTypeFullIsUpdatedInAddressesWithTwoTypesAnyDocumentTypeCode
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются документ заданного типа (полное) в addresses с двумя типами \"anyDocumentTypeCode\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithOneEmptyFieldAnyDocumentTypeCode(String anyDocumentTypeCode, String
            docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа в addresses с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String url = String.format("%s/%s/%s/%s/", ADDRESSES_LOG.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfCertainTypeInAddressesWithOneEmptyFieldAnyDocumentTypeCode
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа в addresses с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static RolesList.RolesListItem[] getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithOneEmptyFieldDocId(String anyDocumentTypeCode, String
            docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа в addresses с одним пустым полем \"docId\"", () -> {
            String url = String.format("%s/%s/%s/%s/", ADDRESSES_LOG.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RolesList.RolesListItem[].class);
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfCertainTypeInAddressesWithOneEmptyFieldDocId(RolesList.RolesListItem[] document) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа в addresses с одним пустым полем \"docId\"", () -> {
            assertThat(document).isEqualTo(new RolesList.RolesListItem[0]);
        });
    }

    public static ErknmData getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithOneEmptyFieldSort(String anyDocumentTypeCode, String
            docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа в addresses с одним пустым полем \"sort\"", () -> {
            String url = String.format("%s/%s/%s/%s/", ADDRESSES_LOG.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfCertainTypeInAddressesWithOneEmptyFieldSort(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа в addresses с одним пустым полем \"sort\"", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatTheDocumentOfTheSpecifiedTypeFullIsUpdatedInAddressesWithOneEmptyFieldId
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются документ заданного типа (полное) в addresses с одним пустым полем \"id\"", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getFullLogEntryInformationForDocumentVirtualEntityWithTwoLogId(String logId, String logIds, int httpStatusCode) {
        return step("Получить полную информацию записи лога документа/виртуальной сущности с двумя \"logId\"", () -> {
            String url = String.format("%s/%s/%s/", ADDRESSES_LOG_ROW.getUrl(), logId, logIds);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithAllFieldsEmpty(String anyDocumentTypeCode, String
            docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа в addresses со всеми пустыми полями", () -> {
            String url = String.format("%s/%s/%s/%s/", ADDRESSES_LOG.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveCompleteInformationAboutTheDocumentVirtualEntityLogEntryWithTwoLogId
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем полную информацию записи лога документа/виртуальной сущности с двумя \"logId\"", () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentDataOfTheGivenTypeViaJsonPutPartialInAddressesWithOneEmptyFieldJsonPatch(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Put (частичное) в addresses с одним пустым полем \"jsonPatch\"", () -> {
            String requestMessage = "{}";
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ADDRESSES_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPutPartialInAddressesWithOneEmptyFieldJsonPatch(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа заданного типа через JSON Put (частичное) в addresses с одним пустым полем \"jsonPatch\"", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response getTheNumberOfDocumentsOfGivenTypeWithSingleAnyDocumentTypeCodeField(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов заданного типа с одним полем \"anyDocumentTypeCode\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_CRUD_COUNT.getUrl(), anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static ErknmData updateDocumentOfTheGivenTypeFullInAddressesWithOneEmptyFieldJson(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа (полное) в addresses с одним пустым полем \"json\"", () -> {
            String requestMessage = "[]";
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ADDRESSES_CRUD_UPDATE.getUrl() + anyDocumentTypeCode + "/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveTheNumberOfDocumentsOfGivenTypeWithOneAnyDocumentTypeCodeField
            (Response response) {
        step("Проверить, что получаем количество документов заданного типа с одним полем \"anyDocumentTypeCode\"", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }

    public static ErknmData updateDocumentDataOfTheGivenTypeViaJsonPutPartialInAddressesWithAllFieldsEmpty(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Put (частичное) в addresses со всеми пустыми полями", () -> {
            String requestMessage = "{}";
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ADDRESSES_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatTheDocumentOfTheSpecifiedTypeFullIsUpdatedInAddressesWithOneEmptyFieldJson
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются документ заданного типа (полное) в addresses с одним пустым полем \"json\"", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatTheDocumentDataOfTheSpecifiedTypeIsUpdatedViaJsonPutPartialInAddressesWithAllFieldsEmpty(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа заданного типа через JSON Put (частичное) в addresses со всеми пустыми полями", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getMessage()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response getTheNumberOfDocumentsOfGivenTypeWithTwoTypesAnyDocumentTypeCode(String anyDocumentTypeCode, String anyDocumentTypeCodes, int httpStatusCode) {
        return step("Получить количество документов заданного типа с двумя типами \"anyDocumentTypeCode\"", () -> {
            String url = String.format("%s/%s/%s/", ADDRESSES_CRUD_COUNT.getUrl(), anyDocumentTypeCode, anyDocumentTypeCodes);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static ErknmData updateDocumentOfTheGivenTypeFullInAddressesWithAllFieldsEmpty(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа (полное) в addresses со всеми пустыми полями", () -> {
            String requestMessage = "[]";
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ADDRESSES_CRUD_UPDATE.getUrl() + anyDocumentTypeCode + "/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveTheNumberOfDocumentsOfGivenTypeWithTwoTypesAnyDocumentTypeCode(Response response) {
        step("Проверить, что получаем количество документов заданного типа с двумя типами \"anyDocumentTypeCode\"", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }

    public static void checkThatTheDocumentOfTheSpecifiedTypeFullIsUpdatedInAddressesWithAllFieldsEmpty
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются документ заданного типа (полное) в addresses со всеми пустыми полями", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getTheNumberOfDocumentsOfGivenTypeWithMissingPermissions(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов заданного типа с недостающими правами", () -> {
            String url = String.format("%s/%s/", ADDRESSES_CRUD_COUNT.getUrl(), anyDocumentTypeCode);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfCertainTypeInAddressesWithAllFieldsEmpty
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа в addresses со всеми пустыми полями", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentTypeDescriptionFromSpecialCharacters(String anyDocumentTypeCode, int expectedHttpStatusCode) {
        return step("Получить описание типа документа из спецсимволов", () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_DOCUMENT_TYPES.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithMissingRights(String anyDocumentTypeCode, String
            docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа в addresses с недостающими правами", () -> {
            String url = String.format("%s/%s/%s/%s/", ADDRESSES_LOG.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }
    public static void checkThatWeAreGettingDocumentTypeDescriptionFromSpecialCharacters(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем описание типа документа из спецсимволов" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }
    public static void verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfCertainTypeInAddressesWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа в addresses с недостающими правами", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentTypeDescriptionWithMissingRights(String anyDocumentTypeCode, int expectedHttpStatusCode) {
        return step("Получить описание типа \"BUILDING\" документа с недостающими правами", () -> {
            Response response = givenAuthUser()
                    .get(ADDRESSES_DOCUMENT_TYPES.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeAreGettingDocumentTypeDescriptionWithMissingRights(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем описание типа \"BUILDING\" документа с недостающими правами" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentTypeDescriptionWithThePostMethod(String anyDocumentTypeCode, int expectedHttpStatusCode) {
        return step("Получить описание типа документа с методом post", () -> {
            Response response = givenServiceUser()
                    .post(ADDRESSES_DOCUMENT_TYPES.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeAreGettingDocumentTypeDescriptionWithThePostMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем описание типа документа с методом post" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response getDescriptionOfTheDocumentTypeLand(String anyDocumentTypeCode, int expectedHttpStatusCode) {
        return step("Получить описание типа документа \"LAND\"", () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_DOCUMENT_TYPES.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response getDescriptionOfTheDocumentTypeAddress(String anyDocumentTypeCode, int expectedHttpStatusCode) {
        return step("Получить описание типа документа \"ADDRESS\"", () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_DOCUMENT_TYPES.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static ErknmData getDescriptionsOfAllDocumentTypesWithMissingPermissions(int expectedHttpStatusCode) {
        return step("Получить описания всех типов документов с недостающими правами", () -> {
            Response response = givenAuthUser()
                    .get(ADDRESS_DOCUMENT_TYPES_ALL.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveDescriptionOfAllTypesOfDocumentsWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем описание всех типов документов с недостающими правами" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDescriptionsOfAllDocumentTypesWithThePostMethod(int expectedHttpStatusCode) {
        return step("Получить описания всех типов документов с методом post", () -> {
            Response response = givenServiceUser()
                    .post(ADDRESS_DOCUMENT_TYPES_ALL.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveDescriptionOfAllTypesOfDocumentsWithThePostMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем описание всех типов документов с методом post" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response importRecordsFromSpecificFileWithOneFileNameField(String fileName, String number, int expectedHttpStatusCode) {
        return step("Импорт записей из конкретного файла c одним полем \"fileName\"", () -> {
            String url = String.format("%s/%s?fileName=%s", ADDRESS_END_IMPORT.getUrl(), number, fileName);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }


    public static ErknmData getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithThePostMethod(String anyDocumentTypeCode, String
            docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа в addresses с методом post", () -> {
            String url = String.format("%s/%s/%s/%s/", ADDRESSES_LOG.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfCertainTypeInAddressesWithThePostMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа в addresses с методом post", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAddressesWithTwoTypesAnyDocumentTypeCode(String anyDocumentTypeCode, String anyDocumentTypeCodes, String
            docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа в addresses с двумя типами \"anyDocumentTypeCode\"", () -> {
            String url = String.format("%s/%s/%s/%s/%s/", ADDRESSES_LOG.getUrl(), docId, anyDocumentTypeCode, anyDocumentTypeCodes, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeAreImportingRecordsFromSpecificFileWithOneFileNameField(Response response) {
        step("Проверить, что получаем импорт записей из конкретного файла c одним полем \"fileName\"", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfCertainTypeInAddressesWithTwoTypesAnyDocumentTypeCode(Response response) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа в addresses с двумя типами \"anyDocumentTypeCode\"", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }

    public static RolesList.RolesListItem[] getDocumentLogEntriesAndVirtualEntitiesWithTheSameIdInAddressesWithOneEmptyDocIdField(String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с одним пустым полем \"docId\"", () -> {
            String url = String.format("%s/%s/%s/%s/", ADDRESSES_LOG.getUrl(), docId, "allTypes", sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RolesList.RolesListItem[].class);
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentsAndVirtualEntitiesWithTheSameIdInAddressesWithOneEmptyDocIdField(RolesList.RolesListItem[] document) {
        step("Проверить, что получаем записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с одним пустым полем \"docId\"", () -> {
            assertThat(document).isEqualTo(new RolesList.RolesListItem[0]);
        });
    }

    public static ErknmData getDocumentLogEntriesAndVirtualEntitiesWithTheSameIdInAddressesWithOneEmptySortField(String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с одним пустым полем \"sort\"", () -> {
            String url = String.format("%s/%s/%s/%s/", ADDRESSES_LOG.getUrl(), docId, "allTypes", sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentsAndVirtualEntitiesWithTheSameIdInAddressesWithOneEmptySortField(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с одним пустым полем \"sort\"", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentLogEntriesAndVirtualEntitiesWithTheSameIdInAddressesWithAllFieldsEmpty(String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа и виртуальных сущностей с тем же идентификатором в addresses со всеми пустыми полями", () -> {
            String url = String.format("%s/%s/%s/%s/", ADDRESSES_LOG.getUrl(), docId, "allTypes", sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentsAndVirtualEntitiesWithTheSameIdInAddressesWithAllFieldsEmpty(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа и виртуальных сущностей с тем же идентификатором в addresses со всеми пустыми полями", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentLogEntriesAndVirtualEntitiesWithTheSameIdInAddressesWithMissingRights(String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с недостающими правами", () -> {
            String url = String.format("%s/%s/%s/%s/", ADDRESSES_LOG.getUrl(), docId, "allTypes", sort);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveTheNumberOfDocumentsOfGivenTypeWithMissingRights(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем количество документов заданного типа с недостающими правами", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentsAndVirtualEntitiesWithTheSameIdInAddressesWithMissingRights(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с недостающими правами", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getTheNumberOfDocumentsOfGivenTypeWithThePostMethod(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов заданного типа с методом post", () -> {
            String url = String.format("%s/%s/", ADDRESSES_CRUD_COUNT.getUrl(), anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getDocumentLogEntriesAndVirtualEntitiesWithTheSameIdInAddressesWithThePostMethod(String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с методом post", () -> {
            String url = String.format("%s/%s/%s/%s/", ADDRESSES_LOG.getUrl(), docId, "allTypes", sort);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveTheNumberOfDocumentsOfGivenTypeWithThePostMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем количество документов заданного типа с методом post", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentsAndVirtualEntitiesWithTheSameIdInAddressesWithThePostMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с методом post", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getTheNumberOfDocumentsOfGivenTypeFromSpecialCharacters(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов заданного типа из спецсимволов", () -> {
            String url = String.format("%s/%s/", ADDRESSES_CRUD_COUNT.getUrl(), anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveTheNumberOfDocumentsOfGivenTypeFromSpecialCharacters
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем количество документов заданного типа из спецсимволов", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithMissingPermissions(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Проверить, что получаем документы заданного типа по массиву идентификаторов с недостающими правами", () -> {
            String url = String.format("%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FETCH_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveDocumentsOfTheSpecifiedTypeByTheArrayOfIdentifiersWithMissingRights(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы заданного типа по массиву идентификаторов с недостающими правами", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithTheGetMethod(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Проверить, что получаем документы заданного типа по массиву идентификаторов с методом get", () -> {
            String url = String.format("%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FETCH_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static Response getTheNumberOfDocumentsOfGivenTypeAddress(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов заданного типа \"ADDRESS\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_CRUD_COUNT.getUrl(), anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeReceiveDocumentsOfTheSpecifiedTypeByTheArrayOfIdentifiersWithTheGetMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы заданного типа по массиву идентификаторов с методом get", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentsOfGivenTypeByAnArrayOfIdentifiersFromSpecialCharacters(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить документы заданного типа по массиву идентификаторов из спецсимволов", () -> {
            String url = String.format("%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FETCH_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static Response getDocumentLogEntriesAndVirtualEntitiesWithTheSameIdInAddressesWithTwoTypesOfDocId(String docId, String docIds, String sort, int httpStatusCode) {
        return step("Получить записи лога документа и виртуальных сущностей с тем же идентификатором в addressesс двумя типами \"docId\"", () -> {
            String url = String.format("%s/%s/%s/%s/%s/", ADDRESSES_LOG.getUrl(), docId, docIds, "allTypes", sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeReceiveTheNumberOfDocumentsOfGivenTypeAddress(Response response) {
        step("Проверить, что получаем количество документов заданного типа \"ADDRESS\"", () -> {
            Assertions.assertThat(response)
                    .as("В ответе должно приходить числовое значение")
                    .isNotNull();
        });
    }

    public static Response getTheNumberOfDocumentsOfGivenTypeLand(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов заданного типа \"LAND\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_CRUD_COUNT.getUrl(), anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeReceiveTheNumberOfDocumentsOfGivenTypeLand(Response response) {
        step("Проверить, что получаем количество документов заданного типа \"LAND\"", () -> {
            Assertions.assertThat(response)
                    .as("В ответе должно приходить числовое значение")
                    .isNotNull();
        });
    }

    public static ErknmData getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithOneFieldAnyDocumentTypeCode(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить документы заданного типа по массиву идентификаторов с одним полем \"anyDocumentTypeCode\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FETCH_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveDocumentsOfTheSpecifiedTypeByTheArrayOfIdentifiersFromSpecialCharacters
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы заданного типа по массиву идентификаторов из спецсимволов", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatWeReceiveDocumentsOfGivenTypeByAnArrayOfIdentifiersWithOneFieldAnyDocumentTypeCode
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы заданного типа по массиву идентификаторов с одним полем \"anyDocumentTypeCode\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithTheTypeAddress(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить документы заданного типа по массиву идентификаторов с типом \"ADDRESS\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FETCH_ADDRESS_REQUEST"));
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

    public static RolesList.RolesListItem[] getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithOneFieldIds(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить документы заданного типа по массиву идентификаторов с одним полем \"ids\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = "[]";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RolesList.RolesListItem[].class);
        });
    }

    public static Response getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithTheTypeLand(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Проверить, что получаем документы заданного типа по массиву идентификаторов с типом \"LAND\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FETCH_LAND_REQUEST"));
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

    public static void checkThatWeReceiveDocumentsOfGivenTypeByAnArrayOfIdentifiersWithOneIdsField(RolesList.RolesListItem[] document) {
        step("Проверить, что получаем документы заданного типа по массиву идентификаторов с одним полем \"ids\"", () -> {
            assertThat(document).isEqualTo(new RolesList.RolesListItem[0]);
        });
    }

    public static ErknmData getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithAllFieldsEmpty(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить документы заданного типа по массиву идентификаторов со всеми пустыми полями", () -> {
            String url = String.format("%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = "[]";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getDocumentOfGivenTypeByIdWithOneFieldAnyDocumentTypeCode(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Получить документ заданного типа по идентификатору с одним полем \"anyDocumentTypeCode\"", () -> {
            String url = String.format("%s/%s/%s/", ADDRESSES_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveDocumentOfTheSpecifiedTypeByIdentifierWithOneFieldAnyDocumentTypeCode
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ заданного типа по идентификатору с одним полем \"anyDocumentTypeCode\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatWeReceiveDocumentsOfGivenTypeByAnArrayOfIdentifiersWithAllFieldsEmpty
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы заданного типа по массиву идентификаторов со всеми пустыми полями", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentOfGivenTypeByIdWithOneFieldId(String anyDocumentTypeCode, String id,
                                                                     int httpStatusCode) {
        return step("Получить документ заданного типа по идентификатору с одним полем \"id\"", () -> {
            String url = String.format("%s/%s/%s/", ADDRESSES_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithTwoTypesAnyDocumentTypeCode
            (String anyDocumentTypeCode, String anyDocumentTypeCodes, int httpStatusCode) {
        return step("Получить документы заданного типа по массиву идентификаторов с двумя типами \"anyDocumentTypeCode\"", () -> {
            String url = String.format("%s/%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode, anyDocumentTypeCodes);
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FETCH_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveDocumentOfTheSpecifiedTypeByIdentifierWithOneFieldId(ErknmData
                                                                                                      errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ заданного типа по идентификатору с одним полем \"id\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatWeReceiveDocumentsOfGivenTypeByAnArrayOfIdentifiersWithTwoTypesAnyDocumentTypeCode
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы заданного типа по массиву идентификаторов с двумя типами \"anyDocumentTypeCode\"", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentOfGivenTypeByIdWithAllFieldsEmpty(String
                                                                                 anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Получить документ заданного типа по идентификатору со всеми пустыми полями", () -> {
            String url = String.format("%s/%s/%s/", ADDRESSES_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getDocumentsOfGivenTypeByAnArrayOfIdentifiersWithAnInvalidRequestBodyFormat
            (String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить документы заданного типа по массиву идентификаторов c неверным форматом тела запроса", () -> {
            String url = String.format("%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = "{}";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveDocumentOfTheSpecifiedTypeByIdentifierWithAllFieldsEmpty
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ заданного типа по идентификатору со всеми пустыми полями", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response getDocumentOfGivenTypeByIdWithTwoTypesAnyDocumentTypeCode
            (String anyDocumentTypeCode, String anyDocumentTypeCodes, String id,
             int httpStatusCode) {
        return step("Получить документ заданного типа по идентификатору с двумя типами \"anyDocumentTypeCode\"", () -> {
            String url = String.format("%s/%s/%s/%s/", ADDRESSES_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, anyDocumentTypeCodes, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeReceiveDocumentOfTheSpecifiedTypeByIdentifierWithTwoTypesAnyDocumentTypeCode
            (Response response) {
        step("Проверить, что получаем документ заданного типа по идентификатору с двумя типами \"anyDocumentTypeCode\"", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }

    public static void checkThatWeReceiveDocumentsOfGivenTypeByAnArrayOfIdentifiersWithAnInvalidRequestBodyFormat
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы заданного типа по массиву идентификаторов c неверным форматом тела запроса", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentsAndVirtualEntitiesWithTheSameIdInAddressesWithTwoTypesOfDocId
            (Response response) {
        step("Проверить, что получаем записи лога документа и виртуальных сущностей с тем же идентификатором в addresses с двумя типами \"docId\"", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }


    public static Response getLandDocumentWithOneEmptyIdField(String id, int httpStatusCode) {
        return step("Получить документ land с одним пустым полем \"id\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LAND_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response importRecordsFromSpecificFileWithOneNumberField(String fileName, String number, int expectedHttpStatusCode) {
        return step("Импорт записей из конкретного файла c одним пустым полем \"number\"", () -> {
            String url = String.format("%s/%s?fileName=%s", ADDRESS_END_IMPORT.getUrl(), number, fileName);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeReceiveLandDocumentWithOneEmptyIdField(Response response) {
        step("Проверить, что получаем документ land с одним пустым полем \"id\"", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }

    public static void checkThatTheImportOfRecordsComesFromSpecificFileWithOneNumberField(Response response) {
        step("Проверить, что приходит импорт записей из конкретного файла c одним полем \"number\"", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }

    public static Response getLandDocumentWithTwoId(String id, String ids, int httpStatusCode) {
        return step("Получить документ land c двумя \"id\"", () -> {
            String url = String.format("%s/%s/%s/", ADDRESSES_LAND_ID.getUrl(), id, ids);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response importRecordsFromSpecificFileWithAllFieldsEmpty(String fileName, String number, int expectedHttpStatusCode) {
        return step("Импорт записей из конкретного файла со всеми пустыми полями", () -> {
            String url = String.format("%s/%s?fileName=%s", ADDRESS_END_IMPORT.getUrl(), number, fileName);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeReceiveLandDocumentWithTwoId(Response response) {
        step("Проверить, что получаем документ land c двумя \"id\"", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }

    public static void checkThatTheImportOfRecordsComesFromSpecificFileWithAllFieldsEmpty(Response response) {
        step("Проверить, что приходит импорт записей из конкретного файла со всеми пустыми полями", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }

    public static ErknmData getLandDocumentFromSpecialCharacters(String id, int httpStatusCode) {
        return step("Получить документ land из спецсимволов", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LAND_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData importRecordsFromSpecificFileWithTwoFilesFileName(String fileName, String fileNames, String number, int expectedHttpStatusCode) {
        return step("Импорт записей из конкретного файла с двумя файлами \"fileName\"", () -> {
            String url = String.format("%s/%s?fileName=%s,%s", ADDRESS_END_IMPORT.getUrl(), number, fileName, fileNames);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData importRecordsFromSpecificFileFromSpecialCharacters(String fileName, String number, int expectedHttpStatusCode) {
        return step("Импорт записей из конкретного файла из спецсимволов", () -> {
            String url = String.format("%s/%s?fileName=%s", ADDRESS_END_IMPORT.getUrl(), number, fileName);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatTheImportOfRecordsComesFromSpecificFileFromSpecialCharacters(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что приходит импорт записей из конкретного файла из спецсимволов" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData importRecordsFromSpecificFileWithMissingRights(String fileName, String number, int expectedHttpStatusCode) {
        return step("Импорт записей из конкретного файла с недостающими правами", () -> {
            String url = String.format("%s/%s?fileName=%s", ADDRESS_END_IMPORT.getUrl(), number, fileName);
            Response response = givenAuthUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatTheImportOfRecordsComesFromSpecificFileWithTwoFilesFileName(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что приходит импорт записей из конкретного файла с двумя файлами \"fileName\"" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatTheImportOfRecordsComesFromSpecificFileWithMissingRights(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что приходит импорт записей из конкретного файла с недостающими правами" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData importRecordsFromSpecificFileWithTheGetMethod(String fileName, String number, int expectedHttpStatusCode) {
        return step("Импорт записей из конкретного файла с методом get", () -> {
            String url = String.format("%s/%s?fileName=%s", ADDRESS_END_IMPORT.getUrl(), number, fileName);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getDocumentOfGivenTypeByIdFromSpecialCharacters
            (String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Получить документ заданного типа по идентификатору из спецсимволов", () -> {
            String url = String.format("%s/%s/%s/", ADDRESSES_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveLandDocumentFromSpecialCharacters(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ land из спецсимволов" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }


    public static Response updateLandDocumentDataWithOneEmptyIdField(String id, int httpStatusCode) {
        return step("Обновить данные документа land с одним пустым полем \"id\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LAND.getUrl(), id);
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_ADDRESS_CREATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheImportOfRecordsComesFromSpecificFileWithTheGetMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что приходит импорт записей из конкретного файла с методом get" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData importAllRecordsWithOneEmptyFileNameField(String fileName,
                                                                      int expectedHttpStatusCode) {
        return step("Импорт всех записей c одним пустым полем \"fileName\"", () -> {
            String url = String.format("%s?fileName=%s", ADDRESS_END_IMPORT_ALL.getUrl(), fileName);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData importAllRecordsWithTwoFilesFileName(String fileName, String fileNames,
                                                                 int expectedHttpStatusCode) {
        return step("Импорт всех записей с двумя файлами \"fileName\"", () -> {
            String url = String.format("%s?fileName=%s,%s", ADDRESS_END_IMPORT_ALL.getUrl(), fileName, fileNames);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatAllRecordsAreReceivedWithOneEmptyFileNameField(ErknmData errorMessage, String
            expectedErrorUserMessage) {
        step("Проверить, что приходят все записи c одним пустым полем \"fileName\"" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatWeReceiveDocumentOfTheSpecifiedTypeByIdentifierFromSpecialCharacters
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ заданного типа по идентификатору из спецсимволов", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getLandDocumentWithMissingRights(String id, int httpStatusCode) {
        return step("Получить документ land с недостающими правами", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LAND_ID.getUrl(), id);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatAllRecordsAreReceivedWithTwoFilesFileName(ErknmData errorMessage, String
            expectedErrorUserMessage) {
        step("Проверить, что приходят все записи с двумя файлами \"fileName\"" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData importAllRecordsFromSpecialCharacters(String fileName, int expectedHttpStatusCode) {
        return step("Импорт всех записей из спецсимволов", () -> {
            String url = String.format("%s?fileName=%s", ADDRESS_END_IMPORT_ALL.getUrl(), fileName);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatAllRecordsAreReceivedFromSpecialCharacters(ErknmData errorMessage, String
            expectedErrorUserMessage) {
        step("Проверить, что приходят все записи из спецсимволов" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData importAllRecordsWithMissingRights(String fileName, int expectedHttpStatusCode) {
        return step("Импорт всех записей с недостающими правами", () -> {
            String url = String.format("%s?fileName=%s", ADDRESS_END_IMPORT_ALL.getUrl(), fileName);
            Response response = givenAuthUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getDocumentOfGivenTypeByIdWithMissingRights(String anyDocumentTypeCode, String id,
                                                                        int httpStatusCode) {
        return step("Получить документ заданного типа по идентификатору с недостающими правами", () -> {
            String url = String.format("%s/%s/%s/", ADDRESSES_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveLandDocumentWithMissingRights(ErknmData errorMessage, String
            expectedErrorUserMessage) {
        step("Проверить, что получаем документ land с недостающими правами" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatAllRecordsAreReceivedWithMissingRights(ErknmData errorMessage, String
            expectedErrorUserMessage) {
        step("Проверить, что приходят все записи с недостающими правами" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatWeReceiveDocumentOfTheSpecifiedTypeByIdentifierWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ заданного типа по идентификатору с недостающими правами", () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getLandDocumentWithThePostMethod(String id, int httpStatusCode) {
        return step("Получить документ land с методом post", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LAND_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData importAllRecordsWithTheGetMethod(String fileName, int expectedHttpStatusCode) {
        return step("Импорт всех записей с методом get", () -> {
            String url = String.format("%s?fileName=%s", ADDRESS_END_IMPORT_ALL.getUrl(), fileName);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getDocumentOfGivenTypeByIdWithThePostMethod(String anyDocumentTypeCode, String id,
                                                                        int httpStatusCode) {
        return step("Получить документ заданного типа по идентификатору с методом post", () -> {
            String url = String.format("%s/%s/%s/", ADDRESSES_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveLandDocumentWithThePostMethod(ErknmData errorMessage, String
            expectedErrorUserMessage) {
        step("Проверить, что получаем документ land с методом post" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatWeReceiveDocumentOfTheSpecifiedTypeByIdentifierWithThePostMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ заданного типа по идентификатору с методом post", () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response deleteLandDocumentWithOneEmptyIdField(String id, int httpStatusCode) {
        return step("Удалить документ land с одним пустым полем \"id\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LAND.getUrl(), id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatTheLandDocumentDataIsUpdatedWithOneEmptyIdField(Response response) {
        step("Проверить, что обновляются данные документа land с одним пустым полем \"id\"", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }

    public static Response getDocumentOfGivenTypeByIdWithTheTypeAddress(String
                                                                                anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Получить документ заданного типа по идентификатору с типом \"ADDRESS\"", () -> {
            String url = String.format("%s/%s/%s/", ADDRESSES_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void makeSureWeDeleteTheLandDocumentWithOneEmptyIdField(Response response) {
        step("Проверить, что удаляем документ land с одним пустым полем \"id\"", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }

    public static ErknmData updateLandDocumentDataWithOneEmptyJsonPatchField(String id,
                                                                             int httpStatusCode) {
        return step("Обновить данные документа land с одним пустым полем \"jsonPatch\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LAND.getUrl(), id);
            String requestBody = "{}";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static Response deleteLandDocumentWithTwoId(String id, String ids, int httpStatusCode) {
        return step("Удалить документ land c двумя \"id\"", () -> {
            String url = String.format("%s/%s/%s/", ADDRESSES_LAND.getUrl(), id, ids);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDocumentOfGivenTypeByIdWithTheTypeLand(String anyDocumentTypeCode, String
            id, int httpStatusCode) {
        return step("Получить документ заданного типа по идентификатору с типом \"LAND\"", () -> {
            String url = String.format("%s/%s/%s/", ADDRESSES_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void makeSureWeDeleteTheLandDocumentWithTwoId(Response response) {
        step("Проверить, что удаляем документ land c двумя \"id\"", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }

    public static ErknmData deleteLandDocumentFromSpecialCharacters(String id,
                                                                    int httpStatusCode) {
        return step("Удалить документ land из спецсимволов", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LAND.getUrl(), id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheLandDocumentDataIsUpdatedWithOneEmptyJsonPatchField(ErknmData
                                                                                                errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа land с одним пустым полем \"jsonPatch\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getPageByPageDocumentsOfGivenTypeWithOneAnyDocumentTypeCodeField
            (String anyDocumentTypeCode, String pageNum,
             String pageSize, int httpStatusCode) {
        return step("Получить постранично документы заданного типа с одним полем \"anyDocumentTypeCode\"", () -> {
            String url = String.format("%s/%s/%s/%s/%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum/", pageNum, "/pageSize/", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void makeSureWeDeleteTheLandDocumentFromSpecialCharacters(ErknmData
                                                                                    errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляем документ land из спецсимволов" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response updateLandDocumentDataWithAllFieldsEmpty(String id,
                                                                    int httpStatusCode) {
        return step("Обновить данные документа land со всеми пустыми полями", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LAND.getUrl(), id);
            String requestBody = "{}";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeReceivePageByPageDocumentsOfGivenTypeWithOneAnyDocumentTypeCodeField
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем постранично документы заданного типа с одним полем \"anyDocumentTypeCode\"", () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData deleteLandDocumentWithMissingRights(String id,
                                                                int httpStatusCode) {
        return step("Удалить документ land с недостающими правами", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LAND.getUrl(), id);
            Response response = givenAuthUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getPageByPageDocumentsOfGivenTypeWithOnePageNumField(String
                                                                                         anyDocumentTypeCode, String pageNum,
                                                                                 String pageSize, int httpStatusCode) {
        return step("Получить постранично документы заданного типа с одним полем \"pageNum\"", () -> {
            String url = String.format("%s/%s/%s/%s/%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum/", pageNum, "/pageSize/", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceivePageByPageDocumentsOfGivenTypeWithOnePageNumField
            (ErknmData
                     errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем постранично документы заданного типа с одним полем \"pageNum\"", () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getPageByPageDocumentsOfGivenTypeWithOnePageSizeField
            (String anyDocumentTypeCode, String pageNum,
             String pageSize, int httpStatusCode) {
        return step("Получить постранично документы заданного типа с одним полем \"pageSize\"", () -> {
            String url = String.format("%s/%s/%s/%s/%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum/", pageNum, "/pageSize/", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceivePageByPageDocumentsOfGivenTypeWithOnePageSizeField
            (ErknmData
                     errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем постранично документы заданного типа с одним полем \"pageSize\"", () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getPageByPageDocumentsOfGivenTypeWithAllFieldsEmpty(String
                                                                                        anyDocumentTypeCode, String pageNum,
                                                                                String pageSize, int httpStatusCode) {
        return step("Получить постранично документы заданного типа со всеми пустыми полями", () -> {
            String url = String.format("%s/%s/%s/%s/%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum/", pageNum, "/pageSize/", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceivePageByPageDocumentsOfGivenTypeWithAllFieldsEmpty
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем постранично документы заданного типа со всеми пустыми полями", () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response getPageByPageDocumentsOfGivenTypeWithTwoTypesAnyDocumentTypeCode
            (String anyDocumentTypeCode, String anyDocumentTypeCodes, String pageNum,
             String pageSize, int httpStatusCode) {
        return step("Получить постранично документы заданного типа с двумя типами \"anyDocumentTypeCode\"", () -> {
            String url = String.format("%s/%s/%s/%s/%s/%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode, anyDocumentTypeCodes, "/pageNum/", pageNum, "/pageSize/", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentsAndVirtualEntitiesWithAllFieldsEmpty
            (Response response) {
        step("Проверить, что обновляются данные документа land со всеми пустыми полями", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }


    public static void verifyThatWeReceivePageByPageDocumentsOfGivenTypeWithTwoTypesAnyDocumentTypeCode
            (Response response) {
        step("Проверить, что получаем постранично документы заданного типа с двумя типами \"anyDocumentTypeCode\"", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }

    public static ErknmData updateLandDocumentDataWithTwoId(String id, String
            ids, int httpStatusCode) {
        return step("Обновить данные документа land c двумя \"id\"", () -> {
            String url = String.format("%s/%s,%s", ADDRESSES_LAND.getUrl(), id, ids);
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_ADDRESS_CREATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getPageByPageDocumentsOfGivenTypeFromSpecialCharacters
            (String
                     anyDocumentTypeCode, String pageNum,
             String pageSize, int httpStatusCode) {
        return step("Получить постранично документы заданного типа из спецсимволов", () -> {
            String url = String.format("%s/%s/%s/%s/%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum/", pageNum, "/pageSize/", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }


    public static void verifyThatTheLandDocumentDataIsUpdatedWithTwoId
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа land c двумя \"id\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getMessage()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceivePageByPageDocumentsOfGivenTypeFromSpecialCharacters
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем постранично документы заданного типа из спецсимволов", () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getPageByPageDocumentsOfGivenTypeWithMissingRights
            (String
                     anyDocumentTypeCode, String pageNum,
             String pageSize, int httpStatusCode) {
        return step("Получить постранично документы заданного типа с недостающими правами", () -> {
            String url = String.format("%s/%s/%s/%s/%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum/", pageNum, "/pageSize/", pageSize);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void makeSureWeDeleteTheLandDocumentWithMissingRights
            (ErknmData
                     errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляем документ land с недостающими правами" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateLandDocumentDataFromSpecialCharacters
            (String id, int httpStatusCode) {
        return step("Обновить данные документа land из спецсимволов", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LAND.getUrl(), id);
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_ADDRESS_CREATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceivePageByPageDocumentsOfGivenTypeWithMissingRights
            (ErknmData errorMessage, String
                    expectedErrorUserMessage) {
        step("Проверить, что получаем постранично документы заданного типа с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData deleteLandDocumentWithThePostMethod
            (String id, int httpStatusCode) {
        return step("Удалить документ land с методом post", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LAND.getUrl(), id);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }


    public static void verifyThatTheLandDocumentDataIsUpdatedFromSpecialCharacters
            (ErknmData errorMessage, String
                    expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа land из спецсимволов", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getMessage()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getPageByPageDocumentsOfGivenTypeWithThePostMethod
            (String
                     anyDocumentTypeCode, String pageNum,
             String pageSize, int httpStatusCode) {
        return step("Получить постранично документы заданного типа с методом post", () -> {
            String url = String.format("%s/%s/%s/%s/%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum/", pageNum, "/pageSize/", pageSize);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void makeSureWeDeleteTheLandDocumentWithThePostMethod
            (ErknmData
                     errorMessage, String
                     expectedErrorUserMessage) {
        step("Проверить, что удаляем документ land с методом post" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateLandDocumentDataWithMissingRights
            (String id, int httpStatusCode) {
        return step("Обновить данные документа land с недостающими правами", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LAND.getUrl(), id);
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_ADDRESS_CREATE_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceivePageByPageDocumentsOfGivenTypeWithThePostMethod
            (ErknmData errorMessage, String
                    expectedErrorUserMessage) {
        step("Проверить, что получаем постранично документы заданного типа с методом post" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }


    public static Response getPageByPageDocumentsOfGivenTypeAddress
            (String
                     anyDocumentTypeCode, String pageNum,
             String pageSize,
             int httpStatusCode) {
        return step("Получить постранично документы заданного типа \"ADDRESS\"", () -> {
            String url = String.format("%s/%s/%s/%s/%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum/", pageNum, "/pageSize/", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getPageByPageDocumentsOfGivenTypeLand
            (String
                     anyDocumentTypeCode, String pageNum,
             String pageSize,
             int httpStatusCode) {
        return step("Получить постранично документы заданного типа \"LAND\"", () -> {
            String url = String.format("%s/%s/%s/%s/%s/%s/", ADDRESSES_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum/", pageNum, "/pageSize/", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static ErknmData searchForDocumentsOfGivenTypeByJsonNodesWithSingleAnyDocumentTypeCodeField
            (String anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Поиск документов заданного типа по узлам JSON с одним полем \"anyDocumentTypeCode\"", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatAllRecordsAreReceivedWithTheGetMethod
            (ErknmData errorMessage, String
                    expectedErrorUserMessage) {
        step("Проверить, что приходят все записи с методом get" + expectedErrorUserMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentsOfGivenTypeByJsonNodesWithOneFieldAnyDocumentTypeCode
            (ErknmData errorMessage, String
                    expectedErrorUserMessage) {
        step("Проверить, что получаем поиск документов заданного типа по узлам JSON с одним полем \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentsOfGivenTypeByJsonNodesWithSingleQueryNode
            (String
                     anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Поиск документов заданного типа по узлам JSON с одним полем \"queryNode\"", () -> {
            String requestMessage = "{}";
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentsOfGivenTypeByJsonNodesWithOneFieldQueryNode
            (ErknmData errorMessage, String
                    expectedErrorUserMessage) {
        step("Проверить, что получаем поиск документов заданного типа по узлам JSON с одним полем \"queryNode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentsOfGivenTypeByJsonNodesWithAllFieldsEmpty
            (String
                     anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Поиск документов заданного типа по узлам JSON со всеми пустыми полями", () -> {
            String requestMessage = "{}";
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentsOfGivenTypeByJsonNodesWithAllFieldsEmpty
            (ErknmData errorMessage, String
                    expectedErrorUserMessage) {
        step("Проверить, что получаем поиск документов заданного типа по узлам JSON со всеми пустыми полями" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentsOfGivenTypeByJsonNodesWithTwoTypesAnyDocumentTypeCode
            (String anyDocumentTypeCode, String
                    anyDocumentTypeCodes,
             int expectedHttpStatusCode) {
        return step("Поиск документов заданного типа по узлам JSON с двумя типами \"anyDocumentTypeCode\"", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND.getUrl() + anyDocumentTypeCode + "," + anyDocumentTypeCodes)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentsOfGivenTypeByJsonNodesWithTwoTypesAnyDocumentTypeCode
            (ErknmData errorMessage, String
                    expectedErrorUserMessage) {
        step("Проверить, что получаем поиск документов заданного типа по узлам JSON с двумя типами \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentsOfGivenTypeByJsonNodesWithAnInvalidRequestBodyFormat
            (String anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Поиск документов заданного типа по узлам JSON c неверным форматом тела запроса", () -> {
            String requestMessage = "[]";
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentsOfGivenTypeByJsonNodesWithAnInvalidRequestBodyFormat
            (ErknmData errorMessage, String
                    expectedErrorUserMessage) {
        step("Проверить, что получаем поиск документов заданного типа по узлам JSON c неверным форматом тела запроса" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentsOfGivenTypeByJsonNodesFromSpecialCharacters
            (String anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Поиск документов заданного типа по узлам JSON из спецсимволов", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentsOfGivenTypeByJsonNodesFromSpecialCharacters
            (ErknmData errorMessage, String
                    expectedErrorUserMessage) {
        step("Проверить, что получаем поиск документов заданного типа по узлам JSON из спецсимволов" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData createLandDocumentWithOneEmptyDocumentField
            (int httpStatusCode) {
        return step("Создать документ land с одним пустым полем \"document\"", () -> {
            String url = String.format("%s/", ADDRESSES_LAND_CREATE.getUrl());
            String requestBody = "{}";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData searchForDocumentsOfGivenTypeByJsonNodesWithMissingRights
            (String
                     anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Поиск документов заданного типа по узлам JSON с недостающими правами", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatLandDocumentIsCreatedWithOneEmptyDocumentField
            (ErknmData errorMessage, String
                    expectedErrorUserMessage) {
        step("Проверить, что создаётся документ land с одним пустым полем \"document\"", () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentsOfGivenTypeByJsonNodesWithMissingRights
            (ErknmData errorMessage, String
                    expectedErrorUserMessage) {
        step("Проверить, что получаем поиск документов заданного типа по узлам JSON с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentsOfGivenTypeByJsonNodesWithTheGetMethod
            (String
                     anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Поиск документов заданного типа по узлам JSON с методом get", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .get(ADDRESSES_CRUD_FIND.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentsOfGivenTypeByJsonNodesWithTheGetMethod
            (ErknmData errorMessage, String
                    expectedErrorUserMessage) {
        step("Проверить, что получаем поиск документов заданного типа по узлам JSON с методом GET" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData createLandDocumentWithAnInvalidRequestBodyFormat
            (
                    int httpStatusCode) {
        return step("Создать документ land c неверным форматом тела запроса", () -> {
            String url = String.format("%s/", ADDRESSES_LAND_CREATE.getUrl());
            String requestBody = "[]";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatLandDocumentIsCreatedWithAnInvalidRequestBodyFormat
            (ErknmData errorMessage, String
                    expectedErrorUserMessage) {
        step("Проверить, что создаётся документ land c неверным форматом тела запроса", () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData createLandDocumentFromSpecialCharacters
            (int httpStatusCode) {
        return step("Создать документ land из спецсимволов", () -> {
            String url = String.format("%s/", ADDRESSES_LAND_CREATE.getUrl());
            String requestBody = "{!}";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatLandDocumentIsCreatedFromSpecialCharacters
            (ErknmData errorMessage, String
                    expectedErrorUserMessage) {
        step("Проверить, что создаётся документ land из спецсимволов", () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData createLandDocumentWithMissingRights
            (int httpStatusCode) {
        return step("Создать документ land с недостающими правами", () -> {
            String url = String.format("%s/", ADDRESSES_LAND_CREATE.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_LAND_ID_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheLandDocumentDataIsUpdatedWithMissingRights
            (ErknmData errorMessage, String
                    expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа land с недостающими правами", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getMessage()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatLandDocumentIsCreatedWithMissingRights
            (ErknmData
                     errorMessage, String
                     expectedErrorUserMessage) {
        step("Проверить, что создаётся документ land с недостающими правами", () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateLandDocumentDataWithTheGetMethod
            (String id,
             int httpStatusCode) {
        return step("Обновить данные документа land с методом get", () -> {
            String url = String.format("%s/%s/", ADDRESSES_LAND.getUrl(), id);
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_ADDRESS_CREATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData createLandDocumentWithTheGetMethod
            (int httpStatusCode) {
        return step("Создать документ land с методом get", () -> {
            String url = String.format("%s/", ADDRESSES_LAND_CREATE.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("ADDRESSES_LAND_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheLandDocumentDataIsUpdatedWithTheGetMethod
            (ErknmData
                     errorMessage, String
                     expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа land с методом get", () -> {
            String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatLandDocumentIsCreatedWithTheGetMethod
            (ErknmData
                     errorMessage, String
                     expectedErrorUserMessage) {
        step("Проверить, что создаётся документ land с методом get", () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response processExecutionInformationWithOneEmptyProcessIdField
            (String
                     processId,
             int httpStatusCode) {
        return step("Информация о выполнении процесса с одним пустым полем \"processId\"", () -> {
            String url = String.format("%s/%s/", ADDRESSES_PROCESS_INFO.getUrl(), processId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchForDocumentsOfTheSpecifiedTypeLandByJsonNodes
            (String
                     anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Поиск документов заданного типа \"LAND\" по узлам JSON", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_LAND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeReceiveInformationAboutTheExecutionOfProcessWithOneEmptyProcessIdField
            (Response
                     response) {
        step("Проверить, что получаем информацию о выполнении процесса с одним пустым полем \"processId\"", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }

    public static ErknmData processExecutionInformationWithTwoProcessId
            (String
                     processId, String
                     processIds,
             int httpStatusCode) {
        return step("Информация о выполнении процесса c двумя \"processId\"", () -> {
            String url = String.format("%s/%s,%s/", ADDRESSES_PROCESS_INFO.getUrl(), processId, processIds);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static Response searchForDocumentsOfTheSpecifiedTypeAddressByJsonNodes
            (String
                     anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Поиск документов заданного типа \"ADDRESS\" по узлам JSON", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_ADDRESS_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static ErknmData searchForDocumentIdsOfGivenTypeByJsonNodesWithSingleAnyDocumentTypeCodeField
            (String
                     anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Поиск идентификаторов документов заданного типа по узлам JSON с одним полем \"anyDocumentTypeCode\"", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_ADDRESS_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveInformationAboutTheExecutionOfProcessWithTwoProcessId
            (ErknmData
                     errorMessage, String
                     expectedErrorUserMessage) {
        step("Проверить, что получаем информацию о выполнении процесса c двумя \"processId\"", () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentIdsOfGivenTypeAcrossJsonNodesWithSingleAnyDocumentTypeCodeField
            (ErknmData
                     errorMessage, String
                     expectedErrorUserMessage) {
        step("Проверить, что получаем поиск идентификаторов документов заданного типа по узлам JSON с одним полем \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentIdsOfGivenTypeByJsonNodesWithSingleQueryNodeField
            (String
                     anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Поиск идентификаторов документов заданного типа по узлам JSON с одним полем \"queryNode\"", () -> {
            String requestMessage = "{}";
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentIdsOfGivenTypeAcrossJsonNodesWithSingleQueryNodeField
            (ErknmData
                     errorMessage, String
                     expectedErrorUserMessage) {
        step("Проверить, что получаем поиск идентификаторов документов заданного типа по узлам JSON с одним полем \"queryNode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentIdsOfGivenTypeByJsonNodesWithAllFieldsEmpty
            (String
                     anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Поиск идентификаторов документов заданного типа по узлам JSON со всеми пустыми полями", () -> {
            String requestMessage = "{}";
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentIdsOfGivenTypeAcrossJsonNodesWithAllFieldsEmpty
            (ErknmData
                     errorMessage, String
                     expectedErrorUserMessage) {
        step("Проверить, что получаем поиск идентификаторов документов заданного типа по узлам JSON со всеми пустыми полями" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentIdsOfGivenTypeByJsonNodesWithTwoTypesAnyDocumentTypeCode
            (String
                     anyDocumentTypeCode, String
                     anyDocumentTypeCodes,
             int expectedHttpStatusCode) {
        return step("Поиск идентификаторов документов заданного типа по узлам JSON с двумя типами \"anyDocumentTypeCode\"", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_ADDRESS_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode + "," + anyDocumentTypeCodes)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentIdsOfGivenTypeAcrossJsonNodesWithTwoTypesAnyDocumentTypeCode
            (ErknmData
                     errorMessage, String
                     expectedErrorUserMessage) {
        step("Проверить, что получаем поиск идентификаторов документов заданного типа по узлам JSON с двумя типами \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentIdsOfGivenTypeByJsonNodesWithAnInvalidRequestBodyFormat
            (String
                     anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Поиск идентификаторов документов заданного типа по узлам JSON c неверным форматом тела запроса", () -> {
            String requestMessage = "[]";
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentsOfGivenTypeByJsonNodesWithAnIncorrectRequestBodyFormat
            (ErknmData
                     errorMessage, String
                     expectedErrorUserMessage) {
        step("Проверить, что получаем поиск документов заданного типа по узлам JSON c неверным форматом тела запроса" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData processExecutionInformationFromSpecialCharacters
            (String
                     processId,
             int httpStatusCode) {
        return step("Информация о выполнении процесса из спецсимволов", () -> {
            String url = String.format("%s/%s/", ADDRESSES_PROCESS_INFO.getUrl(), processId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData searchForDocumentIdsOfGivenTypeByJsonNodesFromSpecialCharacters
            (String
                     anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Поиск идентификаторов документов заданного типа по узлам JSON из спецсимволов", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_ADDRESS_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveInformationAboutTheExecutionOfProcessFromSpecialCharacters
            (ErknmData
                     errorMessage, String
                     expectedErrorUserMessage) {
        step("Проверить, что получаем информацию о выполнении процесса из спецсимволов", () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentIdsOfGivenTypeAcrossJsonNodesFromSpecialCharacters
            (ErknmData
                     errorMessage, String
                     expectedErrorUserMessage) {
        step("Проверить, что получаем поиск идентификаторов документов заданного типа по узлам JSON из спецсимволов" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData processExecutionInformationWithMissingRights
            (String
                     processId,
             int httpStatusCode) {
        return step("Информация о выполнении процесса c недостающими правами", () -> {
            String url = String.format("%s/%s/", ADDRESSES_PROCESS_INFO.getUrl(), processId);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData searchForDocumentIdsOfGivenTypeByJsonNodesWithMissingRights
            (String
                     anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Поиск идентификаторов документов заданного типа по узлам JSON с недостающими правами", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_ADDRESS_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveInformationAboutTheExecutionOfProcessWithMissingRights
            (ErknmData
                     errorMessage, String
                     expectedErrorUserMessage) {
        step("Проверить, что получаем информацию о выполнении процесса с недостающими правами", () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentIdsOfGivenTypeAcrossJsonNodeWithMissingRights
            (ErknmData
                     errorMessage, String
                     expectedErrorUserMessage) {
        step("Проверить, что получаем поиск идентификаторов документов заданного типа по узлам JSON с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData processExecutionInformationWithThePostMethod
            (String
                     processId,
             int httpStatusCode) {
        return step("Информация о выполнении процесса с методом post", () -> {
            String url = String.format("%s/%s/", ADDRESSES_PROCESS_INFO.getUrl(), processId);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData searchForDocumentIdsOfGivenTypeByJsonNodesWithTheGetMethod
            (String
                     anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Поиск идентификаторов документов заданного типа по узлам JSON с методом get", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_ADDRESS_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .get(ADDRESSES_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveInformationAboutTheExecutionOfProcessWithThePostMethod
            (ErknmData
                     errorMessage, String
                     expectedErrorUserMessage) {
        step("Проверить, что получаем информацию о выполнении процесса с методом post" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentIdsOfGivenTypeAcrossJsonNodeWithTheGetMethod
            (ErknmData
                     errorMessage, String
                     expectedErrorUserMessage) {
        step("Проверить, что получаем поиск документов заданного типа по узлам JSON с методом GET" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response searchForDocumentIdentifiersOfTheSpecifiedTypeLandByJsonNodes
            (String
                     anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Поиск идентификаторов документов заданного типа \"LAND\" по узлам JSON", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_LAND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response searchForDocumentIdentifiersOfTheSpecifiedTypeAddressByJsonNodes
            (String
                     anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Поиск идентификаторов документов заданного типа \"ADDRESS\" по узлам JSON", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ADDRESSES_CRUD_FIND_ADDRESS_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static ErknmData getDocumentTypeDescriptionWithSingleFieldAnyDocumentTypeCode
            (String
                     anyDocumentTypeCode,
             int expectedHttpStatusCode) {
        return step("Получить описание типа документа с одним полем \"anyDocumentTypeCode\"", () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_DOCUMENT_TYPES_BUILDING.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveDocumentTypeDescriptionWithOneFieldAnyDocumentTypeCode
            (ErknmData
                     errorMessage, String
                     expectedErrorUserMessage) {
        step("Проверить, что получаем описание типа документа с одним полем \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentTypeDescriptionWithTwoTypesAnyDocumentTypeCode
            (String
                     anyDocumentTypeCode, String
                     anyDocumentTypeCodes,
             int expectedHttpStatusCode) {
        return step("Получить описание типа документа с двумя типами \"anyDocumentTypeCode\"", () -> {
            Response response = givenServiceUser()
                    .get(ADDRESSES_DOCUMENT_TYPES_BUILDING.getUrl() + anyDocumentTypeCode + "," + anyDocumentTypeCodes)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveDocumentTypeDescriptionWithTwoTypesAnyDocumentTypeCode
            (ErknmData
                     errorMessage, String
                     expectedErrorUserMessage) {
        step("Проверить, что получаем описание типа документа с двумя типами \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }
}



