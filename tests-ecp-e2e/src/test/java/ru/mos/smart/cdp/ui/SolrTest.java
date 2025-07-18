package ru.mos.smart.cdp.ui;

import com.codeborne.selenide.FileDownloadMode;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.UserParameter;
import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.testBase.CdpTestBase;
import static com.codeborne.selenide.Configuration.fileDownload;

import static com.codeborne.selenide.FileDownloadMode.FOLDER;
import static data.enums.Sidebar.SEARCH_MANAGEMENT;
import static data.enums.Sidebar.SETTINGS;


@Epic("OASI")
@Feature("CDP")
@Story("SOLR")
public class SolrTest extends CdpTestBase {
    //@Test
    @Flaky
    @AllureId("20052")
    @Owner("Soldatov")
    @Layer("ui")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("solr"), @Tag("search"), @Tag("positive"), @Tag("cdp"),
            @Tag("platform"), @Tag("flakyTest")})
    @UserParameter(1)
    @DisplayName("Скачать отчёт из 'Панели управления данными подсистемы поиска' ")
    @Description("Проверить, что скачивается отчет в формате xlsx")
    void checkSearchSolrCoresTest() {
        fileDownload = FOLDER;
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, SEARCH_MANAGEMENT);
        solrPage
                .checkVisibleBlockData()
                .goToDownloadingReport()
                .checkDownloadReport();
    }
}
