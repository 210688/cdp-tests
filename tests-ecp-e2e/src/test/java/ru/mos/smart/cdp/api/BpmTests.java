package ru.mos.smart.cdp.api;

import api.steps.cdp.bpm.BpmApiSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Defect;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageAndLcsOnly;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.filestore.FilestoreData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static api.steps.cdp.bpm.BpmApiSteps.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.apache.http.HttpStatus.SC_OK;
import static utils.AssertionUtils.JsonAssertions.*;
import static utils.FileUtils.readStringFromFile;

@Epic("OASI")
@Feature("CDP")
@Story("BPM")
public class BpmTests {

    @Test
    @AllureId("23916")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp")})
    @DisplayName("Получить список задач пользователя, учитывая делегирование")
    @Description("Проверить получение конкретной задачи в списке всех задач пользователя (с учётом делегирования)")
    void userTasksConsideringDelegation() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_USER_TASKS_ID_RESPONSE"));
        Response response = getUserTasksAreComingTakingIntoAccountDelegation("auth_test", SC_OK);
        checkJsonBlockEquality("Проверить получение конкретной задачи в списке всех задач пользователя (с учётом делегирования)",
                expectedResponse,
                response,
                "id",
                getDocumentValue("BPM_USER_TASKS_ID"));
    }

    @Test
    @Comment(description = "На проде нельзя брать задачи в работу")
    @AllureId("23915")
    @Owner("Gordienko")
    @OnPreprodAndStageAndLcsOnly
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Взять задачу в работу")
    @Description("Проверить, что задача берётся в работу")
    void takeOnTheTask() {
        assignATaskToAUser(getDocumentValue("BPM_TASK_ID"), SC_OK);
        Response response = takeTheTaskIntoWorkAccordingToTheProcess(getDocumentValue("BPM_TASK_ID_TAKEON"), SC_OK);
        checkResponseNotNull(response);
        returningATaskToWork(getDocumentValue("BPM_TASK_TAKEOFF_TASK_ID"), SC_OK);
        FilestoreData userMessage = reRequestToReturnATaskToWork(getDocumentValue("BPM_TASK_TAKEOFF_TASK_ID"), SC_INTERNAL_SERVER_ERROR);
        checkThatTheTaskIsReturnedToWork(userMessage, "[Возврат задачи в работу: внутренняя ошибка сервера," +
                " Ошибка возврата задачи в работу., Задаче не назначен исполнитель.]");
    }

    @Test
    @AllureId("23910")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить актуальную версию сервера BPM-приложения")
    @Description("Проверить, что приходит в ответе актуальная версия BPM-приложения")
    void getTheBpmApplicationServerVersion() {
        String expectedResponse = getDocumentValue("VERSION_DATA");
        Response response = BpmApiSteps.getTheBpmApplicationServerVersion(SC_OK);
        BpmApiSteps.checkThatTheResponseContainsTheCurrentVersionOfTheBpmApplication(response, expectedResponse);
    }

    @Test
    @AllureId("24194")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить версии БП по ключу определения БП")
    @Description("Проверить, что приходят версии БП по ключу определения БП")
    void getBpVersionsByBpDefinitionKey() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_BP_DEFINITIONS_VERSIONS_INFO_RESPONSE"));
        Response response = BpmApiSteps.getBpVersionsByBpDefinitionKey(SC_OK);
        checkJsonEquality("Проверить, что приходят версии БП по ключу определения БП", expectedResponse, response);
    }

    @Test
    @AllureId("23859")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить БП по идентификатору определения БП")
    @Description("Проверить, что получаем БП по идентификатору определения БП(напр. demo_Demo_prc:6:40014)")
    void getBpByBpDefinitionId() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_BP_DEFINITIONS_INFO_ID_RESPONSE"));
        Response response = BpmApiSteps.getBpByBpDefinitionId(getDocumentValue("BPM_BP_DEFINITIONS_INFO_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем БП по идентификатору определения БП(напр. demo_Demo_prc:6:40014)", expectedResponse, response);
    }

    @Test
    @AllureId("23852")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить BPMN-описания БП по идентификатору определения БП")
    @Description("Проверить, что получаем BPMN-описания БП по идентификатору определения БП(напр. demo_Demo_prc:6:40014)")
    void getBpmnDescriptionsOfABpByBpDefinitionId() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_BP_DEFINITIONS_BPMN_ID_RESPONSE"));
        Response response = BpmApiSteps.getBpmnDescriptionsOfABpByBpDefinitionId(getDocumentValue("BPM_BP_DEFINITIONS_BPMN_ID"), SC_OK);
        checkXmlEquality("Проверить, что получаем BPMN-описания БП по идентификатору определения БП(напр. demo_Demo_prc:6:40014)", expectedResponse, response);
    }

    @Test
    @AllureId("23872")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Обновить список разрешенных префиксов БП из МДМ")
    @Description("Проверить, что обновляется список разрешенных префиксов БП из МДМ")
    void updateListOfAllowedBpPrefixesFromMdm() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_BP_DEFINITIONS_PREFIXES_RELOAD_RESPONSE"));
        Response response = BpmApiSteps.updateListOfAllowedBpPrefixesFromMdm(SC_OK);
        checkJsonEquality("Проверить, что обновляется список разрешенных префиксов БП из МДМ",
                expectedResponse,
                response);
    }

    @Test
    @AllureId("24197")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Поиск БП по части ключа \"sysreg_Libs\" (возвращает последние версии)")
    @Description("Проверить, что если ввести часть ключа БП \"sysreg_Libs\" то приходит информация о самом БП")
    void searchForBpByPartOfTheKeySysregLibsReturnsTheLatestVersions() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_BP_DEFINITIONS_QUERY_RESPONSE"));
        Response response = BpmApiSteps.searchForBpByPartOfTheKeySysregLibsReturnsTheLatestVersions("sysreg_Libs", SC_OK);
        checkJsonEquality("Проверить, что если ввести часть ключа БП \"sysreg_Libs\" то приходит информация о самом БП",
                expectedResponse,
                response);
    }

    @Test
    @AllureId("23876")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить идентификаторы текущих задач")
    @Description("Проверить, что получаем идентификаторы текущих задач")
    void getCurrentTaskIds() {
        Response response = BpmApiSteps.getCurrentTaskIds(SC_OK);
        BpmApiSteps.checkThatWeGetTheIdsOfTheCurrentTasks(response);
    }

    @Test
    @AllureId("23912")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить доступные java-делегаты в сервисных задачах")
    @Description("Проверить, что получаем доступные java-делегаты в сервисных задачах")
    void getAvailableJavaDelegatesInServiceTasks() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_JAVA_DELEGATE_RESPONSE"));
        Response response = BpmApiSteps.getAvailableJavaDelegatesInServiceTasks(SC_OK);
        checkJsonEquality("Проверить, что получаем доступные java-делегаты в сервисных задачах",
                expectedResponse,
                response);
    }

    @Test
    @AllureId("23913")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить доступные обработчиков событий в сервисных задачах")
    @Description("Проверить, что получаем доступные обработчиков событий в сервисных задачах")
    void getAvailableEventHandlersInServiceTasks() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_JAVA_DELEGATE_LISTENERS_RESPONSE"));
        Response response = BpmApiSteps.getAvailableEventHandlersInServiceTasks(SC_OK);
        checkJsonEquality("Проверить, что получаем доступные обработчиков событий в сервисных задачах",
                expectedResponse, response);
    }

    @Test
    @AllureId("24196")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить диаграмму инстанса БП по идентификатору")
    @Description("Проверить, что получаем диаграмму инстанса БП по идентификатору")
    void getBpInstanceDiagramById() {
        Response response = BpmApiSteps.getBpInstanceDiagramById(getDocumentValue("BPM_BP_DEFINITIONS_ID"), SC_OK);
        BpmApiSteps.checkThatWeGetTheBpInstanceDiagramById(response);
    }

    @Test
    @AllureId("24175")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить описание стартового события и пользовательских задач БП по идентификатору")
    @Description("Проверить, что получаем описание стартового события и пользовательских задач БП по идентификатору")
    void getDescriptionOfTheStartEventAndUserTasksOfTheBpById() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_DEFINITIONS_FORM_KEYS_RESPONSE"));
        Response response = BpmApiSteps.getDescriptionOfTheStartEventAndUserTasksOfTheBpById(getDocumentValue("BPM_DEFINITIONS_FORM_KEYS"), SC_OK);
        checkJsonEquality("Проверить, что получаем описание стартового события и пользовательских задач БП по идентификатору",
                expectedResponse, response);
    }

    @Test
    @AllureId("23850")
    @DisplayName("Получить описание задач БП по идентификатору")
    @Description("Проверить, что получаем описание задач БП по идентификатору")
    void getDescriptionOfBpTasksById() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_DEFINITIONS_FORM_KEYS_RESPONSE"));
        Response response = BpmApiSteps.getDescriptionOfBpTasksById(getDocumentValue("BPM_DEFINITIONS_FORM_KEYS"), SC_OK);
        checkJsonEquality("Проверить, что получаем описание задач БП по идентификатору",
                expectedResponse,
                response);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2144")
    @Comment(description = "Актуальная запись постоянно меняется, заведен дефект")
    @AllureId("23858")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить ключи форм пользовательских задач БП по идентификатору")
    @Description("Проверить, что получаем ключи форм пользовательских задач БП по идентификатору")
    void getKeysBpUserTaskFormsById() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_DEFINITIONS_FORM_KEYS_RESPONSE"));
        Response response = BpmApiSteps.getKeysBpUserTaskFormsById(getDocumentValue("BPM_DEFINITIONS_FORM_KEYS"), SC_OK);
        checkJsonEquality("Проверить, что получаем ключи форм пользовательских задач БП по идентификатору",
                expectedResponse,
                response);
    }

    @Test
    @AllureId("24176")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить описание стартового события БП по идентификатору")
    @Description("Проверить, что получаем описание стартового события БП по идентификатору")
    void getTheDescriptionOfTheBpStartEventByIdentifier() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_DEFINITIONS_START_EVENT_RESPONSE"));
        Response response = BpmApiSteps.getTheDescriptionOfTheBpStartEventByIdentifier(getDocumentValue("BPM_DEFINITIONS_FORM_KEYS"), SC_OK);
        checkJsonEquality("Проверить, что получаем описание стартового события БП по идентификатору",
                expectedResponse, response);
    }

    @Test
    @AllureId("24191")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить описание пользовательских задач БП по идентификатору")
    @Description("Проверить, что получаем описание пользовательских задач БП по идентификатору")
    void getDescriptionOfUserBpTasksById() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_DEFINITIONS_USER_TASKS_RESPONSE"));
        Response response = BpmApiSteps.getDescriptionOfUserBpTasksById(getDocumentValue("BPM_DEFINITIONS_FORM_KEYS"), SC_OK);
        checkJsonEquality("Проверить, что получаем описание пользовательских задач БП по идентификатору",
                expectedResponse, response);
    }

    @Test
    @AllureId("24195")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить массив БП по массиву идентификаторов")
    @Description("Проверить, что получаем массив БП по массиву идентификаторов")
    void getAnArrayOfBpsByAnArrayOfIdentifiers() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_DEFINITIONS_INFO_RESPONSE"));
        Response response = BpmApiSteps.getAnArrayOfBpsByAnArrayOfIdentifiers(SC_OK);
        checkJsonEquality("Проверить, что получаем массив БП по массиву идентификаторов",
                expectedResponse, response);
    }

    @Test
    @AllureId("23911")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить код системы для BPM-приложения")
    @Description("Проверить, что получаем код системы для BPM-приложения")
    void getTheSystemCodeForTheBpmApplication() throws IOException {
        String expectedResponse = "SYS";
        Response response = BpmApiSteps.getTheSystemCodeForTheBpmApplication(SC_OK);
        BpmApiSteps.verifyThatWeAreReceivingTheSystemCodeForTheBpmApplication(response, expectedResponse);

    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2495")
    @AllureId("24192")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить описание задач последней версии БП по ключу \"sysreg_Libs\"")
    @Description("Проверить, что получаем описание задач последней версии БП по ключу \"sysreg_Libs\"")
    void getTheTaskDescriptionForTheLatestVersionOfTheBpUsing() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_BP_DEFINITIONS_LAST_VERSION_RESPONSE"));
        Response response = BpmApiSteps.getTheTaskDescriptionForTheLatestVersionOfTheBpUsing("sysreg_Libs", SC_OK);
        checkJsonEquality("Проверить, что получаем описание задач последней версии БП по ключу \"sysreg_Libs\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24193")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить список разрешенных префиксов БП")
    @Description("Проверить, что получаем список разрешенных префиксов БП")
    void getListOfAllowedBpPrefixes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_BP_DEFINITIONS_PREFIXES_RESPONSE"));
        Response response = BpmApiSteps.getListOfAllowedBpPrefixes(SC_OK);
        checkJsonEquality("Проверить, что получаем список разрешенных префиксов БП",
                expectedResponse, response);
    }

    @Test
    @AllureId("23881")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить статистику по БП")
    @Description("Проверить, что получаем статистику по БП")
    void getStatisticsOnBp() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_BP_STATS_PROCSESS_DEFINITION_RESPONSE"));
        Response response = BpmApiSteps.getStatisticsOnBp(getDocumentValue("BPM_DEFINITIONS_FORM_KEYS"), SC_OK);
        checkJsonEquality("Проверить, что получаем статистику по БП",
                expectedResponse, response);
    }

    @Test
    @AllureId("23871")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить последнюю версию БП по ключу и идентификатору загрузки")
    @Description("Проверить, что получаем последнюю версию БП по ключу \"150005\" и идентификатору загрузки \"sysreg_Libs\"")
    void getTheLatestVersionOfBpByKeyAndDownloadId() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_BP_DEFINITIONS_DEPLOYMENT_INFO_RESPONSE"));
        Response response = BpmApiSteps.getTheLatestVersionOfBpByKeyAndDownloadId(getDocumentValue("BPM_BP_DEFINITIONS_DEPLOYMENT_INFO_ID"),
                getDocumentValue("BPM_BP_DEFINITIONS_DEPLOYMENT_INFO"), SC_OK);
        checkJsonEquality("Проверить, что получаем последнюю версию БП по ключу \"150005\" и идентификатору загрузки \"sysreg_Libs\"", expectedResponse, response);
    }

    @Test
    @AllureId("23878")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить статистику по версии БП")
    @Description("Проверить, что получаем статистику по версии БП")
    void getStatisticsOnTheBpVersion() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_BP_STATS_VERSION_RESPONSE"));
        Response response = BpmApiSteps.getStatisticsOnTheBpVersion(getDocumentValue("BPM_DEFINITIONS_FORM_KEYS"), SC_OK);
        checkJsonEquality("Проверить, что получаем статистику по версии БП",
                expectedResponse, response);
    }

    @Test
    @AllureId("23883")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить статистику по нескольким БП")
    @Description("Проверить, что получаем статистику по нескольким БП")
    void getStatisticsForSeveralPowerSupplies() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_BP_STATS_PROCESS_DEFINITIONS_QUERY_RESPONSE"));
        Response response = BpmApiSteps.getStatisticsForSeveralPowerSupplies(SC_OK);
        checkJsonEquality("Проверить, что получаем статистику по нескольким БП",
                expectedResponse, response);
    }

    @Test
    @AllureId("24174")
    @Defect("https://itpm.mos.ru/browse/CDP-2092")
    @Comment(description = "Расхождение актуального ответа от фактического, дефект заведен")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить список вызовов внешних БП из БП по идентификатору")
    @Description("Проверить, что получаем список вызовов внешних БП из БП по идентификатору")
    void getListOfExternalPowerSupplyCallsFromThePowerSupplyByIdentifier() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_DEFINITIONS_FORM_RESPONSE"));
        Response response = BpmApiSteps.getListOfExternalPowerSupplyCallsFromThePowerSupplyByIdentifier(getDocumentValue("BPM_DEFINITIONS_FORM_KEYS"), SC_OK);
        checkJsonEquality("Проверить, что получаем список вызовов внешних БП из БП по идентификатору",
                expectedResponse,
                response);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2496")
    @AllureId("23841")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Проверка версий инстансов БП по массиву идентификаторов")
    @Description("Проверить, что получаем версии инстансов БП по массиву идентификаторов")
    void checkingBpInstanceVersionsByArrayOfIdentifiers() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("BPM_DEFINITIONS_CHECK_BP_VERSION_RESPONSE"));
        Response response = BpmApiSteps.checkingBpInstanceVersionsByArrayOfIdentifiers(SC_OK);
        checkJsonEquality("Проверить, что получаем версии инстансов БП по массиву идентификаторов",
                expectedResponse,
                response);
    }

    @Test
    @AllureId("23857")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить диаграмму БП по идентификатору \"sysreg_RegisterUsers_prc:15:247508\"")
    @Description("Проверить, что получаем диаграмму БП по идентификатору \"sysreg_RegisterUsers_prc:15:247508\"")
    void getTheBpDiagramByIdSysregRegisterUsersPrc() {
        Response response = BpmApiSteps.getTheBpDiagramByIdSysregRegisterUsersPrc(getDocumentValue("BPM_BP_DEFINITIONS_INFO_ID"), SC_OK);
        BpmApiSteps.verifyThatWeAreReceivingTheBpDiagramByTheIdentifier(response);
    }
}




