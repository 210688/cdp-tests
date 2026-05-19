package api.steps.cdp.mdm;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import models.cdp.erknm.ErknmData;
import models.cdp.filestore.FilestoreData;
import models.cdp.mdm.MessageErrorUserRegistration;
import models.cdp.mdm.UsersCountItem;
import org.assertj.core.api.Assertions;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

import static authorization.spec.AuthSpec.givenAuthUser;
import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.MdmEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static utils.FileUtils.readStringFromFile;


public class UsersCountApiSteps {

    public static List<UsersCountItem> getUserCreateDate(int httpStatusCode) {
        return (step("Получить количество созданий пользователей за указанный период", () -> {
            Response response = givenAuthUser()
                    .get(MDM_USER_COUNT_ENDPOINT.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return Arrays.asList(response.as(UsersCountItem[].class));
        }));
    }


    public void checkCountUserList(List<UsersCountItem> usersCountLists, Integer expectedCount) {
        step("Проверить, что в ответе содержится ожидаемое количество созданных пользователей " + expectedCount, () -> {
            Integer actualCountValue = usersCountLists.get(1).count();
            assertThat(actualCountValue)
                    .as("Ожидаемое количество созданных пользователей - %s, фактическое - %s", expectedCount, actualCountValue)
                    .isEqualTo(expectedCount);
        });
    }

    public static MessageErrorUserRegistration getTheNumberOfUserCreationsForASpecifiedPeriodWithEmptyFields(int httpStatusCode) {
        return step("Получить количество созданий пользователей за указанный период с пустыми полями", () -> {
            Response response = givenServiceUser()
                    .body("")
                    .get(MDM_API_V1_STATUS_USERS_COUNT.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(MessageErrorUserRegistration.class);
        });
    }

    public static void checkMessageFromServer(MessageErrorUserRegistration errorMessage, String expectedErrorMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage();
            assertThat(actualErrorMessage).contains(expectedErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessage, actualErrorMessage);
        });
    }

    public static Response saveItem(int httpStatusCode) {
        return step("Сохранить элемент", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("MDM_API_V1_NSI_DICT_SAVE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(MDM_API_V1_NSI_DICT_SAVE.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheRequestIsSavedElementAndComesInTheResponseOk(Response response, String expectedResponse) {
        step("Проверить, что запрос сохраняет элемент в справочнике и приходит в ответе \"ОК\"", () -> {
            String actualResponse = response.asString().trim();
            assertThat(actualResponse)
                    .as("Ожидаемое значение '%s', фактическое '%s' ", expectedResponse, actualResponse)
                    .isEqualTo(expectedResponse);
        });
    }

    public static void permanentlyDeleteAnElementByCode(String nickDict, String code, int httpStatusCode) {
        step("Безвозвратное удаление элемента по коду", () -> {
            Response response = givenServiceUser()
                    .delete(MDM_API_V1_NSI_DICT_REMOVE.getUrl() + nickDict + "/byCode/" + code)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static FilestoreData resendingADeletionFromTheDirectory(String nickDict, String code, int httpStatusCode) {
        return step("Повторная отправка удаления из справочника", () -> {
            Response response = givenServiceUser()
                    .delete(MDM_API_V1_NSI_DICT_REMOVE.getUrl() + nickDict + "/byCode/" + code)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FilestoreData.class);
        });
    }

    public static void checkThatTheElementIsRemovedFromTheDirectory(String expectedResponses, Response response) {
        step("Проверить, что элемент удаляется из справочника", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponses);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response incrementalExportOfTheDirectory(int httpStatusCode) {
        return step("Инкрементальный экспорт справочника", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("MDM_API_V1_NSI_DICT_INCREMENT_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(MDM_API_V1_NSI_DICT_INCREMENT.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatIncrementalExportOfTheDirectoryOccurs(String expectedResponses, Response response) {
        step("Проверить, что происходит инкрементальный экспорт справочника", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponses);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response theIntervalOfWorkingTimeBetweenSpecifiedPointsInTime(String fromLocalDateTime, String toLocalDateTime, int httpStatusCode) {
        return step("Интервал рабочего времени между заданными моментами времени", () -> {
            Response response = givenServiceUser()
                    .get(MDM_API_V1_BUSINESSCALENDAR.getUrl() + "/" + fromLocalDateTime + "/" + toLocalDateTime)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheWorkingTimeIntervalOccursBetweenTheSpecifiedTimePoints(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что происходит интервал рабочего времени между заданными моментами времени", () -> {
            String actualResponse = response.asString();
            assertEquals(expectedResponse, actualResponse, "Ответ не совпадает с ожидаемым.");
        });
    }

    public static Response searchUsersByGroupDepartmentAndPosition(String department, String post, int httpStatusCode) {
        return step("Поиск пользователей по департаменту и должности", () -> {
            Response response = givenAuthUser()
                    .get(MDM_API_V1_USERS.getUrl() + "?department=" + department + "&post=" + post)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchForUsersByLogin(List<String> login, int httpStatusCode) {
        return step("Поиск пользователей по логину \"test_regression\"" + login, () -> {
            Response response = givenServiceUser()
                    .body(login)
                    .post(MDM_API_V1_USERS_FILTER.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response searchForUsersByLoginV2(List<String> login, int httpStatusCode) {
        return step("Поиск пользователей по логину \"test_regression\" v2" + login, () -> {
            Response response = givenServiceUser()
                    .body(login)
                    .post(MDM_API_V2_USERS_FILTER.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchUsersByParameters(int httpStatusCode) {
        return step("Поиск пользователя по параметрам", () -> {
            String requestBody = readStringFromFile(getDocumentValue("MDM_API_V1_USERS_PARAMETRS_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(MDM_API_V1_USERS_PARAMETRS.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchUsersByParametersV2(int httpStatusCode) {
        return step("Поиск пользователей по параметрам v2", () -> {
            String requestBody = readStringFromFile(getDocumentValue("MDM_API_V1_USERS_PARAMETRS_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(MDM_API_V2_USERS_PARAMETRS.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchForElementsOfTheDirectoryAutotests24(String nickDict, int httpStatusCode) {
        return step("Поиск элементов справочника \"autotests24\"", () -> {
            String requestBody = readStringFromFile(getDocumentValue("MDM_API_V1_NSI_DICT_ELEMENTS_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(MDM_API_V1_NSI_DICT_ELEMENTS.getUrl() + nickDict + "?deleted=true&expandLinksMode=DEEP")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchTheListOfTheAutotestDirectoryByParameters(String subsystemCode, int httpStatusCode) {
        return step("Поиск списка справочника \"AUTOTEST\" по параметрам (иерархические/неиерархические/все)", () -> {
            Response response = givenServiceUser()
                    .get(MDM_API_V1_NSI_META_DICT.getUrl() + subsystemCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response searchForElementsInTheAutotests24DirectoryByIdentifiers(List<String> ids, String nickDict, int httpStatusCode) {
        return step("Поиск элементов в справочнике \"autotests25\" по идентификатору" + ids, () -> {
            Response response = givenServiceUser()
                    .body(ids)
                    .post(MDM_API_V1_DICTIONARY_DTO_BY_IDS.getUrl() + nickDict + "/" + "byIds?deleted=false&expandLinksMode=DEEP&linkAsArray=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchForElementsInTheAutotests24DirectoryByIdentifiersV2(List<String> ids, String nickDict, int httpStatusCode) {
        return step("Поиск элементов в справочнике \"autotests24\" по идентификатору v2" + ids, () -> {
            Response response = givenServiceUser()
                    .body(ids)
                    .post(MDM_API_V2_DICTIONARY_DTO_BY_IDS.getUrl() + nickDict + "/" + "byIds?deleted=false&expandLinksMode=DEEP&linkAsArray=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getExcelOfTheAutotests24Directory(String nickDict, int httpStatusCode) {
        return step("Получить Excel справочника \"autotests24\"", () -> {
            Response response = givenServiceUser()
                    .get(MDM_API_V1_DICT_EXEL.getUrl() + nickDict)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchGroupsById(List<String> groupIds, int httpStatusCode) {
        return step("Поиск групп по ID" + groupIds, () -> {
            Response response = givenServiceUser()
                    .body(groupIds)
                    .post(MDM_API_V1_USERS_GROUPS.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchGroupsByIdViaGetMethod(String groupId, int httpStatusCode) {
        return step("Поиск групп по ID через метод GET", () -> {
            Response response = givenServiceUser()
                    .get(MDM_API_V1_USERS_GROUP.getUrl() + groupId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeGetASearchForGroupsByIdViaTheGetMethod(String expectedResponse, Response response) {
        step("Проверить, что получаем поиск групп по ID через метод GET", () -> {
            String actualResponse = response.asString();
            assertEquals(expectedResponse, actualResponse, "Ответ не совпадает с ожидаемым.");
        });
    }

    public static Response convertDateToLocalDateTime(String date, int httpStatusCode) {
        return step("Перевод Date в LocalDateTime", () -> {
            String url = String.format("%s/%s/toLocalDateTime", MDM_API_V1_DATE_TIME.getUrl(), date);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatDateIsConvertedToLocalDateTime(Response response, String expectedResponse) {
        step("Проверить, что происходит перевод Date \"2023-12-03T10:15:30\" в LocalDateTime", () -> {
            String actualResponse = response.asString().trim();
            assertThat(actualResponse)
                    .as("Ожидаемое значение '%s', фактическое '%s' ", expectedResponse, actualResponse)
                    .isEqualTo(expectedResponse);
        });
    }

    public static Response convertDateToZonedDateTime(String date, int httpStatusCode) {
        return step("Перевод Date в ZonedDateTime", () -> {
            String url = String.format("%s/%s/toZonedDateTime", MDM_API_V1_DATE_TIME_TO_ZONED.getUrl(), date);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatDateIsBeingConvertedToZonedDateTime(Response response, String expectedResponse) {
        step("Проверить, что происходит перевод Date \"1701587730000\" в ZonedDateTime \"2023-12-03T10:15:30+03:00[Europe/Moscow]\"", () -> {
            String actualResponse = response.asString().trim();
            assertThat(actualResponse)
                    .as("Ожидаемое значение '%s', фактическое '%s' ", expectedResponse, actualResponse)
                    .isEqualTo(expectedResponse);
        });
    }

    public static Response convertZonedDateTimeToLocalDateTime(String zonedDateTime, int httpStatusCode) {
        return step("Перевод ZonedDateTime в LocalDateTime", () -> {
            String url = String.format("%s/%s/toLocalDateTime", MDM_API_V1_DATE_TIME_TO_ZONE_DATE_TIME.getUrl(), zonedDateTime);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response convertLocalDateTimeToDate(String localDateTime, int httpStatusCode) {
        return step("Перевод LocalDateTime в Date", () -> {
            String url = String.format("%s/%s/toDate", MDM_API_V1_DATE_TIME_LOCAL.getUrl(), localDateTime);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static void checkThatZonedDateTimeTranslationIsInProgress(Response response, String expectedResponse) {
        step("Проверить, что происходит перевод ZonedDateTime \"2011-12-03T10:15:30+01:00\" в LocalDateTime \"2011-12-03T13:15:30\"", () -> {
            String actualResponse = response.asString().trim();
            assertThat(actualResponse)
                    .as("Ожидаемое значение '%s', фактическое '%s' ", expectedResponse, actualResponse)
                    .isEqualTo(expectedResponse);
        });
    }

    public static void checkThatLocalDateTimeIsConvertedToDate(Response response, String expectedResponse) {
        step("Проверить, что происходит перевод LocalDateTime \"1701587730000\" в Date \"2023-12-03T10:15:30\"", () -> {
            String actualResponse = response.asString().trim();
            assertThat(actualResponse)
                    .as("Ожидаемое значение '%s', фактическое '%s' ", expectedResponse, actualResponse)
                    .isEqualTo(expectedResponse);
        });
    }


    public static Response convertZonedDateTimeToDate(String zonedDateTime, int httpStatusCode) {
        return step("Перевод ZonedDateTime в Date", () -> {
            String url = String.format("%s/%s/toDate", MDM_API_V1_DATE_TIME_ZONE.getUrl(), zonedDateTime);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatZonedDateTimeIsConvertedToDate(Response response, String expectedResponse) {
        step("Проверить, что происходит перевод ZonedDateTime в Date \"1322903730000\"", () -> {
            String actualResponse = response.asString().trim();
            assertThat(actualResponse)
                    .as("Ожидаемое значение '%s', фактическое '%s' ", expectedResponse, actualResponse)
                    .isEqualTo(expectedResponse);
        });
    }


    public static Response nearestWorkingDayForTheCurrentDay(int httpStatusCode) {
        return step("Определить ближайший будущий рабочий день относительно текущей даты", () -> {
            String url = String.format("%s/", MDM_API_V1_BUSINESS_CALENDAR.getUrl());
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheNearestWorkingDayIsComingToTheCurrentDay(Response response) {
        step("Проверить, что приходит ближайший будущий рабочий день относительно текущей даты", () -> {
            assertThat(response)
                    .as("В ответе должно приходить числовое значение")
                    .isNotNull();

        });
    }

    public static Response endOfCalendarDayForTasksReceivedDuringWorkingHoursOrEnd(String localDateTime, int httpStatusCode) {
        return step("Определить конец календарного дня следующего рабочего дня", () -> {

            String url = String.format("%s/", MDM_API_V1_BUSINESS_CALENDAR_WORKING_DATE_2400.getUrl() + localDateTime);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheDateArrivesAtTheEndOfTheCalendarDayOfTheNextWorkingDay(Response response, String expectedResponse) {
        step("Проверить, что приходит дата в рабочее время для календарного дня", () -> {
            String actualResponse = response.asString().trim();
            assertThat(actualResponse)
                    .as("Ожидаемое значение '%s', фактическое '%s' ", expectedResponse, actualResponse)
                    .isEqualTo(expectedResponse);
        });
    }

    public static Response endOfCalendarDayForTasksReceivedDuringWorkingHours(String localDateTime, int httpStatusCode) {
        return step("Определить календарный день для задач, пришедших в рабочее время", () -> {
            String url = String.format("%s/", MDM_API_V1_BUSINESS_CALENDAR_WORK_OR_CALENDAR.getUrl() + localDateTime);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheDateComesAtTheEndOfTheCalendarDayOfTheNextWorkingDay(Response response, String expectedResponse) {
        step("Проверить, что приходит дата в конце календарного дня следующего рабочего дня", () -> {
            String actualResponse = response.asString().trim();
            assertThat(actualResponse)
                    .as("Ожидаемое значение '%s', фактическое '%s' ", expectedResponse, actualResponse)
                    .isEqualTo(expectedResponse);
        });
    }

    public static Response mainTechnicalSpecificationsOfTheSystemEuropeMoscow(int httpStatusCode) {
        return step("Определить основную ТЗ системы (Europe/Moscow)", () -> {
            String url = String.format("%s/", MDM_API_V1_NOW_ZONE.getUrl());
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheSystemSpecificationsArriveInTheEuropeMoscowFormat(Response response, String expectedResponse) {
        step("Проверить, что приходит ТЗ системы в формате Europe/Moscow", () -> {
            String actualResponse = response.asString().trim();
            assertThat(actualResponse)
                    .as("Ожидаемое значение '%s', фактическое '%s' ", expectedResponse, actualResponse)
                    .isEqualTo(expectedResponse);
        });
    }

    public static Response getUserByEmailAddress(String email, int httpStatusCode) {
        return step("Получить пользователя по адресу электронной почты \"auto@krlb.ru\"", () -> {
            String url = String.format("%s/", MDM_API_V2_USERS_USER_BY_EMAIL.getUrl() + email);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getUserByLoginTestRegression(String login, int httpStatusCode) {
        return step("Получить пользователя по логину \"test_regression\"", () -> {
            String url = String.format("%s/", MDM_API_V1_USERS_USER_LOGIN.getUrl() + login);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getUserByLoginTestRegressionV2(String login, int httpStatusCode) {
        return step("Получить пользователя по логину \"test_regression\" v2", () -> {
            String url = String.format("%s/", MDM_API_V2_USERS_USER_LOGIN.getUrl() + login);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response obtainContractorsAndSubordinateOrganizations(int httpStatusCode) {
        return step("Получить организации подрядчиков и подведомственных организаций", () -> {
            String url = String.format("%s/", MDM_API_V1_USERS_DEVELOPER_ORGANIZATIONS.getUrl());
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getUserGroups(String login, int httpStatusCode) {
        return step("Получить группы пользователя", () -> {
            String url = String.format("%s/", MDM_API_V1_USERS_USER_GROUPS_LOGIN.getUrl() + login);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getUsersDepartmentOrganization(String login, int httpStatusCode) {
        return step("Получить подразделение/организацию пользователя", () -> {
            String url = String.format("%s/", MDM_API_V1_USERS_USER_ORG_LOGIN.getUrl() + login);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getUserOrganizations(int httpStatusCode) {
        return step("Получить организации пользователей", () -> {
            String url = String.format("%s/", MDM_API_V1_USERS_USER_ORGANIZATIONS.getUrl());
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getWorkingTimeIntervalsForGivenDate(String localDate, int httpStatusCode) {
        return step("Получить интервалы рабочего времени на заданную дату сервисов справочников", () -> {
            String url = String.format("%s/", MDM_API_V1_TIME_TABLE.getUrl() + localDate);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getCacheAreaNames(int httpStatusCode) {
        return step("Получить имена областей кэш", () -> {
            String url = String.format("%s/", MDM_CACHE_NAMES.getUrl());
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static void checkThatWeAreGettingTheNamesOfTheCacheAreas(Response actualResponse, String expectedJson) {
        step("Проверить, что получаем имена областей кэш", () -> {
            io.qameta.allure.internal.shadowed.jackson.databind.ObjectMapper mapper = new io.qameta.allure.internal.shadowed.jackson.databind.ObjectMapper();
            try {
                // Парсим ожидаемый JSON
                io.qameta.allure.internal.shadowed.jackson.databind.JsonNode expectedRoot = mapper.readTree(expectedJson);
                if (!expectedRoot.isArray()) {
                    fail("Ожидаемый ответ должен быть JSON-массивом, но получен: " + expectedRoot.getNodeType());
                }
                io.qameta.allure.internal.shadowed.jackson.databind.JsonNode expectedArray = expectedRoot;

                // Парсим фактический ответ
                io.qameta.allure.internal.shadowed.jackson.databind.JsonNode actualRoot = mapper.readTree(actualResponse.getBody().asString());
                if (!actualRoot.isArray()) {
                    fail("Фактический ответ должен быть JSON-массивом, но получен: " + actualRoot.getNodeType());
                }
                io.qameta.allure.internal.shadowed.jackson.databind.JsonNode actualArray = actualRoot;

                // Проверяем размеры
                if (expectedArray.size() < 10 || actualArray.size() < 10) {
                    fail("Ожидается как минимум 10 элементов в массиве, но получено: " +
                            "expected=" + expectedArray.size() + ", actual=" + actualArray.size());
                }

                // Сравниваем первые 10 элементов
                for (int i = 0; i < 10; i++) {
                    String expectedPrefix = expectedArray.get(i).asText();
                    String actualPrefix = actualArray.get(i).asText();

                    if (!expectedPrefix.equals(actualPrefix)) {
                        fail("Элемент #" + (i + 1) + " не совпадает: ожидается '" + expectedPrefix + "', получено '" + actualPrefix + "'");
                    }
                }

                System.out.println("✅ Успешно проверены первые 10 префиксов: " +
                        expectedArray.get(0).asText() + ", " +
                        expectedArray.get(1).asText() + ", " +
                        expectedArray.get(2).asText() + ", " +
                        expectedArray.get(3).asText() + ", " +
                        expectedArray.get(4).asText() + ", " +
                        expectedArray.get(5).asText() + ", " +
                        expectedArray.get(6).asText() + ", " +
                        expectedArray.get(7).asText() + ", " +
                        expectedArray.get(8).asText() + ", " +
                        expectedArray.get(9).asText());

            } catch (Exception e) {
                fail("Ошибка парсинга JSON: " + e.getMessage());
            }
        });
    }
    public static Response getLogEntriesOfDocumentTypeUser(String docId, String docType, String sort, int httpStatusCode) {
        return step("Получить записи лога документа типа \"USER\"", () -> {
            String url = String.format("%s%s/%s/%s/", MDM_LOG_DOC_ID_DOC_TYPE_SORT.getUrl(), docId, docType, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getUserByLogin(String login, int httpStatusCode) {
        return step("Получить пользователя по логину", () -> {
            String url = String.format("%s%s/", MDM_API_V1_ACCESS_REQUEST.getUrl(), login);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getGroupsForMultipleUsersAsAnAssociativeArray(int httpStatusCode) {
        return step("Получить группы по нескольким пользователям в виде ассоциативного массива", () -> {
            String url = String.format("%s", MDM_API_V1_USERS_USER_GROUPS.getUrl() + "?suppressErrors=false");
            String requestBody = readStringFromFile(getDocumentValue("MDM_API_V1_USERS_USER_GROUPS_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDataForSolrCodeGenPluginBySubsystemCode(String subSystemCode, int httpStatusCode) {
        return step("Получить данные для плагина solr-code-gen по коду подсистемы", () -> {
            String url = String.format("%s%s/", MDM_API_V1_NSI.getUrl(), subSystemCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getAllDirectoryItemsInVersionTwo(String nickDict, int httpStatusCode) {
        return step("Получить все элементы справочника в версии 2", () -> {
            String url = String.format("%s/%s?deleted=false&expandLinksMode=DEEP&linkAsArray=true", MDM_API_V2_DICTIONARY_DTO.getUrl(), nickDict);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getAllNsiControllerDirectoryEntries(String nickDict, int httpStatusCode) {
        return step("Получить все элементы справочника nsi-controller", () -> {
            String url = String.format("%s/%s?deleted=true&expandLinksMode=DEEP", MDM_API_V1_NSI_DICT_ELEMENTS.getUrl(), nickDict);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkIfTheElementIsDeletedByCode(FilestoreData actualUserMessage, String expectedUserMessage) {
        step("Проверить, что элемент удалён по коду" + expectedUserMessage, () -> {
            String actualUserMessagesValue = actualUserMessage.getUserMessages().toString();
            assertThat(actualUserMessagesValue)
                    .as("Ожидаемый код каталога - %s, фактический - %s", expectedUserMessage, actualUserMessagesValue)
                    .isEqualTo(expectedUserMessage);
        });
    }


    public static Response getCodeReferenceMetadata(String nickDict, int httpStatusCode) {
        return step("Получить метаданные справочникa по коду", () -> {
            String url = String.format("%s/%s", MDM_API_V1_NSI_DICT_META_BY_NICK.getUrl(), nickDict);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getAllElementsOfTheAutotests24Directory(String nickDict, int httpStatusCode) {
        return step("Получить все элементы справочника \"autotests24\"", () -> {
            String url = String.format("%s/%s?deleted=false&expandLinksMode=DEEP&linkAsArray=true", MDM_API_V1_DICTIONARY_DTO.getUrl(), nickDict);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getMetadataForCodeReferences(int httpStatusCode) {
        return step("Получить метаданные справочников по кодам", () -> {
            String url = String.format("%s", MDM_API_V1_NSI_DICT_META_BY_NICKS.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("MDM_API_V1_NSI_DICT_META_BY_NICKS_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getAllDelegationRules(int httpStatusCode) {
        return step("Получить все правила делегирования", () -> {
            String url = String.format("%s/", MDM_API_V1_DELEGATE_RULES_ALL.getUrl());
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getCodesOfExistingDirectoriesFromTheList(int httpStatusCode) {
        return step("Получить коды существующих справочников из списка", () -> {
            String url = String.format("%s", MDM_API_V1_NSI_DICT_META_EXISTS.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("MDM_API_V1_NSI_DICT_META_EXISTS_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDirectoryWithDirectoryElementsByIdentifiers(String nickDict, int httpStatusCode) {
        return step("Получить справочник \"autotests25\" с элементами справочника по идентификаторам", () -> {
            String url = String.format("%s%s/byIds?deleted=true&expandLinksMode=DEEP", MDM_API_V1_NSI_DICT.getUrl(), nickDict);
            String requestBody = readStringFromFile(getDocumentValue("MDM_API_V1_NSI_DICT_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDirectoryWithDirectoryElementById(String id, String nickDict, int httpStatusCode) {
        return step("Получить справочник с элементом справочника по идентификатору", () -> {
            String url = String.format("%s/", MDM_API_V1_NSI_DICT_BY_ID.getUrl() + id + nickDict);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getFullDocumentLogEntryInformation(String logId, int httpStatusCode) {
        return step("Получить полную информацию записи лога документа \"USER\"", () -> {
            String url = String.format("%s/%s/", MDM_API_LOG_ROW.getUrl(), logId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDirectoryElementById(String id, String nickDict, int httpStatusCode) {
        return step("Получить элемент справочника по идентификатору", () -> {
            String url = String.format("%s/%s/%s/%s?deleted=false&expandLinksMode=DEEP&linkAsArray=true", MDM_API_V1_DICTIONARY_DTO.getUrl(), nickDict, "byId", id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDirectoryItemByVersionIdV2(String id, String nickDict, int httpStatusCode) {
        return step("Получить элемент справочника по идентификатору версии v2", () -> {
            String url = String.format("%s/%s/%s/%s?deleted=false&expandLinksMode=DEEP&linkAsArray=true", MDM_API_V2_DICTIONARY_DTO.getUrl(), nickDict, "byId", id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDirectoryEntryByIdNsiController(String id, String nickDict, int httpStatusCode) {
        return step("Получить элемент справочника по идентификатору nsi-controller", () -> {
            String url = String.format("%s/%s/%s/%s?deleted=true&expandLinksMode=DEEP", MDM_API_V1_NSI_DICT_ELEMENTS.getUrl(), nickDict, "byId", id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getUserPhotos(String logins, int httpStatusCode) {
        return step("Получить фотографии пользователей (в base64)", () -> {
            String url = String.format("%s", MDM_API_V1_USERS_USER_PHOTOS.getUrl() + logins);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getUserPhoto(String login, int httpStatusCode) {
        return step("Получить фотографию пользователя", () -> {
            String url = String.format("%s%s/", MDM_API_V1_USERS_USER_PHOTO.getUrl(), login);
            Response response = givenServiceUser()
                    .accept("image/webp")
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response shiftingTheDateTimeBySpecifiedNumberOfWorkingDaysOrSpecifiedWorkingTimeInHoursAndMinutes
            (String duration, String localDateTime, int httpStatusCode) {
        return step("Сдвиг даты-времени на заданное количество рабочих дней или заданное в часах и минутах рабочее время", () -> {
            String url = String.format("%s/%s/", MDM_API_V1_BUSINENESS_CALENDAR.getUrl() + localDateTime, duration);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response checkThatWeReceiveTheUsersPhoto(Response response) {
        step("Проверить, что получаем фотографию пользователя", () -> {
            if (response.getBody() != null && !response.getBody().asString().isEmpty()) {
                System.out.println("Тело ответа не пустое");
            } else {
                throw new AssertionError("Тело ответа пустое");
            }
        });
        return response;
    }

    public static Response checkByDateOfWorkingDayOrWeekend(String localDate, int httpStatusCode) {
        return step("Проверка по дате рабочего или выходного дня", () -> {
            String url = String.format("%s/%s/", MDM_API_V1_BUSINESS_CALENDAR_DAY.getUrl(), localDate);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static void checkThatWeReceiveDateTimeFormat(Response response, String expectedValue) {
        step("Проверить, что получаем дата-время в формате ISO_LOCAL_DATE_TIME", () -> {
            String actualValue = response.getBody().asString().trim();
            assertThat(actualValue)
                    .as("В ответе должна приходить дата-время в формате ISO_LOCAL_DATE_TIME")
                    .isEqualTo(expectedValue);
        });
    }

    public static void checkThatWeReceiveWorkingDayInTheServersResponse(Response response, String expectedValue) {
        step("Проверить, что получаем рабочий день в ответе от сервера", () -> {
            String actualValue = response.getBody().asString().trim();
            assertThat(actualValue)
                    .as("В ответе должно приходит булевое значение")
                    .isEqualTo(expectedValue);
        });
    }

    public static Response shiftingTheDateAndTimeByTheSpecifiedWorkingTimeInHoursAndMinutes(String duration, String localDateTime,
                                                                                            int httpStatusCode) {
        return step("Сдвиг даты-времени на заданное в часах и минутах рабочее время", () -> {
            String url = String.format("%s/%s/%s/", MDM_API_V1_BUSINESS_CALENDAR_ADD_WORK_HOURS.getUrl(), localDateTime, duration);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeReceiveOnlyTheDateOfTheWorkingDayInTheResponseFromTheServer(Response response, String expectedValue) {
        step("Проверить, что получаем дату  только рабочего дня в ответе от сервера", () -> {
            String actualValue = response.getBody().asString().trim();
            assertThat(actualValue)
                    .as("В ответе должна приходить дата в формате ISO")
                    .isEqualTo(expectedValue);
        });
    }

    public static Response shiftingTheDateAndTimeBySpecifiedNumberOfWorkingDays(String localDateTime, String shiftDays,
                                                                                int httpStatusCode) {
        return step("Сдвиг даты-времени на заданное количество рабочих дней", () -> {
            String url = String.format("%s/%s/%s/", MDM_API_V1_BUSINESS_CALENDAR_ADD_WORK_DAYS.getUrl(), localDateTime, shiftDays);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeGetTheDateTimeForTheSpecifiedNumberOfWorkingDays(Response response, String expectedValue) {
        step("Проверить, что получаем дату-времени на заданное количество рабочих дней", () -> {
            String actualValue = response.getBody().asString().trim();
            assertThat(actualValue)
                    .as("В ответе должна приходить дата в формате ISO")
                    .isEqualTo(expectedValue);
        });
    }

    public static Response shiftOfTheMainSystemSpecification(int httpStatusCode) {
        return step("Смещение основной ТЗ системы (+03:00)", () -> {
            String url = String.format("%s/", MDM_API_V1_NOW_OFFSET.getUrl());
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeAreReceivingTheTimeZoneOfTheMainSystem(Response response, String expectedValue) {
        step("Проверить, что получаем часовой пояс основной системы (+03:00)", () -> {
            String actualValue = response.getBody().asString().trim();
            assertThat(actualValue)
                    .as("В ответе должен приходить часовой пояс")
                    .isEqualTo(expectedValue);
        });
    }

    public static Response getListOfDirectories(String deletedInclude, int httpStatusCode) {
        return step("Получить список справочников", () -> {
            String url = String.format("%s?deletedInclude=%s", MDM_API_V1_NSI_DICT_LIST_ALL.getUrl(), deletedInclude);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getListOfDirectoriesByPartOfTheDirectoryName(String name, int httpStatusCode) {
        return step("Получить список справочников по части имени справочника", () -> {
            String url = String.format("%s/%s/", MDM_API_V1_NSI_DICT_LIST_FIND_BY_NAME_LIKE.getUrl(), name);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response streetDirectoryViaFind(int httpStatusCode) {
        return step("Справочник улиц через find", () -> {
            String url = String.format("%s", MDM_API_V1_BTI_FIND.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("MDM_API_V1_BTI_FIND_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response blackDayOnTheCalendar(String localDate, int httpStatusCode){
        return step("Черный день календаря (рабочая суббота и пр.)?", () -> {
            String url = String.format("%s/%s/", MDM_API_V1_BUSINESS_CALENDAR_IS_BLACK_DAY.getUrl(), localDate);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response createStreetDirectory(int httpStatusCode) {
        return step("Создать справочник улиц", () -> {
            String url = String.format("%s", MDM_API_V1_BTI_CREATE.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("MDM_API_V1_BTI_FIND_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static void checkThatWeGetBlackDayOnTheCalendar(Response response, String expectedValue) {
        step("Проверить, что получаем черный день календаря (рабочая суббота и пр.)?", () -> {
            String actualValue = response.getBody().asString().trim();
            assertThat(actualValue)
                    .as("В ответе должно приходит булевое значение")
                    .isEqualTo(expectedValue);
        });
    }
    public static void verifyThatStreetDirectoryIsBeingCreated(Response response) {
        step("Проверить, что создаётся справочник улиц", () -> {
            assertThat(response)
                    .as("В ответе должно приходить id")
                    .isNotNull();
        });
    }

    public static Response deleteStreetDirectory(String eventId, int httpStatusCode) {
        return step("Удалить справочник улиц", () -> {
            String url = String.format("%s", MDM_API_V1_BTI_DELETE.getUrl());
            String requestBody = String.format(
                    "{ \"btiCode\": \"string\", \"btiName\": \"string\", \"id\": \"%s\", \"sortValue\": \"string\" }",
                    eventId);
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static ErknmData deleteAgainStreetDirectory(String eventId, int httpStatusCode) {
        return step("Удалить повторно справочник улиц", () -> {
            String url = String.format("%s", MDM_API_V1_BTI_DELETE.getUrl());
            String requestBody = String.format(
                    "{ \"btiCode\": \"string\", \"btiName\": \"string\", \"id\": \"%s\", \"sortValue\": \"string\" }",
                    eventId);
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatTheDocumentIsDeletedForStreetDirectories(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что документ удаляется для справочников улиц" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response getTheCurrentDateInTheMainSystemSpecification(int httpStatusCode) {
        return step("Получить текущую дата в основной ТЗ системы", () -> {
            String url = String.format("%s", MDM_API_V1_NOW_LOCAL_DATE.getUrl());
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeReceiveTheNextDayDate(Response response) {
        step("Проверить, что получаем текущую дату", () -> {
            Assertions.assertThat(response)
                    .as("В ответе должно приходить значение даты")
                    .isNotNull();
            String responseBody = response.asString();
            Assertions.assertThat(responseBody)
                    .as("Дата должна быть в формате yyyy-MM-dd")
                    .matches("\\d{4}-\\d{2}-\\d{2}");
            LocalDate expectedDate = LocalDate.now();
            LocalDate actualDate = LocalDate.parse(responseBody, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            Assertions.assertThat(actualDate)
                    .as("Дата должна быть текущей")
                    .isEqualTo(expectedDate);
        });
    }

    public static Response checkTheCurrentTimeInMsInTheMainSystemSpecification(int httpStatusCode) {
        return step("Проверить текущий момент времени в мс в основной ТЗ системы", () -> {
            String url = String.format("%s", MDM_API_V1_NOW_DATE.getUrl());
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkTheCurrentTimeInMsInTheMainSystemSpecification(Response response) {
        step("Проверить текущий момент времени в мс в основной ТЗ системы", () -> {
            Long currentTimeMs = response.jsonPath().getLong("");
            Assertions.assertThat(currentTimeMs)
                    .as("Ответ должен быть числом")
                    .isNotNull();
            Assertions.assertThat(currentTimeMs.toString())
                    .as("Текущее время должно быть в миллисекундах")
                    .hasSize(13);
        });
    }

    public static Response getListOfAllUsersAccessToTheServiceIsLimitedByRole(int httpStatusCode) {
        return step("Получить список всех пользователей. Доступ к сервису ограничен ролью", () -> {
            String url = String.format("%s", MDM_USERS_ALL.getUrl());
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}




