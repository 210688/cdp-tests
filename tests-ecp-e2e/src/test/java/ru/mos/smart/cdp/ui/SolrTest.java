package ru.mos.smart.cdp.ui;

import com.codeborne.selenide.FileDownloadMode;
import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import ru.mos.smart.helpers.annotations.Layer;
import ru.mos.smart.helpers.annotations.UserParameter;
import ru.mos.smart.tests.TestBase;

import static com.codeborne.selenide.Configuration.fileDownload;
import static ru.mos.smart.data.enums.Sidebar.SEARCH_MANAGEMENT;
import static ru.mos.smart.data.enums.Sidebar.SETTINGS;

@Epic("OASI")
@Feature("CDP")
@Story("SOLR")
public class SolrTest extends TestBase {
    @Test
    @AllureId("20052")
    @Owner("Soldatov")
    @Layer("ui")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("solr"), @Tag("search"), @Tag("positive"), @Tag("cdp")})
    @UserParameter(1)
    @DisplayName("Скачать отчёт из \"Панели управления данными подсистемы поиска\"")
    @Description("Проверить, что скачивается отчет в формате xlsx")
    void checkSearchSolrCoresTest() {
        fileDownload = FileDownloadMode.FOLDER;
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, SEARCH_MANAGEMENT);
        solrPage
                .checkVisibleBlockData()
                .goToDownloadingReport()
                .checkDownloadReport();
    }
}
