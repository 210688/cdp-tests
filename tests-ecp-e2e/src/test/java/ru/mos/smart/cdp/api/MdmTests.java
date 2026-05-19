package ru.mos.smart.cdp.api;

import api.steps.cdp.mdm.UsersCountApiSteps;
import com.fasterxml.jackson.core.JsonProcessingException;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Defect;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageAndLcsOnly;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.erknm.ErknmData;
import models.cdp.filestore.FilestoreData;
import models.cdp.mdm.MessageErrorUserRegistration;
import models.cdp.mdm.UsersCountItem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.FileDownloadManager;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static api.steps.cdp.mdm.MdmSteps.*;
import static api.steps.cdp.mdm.UsersCountApiSteps.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.filestore.FileStoreHelper.clearTempDirectory;
import static java.lang.System.getProperty;
import static java.nio.file.Paths.get;
import static org.apache.http.HttpStatus.*;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.AssertionUtils.JsonAssertions.checkJsonBlockEquality;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.ErrorMessage.CREATE_DATE_FORM_REQUIRED;
import static utils.ErrorMessageApi.DELETE_DOCUMENT_BTI;
import static utils.FileUtils.readStringFromFile;


@Epic("OASI")
@Feature("CDP")
@Story("MDM")
public class MdmTests {

    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "filesForTemp").toString();
    private static final String FILE_NAME = "autotests24.xlsx";

    @Test
    @AllureId("20122")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить количество созданий пользователей за указанный период")
    @Description("Проверить, что приходит ответ с количеством созданных пользователей за указанный период")
    void checkCreateUsersCount() {
        UsersCountApiSteps usersCountApiSteps = new UsersCountApiSteps();
        List<UsersCountItem> usersCount = UsersCountApiSteps.getUserCreateDate(SC_OK);
        //usersCountApiSteps.checkCountUserList(usersCount, 4); //TODO количество пользователей
    }

    @Test
    @AllureId("21225")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить количество созданий пользователей за указанный период с пустыми полями")
    @Description("Проверить, что при отправке запроса с пустыми полями - приходит 400 код с ошибкой: Required String" +
            " parameter 'createDateFrom' is not present")
    void queryApiV1StatsUsersCountWithEmptyFields() {
        MessageErrorUserRegistration errorMessage = UsersCountApiSteps
                .getTheNumberOfUserCreationsForASpecifiedPeriodWithEmptyFields(SC_BAD_REQUEST);
        UsersCountApiSteps.checkMessageFromServer(errorMessage, CREATE_DATE_FORM_REQUIRED.content); //TODO посмотреть ошибки
    }

    @Test
    @Comment(description = "На проде нельзя создавать элементы и удалять")
    @AllureId("24447")
    @Owner("Gordienko")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("access"), @Tag("platform")})
    @DisplayName("Сохранить и удалить элемент по коду")
    @Description("Проверить, что происходит сохранение и удаление элемента по коду")
    void saveAndDeleteElementByCode() throws IOException {
        String expectedResponse = "OK";
        Response response = saveItem(SC_OK);
        checkThatTheRequestIsSavedElementAndComesInTheResponseOk(response, expectedResponse);
        permanentlyDeleteAnElementByCode("autotests25", "777", SC_OK);
        FilestoreData userMessage = resendingADeletionFromTheDirectory("777", "autotests25", SC_INTERNAL_SERVER_ERROR);
        checkIfTheElementIsDeletedByCode(userMessage, "[Безвозвратное удаление элемента по коду: внутренняя ошибка сервера]");

    }

    @Test
    @AllureId("24345")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("platform"), @Tag("cdp"), @Tag("mdm")})
    @DisplayName("Нерабочий день недели")
    @Description("Проверить, что введенная дата является нерабочим днем")
    void checkTheDateWeek() {
        Response response = checkThatDateHasWeekStatus("2025-05-08", 200);
        checkResponseDate(response, "true");
    }

    @Test
    @AllureId("13798")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("platform"), @Tag("mdm"), @Tag("flaky")})
    @DisplayName("Проксирование запросов через gatekeeper извне для получения данных пользователя")
    @Description("Проверить, gatekeeper для проксирования запросов получения данных пользователя извне")
    void checkInfoUser() {
        Response response = getUserInfo(200);
        checkUserInfo(response, "test_regression");
    }

    @Test
    @AllureId("27618")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("platform"), @Tag("mdm")})
    @DisplayName("Проксирование запросов через gatekeeper извне для получения групп пользователя")
    @Description("Проверить, gatekeeper для проксирования запросов получения групп пользователя извне")
    void checkGroupUser() {
        Response response = getUserGroup(401);
        //checkUserGroup(response, "test_regression");
    }

    @Test
    @AllureId("24427")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Инкрементальный экспорт справочника")
    @Description("Проверить, что происходит инкрементальный экспорт справочника")
    void incrementalExportOfTheDirectory() throws IOException {
        String expectedResponses = readStringFromFile(getDocumentValue("MDM_API_V1_NSI_DICT_INCREMENT_RESPONSE"));
        Response response = UsersCountApiSteps.incrementalExportOfTheDirectory(SC_OK);
        checkThatIncrementalExportOfTheDirectoryOccurs(expectedResponses, response);
    }

    @Test
    @AllureId("24342")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Интервал рабочего времени между заданными моментами времени")
    @Description("Проверить, что происходит интервал рабочего времени между заданными моментами времени")
    void theIntervalOfWorkingTimeBetweenSpecifiedPointsInTime() throws JsonProcessingException {
        String expectedResponse = getDocumentValue("MDM_API_V1_BUSINESSCALENDAR_RESPONSE");
        Response response = UsersCountApiSteps.theIntervalOfWorkingTimeBetweenSpecifiedPointsInTime("2023-12-03T10:15:30",
                "2023-12-03T10:15:30", SC_OK);
        UsersCountApiSteps.checkThatTheWorkingTimeIntervalOccursBetweenTheSpecifiedTimePoints(expectedResponse, response);
    }

    @Test
    @AllureId("23986")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Поиск пользователей по департаменту и должности")
    @Description("Проверить, что происходит поиск пользователей по департаменту и должности")
    void searchUsersByGroupDepartmentAndPosition() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_USERS_RESPONSE"));
        Response response = UsersCountApiSteps.searchUsersByGroupDepartmentAndPosition("KRLB",
                "автотесты", SC_OK);
        checkJsonEquality("Проверить, что происходит поиск пользователей по департаменту и должности",
                expectedResponse, response);
    }

    @Test
    @AllureId("24385")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Поиск пользователей по логину \"test_regression\"")
    @Description("Проверить, что происходит поиск пользователей по логину \"test_regression\"")
    void searchForUsersByLogin() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_USERS_FILTER_RESPONSE"));
        Response response = UsersCountApiSteps.searchForUsersByLogin(List.of("test_regression"), SC_OK);
        checkJsonEquality("Проверить, что происходит поиск пользователей по логину \"test_regression\"", expectedResponse, response);
    }

    @Test
    @AllureId("24400")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Поиск пользователей по логину \"test_regression\" v2")
    @Description("Проверить, что происходит поиск пользователей по логину \"test_regression\" v2")
    void searchForUsersByLoginV2() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V2_USERS_FILTER_RESPONSE"));
        Response response = UsersCountApiSteps.searchForUsersByLoginV2(List.of("test_regression"), SC_OK);
        checkJsonEquality("Проверить, что происходит поиск пользователей по логину \"test_regression\" v2", expectedResponse, response);
    }

    @Test
    @AllureId("24383")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Поиск пользователей по параметрам")
    @Description("Проверить, что происходит поиск пользователей по параметрам")
    void searchUsersByParameters() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_USERS_PARAMETRS_RESPONSE"));
        Response response = UsersCountApiSteps.searchUsersByParameters(SC_OK);
        checkJsonEquality("Проверить, что происходит поиск пользователей по параметрам", expectedResponse, response);
    }

    @Test
    @AllureId("24396")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Поиск пользователей по параметрам v2")
    @Description("Проверить, что происходит поиск пользователей по параметрам v2")
    void searchUsersByParametersV2() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V2_USERS_PARAMETRS_RESPONSE"));
        Response response = UsersCountApiSteps.searchUsersByParametersV2(SC_OK);
        checkJsonEquality("Проверить, что происходит поиск пользователей по параметрам v2", expectedResponse, response);
    }

    @Test
    @AllureId("24423")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Поиск элементов справочника \"autotests24\"")
    @Description("Проверить, что происходит поиск элементов справочника \"autotests24\"")
    void searchForElementsOfTheDirectoryAutotests24() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_NSI_DICT_ELEMENTS_RESPONSE"));
        Response response = UsersCountApiSteps.searchForElementsOfTheDirectoryAutotests24("autotests24", SC_OK);
        checkJsonEquality("Проверить, что происходит поиск элементов справочника \"autotests24\"",
                expectedResponse, response);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-1714")
    @AllureId("24441")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm"), @Tag("defect")})
    @DisplayName("Поиск списка справочника \"AUTOTEST\" по параметрам (иерархические/неиерархические/все)")
    @Description("Проверить, что происходит поиск списка справочника \"AUTOTEST\" по параметрам (иерархические/неиерархические/все)")
    void searchTheListOfTheAutotestDirectoryByParameters() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_NSI_META_DICT_RESPONSE"));
        Response response = UsersCountApiSteps.searchTheListOfTheAutotestDirectoryByParameters("AUTOTEST", SC_OK);
        checkJsonEquality("Проверить, что происходит поиск списка справочника \"AUTOTEST\" по параметрам" +
                        " (иерархические/неиерархические/все)",
                expectedResponse, response);
    }

    @Test
    @AllureId("24378")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Поиск элементов в справочнике \"autotests24\" по идентификатору")
    @Description("Проверить, что происходит поиск элементов в справочнике \"autotests24\" по идентификатору")
    void searchForElementsInTheAutotests24DirectoryByIdentifiers() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_DICTIONARY_DTO_BY_IDS_RESPONSE"));
        Response response = UsersCountApiSteps.searchForElementsInTheAutotests24DirectoryByIdentifiers
                (List.of(getDocumentValue("MDM_API_V1_DICTIONARY_DTO_BY_IDS")), "autotests24", SC_OK);
        checkJsonEquality("Проверить, что происходит поиск элементов в справочнике \"autotests24\" по идентификатору",
                expectedResponse, response);
    }

    @Test
    @AllureId("24382")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Поиск элементов в справочнике \"autotests24\" по идентификатору v2")
    @Description("Проверить, что происходит поиск элементов в справочнике \"autotests24\" по идентификатору v2")
    void searchForElementsInTheAutotests24DirectoryByIdentifiersV2() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_DICTIONARY_DTO_BY_IDS_RESPONSE"));
        Response response = UsersCountApiSteps.searchForElementsInTheAutotests24DirectoryByIdentifiersV2
                (List.of(getDocumentValue("MDM_API_V1_DICTIONARY_DTO_BY_IDS")), "autotests24", SC_OK);
        checkJsonEquality("Проверить, что происходит поиск элементов в справочнике \"autotests24\" по идентификатору v2",
                expectedResponse, response);
    }

    @Test
    @AllureId("24425")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить Excel справочника \"autotests24\"")
    @Description("Проверить, что получаем Excel справочника \"autotests24\"")
    void getExcelOfTheAutotests24Directory() {
        Path tempPath = Path.of(TEMP_PATH);
        FileDownloadManager fileDownloadManager = new FileDownloadManager(tempPath);

        String fileName = "autotests24.xlsx";

        try {
            Response response = UsersCountApiSteps.getExcelOfTheAutotests24Directory("autotests24", SC_OK);

            fileDownloadManager.downloadAndValidateFile(response, fileName, ".xlsx");

            Path savedFile = tempPath.resolve(fileName);

            assertThat(savedFile)
                    .as("Файл должен быть сохранен")
                    .exists()
                    .isRegularFile();

        } finally {
            clearTempDirectory(TEMP_PATH);
        }
    }

    @Test
    @AllureId("24387")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Поиск групп по ID")
    @Description("Получить поиск групп по ID")
    void searchGroupsById() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_USERS_GROUPS_RESPONSE"));
        Response response = UsersCountApiSteps.searchGroupsById(List.of("SYS_COMMON_ACCESS"), SC_OK);
        checkJsonEquality("Получить поиск групп по ID",
                expectedResponse, response);
    }

    @Test
    @AllureId("24386")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Поиск групп по ID через метод GET")
    @Description("Проверить, что получаем поиск групп по ID через метод GET")
    void searchGroupsByIdViaGetMethod() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_USERS_GROUP_RESPONSE"));
        Response response = UsersCountApiSteps.searchGroupsByIdViaGetMethod("SYS_COMMON_ACCESS", SC_OK);
        checkThatWeGetASearchForGroupsByIdViaTheGetMethod(expectedResponse, response);
    }

    @Test
    @AllureId("23982")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Перевод Date в LocalDateTime")
    @Description("Проверить, что происходит перевод Date \"2023-12-03T10:15:30\" в LocalDateTime")
    void convertDateToLocalDateTime() {
        String expectedResponse = "2023-12-03T10:15:30";
        Response response = UsersCountApiSteps.convertDateToLocalDateTime("1701587730000", SC_OK);
        UsersCountApiSteps.checkThatDateIsConvertedToLocalDateTime(response, expectedResponse);
    }

    @Test
    @AllureId("24350")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Перевод Date в ZonedDateTime")
    @Description("Проверить, что происходит перевод Date \"1701587730000\" в ZonedDateTime \"2023-12-03T10:15:30+03:00[Europe/Moscow]\"")
    void convertDateToZonedDateTime() {
        String expectedResponse = "2023-12-03T10:15:30+03:00[Europe/Moscow]";
        Response response = UsersCountApiSteps.convertDateToZonedDateTime("1701587730000", SC_OK);
        UsersCountApiSteps.checkThatDateIsBeingConvertedToZonedDateTime(response, expectedResponse);
    }

    @Test
    @AllureId("24354")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Перевод ZonedDateTime в LocalDateTime")
    @Description("Проверить, что происходит перевод ZonedDateTime \"2011-12-03T10:15:30+01:00\" в LocalDateTime \"2011-12-03T13:15:30\"")
    void convertZonedDateTimeToLocalDateTime() {
        String expectedResponse = "2011-12-03T13:15:30";
        Response response = UsersCountApiSteps.convertZonedDateTimeToLocalDateTime("2011-12-03T10:15:30+01:00", SC_OK);
        UsersCountApiSteps.checkThatZonedDateTimeTranslationIsInProgress(response, expectedResponse);
    }

    @Test
    @AllureId("24352")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Перевод LocalDateTime в Date")
    @Description("Проверить, что происходит перевод LocalDateTime \"1701587730000\" в Date \"2023-12-03T10:15:30\"")
    void convertLocalDateTimeToDate() {
        String expectedResponse = "1701587730000";
        Response response = UsersCountApiSteps.convertLocalDateTimeToDate("2023-12-03T10:15:30", SC_OK);
        UsersCountApiSteps.checkThatLocalDateTimeIsConvertedToDate(response, expectedResponse);

    }

    @Test
    @AllureId("24353")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Перевод ZonedDateTime в Date")
    @Description("Проверить, что происходит перевод ZonedDateTime \"1322903730000\" в Date \"2011-12-03T10:15:30+01:00\"")
    void convertZonedDateTimeToDate() {
        String expectedResponse = "1322903730000";
        Response response = UsersCountApiSteps.convertZonedDateTimeToDate("2011-12-03T10:15:30+01:00", SC_OK);
        UsersCountApiSteps.checkThatZonedDateTimeIsConvertedToDate(response, expectedResponse);
    }


    @Test
    @AllureId("24343")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Определить ближайший будущий рабочий день относительно текущей даты")
    @Description("Проверить, что приходит ближайший будущий рабочий день относительно текущей даты")
    void nearestWorkingDayForTheCurrentDay() {
        Response response = UsersCountApiSteps.nearestWorkingDayForTheCurrentDay(SC_OK);
        UsersCountApiSteps.checkThatTheNearestWorkingDayIsComingToTheCurrentDay(response);
    }

    @Test
    @AllureId("24347")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Определить конец календарного дня следующего рабочего дня")
    @Description("Проверить, что приходит дата в конце календарного дня следующего рабочего дня")
    void endOfCalendarDayForTasksReceivedDuringWorkingHoursOrEnd() {
        String expectedResponse = "2023-12-04T23:59:59";
        Response response = UsersCountApiSteps.endOfCalendarDayForTasksReceivedDuringWorkingHoursOrEnd("2023-12-03T10:15:30", SC_OK);
        UsersCountApiSteps.checkThatTheDateArrivesAtTheEndOfTheCalendarDayOfTheNextWorkingDay(response, expectedResponse);
    }

    @Test
    @AllureId("24348")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Определить календарный день для задач, пришедших в рабочее время")
    @Description("Проверить, что приходит дата в конце следующего рабочего дня")
    void endOfCalendarDayForTasksReceivedDuringWorkingHours() {
        String expectedResponse = "2023-12-04T17:00:00";
        Response response = UsersCountApiSteps.endOfCalendarDayForTasksReceivedDuringWorkingHours("2023-12-03T10:15:30", SC_OK);
        UsersCountApiSteps.checkThatTheDateComesAtTheEndOfTheCalendarDayOfTheNextWorkingDay(response, expectedResponse);
    }

    @Test
    @AllureId("24410")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Определить основную ТЗ системы (Europe/Moscow)")
    @Description("Проверить, что приходит ТЗ системы в формате Europe/Moscow")
    void mainTechnicalSpecificationsOfTheSystemEuropeMoscow() {
        String expectedResponse = "Europe/Moscow";
        Response response = UsersCountApiSteps.mainTechnicalSpecificationsOfTheSystemEuropeMoscow(SC_OK);
        UsersCountApiSteps.checkThatTheSystemSpecificationsArriveInTheEuropeMoscowFormat(response, expectedResponse);
    }

    @Test
    @AllureId("23990")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить пользователя по адресу электронной почты \"auto@krlb.ru\"")
    @Description("Проверить, что получаем нужного пользователя по электронной почте \"auto@krlb.ru\"")
    void getUserByEmailAddress() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V2_USERS_USER_BY_EMAIL_RESPONSE"));
        Response response = UsersCountApiSteps.getUserByEmailAddress("auto@krlb.ru", SC_OK);
        checkJsonEquality("Проверить, что получаем нужного пользователя по электронной почте \"auto@krlb.ru\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24388")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить пользователя по логину \"test_regression\"")
    @Description("Проверить, что получаем нужного пользователя по логину \"test_regression\"")
    void getUserByLoginTestRegression() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_USERS_USER_LOGIN_RESPONSE"));
        Response response = UsersCountApiSteps.getUserByLoginTestRegression("test_regression", SC_OK);
        checkJsonEquality("Проверить, что получаем нужного пользователя по логину \"test_regression\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24401")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить пользователя по логину \"test_regression\" v2")
    @Description("Проверить, что получаем нужного пользователя по логину \"test_regression\" v2")
    void getUserByLoginTestRegressionV2() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V2_USERS_USER_LOGIN_RESPONSE"));
        Response response = UsersCountApiSteps.getUserByLoginTestRegressionV2("test_regression", SC_OK);
        checkJsonEquality("Проверить, что получаем нужного пользователя по логину \"test_regression\" v2",
                expectedResponse, response);
    }

    @Test
    @AllureId("24384")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить организации подрядчиков и подведомственных организаций")
    @Description("Проверить, что получаем организации подрядчиков и подведомственных организаций")
    void obtainContractorsAndSubordinateOrganizations() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_USERS_DEVELOPER_ORGANIZATIONS_RESPONSE"));
        Response response = UsersCountApiSteps.obtainContractorsAndSubordinateOrganizations(SC_OK);
        checkJsonBlockEquality("Проверить, что получаем организации подрядчиков и подведомственных организаций",
                expectedResponse,
                response,
                "dn",
                getDocumentValue("MDM_API_V1_USERS_DEVELOPER_ORGANIZATIONS_DN"));
    }


    @Test
    @AllureId("24389")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить группы пользователя")
    @Description("Проверить, что получаем группы пользователся по логину \"test_regression\"")
    void getUserGroups() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_USERS_USER_GROUPS_LOGIN_RESPONSE"));
        Response response = UsersCountApiSteps.getUserGroups("test_regression", SC_OK);
        checkJsonEquality("Проверить, что получаем группы пользователся по логину \"test_regression\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24391")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить подразделение/организацию пользователя")
    @Description("Проверить, что получаем подразделение/организацию пользователя \"test_regression\"")
    void getUsersDepartmentOrganization() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_USERS_USER_ORG_LOGIN_RESPONSE"));
        Response response = UsersCountApiSteps.getUsersDepartmentOrganization("test_regression", SC_OK);
        checkJsonEquality("Проверить, что получаем подразделение/организацию пользователя \"test_regression\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24392")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить организации пользователей")
    @Description("Проверить, что получаем организации пользователей")
    void getUserOrganizations() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_USERS_USER_ORGANIZATIONS_RESPONSE"));
        Response response = UsersCountApiSteps.getUserOrganizations(SC_OK);
        checkJsonBlockEquality("Проверить, что получаем организации пользователей",
                expectedResponse,
                response,
                "dn",
                getDocumentValue("MDM_API_V1_USERS_USER_ORGANIZATIONS_DN"));
    }

    @Test
    @AllureId("23998")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить интервалы рабочего времени на заданную дату сервисов справочников")
    @Description("Проверить, что получаем интервалы рабочего времени на заданную дату \"2023-10-19\" сервисов справочников")
    void getWorkingTimeIntervalsForGivenDate() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_TIME_TABLE_RESPONSE"));
        Response response = UsersCountApiSteps.getWorkingTimeIntervalsForGivenDate("2023-10-19", SC_OK);
        checkJsonEquality("Проверить, что получаем интервалы рабочего времени на заданную дату \"2023-10-19\"" +
                        "сервисов справочников",
                expectedResponse, response);
    }

    @Test
    @AllureId("23981")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить имена областей кэш")
    @Description("Проверить, что получаем имена областей кэш")
    void getCacheAreaNames() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_CACHE_NAMES_RESPONSE"));
        Response response = UsersCountApiSteps.getCacheAreaNames(SC_OK);
        checkThatWeAreGettingTheNamesOfTheCacheAreas(response, expectedResponse);
    }

    @Test
    @AllureId("24000")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить записи лога документа типа \"USER\"")
    @Description("Проверить, что получаем записи лога документа типа \"USER\"")
    void getLogEntriesOfDocumentTypeUser() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_LOG_DOC_ID_DOC_TYPE_SORT_RESPONSE"));
        Response response = UsersCountApiSteps.getLogEntriesOfDocumentTypeUser("test_regression", "USER", "ASC", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем записи лога документа типа \"USER\"",
                expectedResponse,
                response,
                "id",
                getDocumentValue("MDM_LOG_DOC_ID_DOC_TYPE_SORT_ID"));
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-1914")
    @AllureId("23985")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm"), @Tag("defect")})
    @DisplayName("Получить пользователя по логину")
    @Description("Проверить, что получаем пользователя по логину")
    void getUserByLogin() {
        UsersCountApiSteps.getUserByLogin("1", SC_NOT_FOUND);
    }

    @Test
    @AllureId("24390")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить группы по нескольким пользователям в виде ассоциативного массива")
    @Description("Проверить, что получаем группы по нескольким пользователям в виде ассоциативного массива")
    void getGroupsForMultipleUsersAsAnAssociativeArray() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_USERS_USER_GROUPS_RESPONSE"));
        Response response = UsersCountApiSteps.getGroupsForMultipleUsersAsAnAssociativeArray(SC_OK);
        checkJsonEquality("Проверить, что получаем группы по нескольким пользователям в виде ассоциативного массива",
                expectedResponse, response);
    }

    @Test
    @AllureId("24442")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить данные для плагина solr-code-gen по коду подсистемы")
    @Description("Проверить, что получаем данные для плагина solr-code-gen по коду подсистемы")
    void getDataForSolrCodeGenPluginBySubsystemCode() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_NSI_RESPONSE"));
        Response response = UsersCountApiSteps.getDataForSolrCodeGenPluginBySubsystemCode("AUTOTEST", SC_OK);
        checkJsonEquality("Проверить, что получаем данные для плагина solr-code-gen по коду подсистемы",
                expectedResponse, response);
    }

    @Test
    @AllureId("23984")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить все элементы справочника в версии 2")
    @Description("Проверить, что получаем все элементы справочника в версии 2")
    void getAllDirectoryItemsInVersionTwo() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V2_DICTIONARY_DTO_RESPONSE"));
        Response response = UsersCountApiSteps.getAllDirectoryItemsInVersionTwo("autotests24", SC_OK);
        checkJsonEquality("Проверить, что получаем все элементы справочника в версии 2",
                expectedResponse, response);
    }

    @Test
    @AllureId("24422")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить все элементы справочника nsi-controller")
    @Description("Проверить, что получаем все элементы справочника nsi-controller")
    void getAllNsiControllerDirectoryEntries() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_NSI_DICT_ELEMENTS_RESPONSE"));
        Response response = UsersCountApiSteps.getAllNsiControllerDirectoryEntries("autotests24", SC_OK);
        checkJsonEquality("Проверить, что получаем все элементы справочника nsi-controller",
                expectedResponse, response);
    }

    @Test
    @AllureId("24438")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить метаданные справочникa по коду")
    @Description("Проверить, что получаем метаданные справочникa по коду")
    void getCodeReferenceMetadata() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_NSI_DICT_META_BY_NICK_RESPONSE"));
        Response response = UsersCountApiSteps.getCodeReferenceMetadata("autotests25", SC_OK);
        checkJsonEquality("Проверить, что получаем метаданные справочникa по коду",
                expectedResponse, response);
    }

    @Test
    @AllureId("23983")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить все элементы справочника \"autotests24\"")
    @Description("Проверить, что получаем все элементы справочника \"autotests24\"")
    void getAllElementsOfTheAutotests24Directory() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_DICTIONARY_DTO_RESPONSE"));
        Response response = UsersCountApiSteps.getAllElementsOfTheAutotests24Directory("autotests24", SC_OK);
        checkJsonEquality("Проверить, что получаем все элементы справочника \"autotests24\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24439")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить метаданные справочников по кодам")
    @Description("Проверить, что получаем метаданные справочников по кодам")
    void getMetadataForCodeReferences() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_NSI_DICT_META_BY_NICKS_RESPONSE"));
        Response response = UsersCountApiSteps.getMetadataForCodeReferences(SC_OK);
        checkJsonEquality("Проверить, что получаем метаданные справочников по кодам",
                expectedResponse, response);
    }

    @Test
    @AllureId("24370")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить все правила делегирования")
    @Description("Проверить, что получаем все правила делегирования")
    void getAllDelegationRules() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_DELEGATE_RULES_ALL_RESPONSE"));
        Response response = UsersCountApiSteps.getAllDelegationRules(SC_OK);
        checkJsonBlockEquality("Проверить, что получаем все правила делегирования", expectedResponse,
                response, "id", getDocumentValue("MDM_API_V1_DELEGATE_RULES_ALL_ID"));
    }

    @Test
    @AllureId("24440")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить коды существующих справочников из списка")
    @Description("Проверить, что получаем коды существующих справочников из списка")
    void getCodesOfExistingDirectoriesFromTheList() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_NSI_DICT_META_EXISTS_RESPONSE"));
        Response response = UsersCountApiSteps.getCodesOfExistingDirectoriesFromTheList(SC_OK);
        checkJsonEquality("Проверить, что получаем коды существующих справочников из списка",
                expectedResponse, response);
    }

    @Test
    @AllureId("24419")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить справочник \"autotests25\" с элементами справочника по идентификаторам")
    @Description("Проверить, что получаем справочник \"autotests25\" с элементами справочника по идентификаторам")
    void getDirectoryWithDirectoryElementsByIdentifiers() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_NSI_DICT_RESPONSE"));
        Response response = UsersCountApiSteps.getDirectoryWithDirectoryElementsByIdentifiers("autotests25", SC_OK);
        checkJsonEquality("Проверить, что получаем справочник \"autotests25\" с элементами справочника по идентификаторам",
                expectedResponse, response);
    }

    @Test
    @AllureId("24416")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить справочник с элементом справочника по идентификатору")
    @Description("Проверить, что получаем справочник с элементом справочника по идентификатору")
    void getDirectoryWithDirectoryElementById() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_NSI_DICT_BY_ID_RESPONSE"));
        Response response = UsersCountApiSteps.getDirectoryWithDirectoryElementById(getDocumentValue("MDM_API_V1_NSI_DICT_ID"),
                "autotests25", SC_OK);
        checkJsonEquality("Проверить, что получаем справочник с элементом справочника по идентификатору",
                expectedResponse, response);
    }


    @Test
    @AllureId("24445")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить полную информацию записи лога документа \"USER\"")
    @Description("Проверить, что получаем полную информацию записи лога документа \"USER\"")
    void getFullDocumentLogEntryInformation() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_LOG_ROW_ID_RESPONSE"));
        Response response = UsersCountApiSteps.getFullDocumentLogEntryInformation(getDocumentValue("MDM_API_LOG_ROW_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем полную информацию записи лога документа \"USER\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24377")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить элемент справочника по идентификатору")
    @Description("Проверить, что получаем элемент справочника по идентификатору")
    void getDirectoryElementById() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_DICTIONARY_DTO_BY_ID_RESPONSE"));
        Response response = UsersCountApiSteps.getDirectoryElementById(getDocumentValue("MDM_API_V1_DICTIONARY_DTO_BY_IDS"),
                "autotests24", SC_OK);
        checkJsonEquality("Проверить, что получаем элемент справочника по идентификатору",
                expectedResponse, response);
    }

    @Test
    @AllureId("24381")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить элемент справочника по идентификатору версии v2")
    @Description("Проверить, что получаем элемент справочника по идентификатору версии v2")
    void getDirectoryItemByVersionIdV2() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_DICTIONARY_DTO_BY_ID_RESPONSE"));
        Response response = UsersCountApiSteps.getDirectoryItemByVersionIdV2(getDocumentValue("MDM_API_V1_DICTIONARY_DTO_BY_IDS"),
                "autotests24", SC_OK);
        checkJsonEquality("Проверить, что получаем элемент справочника по идентификатору версии v2",
                expectedResponse, response);
    }

    @Test
    @AllureId("24424")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить элемент справочника по идентификатору nsi-controller")
    @Description("Проверить, что получаем элемент справочника по идентификатору nsi-controller")
    void getDirectoryEntryByIdNsiController() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_DICTIONARY_DTO_BY_ID_RESPONSE"));
        Response response = UsersCountApiSteps.getDirectoryElementById(getDocumentValue("MDM_API_V1_DICTIONARY_DTO_BY_IDS"),
                "autotests24", SC_OK);
        checkJsonEquality("Проверить, что получаем элемент справочника по идентификатору nsi-controller",
                expectedResponse, response);
    }


    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2108")
    @AllureId("24393")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm"), @Tag("defect")})
    @DisplayName("Получить фотографию пользователя")
    @Description("Проверить, что получаем фотографию пользователя")
    void getUserPhoto() {
        Response response = UsersCountApiSteps.getUserPhoto("1", SC_OK);
        UsersCountApiSteps.checkThatWeReceiveTheUsersPhoto(response);
    }

    @Test
    @AllureId("24394")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить фотографии пользователей (в base64)")
    @Description("Проверить, что получаем фотографии пользователей (в base64)")
    void getUserPhotos() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_USERS_USER_PHOTOS_RESPONSE"));
        Response response = UsersCountApiSteps.getUserPhotos("cdp-test1", SC_OK);
        checkJsonEquality("Проверить, что получаем фотографии пользователей (в base64)",
                expectedResponse, response);
    }

    @Test
    @AllureId("23980")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Сдвиг даты-времени на заданное количество рабочих дней или заданное в часах и минутах рабочее время")
    @Description("Проверить, что получаем дата-время в формате ISO_LOCAL_DATE_TIME")
    void shiftingTheDateTimeBySpecifiedNumberOfWorkingDaysOrSpecifiedWorkingTimeInHoursAndMinutes() {
        String expectedResponse = "2025-11-27T13:46:00";
        Response response = UsersCountApiSteps.shiftingTheDateTimeBySpecifiedNumberOfWorkingDaysOrSpecifiedWorkingTimeInHoursAndMinutes
                ("PT2H30M45S", "2025-11-27T10:15:30", SC_OK);
        checkThatWeReceiveDateTimeFormat(response, expectedResponse);

    }

    @Test
    @AllureId("23834")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Проверка по дате рабочего или выходного дня")
    @Description("Проверить, что получаем рабочий день в ответе от сервера")
    void checkByDateOfWorkingDayOrWeekend() {
        String expectedResponse = "true";
        Response response = UsersCountApiSteps.checkByDateOfWorkingDayOrWeekend("2025-11-20", SC_OK);
        UsersCountApiSteps.checkThatWeReceiveWorkingDayInTheServersResponse(response, expectedResponse);
    }

    @Test
    @AllureId("24341")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Сдвиг даты-времени на заданное в часах и минутах рабочее время")
    @Description("Проверить, что получаем дату только рабочего дня в ответе от сервера")
    void shiftingTheDateAndTimeByTheSpecifiedWorkingTimeInHoursAndMinutes() {
        String expectedResponse = "2025-11-25T16:00:00";
        Response response = UsersCountApiSteps.shiftingTheDateAndTimeByTheSpecifiedWorkingTimeInHoursAndMinutes("PT1H30M",
                "2025-11-25T14:30:00", SC_OK);
        UsersCountApiSteps.checkThatWeReceiveOnlyTheDateOfTheWorkingDayInTheResponseFromTheServer(response, expectedResponse);
    }

    @Test
    @AllureId("24340")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Сдвиг даты-времени на заданное количество рабочих дней")
    @Description("Проверить, что получаем дату-времени на заданное количество рабочих дней")
    void shiftingTheDateAndTimeBySpecifiedNumberOfWorkingDays() {
        String expectedResponse = "2025-12-02T17:00:00";
        Response response = UsersCountApiSteps.shiftingTheDateAndTimeBySpecifiedNumberOfWorkingDays("2025-11-27T13:46:00", "3", SC_OK);
        UsersCountApiSteps.checkThatWeGetTheDateTimeForTheSpecifiedNumberOfWorkingDays(response, expectedResponse);
    }

    @Test
    @AllureId("24409")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Смещение основной ТЗ системы (+03:00)")
    @Description("Проверить, что получаем часовой пояс основной системы (+03:00)")
    void shiftOfTheMainSystemSpecification() {
        String expectedResponse = "+03:00";
        Response response = UsersCountApiSteps.shiftOfTheMainSystemSpecification(SC_OK);
        UsersCountApiSteps.checkThatWeAreReceivingTheTimeZoneOfTheMainSystem(response, expectedResponse);
    }

    @Test
    @AllureId("24428")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить список справочников")
    @Description("Проверить, что получаем список справочников по признаку включения удаленных справочников")
    void getListOfDirectories() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_NSI_DICT_LIST_ALL_RESPONSE"));
        Response response = UsersCountApiSteps.getListOfDirectories("true", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем список справочников по признаку включения удаленных справочников",
                expectedResponse,
                response,
                "nick",
                "mgz_typeObjectConstruction");
    }

    @Test
    @AllureId("24429")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Получить список справочников по части имени справочника")
    @Description("Проверить, что получаем список справочников по части имени справочника")
    void getListOfDirectoriesByPartOfTheDirectoryName() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_NSI_DICT_LIST_ALL_RESPONSE"));
        Response response = UsersCountApiSteps.getListOfDirectoriesByPartOfTheDirectoryName("Тип", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем список справочников по части имени справочника",
                expectedResponse,
                response,
                "nick",
                "mgz_typeObjectConstruction");
    }

    @Test
    @AllureId("24339")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Справочник улиц через find")
    @Description("Проверить, что получаем список справочников улиц через find")
    void streetDirectoryViaFind() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_API_V1_BTI_FIND_RESPONSE"));
        Response response = UsersCountApiSteps.streetDirectoryViaFind(SC_OK);
        checkJsonBlockEquality("Проверить, что получаем список справочников улиц через find",
                expectedResponse,
                response,
                "id",
                getDocumentValue("MDM_API_V1_BTI_FIND_ID"));
    }

    @Test
    @AllureId("24344")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm")})
    @DisplayName("Черный день календаря (рабочая суббота и пр.)?")
    @Description("Проверить, что получаем черный день календаря (рабочая суббота и пр.)?")
    void blackDayOnTheCalendar() {
        String expectedResponse = "true";
        Response response = UsersCountApiSteps.blackDayOnTheCalendar("2025-11-01", SC_OK);
        UsersCountApiSteps.checkThatWeGetBlackDayOnTheCalendar(response, expectedResponse);

    }

    @Test
    @AllureId("23979")
    @OnPreprodAndStageAndLcsOnly
    @Comment(description = "На проде нелязя создавать справояники для улиц в bti")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm"), @Tag("onPreprodAndStageOnly")})
    @DisplayName("Создать справочник улиц")
    @Description("Проверить, что создаётся справочник улиц")
    void createStreetDirectory() {
        Response createResponse = UsersCountApiSteps.createStreetDirectory(SC_OK);
        UsersCountApiSteps.verifyThatStreetDirectoryIsBeingCreated(createResponse);
        String responseBody = createResponse.getBody().asString();
        String eventId = responseBody.trim();
        UsersCountApiSteps.deleteStreetDirectory(eventId, SC_OK);
        ErknmData errorMessage = UsersCountApiSteps.deleteAgainStreetDirectory(eventId, SC_INTERNAL_SERVER_ERROR);
        UsersCountApiSteps.checkThatTheDocumentIsDeletedForStreetDirectories(errorMessage, DELETE_DOCUMENT_BTI.content);
    }

    @Test
    @AllureId("23994")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm"), @Tag("prod")})
    @DisplayName("Получить текущую дата в основной ТЗ системы")
    @Description("Проверить, что получаем текущую дата в основной ТЗ системы")
    void getTheCurrentDateInTheMainSystemSpecification() {
        Response response = UsersCountApiSteps.getTheCurrentDateInTheMainSystemSpecification(SC_OK);
        UsersCountApiSteps.verifyThatWeReceiveTheNextDayDate(response);
    }

    @Test
    @AllureId("24403")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm"), @Tag("prod")})
    @DisplayName("Проверить текущий момент времени в мс в основной ТЗ системы")
    @Description("Проверить, что получаем текущий момент времени в мс в основной ТЗ системы")
    void checkTheCurrentTimeInMsInTheMainSystemSpecification() {
        Response response = UsersCountApiSteps.checkTheCurrentTimeInMsInTheMainSystemSpecification(SC_OK);
        UsersCountApiSteps.checkTheCurrentTimeInMsInTheMainSystemSpecification(response);
    }

    @Test
    @AllureId("23999")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("mdm"), @Tag("prod")})
    @DisplayName("Получить список всех пользователей с ограниченой ролью")
    @Description("Проверить, что получаем список всех пользователей с ограниченой ролью")
    void getListOfAllUsersAccessToTheServiceIsLimitedByRole() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("MDM_USERS_ALL_RESPONSE"));
        Response response = UsersCountApiSteps.getListOfAllUsersAccessToTheServiceIsLimitedByRole(SC_OK);
        checkJsonBlockEquality("Проверить, что получаем список справочников по части имени справочника",
                expectedResponse,
                response,
                "snils",
                getDocumentValue("MDM_USERS_ALL_SNILS"));
    }
}



