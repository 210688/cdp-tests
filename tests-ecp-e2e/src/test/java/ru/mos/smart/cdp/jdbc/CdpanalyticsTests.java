package ru.mos.smart.cdp.jdbc;

import api.steps.cdp.jdbc.CdpanalyticsSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageOnly;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;

@Epic("OASI")
@Feature("CDP")
@Story("CDPANALYTICS")
public class CdpanalyticsTests {

    @Test
    @Comment("Нужно добавить учётки на сервер")
    @OnPreprodAndStageOnly
    @AllureId("20676")
    @Owner("Gordienko")
    @Layer("api")
    @Flaky
    @Disabled("Тест нестабилен")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("positive"), @Tag("cdpanalytics"), @Tag("onlyStageAndPreprod"), @Tag("flaky")})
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

