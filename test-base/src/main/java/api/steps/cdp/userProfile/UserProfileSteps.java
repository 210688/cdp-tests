package api.steps.cdp.userProfile;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.Step;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import models.cdp.mdm.MdmList.MdmListItem;
import models.cdp.mdm.MessageErrorUserRegistration;
import models.cdp.profileUser.UserAccountGroups;
import models.cdp.profileUser.UserAttributes;
import models.cdp.profileUser.UserGroups;
import org.assertj.core.api.SoftAssertions;

import java.io.IOException;
import java.util.List;

import static authorization.spec.AuthSpec.givenAuthUser;
import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.Endpoints.*;
import static data.endpoints.MdmEndpoint.*;
import static data.endpoints.UserProfileEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static utils.FileUtils.readStringFromFile;
import static utils.JsonUtils.jsonStringToListObjects;
import static utils.SoftAssertUtils.softAssertions;


public class UserProfileSteps {


    /**
     * Метод получения информации о пользователе.
     *
     * @param user Ожидаемые данные профиля пользователя.
     */

    public static UserAttributes requestUserInfo(String user, int httpStatusCode) {
        return step(format("Получить информацию о пользователе '%s' ", user), () -> {
            Response response = givenServiceUser()
                    .get(MDM_USER.getUrl() + user)
                    .then()
                    .log().all()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(UserAttributes.class);
        });
    }

    /**
     * Метод для блокировки пользователя.
     *
     * @param expectedData Ожидаемые данные для блокировки.
     */
    public static void blockUserAccount(UserAttributes expectedData, int httpStatusCode) {
        step("Заблокировать учетную запись " + expectedData.getDn(), () -> {
            Response response = givenServiceUser()
                    .body(expectedData)
                    .post(MDM_BLOCK_ACCOUNT.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static void unblockUserAccount(UserAttributes expectedData, int httpStatusCode) {

        step("Разблокировать пользователя", () -> {
            Response response = givenServiceUser()
                    .body(expectedData)
                    .post(MDM_UNBLOCK_ACCOUNT.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static void addGroupUser(UserAccountGroups userGroupUser, int httpStatusCode) {
        String fullDn = userGroupUser.getDn();
        String str = fullDn.split(",")[0];
        RequestSpecification requestSpecification = givenServiceUser();
        step(format("Назначить группу доступа пользователю %s", str), () -> {
            Response response = requestSpecification
                    .body(userGroupUser)
                    .post(MDM_OPENLDAP_ENDPOINT.getUrl() + "saveUserGroups")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static void removeGroupUser(UserAccountGroups userGroupUser, int httpStatusCode) {
        String fullDn = userGroupUser.getDn();
        String str = fullDn.split(",")[0];
        RequestSpecification requestSpecification = givenServiceUser();
        step(format("Снять группу доступа пользователю %s", str), () -> {
            Response response = requestSpecification
                    .body(userGroupUser)
                    .post(MDM_OPENLDAP_ENDPOINT.getUrl() + "saveUserGroups")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }


    public static UserAccountGroups getUserGroups(UserAccountGroups userGroups, int httpStatusCode) {
        String fullDn = userGroups.getDn();
        String login = fullDn.split(",")[0];
        return step(format("Получить группы пользователя '%s' ", login), () -> {
            Response response = givenServiceUser()
                    .body(userGroups)
                    .post(MDM_OPENLDAP_ENDPOINT.getUrl() + "userWithGroups")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(UserAccountGroups.class);
        });
    }

    public static UserAttributes checkUserGroup(int httpStatusCode) {
        RequestSpecification requestSpecification = givenAuthUser();
        return step("Проверить назначенные группы доступа пользователю kutest_k", () -> {
            Response response = requestSpecification
                    .get(CHECK_USER_GROUP.getUrl() + "kutest_k")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(UserAttributes.class);

        });
    }

    public void removingUserGroup(UserAttributes actualData, int httpStatusCode) {
        String fullDn = actualData.getDn();
        String str = fullDn.split(",")[0];
        RequestSpecification requestSpecification = givenAuthUser();
        step(format("Снять группу доступа пользователю %s", str), () -> {

            Response response = requestSpecification
                    .body(actualData)
                    .post(GROUP_ADD_ENDPOINT.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public String[] checkRemoveUserGroup(int httpStatusCode) {
        RequestSpecification requestSpecification = givenServiceUser();
        return step("Проверить снятие групп доступа с пользователя block_test_user", () -> {
            Response response = requestSpecification
                    .get(CHECK_USER_GROUP.getUrl() + "block_test_user")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(String[].class);
        });
    }

    /**
     * Запрос на получение информации о пользователе
     */

    public static UserAttributes getUserProfileInfo(int httpStatusCode) {
        return step("Получить информацию о пользователе из под которого выполняется запрос", () -> {
            Response response = givenServiceUser()
                    .get(AUTH_ENDPOINT.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(UserAttributes.class);
        });
    }

    public static void changeUserInformationInProfile(UserAttributes dataUserBody, int httpStatusCode) {
        String login = dataUserBody.getUid();
        step(format("Изменить данные пользователя %s в карточке ", login), () -> {
            Response response = givenAuthUser()
                    .body(dataUserBody)
                    .post(MDM_EDIT_DATA_USER_ENDPOINT.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static Response getListUserGroups(int httpStatusCode) {
        return (step("Получить список всех групп доступа", () -> {
            Response response = givenServiceUser()
                    .get(GET_GROUPS_FROM_LDAP.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        }));
    }

    public static void createUser(UserAttributes registrationAttributes, int httpStatusCode) {
        step("Зарегистрировать пользователя", () -> {
            Response response = givenServiceUser()
                    .body(registrationAttributes)
                    .post(MDM_SAVE_USER.getUrl())
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static MessageErrorUserRegistration errorMessageCreateUser(UserAttributes registrationAttributes, int httpStatusCode) {
        return (step("Зарегистрировать пользователя", () -> {
            Response response = givenServiceUser()
                    .body(registrationAttributes)
                    .post(MDM_SAVE_USER.getUrl())
                    .then()
                    .extract().
                    response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return (response.as(MessageErrorUserRegistration.class));
        }));
    }

    public static void checkChangedUserData(
            UserAttributes userAttributes,
            String expectedLogin,
            String expectedDisplayName,
            String expectedMail,
            String expectedTitle,
            String expectedSnils
    ) {
        step("Проверить изменённые данные пользователя", () ->
                SoftAssertions.assertSoftly(softly -> {

                    softly.assertThat(userAttributes.getUid())
                            .as("Проверить логин пользователя")
                            .isEqualTo(expectedLogin);

                    softly.assertThat(userAttributes.getDisplayName())
                            .as("Проверить отображаемое ФИО")
                            .isEqualTo(expectedDisplayName);

                    softly.assertThat(userAttributes.getCn())
                            .as("Проверить CN пользователя")
                            .isEqualTo(expectedDisplayName);

                    softly.assertThat(userAttributes.getSn())
                            .as("Проверить SN пользователя")
                            .isEqualTo(expectedDisplayName);

                    softly.assertThat(userAttributes.getGivenName())
                            .as("Проверить GivenName пользователя")
                            .isEqualTo(expectedDisplayName);

                    softly.assertThat(userAttributes.getTitle())
                            .as("Проверить место работы пользователя")
                            .isEqualTo(expectedTitle);

                    softly.assertThat(userAttributes.getSnils())
                            .as("Проверить СНИЛС пользователя")
                            .isEqualTo(expectedSnils);

                    softly.assertThat(userAttributes.getMail())
                            .as("Проверить эл. почту пользователя")
                            .isEqualTo(expectedMail);
                }));
    }

    public static void checkUserData(
            UserAttributes userAttributes,
            String expectedLogin,
            String expectedDisplayName,
            String expectedMail,
            String expectedTitle,
            String expectedSnils,
            String expectedTelephone,
            String expectedOrganization
    ) {
        step("Проверить данные пользователя", () ->
                SoftAssertions.assertSoftly(softly -> {

                    softly.assertThat(userAttributes.getUid())
                            .as("Проверить логин пользователя")
                            .isEqualTo(expectedLogin);

                    softly.assertThat(userAttributes.getDisplayName())
                            .as("Проверить отображаемое ФИО")
                            .isEqualTo(expectedDisplayName);

                    softly.assertThat(userAttributes.getCn())
                            .as("Проверить CN пользователя")
                            .isEqualTo(expectedDisplayName);

                    softly.assertThat(userAttributes.getSn())
                            .as("Проверить SN пользователя")
                            .isEqualTo(expectedDisplayName);

                    softly.assertThat(userAttributes.getGivenName())
                            .as("Проверить GivenName пользователя")
                            .isEqualTo(expectedDisplayName);

                    softly.assertThat(userAttributes.getTitle())
                            .as("Проверить место работы пользователя")
                            .isEqualTo(expectedTitle);

                    softly.assertThat(userAttributes.getSnils())
                            .as("Проверить СНИЛС пользователя")
                            .isEqualTo(expectedSnils);

                    softly.assertThat(userAttributes.getMail())
                            .as("Проверить эл. почту пользователя")
                            .isEqualTo(expectedMail);

                    softly.assertThat(userAttributes.getTelephoneNumber())
                            .as("Проверить телефон пользователя")
                            .isEqualTo(expectedTelephone);

                    softly.assertThat(userAttributes.getDn())
                            .as("Проверить DN пользователя")
                            .contains(expectedLogin, expectedOrganization);

                    softly.assertThat(userAttributes.getFullDn())
                            .as("Проверить полный DN пользователя")
                            .contains(expectedLogin, expectedOrganization);

                    softly.assertThat(userAttributes.isDeleted())
                            .as("Проверить, что пользователь не удалён")
                            .isFalse();

                    softly.assertThat(userAttributes.isLock())
                            .as("Проверить, что пользователь не заблокирован")
                            .isFalse();

                    softly.assertThat(userAttributes.getLockString())
                            .as("Проверить строковый статус блокировки")
                            .isEqualTo("FALSE");

                    softly.assertThat(userAttributes.getGroups())
                            .as("Проверить, что группы пользователя пустые")
                            .isEmpty();
                }));
    }

    public static void getListsOfRolesToGrantAccessRights(String roleName, int httpStatusCode) {
        step("Получить списки ролей для предоставления прав доступа", () -> {
            Response response = givenServiceUser()
                    .get(REQUEST_AVAILLABLEFOR_TS_ROLES_LIST.getUrl() + roleName)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static void checkCnGroupsUser(List<UserGroups> groupsList, String expectedGroupsCn) {
        step("Проверить соответствие группы в ответе ожидаемой группе доступа " + expectedGroupsCn, () -> {
            String actualGroups = groupsList.get(0).getCn();
            assertThat(actualGroups)
                    .as("Ожидаемая группа доступа - %s, фактическая - %s", expectedGroupsCn, actualGroups)
                    .isEqualTo(expectedGroupsCn);
        });
    }

    public static void checkAddGroupsUser(UserAccountGroups userGroup, String expectedCn, String expectedGroupsUser) {
        step("Проверить, что пользователю " + expectedCn + " назначены права " + expectedGroupsUser, () -> {
            String actualCn = userGroup.getCn();
            assertThat(actualCn)
                    .as("Ожидаемое значение CN: %s, фактическое значение CN: %s", expectedCn, actualCn)
                    .isEqualTo(expectedCn);
            UserGroups actualGroupsUser = userGroup.getGroups()[1];
            assertThat(actualGroupsUser.getCn())
                    .as("Ожидаемое значение : %s, фактическое значение DN: %s", expectedGroupsUser, actualGroupsUser.getCn())
                    .isEqualTo(expectedGroupsUser);
        });
    }

    public static void checkRemoveGroupsUser(UserAccountGroups userGroup, String expectedCn, String expectedGroupsUser) {
        step("Проверить, что c пользователя " + expectedCn + " была снята группа доступа " + expectedGroupsUser, () -> {
            String actualCn = userGroup.getCn();
            assertThat(actualCn)
                    .as("Ожидаемое значение CN: %s, фактическое значение CN: %s", expectedCn, actualCn)
                    .isEqualTo(expectedCn);
            UserGroups actualGroupsUser = userGroup.getGroups()[0];
            assertThat(actualGroupsUser.getCn())
                    .as("Ожидаемое значение : %s, фактическое значение DN: %s", expectedGroupsUser, actualGroupsUser.getCn())
                    .isEqualTo(expectedGroupsUser);
        });
    }


    public static void checkRegisterWithRequiredFieldEmail(MessageErrorUserRegistration emailList, String expectedEmail) {
        step("Проверить наличие ожидаемого сообщения об ошибке: " + expectedEmail, () -> {
            List<String> actualEmail = emailList.getUserMessages();
            assertThat(actualEmail)
                    .as("Ожидаемое сообщение: %s, фактическое сообщение: %s", expectedEmail, actualEmail)
                    .contains(expectedEmail);
        });
    }

    public static void checkRegisterWithRequiredFieldFio(MessageErrorUserRegistration fio, String expectedFio) {
        step("Проверить наличие ожидаемого сообщения об ошибке: " + expectedFio, () -> {
            List<String> actualFio = fio.getUserMessages();
            assertThat(actualFio)
                    .as("Ожидаемое сообщение: %s, фактическое сообщение: %s", expectedFio, actualFio)
                    .contains(expectedFio);
        });
    }

    public static void checkRegisterWithRequiredFieldSnils(MessageErrorUserRegistration snils, String expectedSnils) {
        step("Проверить наличие ожидаемого сообщения об ошибке: " + expectedSnils, () -> {
            List<String> actualSnils = snils.getUserMessages();
            assertThat(actualSnils)
                    .as("Ожидаемое сообщение: %s, фактическое сообщение: %s", expectedSnils, actualSnils)
                    .contains(expectedSnils);
        });
    }

    public static void checkRegisterWithRequiredFieldJob(MessageErrorUserRegistration job, String expectedJob) {
        step("Проверить наличие ожидаемого сообщения об ошибке: " + expectedJob, () -> {
            List<String> actualJob = job.getUserMessages();
            assertThat(actualJob)
                    .as("Ожидаемое сообщение: %s, фактическое сообщение: %s", expectedJob, actualJob)
                    .contains(expectedJob);
        });
    }

    public static void checkRegisterWithRequiredFieldPhone(MessageErrorUserRegistration phone, String expectedPhone) {
        step("Проверить наличие ожидаемого сообщения об ошибке: " + expectedPhone, () -> {
            List<String> actualPhone = phone.getUserMessages();
            assertThat(actualPhone)
                    .as("Ожидаемое сообщение: %s, фактическое сообщение: %s", expectedPhone, actualPhone)
                    .contains(expectedPhone);
        });
    }

    public static void checkRegisterWithRequiredFieldUid(MessageErrorUserRegistration uid, String expectedUid) {
        step("Проверить наличие ожидаемого сообщения об ошибке: " + expectedUid, () -> {
            List<String> actualUid = uid.getUserMessages();
            assertThat(actualUid)
                    .as("Ожидаемое сообщение: %s, фактическое сообщение: %s", expectedUid, actualUid)
                    .contains(expectedUid);
        });
    }

    public static void checkRegisterWithRequiredField(MessageErrorUserRegistration messageList, String expectedMessage) {
        step("Проверить наличие ожидаемого сообщения об ошибке: " + expectedMessage, () -> {
            List<String> actualMessages = messageList.getUserMessages();
            assertThat(actualMessages)
                    .as("Ожидаемое сообщение: %s, фактические сообщения: %s", expectedMessage, actualMessages)
                    .contains(expectedMessage);
        });
    }

    public static MdmListItem[] checkMinimumNumberOfUsers(int httpStatusCode) throws IOException {
        String requestMessage = readStringFromFile("filesForTests/mdm/requestBody/requestBody.json");
        return step("Проверить минимальное количество пользователей", () -> {
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(MDM_FIND_USERS_MIN.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(MdmListItem[].class);
        });
    }

    public static void checkLdap(MdmListItem[] actualRolesProfiles, String expectedRolesProfilesJson) {
        step("Проверить, что тело ответа содержит ожидаемую модель дынных профиля" + expectedRolesProfilesJson, () -> {
            List<MdmListItem> expectedRolesProfiles = jsonStringToListObjects(expectedRolesProfilesJson, MdmListItem.class);
            assertThat(actualRolesProfiles)
                    .as("Ожидаемая модель - %s, фактическая модель - %s", expectedRolesProfiles, actualRolesProfiles)
                    .containsExactlyElementsOf(expectedRolesProfiles);
        });
    }

    public static Response getTheHistoryOfChangesToAUserProfileByTheirLogin(String login, String ASC, int httpStatusCode) {
        return step("Получить историю изменений профиля пользователя по его логину", () -> {
            Response response = givenServiceUser()
                    .get(USERPROFILE_LOG_BY_LOGIN.getUrl() + login + "/" + ASC)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    @Step("Проверить, что в ответе содержится сообщение 'Документ не найден'")
    public static void assertDocumentNotFoundMessagePresent(Response response) {
        JsonPath jsonPath = response.jsonPath();
        List<String> userMessages = jsonPath.getList("userMessages");

        assertThat(userMessages)
                .as("Ответ должен содержать список сообщений 'userMessages'")
                .isNotNull();

        assertThat(userMessages)
                .as("Ожидается сообщение 'Документ не найден'")
                .anySatisfy(msg -> assertThat(msg)
                        .as("Текст сообщения")
                        .contains("Документ не найден"));
    }

    public static Response updateDocumentData(String id, int httpStatusCode) {
        return step("Обновить данные документа", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("USERPROFILE_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(USERPROFILE_ID.getUrl() + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheDocumentDataIsBeingUpdatedPut(String expectedResponse, Response response) {
        step("Проверить, что происходит обновление данных документа через PUT", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.getBody().asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response updateDocumentDataPatch(String id, int httpStatusCode) {
        return step("Обновить данные документа через PATCH", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("USERPROFILE_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(USERPROFILE_ID.getUrl() + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheDocumentDataIsBeingUpdatedPatch(String expectedResponse, Response response) {
        step("Проверить, что происходит обновление данных документа через PATCH", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.getBody().asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeUserprofileViaJsonPatchPartialPatch
            (String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"USERPROFILE\" через JSON Patch (частичное) PATCH", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("USERPROFILE_CRUD_PATCH_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(USERPROFILE_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeUserprofileViaJsonPatchPartialPatchWithADifferentDepartmentCodeParameter
            (String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"USERPROFILE\" через JSON Patch (частичное) PATCH с другим пареметром departmentCode", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("USERPROFILE_CRUD_PATCH_ID_REQUEST_DEPARTAMENTCODE"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(USERPROFILE_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheGivenTypeUserprofileViaJsonPatchPartialPut
            (String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа USERPROFILE через метод PUT c изменённым departmentCode \"KRLB\"", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("USERPROFILE_CRUD_PATCH_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .put(USERPROFILE_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeUserprofileViaJsonPatchPartialPutWithADifferentDepartmentCodeParameter
            (String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа USERPROFILE через метод PUT c изменённым departmentCode \"KRLB!\"", () -> {
            String requestBody = readStringFromFile(getDocumentValue("USERPROFILE_CRUD_PATCH_ID_REQUEST_DEPARTAMENTCODE"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(USERPROFILE_CRUD_PATCH_ID.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentOfSpecifiedTypeUserprofileFull(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа \"USERPROFILE\" (полное)", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true&skipUnchanged=false", USERPROFILE_CRUD_UPDATE_ID.getUrl(), anyDocumentTypeCode, id);
            String requestBody = readStringFromFile(getDocumentValue("USERPROFILE_CRUD_UPDATE_ID_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentOfSpecifiedTypeUserprofileFullDepartmentCode(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа \"USERPROFILE\" (полное) c изменнённым параметром departmentCode", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true&skipUnchanged=false", USERPROFILE_CRUD_UPDATE_ID.getUrl(), anyDocumentTypeCode, id);
            String requestBody = readStringFromFile(getDocumentValue("USERPROFILE_CRUD_UPDATE_ID_REQUEST_CODE"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchForDocumentsOfTheSpecifiedTypeUserprofileByJsonNodes(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Поиск документов заданного типа \"USERPROFILE\" по узлам JSON", () -> {
            String requestBody = readStringFromFile(getDocumentValue("USERPROFILE_CRUD_FIND_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(USERPROFILE_CRUD_FIND.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDescriptionAllTypesOfDocumentsUserprofile (int httpStatusCode) {
        return step("Получить описание всех типов документов \"USERPROFILE\" по сервису \"USERPROFILE\"", () -> {
            Response response = givenServiceUser()
                    .get(USERPROFILE_DOCUMENT_TYPES_ALL.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });


    }

    public static Response getDescriptionOfDocumentTypeUserprofile(int httpStatusCode) {
        return step("Получить описание типа документа \"USERPROFILE\" по сервису \"USERPROFILE\"", () -> {
            Response response = givenServiceUser()
                    .get(USERPROFILE_DOCUMENT_TYPES_USERPROFILE.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getLogEntriesOfDocumentVirtualEntityOfTypeUserprofile(String anyDocumentTypeCode, String docId,
                                                                                 String sort, int httpStatusCode) {
        return step("Получить записи лога документа/виртуальной сущности типа \"USERPROFILE\"", () -> {
            String url = String.format("%s%s/%s/%s/", USERPROFILE_LOG_DOC_ID.getUrl(), docId, anyDocumentTypeCode, sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getLogEntriesOfDocumentAndVirtualEntitiesWithTheSameIdUser(String docId,
                                                                                      String sort, int httpStatusCode) {
        return step("Получить записи лога документа и виртуальных сущностей с тем же идентификатором в userprofile", () -> {
            String url = String.format("%s%s/%s/%s/", USERPROFILE_LOG_DOC_ID.getUrl(), docId, "allTypes", sort);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDocumentsOfTheSpecifiedTypeUserprofileByArrayOfIdentifiers(String anyDocumentTypeCode,
                                                                                       int httpStatusCode) {
        return step("Получить документы заданного типа \"USERPROFILE\" по массиву идентификаторов", () -> {
            String url = String.format("%s%s/", USERPROFILE_CRUD_FETCH.getUrl(), anyDocumentTypeCode);
            String requestBody = readStringFromFile(getDocumentValue("USERPROFILE_CRUD_FETCH_REQUEST"));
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

    public static Response getDocumentsOfTheSpecifiedTypeUserprofileByIdentifier(String anyDocumentTypeCode, String id,
                                                                                 int httpStatusCode) {
        return step("Получить документы заданного типа \"USERPROFILE\" по идентификатору", () -> {
            String url = String.format("%s%s/%s/", USERPROFILE_CRUD_FETCH.getUrl(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDocumentByUserLogin(String login, int httpStatusCode) {
        return step("Получить документ по логину пользователя", () -> {
            String url = String.format("%s%s/", USERPROFILE_BY_LOGIN.getUrl(), login);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getUserprofileDocument(String id, int httpStatusCode) {
        return step("Получить документ USERPROFILE", () -> {
            String url = String.format("%s/%s/", USERPROFILE_USERPROFILE_ID.getUrl(), id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getTheNumberOfDocumentsOfTheSpecifiedTypeUserprofile(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов заданного типа \"USERPROFILE\"", () -> {
            String url = String.format("%s/%s/", USERPROFILE_CRUD_COUNT.getUrl(), anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeReceiveTheNumberOfDocumentsOfTheSpecifiedTypeUserprofile(Response response) {
        step("Проверить, что получаем общее количество количество документов заданного типа \"USERPROFILE\" на текущий день", () -> {
            assertThat(response)
                    .as("В ответе должно приходить числовое значение")
                    .isNotNull();
        });
    }
    public static Response getFullDetailsOfDocumentVirtualEntityLogEntryInUserprofile(String logId, int httpStatusCode) {
        return step("Получить полную информацию записи лога документа в USERPROFILE", () -> {
            String url = String.format("%s/%s/", USERPROFILE_LOG_ROW.getUrl(), logId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response getPageByPageDocumentsOfTheSpecifiedTypeUserprofile(String anyDocumentTypeCode, String pageNum,
                                                                               String pageSize, int httpStatusCode) {
        return step("Получить постраничные документы заданного типа \"USERPROFILE\"", () -> {
            String url = String.format("%s/%s/", USERPROFILE_CRUD_FETCH.getUrl(), anyDocumentTypeCode + "/pageNum/" + pageNum + "/pageSize/" + pageSize);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getSignsOfNotificationSending(List<String> loginList, int httpStatusCode) {
        return step("Получить признаки рассылки уведомлений на пользователей", () -> {
            String url = String.format("%sloginList=%s", USERPROFILE_USERPROFILE_SEND_MAIL.getUrl(), String.join(",", loginList));
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}


