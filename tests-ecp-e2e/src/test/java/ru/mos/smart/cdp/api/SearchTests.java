package ru.mos.smart.cdp.api;

import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import ru.mos.smart.api.steps.cdp.solr.SolrSteps;
import ru.mos.smart.helpers.annotations.Layer;
import ru.mos.smart.models.search.GeneralSearchRequest;
import ru.mos.smart.models.search.SearchData;
import ru.mos.smart.models.solr.CoresAndTypes;

import java.util.List;

import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.apache.http.HttpStatus.SC_OK;
import static ru.mos.smart.api.steps.cdp.solr.SolrSteps.*;
import static ru.mos.smart.data.enums.DocumentValueProvider.getDocumentValue;
import static ru.mos.smart.helpers.utils.FileUtils.readStringFromFile;
import static ru.mos.smart.testutils.AssertionJsonUtils.JsonAssertions.checkJsonEquality;
import static ru.mos.smart.utils.ErrorMessage.POST_NOT_SUPPORTED;
import static ru.mos.smart.utils.SoftAssertUtils.assertAll;

@Epic("OASI")
@Feature("CDP")
@Story("SEARCH")
public class SearchTests {

    @Test
    @AllureId("21945")
    @Owner("Soldatov")
    @Layer("api")
    @DisplayName("Запросить список ядер подсистем")
    @Description("Проверить, что в ответ приходит список ядер подсистем")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("search")})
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
    @Tags({@Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod")})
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
    @Tags({@Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Запрос через синтаксис \"*БСА* AND *Лужники*\" подсистемы поиска DRONE")
    @Description("Проверить, что возвращаются результаты поиска")
    @Link("https://smart-predprod.mos.ru/app/sys/search/swagger-ui.html#/search-controller/querySearchUsingPOST")
    void querySearchInSolr() {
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
    void searchDocumentsByTypeUserprofileAndIdentifier() {
        String expectedResponse = readStringFromFile(getDocumentValue("SEARCH_V1_SOLR_BY_IDS_RESPONSE"));
        Response response = SolrSteps.searchDocumentsByTypeUserprofileAndIdentifier(SC_OK);
        checkJsonEquality("Проверить, что получаем поиск документов по типу \"USERPROFILE\" и идентификатору",
                expectedResponse, response);
    }
}