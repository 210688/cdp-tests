package api.steps.cdp.orgprofile;

import io.restassured.response.Response;
import models.cdp.catalog.CatalogsPublishRoot;
import models.cdp.erknm.ErknmData;
import models.cdp.orgprofile.OrgProfileRoot;
import models.cdp.orgprofile.OrgprofileAtribut;
import org.assertj.core.api.Assertions;

import java.util.List;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.Endpoints.ORGPROFILE_CREATE_ORGPROFILE_BY_LDAP_USER_ORG;
import static data.endpoints.OrgProfileEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static utils.FileUtils.readStringFromFile;


public class OrgprofileApiSteps {
    public static void checkThatProfileIsCreatedForOrganizationsFromLdap(int httpStatusCode) {
        step("Выполнить прием входящих сообщений ПСО", () -> {
            Response response = givenServiceUser()
                    .get(ORGPROFILE_CREATE_ORGPROFILE_BY_LDAP_USER_ORG.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeOrgprofileViaJsonPatchPartialPatch(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"ORGPROFILE\" через JSON Patch (частичное) PATCH", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ORGPROFILE_CRUD_PATCH_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(ORGPROFILE_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeOrgprofileViaJsonPatchPartialPatchParentCode(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"ORGPROFILE\" через JSON Patch (частичное) PATCH c изменённым значением parentCode", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ORGPROFILE_CRUD_PATCH_ID_REQUEST_PARENTCODE"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(ORGPROFILE_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }
    public static Response updateDocumentDataOfTheSpecifiedTypeOrgprofileViaJsonPatchPartialPut(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"ORGPROFILE\" через метод PUT с изменнём параметром parentCode \"AO_AEREKO!\"", () -> {
            String requestBody = readStringFromFile(getDocumentValue("ORGPROFILE_CRUD_PATCH_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(ORGPROFILE_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }
    public static Response updateDocumentDataOfTheSpecifiedTypeOrgprofileViaJsonPatchPartialPutParentCode(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"ORGPROFILE\" через метод PUT с изменённым параметром parentCode \"123\"", () -> {
            String requestBody = readStringFromFile(getDocumentValue("ORGPROFILE_CRUD_PATCH_ID_REQUEST_PARENTCODE"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(ORGPROFILE_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }
    public static Response getXsdSchemasBySchemaNameOrgprofile(String xsdSchemaName, int expectedHttpStatusCode) {
        return step("Получить xsd-схемы по имени схемы \"orgprofile\"", () -> {
            Response response = givenServiceUser()
                    .get(ORGPROFILE_SCHEMA_BY_XSD.getUrl() + xsdSchemaName)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response searchForDocumentsOfTheSpecifiedTypeOrgprofileByJsonNodes(String anyDocumentTypeCode, int expectedHttpStatusCode) {
        return step("Поиск документов заданного типа \"ORGPROFILE\" по узлам JSON", () -> {
            String requestBody = readStringFromFile(getDocumentValue("ORGPROFILE_CRUD_FIND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(ORGPROFILE_CRUD_FIND.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response getOrGenerateJsonExampleBySchemaName(String xsdSchemaName, int expectedHttpStatusCode) {
        return step("Получить данные профиля организации по имени схемы \"orgprofile\"", () -> {
            Response response = givenServiceUser()
                    .get(ORGPROFILE_SCHEMA_SAMPLE_BY_XSD.getUrl() + xsdSchemaName)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response getOrGenerateXsdSchemaDescriptionInJsonFormatByDocumentTypeOrgprofile(String anyDocumentTypeCode, int expectedHttpStatusCode) {
        return step("Получить описание xsd-схемы в json-формате по типу документа \"ORGPROFILE\"", () -> {
            Response response = givenServiceUser()
                    .get(ORGPROFILE_SCHEMA_JSON_REPRESENTATION.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response getOrGenerateXsdSchemaDescriptionInJsonFormatBySchemaNameOrgprofile(String xsdSchemaName , int expectedHttpStatusCode) {
        return step("Получить описание xsd-схемы в json-формате по имени схемы \"orgprofile\"", () -> {
            Response response = givenServiceUser()
                    .get(ORGPROFILE_SCHEMA_JSON_REPRESENTATION_BY_XSD.getUrl() + xsdSchemaName)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response getOrGenerateJsonExampleByDocumentTypeOrgprofile(String anyDocumentTypeCode, int expectedHttpStatusCode) {
        return step("Получить json-пример по типу документа \"ORGPROFILE\"", () -> {
            Response response = givenServiceUser()
                    .get(ORGPROFILE_SCHEMA_JSON_REPRESENTATION_BY_DOCTYPE.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static OrgprofileAtribut updateDocumentOfSpecifiedTypeOrgprofileFullCode(OrgprofileAtribut updateAttributes, String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа \"ORGPROFILE\" (полное) с изначальным параметром code", () -> {
            Response response = givenServiceUser()
                    .body(updateAttributes)
                    .put(ORGPROFILE_CRUD_UPDATE + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(OrgprofileAtribut.class);
        });
    }

    public static OrgprofileAtribut updateDocumentOfSpecifiedTypeOrgprofileFull(OrgprofileAtribut updateAttributes, String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа \"ORGPROFILE\" (полное)", () -> {
            Response response = givenServiceUser()
                    .body(updateAttributes)
                    .put(ORGPROFILE_CRUD_UPDATE.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(OrgprofileAtribut.class);
        });
    }

    public static Response getDescriptionAllTypesOfOrgprofileDocuments (int httpStatusCode) {
        return step("Получить описание типов документов \"MAIL\", \"ORGPROFILE\" по модулю \"ORGPROFILE\"", () -> {
            Response response = givenServiceUser()
                    .get(ORGPROFILE_DOCUMENT_TYPES_ALL.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDescriptionOfDocumentTypeOrgprofile (int httpStatusCode) {
        return step("Получить описание типа документа \"ORGPROFILE\" по модулю \"ORGPROFILE\"", () -> {
            Response response = givenServiceUser()
                    .get(ORGPROFILE_DOCUMENT_TYPES_ORGPROFILE.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getOrganizationProfileByCodeKrlb(List<String> codes, int httpStatusCode) {
        return step("Получить профиль организаций по коду \"KL\"", () -> {
            Response response = givenServiceUser()
                    .body(codes)
                    .post(ORGPROFILE_GET_ORGPROFILES_BY_CODES.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response sendNotificationsAboutSynonymySettingsResults(String id, int httpStatusCode) {
        return step("Отправить уведомления о результатах настройки синонимии", () -> {
            Response response = givenServiceUser()
                    .post(ORGPROFILE_SEND_SYNONYM_NOTIFICATION.getUrl() + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getLogRecordsOfDocumentVirtualEntityOfTypeOrgprofile(String anyDocumentTypeCode, String docId,
                                                                                String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности типа \"ORGPROFILE\"", () -> {
            String url = String.format("%s%s/%s/%s/", ORGPROFILE_LOG_DOC_ID.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getLogRecordsOfDocumentOrgprofileWithTheSameId(String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа \"ORGPROFILE\" с тем же идентификатором", () -> {
            String url = String.format("%s%s/%s/%s/", ORGPROFILE_LOG_DOC_ID_ALL_TYPES.getUrl(), docId, "allTypes", sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDocumentsOfTheSpecifiedTypeOrgprofileByArrayOfIdentifiers(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить документы заданного типа \"ORGPROFILE\" по массиву идентификаторов", () -> {
            String url = String.format("%s%s/", ORGPROFILE_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ORGPROFILE_CRUD_FETCH_REQUEST"));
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

    public static Response getDocumentOfTheSpecifiedTypeOrprofileByIdentifier(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Получить документ заданного типа \"ORGPROFILE\"по идентификатору", () -> {
            String url = String.format("%s%s/%s/", ORGPROFILE_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getTheNumberOfDocumentsOfTheSpecifiedTypeOrgprofile(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов заданного типа \"ORGPROFILE\"", () -> {
            String url = String.format("%s%s/", ORGPROFILE_CRUD_COUNT.getUrl(), anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeReceiveTheNumberOfDocumentsOfTheSpecifiedTypeOrgprofile(Response response) {
        step("Проверить, что получаем количество документов заданного типа \"ORGPROFILE\"", () -> {
            assertThat(response)
                    .as("В ответе должно приходить числовое значение")
                    .isNotNull();
        });
    }

    public static Response getFullDetailsOfDocumentVirtualEntityLogEntryInOrgprofile(String logId, int httpStatusCode) {
        return step("Получить полную информацию записи лога документа в orgprofile", () -> {
            String url = String.format("%s%s/", ORGPROFILE_LOG_ROW.getUrl(), logId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response pageByPageRetrievalOfDocumentsOfTheSpecifiedOrgprofileType(String anyDocumentTypeCode, String pageNum,
                                                                                      String pageSize, int httpStatusCode) {
        return step("Постраничное получение документов заданного типа \"ORGPROFILE\"", () -> {
            String url = String.format("%s/%s/%s/%s/%s/%s/", ORGPROFILE_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, "/pageNum", pageNum, "/pageSize", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response createAnOrganizationProfile(String code, int httpStatusCode) {
        return step("Создать профиль организаций", () -> {
            String url = String.format("%s?code=%s/", ORGPROFILE_CRREATE.getUrl(), code);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static OrgProfileRoot createDocumentOfTheSpecifiedTypeOrgprofile(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать документ заданного типа \"ORGPROFILE\"", () -> {
            String url = String.format("%s/%s?flagReindex=true", ORGPROFILE_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ORGPROFILE_CRUD_CREATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(OrgProfileRoot.class);
        });
    }

    public static void checkThatAsubscriberCodeOfTheFileParentCodeIsCreated(OrgProfileRoot actualDocumentSend, String
            expectedFileParentCodeSend) {
        step("Проверить, что создаётся parentCode документа заданного типа" + expectedFileParentCodeSend, () -> {
            String actualSendFileIdValue = actualDocumentSend.getOrgprofile().getParentCode();
            Assertions.assertThat(actualSendFileIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedFileParentCodeSend, actualSendFileIdValue)
                    .isEqualTo(expectedFileParentCodeSend);
        });
    }

    public static void checkThatAsubscriberCodeOfTheFileCodeIsCreated(OrgProfileRoot actualDocumentSend, String
            expectedFileCodeSend) {
        step("Проверить, что создаётся code документа заданного типа" + expectedFileCodeSend, () -> {
            String actualSendFileIdValue = actualDocumentSend.getOrgprofile().getCode();
            Assertions.assertThat(actualSendFileIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedFileCodeSend, actualSendFileIdValue)
                    .isEqualTo(expectedFileCodeSend);
        });
    }

    public static void verifyThatDocumentOfTheSpecifiedTypeOrgprofileIsBeingCreated(OrgProfileRoot actualDocumentSend, String
            expectedFileParentCodeSend, String expectedFileCodeSend) {
        step("Проверить, что создаётся документ заданного типа \"ORGPROFILE\"", () -> {
            checkThatAsubscriberCodeOfTheFileParentCodeIsCreated(actualDocumentSend, expectedFileParentCodeSend);
            checkThatAsubscriberCodeOfTheFileCodeIsCreated(actualDocumentSend, expectedFileCodeSend);
        });
    }

    public static OrgProfileRoot deleteDocumentOfTheSpecifiedTypeOrgprofile(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"ORGPROFILE\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", ORGPROFILE_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(OrgProfileRoot.class);
        });
    }

    public static void verifyThatDocumentOfTheSpecifiedTypeOrgprofileIsBeingDelete(OrgProfileRoot actualDocumentSend, String
            expectedFileParentCodeSend, String expectedFileCodeSend) {
        step("Проверить, что удаляется документ заданного типа \"ORGPROFILE\"", () -> {
            checkThatAsubscriberCodeOfTheFileParentCodeIsCreated(actualDocumentSend, expectedFileParentCodeSend);
            checkThatAsubscriberCodeOfTheFileCodeIsCreated(actualDocumentSend, expectedFileCodeSend);
        });
    }

    public static ErknmData deleteAgainDocumentOfTheSpecifiedTypeOrgprofile(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить повторно документ заданного типа \"ORGPROFILE\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", ORGPROFILE_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeOrgprofile(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что документ действительно удалился для заданного типа \"ORGPROFILE\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            Assertions.assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }
}
