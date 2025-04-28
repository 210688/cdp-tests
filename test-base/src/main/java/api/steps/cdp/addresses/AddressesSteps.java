package api.steps.cdp.addresses;

import io.qameta.allure.Param;
import io.qameta.allure.internal.shadowed.jackson.databind.JsonNode;
import io.qameta.allure.internal.shadowed.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import org.assertj.core.api.AssertionsForClassTypes;
import ru.mos.smart.models.UnomDoc;
import ru.mos.smart.models.addresses.AddressesModel;
import ru.mos.smart.models.addresses.addressesUpdate.AddressesAtribut;
import ru.mos.smart.models.addresses.doc.CreateAddressDocument;

import java.io.File;
import java.util.List;

import static io.qameta.allure.Allure.step;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationToken;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.Endpoints.*;
import static ru.mos.smart.data.enums.DocumentValueProvider.getDocumentValue;
import static ru.mos.smart.utils.JsonUtils.jsonStringToListObjects;

public class AddressesSteps {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static AddressesModel getDocument(String id, int httpStatusCode) {
        return step("Получить документ", () -> {
            Response response = getAuthorizationToken()
                    .get(ADDRESSES_ENDPOINT + "/address/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AddressesModel.class);
        });
    }

    public static AddressesModel createDocument(CreateAddressDocument regRequestDataDocuments, int httpStatusCode) {
        return step("Создать документ", () -> {
            Response response = getAuthorizationToken()
                    .body(regRequestDataDocuments)
                    .post(ADDRESSES_ENDPOINT + "/address/create")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AddressesModel.class);
        });
    }

    public static Response getAllDocumentType(int expectedHttpStatusCode) {
        return step("Получить все типы описания документов", () -> {
            Response response = getAuthorizationToken()
                    .get(ADDRESSES_ENDPOINT + "documentTypes/all")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static UnomDoc[] getAddressesDocument(String numberBti, int httpStatusCode) {
        return step(format("Получить информацию о документе по номеру БТИ '%s'", numberBti), () -> {
            Response response = getAuthorizationToken()
                    .get(ADDRESSES_ENDPOINT + "/address/findByUnom/{numberBti}", numberBti)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(UnomDoc[].class);
        });
    }

    public static String getADocumentRecordByUnomNumber(String unom, int httpStatusCode) {
        final String[] responseBody = {"[]"};
        step("Получить информацию о документе по невалидному номеру БТИ", () -> {
            Response response = getAuthorizationToken()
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
            Response response = getAuthorizationToken()
                    .post(ADDRESSES_IMPORTER_ADDRESS)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static void checkThatTheImportOfAddressDocumentsFromTheResourceIsInProgress(String response) {
        step("Проверить, что происходит импорт документов адресов из ресурса", () -> {
            boolean isValid = response.matches("^[A-Z]{5}$");
            AssertionsForClassTypes.assertThat(response)
                    .as("В ответе должно приходить большие латинские буквы из пяти штук" + response, isValid)
                    .isNotNull();
        });
    }

    public static Response updateDocumentData(String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа", () -> {
            File requestMessage = new File(getDocumentValue("ADDRESSES_UPDATE_ID_REQUEST"));
            Response response = getAuthorizationToken()
                    .body(requestMessage)
                    .patch(ADDRESSES_UPDATE_ID + "/" + id + "?reindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static void checkThatTheseDocumentsAreUpdatedWithTheValueTest(String expectedResponse, Response response) {
        step("Проверить, что обновляются данные документы с value \"Тест\"", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response updateDocumentDataAgain(String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа повторно", () -> {
            File requestMessage = new File(getDocumentValue("ADDRESSES_UPDATE_ID_REQUEST_BY_DEFAULT"));
            Response response = getAuthorizationToken()
                    .body(requestMessage)
                    .patch(ADDRESSES_UPDATE_ID + "/" + id + "?reindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static void checkThatTheseDocumentsAreUpdatedWithTheValueIntracityTerritorySettlementKrasnopakhorskoye(String expectedResponse, Response response) {
        step("Проверить, что обновляются данные документы с value \"внутригородская территория поселение Краснопахорское\"", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response updateDocumentDataViaBuilding(String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа через building", () -> {
            File requestMessage = new File(getDocumentValue("ADDRESSES_BUILDING_ID_REQUEST"));
            Response response = getAuthorizationToken()
                    .body(requestMessage)
                    .patch(ADDRESSES_BUILDING_ID + "/" + id + "?reindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static void checkThatTheseDocumentsAreUpdatedValueDateViaBuilding(String expectedResponse, Response response) {
        step("Проверить, что обновляются данные документы value дата через building", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response refreshDocumentDataViaBuildingAgain(String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа через building повторно", () -> {
            File requestMessage = new File(getDocumentValue("ADDRESSES_BUILDING_ID_REQUEST_YEAR"));
            Response response = getAuthorizationToken()
                    .body(requestMessage)
                    .patch(ADDRESSES_BUILDING_ID + "/" + id + "?reindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static void checkThatTheseConstructionYearDocumentsAreUpdatedViaBuilding(String expectedResponse, Response response) {
        step("Проверить, что обновляются данные документы constructionYear через building", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaJsonPatchPartialPatch(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"ADDRESS\" через JSON Patch (частичное) Patch", () -> {
            File requestMessage = new File(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKT"));
            Response response = getAuthorizationToken()
                    .body(requestMessage)
                    .patch(ADDRESSES_CRUD_PATCH_ID + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static void checkThatDocumentsOfAGivenWktTypeAreUpdatedViaJsonPatchPartialPatch(String expectedResponse, Response response) {
        step("Проверить, что обновляются документа заданного типа \"ADDRESS\" для wkt через JSON Patch (частичное) Patch", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaJsonPatchPartialPatchAgain(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"ADDRESS\" через JSON Patch (частичное) Patch повторно", () -> {
            File requestMessage = new File(getDocumentValue("ADDRESSES_CRUD_PATCH_ID_REQUEST_WKID"));
            Response response = getAuthorizationToken()
                    .body(requestMessage)
                    .patch(ADDRESSES_CRUD_PATCH_ID + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static void checkThatDocumentsOfAGivenWkidTypeAreUpdatedViaJsonPatchPartialPatch(String expectedResponse, Response response) {
        step("Проверить, что обновляются документа заданного типа \"ADDRESS\" для wkid через JSON Patch (частичное) Patch", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response searchForDocumentsOfTheGivenTypeBuildingByJsonNodes(String anyDocumentTypeCode, int expectedHttpStatusCode) {
        return step("Поиск документов заданного типа \"BUILDING\" по узлам JSON", () -> {
            File requestMessage = new File(getDocumentValue("ADDRESSES_CRUD_FIND_REQUEST"));
            Response response = getAuthorizationToken()
                    .body(requestMessage)
                    .post(ADDRESSES_CRUD_FIND + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response searchForDocumentsAddressesByBtiNumber(String unom, int expectedHttpStatusCode) {
        return step("Поиск документов \"ADDRESS\" по номеру БТИ", () -> {
            Response response = getAuthorizationToken()
                    .get(ADDRESSES_FIND_BY_UNOM + unom)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static AddressesAtribut updateDocumentOfSpecifiedTypeBuildingFull(AddressesAtribut updateAtribut, String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа \"BUILDING\" (полное)", () -> {
            Response response = getAuthorizationToken()
                    .body(updateAtribut)
                    .put(ADDRESSES_CRUD_UPDATE + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AddressesAtribut.class);
        });
    }

    public static AddressesAtribut updateDocumentOfSpecifiedTypeBuildingFullWithDifferentRequestBody(AddressesAtribut updateAtribut, String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа \"BUILDING\" (полное) c другим телом запроса", () -> {
            Response response = getAuthorizationToken()
                    .body(updateAtribut)
                    .put(ADDRESSES_CRUD_UPDATE + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AddressesAtribut.class);
        });
    }
}

