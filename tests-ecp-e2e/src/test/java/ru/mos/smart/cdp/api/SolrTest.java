package ru.mos.smart.cdp.api;

import api.steps.cdp.solr.SolrSteps;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import models.cdp.solr.SolrModel;
import pages.cdp.api.SolrPage;


import static api.steps.cdp.solr.SolrSteps.checkGeneralSearch;
import static api.steps.cdp.solr.SolrSteps.checkMessageFromServer;
import static data.enums.ResponseFromServer.JSON_PARSE_ERROR;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_OK;

@Epic("OASI")
@Feature("CDP")
@Story("SOLR")
public class SolrTest {
    @Test
    @AllureId("20330")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("solr"), @Tag("search"), @Tag("positive"), @Tag("cdp")})
    @DisplayName("Получить информацию об списке имен ядер")
    @Description("Проверить, что в ответе содержится наличие имени ядра \"cdp\" ")
    void checkSearchSolrCoresTest() {
        SolrPage solrPage = new SolrPage();
        Response response = SolrSteps.getSolrCores(SC_OK);
        solrPage.checkSolrNames(response);
    }

    @Test
    @AllureId("21251")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("solr"), @Tag("search"), @Tag("negative"), @Tag("cdp")})
    @DisplayName("Общий поиск для поиска документов с телом запроса со сваггера")
    @Description("Проверить, что на запрос с телом по умолчанию приходит 400 код с ошибкой: JSON parse error")
    void runQueryV1SolrCommonWithDefaultBody() {
        SolrModel errorMessage = checkGeneralSearch(SC_BAD_REQUEST);
        checkMessageFromServer(errorMessage, String.valueOf(JSON_PARSE_ERROR));
    }
}
