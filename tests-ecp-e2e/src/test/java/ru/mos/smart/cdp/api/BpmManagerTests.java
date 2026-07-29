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

import static api.steps.cdp.bpmManager.BpmManagerApiSteps.checkThatTheRequestIsBeingSentAndReceiveCode200;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.*;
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
    @AllureId("34956")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm-manager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить список прикладных приложений с одним пустым полем \"systemCode\"")
    @Description("Проверить, что получаем список прикладных приложений с одним пустым полем \"systemCode\"")
    void getListOfApplicationApplicationsWithOneEmptyFieldSystemCode() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_MANAGER_APPREGISTRY_ALL_CODE_RESPONSE"));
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
        BpmManagerApiSteps.checkThatWeGetListOfApplicationsWithMissingRights(errorMessage, CURRENT_USER_DOES_NOT_HAVE_ACCESS_TO_THIS_ACTION.content);    }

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
