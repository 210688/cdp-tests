package api.steps.cdp.mdm;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Assertions;
import ru.mos.smart.models.mdm.MessageErrorUserRegistration;
import ru.mos.smart.models.mdm.UsersCountItem;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

import static groovyjarjarantlr4.v4.runtime.misc.Utils.writeFile;
import static io.qameta.allure.Allure.step;
import static java.nio.file.Files.createDirectory;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationToken;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.MdmEndpoint.*;
import static ru.mos.smart.data.enums.DocumentValueProvider.getDocumentValue;



public class UsersCountApiSteps {

    public static List<UsersCountItem> getUserCreateDate(int httpStatusCode) {
        return (step("Получить количество созданий пользователей за указанный период", () -> {
            Response response = getAuthorizationToken()
                    .get(MDM_USER_COUNT_ENDPOINT.getPath())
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
            Response response = getAuthorizationToken()
                    .body("")
                    .get(MDM_API_V1_STATUS_USERS_COUNT.getPath())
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
            File requestMessage = new File(getDocumentValue("MDM_API_V1_NSI_DICT_SAVE_REQUEST"));
            Response response = getAuthorizationToken()
                    .body(requestMessage)
                    .post(MDM_API_V1_NSI_DICT_SAVE.getPath())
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

    public static Response permanentlyDeleteAnElementByCode(String nickDict, String code, int httpStatusCode) {
        return step("Безвозвратное удаление элемента по коду", () -> {
            Response response = getAuthorizationToken()
                    .delete(MDM_API_V1_NSI_DICT_REMOVE.getPath() + nickDict + "/byCode/" + code)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response resendingADeletionFromTheDirectory(String nickDict, String code, int httpStatusCode) {
        return step("Повторная отправка удаления из справочника", () -> {
            Response response = getAuthorizationToken()
                    .delete(MDM_API_V1_NSI_DICT_REMOVE.getPath() + nickDict + "/byCode/" + code)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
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
            File requestMessage = new File(getDocumentValue("MDM_API_V1_NSI_DICT_INCREMENT_REQUEST"));
            Response response = getAuthorizationToken()
                    .body(requestMessage)
                    .post(MDM_API_V1_NSI_DICT_INCREMENT.getPath())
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
            Response response = getAuthorizationToken()
                    .get(MDM_API_V1_BUSINESSCALENDAR.getPath() + "/" + fromLocalDateTime + "/" + toLocalDateTime)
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
        return step("Поиск пользователей по группе, департаменту и должности", () -> {
            Response response = getAuthorizationToken()
                    .get(MDM_API_V1_USERS.getPath() + "?department=" + department + "&post=" + post)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchForUsersByLogin(List<String> login, int httpStatusCode) {
        return step("Поиск пользователей по логину \"test_regression\"" + login, () -> {
            Response response = getAuthorizationToken()
                    .body(login)
                    .post(MDM_API_V1_USERS_FILTER.getPath())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response searchForUsersByLoginV2(List<String> login, int httpStatusCode) {
        return step("Поиск пользователей по логину \"test_regression\" v2" + login, () -> {
            Response response = getAuthorizationToken()
                    .body(login)
                    .post(MDM_API_V2_USERS_FILTER.getPath())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchUsersByParameters(int httpStatusCode) {
        return step("Поиск пользователя по параметрам", () -> {
            String filePath = getDocumentValue("MDM_API_V1_USERS_PARAMETRS_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = getAuthorizationToken()
                    .body(requestBody)
                    .post(MDM_API_V1_USERS_PARAMETRS.getPath())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchUsersByParametersV2(int httpStatusCode) {
        return step("Поиск пользователей по параметрам v2", () -> {
            String filePath = getDocumentValue("MDM_API_V1_USERS_PARAMETRS_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = getAuthorizationToken()
                    .body(requestBody)
                    .post(MDM_API_V2_USERS_PARAMETRS.getPath())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchForElementsOfTheDirectoryAutotests24(String nickDict, int httpStatusCode) {
        return step("Поиск элементов справочника \"autotests24\"", () -> {
            String filePath = getDocumentValue("MDM_API_V1_NSI_DICT_ELEMENTS_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = getAuthorizationToken()
                    .body(requestBody)
                    .post(MDM_API_V1_NSI_DICT_ELEMENTS.getPath() + nickDict + "?deleted=true&expandLinksMode=DEEP")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchTheListOfTheAutotestDirectoryByParameters(String subsystemCode, int httpStatusCode) {
        return step("Поиск списка справочника \"AUTOTEST\" по параметрам (иерархические/неиерархические/все)", () -> {
            Response response = getAuthorizationToken()
                    .get(MDM_API_V1_NSI_META_DICT.getPath() + subsystemCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response searchForElementsInTheAutotests24DirectoryByIdentifiers(List<String> ids, String nickDict, int httpStatusCode) {
        return step("Поиск элементов в справочнике \"autotests25\" по идентификатору" + ids, () -> {
            Response response = getAuthorizationToken()
                    .body(ids)
                    .post(MDM_API_V1_DICTIONARY_DTO_BY_IDS.getPath() + nickDict + "/" + "byIds?deleted=false&expandLinksMode=DEEP&linkAsArray=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchForElementsInTheAutotests24DirectoryByIdentifiersV2(List<String> ids, String nickDict, int httpStatusCode) {
        return step("Поиск элементов в справочнике \"autotests24\" по идентификатору v2" + ids, () -> {
            Response response = getAuthorizationToken()
                    .body(ids)
                    .post(MDM_API_V2_DICTIONARY_DTO_BY_IDS.getPath() + nickDict + "/" + "byIds?deleted=false&expandLinksMode=DEEP&linkAsArray=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getExcelOfTheAutotests24Directory(String nickDict, int httpStatusCode) {
        return step("Получить Excel справочника \"autotests24\"", () -> {
            Response response = getAuthorizationToken()
                    .get(MDM_API_V1_DICT_EXEL.getPath() + nickDict)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchGroupsById(List<String> groupIds, int httpStatusCode) {
        return step("Поиск групп по ID" + groupIds, () -> {
            Response response = getAuthorizationToken()
                    .body(groupIds)
                    .post(MDM_API_V1_USERS_GROUPS.getPath())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchGroupsByIdViaGetMethod(String groupId, int httpStatusCode) {
        return step("Поиск групп по ID через метод GET", () -> {
            Response response = getAuthorizationToken()
                    .get(MDM_API_V1_USERS_GROUP.getPath() + groupId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeGetASearchForGroupsByIdViaTheGetMethod(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что получаем поиск групп по ID через метод GET", () -> {
            String actualResponse = response.asString();
            assertEquals(expectedResponse, actualResponse, "Ответ не совпадает с ожидаемым.");
        });
    }
}

