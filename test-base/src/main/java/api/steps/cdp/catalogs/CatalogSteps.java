package api.steps.cdp.catalogs;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import models.cdp.catalog.CatalogDoc;
import models.cdp.catalog.CatalogsProcessResponse;
import models.cdp.catalog.CatalogsPublishRoot;
import models.cdp.catalog.catalogCrudUpdate.CatalogAttributs;
import models.cdp.catalog.catalogCsv.CsvBuild;
import models.cdp.erknm.ErknmData;
import org.assertj.core.api.Assertions;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

import static authorization.spec.AuthSpec.*;
import static data.endpoints.CatalogsEndpoint.*;
import static data.endpoints.ChedEndpoint.CHED_CRUD_PATCH;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static data.enums.loadTestFiles.DocumentValueProvider.getTempFileFromResource;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static utils.FileUtils.readStringFromFile;
import static utils.JsonUtils.jsonStringToObject;
import static utils.SoftAssertUtils.softAssertions;

public class CatalogSteps {


    /**
     * Запрос на получение информации о каталоге
     *
     * @param sourceCode  код источника
     * @param catalogCode код каталога
     * @return информация о каталоге
     */

    public static CatalogDoc getCatalogDocument(String sourceCode, long catalogCode, int httpStatusCode) {
        return step(format("Получить информацию об источнике каталога '%s' и код каталога '%s'", sourceCode, catalogCode), () -> {
            Response response = givenServiceUser()
                    .get(CATALOG_ENDPOINT.getUrl() + "/{sourceCode}/{catalogCode}", sourceCode, catalogCode)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(CatalogDoc.class);
        });
    }

    public static void checkCatalogModelJson(CatalogDoc actualCatalogModel, String expectedCatalogModelJson) {
        step("Проверить, что тело ответа содержит ожидаемую модель каталога EHD " + expectedCatalogModelJson, () -> {
            CatalogDoc expectedAddressesModel = jsonStringToObject(expectedCatalogModelJson, CatalogDoc.class);
            assertThat(actualCatalogModel)
                    .as("Ожидаемый - %s, фактический  - %s", expectedAddressesModel, actualCatalogModel)
                    .isEqualTo(expectedAddressesModel);
        });
    }

    public static void checkCatalogData(CatalogDoc catalogAttributes, Integer expectedCatalogCode,
                                        String expectedSourceCode, String expectedSourceFullNameCode) {
        step("Проверить данные каталога", () -> {
            checkCatalogCode(catalogAttributes, expectedCatalogCode);
            checkSourceCode(catalogAttributes, expectedSourceCode);
            checkFullNameCode(catalogAttributes, expectedSourceFullNameCode);
        });
    }


    public static void checkCatalogCode(CatalogDoc actualCatalogCode, Integer expectedCatalogCode) {
        step("Проверить, что тело ответа содержит ожидаемый код каталога " + expectedCatalogCode, () -> {
            Integer actualCatalogCodeValue = actualCatalogCode.catalog().code();
            softAssertions()
                    .assertThat(actualCatalogCodeValue)
                    .as("Проверить код каталога")
                    .withFailMessage("Ожидаемый код каталога - %s, фактический - %s", expectedCatalogCode, actualCatalogCodeValue)
                    .isEqualTo(expectedCatalogCode);
        });
    }

    public static void checkSourceCode(CatalogDoc actualSourceCode, String expectedSourceCode) {
        step("Проверить, что тело ответа содержит ожидаемый источник данных " + expectedSourceCode, () -> {
            String actualSourceValue = actualSourceCode.catalog().sourceCode();
            softAssertions()
                    .assertThat(actualSourceValue)
                    .as("Проверить источник данных")
                    .withFailMessage("Ожидаемый  источник данных - %s, фактический - %s", expectedSourceCode, actualSourceValue)
                    .isEqualTo(expectedSourceCode);
        });

    }

    public static void checkFullNameCode(CatalogDoc actualFullNameCode, String expectedSourceFullNameCode) {
        step("Проверить, что тело ответа содержит ожидаемый источник данных " + expectedSourceFullNameCode, () -> {
            String actualSourceValue = actualFullNameCode.catalog().fullName();
            softAssertions()
                    .assertThat(actualSourceValue)
                    .as("Ожидаемый  источник данных - %s, фактический - %s",
                            expectedSourceFullNameCode, actualSourceValue)
                    .isEqualTo(expectedSourceFullNameCode);
        });
    }

    public static Response startTheAutomaticProcessOfPublishingCatalogDataInOdpms(String catalogCode, String sourceCode, int httpStatusCode) {
        return step("Запустить автоматический процесс публикации данных каталога в ОДОПМ", () -> {
            Response response = givenAuthUser()
                    .post(CATALOGS_ODOPM_START_AUTO_PROCESS.getUrl() + catalogCode + "/" + sourceCode)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatTheRunningAutomaticProcessOfPublishingCatalogDataInOdpsIsDisplayed(String expectedResponse, Response response) {
        step("Проверить, что отображается запущенный автоматический процесс публикации данных каталога в ОДОПМ", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response launchTheBusinessProcessOfPublishingCatalogDataInOdpm(String catalogCode, String sourceCode, int httpStatusCode) {
        return step("Запустить бизнес-процесс публикации данных каталога в ОДОПМ", () -> {
            Response response = givenAuthUser()
                    .post(CATALOGS_ODOPM_START_BPM_PROCESS.getUrl() + catalogCode + "/" + sourceCode)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static CsvBuild startGeneratingCsvFilesToDownloadTheCatalogFromTheArchive(String catalogCode, String sourceCode, int httpStatusCode) {
        return step("Запустить генерацию csv файлов для загрузки код каталога и код источника из архива", () -> {
            File tempFile = getTempFileFromResource("filesForTests/catalogs/catalog_csv_build/test.csv");
            Response response = givenAuthUser()
                    .accept("application/json")
                    .contentType("multipart/form-data")
                    .multiPart("file", tempFile, "text/csv")
                    .post(CATALOGS_CSV_BUILD_CATALOG.getUrl() + catalogCode + "/" + sourceCode)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(CsvBuild.class);
        });
    }

    public static void checkWhatSourceCodeComesWithToGenerateFiles(CsvBuild actualCsvBuildSend, String
            expectedSourceCodeSend) {
        step("Проверить, что приходит sourceCode на генерацию файлов" + expectedSourceCodeSend, () -> {
            String actualSourceCodeValue = actualCsvBuildSend.getSourceCode();
            Assertions.assertThat(actualSourceCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSourceCodeSend, actualSourceCodeValue)
                    .isEqualTo(expectedSourceCodeSend);
        });
    }

    public static void checkWhatCatalogCodeComesWithToGenerateFiles(CsvBuild actualCsvBuildSend, String
            expectedCatalogCodeSend) {
        step("Проверить, что приходит catalogCode на генерацию файлов" + expectedCatalogCodeSend, () -> {
            String actualCatalogCodeValue = String.valueOf(actualCsvBuildSend.getCatalogCode());
            Assertions.assertThat(actualCatalogCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedCatalogCodeSend, actualCatalogCodeValue)
                    .isEqualTo(expectedCatalogCodeSend);
        });
    }

    public static void checkThatTheGenerationOfCsvFilesForLoadingTheCatalogFromTheArchiveHasStarted(CsvBuild actualCsvBuildSend, String
            expectedSourceCodeSend, String expectedCatalogCodeSend) {
        step("Проверить, что запустилась генерация csv файлов для загрузки код каталога и код источника из архива", () -> {
            checkWhatSourceCodeComesWithToGenerateFiles(actualCsvBuildSend, expectedSourceCodeSend);
            checkWhatCatalogCodeComesWithToGenerateFiles(actualCsvBuildSend, expectedCatalogCodeSend);

        });
    }

    public static Response startDownloadingAllReferenceBooksAssociatedWithTheSpecifiedDirectoryFromAnExternalExd(String catalogCode, String sourceCode, int httpStatusCode) {
        return step("Запустить загрузку всех связанных с указанным каталогом справочников из внешнего ЕХД", () -> {
            Response response = givenAuthUser()
                    .post(CATALOGS_LOAD_DICT.getUrl() + catalogCode + "/" + sourceCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response startUpdateInformationCatalogs(String sourceCode, int catalogCode, int httpStatusCode) {
        return step("Запустить обновление справочной информации в каталогах", () -> {
            Response response = givenAuthUser()
                    .post(CATALOGS_LOAD_DICT.getUrl() + sourceCode + "/" + catalogCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheDownloadOfAllReferenceBooksAssociatedWithTheSpecifiedDirectoryFrom(String response) {
        step("Проверить, что запустилась загрузка всех связанных с указанным каталогом справочников из внешнего ЕХД", () -> {
            boolean isValid = response.matches("^[A-Z]{5}$");
            assertThat(response)
                    .as("В ответе должно приходить большие латинские буквы из пяти штук" + response, isValid)
                    .isNotNull();
        });
    }

    public static Response startDownloadingUpdatingInformationAboutAllEhdDirectoriesForTheSpecifiedSource(String sourceCode, int httpStatusCode) {
        return step("Запустить загрузку/обновление информации обо всех справочниках ЕХД для указанного источника", () -> {
            Response response = givenAuthUser()
                    .post(CATALOGS_LOAD_DICT_META_DATA.getUrl() + "/" + sourceCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheDownloadUpdateOfInformationAboutAll(String response) {
        step("Проверить, что запустилась загрузка/обновления информации обо всех справочниках ЕХД для указанного источника", () -> {
            boolean isValid = response.matches("^[A-Z]{5}$");
            assertThat(response)
                    .as("В ответе должно приходить большие латинские буквы из пяти штук" + response, isValid)
                    .isNotNull();
        });
    }

    public static Response startDownloadingAllReferenceBooksAssociatedWithTheSpecifiedDirectoryFromAnExternal(String catalogCode, int httpStatusCode) {
        return step("Запустить загрузку/обновление информации обо всех справочниках ЕХД для указанного источника", () -> {
            Response response = givenAuthUser()
                    .post(CATALOGS_LOAD_EHD_DICTS.getUrl() + catalogCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheDownloadOfAllReferenceBooksAssociatedWithTheSpecifiedDirectory(String response) {
        step("Проверить, что запустилась загрузка всех связанных с указанным каталогом справочников из внешнего ЕХД", () -> {
            boolean isValid = response.matches("^[A-Z]{5}$");
            assertThat(response)
                    .as("В ответе должно приходить большие латинские буквы из пяти штук" + response, isValid)
                    .isNotNull();
        });
    }

    public static void startDownloadingTheCatalogFromTheArchive(String catalogCode, int httpStatusCode) {
        step("Запустить загрузку каталога из архива", () -> {
            File tempFile = getTempFileFromResource("filesForTests/catalogs/catalog_csv_build/test.csv");
            Response response = givenAuthUser()
                    .given()
                    .accept("multipart/form-data")
                    .contentType("multipart/form-data")
                    .multiPart("file", tempFile, "text/csv")
                    .post(CATALOGS_LOAD_EHD_ARCHIVE.getUrl() + catalogCode + "?isReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response startLoadingUpdatingGeometryData(String sourceCode, String catalogCode, int httpStatusCode) {
        return step("Запустить загрузку/обновление данных геометрии", () -> {
            Response response = givenAuthUser()
                    .post(CATALOGS_LOAD_GEO.getUrl() + sourceCode + "/" + catalogCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response startLoadingUpdatingGeometryDataSrid(String sourceCode, String catalogCode, String srid,
                                                                int httpStatusCode) {
        return step("Запустить загрузку/обновление данных геометрии(srid)", () -> {
            Response response = givenAuthUser()
                    .post(CATALOGS_LOAD_GEO_SRID.getUrl() + sourceCode + "/" + catalogCode + "/" + srid)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response startDownloadingUpdatingInformationAboutAllEhdDirectories(int httpStatusCode) {
        return step("Запустить загрузку/обновление данных геометрии(srid)", () -> {
            Response response = givenAuthUser()
                    .post(CATALOGS_LOAD_EHD_META_DATA_CATALOGS.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response startDownloadingUpdatingSpecificationCatalogEhd(int catalogCode, int httpStatusCode) {
        return step("Запустить загрузку спецификации каталога ЕХД", () -> {
            Response response = givenAuthUser()
                    .post(CATALOGS_LOAD_EHD_META_DATA_CATALOG.getUrl() + catalogCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaJsonPatchPartialViaPut15(String anyDocumentTypeCode, String id,
                                                                                     int httpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Patch (частичное) через PUT", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("CATALOGS_CRUD_PATCH_ID_REQUEST_15"));
            Response response = givenAuthUser()
                    .body(requestMessage)
                    .put(CATALOGS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaJsonPatchPartialViaPut20(String anyDocumentTypeCode, String id,
                                                                                     int httpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Patch (частичное) через PUT", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("CATALOGS_CRUD_PATCH_ID_REQUEST_20"));
            Response response = givenAuthUser()
                    .body(requestMessage)
                    .put(CATALOGS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response startDownloadingUpdatingInformationAboutAllEhdCatalogs(int httpStatusCode) {
        return step("Загрузка/обновление информации обо всех справочниках ЕХД", () -> {
            Response response = givenAuthUser()
                    .post(CATALOGS_LOAD_EHD_META_DATA_DICTS.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response startLoadAndUpdateDictFromExternalEhd(String sourceCode, int catalogCode, int httpStatusCode) {
        return step("Запустить загрузку/обновление справочника из внешнего ЕХД", () -> {
            Response response = givenAuthUser()
                    .post(CATALOGS_LOAD_DICT_ONE_DATA.getUrl() + sourceCode + "/" + catalogCode)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response startLoadAndUpdateCatalogFromExternalEhd(String sourceCode, int catalogCode, int httpStatusCode) {
        return step("Запустить загрузку/обновление каталога из внешнего ЕХД по коду источника", () -> {
            Response response = givenAuthUser()
                    .post(CATALOGS_LOAD_EHD_CATALOGS.getUrl() + sourceCode + "/" + catalogCode)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response startLoadAndUpdateDictFromEhd(int catalogCode, int httpStatusCode) {
        return step("Запустить загрузку/обновление справочника из внешнего EHD", () -> {
            Response response = givenAuthUser()
                    .post(CATALOGS_LOAD_DICT_DATA.getUrl() + catalogCode)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response startLoadAndUpdateCatalogFromEhd(int catalogCode, int httpStatusCode) {
        return step("Запустить загрузку/обновление каталога из внешнего ЕХД", () -> {
            Response response = givenAuthUser()
                    .post(CATALOGS_LOAD_EHD_CATALOGS.getUrl() + catalogCode)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response startLoadAndUpdateInformationDictAndCatalogEhd(int httpStatusCode) {
        return step("Запустить загрузку/обновление информации обо всех справочниках и каталогах ЕХД", () -> {
            Response response = givenAuthUser()
                    .post(CATALOGS_LOAD_EHD_METADATA.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static void checkThatGeometryDataLoadingUpdatesHaveStarted(String response) {
        step("Проверить, что запустилась загрузка/обновлений данных геометрии", () -> {
            boolean isValid = response.matches("^[A-Z]{5}$");
            assertThat(response)
                    .as("В ответе должно приходить большие латинские буквы из пяти штук" + response, isValid)
                    .isNotNull();
        });
    }

    public static void checkThatTheDocumentDataWithValue20PartialIsUpdated(String expectedResponse, Response response) {
        step("Проверить, что обновляются данные документа заданного типа \"CATALOGSPEC\" со значением 20 с JSON Patch (частичное) через PUT", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static void checkThatTheDocumentDataWithValue15PartialIsUpdated(String expectedResponse, Response response) {
        step("Проверить, что обновляются данные документа заданного типа \"CATALOGSPEC\" со значением 15 с JSON Patch (частичное) через PUT", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static void checkThatGeometryDataLoadingUpdatesHaveStartedSrid(String response) {
        step("Проверить, что запустилась загрузка/обновлений данных геометрии(srid)", () -> {
            boolean isValid = response.matches("^[A-Z]{5}$");
            assertThat(response)
                    .as("В ответе должно приходить большие латинские буквы из пяти штук" + response, isValid)
                    .isNotNull();
        });
    }

    public static void checkThatTheDownloadUpdateOfInformationStarted(String stepName, String response) {
        step(stepName, () -> {
            assertThat(response)
                    .as("В ответе должны приходить 5 заглавных латинских букв, получен: " + (response == null ? "null" : response))
                    .isNotNull()
                    .matches("^[A-Z]{5}$");
        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaJsonPatchPartialPatch20(String anyDocumentTypeCode, String id,
                                                                                    int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"CATALOGSPEC\" через JSON Patch (частичное) Patch", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("CATALOGS_CRUD_PATCH_ID_REQUEST_20"));
            Response response = givenAuthUser()
                    .body(requestMessage)
                    .patch(CATALOGS_CRUD_PATCH_ID_PATCH.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaJsonPatchPartialPatch15(String anyDocumentTypeCode, String id,
                                                                                    int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"CATALOGSPEC\" через JSON Patch (частичное) Patch", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("CATALOGS_CRUD_PATCH_ID_REQUEST_15"));
            Response response = givenAuthUser()
                    .body(requestMessage)
                    .patch(CATALOGS_CRUD_PATCH_ID_PATCH.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getXsdSchemaBySchemaNamePublish(String xsdSchemaName, int httpStatusCode) {
        return step("Получить xsd-схему по имени схемы \"publish\"", () -> {
            Response response = givenAuthUser()
                    .get(CATALOGS_SCHEMA_BYXSD.getUrl() + xsdSchemaName)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getXsdSchemaForDocumentTypeCatalog(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить xsd-схему по типу документа \"CATALOG\"", () -> {
            Response response = givenAuthUser()
                    .get(CATALOGS_SCHEMA_BY_DOCTYPE.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getOrGenerateJsonExampleByDocumentTypePublish(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить данные по типу документа \"PUBLISH\"", () -> {
            Response response = givenAuthUser()
                    .get(CATALOGS_SCHEMA_SAMPLE_BY_DOCTYPE.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchForDocumentsOfTheGivenTypeDictionaryByJsonNodes(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Поиск документов заданного типа \"DICTIONARY\"", () -> {
            String filePath = String.valueOf(getTempFileFromResource(getDocumentValue("CATALOGS_CRUD_FIND_REQUEST")));
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(CATALOGS_CRUD_FIND.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchForDocumentIdentifiersOfTheGivenTypeDictionaryByJsonNodes(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Поиск идентификаторов документов заданного типа \"DICTIONARY\"", () -> {
            String filePath = String.valueOf(getTempFileFromResource(getDocumentValue("CATALOGS_CRUD_FIND_REQUEST")));
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(CATALOGS_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static CatalogAttributs updateDocumentOfSpecifiedTypeDictionaryFull(CatalogAttributs attributsCatalog, String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа \"DICTIONARY\" (полное)", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true&skipUnchanged=false", CATALOGS_CRUD_UPDATE.getUrl(), anyDocumentTypeCode, id);
            Response response = givenAuthUser()
                    .body(attributsCatalog)
                    .put(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(CatalogAttributs.class);
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeDownloadPartialPatchRename(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"DOWNLOAD\" (частичное) PATCH c изменнёнными параметрами value, status", () -> {
            String filePath = getDocumentValue("CHED_CRUD_PATCH_REQUEST_RENAME");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            String url = String.format("%s/%s/%s?flagReindex=true&skipUnchanged=false", CHED_CRUD_PATCH.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .body(requestBody)
                    .patch(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getInformationAboutDirectoryByItsCodeAndDataSource(String dictCode, String sourceCode, int httpStatusCode) {
        return step("Получить справочник по его коду и источнику данных", () -> {
            String url = String.format("%s/%s/%s", CATALOGS_DICT.getUrl(), sourceCode, dictCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDescriptionAllTypesOfDocumentsCatalogs(int httpStatusCode) {
        return step("Получить описание всех типов документов \"CATALOG\",\"SOURCE\",\"DICTIONARY\",\"PUBLISH\",\"CATALOGSPEC\" модуля \"CATALOGS\"", () -> {
            Response response = givenAuthUser()
                    .get(CATALOGS_DOCUMENT_TYPES_ALL.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getInformationAboutLoadedDataInTheDirectoryByItsCodeAndDataSource(String dictCode, String sourceCode, int httpStatusCode) {
        return step("Получить справочник с загруженными данными по его коду и источнику данных", () -> {
            String url = String.format("%s/%s/%s", CATALOGS_DICT_ENTRIES.getUrl(), sourceCode, dictCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDescriptionOfDocumentTypeCatalogspec(int httpStatusCode) {
        return step("Получить описание типа документа \"CATALOGSPEC\" по модулю \"CATALOGS\"", () -> {
            Response response = givenAuthUser()
                    .get(CATALOGS_DOCUMENT_TYPES_CATALOGSPEC.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getInformationAboutAllNonEmptyDirectories(int httpStatusCode) {
        return step("Получить информацию обо всех непустых каталогах", () -> {
            String url = CATALOGS_NOEMPTY.getUrl();
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getInformationAboutNonEmptyDirectoriesBySourceCode(String sourceCode, int httpStatusCode) {
        return step("Получить информацию о непустых каталогах по коду источника", () -> {
            String url = String.format("%s/%s/", CATALOGS_NOEMPTY.getUrl(), sourceCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getInformationAboutLoadedDataInTheDirectoryByDictId(String dictId, int httpStatusCode) {
        return step("Получить информацию о загруженных данных в справочник по dictId", () -> {
            String url = String.format("%s/%s/", CATALOGS_DICT_ENTRIES_DICT_ID.getUrl(), dictId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getInformationAboutAllDirectories(int httpStatusCode) {
        return step("Получить информацию обо всех справочниках", () -> {
            String url = (CATALOGS_DICT_ALL.getUrl());
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getInformationAboutTheSpecificationOfAttributesOfDirectory(String catalogCode, String sourceCode,
                                                                                      int httpStatusCode) {
        return step("Получить информацию о спецификации атрибутов каталога по его коду и источнику данных", () -> {
            String url = String.format("%s/%s/%s/", CATALOGS_SPECS.getUrl(), sourceCode, catalogCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getInformationAboutAllCatalogs(int httpStatusCode) {
        return step("Получить информацию обо всех каталогах", () -> {
            String url = String.format("%s/", CATALOGS_ALL.getUrl());
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getXsdSchemaDescriptionInJsonFormatByDocumentType(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить описание xsd-схемы в json-формате по типу документа", () -> {
            String url = String.format("%s/", CATALOGS_SCHEMA_JSON_REPRESENTATION.getUrl() + anyDocumentTypeCode);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getJsonExampleBySchemaName(String xsdSchemaName, int httpStatusCode) {
        return step("Получить json-пример по имени схемы", () -> {
            String url = String.format("%s/", CATALOGS_SCHEMA_BY_XSD.getUrl() + xsdSchemaName);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getPublishingProcessAndPublishingResultDataById(String publishProcessId, int httpStatusCode) {
        return step("Получить данные процесса публикации и результата публикации по ид", () -> {
            String url = String.format("%s/%s/", CATALOGS_DATA_BUFF.getUrl(), publishProcessId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getLogEntriesOfDocumentVirtualEntityOfCertainTypeInCatalogs(String anyDocumentTypeCode,
                                                                                       String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа в catalogs", () -> {
            String url = String.format("%s/%s/%s/%s/", CATALOGS_LOG_DOC_ID.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getLogEntriesOfDocumentAndVirtualEntitiesWithTheSameIdInCatalogs(String docId, String sort,
                                                                                            int httpStatusCode) {
        return step("Получить записи лога документа и виртуальных сущностей с тем же идентификатором в catalogs", () -> {
            String url = String.format("%s/%s/%s/%s/", CATALOGS_LOG_DOC_ID.getUrl(), docId, "allTypes", sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getReadTheDocumentsInTheBackTypeCatalogByMassiveIdentifiers(String anyDocumentTypeCode,
                                                                                       int httpStatusCode) {
        return step("Получить документы заданного типа \"CATALOG\" по массиву идентификаторов", () -> {
            String url = String.format("%s/%s/", CATALOGS_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("CATALOGS_CRUD_FETCH_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDocumentOfTheSpecifiedTypeCatalogByIdentifier(String anyDocumentTypeCode, String id,
                                                                            int httpStatusCode) {
        return step("Получить документ заданного типа \"CATALOG\" по идентификатору", () -> {
            String url = String.format("%s/%s/%s/", CATALOGS_CRUD_FETCH.getUrl(), anyDocumentTypeCode, id);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getDataOnPublishingProcessesAndPublishingResultsOfCatalogByItsCodeAndDataSource
            (String catalogCode, String page, String size, String sourceCode, int httpStatusCode) {
        return step("Получить данные процессов публикации и результатов публикации каталога по его коду и источнику данных", () -> {
            String url = String.format("%s/%s/%s/%s/%s/", CATALOGS_DATA_BUFF_PUBLISH.getUrl(), sourceCode, catalogCode, page, size);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;

        });
    }

    public static Response getDirectoryDataByItsCodeAndDataSource(String dictCode, String page, String size, String sourceCode,
                                                                  int httpStatusCode) {
        return step("Получить данные справочника по его коду и источнику данных", () -> {
            String url = String.format("%s/%s/%s/%s/%s/", CATALOGS_DATA_DICT.getUrl(), sourceCode, dictCode, page, size);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getTemporaryDirectoryDataByItsCodeAndDataSourceFilteredByPublicationStatuses
            (String catalogCode, String page, String size, String sourceCode, String statuses, int httpStatusCode) {
        return step("Получить данные временного каталога по его коду и источнику данных, отфильтрованных по статусам публикации", () -> {
            String url = String.format("%s/%s/%s/%s/%s/%s/", CATALOGS_DATA_BUFF_CATALOG.getUrl(), sourceCode, catalogCode, statuses, page, size);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getTheNumberOfDocumentsOfTheSpecifiedTypePublish(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов заданного типа \"PUBLISH\"", () -> {
            String url = String.format("%s/%s/", CATALOGS_CRUD_COUNT.getUrl(), anyDocumentTypeCode);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getTemporaryCatalogDataByPublicationDocumentIdAndPublicationStatus(String publishDocId, String
            statuses, int httpStatusCode) {
        return step("Получить данные временного каталога по ид документа публикации и статусам публикации", () -> {
            String url = String.format("%s/%s/%s/", CATALOGS_DATA_BUFF_CATALOG_PUBLISH_DOC_ID.getUrl(), publishDocId, statuses);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeReceiveTheNumberOfDocumentsOfTheSpecifiedTypePublish(Response response) {
        step("Проверить, что получаем общее количество количество документов заданного типа \"PUBLISH\" на текущий день", () -> {
            Assertions.assertThat(response)
                    .as("В ответе должно приходить числовое значение")
                    .isNotNull();
        });
    }

    public static Response getGeometriesByDocument(String catalogEntryId, int httpStatusCode) {
        return step("Получить геометрию документа \"catalogEntryId\"", () -> {
            String url = String.format("%s/%s/", CATALOGS_GEO_FIND.getUrl(), catalogEntryId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getFullDetailsOfVirtualEntityDocumentLogEntryInCatalogs(String logId, int httpStatusCode) {
        return step("Получить полную информацию записи лога документа в catalogs", () -> {
            String url = String.format("%s/%s/", CATALOGS_LOG_ROW.getUrl(), logId);

            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getListOfSourceCodes(int httpStatusCode) {
        return step("Получить список кодов источников данных каталога", () -> {
            String url = String.format("%s/", CATALOGS_SOURCE_CODES.getUrl());
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getInformationOnPublishingProcesses(String id, int httpStatusCode) {
        return step("Получить информацию реестра по процессам публикации данных каталога", () -> {
            String url = String.format("%s/%s/", CATALOGS_PUBLISH.getUrl(), id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getTheNumberOfRecordsInTemporaryDirectoryByItsCodeAndDataSource
            (String catalogCode, String sourceCode, String statuses, int httpStatusCode) {
        return step("Получить количество записей временного каталога по его коду и источнику данных, отфильтрованных по статусам публикации", () -> {
            String url = String.format("%s/%s/%s/%s/", CATALOGS_DATA_BUFF_CATALOG_COUNT.getUrl(), sourceCode, catalogCode, statuses);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeGetTheNumberOfRecordsOfTheTemporaryDirectoryByItsCodeAndDataSource(Response response) {
        step("Проверить, что получаем количество записей временного каталога по его коду и источнику данных, отфильтрованных по статусам публикации", () -> {
            Assertions.assertThat(response)
                    .as("В ответе должно приходить числовое значение")
                    .isNotNull();
        });
    }

    public static Response getInformationAboutThePublicationStatusInOdpms(String catalogCode, String sourceCode,
                                                                          String systemObjectId, int httpStatusCode) {
        return step("Получить информацию о статусе публикации в ОДОПМ", () -> {
            String url = String.format("%s/%s/%s/%s/", CATALOGS_ODOPM_STATUS.getUrl(), sourceCode, catalogCode, systemObjectId);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getTheCurrentNumberOfDirectoryEntries(int httpStatusCode) {
        return step("Получить текущее количество записей каталогов", () -> {
            String url = String.format("%s/", CATALOGS_DATA_CATALOG_COUNTS.getUrl());
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getTypedDirectoryDataByGlobalObjectIdentifier(String catalogCode, String globalIds,
                                                                         String sourceCode, int httpStatusCode) {
        return step("Получить типизированные данные каталога по ид глобальных идентификаторов объектов", () -> {
            String url = String.format("%s/findByGlobalIds/%s/%s?globalIds=%s",
                    CATALOGS_DATA_CATALOG_DATA.getUrl(),
                    sourceCode,
                    catalogCode,
                    globalIds);

            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getTypedDataOfCatalogByItsCodeAndDataSource(String catalogCode, String page, String size,
                                                                       String sourceCode, int httpStatusCode) {
        return step("Получить типизированные данные каталога по его коду и источнику данных", () -> {
            String url = String.format("%s/%s/%s/%s/%s?hideDeleted=true&resolveRefs=true",
                    CATALOGS_DATA_CATALOG_DATA.getUrl(), sourceCode, catalogCode, page, size);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getTypedDirectoryDataByGlobalEntryIdentifiers(int httpStatusCode) {
        return step("Получить типизированные данные каталога по ид глобальных идентификаторов записей", () -> {
            String url = String.format("%s/", CATALOGS_DATA_CATALOG_DATA_FIND_BY.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("CATALOGS_DATA_CATALOG_DATA_FIND_BY_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response saveTheStatusesAndPublicationsOfTheCatalogDataInTheOdpms(String publishDocId, int httpStatusCode) {
        return step("Сохранить статусы и публикации данных каталога в ОДОПМ", () -> {
            String url = String.format("%s/%s/", CATALOGS_ODOPM_PUBLISH.getUrl(), publishDocId);
            String requestBody = readStringFromFile(getDocumentValue("CATALOGS_ODOPM_PUBLISH_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheStatusesAndPublicationsOfTheCatalogDataAreSavedInTheOdpms(Response response) {
        step("Проверить, что сохраняются статусы и публикации данных каталога в ОДОПМ", () -> {
            CatalogsProcessResponse catalogsProcessResponse = response.as(CatalogsProcessResponse.class);
            assertThat(catalogsProcessResponse.getProcessId())
                    .as("processId и publishProcessId должны быть разными")
                    .isNotEqualTo(catalogsProcessResponse.getPublishProcessId());
        });
    }
    public static CatalogsPublishRoot createDocumentOfTheSpecifiedTypePublish(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать документ заданного типа \"PUBLISH\"", () -> {
            String url = String.format("%s/%s?flagReindex=true", CATALOGS_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("CATALOGS_CRUD_CREATE_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(CatalogsPublishRoot.class);
        });
    }

    public static void checkThatAsubscriberCodeOfTheFileCatalogSupplierIsCreated(CatalogsPublishRoot actualDocumentSend, String
            expectedFileCatalogSupplierSend) {
        step("Проверить, что создаётся catalogSupplier документа заданного типа" + expectedFileCatalogSupplierSend, () -> {
            String actualSendFileIdValue = actualDocumentSend.getPublish().getCatalogSupplier();
            Assertions.assertThat(actualSendFileIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedFileCatalogSupplierSend, actualSendFileIdValue)
                    .isEqualTo(expectedFileCatalogSupplierSend);
        });
    }

    public static void checkThatAsubscriberCodeOfTheFileCatalogRecipientIsCreated(CatalogsPublishRoot actualDocumentSend, String
            expectedFileCatalogRecipientSend) {
        step("Проверить, что создаётся catalogRecipient документа заданного типа" + expectedFileCatalogRecipientSend, () -> {
            String actualSendFileIdValue = actualDocumentSend.getPublish().getCatalogRecipient();
            Assertions.assertThat(actualSendFileIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedFileCatalogRecipientSend, actualSendFileIdValue)
                    .isEqualTo(expectedFileCatalogRecipientSend);
        });
    }

    public static void checkThatAsubscriberCodeOfTheFileCatalogCodeIsCreated(CatalogsPublishRoot actualDocumentSend, String
            expectedFileCatalogCodeSend) {
        step("Проверить, что создаётся catalogCode документа заданного типа" + expectedFileCatalogCodeSend, () -> {
            String actualSendFileIdValue = String.valueOf(actualDocumentSend.getPublish().getCatalogCode());
            Assertions.assertThat(actualSendFileIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedFileCatalogCodeSend, actualSendFileIdValue)
                    .isEqualTo(expectedFileCatalogCodeSend);
        });
    }

    public static void verifyThatDocumentOfTheSpecifiedTypePublishIsBeingCreated(CatalogsPublishRoot actualDocumentSend, String
            expectedFileCatalogSupplierSend, String expectedFileCatalogRecipientSend, String expectedFileCatalogCodeSend) {
        step("Проверить, что создаётся документ заданного типа \"PUBLISH\"", () -> {
            checkThatAsubscriberCodeOfTheFileCatalogSupplierIsCreated(actualDocumentSend, expectedFileCatalogSupplierSend);
            checkThatAsubscriberCodeOfTheFileCatalogRecipientIsCreated(actualDocumentSend, expectedFileCatalogRecipientSend);
            checkThatAsubscriberCodeOfTheFileCatalogCodeIsCreated(actualDocumentSend, expectedFileCatalogCodeSend);
        });
    }

    public static CatalogsPublishRoot deleteDocumentOfTheSpecifiedTypePublish(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"PUBLISH\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", CATALOGS_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenAuthUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(CatalogsPublishRoot.class);
        });
    }

    public static void verifyThatDocumentOfTheSpecifiedTypePublishIsBeingDelete(CatalogsPublishRoot actualDocumentSend, String
            expectedFileCatalogSupplierSend, String expectedFileCatalogRecipientSend, String expectedFileCatalogCodeSend) {
        step("Проверить, что удаляется документ заданного типа \"PUBLISH\"", () -> {
            checkThatAsubscriberCodeOfTheFileCatalogSupplierIsCreated(actualDocumentSend, expectedFileCatalogSupplierSend);
            checkThatAsubscriberCodeOfTheFileCatalogRecipientIsCreated(actualDocumentSend, expectedFileCatalogRecipientSend);
            checkThatAsubscriberCodeOfTheFileCatalogCodeIsCreated(actualDocumentSend, expectedFileCatalogCodeSend);
        });
    }

    public static ErknmData deleteAgainDocumentOfTheSpecifiedTypePublish(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ повторно заданного типа \"PUBLISH\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", CATALOGS_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenAuthUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheDocumentWasActuallyDeletedForTheGivenTypePublish(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что документ действительно удалился для заданного типа \"PUBLISH\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            Assertions.assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }
    public static Response getDataFromTheCurrentPublishingProcess(String publishProcessId, int httpStatusCode) {
        return step("Получить данные текущего процесса публикации", () -> {
            String url = String.format("%s/%s/", CATALOGS_DATA_BUFF_PROCESS_MODEL.getUrl(), publishProcessId);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response receiveMessageSentToTheOdpmc(String catalogCode, String sourceCode, String systemObjectId, int httpStatusCode) {
        return step("Получить сообщение, направляемое в ОДОПМ", () -> {
            String url = String.format("%s/%s/%s?systemObjectId=%s",  CATALOGS_ODOPM_MESSAGE.getUrl(), sourceCode, catalogCode, systemObjectId);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}

