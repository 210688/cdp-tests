package api.steps.cdp.orgprofile;

import io.restassured.response.Response;
import models.cdp.orgprofile.OrgprofileAtribut;

import java.io.File;
import java.nio.file.Files;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.Endpoints.*;
import static data.endpoints.OrgProfileEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;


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
            File requestMessage = new File(getDocumentValue("ORGPROFILE_CRUD_PATCH_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(ORGPROFILE_CRUD_PATCH_ID + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeOrgprofileViaJsonPatchPartialPatchParentCode(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"ORGPROFILE\" через JSON Patch (частичное) PATCH c изменённым значением parentCode", () -> {
            File requestMessage = new File(getDocumentValue("ORGPROFILE_CRUD_PATCH_ID_REQUEST_PARENTCODE"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(ORGPROFILE_CRUD_PATCH_ID + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }
    public static Response updateDocumentDataOfTheSpecifiedTypeOrgprofileViaJsonPatchPartialPut(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"ORGPROFILE\" через метод PUT с изменнём параметром parentCode \"AO_AEREKO!\"", () -> {
            String filePath = getDocumentValue("ORGPROFILE_CRUD_PATCH_ID_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(ORGPROFILE_CRUD_PATCH_ID + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }
    public static Response updateDocumentDataOfTheSpecifiedTypeOrgprofileViaJsonPatchPartialPutParentCode(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"ORGPROFILE\" через метод PUT с изменнём параметром parentCode \"123\"", () -> {
            String filePath = getDocumentValue("ORGPROFILE_CRUD_PATCH_ID_REQUEST_PARENTCODE");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(ORGPROFILE_CRUD_PATCH_ID + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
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
                    .get(ORGPROFILE_SCHEMA_BY_XSD + xsdSchemaName)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static Response searchForDocumentsOfTheSpecifiedTypeOrgprofileByJsonNodes(String anyDocumentTypeCode, int expectedHttpStatusCode) {
        return step("Поиск документов заданного типа \"ORGPROFILE\" по узлам JSON", () -> {
            String filePath = getDocumentValue("ORGPROFILE_CRUD_FIND_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(ORGPROFILE_CRUD_FIND + anyDocumentTypeCode)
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
                    .get(ORGPROFILE_SCHEMA_SAMPLE_BY_XSD + xsdSchemaName)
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
                    .get(ORGPROFILE_SCHEMA_JSON_REPRESENTATION + anyDocumentTypeCode)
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
                    .get(ORGPROFILE_SCHEMA_JSON_REPRESENTATION_BY_XSD + xsdSchemaName)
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
                    .get(ORGPROFILE_SCHEMA_JSON_REPRESENTATION_BY_DOCTYPE + anyDocumentTypeCode)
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
                    .put(ORGPROFILE_CRUD_UPDATE + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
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
}
