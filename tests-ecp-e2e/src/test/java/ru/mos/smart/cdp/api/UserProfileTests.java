package ru.mos.smart.cdp.api;

import api.steps.cdp.userProfile.UserProfileSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.mdm.MdmList.MdmListItem;
import models.cdp.profileUser.UserAccountGroups;
import models.cdp.profileUser.UserAttributes;
import models.cdp.profileUser.UserData;
import models.cdp.profileUser.UserGroups;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Arrays;

import static api.steps.cdp.userProfile.UserProfileSteps.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.UserLoader.getUserLogin;
import static org.apache.http.HttpStatus.SC_OK;
import static pages.cdp.UserPage.*;
import static utils.AssertionUtils.JsonAssertions.checkJsonBlockEquality;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.FileUtils.readStringFromFile;
import static utils.ProfileMessage.*;
import static utils.SoftAssertUtils.assertAll;


@Epic("OASI")
@Feature("CDP")
@Story("USERPROFILE")
public class UserProfileTests {

    UserData userData = new UserData();
    String displayName = userData.getDisplayName();
    String mail = userData.getEmail();
    String job = userData.getJob();
    String snils = userData.getSnils();
    String telephone = userData.getTelephone();

    String userLogin = getUserLogin(74);
    String user_dn = getDocumentValue("MDM_EDIT_DATA_USER_ENDPOINT");


    @Test
    @Comment(description = "Слетели права на стейдже, в работе")
    @AllureId("21154")
    @Owner("Soldatov")
    @Layer("api")
    @DisplayName("Изменить данные в профиле пользователя")
    @Description("Проверить, что в профиле пользователя отображаются измененные данные")
    @Tags({@Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("positive"), @Tag("platform"),
            @Tag("userprofile")})
    void checkChangedDataInUserProfile() {
        UserAttributes changedUserData = new UserAttributes()
                .setDn(user_dn)
                .setUid(userLogin)
                .setDisplayName(displayName)
                .setCn(displayName)
                .setGivenName(displayName)
                .setSn(displayName)
                .setTitle(job)
                .setSnils(snils)
                .setMail(mail)
                .setTelephoneNumber(telephone);
        changeUserInformationInProfile(changedUserData, SC_OK);
        UserAttributes userAttributes = requestUserInfo(userLogin, SC_OK);
        checkChangedUserData(
                userAttributes,
                userLogin,
                displayName,
                mail,
                job,
                snils
        );
    }

    @Test
    @AllureId("20084")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("ldap"), @Tag("mdm"), @Tag("userprofile")})
    @DisplayName("Группы доступа")
    @Description("Проверить, что отображается список групп")
    void checkDisplayUserGroups() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("GET_GROUPS_FROM_LDAP_RESPONSE"));
        Response groupsResponse = getListUserGroups(SC_OK);
        checkJsonBlockEquality("Проверить, что отображается список групп", expectedResponse, groupsResponse,
                "cn",
                "USERS_EDIT");
    }

    @Test
    @Comment(description = "Слетели права на стейдже, в работе")
    @AllureId("21653")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("user"), @Tag("platform"),
            @Tag("auth"), @Tag("userprofile"), @Tag("gateway"), @Tag("ldap"), @Tag("block")})
    @DisplayName("Заблокировать аккаунт пользователя")
    @Description("Проверить блокировку аккаунта пользователя")
    void checkBlockUserTest() {
        String user = "block_test_user";
        final String BLOCKED_USER_DN = "uid=block_test_user,ou=Кронверк Лаб,ou=Подрядные организации,ou=Пользователи";
        UserAttributes blockedUser = new UserAttributes()
                .setDn(BLOCKED_USER_DN)
                .setLockCode(LOCK_CODE);
        UserProfileSteps.blockUserAccount(blockedUser, SC_OK);
        UserAttributes blockUserInfo = requestUserInfo(user, SC_OK);
        checkAccountState(blockUserInfo, true);
        checkMessageBlockAccountUser(blockUserInfo, "Учетная запись заблокирована");
        UserAttributes unblockUser = new UserAttributes()
                .setDn(BLOCKED_USER_DN);
        unblockUserAccount(unblockUser, SC_OK);
        UserAttributes unblockUserInfo = requestUserInfo(user, SC_OK);
        checkAccountState(unblockUserInfo, false);
    }

    @Test
    @AllureId("20366")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("user"), @Tag("auth"),
            @Tag("userprofile"), @Tag("gateway"), @Tag("ldap"), @Tag("unlock"), @Tag("platform")})
    @DisplayName("Назначить и снять группы доступа пользователю")
    @Description("Проверить, что пользователю можно назначить группу доступа и потом снять данную группу доступа")
    void checkAddUserGroup() {
        UserGroups group = new UserGroups()
                .setCn("DEMO_VIEW")
                .setDn(USER_GROUP);
        UserAccountGroups expectedAddUserGroup = new UserAccountGroups()
                .setDn(USER_LOGIN)
                .setGroups(new UserGroups[]{group});
        addGroupUser(expectedAddUserGroup, SC_OK);
        UserAccountGroups getUserGroup = new UserAccountGroups()
                .setDn(USER_LOGIN);
        UserAccountGroups userAddGroup = getUserGroups(getUserGroup, SC_OK);
        checkAddGroupsUser(userAddGroup, "Тестовая учетная запись для блокировки и разблокировки пользователя", "DEMO_VIEW");

        UserAccountGroups expectedRemoveUserGroup = new UserAccountGroups()
                .setDn(USER_LOGIN)
                .setGroups(new UserGroups[]{});
        removeGroupUser(expectedRemoveUserGroup, SC_OK);
    }

    @Test
    @AllureId("20519")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("auth"), @Tag("preprod"), @Tag("prod"), @Tag("user"), @Tag("auth"), @Tag("userprofile"), @Tag("gateway")})
    @DisplayName("Получить актуальные данные из карточки пользователя")
    @Description("Проверить, что в ответе отдаются данные пользователя из карточки")
    void userForAuthServer() {
        UserAttributes user = getUserProfileInfo(SC_OK);
        verifyAccountName(user, "serviceuser_autotest");
    }

    @Test
    @AllureId("19886")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("ldap"), @Tag("preprod"), @Tag("prod"),
            @Tag("user"), @Tag("platform"), @Tag("auth"), @Tag("userprofile"), @Tag("gateway")})
    @DisplayName("Получить данные сервиса пользователей по параметрам")
    @Description("Проверить, что получаем данные пользователей сервиса по параметрам")
    void getUserServiceDataByParameters() throws IOException {
        String expectedResponse = readStringFromFile("filesForTests/mdm/responseBody/responseBody.json");
        MdmListItem[] mdmListItems = checkMinimumNumberOfUsers(SC_OK);
        checkLdap(mdmListItems, expectedResponse);
    }

    @Test
    @AllureId("23522")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("positive"), @Tag("ldap"), @Tag("userprofile"), @Tag("platform"), @Tag("flaky")})
    @DisplayName("Переместить пользователя в другую организацию через редактирование")
    @Description("Проверить, что происходит осуществление перевода пользователя в другую организацию, " +
            "новая организация отображается в карточке пользователя")
    void checkUserOrganizationChange() {
        String userLogin = getUserLogin(24);
        String userDnKrlb = "uid=prava_test_user,ou=Кронверк Лаб,ou=Подрядные организации,ou=Пользователи";
        String userDnN = "uid=prava_test_user,ou=NewOrg,ou=Организация,ou=Пользователи";
        String organizationKrlb = "ou=Кронверк Лаб,ou=Подрядные организации,ou=Пользователи";
        String organizationN = "ou=NewOrg,ou=Организация,ou=Пользователи";

        UserAttributes changedUserData = new UserAttributes()
                .setDn(userDnN)
                .setOrgDn(organizationN);
        changeUserInformationInProfile(changedUserData, SC_OK);
        UserAttributes userAttributes = requestUserInfo(userLogin, SC_OK);

    }

    @Test
    @AllureId("19845")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Получить историю изменений профиля пользователя по его логину")
    @Description("Проверить, что происходит получение истории изменений профиля пользователя по его логину")
    void getTheHistoryOfChangesToAUserProfileByTheirLogin() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("USERPROFILE_LOG_BY_LOGIN"));
        Response response = UserProfileSteps
                .getTheHistoryOfChangesToAUserProfileByTheirLogin("test_regression", "ASC", SC_OK);
        checkJsonEquality("Проверить, что происходит получение истории изменений профиля пользователя по его логину",
                expectedResponse, response);
    }

    @Test
    @AllureId("24560")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа через PUT")
    @Description("Проверить, что происходит обновление данных документа через PUT")
    void updateDocumentDataPut() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("USERPROFILE_ID_RESPONSE"));
        Response response = updateDocumentData(getDocumentValue("USERPROFILE_ID"), SC_OK);
        checkThatTheDocumentDataIsBeingUpdatedPut(expectedResponse, response);
    }

    @Test
    @AllureId("24561")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа через PATCH")
    @Description("Проверить, что происходит обновление данных документа через PATCH")
    void updateDocumentDataPatch() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("USERPROFILE_ID_RESPONSE"));
        Response response = UserProfileSteps.updateDocumentDataPatch(getDocumentValue("USERPROFILE_ID"), SC_OK);
        checkThatTheDocumentDataIsBeingUpdatedPatch(expectedResponse, response);
    }

    @Test
    @AllureId("24537")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа \"USERPROFILE\" через JSON Patch (частичное) PATCH")
    @Description("Проверить, что обновляются данные документа заданного типа \"USERPROFILE\" через JSON Patch (частичное) PATCH")
    void updateDocumentDataOfTheSpecifiedTypeUserprofileViaJsonPatchPartialPatch() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("USERPROFILE_CRUD_PATCH_ID_RESPONSE"));
        Response response = UserProfileSteps.updateDocumentDataOfTheSpecifiedTypeUserprofileViaJsonPatchPartialPatch
                ("USERPROFILE", getDocumentValue("USERPROFILE_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа \"USERPROFILE\"" +
                " через JSON Patch (частичное) PATCH", expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("USERPROFILE_CRUD_PATCH_ID_RESPONSE_DEPARTAMENTCODE"));
        Response responses = UserProfileSteps.updateDocumentDataOfTheSpecifiedTypeUserprofileViaJsonPatchPartialPatchWithADifferentDepartmentCodeParameter
                ("USERPROFILE", getDocumentValue("USERPROFILE_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа \"USERPROFILE\"" +
                " через JSON Patch (частичное) PATCH с другим параметром departmentCode", expectedResponses, responses);
    }

    @Test
    @AllureId("24536")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа USERPROFILE через метод PUT c изменённым departmentCode \"KRLB\"")
    @Description("Проверить, что обновляются данные документа заданного типа \"USERPROFILE\" через метод PUT c изменённым departmentCode \"KRLB\"")
    void updateDocumentDataOfTheGivenTypeUserprofileViaJsonPatchPartialPut() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("USERPROFILE_CRUD_PATCH_ID_RESPONSE"));
        Response response = UserProfileSteps.updateDocumentDataOfTheGivenTypeUserprofileViaJsonPatchPartialPut
                ("USERPROFILE", getDocumentValue("USERPROFILE_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа \"USERPROFILE\" через метод PUT c изменённым departmentCode \"KRLB\"", expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("USERPROFILE_CRUD_PATCH_ID_RESPONSE_DEPARTAMENTCODE"));
        Response responses = UserProfileSteps.
                updateDocumentDataOfTheSpecifiedTypeUserprofileViaJsonPatchPartialPutWithADifferentDepartmentCodeParameter
                        ("USERPROFILE", getDocumentValue("USERPROFILE_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа \"USERPROFILE\" через метод PUT c изменённым departmentCode \"KRLB!\"", expectedResponses, responses);
    }

    @Test
    @AllureId("24538")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Обновить документ заданного типа \"USERPROFILE\" (полное)")
    @Description("Проверить, что обновляется документ заданного типа \"USERPROFILE\" (полное)")
    void updateDocumentOfSpecifiedTypeUserprofileFull() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("USERPROFILE_CRUD_UPDATE_ID_RESPONSE"));
        Response response = UserProfileSteps.updateDocumentOfSpecifiedTypeUserprofileFull("USERPROFILE",
                getDocumentValue("USERPROFILE_CRUD_UPDATE_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляется документ заданного типа \"USERPROFILE\" (полное)",
                expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("USERPROFILE_CRUD_UPDATE_ID_RESPONSE_CODE"));
        Response responses = UserProfileSteps.updateDocumentOfSpecifiedTypeUserprofileFullDepartmentCode("USERPROFILE",
                getDocumentValue("USERPROFILE_CRUD_UPDATE_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляется документ заданного типа \"USERPROFILE\" (полное) c" +
                        " изменнённым параметром departmentCode и login",
                expectedResponses, responses);
    }

    @Test
    @AllureId("24552")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Поиск документов заданного типа \"USERPROFILE\" по узлам JSON")
    @Description("Получить поиск документов заданного типа \"USERPROFILE\" по узлам JSON")
    void searchForDocumentsOfTheSpecifiedTypeUserprofileByJsonNodes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("USERPROFILE_CRUD_FIND_RESPONSE"));
        Response response = UserProfileSteps.searchForDocumentsOfTheSpecifiedTypeUserprofileByJsonNodes("USERPROFILE", SC_OK);
        checkJsonEquality("Получить поиск документов заданного типа \"USERPROFILE\" по узлам JSON",
                expectedResponse, response);
    }

    @Test
    @AllureId("24557")
    @Owner("Kozlov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Получить описание типов документов \"USERPROFILE\" по сервису \"USERPROFILE\"")
    @Description("Проверить получение описания типов документов \"USERPROFILE\" по сервису \"USERPROFILE\"")
    void getDescriptionAllTypesOfDocumentsUserprofile() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("USERPROFILE_DOCUMENT_TYPES_ALL_RESPONSE"));
        Response response = UserProfileSteps.getDescriptionAllTypesOfDocumentsUserprofile(SC_OK);
        checkJsonEquality("Проверить получение описания типов документов \"USERPROFILE\" по сервису \"USERPROFILE\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24556")
    @Owner("Kozlov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Получить описание типа документа \"USERPROFILE\" по сервису \"USERPROFILE\"")
    @Description("Проверить получение описания типа документа \"USERPROFILE\" по сервису \"USERPROFILE\"")
    void getDescriptionOfDocumentTypeUserprofile() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("USERPROFILE_DOCUMENT_TYPES_USERPROFILE_RESPONSE"));
        Response response = UserProfileSteps.getDescriptionOfDocumentTypeUserprofile(SC_OK);
        checkJsonEquality("Проверить получение описания типа документа \"USERPROFILE\" по сервису \"USERPROFILE\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24542")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Получить записи лога документа/виртуальной сущности типа \"USERPROFILE\"")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности типа \"USERPROFILE\"")
    void getLogEntriesOfDocumentVirtualEntityOfTypeUserprofile() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("USERPROFILE_LOG_DOC_ID_RESPONSE"));
        Response response = UserProfileSteps.getLogEntriesOfDocumentVirtualEntityOfTypeUserprofile("USERPROFILE",
                getDocumentValue("USERPROFILE_ID"), "ASC", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем записи лога документа/виртуальной сущности типа \"USERPROFILE\"",
                expectedResponse,
                response,
                "id",
                getDocumentValue("USERPROFILE_LOG_DOC_ID"));
    }

    @Test
    @AllureId("24543")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Получить записи лога документа и виртуальных сущностей с тем же идентификатором в userprofile")
    @Description("Проверить, что получаем записи лога документа и виртуальных сущностей с тем же идентификатором")
    void getLogEntriesOfDocumentAndVirtualEntitiesWithTheSameIdUser() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("USERPROFILE_LOG_DOC_ID_RESPONSE"));
        Response response = UserProfileSteps.getLogEntriesOfDocumentAndVirtualEntitiesWithTheSameIdUser(getDocumentValue("USERPROFILE_ID"),
                "ASC", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем записи лога документа/виртуальной сущности типа \"USERPROFILE\"",
                expectedResponse,
                response,
                "id",
                getDocumentValue("USERPROFILE_LOG_DOC_ID"));
    }

    @Test
    @AllureId("24548")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Получить документы заданного типа \"USERPROFILE\" по массиву идентификаторов")
    @Description("Проверить, что получаем документы заданного типа \"USERPROFILE\" по массиву идентификаторов")
    void getDocumentsOfTheSpecifiedTypeUserprofileByArrayOfIdentifiers() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("USERPROFILE_CRUD_FETCH_RESPONSE"));
        Response response = UserProfileSteps.getDocumentsOfTheSpecifiedTypeUserprofileByArrayOfIdentifiers("USERPROFILE", SC_OK);
        checkJsonEquality("Проверить, что получаем документы заданного типа \"USERPROFILE\" по массиву идентификаторов",
                expectedResponse, response);
    }

    @Test
    @AllureId("24549")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Получить документы заданного типа \"USERPROFILE\" по идентификатору")
    @Description("Проверить, что получаем документы документы заданного типа \"USERPROFILE\" по идентификатору")
    void getDocumentsOfTheSpecifiedTypeUserprofileByIdentifier() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("USERPROFILE_CRUD_FETCH_ID_RESPONSE"));
        Response response = UserProfileSteps.getDocumentsOfTheSpecifiedTypeUserprofileByIdentifier("USERPROFILE",
                getDocumentValue("USERPROFILE_CRUD_FETCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем документы документы заданного типа \"USERPROFILE\" по идентификатору",
                expectedResponse, response);
    }

    @Test
    @AllureId("24562")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Получить документ по логину пользователя")
    @Description("Проверить, что получаем документ по логину пользователя")
    void getDocumentByUserLogin() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("USERPROFILE_BY_LOGIN_RESPONSE"));
        Response response = UserProfileSteps.getDocumentByUserLogin("cdp-test1", SC_OK);
        checkJsonEquality("Проверить, что получаем документ по логину пользователя",
                expectedResponse, response);
    }

    @Test
    @AllureId("24559")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Получить документ USERPROFILE")
    @Description("Проверить, что получаем документ USERPROFILE")
    void getUserprofileDocument() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("USERPROFILE_USERPROFILE_ID_RESPONSE"));
        Response response = UserProfileSteps.getUserprofileDocument(getDocumentValue("USERPROFILE_USERPROFILE_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем документ USERPROFILE",
                expectedResponse, response);
    }

    @Test
    @AllureId("24547")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Получить общее количество документов заданного типа \"USERPROFILE\"")
    @Description("Проверить, что получаем общее количество количество документов заданного типа \"USERPROFILE\" на текущий день")
    void getTheNumberOfDocumentsOfTheSpecifiedTypeUserprofile() {
        Response response = UserProfileSteps.getTheNumberOfDocumentsOfTheSpecifiedTypeUserprofile("USERPROFILE", SC_OK);
        UserProfileSteps.verifyThatWeReceiveTheNumberOfDocumentsOfTheSpecifiedTypeUserprofile(response);
    }

    @Test
    @AllureId("24546")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Получить полную информацию записи лога документа в USERPROFILE")
    @Description("Проверить, что получаем полную информацию записи лога документа в USERPROFILE")
    void getFullDetailsOfDocumentVirtualEntityLogEntryInUserprofile() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("USERPROFILE_LOG_ROW_RESPONSE"));
        Response response = UserProfileSteps.getFullDetailsOfDocumentVirtualEntityLogEntryInUserprofile(getDocumentValue("USERPROFILE_LOG_DOC_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем полную информацию записи лога документа в USERPROFILE",
                expectedResponse, response);
    }

    @Test
    @AllureId("24550")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Получить постраничные документы заданного типа \"USERPROFILE\"")
    @Description("Проверить, что получаем постраничные документы заданного типа \"USERPROFILE\"")
    void getPageByPageDocumentsOfTheSpecifiedTypeUserprofile() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("USERPROFILE_CRUD_FETCH_ID_SIZE_RESPONSE"));
        Response response = UserProfileSteps.getPageByPageDocumentsOfTheSpecifiedTypeUserprofile("USERPROFILE",
                "1", "16", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем постраничные документы заданного типа \"USERPROFILE\"",
                expectedResponse,
                response,
                "id",
                getDocumentValue("USERPROFILE_CRUD_FETCH_ID_SIZE"));
    }

    @Test
    @AllureId("24567")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("positive"), @Tag("cdp"), @Tag("userprofile"),
            @Tag("platform")})
    @DisplayName("Получить признаки рассылки уведомлений на пользователей")
    @Description("Проверить, что получаем признаки рассылки уведомлений на пользователей \"prava_test_user\", \"serviceuser_autotest\"")
    void getSignsOfNotificationSending() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("USERPROFILE_USERPROFILE_SEND_MAIL_RESPONSE"));
        Response response = UserProfileSteps.getSignsOfNotificationSending(Arrays.asList("prava_test_user", "serviceuser_autotest"), SC_OK);
        checkJsonEquality("Проверить, что получаем признаки рассылки уведомлений на пользователей \"prava_test_user\", \"serviceuser_autotest\"",
                expectedResponse, response);
    }
}