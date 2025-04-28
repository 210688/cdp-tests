package api.steps.cdp.orgprofile;

import io.restassured.response.Response;
import ru.mos.smart.models.orgprofile.OrgprofileAtribut;

import java.io.File;
import java.nio.file.Files;

import static io.qameta.allure.Allure.step;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationToken;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.Endpoints.*;
import static ru.mos.smart.data.enums.DocumentValueProvider.getDocumentValue;
import static ru.mos.smart.data.enums.Endpoints.ORGPROFILE_CREATE_ORGPROFILE_BY_LDAP_USER_ORG;

public class OrgprofileApiSteps {
    public static void checkThatProfileIsCreatedForOrganizationsFromLdap(int httpStatusCode) {
        step("Выполнить прием входящих сообщений ПСО", () -> {
            Response response = getAuthorizationToken()
                    .get(ORGPROFILE_CREATE_ORGPROFILE_BY_LDAP_USER_ORG.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeOrgprofileViaJsonPatchPartialPatch(String anyDocumentTypeCode, String id, int expectedHttpStatusCode) {
        return step("Обновить данные документа заданного типа \"ORGPROFILE\" через JSON Patch (частичное) PATCH", () -> {
            File requestMessage = new File(getDocumentValue("ORGPROFILE_CRUD_PATCH_ID_REQUEST"));
            Response response = getAuthorizationToken()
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
            Response response = getAuthorizationToken()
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
            Response response = getAuthorizationToken()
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
            Response response = getAuthorizationToken()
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
            Response response = getAuthorizationToken()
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
            Response response = getAuthorizationToken()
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
        return step("Получить json-пример по имени схемы \"orgprofile\"", () -> {
            Response response = getAuthorizationToken()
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
            Response response = getAuthorizationToken()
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
            Response response = getAuthorizationToken()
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
            Response response = getAuthorizationToken()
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
            Response response = getAuthorizationToken()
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
            Response response = getAuthorizationToken()
                    .body(updateAttributes)
                    .put(ORGPROFILE_CRUD_UPDATE + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(OrgprofileAtribut.class);
        });
    }
}
