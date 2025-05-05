package api.steps.cdp.access;

import authorization.spec.AuthSpec;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import models.cdp.access.RolesList;
import models.cdp.access.RolesList.RolesListItem;
import models.cdp.access.UserProfile;
import models.cdp.access.UserProfile.UserProfileItem;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

import static authorization.spec.AuthSpec.getSpecWithUser;
import static data.endpoints.AccessEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static utils.SoftAssertUtils.softAssertions;


public class AccessSteps {

    private static final RequestSpecification specAuthUser = getSpecWithUser(27);

    private static RequestSpecification givenAuthUser() {
        return given(specAuthUser);
    }


    public static String getRequestBodyFromFile(String filePath) {
        File requestMessage = new File(filePath);
        try {
            return Files.readString(requestMessage.toPath());
        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения файла: " + filePath, e);
        }
    }

    public static Response sendRequest(String stepName, String method, String url, String requestBody, int httpStatusCode) {
        return step(stepName, () -> {
            Response response = givenAuthUser()
                    .header("Host", "smart.stage-dc-cloud2.passport.local")
                    .body(requestBody)
                    .request(method, url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static UserProfileItem[] getUserGrantAccessRight(String fio, int httpStatusCode) {
        return step("Получить список пользователей по части ФИО", () -> {
            Response response = givenAuthUser()
                    .header("Host", "smart.stage-dc-cloud2.passport.local")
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
            Response response = givenAuthUser()
                    .header("Host", "smart.stage-dc-cloud2.passport.local")
                    .get(ROLES_LIST.getUrl() + roleName)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RolesListItem[].class);
        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaJsonPatchPartialViaPutTrue(String anyDocumentTypeCode, String id,
                                                                                       int httpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Patch (частичное) через PUT", () -> {
            File requestMessage = new File(getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST_TRUE"));
            Response response = givenAuthUser()
                    .header("Host", "smart.stage-dc-cloud2.passport.local")
                    .body(requestMessage)
                    .put(ACCESS_CRUD_PATCH_ID + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaJsonPatchPartialViaPutFalse(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Patch (частичное) через PUT", () -> {
            File requestMessage = new File(getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST_FALSE"));
            Response response = givenAuthUser()
                    .header("Host", "smart.stage-dc-cloud2.passport.local")
                    .body(requestMessage)
                    .put(ACCESS_CRUD_PATCH_ID + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheGivenTypeRequestViaJsonPatchPartialPatch(String anyDocumentTypeCode, String id,
                                                                                           int httpStatusCode) {
        String filePath = getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST");
        String requestBody = getRequestBodyFromFile(filePath);
        String url = ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
        return sendRequest("Обновить данные документа заданного типа \"REQUEST\" через JSON Patch (частичное) PATCH",
                "PUT", url, requestBody, httpStatusCode);
    }

    public static Response updateDocumentOfSpecifiedTypeRequestFull(String anyDocumentTypeCode, String id, int httpStatusCode) {
        String filePath = getDocumentValue("ACCESS_CRUD_UPDATE_ID_REQUEST");
        String requestBody = getRequestBodyFromFile(filePath);
        String url = ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
        return sendRequest("Обновить документ заданного типа \"REQUEST\"(полное) с изменённым параметром code",
                "PUT", url, requestBody, httpStatusCode);
    }

    public static Response updateDocumentOfSpecifiedTypeRequestFullCode(String anyDocumentTypeCode, String id, int httpStatusCode) {
        String filePath = getDocumentValue("ACCESS_CRUD_UPDATE_ID_REQUEST_CODE");
        String requestBody = getRequestBodyFromFile(filePath);
        String url = ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
        return sendRequest("Обновить документ заданного типа \"REQUEST\"(полное) с изменённым параметром code",
                "PUT", url, requestBody, httpStatusCode);
    }

    public static Response searchForDocumentsOfTheGivenTypeRequestByJsonNodes(String anyDocumentTypeCode, int httpStatusCode) {
        String filePath = getDocumentValue("ACCESS_CRUD_FIND_REQUEST");
        String requestBody = getRequestBodyFromFile(filePath);
        String url = ACCESS_CRUD_FIND.getUrl() + anyDocumentTypeCode;
        return sendRequest("Поиск документов заданного типа \"REQUEST\" по узлам JSON",
                "POST", url, requestBody, httpStatusCode);
    }

    public static Response searchForDocumentIdentifiersOfTheGivenTypeRequestByJsonNodes(String anyDocumentTypeCode, int httpStatusCode) {
            String filePath = getDocumentValue("ACCESS_CRUD_FIND_IDS_REQUEST");
            String requestBody = getRequestBodyFromFile(filePath);
            String url = ACCESS_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode;
            return sendRequest("Поиск идентификатора документов заданного типа \"REQUEST\"",
                    "POST", url, requestBody, httpStatusCode);
    }

    public static Response updateDocumentDataOfTheGivenTypeRequestViaJsonPatchTruePartialPatch(String anyDocumentTypeCode, String id,
                                                                                               int httpStatusCode) {
        String filePath = getDocumentValue("ACCESS_CRUD_PATCH_ID_TRUE_REQUEST");
        String requestBody = getRequestBodyFromFile(filePath);
        String url = ACCESS_CRUD_PATCH_ID_PATCH + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
        return sendRequest("Обновить данные документа заданного типа \"REQUEST\" через JSON Patch со значением true PATCH",
                "PATCH", url, requestBody, httpStatusCode);
    }

    public static void checkEmptyArrayFromServer(UserProfileItem[] responseBody) {
        step("Проверить, что в ответе на запрос приходит пустой список", () -> {
            assertThat(responseBody).isEmpty();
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

    public static void checkThatTheDocumentDataOfTheGivenTypeIsUpdatedViaFalseJsonPatchPartialViaPut(String expectedResponse, Response response) {
        step("Проверить, что обновляются данные документа заданного типа со значением false с JSON Patch (частичное) через PUT", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static void checkThatTheDocumentDataOfTheGivenTypeIsUpdatedViaJsonPatchPartialViaPut(String expectedResponse, Response response) {
        step("Проверить, что обновляются данные документа заданного типа со значением true с JSON Patch (частичное) через PUT", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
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
}






