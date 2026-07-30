package ru.mos.smart.cdp.api;

import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import static api.steps.cdp.bpmManager.BpmManagerApiSteps.checkThatTheRequestIsBeingSentAndReceiveCode200;
import static org.apache.http.HttpStatus.SC_OK;


@Epic("OASI")
@Feature("CDP")
@Story("BPM-MANAGER")
public class BpmManagerTests {
    @Test
    @Comment(issue = "падает постоянно 503, нужно просить менеждеров, чтобы поднимали сервис или разбирались в чём дело")
    @AllureId("21252")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm-manager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Сервис компиляции скриптов из справочника MyTasksSettings для указанного префикса бизнес процесса")
    @Description("Проверить, что запрос отправляется и приходит код 200")
    void serviceForCompilingScriptsFromTheMyTasksSettings() {
        checkThatTheRequestIsBeingSentAndReceiveCode200("apgr", SC_OK);
    }
}
