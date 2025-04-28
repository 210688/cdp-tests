package api.steps.cdp.access;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import ru.mos.smart.models.access.RolesList.RolesListItem;
import ru.mos.smart.models.access.UserProfile.UserProfileItem;

import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationTokenNotServiceUser;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.AccessEndpoint.*;
import static ru.mos.smart.data.endpoints.Endpoints.*;
import static ru.mos.smart.data.enums.DocumentValueProvider.getDocumentValue;
import static ru.mos.smart.utils.JsonUtils.jsonStringToListObjects;
import static ru.mos.smart.utils.SoftAssertUtils.softAssertions;

public class AccessSteps {

    public static UserProfileItem[] getUserGrantAccessRight(String fio, int httpStatusCode) {
        return step("Получить список пользователей по части ФИО", () -> {
            Response response = getAuthorizationTokenNotServiceUser()
                    .get(USER_LIST.getUrl() + fio)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(UserProfileItem[].class);
        });
    }

    public static RolesListItem[] getListsOfRoles(String roleName, int httpStatusCode) {
        return step("Получить списки ролей для предоставления прав доступа", () -> {
            Response response = getAuthorizationTokenNotServiceUser()
                    .get(ROLES_LIST.getUrl() + roleName)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RolesListItem[].class);
        });
    }

    public static void checkUserInList(UserProfileItem[] actualUserList, String expectedLogin,
                                       String expectedMail, String expectedOrganization, String expectedFio) {
        step("Проверить, что тело ответа содержит пользователя с логином " + expectedLogin + ", почтой " + expectedMail + ", " +
                "организацией " + expectedOrganization + " и ФИО " + expectedFio, () -> {

            UserProfileItem foundUser = Arrays.stream(actualUserList)
                    .filter(user -> user.login().equals(expectedLogin))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("Пользователь с логином '" + expectedLogin + "' не найден"));

            softAssertions()
                    .assertThat(foundUser.mail())
                    .as("Ожидаемая почта для логина %s - %s, фактическая почта - %s", expectedLogin, expectedMail, foundUser.mail())
                    .isEqualTo(expectedMail);

            softAssertions()
                    .assertThat(foundUser.organization())
                    .as("Ожидаемая организация для логина %s - %s, фактическая организация - %s", expectedLogin, expectedOrganization,
                            foundUser.organization())
                    .isEqualTo(expectedOrganization);

            softAssertions()
                    .assertThat(foundUser.fio())
                    .as("Ожидаемое ФИО для логина %s - %s, фактическое ФИО - %s", expectedLogin, expectedFio, foundUser.fio())
                    .isEqualTo(expectedFio);

            long mailCount = Arrays.stream(actualUserList)
                    .filter(user -> user.mail().equals(expectedMail))
                    .count();

            softAssertions()
                    .assertThat(mailCount)
                    .as("Почта %s должна быть уникальной среди всех пользователей, но она встречается %d раз", expectedMail, mailCount)
                    .isEqualTo(1);
        });
    }

    public static void checkEmptyArrayFromServer(UserProfileItem[] responseBody) {
        step("Проверить, что в ответе на запрос приходит пустой список", () -> {
            assertThat(responseBody).isEmpty();
        });
    }

    public static void checkUserProfiles(UserProfileItem[] actualUserProfiles, String expectedUserProfilesJson) {
        step("Проверить, что тело ответа содержит ожидаемую модель данных пользователей " + expectedUserProfilesJson, () -> {
            List<UserProfileItem> expectedUserProfiles = jsonStringToListObjects(expectedUserProfilesJson, UserProfileItem.class);
            assertThat(actualUserProfiles)
                    .as("Ожидаемая модель - %s, фактическая модель - %s", expectedUserProfiles, actualUserProfiles)
                    .containsExactlyElementsOf(expectedUserProfiles);
        });
    }

    public static void checkRoles(RolesListItem[] actualRolesProfiles, String expectedRolesProfilesJson) {
        step("Проверить, что тело ответа содержит ожидаемую модель ролей доступа " + expectedRolesProfilesJson, () -> {
            List<RolesListItem> expectedRolesProfiles = jsonStringToListObjects(expectedRolesProfilesJson, RolesListItem.class);
            assertThat(actualRolesProfiles)
                    .as("Ожидаемая модель - %s, фактическая модель - %s", expectedRolesProfiles, actualRolesProfiles)
                    .containsExactlyElementsOf(expectedRolesProfiles);
        });
    }

    public static void checkRolesInList(RolesListItem[] actualRoleList, String expectedName,
                                        String expectedCode) {
        step("Проверить, что тело ответа содержит роль " + expectedName + ", код роли " + expectedCode, () -> {

            RolesListItem foundRoles = Arrays.stream(actualRoleList)
                    .filter(roles -> roles.name().equals(expectedName))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("Роль доступа '" + expectedName + "' не найдена в списке"));

            softAssertions()
                    .assertThat(foundRoles.code())
                    .as("Ожидаемое имя роли для кода %s - %s, фактическая роль - %s", expectedCode, expectedName,
                            foundRoles.code())
                    .isEqualTo(expectedCode);

        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaJsonPatchPartialViaPutTrue(String anyDocumentTypeCode, String id,
                                                                                       int httpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Patch (частичное) через PUT", () -> {
            File requestMessage = new File(getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST_TRUE"));
            Response response = getAuthorizationTokenNotServiceUser()
                    .body(requestMessage)
                    .put(ACCESS_CRUD_PATCH_ID + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaJsonPatchPartialViaPutFalse(String anyDocumentTypeCode, String id,
                                                                                        int httpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Patch (частичное) через PUT", () -> {
            File requestMessage = new File(getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST_FALSE"));
            Response response = getAuthorizationTokenNotServiceUser()
                    .body(requestMessage)
                    .put(ACCESS_CRUD_PATCH_ID + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheDocumentDataOfTheGivenTypeIsUpdatedViaJsonPatchPartialViaPut(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что обновляются данные документа заданного типа со значением true с JSON Patch (частичное) через PUT", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static void checkThatTheDocumentDataOfTheGivenTypeIsUpdatedViaFalseJsonPatchPartialViaPut(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что обновляются данные документа заданного типа со значением false с JSON Patch (частичное) через PUT", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response updateDocumentDataOfTheGivenTypeRequestViaJsonPatchPartialPatch(String anyDocumentTypeCode, String id,
                                                                                       int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"REQUEST\" через JSON Patch (частичное) PATCH", () -> {
            String filePath = getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = getAuthorizationTokenNotServiceUser()
                    .body(requestBody)
                    .patch(ACCESS_CRUD_PATCH_ID_PATCH + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheGivenTypeRequestViaJsonPatchTruePartialPatch(String anyDocumentTypeCode, String id,
                                                                                           int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"REQUEST\" через JSON Patch со значением true PATCH", () -> {
            String filePath = getDocumentValue("ACCESS_CRUD_PATCH_ID_TRUE_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = getAuthorizationTokenNotServiceUser()
                    .body(requestBody)
                    .patch(ACCESS_CRUD_PATCH_ID_PATCH + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response updateDocumentOfSpecifiedTypeRequestFull(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа \"REQUEST\"(полное)", () -> {
            String filePath = getDocumentValue("ACCESS_CRUD_UPDATE_ID_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = getAuthorizationTokenNotServiceUser()
                    .body(requestBody)
                    .put(ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response updateDocumentOfSpecifiedTypeRequestFullCode(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа \"REQUEST\"(полное) с изменённым параметром code", () -> {
            String filePath = getDocumentValue("ACCESS_CRUD_UPDATE_ID_REQUEST_CODE");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = getAuthorizationTokenNotServiceUser()
                    .body(requestBody)
                    .put(ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchForDocumentIdentifiersOfTheGivenTypeRequestByJsonNodes(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Поиск идентификатора документов заданного типа \"REQUEST\" по узлам JSON", () -> {
            String filePath = getDocumentValue("ACCESS_CRUD_FIND_IDS_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = getAuthorizationTokenNotServiceUser()
                    .body(requestBody)
                    .post(ACCESS_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchForDocumentsOfTheGivenTypeRequestByJsonNodes(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Поиск документов заданного типа \"REQUEST\" по узлам JSON", () -> {
            String filePath = getDocumentValue("ACCESS_CRUD_FIND_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = getAuthorizationTokenNotServiceUser()
                    .body(requestBody)
                    .post(ACCESS_CRUD_FIND.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

}






