package ru.mos.smart.cdp.api;

import api.steps.cdp.solr.SolrSteps;
import helpers.junit.annotations.Defect;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.search.GeneralSearchRequest;
import models.cdp.search.SearchData;
import models.cdp.solr.CoresAndTypes;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.download.FileDownloadManager;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static api.steps.cdp.solr.SolrSteps.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.filestore.FileStoreHelper.clearTempDirectory;
import static java.lang.System.getProperty;
import static java.nio.file.Paths.get;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.apache.http.HttpStatus.SC_OK;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.AssertionUtils.JsonAssertions.checkZipEquality;
import static utils.ErrorMessage.POST_NOT_SUPPORTED;
import static utils.FileUtils.readStringFromFile;
import static utils.SoftAssertUtils.assertAll;

@Epic("OASI")
@Feature("CDP")
@Story("SEARCH")
public class SearchTests {

    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "filesForTemp").toString();
    private static final String FILE_NAME = "searchSettings_2025-05-06T12:00:45.709.xlsx";

    @Test
    @AllureId("21945")
    @Owner("Soldatov")
    @Layer("api")
    @DisplayName("Запросить список ядер подсистем")
    @Description("Проверить, что в ответ приходит список ядер подсистем")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("search"),
            @Tag("platform")})
    void checkListOfCoresAndDocumentTypes() {
        CoresAndTypes coresAndType = getCoresAndTypes(SC_OK);
        checkAttrCores(coresAndType,
                "7b5c8779-f18f-47cc-ab4d-6d1c08eea7c0",
                "EXTRAS_MANAGEMENT_USER-REG-REQUEST",
                "Заявка на регистрацию пользователей");
        assertAll();
    }

    @Test
    @AllureId("22667")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("search"),
            @Tag("platform")})
    @DisplayName("Запросить список ядер и типов документов с методом который не поддерживается")
    @Description("Проверить, что при отправке запроса с методом POST приходит 500 код с ошибкой: Request method 'POST'" +
            " not supported")
    void requestAListOfKernelsAndDocumentTypesWithPostMethod() {
        SearchData errorMessage = SolrSteps.searchV1SolrAdminCoresAndTypes(SC_INTERNAL_SERVER_ERROR);
        checkMessageFromServer(errorMessage, POST_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("24456")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("search"),
            @Tag("platform")})
    @DisplayName("Запрос даты последнего обновления конфигурации")
    @Description("Проверить, что приходит запрос даты последнего обновления конфигурации")
    void queryTheDateOfTheLastConfigurationUpdate() {
        Response response = SolrSteps.checkThatTheRequestForTheDateOfTheLastConfigurationUpdateIsReceived(SC_OK);
        SolrSteps.checkResponseNotNull(response);
    }

    @Test
    @AllureId("24464")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("platform"), @Tag("search")})
    @DisplayName("Общий поиск по параметрам")
    @Description("Проверить, что возвращаются результаты поиска")
    @Link("https://smart-predprod.mos.ru/app/sys/search/swagger-ui.html#/search-controller/commonSearchUsingPOST")
    void generalSearchInSolr() {
        GeneralSearchRequest generalSearchRequest = GeneralSearchRequest.builder()
                .common("test")
                .fieldList(List.of("field1"))
                .filterQuery(List.of("filter1"))
                .groupResultBy("BY_CORES")
                .jsonFacet("facet")
                .page(1)
                .pageSize(10)
                .query("query")
                .sort("asc")
                .types(List.of("EXTRAS_MANAGEMENT_USER-REG-REQUEST"))
                .build();

        Response response = generalSearchSolr(generalSearchRequest, SC_OK);
    }

    @Test
    @AllureId("24465")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("platform"), @Tag("search")})
    @DisplayName("Запрос через синтаксис \"*БСА* AND *Лужники*\" подсистемы поиска DRONE")
    @Description("Проверить, что возвращаются результаты поиска")
    @Link("https://smart-predprod.mos.ru/app/sys/search/swagger-ui.html#/search-controller/querySearchUsingPOST")
    void querySearchInSolr() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("QUERY_SEARCH_SOLR_RESPONSE"));
        GeneralSearchRequest searchRequest = GeneralSearchRequest.builder()
                .sort("flyby_date desc")
                .query("(contract_funCustomerName:(*БСА* AND *Лужники*)) " +
                        "OR (request_constructor:(*БСА* AND *Лужники*))")
                .page(0)
                .pageSize(20)
                .types(List.of("DRONE_DRONE_REQUEST"))
                .build();
        Response response = searchQuerySolr(searchRequest, SC_OK);
        checkJsonEquality("Проверить, что возвращаются результаты поиска",
                expectedResponse, response);
    }

    @Test
    @AllureId("24003")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("platform"), @Tag("search"), @Tag("cdp")})
    @DisplayName("Поиск документов по типу \"USERPROFILE\" и идентификатору")
    @Description("Проверить, что получаем поиск документов по типу \"USERPROFILE\" и идентификатору")
    void searchDocumentsByTypeUserprofileAndIdentifier() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("SEARCH_V1_SOLR_BY_IDS_RESPONSE"));
        Response response = SolrSteps.searchDocumentsByTypeUserprofileAndIdentifier(SC_OK);
        checkJsonEquality("Проверить, что получаем поиск документов по типу \"USERPROFILE\" и идентификатору",
                expectedResponse, response);
    }

    @Test
    @AllureId("24002")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("platform"), @Tag("search"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Выгрузить отчет по настройкам типа документа \"EXTRAS_MANAGEMENT_USER-REG-REQUEST\"")
    @Description("Проверить, что выгружается отчет по настройкам типа документа \"EXTRAS_MANAGEMENT_USER-REG-REQUEST\"")
    void downloadReportOnSettingsOfDocumentType() {
        final String expectedHeader =
                "Код поля Имя поля в SOLR Тип поля Множественность Индексировать";
        final Path downloadPath = Path.of(TEMP_PATH);

        String sanitizedFileName =
                sanitize(SearchTests.FILE_NAME);

        FileDownloadManager fileDownloadManager =
                new FileDownloadManager(downloadPath, sanitizedFileName);

        Response response =
                SolrSteps.downloadReportOnSettingsOfDocumentType(
                        "EXTRAS_MANAGEMENT_USER-REG-REQUEST",
                        SC_OK
                );

        Path downloadedFile =
                fileDownloadManager.downloadAndValidate(response, ".xlsx");

        fileDownloadManager.checkXlsxFileContent(
                downloadedFile.getFileName().toString(),
                expectedHeader
        );

        clearTempDirectory(TEMP_PATH);
    }

    @Test
    @AllureId("24452")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("platform"), @Tag("search"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить список ошибок конфигурации")
    @Description("Проверить, что получаем список ошибок конфигурации для административной страницы")
    void getListOfConfigurationErrors() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("SEARCH_V1_SOLR_ADMIN_ERRORS_RESPONSE"));
        Response response = SolrSteps.getListOfConfigurationErrors(SC_OK);
        checkJsonEquality("Проверить, что получаем список ошибок конфигурации для административной страницы",
                expectedResponse, response);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2093")
    @AllureId("24458")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("platform"), @Tag("search"), @Tag("cdp"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить список предупреждений о незначительных ошибках конфигурации")
    @Description("Проверить, что получаем список предупреждений о незначительных ошибках конфигурации")
    void getListOfWarningsAboutMinorConfigurationErrors() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("SEARCH_V1_SOLR_ADMIN_ERRORS_RESPONSE"));
        Response response = SolrSteps.getListOfWarningsAboutMinorConfigurationErrors(SC_OK);
        checkJsonEquality("Проверить, что получаем список предупреждений о незначительных ошибках конфигурации",
                expectedResponse, response);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2268")
    @AllureId("24453")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("platform"), @Tag("search"), @Tag("cdp"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Экспорт справочника APGR_APGR_APGR")
    @Description("Проверить, что получаем экспорт справочника APGR_APGR_APGR")
    void exportingTheApgrApgrApgrDirectory() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("SEARCH_V1_SOLR_ADMIN_EXPORT_DICTIONARIES_RESPONSE"));
        Response actualZip = SolrSteps.exportingTheApgrApgrApgrDirectory("APGR_APGR_APGR", SC_OK);
        checkZipEquality("Проверить, что получаем экспорт справочника APGR_APGR_APGR", expectedResponse, String.valueOf(actualZip));

    }
}