package ru.mos.smart.cdp.jdbc;

import api.steps.cdp.jdbc.CdpanalyticsSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageAndLcsOnly;
import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

@Epic("OASI")
@Feature("CDP")
@Story("CDPANALYTICS")
public class CdpanalyticsTests {

    @Test
    @Comment(description = "Запускается только на stage и пп")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("20676")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("positive"), @Tag("cdpanalytics"), @Tag("onlyStageAndPreprod"),
            @Tag("platform"), @Tag("flaky")})
    @DisplayName("Работоспособность сервиса cdpanalytics")
    @Description("Проверить, что присутствуют данные в БД cdpanalytics")
    public void performanceOfTheCdpanalyticsService() {
        CdpanalyticsSteps.testScriptResults();
        CdpanalyticsSteps.testDatabaseChangelog();
        CdpanalyticsSteps.testDatabaseChangelogLock();
        CdpanalyticsSteps.testProcess();
        CdpanalyticsSteps.testRights();
        CdpanalyticsSteps.testTask();
        CdpanalyticsSteps.testTaskRight();
    }
}

