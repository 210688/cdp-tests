package api.steps.cdp.access;

import io.restassured.http.Method;
import io.restassured.response.Response;
import models.cdp.access.AccessFolderRequestRoot;
import models.cdp.access.RolesList.RolesListItem;
import models.cdp.access.UserProfile.UserProfileItem;
import models.cdp.dssign.DssignData;
import models.cdp.erknm.ErknmData;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static authorization.spec.AuthSpec.givenAuthUser;
import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.AccessEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static io.restassured.http.Method.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static utils.FileUtils.readStringFromFile;
import static utils.SoftAssertUtils.softAssertions;

public class AccessSteps {


    public static Response sendRequest(String stepName, Method method, String url, String requestBody, int httpStatusCode) {
        return step(stepName, () -> {
            Response response = givenServiceUser()
                    .body(requestBody)
                    .request(method, url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static ErknmData sendRequests(String stepName, Method method, String url, String requestBody, int httpStatusCode) {
        return step(stepName, () -> {
            Response response = givenServiceUser()
                    .body(requestBody)
                    .request(method, url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData sendRequestAuth(String stepName, Method method, String url, String requestBody, int httpStatusCode) {
        return step(stepName, () -> {
            Response response = givenAuthUser()
                    .body(requestBody)
                    .request(method, url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }


    public static UserProfileItem[] getUserGrantAccessRight(String fio, int httpStatusCode) {
        return step("Получить список пользователей по части ФИО", () -> {
            Response response = givenAuthUser()
                    .get(USER_LIST.getUrl() + fio)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(UserProfileItem[].class);
        });
    }

    public static UserProfileItem[] getListOfUsersToGrantAccessRightsWithNonExistentFullNames(String fio, int httpStatusCode) {
        return step("Получить список пользователей для предоставления прав доступа с несуществующем fio", () -> {
            Response response = givenServiceUser()
                    .get(USER_LIST.getUrl() + fio)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(UserProfileItem[].class);
        });
    }

    public static DssignData getListOfUsersToGrantAccessRightsToWithThePostMethod(String fio, int httpStatusCode) {
        return step("Получить список пользователей для предоставления прав доступа с несуществующем fio", () -> {
            Response response = givenServiceUser()
                    .post(USER_LIST.getUrl() + fio)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(DssignData.class);
        });
    }

    public static Response getListOfUsersToGrantAccessRightsWithAnEmptyFields(int httpStatusCode) {
        return step("Получить список пользователей для предоставления прав доступа с пустым полем", () -> {
            Response response = givenServiceUser()
                    .get(USER_LIST.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkHtml404Response(String expectedHtml, Response response) {
        step("Проверить, что ответ содержит HTTP 404 и ожидаемый HTML-шаблон", () -> {
            assertThat(response.getStatusCode())
                    .as("Ожидается HTTP 404")
                    .isEqualTo(404);
            String actualHtml = response.getBody().asString();
            assertThat(actualHtml)
                    .as("Ожидаемый HTML-ответ не совпадает")
                    .isEqualToIgnoringWhitespace(expectedHtml);
        });
    }

    public static RolesListItem[] getListsOfRoles(String roleName, int httpStatusCode) {
        return step("Получить списки ролей для предоставления прав доступа", () -> {
            Response response = givenAuthUser()
                    .get(ROLES_LIST.getUrl() + roleName)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RolesListItem[].class);
        });
    }

    public static RolesListItem[] getListsOfRolesToGrantAccessRightsToNonExistentRole(String roleName, int httpStatusCode) {
        return step("Получить списки ролей для предоставления прав доступа с несуществующей ролью", () -> {
            Response response = givenServiceUser()
                    .get(ROLES_LIST.getUrl() + roleName)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RolesListItem[].class);
        });
    }

    public static DssignData getListsOfRolesToGrantAccessRightsWithThePutMethod(String roleName, int httpStatusCode) {
        return step("Получить списки ролей для предоставления прав доступа с методом put", () -> {
            Response response = givenServiceUser()
                    .put(ROLES_LIST.getUrl() + roleName)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(DssignData.class);
        });
    }

    public static Response getListsOfRolesToGrantAccessRightsWithAnEmptyField(int httpStatusCode) {
        return step("Получить списки ролей для предоставления прав доступа с пустым полем", () -> {
            Response response = givenServiceUser()
                    .get(ROLES_LIST.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaJsonPatchPartialViaPutTrue(String anyDocumentTypeCode, String id,
                                                                                       int httpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Patch (частичное) через PUT", () -> {

            String filePath = getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST_TRUE");
            String requestMessage = readStringFromFile(filePath);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaJsonPatchPartialViaPutFalse(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Patch (частичное) через PUT", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST_FALSE"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheGivenTypeRequestViaJsonPatchPartialPatch(String anyDocumentTypeCode, String id,
                                                                                           int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST"));
        String url = ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
        return sendRequest("Обновить данные документа заданного типа \"REQUEST\" через JSON Patch (частичное) PATCH",
                PATCH, url, filePath, httpStatusCode);
    }

    public static Response updateDocumentOfSpecifiedTypeRequestFull(String anyDocumentTypeCode, String id, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_REQUEST"));
        String url = ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=false&skipUnchanged=false";
        return sendRequest("Обновить документ заданного типа \"REQUEST\"(полное) с изменённым параметром code",
                PUT, url, filePath, httpStatusCode);
    }

    public static Response updateDocumentOfSpecifiedTypeRequestFullCode(String anyDocumentTypeCode, String id, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_REQUEST_CODE"));
        String url = ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=false&skipUnchanged=false";
        return sendRequest("Обновить документ заданного типа \"REQUEST\"(полное) с изменённым параметром code",
                PUT, url, filePath, httpStatusCode);
    }

    public static Response searchForDocumentsOfTheGivenTypeRequestByJsonNodes(String anyDocumentTypeCode, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_REQUEST"));
        String url = ACCESS_CRUD_FIND.getUrl() + anyDocumentTypeCode;
        return sendRequest("Получить роиск документов заданного типа \"REQUEST\" по узлам JSON",
                POST, url, filePath, httpStatusCode);
    }

    public static Response searchForDocumentIdentifiersOfTheGivenTypeRequestByJsonNodes(String anyDocumentTypeCode, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_IDS_REQUEST"));
        String url = ACCESS_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode;
        return sendRequest("Поиск идентификатора документов заданного типа \"REQUEST\"",
                POST, url, filePath, httpStatusCode);
    }

    public static Response updateDocumentDataOfTheGivenTypeRequestViaJsonPatchTruePartialPatch(String anyDocumentTypeCode, String id,
                                                                                               int httpStatusCode) throws IOException {
        String filePath = getDocumentValue("ACCESS_CRUD_PATCH_ID_TRUE_REQUEST");
        String requestBody = readStringFromFile(filePath);
        String url = ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=false&skipUnchanged=false";
        return sendRequest("Обновить данные документа заданного типа \"REQUEST\" через JSON Patch со значением true PATCH",
                PATCH, url, requestBody, httpStatusCode);
    }

    public static void checkEmptyArrayFromServer(UserProfileItem[] responseBody) {
        step("Проверить, что в ответе на запрос приходит пустой список", () -> assertThat(responseBody).isEmpty());
    }

    public static void checkThatTheResponseContainsAnEmptyArray(RolesListItem[] responseBody) {
        step("Проверить, что в ответе на запрос приходит пустой список", () -> assertThat(responseBody).isEmpty());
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

    public static Response getDescriptionAllTypesOfDocumentsAccess(int httpStatusCode) {
        return step("Получить описание типов документов \"REQUEST\", \"MAIL\" по сервису \"ACCESS\"", () -> {
            Response response = givenServiceUser()
                    .get(ACCESS_DOCUMENT_TYPES_ALL.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDescriptionOfDocumentTypeAccess(int httpStatusCode) {
        return step("Получить описание типа документа \"REQUEST\" по сервису \"ACCESS\"", () -> {
            Response response = givenServiceUser()
                    .get(ACCESS_DOCUMENT_TYPES_REQUEST.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getListsOfUsersToGrantAccessRightsTo(String fio, int httpStatusCode) {
        return step("Получить списки пользователей для предоставления прав доступа", () -> {
            Response response = givenServiceUser()
                    .get(ACCESS_REQUEST_AVAILABLE_FOR_TS_USER_LIST.getUrl() + fio)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAccess(String anyDocumentTypeCode,
                                                                                     String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа в access", () -> {
            String url = String.format("%s%s/%s/%s/", ACCESS_LOG_DOC_ID.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDocumentsOfTheSpecifiedTypeRequestByArrayOfIdentifiers(String anyDocumentTypeCode, int
            httpStatusCode) {
        return step("Получить документы заданного типа \"REQUEST\" по массиву идентификаторов", () -> {
            String url = String.format("%s%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ACCESS_CRUD_FETCH_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDocumentOfTheSpecifiedTypeRequestByIdentifier(String anyDocumentTypeCode, String id, int
            httpStatusCode) {
        return step("Получить документ заданного типа \"REQUEST\" по идентификатору", () -> {
            String url = String.format("%s%s/%s/", ACCESS_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getTheNumberOfDocumentsOfTheSpecifiedTypeRequest(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов заданного типа \"REQUEST\"", () -> {
            String url = String.format("%s%s/", ACCESS_CRUD_COUNT.getUrl(), anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeReceiveTheNumberOfDocumentsOfTheSpecifiedTypeRequest(Response response) {
        step("Проверить, что получаем общее количество количество документов заданного типа \"REQUEST\" на текущий день", () -> {
            assertThat(response)
                    .as("В ответе должно приходить числовое значение")
                    .isNotNull();
        });
    }

    public static Response getFullLogEntryInformationForDocumentVirtualEntityInAccess(String logId, int httpStatusCode) {
        return step("Получить полную информацию записи лога документа виртуальной сущности в access", () -> {
            String url = String.format("%s%s/", ACCESS_LOG_ROW.getUrl(), logId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getPageByPageDocumentsOfTheSpecifiedTypeRequest(String anyDocumentTypeCode, String pageNum,
                                                                           String pageSize, int httpStatusCode) {
        return step("Получить постраничные документы заданного типа \"REQUEST\"", () -> {
            String url = String.format("%s%s/%s/%s/%s/%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum", pageNum, "/pageSize", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response grantAccessRightsUponRequest(String requestId, int httpStatusCode) {
        return step("Предоставить права доступа по заявке", () -> {
            String url = String.format("%s%s/", ACCESS_REQUEST_ASSIGN_AUTHORITY.getUrl(), requestId);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response verifyThatWeAreReceivingAccessRightsForTheRequest(String requestId, int httpStatusCode) {
        return step("Проверить, что получаем права доступа по заявке", () -> {
            String url = String.format("%s%s/", ACCESS_REQUEST_ASSIGN_AUTHORITY.getUrl(), requestId);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static AccessFolderRequestRoot createDocumentOfTheSpecifiedTypeRequest(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать документ заданного типа \"REQUEST\"", () -> {
            String url = String.format("%s/%s?flagReindex=true", ACCESS_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AccessFolderRequestRoot.class);
        });
    }

    public static void checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedCode(AccessFolderRequestRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendCode) {
        step("Проверить, что создаётся code документа заданного типа" + expectedSubscriptionTypeCodeSendCode, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getRequest().getStatus().getCode();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeCodeSendCode, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeCodeSendCode);
        });
    }

    public static void checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedName(AccessFolderRequestRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendName) {
        step("Проверить, что создаётся name документа заданного типа" + expectedSubscriptionTypeCodeSendName, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getRequest().getStatus().getName();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeCodeSendName, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeCodeSendName);
        });
    }

    public static void verifyThatDocumentOfTheSpecifiedTypeRequestIsBeingCreated(AccessFolderRequestRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendCode, String expectedSubscriptionTypeCodeSendName) {
        step("Проверить, что создаётся документ заданного типа \"REQUEST\"", () -> {
            checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedCode(actualDocumentSend, expectedSubscriptionTypeCodeSendCode);
            checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedName(actualDocumentSend, expectedSubscriptionTypeCodeSendName);
        });
    }

    public static AccessFolderRequestRoot deleteDocumentOfTheSpecifiedTypeRequest(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"REQUEST\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", ACCESS_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AccessFolderRequestRoot.class);
        });
    }

    public static AccessFolderRequestRoot deleteDocumentOfTheSpecifiedTypeRequestTheFlagEmpty(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"REQUEST\" c флагом \"--\"", () -> {
            String url = String.format("%s/%s/%s", ACCESS_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AccessFolderRequestRoot.class);
        });
    }

    public static AccessFolderRequestRoot deleteDocumentOfTheSpecifiedTypeRequestWithTheFlagFalse(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"REQUEST\" c флагом \"false\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=false", ACCESS_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AccessFolderRequestRoot.class);
        });
    }

    public static void verifyThatDocumentOfTheSpecifiedTypeRequestIsBeingDelete(AccessFolderRequestRoot actualDocumentSend, String
            expectedSubscriptionTypeCodeSendCode, String expectedSubscriptionTypeCodeSendName) {
        step("Проверить, что удаляется документ заданного типа \"REQUEST\"", () -> {
            checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedCode(actualDocumentSend, expectedSubscriptionTypeCodeSendCode);
            checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedName(actualDocumentSend, expectedSubscriptionTypeCodeSendName);
        });
    }

    public static ErknmData deleteAgainDocumentOfTheSpecifiedTypeRequest(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить повторно документ заданного типа \"REQUEST\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", ACCESS_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData deleteAgainDocumentOfTheSpecifiedTypeRequestTheFlagEmptyAgain(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить повторно документ заданного типа \"REQUEST\" c флагом \"--\"", () -> {
            String url = String.format("%s/%s/%s", ACCESS_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData deleteDocumentOfTheSpecifiedTypeRequestWithTheFlagFalseAgain(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить повторно документ заданного типа \"REQUEST\" c флагом \"false\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=false", ACCESS_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeRequest(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что документ действительно удалился для заданного типа \"REQUEST\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }


    public static ErknmData updateDocumentOfGivenTypeViaPutRequestWithOneEmptyFieldAnyDocumentTypeCode(String anyDocumentTypeCode, String id,
                                                                                                       int httpStatusCode) {
        return step("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String filePath = getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST_TRUE");
            String requestMessage = readStringFromFile(filePath);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static Response updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithTheFalseFlags(String anyDocumentTypeCode, String id,
                                                                                               int httpStatusCode) {
        return step("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" c флагом \"false\"", () -> {
            String filePath = getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST_TRUE");
            String requestMessage = readStringFromFile(filePath);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatDocumentOfTheSpecifiedTypeIsUpdatedViaPutRequestWithOneEmptyFieldAnyDocumentTypeCode(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaJsonPatchPartialViaPutFalses(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Patch (частичное) через PUT", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST_FALSE"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=false&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithTheEmptyFlags(String anyDocumentTypeCode, String id,
                                                                                               int httpStatusCode) {
        return step("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" c флагом \"--\"", () -> {

            String filePath = getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST_TRUE");
            String requestMessage = readStringFromFile(filePath);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfAGivenTypeViaJsonPatchPartialViaPutEmptes(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа через JSON Patch (частичное) через PUT", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST_FALSE"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static ErknmData updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithTwoDocumentTypes(String anyDocumentTypeCode, String id,
                                                                                                   String access_crud_patch_id, int httpStatusCode) {
        return step("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с двумя типами документа", () -> {

            String filePath = getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST_TRUE");
            String requestMessage = readStringFromFile(filePath);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "," + anyDocumentTypeCode + "/" + id + "?skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData deleteDocumentOfTheSpecifiedTypeRequestWithTwoDocumentTypes(String anyDocumentTypeCode, String request, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"REQUEST\" с двумя типами документа", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", ACCESS_CRUD_DELETE.getUrl(), anyDocumentTypeCode + "," + anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatDocumentOfGivenTypeIsUpdatedViaJsonPatchViaPutRequestWithOneEmptyFieldAnyDocumentTypeCode(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithOneEmptyIdField(String anyDocumentTypeCode, String id,
                                                                                                  int httpStatusCode) {
        return step("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с одним пустым полем \"id\"", () -> {
            String filePath = getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST_TRUE");
            String requestMessage = readStringFromFile(filePath);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatDocumentOfTheSpecifiedTypeIsUpdatedViaPutRequestWithOneEmptyIdField(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с одним пустым полем \"id\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatTheDocumentDataOfTheGivenTypeIsUpdatedViaJsonPatchViaPutRequestWithTwoDocumentTypes(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с двумя типами документа" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }


    public static ErknmData updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithOneEmptyFieldJsonPatch(String anyDocumentTypeCode, String id,
                                                                                                         int httpStatusCode) {
        return step("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с одним пустым полем \"jsonPatch\"", () -> {
            String requestBody = "{}";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData createDocumentOfTheSpecifiedTypeRequestWithSpecialCharacter(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать документ заданного типа \"REQUEST\" с спецсимволом", () -> {
            String url = String.format("%s/%s?flagReindex=true", ACCESS_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }


    public static void checkThatDocumentOfGivenTypeIsUpdatedViaJsonPatchViaPutRequestWithOneEmptyFieldAnyJsonPatch(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с одним пустым полем \"jsonPatch\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatDocumentOfTheSpecifiedTypeRequestWithTwoDocumentTypesIsDeleted(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляется документ заданного типа \"REQUEST\" с двумя типами документа" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }


    public static ErknmData updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithAllFieldsEmpty(String anyDocumentTypeCode, String id,
                                                                                                 int httpStatusCode) {
        return step("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" со всеми пустыми полями", () -> {

            String filePath = getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST_TRUE");
            String requestMessage = readStringFromFile(filePath);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatTheDocumentDataOfTheGivenTypeIsUpdatedViaJsonPatchViaPutRequestWithAllFieldsEmpty(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" со всеми пустыми полями" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithOneEmptyFieldSpecialCharacter(String anyDocumentTypeCode, String id,
                                                                                                                int httpStatusCode) {
        return step("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с спецсимволом", () -> {

            String filePath = getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST_TRUE");
            String requestMessage = readStringFromFile(filePath);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData createDocumentOfTheSpecifiedTypeRequestWithTwoDocumentTypes(String anyDocumentTypeCode, String request, int httpStatusCode) {
        return step("Создать документ заданного типа \"REQUEST\" с двумя типами документа", () -> {
            String url = String.format("%s/%s?flagReindex=true", ACCESS_CRUD_CREATE.getUrl(), anyDocumentTypeCode + "," + anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }


    public static void checkThatDocumentOfGivenTypeIsUpdatedViaJsonPatchViaPutRequestWithOneEmptyFieldAnySpecialCharacter(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с спецсимволом" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static AccessFolderRequestRoot createDocumentOfTheSpecifiedTypeRequestWithTheFlagFalse(String
                                                                                                          anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать документ заданного типа \"REQUEST\" c флагом \"false\"", () -> {
            String url = String.format("%s/%s?flagReindex=false", ACCESS_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AccessFolderRequestRoot.class);
        });
    }

    public static void checkThatDocumentOfTheSpecifiedTypeRequestIsCreatedWithTwoDocumentTypes(ErknmData
                                                                                                       errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что создаётся документ документ заданного типа \"REQUEST\" с двумя типами документа" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeViaJsonPatchViaPutRequestOnAnUnsupportedDocument(String
                                                                                                              anyDocumentTypeCode, String id,
                                                                                                      int httpStatusCode) {
        return step("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" на неподдерживаемый документ", () -> {
            String filePath = getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST_TRUE");
            String requestMessage = readStringFromFile(filePath);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData deleteDocumentOfTheSpecifiedTypeRequestWithAllEmptyFields(String
                                                                                              anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"REQUEST\" со всеми пустыми полями", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", ACCESS_CRUD_DELETE.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatDocumentOfGivenTypeIsUpdatedViaJsonPatchViaPutRequestWithOnAnUnsupportedDocument
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" на неподдерживаемый документ" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData createDocumentOfTheSpecifiedTypeRequestWithOneEmptyFieldJson(String
                                                                                                 anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать документ заданного типа \"REQUEST\" с одним пустым полем \"json\"", () -> {
            String url = String.format("%s/%s?flagReindex=true", ACCESS_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            String requestBody = "{}";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatDocumentOfTheSpecifiedRequestTypeIsDeletedWithAllEmptyFields(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляется документ заданного типа \"REQUEST\" со всеми пустыми полями" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatDocumentOfTheSpecifiedRequestTypeIsCreatedWithOneEmptyJsonField(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что создаётся документ заданного типа \"REQUEST\" с одним пустым полем \"json\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithTheGetMethod
            (String anyDocumentTypeCode, String id,
             int httpStatusCode) {
        return step("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с методом GET", () -> {
            String filePath = getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST_TRUE");
            String requestMessage = readStringFromFile(filePath);
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .get(ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData deleteDocumentOfTheSpecifiedTypeRequestWithOneEmptyFieldAnyDocumentTypeCode
            (String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", ACCESS_CRUD_DELETE.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }


    public static void checkThatDocumentOfGivenTypeIsUpdatedViaJsonPatchViaPutRequestWithTheGetMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с методом GET" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData createDocumentOfTheSpecifiedTypeRequestWithAllFieldsEmpty
            (String anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать документ заданного типа \"REQUEST\" со всеми пустыми полями", () -> {
            String url = String.format("%s/%s?flagReindex=true", ACCESS_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            String requestBody = "{}";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }


    public static void verifyThatDocumentOfTheSpecifiedRequestTypeWithOneEmptyAnyDocumentTypeCodeFieldIsDeleted
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляется документ заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }


    public static void verifyThatDocumentOfTheSpecifiedRequestTypeIsCreatedWithAllFieldsEmpty
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что создаётся документ заданного типа \"REQUEST\" со всеми пустыми полями" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithMissingPermissions
            (String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с недостающими правами", () -> {
            String filePath = getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST_TRUE");
            String requestMessage = readStringFromFile(filePath);
            Response response = givenAuthUser()
                    .body(requestMessage)
                    .put(ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData deleteDocumentOfTheSpecifiedTypeRequestWithOneEmptyIdField
            (String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"REQUEST\" с одним пустым полем \"id\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", ACCESS_CRUD_DELETE.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }


    public static ErknmData createDocumentOfTheSpecifiedTypeRequestWithOneEmptyFieldAnyDocumentTypeCode
            (String anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать документ заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String url = String.format("%s/%s?flagReindex=true", ACCESS_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatDocumentOfTheSpecifiedTypeRequestWithOneEmptyIdFieldIsDeleted
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляется документ заданного типа \"REQUEST\" с одним пустым полем \"id\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }


    public static ErknmData deleteDocumentOfTheSpecifiedTypeRequestWithSpecialCharacter
            (String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"REQUEST\" с спецсимволом", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", ACCESS_CRUD_DELETE.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatTheDocumentBeingDeletedIsOfTheSpecifiedRequestTypeWithSpecialCharacter
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляется документ заданного типа \"REQUEST\" с спецсимволом" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }


    public static void checkThatDocumentOfTheSpecifiedTypeRequestWithSpecialCharacterIsBeingCreated
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что создаётся документ заданного типа \"REQUEST\" с спецсимволом" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData deleteDocumentOfTheSpecifiedTypeRequestWithMissingPermissions
            (String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"REQUEST\" с недостающими правами", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", ACCESS_CRUD_DELETE.getUrl(), anyDocumentTypeCode, id);
            Response response = givenAuthUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }


    public static ErknmData createDocumentOfTheSpecifiedRequestTypeWithTheMissingRights
            (String anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать документ заданного типа \"REQUEST\" с недостающими правами", () -> {
            String url = String.format("%s/%s?flagReindex=true", ACCESS_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_REQUEST"));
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


    public static void verifyThatDocumentOfTheSpecifiedRequestTypeWithMissingRightsIsBeingDeleted
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляется документ заданного типа \"REQUEST\" с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData deleteDocumentOfTheSpecifiedTypeRequestForAnUnsupportedDocument
            (String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа «ЗАПРОС» на неподдерживаемый документ", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", ACCESS_CRUD_DELETE.getUrl(), anyDocumentTypeCode, id);
            Response response = givenAuthUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatDocumentOfTheSpecifiedTypeRequestIsBeingDeletedForAnUnsupportedDocument
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляется документ заданного типа \"REQUEST\" на неподдерживаемый документ" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }


    public static ErknmData deleteDocumentOfTheSpecifiedTypeRequestWithTheGetMethod
            (String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"REQUEST\" с методом GET", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", ACCESS_CRUD_DELETE.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static AccessFolderRequestRoot createDocumentOfTheSpecifiedTypeRequestWithTheFlagEmpty
            (String anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать документ заданного типа \"REQUEST\" c флагом \"--\"", () -> {
            String url = String.format("%s/%s", ACCESS_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(AccessFolderRequestRoot.class);
        });
    }

    public static void verifyThatDocumentOfTheSpecifiedRequesTypeIsBeingCreatedWithTheMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что создаётся документ заданного типа \"REQUEST\" с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatDocumentOfTheSpecifiedTypeRequestIsCreatedWithOneEmptyFieldAnyDocumentTypeCode
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что создаётся документ заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }


    public static ErknmData createDocumentOfTheSpecifiedTypeRequestForAnUnsupportedDocument
            (String anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать документ заданного типа \"REQUEST\" на неподдерживаемый документ", () -> {
            String url = String.format("%s/%s?flagReindex=true", ACCESS_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_REQUEST"));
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

    public static void checkThatDocumentOfTheSpecifiedTypeRequestIsBeingCreatedForAnUnsupportedDocument
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что создаётся документ заданного типа \"REQUEST\" на неподдерживаемый документ" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData createDocumentOfTheSpecifiedTypeRequestWithTheGetMethod
            (String anyDocumentTypeCode, int httpStatusCode) {
        return step("Создать документ заданного типа \"REQUEST\" с методом GET", () -> {
            String url = String.format("%s/%s?flagReindex=true", ACCESS_CRUD_CREATE.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatDocumentOfTheSpecifiedRequestTypeWithTheGetMethodIsDeleted
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что удаляется документ заданного типа \"REQUEST\" с методом GET" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatDocumentOfTheSpecifiedRequestTypeIsCreatedWithTheGetMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что создаётся документ заданного типа \"REQUEST\" с методом GET" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeViaPatchRequestWithTwoDocumentTypes(String anyDocumentTypeCode, String request, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа через PATCH \"REQUEST\" с двумя типами документа", () -> {
            String url = ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "," + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(filePath)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatDocumentOfGivenTypeIsUpdatedViaPatchRequestWithTwoDocumentTypes(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа через PATCH \"REQUEST\" с двумя типами документа" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeViaPatchRequestWithAllFieldsEmpty(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа через PATCH \"REQUEST\" со всеми пустыми полями", () -> {
            String url = ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(filePath)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatTheDocumentOfTheSpecifiedTypeIsUpdatedViaPatchRequestWithAllFieldsEmpty(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа через PATCH \"REQUEST\" со всеми пустыми полями" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeViaPatchRequestWithOneEmptyFieldAnyDocumentTypeCode(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа через PATCH \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String url = ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(filePath)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatTheDocumentOfTheSpecifiedTypeIsUpdatedViaPatchRequestWithOneEmptyFieldAnyDocumentTypeCode(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа через PATCH \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeViaPatchRequestWithOneEmptyFieldId(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа через PATCH \"REQUEST\" с одним пустым полем \"id\"", () -> {
            String url = ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(filePath)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatTheDocumentOfTheSpecifiedTypeIsUpdatedViaPatchRequestWithOneEmptyFieldId(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа через PATCH \"REQUEST\" с одним пустым полем \"id\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeViaPatchRequestWithOneEmptyFieldJsonPatch(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа через PATCH \"REQUEST\" с одним пустым полем \"jsonPatch\"", () -> {
            String url = ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String requestBody = "{}";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatTheDocumentOfTheSpecifiedTypeIsUpdatedViaPatchRequestWithOneEmptyFieldJsonPatch(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа через PATCH \"REQUEST\" с одним пустым полем \"jsonPatch\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeUsingPatchRequestWithSpecialCharacter(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа через PATCH \"REQUEST\" с спецсимволом", () -> {
            String url = ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(filePath)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatTheDocumentOfTheSpecifiedTypeIsUpdatedViaPatchRequestWithSpecialCharacter(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа через PATCH \"REQUEST\" с спецсимволом" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeViaPatchRequestToAnUnsupportedDocument(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа через PATCH \"REQUEST\" на неподдерживаемый документ", () -> {
            String url = ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(filePath)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatTheDocumentOfTheSpecifiedTypeIsUpdatedViaPatchRequestOnAnUnsupportedDocument(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа через PATCH \"REQUEST\" на неподдерживаемый документ" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeViaPatchRequestWithTheGetMethod(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа через PATCH \"REQUEST\" с методом GET", () -> {
            String url = ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(filePath)
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatTheDocumentOfTheSpecifiedTypeIsUpdatedViaPatchRequestWithTheGetMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа через PATCH \"REQUEST\" с методом GET" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeViaPatchRequestWithMissingPermissions(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа через PATCH \"REQUEST\" с недостающими правами", () -> {
            String url = ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST"));
            Response response = givenAuthUser()
                    .body(filePath)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static Response updateDocumentOfGivenTypeViaPutRequestWithTheTrueFlag(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа (полное) через PUT \"REQUEST\" c флагом \"true\"", () -> {
            String url = ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(filePath)
                    .put(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentOfSpecifiedTypeRequestFullCodes(String anyDocumentTypeCode, String id, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_REQUEST_CODE"));
        String url = ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
        return sendRequest("Обновить документ заданного типа \"REQUEST\"(полное) с изменённым параметром code",
                PUT, url, filePath, httpStatusCode);
    }

    public static Response updateDocumentOfGivenTypeViaPutRequestWithTheEmptyFlag(String anyDocumentTypeCode, String id, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_REQUEST"));
        String url = ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?skipUnchanged=false";
        return sendRequest("Обновить документ заданного типа (полное) через PUT \"REQUEST\" c флагом \"--\"",
                PUT, url, filePath, httpStatusCode);
    }

    public static Response updateDocumentOfSpecifiedTypeRequestFullsCodes(String anyDocumentTypeCode, String id, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_REQUEST_CODE"));
        String url = ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?skipUnchanged=false";
        return sendRequest("Обновить документ заданного типа \"REQUEST\"(полное) с изменённым параметром code",
                PUT, url, filePath, httpStatusCode);
    }

    public static ErknmData updateDocumentOfGivenTypeViaPutRequestWithTwoDocumentTypes(String anyDocumentTypeCode, String id, String access_crud_patch_id_patch, int httpStatusCode) {
        return step("Обновить документ заданного типа (полное) через PUT \"REQUEST\" с двумя типами документа", () -> {
            String url = ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "," + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(filePath)
                    .put(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatDocumentOfGivenTypeIsUpdatedViaPutRequestWithTwoDocumentTypes(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" с двумя типами документа" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response updateDocumentOfGivenTypeViaJsonPatchViaPatchRequestWithTheFalseFlag(String anyDocumentTypeCode, String id,
                                                                                                int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST"));
        String url = ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=false&skipUnchanged=false";
        return sendRequest("Обновить документ заданного типа через JSON Patch (частичное) через PATCH \"REQUEST\" c флагом \"false\"",
                PATCH, url, filePath, httpStatusCode);
    }

    public static Response updateDocumentDataOfTheGivenTypeRequestViaJsonPatchTruePartialPatchs(String anyDocumentTypeCode, String id,
                                                                                                int httpStatusCode) throws IOException {
        String filePath = getDocumentValue("ACCESS_CRUD_PATCH_ID_TRUE_REQUEST");
        String requestBody = readStringFromFile(filePath);
        String url = ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=false&skipUnchanged=false";
        return sendRequest("Обновить данные документа заданного типа \"REQUEST\" через JSON Patch со значением true PATCH",
                PATCH, url, requestBody, httpStatusCode);
    }

    public static Response updateDocumentOfGivenTypeViaJsonPatchViaPatchRequestWithTheEmptyFlag(String anyDocumentTypeCode, String id,
                                                                                                int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_REQUEST"));
        String url = ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?skipUnchanged=false";
        return sendRequest("Обновить документ заданного типа через JSON Patch (частичное) через PATCH \"REQUEST\" c флагом \"false\"",
                PATCH, url, filePath, httpStatusCode);
    }

    public static Response updateDocumentDataOfTheGivenTypeRequestViaJsonPatchEmptyPartialPatchs(String anyDocumentTypeCode, String id,
                                                                                                 int httpStatusCode) throws IOException {
        String filePath = getDocumentValue("ACCESS_CRUD_PATCH_ID_TRUE_REQUEST");
        String requestBody = readStringFromFile(filePath);
        String url = ACCESS_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?skipUnchanged=false";
        return sendRequest("Обновить данные документа заданного типа \"REQUEST\" через JSON Patch со значением true PATCH",
                PATCH, url, requestBody, httpStatusCode);
    }


    public static ErknmData updateDocumentOfGivenTypeViaPutRequestWithAllFieldsEmpty(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа (полное) через PUT \"REQUEST\" со всеми пустыми полями", () -> {
            String url = ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String filePath = "{}";
            Response response = givenServiceUser()
                    .body(filePath)
                    .put(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatDocumentOfTheSpecifiedTypeIsUpdatedViaPutRequestWithAllFieldsEmpty(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" со всеми пустыми полями" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeFullViaPutRequestWithOneEmptyFieldAnyDocumentTypeCode(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа (полное) через PUT \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String url = ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(filePath)
                    .put(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatDocumentOfTheSpecifiedTypeFullIsUpdatedViaPutRequestWithOneEmptyFieldAnyDocumentTypeCode(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeFullViaPutRequestWithOneEmptyFieldId(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа (полное) через PUT \"REQUEST\" с одним пустым полем \"id\"", () -> {
            String url = ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(filePath)
                    .put(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatDocumentOfTheSpecifiedTypeFullIsUpdatedViaPutRequestWithOneEmptyFieldId(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" с одним пустым полем \"id\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatTheDocumentOfTheSpecifiedTypeIsUpdatedViaPatchRequestWithTheMissingRights(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа через PATCH \"REQUEST\" с методом GET" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }


    public static ErknmData updateDocumentOfGivenTypeFullViaPutRequestToAnUnsupportedDocument(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа (полное) через PUT \"REQUEST\" на неподдерживаемый документ", () -> {
            String url = ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(filePath)
                    .put(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeFullViaPutRequestWithOneEmptyFieldJson(String
                                                                                                    anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа (полное) через PUT \"REQUEST\" с одним пустым полем \"json\"", () -> {
            String url = ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String filePath = "{}";
            Response response = givenServiceUser()
                    .body(filePath)
                    .put(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatDocumentOfTheSpecifiedTypeFullIsUpdatedViaPutRequestWithOneEmptyFieldJson
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" с одним пустым полем \"json\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeViaPutRequestWithSpecialCharacter(String
                                                                                               anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа (полное) через PUT \"REQUEST\" с спецсимволом", () -> {
            String url = ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(filePath)
                    .put(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatDocumentOfTheSpecifiedTypeFullIsUpdatedViaPutRequestToAnUnsupportedDocument
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" на неподдерживаемый документ" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatDocumentOfGivenTypeFullIsUpdatedViaPutRequestWithSpecialCharacter
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" с одним пустым полем \"json\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeFullViaPutRequestWithTheGetMethod(String
                                                                                               anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа (полное) через PUT \"REQUEST\" с методом GET", () -> {
            String url = ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(filePath)
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData updateDocumentOfGivenTypeFullViaPutRequestWithMissingPermissions
            (String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа (полное) через PUT \"REQUEST\" с недостающими правами", () -> {
            String url = ACCESS_CRUD_UPDATE_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false";
            String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_REQUEST"));
            Response response = givenAuthUser()
                    .body(filePath)
                    .put(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatDocumentOfTheSpecifiedTypeFullIsUpdatedViaPutRequestWithTheGetMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" с методом GET" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getLogRecordsOfDocumentVirtualEntityOfSpecificRequestTypeWithTwoDocumentTypes
            (String anyDocumentTypeCode,
             String docId, String sort, String asc, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с двумя типами документа", () -> {
            String url = String.format("%s%s/%s,%s/%s", ACCESS_LOG_DOC_ID.getUrl(), docId, anyDocumentTypeCode, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfSpecificRequestTypeWithTwoDocumentTypes
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с двумя типами документа" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getLogRecordsOfDocumentVirtualEntityOfCertainTypeRequestWithAllFieldsEmpty
            (String anyDocumentTypeCode,
             String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" со всеми пустыми полями", () -> {
            String url = String.format("%s%s/%s/%s", ACCESS_LOG_DOC_ID.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfSpecificRequestWithAllFieldsEmpty
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" со всеми пустыми полями" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatDocumentOfGivenTypeFullIsUpdatedViaPutRequestWithMissingPermissions
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveNotificationOfTheResultsOfTheReviewOfTheApplicationForGrantingAccessRightsWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем уведомление о результатах рассмотрения заявки на предоставление прав доступа с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveNotificationAboutTheGrantingOfAccessRightsInAccordanceWithTheRequestWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем уведомление о предоставлении прав доступа в соответствии с заявкой с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveListsOfUsersToGrantAccessRightsWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем списки пользователей для предоставления прав доступа с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveListsOfRolesToGrantAccessRightsWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем списки ролей для предоставления прав доступа с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveDescriptionOfTheRequestDocumentTypeWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем описание типа документа \"REQUEST\" с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeAreReceivingAccessRightsForRequestWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем права доступа по заявке с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeAreReceivingSearchForTheIdentifierOfDocumentsOfTheSpecifiedTypeRequestWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем поиск идентификатора документов заданного типа \"REQUEST\" с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentIdentifierOfTheSpecifiedTypeRequestWithOneEmptyFieldQueryNode
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем поиск идентификатора документов заданного типа \"REQUEST\" с одним пустым полем \"queryNode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithMissingPermissions
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем поиск документов заданного типа \"REQUEST\" по узлам JSON с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithOneEmptyQueryNodeField
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем поиск документов заданного типа \"REQUEST\" по узлам JSON с одним пустым полем \"queryNode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceivePageByPageDocumentsOfTheSpecifiedRequestTypeWithTheMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveDocumentOfTheSpecifiedRequestTypeByIdentifierWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveDocumentsOfTheSpecifiedRequestTypeByTheArrayOfIdentifiersWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы  заданного типа \"REQUEST\" по массиву идентификаторов с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveCompleteLogEntryInformationForVirtualEntityDocumentWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем полную информацию записи лога документа виртуальной сущности с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatWeReceiveTheNumberOfDocumentsOfTheSpecifiedRequestTypeWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем количество документов заданного типа \"REQUEST\" с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentVirtualEntityWithTheSameIdentifierWithMissingPermissions
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности с тем же индетификатором с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfSpecificRequestTypeWithMissingPermissions
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getLogEntriesOfDocumentVirtualEntityOfSpecificTypeRequestWithSpecialCharacter(String anyDocumentTypeCode,
                                                                                                          String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с спецсимволом", () -> {
            String url = String.format("%s%s/%s/%s/", ACCESS_LOG_DOC_ID.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getLogEntriesOfDocumentVirtualEntityOfSpecificTypeRequestWithOneEmptyFieldAnyDocumentTypeCode(String anyDocumentTypeCode,
                                                                                                                          String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String url = String.format("%s%s/%s/%s/", ACCESS_LOG_DOC_ID.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveLogEntriesOfDocumentVirtualEntityOfCertainTypeRequestWithSpecialCharacter
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с спецсимволом" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfSpecificRequestTypeWithOneEmptyAnyDocumentTypeCodeField(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getLogEntriesOfDocumentVirtualEntityOfSpecificRequestTypeWithMissingPermissions(String anyDocumentTypeCode,
                                                                                                            String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с недостающими правами", () -> {
            String url = String.format("%s%s/%s/%s/", ACCESS_LOG_DOC_ID.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getLogEntriesOfDocumentVirtualEntityOfSpecificRequestTypeForAnUnsupportedDocument(String anyDocumentTypeCode,
                                                                                                              String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с недостающими правами", () -> {
            String url = String.format("%s%s/%s/%s/", ACCESS_LOG_DOC_ID.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveLogEntriesOfDocumentVirtualEntityOfCertainTypeRequestTypeForAnUnsupportedDocument
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" на неподдерживаемый документ" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getLogRecordsOfDocumentVirtualEntityOfSpecificRequestTypeWithThePostMethod(String anyDocumentTypeCode,
                                                                                                       String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с методом POST", () -> {
            String url = String.format("%s%s/%s/%s/", ACCESS_LOG_DOC_ID.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveLogEntriesOfDocumentVirtualEntityOfCertainTypeRequestTypeWithThePostMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с методом POST" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response getLogEntriesOfDocumentVirtualEntityOfSpecificTypeRequestWithSortDirectionDesc(String anyDocumentTypeCode,
                                                                                                          String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с направлением сортировки \"DESC\"", () -> {
            String url = String.format("%s%s/%s/%s/", ACCESS_LOG_DOC_ID.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getLogEntriesOfDocumentVirtualEntityOfSpecificTypeRequestWithOneEmptyFieldDocId(String anyDocumentTypeCode,
                                                                                                           String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с одним пустым полем \"docId\"", () -> {
            String url = String.format("%s%s/%s/", ACCESS_LOG_DOC_ID.getUrl(), anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static void verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfSpecificRequestTypeWithOneEmptyDocIdField(Response response) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с одним пустым полем \"docId\"", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }

    public static ErknmData getLogEntriesOfDocumentVirtualEntityOfSpecificTypeRequestWithOneEmptyFieldSort(String anyDocumentTypeCode,
                                                                                                           String docId, String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с одним пустым полем \"sort\"", () -> {
            String url = String.format("%s%s/%s/%s/", ACCESS_LOG_DOC_ID.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfSpecificRequestTypeWithOneEmptySortField(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с одним пустым полем \"sort\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response getDocumentVirtualEntityLogEntriesWithTheSameIdentifierWithSortDirectionDesc(String docId,
                                                                                                        String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности с тем же индетификатором  с направлением сортировки \"DESC\"", () -> {
            String url = String.format("%s%s/%s/%s/", ACCESS_LOG_DOC_ID.getUrl(), docId, "allTypes", sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDocumentVirtualEntityLogEntriesWithTheSameIdentifierWithSortDirectionAsc(String docId,
                                                                                                       String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности с тем же индетификатором  с направлением сортировки \"ASC\"", () -> {
            String url = String.format("%s%s/%s/%s/", ACCESS_LOG_DOC_ID.getUrl(), docId, "allTypes", sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static ErknmData getLogEntriesOfDocumentVirtualEntityWithTheSameIdentifierWithAllFieldsEmpty(String docId,
                                                                                                        String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности с тем же индетификатором со всеми пустыми полями", () -> {
            String url = String.format("%s%s/%s/%s/", ACCESS_LOG_DOC_ID.getUrl(), docId, "allTypes", sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveLogEntriesForDocumentVirtualEntityWithTheSameIdentifierAndAllFieldsEmpty(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности с тем же индетификатором со всеми пустыми полями" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response getLogEntriesOfDocumentVirtualEntityWithTheSameIdentifierWithOneEmptyDocIdField(String docId,
                                                                                                           String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности с тем же индетификатором с одним пустым полем \"docId\"", () -> {
            String url = String.format("%s%s/%s/", ACCESS_LOG_DOC_ID.getUrl(), "allTypes", sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeReceiveLogEntriesForDocumentVirtualEntityWithTheSameIdentifierWithOneEmptyDocIdField(Response response) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности с тем же индетификатором с одним пустым полем \"docId\"", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }

    public static ErknmData getDocumentVirtualEntityLogEntriesWithTheSameIdentifierWithOneEmptySortField(String docId,
                                                                                                         String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности с тем же индетификатором с одним пустым полем \"sort\"", () -> {
            String url = String.format("%s%s/%s/%s/", ACCESS_LOG_DOC_ID.getUrl(), docId, "allTypes", sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveDocumentVirtualEntityLogEntriesWithTheSameIdentifierWithOneEmptySortField(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности с тем же индетификатором с одним пустым полем \"sort\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response getLogEntriesOfDocumentVirtualEntityWithTheSameDocidIdentifierFromSpecialCharacters(String docId,
                                                                                                               String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности с тем же индетификатором по docid из спецсимволов", () -> {
            String url = String.format("%s%s/%s/%s/", ACCESS_LOG_DOC_ID.getUrl(), docId, "allTypes", sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheResponseContainsAnEmptyArray(Response response) {
        step("Проверить, что в ответе на запрос приходит пустой список", () -> {
            // Парсим тело ответа как List<Object> (поскольку ответ — [ ])
            List<?> responseBody = response.as(List.class);
            // Проверяем, что ответ не null и пустой
            assertThat(responseBody)
                    .isNotNull()
                    .isEmpty();
        });
    }

    public static ErknmData getLogEntriesOfDocumentVirtualEntityWithTheSameIdentifierWithMissingPermissions(String docId,
                                                                                                            String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности с тем же индетификатором с недостающими правами", () -> {
            String url = String.format("%s%s/%s/%s/", ACCESS_LOG_DOC_ID.getUrl(), docId, "allTypes", sort);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getLogEntriesOfDocumentVirtualEntityWithTheSameIdentifierUsingThePostMethod(String docId,
                                                                                                        String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности с тем же индетификатором с методом POST", () -> {
            String url = String.format("%s%s/%s/%s/", ACCESS_LOG_DOC_ID.getUrl(), docId, "allTypes", sort);
            Response response = givenAuthUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveLogEntriesOfTheDocumentVirtualEntityWithTheSameIdentifierWithThePostMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем записи лога документа/виртуальной сущности с тем же индетификатором с методом POST" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getTheNumberOfDocumentsOfTheGivenTypeRequestWithTwoDocumentTypes(String anyDocumentTypeCode, String request, int httpStatusCode) {
        return step("Получить количество документов заданного типа \"REQUEST\"", () -> {
            String url = String.format("%s%s/", ACCESS_CRUD_COUNT.getUrl(), anyDocumentTypeCode + "," + anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getTheFullLogEntryInformationOfVirtualEntityDocumentWithOneEmptyLogIdField(String logId, int httpStatusCode) {
        return step("Получить полную информацию записи лога документа виртуальной сущности с одним пустым полем \"logId\"", () -> {
            String url = String.format("%s%s/", ACCESS_LOG_ROW.getUrl(), logId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeGetTheNumberOfDocumentsOfTheSpecifiedTypeRequestWithTwoDocumentTypes(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем количество документов заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveCompleteLogEntryInformationForVirtualEntityDocumentWithOneEmptyLogIdField(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем полную информацию записи лога документа виртуальной сущности с одним пустым полем \"logId\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getTheNumberOfDocumentsOfTheSpecifiedTypeRequestWithOneEmptyFieldAnyDocumentTypeCode
            (String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String url = String.format("%s%s/", ACCESS_CRUD_COUNT.getUrl(), anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getFullLogEntryInformationOfVirtualEntityDocumentFromSpecialCharacters(String logId,
                                                                                                   int httpStatusCode) {
        return step("Получить полную информацию записи лога документа виртуальной сущности из спецсимволов", () -> {
            String url = String.format("%s%s/", ACCESS_LOG_ROW.getUrl(), logId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeGetTheNumberOfDocumentsOfTheSpecifiedTypeRequestWithOneEmptyFieldAnyDocumentTypeCode
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем количество документов заданного типа \"REQUEST\" с двумя типами документа" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveCompleteLogEntryInformationForVirtualEntityDocumentFromSpecialCharacters
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем полную информацию записи лога документа виртуальной сущности из спецсимволов" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getTheNumberOfDocumentsOfTheSpecifiedTypeRequestWithFromSpecialCharacters
            (String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов заданного типа \"REQUEST\" из спецсимволов", () -> {
            String url = String.format("%s%s/", ACCESS_CRUD_COUNT.getUrl(), anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeGetTheNumberOfDocumentsOfTheSpecifiedTypeRequestWithFromSpecialCharacters
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем количество документов заданного типа \"REQUEST\" из спецсимволов" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getTheNumberOfDocumentsOfTheSpecifiedRequestTypeWithMissingPermissions
            (String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов заданного типа \"REQUEST\" с недостающими правами", () -> {
            String url = String.format("%s%s/", ACCESS_CRUD_COUNT.getUrl(), anyDocumentTypeCode);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getFullLogEntryInformationForVirtualEntityDocumentWithMissingPermissions
            (String logId, int httpStatusCode) {
        return step("Получить полную информацию записи лога документа виртуальной сущности с недостающими правами", () -> {
            String url = String.format("%s%s/", ACCESS_LOG_ROW.getUrl(), logId);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getTheNumberOfDocumentsOfTheSpecifiedRequestTypeForAnUnsupportedDocument
            (String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов заданного типа \"REQUEST\" на неподдерживаемый документ", () -> {
            String url = String.format("%s%s/", ACCESS_CRUD_COUNT.getUrl(), anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveTheNumberOfDocumentsOfTheSpecifiedTypeRequestForAnUnsupportedDocument
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем количество документов заданного типа \"REQUEST\" на неподдерживаемый документ" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getTheNumberOfDocumentsOfTheSpecifiedTypeRequestWithThePostMethod
            (String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов заданного типа \"REQUEST\" с методом POST", () -> {
            String url = String.format("%s%s/", ACCESS_CRUD_COUNT.getUrl(), anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getFullLogEntryInformationOfVirtualEntityDocumentWithThePostMethod
            (String logId, int httpStatusCode) {
        return step("Получить полную информацию записи лога документа виртуальной сущности с методом POST", () -> {
            String url = String.format("%s%s/", ACCESS_LOG_ROW.getUrl(), logId);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveCompleteLogEntryInformationForVirtualEntityDocumentWithThePostMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем полную информацию записи лога документа виртуальной сущности с методом POST" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentsOfTheSpecifiedTypeRequestByAnArrayOfIdentifiersContainingSpecialCharacters(String anyDocumentTypeCode, int
            httpStatusCode) {
        return step("Получить документы  заданного типа \"REQUEST\" по массиву идентификаторов из спецсимволов", () -> {
            String url = String.format("%s%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ACCESS_CRUD_FETCH_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveDocumentsOfTheSpecifiedRequestTypeUsingAnArrayOfIdentifiersContainingSpecialCharacters
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы  заданного типа \"REQUEST\" по массиву идентификаторов из спецсимволов" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentsOfTheSpecifiedRequestTypeByAnArrayOfIdentifiersWithMissingRights(String anyDocumentTypeCode, int
            httpStatusCode) {
        return step("Получить документы  заданного типа \"REQUEST\" по массиву идентификаторов с недостающими правами", () -> {
            String url = String.format("%s%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ACCESS_CRUD_FETCH_REQUEST"));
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

    public static ErknmData getDocumentsOfTheSpecifiedTypeRequestByAnArrayOfIdentifiersForAnUnsupportedDocument(String anyDocumentTypeCode, int
            httpStatusCode) {
        return step("Получить документы  заданного типа \"REQUEST\" по массиву идентификаторов на неподдерживаемый документ", () -> {
            String url = String.format("%s%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ACCESS_CRUD_FETCH_REQUEST"));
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

    public static void checkThatWeReceiveDocumentsOfTheSpecifiedRequestTypeUsingAnArrayOfIdentifiersForAnUnsupportedDocument
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы  заданного типа \"REQUEST\" по массиву идентификаторов на неподдерживаемый документ" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentsOfTheSpecifiedTypeRequestByAnArrayOfIdentifiersWithTheGetMethod(String anyDocumentTypeCode, int
            httpStatusCode) {
        return step("Получить документы  заданного типа \"REQUEST\" по массиву идентификаторов с методом GET", () -> {
            String url = String.format("%s%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ACCESS_CRUD_FETCH_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveDocumentsOfTheSpecifiedRequestTypeUsingAnArrayOfIdentifiersWithTheGetMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы  заданного типа \"REQUEST\" по массиву идентификаторов с методом GET" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatWeGetTheNumberOfDocumentsOfTheSpecifiedTypeRequestWithThePostMethod(ErknmData
                                                                                                            errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем количество документов заданного типа \"REQUEST\" с методом POST" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }


    public static ErknmData getDocumentOfTheSpecifiedTypeRequestByIdentifierWithTwoDocumentTypes(String anyDocumentTypeCode, String id, String access_crud_fetch_id, int
            httpStatusCode) {
        return step("Получить документ заданного типа \"REQUEST\" по идентификатору с двумя типами документа", () -> {
            String url = String.format("%s%s/%s/", ACCESS_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode + "," + anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getDocumentsOfTheSpecifiedTypeRequestByAnArrayOfIdentifiersWithTwoDocumentTypes
            (String anyDocumentTypeCode, String request, int
                    httpStatusCode) {
        return step("Получить документы  заданного типа \"REQUEST\" по массиву идентификаторов с двумя типами документа", () -> {
            String url = String.format("%s%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode + "," + anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ACCESS_CRUD_FETCH_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveDocumentOfTheSpecifiedRequestTypeByIdentifierWithTwoDocumentTypes
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору с двумя типами документа" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatWeReceiveDocumentsOfTheSpecifiedRequestTypeByAnArrayOfIdentifiersWithTwoDocumentTypes
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы  заданного типа \"REQUEST\" по массиву идентификаторов с двумя типами документа" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentOfTheSpecifiedTypeRequestByIdentifierWithAllFieldsEmpty(String
                                                                                                       anyDocumentTypeCode, String id, int
                                                                                                       httpStatusCode) {
        return step("Получить документ заданного типа \"REQUEST\" по идентификатору со всеми пустыми полями", () -> {
            String url = String.format("%s%s/%s/", ACCESS_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getDocumentsOfTheSpecifiedTypeRequestByArrayOfIdentifiersWithAllFieldsEmpty
            (String
                     anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить документы  заданного типа \"REQUEST\" по массиву идентификаторов со всеми пустыми полями", () -> {
            String url = String.format("%s%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = "{}";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveDocumentOfTheSpecifiedRequestTypeByIdentifierWithAllFieldsEmpty
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору со всеми пустыми полями" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatWeReceiveDocumentsOfTheSpecifiedRequestTypeByArrayOfIdentifiersWithAllFieldsEmpty
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы  заданного типа \"REQUEST\" по массиву идентификаторов со всеми пустыми полями" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentOfTheSpecifiedTypeRequestByIdentifierWithOneEmptyFieldAnyDocumentTypeCode
            (String anyDocumentTypeCode, String id, int
                    httpStatusCode) {
        return step("Получить документ заданного типа \"REQUEST\" по идентификатору с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String url = String.format("%s%s/%s/", ACCESS_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveDocumentOfTheSpecifiedRequestTypeByIdentifierWithOneEmptyFieldAnyDocumentTypeCode
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору с одним пустым полем \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentOfTheSpecifiedTypeRequestByIdentifierWithOneEmptyFieldId
            (String anyDocumentTypeCode, String id, int
                    httpStatusCode) {
        return step("Получить документ заданного типа \"REQUEST\" по идентификатору с одним пустым полем \"id\"", () -> {
            String url = String.format("%s%s/%s/", ACCESS_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveDocumentOfTheSpecifiedRequestTypeByIdentifierWithOneEmptyFieldId
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору с одним пустым полем \"id\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentsOfTheSpecifiedTypeRequestByAnArrayOfIdentifiersWithOneEmptyFieldAnyDocumentTypeCode
            (String anyDocumentTypeCode, int
                    httpStatusCode) {
        return step("Получить документы  заданного типа \"REQUEST\" по массиву идентификаторов с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String url = String.format("%s%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("ACCESS_CRUD_FETCH_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveDocumentsOfTheSpecifiedRequestTypeByAnArrayOfIdentifiersWithOneEmptyFieldAnyDocumentTypeCode
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы  заданного типа \"REQUEST\" по массиву идентификаторов с одним пустым полем \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentsOfTheSpecifiedTypeRequestByAnArrayOfIdentifiersWithOneEmptyIdsField
            (String anyDocumentTypeCode, int
                    httpStatusCode) {
        return step("Получить документы  заданного типа \"REQUEST\" по массиву идентификаторов с одним пустым полем \"ids\"", () -> {
            String url = String.format("%s%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = "{}";
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveDocumentsOfTheSpecifiedRequestTypeByArrayOfIdentifiersWithOneEmptyIdsField
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документы  заданного типа \"REQUEST\" по массиву идентификаторов с одним пустым полем \"ids\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentOfTheSpecifiedTypeRequestByIdentifierWithFromSpecialCharacters
            (String anyDocumentTypeCode, String id, int
                    httpStatusCode) {
        return step("Получить документ заданного типа \"REQUEST\" по идентификатору из спецсимволов", () -> {
            String url = String.format("%s%s/%s/", ACCESS_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveDocumentOfTheSpecifiedRequestTypeByIdentifierWithFromSpecialCharacters
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору из спецсимволов" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentOfTheSpecifiedTypeRequestByIdentifierWithMissingRights
            (String anyDocumentTypeCode, String id, int
                    httpStatusCode) {
        return step("Получить документ заданного типа \"REQUEST\" по идентификатору с недостающими правами", () -> {
            String url = String.format("%s%s/%s/", ACCESS_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getDocumentOfTheSpecifiedTypeRequestByIdentifierToAnUnsupportedDocument
            (String anyDocumentTypeCode, String id, int
                    httpStatusCode) {
        return step("Получить документ заданного типа \"REQUEST\" по идентификатору на неподдерживаемый документ", () -> {
            String url = String.format("%s%s/%s/", ACCESS_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveDocumentOfTheSpecifiedRequestTypeByIdentifierToAnUnsupportedDocument
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору на неподдерживаемый документ" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDocumentOfTheSpecifiedTypeRequestByIdentifierWithThePostMethod
            (String anyDocumentTypeCode, String id, int
                    httpStatusCode) {
        return step("Получить документ заданного типа \"REQUEST\" по идентификатору с методом POST", () -> {
            String url = String.format("%s%s/%s/", ACCESS_CRUD_FETCH_ID.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeReceiveDocumentOfTheSpecifiedRequestTypeByIdentifierWithThePostMethod(ErknmData
                                                                                                                errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору с методом POST" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getPageByPageDocumentsOfTheSpecifiedRequestTypeWithTwoDocumentTypes(String anyDocumentTypeCode, String pageNum,
                                                                                                String pageSize, String s, int httpStatusCode) {
        return step("Получить постраничные документы заданного типа \"REQUEST\" с двумя типами документа", () -> {
            String url = String.format("%s%s/%s/%s/%s/%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode + "," + anyDocumentTypeCode, "/pageNum", pageNum, "/pageSize", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceivePageByPageDocumentsOfTheSpecifiedRequestTypeWithTwoDocumentTypes(ErknmData
                                                                                                                   errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" с двумя типами документа" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getPageByPageDocumentsOfTheSpecifiedRequestTypeWithAllFieldsEmpty(String anyDocumentTypeCode, String pageNum,
                                                                                              String pageSize, int httpStatusCode) {
        return step("Получить постраничные документы заданного типа \"REQUEST\" со всеми пустыми полями", () -> {
            String url = String.format("%s%s/%s/%s/%s/%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum", pageNum, "/pageSize", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceivePageByPageDocumentsOfTheSpecifiedRequestTypeWithAllFieldsEmpty(ErknmData
                                                                                                                 errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" со всеми пустыми полями" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getPageByPageDocumentsOfTheSpecifiedRequestTypeWithOneEmptyFieldAnyDocumentTypeCode(String anyDocumentTypeCode, String pageNum,
                                                                                                                String pageSize, int httpStatusCode) {
        return step("Получить постраничные документы заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            String url = String.format("%s%s/%s/%s/%s/%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum", pageNum, "/pageSize", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceivePageByPageDocumentsOfTheSpecifiedRequestTypeWithOneEmptyFieldAnyDocumentTypeCode
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getPageByPageDocumentsOfTheSpecifiedRequestTypeWithOneEmptyFieldPageNum(String anyDocumentTypeCode, String pageNum,
                                                                                                    String pageSize, int httpStatusCode) {
        return step("Получить постраничные документы заданного типа \"REQUEST\" с одним пустым полем \"pageNum\"", () -> {
            String url = String.format("%s%s/%s/%s/%s/%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum", pageNum, "/pageSize", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceivePageByPageDocumentsOfTheSpecifiedRequestTypeWithOneEmptyFieldPageNum(ErknmData
                                                                                                                       errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" с одним пустым полем \"pageNum\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getPageByPageDocumentsOfTheSpecifiedRequestTypeWithOneEmptyFieldPageSize(String anyDocumentTypeCode, String pageNum,
                                                                                                     String pageSize, int httpStatusCode) {
        return step("Получить постраничные документы заданного типа \"REQUEST\" с одним пустым полем \"pageSize\"", () -> {
            String url = String.format("%s%s/%s/%s/%s/%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum", pageNum, "/pageSize", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceivePageByPageDocumentsOfTheSpecifiedRequestTypeWithOneEmptyFieldPageSize(ErknmData
                                                                                                                        errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" с одним пустым полем \"pageSize\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getPageByPageDocumentsOfTheSpecifiedRequestTypeFromSpecialCharacters(String anyDocumentTypeCode, String pageNum,
                                                                                                 String pageSize, int httpStatusCode) {
        return step("Получить постраничные документы заданного типа \"REQUEST\" из спецсимволов", () -> {
            String url = String.format("%s%s/%s/%s/%s/%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum", pageNum, "/pageSize", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceivePageByPageDocumentsOfTheSpecifiedRequestTypeFromSpecialCharacters
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" из спецсимволов" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getPageByPageDocumentsOfTheSpecifiedRequestTypeWithMissingRights(String anyDocumentTypeCode, String pageNum,
                                                                                             String pageSize, int httpStatusCode) {
        return step("Получить постраничные документы заданного типа \"REQUEST\" с недостающими правами", () -> {
            String url = String.format("%s%s/%s/%s/%s/%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum", pageNum, "/pageSize", pageSize);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getPageByPageDocumentsOfTheSpecifiedRequestTypeToAnUnsupportedDocument(String anyDocumentTypeCode, String pageNum,
                                                                                                   String pageSize, int httpStatusCode) {
        return step("Получить постраничные документы заданного типа \"REQUEST\" на неподдерживаемый документ", () -> {
            String url = String.format("%s%s/%s/%s/%s/%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum", pageNum, "/pageSize", pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceivePageByPageDocumentsOfTheSpecifiedRequestTypeToAnUnsupportedDocument
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" на неподдерживаемый документ" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getPageByPageDocumentsOfTheSpecifiedRequestTypeWithThePostMethod(String anyDocumentTypeCode, String pageNum,
                                                                                             String pageSize, int httpStatusCode) {
        return step("Получить постраничные документы заданного типа \"REQUEST\" с методом POST", () -> {
            String url = String.format("%s%s/%s/%s/%s/%s/", ACCESS_CRUD_FETCH.getUrl(), anyDocumentTypeCode, "/pageNum", pageNum, "/pageSize", pageSize);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceivePageByPageDocumentsOfTheSpecifiedRequestTypeWithThePostMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" с методом POS" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithTwoDocumentTypes(String anyDocumentTypeCode, String request, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_REQUEST"));
        String url = ACCESS_CRUD_FIND.getUrl() + anyDocumentTypeCode + "," + anyDocumentTypeCode;
        return sendRequests("Поиск документов заданного типа \"REQUEST\" по узлам JSON с двумя типами документа",
                POST, url, filePath, httpStatusCode);
    }

    public static void verifyThatWeAreGettingSearchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithTwoDocumentTypes
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем поиск документов заданного типа \"REQUEST\" по узлам JSON с двумя типами документа" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithAllFieldsEmpty(String anyDocumentTypeCode, int httpStatusCode) throws IOException {
        String filePath = "{}";
        String url = ACCESS_CRUD_FIND.getUrl() + anyDocumentTypeCode;
        return sendRequests("Поиск документов заданного типа \"REQUEST\" по узлам JSON со всеми пустыми полями",
                POST, url, filePath, httpStatusCode);
    }

    public static void verifyThatWeAreGettingSearchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithAllFieldsEmpty
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем поиск документов заданного типа \"REQUEST\" по узлам JSON со всеми пустыми полями" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithOneEmptyFieldAnyDocumentTypeCode(String anyDocumentTypeCode, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_REQUEST"));
        String url = ACCESS_CRUD_FIND.getUrl() + anyDocumentTypeCode;
        return sendRequests("Поиск документов заданного типа \"REQUEST\" по узлам JSON с одним пустым полем \"anyDocumentTypeCode\"",
                POST, url, filePath, httpStatusCode);
    }

    public static void verifyThatWeAreGettingSearchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithOneEmptyFieldAnyDocumentTypeCode
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем поиск документов заданного типа \"REQUEST\" по узлам JSON с одним пустым полем \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithOneEmptyFieldQueryNode(String anyDocumentTypeCode, int httpStatusCode) throws IOException {
        String filePath = "{}";
        String url = ACCESS_CRUD_FIND.getUrl() + anyDocumentTypeCode;
        return sendRequests("Поиск документов заданного типа \"REQUEST\" по узлам JSON с одним пустым полем \"queryNode\"",
                POST, url, filePath, httpStatusCode);
    }

    public static ErknmData searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesFromSpecialCharacters(String anyDocumentTypeCode, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_REQUEST"));
        String url = ACCESS_CRUD_FIND.getUrl() + anyDocumentTypeCode;
        return sendRequests("Поиск документов заданного типа \"REQUEST\" по узлам JSON из спецсимволов",
                POST, url, filePath, httpStatusCode);
    }

    public static void verifyThatWeAreGettingSearchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesFromSpecialCharacters
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем поиск документов заданного типа \"REQUEST\" по узлам JSON из спецсимволов" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithMissingRights(String anyDocumentTypeCode, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_REQUEST"));
        String url = ACCESS_CRUD_FIND.getUrl() + anyDocumentTypeCode;
        return sendRequestPermissoins("Поиск документов заданного типа \"REQUEST\" по узлам JSON с недостающими правами",
                POST, url, filePath, httpStatusCode);
    }

    public static ErknmData sendRequestPermissoins(String stepName, Method method, String url, String requestBody, int httpStatusCode) {
        return step(stepName, () -> {
            Response response = givenAuthUser()
                    .body(requestBody)
                    .request(method, url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesToAnUnsupportedDocument(String anyDocumentTypeCode, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_REQUEST"));
        String url = ACCESS_CRUD_FIND.getUrl() + anyDocumentTypeCode;
        return sendRequests("Поиск документов заданного типа \"REQUEST\" по узлам JSON на неподдерживаемый документ",
                POST, url, filePath, httpStatusCode);
    }

    public static void verifyThatWeAreGettingSearchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesToAnUnsupportedDocument
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем поиск документов заданного типа \"REQUEST\" по узлам JSON на неподдерживаемый документ" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithTheGetMethod(String anyDocumentTypeCode, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_REQUEST"));
        String url = ACCESS_CRUD_FIND.getUrl() + anyDocumentTypeCode;
        return sendRequestMetodGet("Поиск документов заданного типа \"REQUEST\" по узлам JSON с методом GET",
                GET, url, filePath, httpStatusCode);
    }

    public static ErknmData sendRequestMetodGet(String stepName, Method method, String url, String requestBody, int httpStatusCode) {
        return step(stepName, () -> {
            Response response = givenServiceUser()
                    .body(requestBody)
                    .request(method, url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreGettingSearchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithTheGetMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем поиск документов заданного типа \"REQUEST\" по узлам JSON с методом GET" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentIdentifierOfTheGivenTypeRequestWithTwoDocumentTypes(String anyDocumentTypeCode, String request, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_IDS_REQUEST"));
        String url = ACCESS_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode + "," + anyDocumentTypeCode;
        return sendRequests("Поиск идентификатора документов заданного типа \"REQUEST\" с двумя типами документа",
                POST, url, filePath, httpStatusCode);
    }

    public static void verifyThatWeAreGettingSearchForTheDocumentIdentifierOfTheSpecifiedTypeRequestWithTwoDocumentTypes
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем поиск идентификатора документов заданного типа \"REQUEST\" с двумя типами документа" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentIdentifierOfTheGivenTypeRequestWithAllFieldsEmpty(String anyDocumentTypeCode, int httpStatusCode) throws IOException {
        String filePath = "{}";
        String url = ACCESS_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode;
        return sendRequests("Поиск идентификатора документов заданного типа \"REQUEST\" со всеми пустыми полями",
                POST, url, filePath, httpStatusCode);
    }

    public static void verifyThatWeAreGettingSearchForTheDocumentIdentifierOfTheSpecifiedTypeRequestWithAllFieldsEmpty
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем поиск идентификатора документов заданного типа \"REQUEST\" со всеми пустыми полями" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentIdentifierOfTheGivenTypeRequestWithOneEmptyFieldAnyDocumentTypeCode(String anyDocumentTypeCode, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_IDS_REQUEST"));
        String url = ACCESS_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode;
        return sendRequests("Поиск идентификатора документов заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"",
                POST, url, filePath, httpStatusCode);
    }

    public static void verifyThatWeAreGettingSearchForTheDocumentIdentifierOfTheSpecifiedTypeRequestWithOneEmptyFieldAnyDocumentTypeCode
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем поиск идентификатора документов заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentIdentifierOfTheGivenTypeRequestWithOneEmptyFieldQueryNode(String anyDocumentTypeCode, int httpStatusCode) throws IOException {
        String filePath = "{}";
        String url = ACCESS_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode;
        return sendRequests("Поиск идентификатора документов заданного типа \"REQUEST\" с одним пустым полем \"queryNode\"",
                POST, url, filePath, httpStatusCode);
    }

    public static ErknmData searchForDocumentIdentifierOfTheGivenTypeRequestFromSpecialCharacters(String anyDocumentTypeCode, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_IDS_REQUEST"));
        String url = ACCESS_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode;
        return sendRequests("Поиск идентификатора документов заданного типа \"REQUEST\" из спецсимволов",
                POST, url, filePath, httpStatusCode);
    }

    public static void verifyThatWeAreGettingSearchForTheDocumentIdentifierOfTheSpecifiedTypeRequestFromSpecialCharacters
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем поиск идентификатора документов заданного типа \"REQUEST\" из спецсимволов" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentIdentifierOfTheGivenTypeRequestToAnUnsupportedDocument(String anyDocumentTypeCode, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_IDS_REQUEST"));
        String url = ACCESS_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode;
        return sendRequests("Поиск идентификатора документов заданного типа \"REQUEST\" на неподдерживаемый документ",
                POST, url, filePath, httpStatusCode);
    }

    public static void verifyThatWeAreGettingSearchForTheDocumentIdentifierOfTheSpecifiedTypeRequestToAnUnsupportedDocument
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем поиск идентификатора документов заданного типа \"REQUEST\" на неподдерживаемый документ" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentIdentifierOfTheGivenTypeRequestWithTheGetMethod(String anyDocumentTypeCode, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_IDS_REQUEST"));
        String url = ACCESS_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode;
        return sendRequests("Поиск идентификатора документов заданного типа \"REQUEST\" с методом GET",
                GET, url, filePath, httpStatusCode);
    }

    public static void verifyThatWeAreGettingSearchForTheDocumentIdentifierOfTheSpecifiedTypeRequestWithTheGetMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем поиск идентификатора документов заданного типа \"REQUEST\" с методом GET" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData searchForDocumentIdentifierOfTheGivenTypeRequestWithMissingRights(String anyDocumentTypeCode, int httpStatusCode) throws IOException {
        String filePath = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_IDS_REQUEST"));
        String url = ACCESS_CRUD_FIND_IDS.getUrl() + anyDocumentTypeCode;
        return sendRequestAuth("Поиск идентификатора документов заданного типа \"REQUEST\" с недостающими правами",
                POST, url, filePath, httpStatusCode);
    }

    public static ErknmData getDescriptionOfTheDocumentTypeRequestWithTwoDocumentTypes(String anyDocumentTypeCode, String request, int httpStatusCode) {
        return step("Получить описание типа документа \"REQUEST\" с двумя типами документа", () -> {
            Response response = givenServiceUser()
                    .get(ACCESS_DOCUMENT_TYPES_REQUEST.getUrl() + "," + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveRequestDocumentTypeDescriptionWithTwoDocumentTypes(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем описание типа документа \"REQUEST\" с двумя типами документа" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDescriptionOfTheDocumentTypeRequestWithOneEmptyFieldAnyDocumentTypeCode(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить описание типа документа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"", () -> {
            Response response = givenServiceUser()
                    .get(ACCESS_DOCUMENT_TYPES.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }
    public static void verifyThatWeReceiveRequestDocumentTypeDescriptionWithOneEmptyFieldAnyDocumentTypeCode(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем описание типа документа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getDescriptionsOfAllDocumentTypesWithMissingPermissions(int httpStatusCode) {
        return step("Получить описания всех типов документов с недостающими правами", () -> {
            Response response = givenAuthUser()
                    .get(ACCESS_DOCUMENT_TYPES_ALL.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getDescriptionsOfAllDocumentTypesWithThePostMethod(int httpStatusCode) {
        return step("Получить описания всех типов документов с методом POST", () -> {
            Response response = givenServiceUser()
                    .post(ACCESS_DOCUMENT_TYPES_ALL.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getDescriptionOfTheDocumentTypeRequestFromSpecialCharacters(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить описание типа документа \"REQUEST\" из спецсимволов", () -> {
            Response response = givenServiceUser()
                    .get(ACCESS_DOCUMENT_TYPES.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveDescriptionsOfAllDocumentTypesWithThePostMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" с методом POS" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData grantAccessRightsForRequestWithOneEmptyRequestIdField(String requestId, int httpStatusCode) {
        return step("Предоставить права доступа по заявке с одним пустым полем \"requestId\"", () -> {
            String url = String.format("%s%s/", ACCESS_REQUEST_ASSIGN_AUTHORITY.getUrl(), requestId);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreReceivingAccessRightsForRequestWithOneEmptyRequestIdField
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем права доступа по заявке с одним пустым полем \"requestId\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveRequestDocumentTypeDescriptionFromSpecialCharacters(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем описание типа документа \"REQUEST\" из спецсимволов" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData grantAccessRightsForRequestFromSpecialCharacters(String requestId, int httpStatusCode) {
        return step("Предоставить права доступа по заявке из спецсимволов", () -> {
            String url = String.format("%s%s/", ACCESS_REQUEST_ASSIGN_AUTHORITY.getUrl(), requestId);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreReceivingAccessRightsForRequestFromSpecialCharacters
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем права доступа по заявке из спецсимволов" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveRequestDocumentTypeDescriptionWithMissingRights(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем описание типа документа \"REQUEST\" с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData grantAccessRightsForRequestWithMissingRights(String requestId, int httpStatusCode) {
        return step("Предоставить права доступа по заявке с недостающими правами", () -> {
            String url = String.format("%s%s/", ACCESS_REQUEST_ASSIGN_AUTHORITY.getUrl(), requestId);
            Response response = givenAuthUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }
    public static ErknmData getDescriptionOfTheDocumentTypeRequestWithMissingRights(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить описание типа документа \"REQUEST\" с недостающими правами", () -> {
            Response response = givenAuthUser()
                    .get(ACCESS_DOCUMENT_TYPES.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData grantAccessRightsForRequestToAnUnsupportedId(String requestId, int httpStatusCode) {
        return step("Предоставить права доступа по заявке на неподдерживаемый id", () -> {
            String url = String.format("%s%s/", ACCESS_REQUEST_ASSIGN_AUTHORITY.getUrl(), requestId);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getDescriptionOfTheDocumentTypeRequestWithThePostMethod(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить описание типа документа \"REQUEST\" с методом POST", () -> {
            Response response = givenServiceUser()
                    .post(ACCESS_DOCUMENT_TYPES.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreReceivingAccessRightsForRequestToAnUnsupportedId
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем права доступа по заявке на неподдерживаемый id" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData grantAccessRightsForRequestWithTheGetMethod(String requestId, int httpStatusCode) {
        return step("Предоставить права доступа по заявке с методом GET", () -> {
            String url = String.format("%s%s/", ACCESS_REQUEST_ASSIGN_AUTHORITY.getUrl(), requestId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreReceivingAccessRightsForRequestWithTheGetMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем права доступа по заявке с методом GET" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveRequestDocumentTypeDescriptionWithThePostMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем описание типа документа \"REQUEST\" с методом POST" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static RolesListItem[] getListsOfRolesToGrantAccessRightsToMultipleRoles(String roleName, String s, int httpStatusCode) {
        return step("Получить списки ролей для предоставления прав доступа с несколькими ролями", () -> {
            Response response = givenServiceUser()
                    .get(ROLES_LIST.getUrl() + roleName + "," + roleName)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RolesListItem[].class);
        });
    }

    public static void verifyThatWeAreReceivingRoleListsToGrantAccessRightsToMultipleRoles(RolesListItem[] document) {
        step("Проверить, что получаем списки ролей для предоставления прав доступа с несколькими ролями", () -> {
            assertThat(document).isEqualTo(new RolesListItem[0]);
        });
    }

    public static RolesListItem[] getListsOfRolesToGrantAccessRightsWithFullRole(String roleName, int httpStatusCode) {
        return step("Получить списки ролей для предоставления прав доступа с полной ролью", () -> {
            Response response = givenServiceUser()
                    .get(ROLES_LIST.getUrl() + roleName)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RolesListItem[].class);
        });
    }

    public static void verifyThatWeAreReceivingRoleListsToGrantAccessRightsWithTheFullRole(RolesListItem[] actualRoleList, String expectedName,
                                                                                           String expectedCode) {
        step("Проверить, что получаем списки ролей для предоставления прав доступа с полной ролью" + expectedName + ", код роли " + expectedCode, () -> {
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

    public static RolesListItem[] getListsOfRolesToGrantAccessRightsWithOneEmptyFieldRoleName(String roleName, int httpStatusCode) {
        return step("Получить списки ролей для предоставления прав доступа с одним пустым полем \"roleName\"", () -> {
            Response response = givenServiceUser()
                    .get(ROLES_LIST.getUrl() + roleName)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RolesListItem[].class);
        });
    }

    public static void verifyThatWeReceiveListsOfRolesForGrantingAccessRightsWithOneEmptyRoleNameField(RolesListItem[] document) {
        step("Проверить, что получаем списки ролей для предоставления прав доступа с одним пустым полем \"roleName\"", () -> {
            assertThat(document).isEqualTo(new RolesListItem[0]);
        });
    }

    public static Response getListsOfRolesToGrantAccessRightsFromSpecialCharacters(String roleName, int httpStatusCode) {
        return step("Получить списки ролей для предоставления прав доступа из спецсимволов", () -> {
            Response response = givenServiceUser()
                    .get(ROLES_LIST.getUrl() + roleName)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeReceiveListsOfRolesForGrantingAccessRightsFromSpecialCharacters(Response response) {
        step("Проверить, что получаем списки ролей для предоставления прав доступа из спецсимволов", () -> {
            String responseBody = response.getBody().asString();
            assertTrue(responseBody.contains("HTTP Status 500 – Internal Server Error"),
                    "Ожидался текст 'HTTP Status 500' в ответе");
        });
    }

    public static ErknmData getListsOfRolesToGrantAccessRightsWithMissingRights(String roleName, int httpStatusCode) {
        return step("Получить списки ролей для предоставления прав доступа с недостающими правами", () -> {
            Response response = givenAuthUser()
                    .get(ROLES_LIST.getUrl() + roleName)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static Response getListsOfRolesToGrantAccessRightsToAnUnsupportedRole(String roleName, int httpStatusCode) {
        return step("Получить списки ролей для предоставления прав доступа на неподдерживаемую роль", () -> {
            Response response = givenServiceUser()
                    .get(ROLES_LIST.getUrl() + roleName)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDescriptionOfTheDocumentTypeMail(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить описание типа документа \"MAIL\"", () -> {
            Response response = givenServiceUser()
                    .get(ACCESS_DOCUMENT_TYPES.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static ErknmData sendNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestWithOneEmptyDocumentIdField(String documentId, int httpStatusCode) {
        return step("Отправить уведомление о предоставлении прав доступа в соответствии с заявкой с одним пустым полем \"documentId\"", () -> {
            Response response = givenServiceUser()
                    .post(ACCESS_REQUST_SEND_NOTIFICATION_ACCESS.getUrl() + documentId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }
    public static ErknmData sendNotificationAboutTheResultsOfReviewingAnApplicationForGrantingAccessRightsWithOneEmptyDocumentIdField(String documentId, int httpStatusCode) {
        return step("Отправить уведомление о результатах рассмотрения заявки на предоставление прав доступа с одним пустым полем \"documentId\"", () -> {
            Response response = givenServiceUser()
                    .post(ACCESS_REQUEST_NOTIFY_REQUEST_AUTHOR.getUrl() + documentId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveListsOfRolesForGrantingAccessRightsToAnUnsupportedRole(Response response) {
        step("Проверить, что получаем списки ролей для предоставления прав доступа на неподдерживаемую роль", () -> {
            String responseBody = response.getBody().asString();
            assertTrue(responseBody.contains("HTTP Status 400 – Bad Request"),
                    "Ожидался текст 'HTTP Status 400' в ответе");
        });
    }

    public static ErknmData getListsOfRolesToGrantAccessRightsWithThePostMethod(String roleName, int httpStatusCode) {
        return step("Получить списки ролей для предоставления прав доступа с методом POST", () -> {
            Response response = givenServiceUser()
                    .post(ROLES_LIST.getUrl() + roleName)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestWithOneEmptyDocumentIdField
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем уведомление о предоставлении прав доступа в соответствии с заявкой с одним пустым полем \"documentId\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
            }
    public static void verifyThatWeReceiveNotificationAboutTheResultsOfTheReviewOfTheApplicationForGrantingAccessRightsWithOneEmptyDocumentIdField
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Отправить уведомление о результатах рассмотрения заявки на предоставление прав доступа с одним пустым полем \"documentId\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData sendNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestFromSpecialCharacters(String documentId, int httpStatusCode) {
        return step("Отправить уведомление о предоставлении прав доступа в соответствии с заявкой из спецсимволов", () -> {
            Response response = givenServiceUser()
                    .post(ACCESS_REQUST_SEND_NOTIFICATION_ACCESS.getUrl() + documentId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
            }
    public static ErknmData sendNotificationAboutTheResultsOfReviewingAnApplicationForGrantingAccessRightsFromSpecialCharacters(String documentId, int httpStatusCode) {
        return step("Отправить уведомление о результатах рассмотрения заявки на предоставление прав доступа из спецсимволов", () -> {
            Response response = givenServiceUser()
                    .post(ACCESS_REQUEST_NOTIFY_REQUEST_AUTHOR.getUrl() + documentId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestFromSpecialCharacters
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем уведомление о предоставлении прав доступа в соответствии с заявкой из спецсимволов" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
            }
    public static void verifyThatWeReceiveNotificationAboutTheResultsOfTheReviewOfTheApplicationForGrantingAccessRightsFromSpecialCharacters
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Отправить уведомление о результатах рассмотрения заявки на предоставление прав доступа из спецсимволов" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData sendNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestWithMissingRights(String documentId, int httpStatusCode) {
        return step("Отправить уведомление о предоставлении прав доступа в соответствии с заявкой с недостающими правами", () -> {
            Response response = givenAuthUser()
                    .post(ACCESS_REQUST_SEND_NOTIFICATION_ACCESS.getUrl() + documentId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
            }
    public static ErknmData sendNotificationAboutTheResultsOfReviewingAnApplicationForGrantingAccessRightsWithMissingRights(String documentId, int httpStatusCode) {
        return step("Отправить уведомление о результатах рассмотрения заявки на предоставление прав доступа с недостающими правами", () -> {
            Response response = givenAuthUser()
                    .post(ACCESS_REQUEST_NOTIFY_REQUEST_AUTHOR.getUrl() + documentId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData sendNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestToAnUnsupportedDocument(String documentId, int httpStatusCode) {
        return step("Отправить уведомление о предоставлении прав доступа в соответствии с заявкой на неподдерживаемый документ", () -> {
            Response response = givenServiceUser()
                    .post(ACCESS_REQUST_SEND_NOTIFICATION_ACCESS.getUrl() + documentId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
            }
    public static ErknmData sendNotificationAboutTheResultsOfReviewingAnApplicationForGrantingAccessRightsToAnUnsupportedDocument(String documentId, int httpStatusCode) {
        return step("Отправить уведомление о результатах рассмотрения заявки на предоставление прав доступа на неподдерживаемый документ", () -> {
            Response response = givenServiceUser()
                    .post(ACCESS_REQUEST_NOTIFY_REQUEST_AUTHOR.getUrl() + documentId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestToAnUnsupportedDocument
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем уведомление о предоставлении прав доступа в соответствии с заявкой на неподдерживаемый документ" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
            }
    public static void verifyThatWeReceiveNotificationAboutTheResultsOfTheReviewOfTheApplicationForGrantingAccessRightsToAnUnsupportedDocument
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Отправить уведомление о результатах рассмотрения заявки на предоставление прав доступа на неподдерживаемый документ" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }
    public static ErknmData sendNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestWithTheGetMethod(String documentId, int httpStatusCode) {
        return step("Отправить уведомление о предоставлении прав доступа в соответствии с заявкой с методом GET", () -> {
            Response response = givenServiceUser()
                    .get(ACCESS_REQUST_SEND_NOTIFICATION_ACCESS.getUrl() + documentId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
            }
    public static ErknmData sendNotificationAboutTheResultsOfReviewingAnApplicationForGrantingAccessRightsWithTheGetMethod(String documentId, int httpStatusCode) {
        return step("Отправить уведомление о результатах рассмотрения заявки на предоставление прав доступа с методом GET", () -> {
            Response response = givenServiceUser()
                    .get(ACCESS_REQUEST_NOTIFY_REQUEST_AUTHOR.getUrl() + documentId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }


    public static void verifyThatWeReceiveNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestWithTheGetMethod(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем уведомление о предоставлении прав доступа в соответствии с заявкой с методом GET" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
            }
    public static void verifyThatWeReceiveNotificationAboutTheResultsOfTheReviewOfTheApplicationForGrantingAccessRightsWithTheGetMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем уведомление о результатах рассмотрения заявки на предоставление прав доступа с методом GET" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveListsOfRolesForGrantingAccessRightsWithThePostMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем списки ролей для предоставления прав доступа с методом POST" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData sendNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestWithTwoDocuments(String documentId, String s, int httpStatusCode) {
        return step("Отправить уведомление о предоставлении прав доступа в соответствии с заявкой с двумя документами", () -> {
            Response response = givenServiceUser()
                    .post(ACCESS_REQUST_SEND_NOTIFICATION_ACCESS.getUrl() + documentId + "," + documentId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
            }
    public static ErknmData sendNotificationAboutTheResultsOfReviewingAnApplicationForGrantingAccessRightsWithTwoDocuments(String documentId, String s, int httpStatusCode) {
        return step("Отправить уведомление о результатах рассмотрения заявки на предоставление прав доступа с двумя документами", () -> {
            Response response = givenServiceUser()
                    .post(ACCESS_REQUEST_NOTIFY_REQUEST_AUTHOR.getUrl() + documentId + "," + documentId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static Response obtainListsOfUsersToGrantAccessRightsWithFullNames(String fio, int httpStatusCode) {
        return step("Получить списки пользователей для предоставления прав доступа c полным ФИО", () -> {
            Response response = givenServiceUser()
                    .get(ACCESS_REQUEST_AVAILABLE_FOR_TS_USER_LIST.getUrl() + fio)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static RolesListItem[] obtainListsOfUsersToGrantAccessRightsWithSeveralNames(String fio, String s, int httpStatusCode) {
        return step("Получить списки пользователей для предоставления прав доступа с несколькими ФИО", () -> {
            Response response = givenServiceUser()
                    .get(ACCESS_REQUEST_AVAILABLE_FOR_TS_USER_LIST.getUrl() + fio + "," + fio)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RolesListItem[].class);
        });
    }

    public static void verifyThatWeReceiveListsOfUsersForGrantingAccessRightsWithMultipleNames(RolesListItem[] document) {
        step("Проверить, что получаем списки пользователей для предоставления прав доступа с несколькими ФИО", () -> {
            assertThat(document).isEqualTo(new RolesListItem[0]);
        });
    }

    public static RolesListItem[] obtainListsOfUsersToGrantAccessRightsWithOneEmptyFieldFio(String fio, int httpStatusCode) {
        return step("Получить списки пользователей для предоставления прав доступа с одним пустым полем \"fio\"", () -> {
            Response response = givenServiceUser()
                    .get(ACCESS_REQUEST_AVAILABLE_FOR_TS_USER_LIST.getUrl() + fio)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RolesListItem[].class);
        });
    }

    public static void verifyThatWeReceiveListsOfUsersForGrantingAccessRightsWithOneEmptyFieldFio(RolesListItem[] document) {
        step("Проверить, что получаем списки пользователей для предоставления прав доступа с одним пустым полем \"fio\"", () -> {
            assertThat(document).isEqualTo(new RolesListItem[0]);
        });
    }

    public static Response obtainListsOfUsersToGrantAccessRightsFromSpecialCharacters(String fio, int httpStatusCode) {
        return step("Получить списки пользователей для предоставления прав доступа из спецсимволов", () -> {
            Response response = givenServiceUser()
                    .get(ACCESS_REQUEST_AVAILABLE_FOR_TS_USER_LIST.getUrl() + fio)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeReceiveListsOfUsersForGrantingAccessRightsFromSpecialCharacters(Response response) {
        step("Проверить, что получаем списки ролей для предоставления прав доступа из спецсимволов", () -> {
            String responseBody = response.getBody().asString();
            assertTrue(responseBody.contains("HTTP Status 500 – Internal Server Error"),
                    "Ожидался текст 'HTTP Status 500' в ответе");
        });
    }

    public static ErknmData obtainListsOfUsersToGrantAccessRightsWithMissingRights(String fio, int httpStatusCode) {
        return step("Получить списки пользователей для предоставления прав доступа с недостающими правами", () -> {
            Response response = givenAuthUser()
                    .get(ACCESS_REQUEST_AVAILABLE_FOR_TS_USER_LIST.getUrl() + fio)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static Response obtainListsOfUsersToGrantAccessRightsToAnUnsupportedFullName(String fio, int httpStatusCode) {
        return step("Получить списки пользователей для предоставления прав доступа на неподдерживаемую ФИО", () -> {
            Response response = givenServiceUser()
                    .get(ACCESS_REQUEST_AVAILABLE_FOR_TS_USER_LIST.getUrl() + fio)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeReceiveListsOfRolesForGrantingAccessRightsToAnUnsupportedFullName(Response response) {
        step("Проверить, что получаем списки пользователей для предоставления прав доступа на неподдерживаемую ФИО", () -> {
            String responseBody = response.getBody().asString();
            assertTrue(responseBody.contains("HTTP Status 400 – Bad Request"),
                    "Ожидался текст 'HTTP Status 400' в ответе");
        });
    }

    public static ErknmData obtainListsOfUsersToGrantAccessRightsWithThePostMethod(String fio, int httpStatusCode) {
        return step("Получить списки пользователей для предоставления прав доступа с методом POST", () -> {
            Response response = givenServiceUser()
                    .post(ACCESS_REQUEST_AVAILABLE_FOR_TS_USER_LIST.getUrl() + fio)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeReceiveNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestWithTwoDocuments
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем уведомление о предоставлении прав доступа в соответствии с заявкой с двумя документами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
            }
    public static void verifyThatWeReceiveNotificationAboutTheResultsOfTheReviewOfTheApplicationForGrantingAccessRightsWithTwoDocuments
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Отправить уведомление о результатах рассмотрения заявки на предоставление прав доступа с двумя документами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveListsOfRolesForGrantingAccessRightsWithThePostMethods
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем списки пользователей для предоставления прав доступа с методом POST" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void verifyThatWeReceiveDescriptionsOfAllTypesOfDocumentsWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем описания всех типов документов с недостающими правами" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }
}







