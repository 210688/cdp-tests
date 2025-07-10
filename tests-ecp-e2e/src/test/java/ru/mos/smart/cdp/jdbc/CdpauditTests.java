package ru.mos.smart.cdp.jdbc;

import api.steps.cdp.jdbc.CdpauditSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageOnly;
import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import static api.steps.cdp.jdbc.CdpauditSteps.testAuditTrail;
import static api.steps.cdp.jdbc.CdpauditSteps.testAuditTrailCdpMain;


@Epic("OASI")
@Feature("CDP")
@Story("CDPAUDIT")
public class CdpauditTests {
    //@Test
    @Flaky
    @Comment("Нужно переписывать метод на авторизацию")
    @OnPreprodAndStageOnly
    @AllureId("20514")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("positive"), @Tag("cdpaudit"), @Tag("onlyStageAndPreprod"), @Tag("flakyTest")})
    @DisplayName("Работоспособность сервиса cdpaudit")
    @Description("Проверить, что присутствуют данные в БД cdpaudit")
    public void performanceOfTheCdpauditService() {
        testAuditTrail();
        testAuditTrailCdpMain();
    }
}
