package ru.mos.smart.cdp.api;

import api.steps.cdp.bpmManager.BpmManagerApiSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static api.steps.cdp.bpmManager.BpmManagerApiSteps.checkThatTheRequestIsBeingSentAndReceiveCode200;
import static api.steps.cdp.bpmManager.BpmManagerApiSteps.verifyThatWeAreReceivingAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithOneEmptyProcessDefinitionKeyField;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.FileUtils.readStringFromFile;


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

    @Test
    @AllureId("34975")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm-manager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить прикладное приложение для бизнес-процесса из Реестра бизнес-процессов")
    @Description("Проверить, что получаем прикладное приложение для бизнес-процесса из Реестра бизнес-процессов")
    void getAnApplicationForBusinessProcessFromTheBusinessProcessRegistry() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_MANAGER_APPREGISTRY_FORBP_RESPONSE"));
        Response response = BpmManagerApiSteps.getAnApplicationForBusinessProcessFromTheBusinessProcessRegistry
                ("apurisAddIS_AddIS", "APURIS", SC_OK);
        checkJsonEquality("Проверить, что получаем прикладное приложение для бизнес-процесса из Реестра бизнес-процессов",
                expectedResponse, response);
    }

    @Test
    @AllureId("34976")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("bpm-manager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с одним пустым полем \"processDefinitionKey\"")
    @Description("Проверить, что получаем прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с одним пустым полем \"processDefinitionKey\"")
    void getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithOneEmptyFieldProcessDefinitionKey() {
        Response errorMessage = BpmManagerApiSteps.getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithOneEmptyFieldProcessDefinitionKey
                ("", "APURIS", SC_NOT_FOUND);
        verifyThatWeAreReceivingAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithOneEmptyProcessDefinitionKeyField(errorMessage);
    }
}
