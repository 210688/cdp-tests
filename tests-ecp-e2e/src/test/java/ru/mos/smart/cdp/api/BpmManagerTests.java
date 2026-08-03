package ru.mos.smart.cdp.api;

import api.steps.cdp.bpmManager.BpmManagerApiSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.erknm.ErknmData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static api.steps.cdp.bpmManager.BpmManagerApiSteps.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.*;
import static api.steps.cdp.bpmManager.BpmManagerApiSteps.checkThatTheRequestIsBeingSentAndReceiveCode200;
import static utils.AssertionUtils.JsonAssertions.checkJsonBlockEquality;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.ErrorMessageApi.*;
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

    @AllureId("34955")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm-manager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить список прикладных приложений")
    @Description("Проверить, что получаем список прикладных приложений")
    void getListOfApplicationApplications() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_MANAGER_APPREGISTRY_ALL_CODE_RESPONSE"));
        Response response = BpmManagerApiSteps.getListOfApplicationApplications("AUTOTEST", SC_OK);
        checkJsonEquality("Проверить, что получаем список прикладных приложений",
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

    @Test
    @AllureId("34977")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("bpm-manager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с одним пустым полем \"systemCode\"")
    @Description("Проверить, что получаем прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с одним пустым полем \"systemCode\"")
    void getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithOneEmptyFieldSystemCode() throws
            IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_MANAGER_APPREGISTRY_FORBP_RESPONSE"));
        Response response = BpmManagerApiSteps.getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithOneEmptyFieldSystemCode
                ("apurisAddIS_AddIS", "", SC_OK);
        checkJsonEquality("Проверить, что получаем прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с одним пустым полем \"systemCode\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("34978")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("bpm-manager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с двумя \"processDefinitionKey\"")
    @Description("Проверить, что получаем прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с двумя \"processDefinitionKey\"")
    void getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithTwoProcessDefinitionKey() {
        ErknmData errorMessage = BpmManagerApiSteps.getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithTwoProcessDefinitionKey
                ("apurisAddIS_AddIS", "apurisAddIS_AddIS", "APURIS", SC_NOT_FOUND);
        BpmManagerApiSteps.verifyThatWeAreReceivingAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithTwoProcessDefinitionKey(errorMessage, BP_NOT_FOUND_IN_THE_REGISTRY.content);
    }

    @Test
    @AllureId("34979")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("bpm-manager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с двумя \"systemCode\"")
    @Description("Проверить, что получаем прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с двумя \"systemCode\"")
    void getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithTwoSystemCode() {
        ErknmData errorMessage = BpmManagerApiSteps.getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithTwoSystemCode
                ("apurisAddIS_AddIS", "APURIS", "APURIS", SC_BAD_REQUEST);
        BpmManagerApiSteps.verifyThatWeAreReceivingAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithTwoSystemCode(errorMessage, INCORRECT_SYSTEM_CODE_APURIS.content);
    }

    @Test
    @AllureId("34980")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("bpm-manager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить прикладное приложение для бизнес-процесса из Реестра бизнес-процессов со всеми пустыми полями")
    @Description("Проверить, что получаем прикладное приложение для бизнес-процесса из Реестра бизнес-процессов со всеми пустыми полями")
    void getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithAllFieldsEmpty() {
        Response errorMessage = BpmManagerApiSteps.getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithAllFieldsEmpty
                ("", "", SC_NOT_FOUND);
        verifyThatWeAreReceivingAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithAllFieldsEmpty(errorMessage);
    }

    @Test
    @AllureId("34981")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("bpm-manager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить прикладное приложение для бизнес-процесса из Реестра бизнес-процессов из спецсимволов")
    @Description("Проверить, что получаем прикладное приложение для бизнес-процесса из Реестра бизнес-процессов из спецсимволов")
    void getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryFromSpecialCharacters() {
        ErknmData errorMessage = BpmManagerApiSteps.getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryFromSpecialCharacters
                ("!", "APURIS", SC_BAD_REQUEST);
        BpmManagerApiSteps.verifyThatWeAreReceivingAnApplicationForBusinessProcessFromTheBusinessProcessRegistryFromSpecialCharacters(errorMessage, BUSINESS_PROCESS_DOES_NOT_BELONG_TO_THE_SYSTEM.content);
    }

    @Test
    @AllureId("34982")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("bpm-manager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с недостающими правами")
    @Description("Проверить, что получаем прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с недостающими правами")
    void getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithMissingRights() {
        ErknmData errorMessage = BpmManagerApiSteps.getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithMissingRights
                ("apurisAddIS_AddIS", "APURIS", SC_FORBIDDEN);
        BpmManagerApiSteps.verifyThatWeAreReceivingAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithMissingRights(errorMessage, CURRENT_USER_DOES_NOT_HAVE_ACCESS_TO_THIS_ACTION.content);
    }

    @Test
    @AllureId("34983")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("bpm-manager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить прикладное приложение для бизнес-процесса из Реестра бизнес-процессов c методом post")
    @Description("Проверить, что получаем прикладное приложение для бизнес-процесса из Реестра бизнес-процессов c методом post")
    void getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithThePostMethod() {
        ErknmData errorMessage = BpmManagerApiSteps.getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithThePostMethod
                ("apurisAddIS_AddIS", "APURIS", SC_INTERNAL_SERVER_ERROR);
        BpmManagerApiSteps.verifyThatWeAreReceivingAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithThePostMethod(errorMessage, REQUEST_METHOD_POST_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34956")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm-manager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить список прикладных приложений с одним пустым полем \"systemCode\"")
    @Description("Проверить, что получаем список прикладных приложений с одним пустым полем \"systemCode\"")
    void getListOfApplicationApplicationsWithOneEmptyFieldSystemCode() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_MANAGER_APPREGISTRY_ALL_RESPONSE"));
        Response response = BpmManagerApiSteps.getListOfApplicationApplicationsWithOneEmptyFieldSystemCode(SC_OK);
        checkJsonBlockEquality("Проверить, что получаем список прикладных приложений",
                expectedResponse, response, "code", "AUTOTEST");
    }

    @Test
    @AllureId("34958")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("bpm-manager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить список прикладных приложений с двумя \"AUTOTEST\"")
    @Description("Проверить, что получаем список прикладных приложений с двумя \"AUTOTEST\"")
    void getListOfApplicationApplicationsWithTwoAutotest() {
        ErknmData errorMessage = BpmManagerApiSteps.getListOfApplicationApplicationsWithTwoAutotest
                ("AUTOTEST", "AUTOTEST", SC_BAD_REQUEST);
        BpmManagerApiSteps.checkThatWeGetListOfApplicationsWithTwoAutotest(errorMessage, INCORRECT_SYSTEM_CODE_AUTOTEST.content);
    }

    @Test
    @AllureId("34960")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("bpm-manager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить список прикладных приложений из спецсимволов")
    @Description("Проверить, что получаем список прикладных приложений из спецсимволов")
    void getListOfApplicationApplicationsFromSpecialCharacters() {
        ErknmData errorMessage = BpmManagerApiSteps.getListOfApplicationApplicationsFromSpecialCharacters
                ("!", SC_BAD_REQUEST);
        BpmManagerApiSteps.checkThatWeGetListOfApplicationsFromSpecialCharacters(errorMessage, INCORRECT_SYSTEM_CODE_CHARACTERS.content);
    }

    @Test
    @AllureId("34961")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("bpm-manager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить список прикладных приложений с недостающими правами")
    @Description("Проверить, что получаем список прикладных приложений с недостающими правами")
    void getListOfApplicationApplicationsWithMissingRights() {
        ErknmData errorMessage = BpmManagerApiSteps.getListOfApplicationApplicationsWithMissingRights
                ("AUTOTEST", SC_FORBIDDEN);
        BpmManagerApiSteps.checkThatWeGetListOfApplicationsWithMissingRights(errorMessage, CURRENT_USER_DOES_NOT_HAVE_ACCESS_TO_THIS_ACTION.content);
    }

    @Test
    @AllureId("34962")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("bpm-manager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить список прикладных приложений c методом post")
    @Description("Проверить, что получаем список прикладных приложений c методом post")
    void getListOfApplicationApplicationsWithThePostMethod() {
        ErknmData errorMessage = BpmManagerApiSteps.getListOfApplicationApplicationsWithThePostMethod
                ("AUTOTEST", SC_INTERNAL_SERVER_ERROR);
        BpmManagerApiSteps.checkThatWeGetListOfApplicationsWithThePostMethod(errorMessage, REQUEST_METHOD_POST_NOT_SUPPORTED.content);
    }
}
