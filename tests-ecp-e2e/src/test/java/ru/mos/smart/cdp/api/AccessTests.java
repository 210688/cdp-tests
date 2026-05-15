package ru.mos.smart.cdp.api;

import api.steps.cdp.access.AccessSteps;
import helpers.junit.annotations.*;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.access.AccessFolderRequestRoot;
import models.cdp.access.RolesList.RolesListItem;
import models.cdp.access.UserProfile.UserProfileItem;
import models.cdp.dssign.DssignData;
import models.cdp.erknm.ErknmData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static api.steps.cdp.access.AccessSteps.*;
import static api.steps.cdp.dssign.DssSignApiSteps.requestMethodPostNotSupported;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.*;
import static utils.AssertionUtils.JsonAssertions.checkJsonBlockEquality;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.ErrorMessage.POST_NOT_SUPPORTED;
import static utils.ErrorMessage.PUT_NOT_SUPPORTED;
import static utils.ErrorMessageApi.*;
import static utils.FileUtils.readStringFromFile;
import static utils.SoftAssertUtils.assertAll;


@Epic("OASI")
@Feature("CDP")
@Story("ACCESS")
public class AccessTests {
    @Test
    @AllureId("20197")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"), @Tag("platform"),
            @Tag("miss"), @Tag("ci")})
    @DisplayName("Получить список пользователей для предоставления прав доступа")
    @Description("Проверить, что в ответе приходит JSON cо списком данных пользователей, содержащих часть фамилии которая была отправлена в запросе")
    void getListUsersToGrantAccess() {
        UserProfileItem[] userProfiles = getUserGrantAccessRight("Тестовая", SC_OK);
        checkUserInList(userProfiles,
                "test_generate",
                "897AS@krlb.ru",
                "Кронверк Лаб",
                "Тестовая для автотестов генерации пароля");
        assertAll();
    }

    @Test
    @AllureId("32829")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"), @Tag("platform")})
    @DisplayName("Получить список пользователей для предоставления прав доступа с несуществующем fio")
    @Description("Проверить, что в ответе не находит пользователя с логином \"test_generate\"")
    void getListOfUsersToGrantAccessRightsWithNonExistentFullName() {
        UserProfileItem[] userProfiles = getListOfUsersToGrantAccessRightsWithNonExistentFullNames("Тестовая!", SC_OK);
        checkEmptyArrayFromServer(userProfiles);
    }

    @Test
    @AllureId("32842")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"), @Tag("platform"), @Tag("ci")})
    @DisplayName("Получить список пользователей для предоставления прав доступа с методом post")
    @Description("Проверить, что в ответе с методом post приходит 500 статус кода")
    void getListOfUsersToGrantAccessRightsToWithThePostMethod() {
        DssignData errorMessage = AccessSteps.getListOfUsersToGrantAccessRightsToWithThePostMethod("Тестовая", SC_INTERNAL_SERVER_ERROR);
        requestMethodPostNotSupported(errorMessage, POST_NOT_SUPPORTED.content);

    }

    @Test
    @AllureId("32830")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"), @Tag("platform")})
    @DisplayName("Получить список пользователей для предоставления прав доступа с пустым полем")
    @Description("Проверить, что в ответе не находит пользователя с пустым полем")
    void getListOfUsersToGrantAccessRightsWithAnEmptyField() throws IOException {
        String expectedHtml = readStringFromFile(getDocumentValue("USER_LIST_FIELD"));
        Response response = getListOfUsersToGrantAccessRightsWithAnEmptyFields(SC_NOT_FOUND);
        AccessSteps.checkHtml404Response(expectedHtml, response);
    }

    @Test
    @Comment(description = "Получение списка пользователей")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("21192")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"), @Tag("onlyStageAndPreprod"),})
    @DisplayName("Получить списки пользователей для предоставления прав доступа для несуществующего пользователя")
    @Description("Проверить, что при запросе списка пользователей с несуществующей фамилией, приходит пустой массив от сервера")
    void getNonExistentUserList() {
        UserProfileItem[] userProfiles = getUserGrantAccessRight("Пржевальский", SC_OK);
        checkEmptyArrayFromServer(userProfiles);
    }

    @Test
    @AllureId("22212")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить списки ролей для предоставления прав доступа")
    @Description("Проверить, что в ответе приходит JSON cо списком имен ролей, содержащих часть роли которая была отправлена в запросе")
    void getListsOfRolesToGrantAccessRights() {
        RolesListItem[] listRoles = getListsOfRoles("Район", SC_OK);
        checkRolesInList(listRoles, "Мой район - Гость по планам работ", "MYDISTRICT_GUEST_MP");
    }

    @Test
    @AllureId("32840")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить списки ролей для предоставления прав доступа с несуществующей ролью")
    @Description("Проверить, что в ответе приходит пустой массив")
    void getListsOfRolesToGrantAccessRightsToNonExistentRoles() {
        RolesListItem[] listRoles = getListsOfRolesToGrantAccessRightsToNonExistentRole("Район!", SC_OK);
        checkThatTheResponseContainsAnEmptyArray(listRoles);
    }

    @Test
    @AllureId("32843")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить списки ролей для предоставления прав доступа с методом put")
    @Description("Проверить, что в ответе c методом put приходит 500 статус кода")
    void getListsOfRolesToGrantAccessRightsWithThePutMethod() {
        DssignData errorMessage = AccessSteps.getListsOfRolesToGrantAccessRightsWithThePutMethod("Район", SC_INTERNAL_SERVER_ERROR);
        requestMethodPostNotSupported(errorMessage, PUT_NOT_SUPPORTED.content);

    }

    @Test
    @AllureId("32841")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить списки ролей для предоставления прав доступа с пустым полем")
    @Description("Проверить, что в ответе не находит роль с пустым полем")
    void getListsOfRolesToGrantAccessRightsWithAnEmptyField() throws IOException {
        String expectedHtml = readStringFromFile(getDocumentValue("USER_LIST_FIELD"));
        Response listRoles = AccessSteps.getListsOfRolesToGrantAccessRightsWithAnEmptyField(SC_NOT_FOUND);
        AccessSteps.checkHtml404Response(expectedHtml, listRoles);

    }

    @Test
    @AllureId("24583")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа \"REQUEST\" через JSON Patch (частичное) через PUT")
    @Description("Проверить, что обновляются данные документа заданного типа со значением true с JSON Patch (частичное) через PUT")
    @ResourceValidation
    void updateDocumentDataOfAGivenTypeViaJsonPatchPartialViaPut() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_RESPONSE_TRUE"));
        Response response = updateDocumentDataOfAGivenTypeViaJsonPatchPartialViaPutTrue("REQUEST",
                getDocumentValue("ACCESS_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа со значением true с" +
                        " JSON Patch (частичное) через PUT",
                expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_RESPONSE_FALSE"));
        Response responses = updateDocumentDataOfAGivenTypeViaJsonPatchPartialViaPutFalse("REQUEST",
                getDocumentValue("ACCESS_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа со значением false с" +
                        " JSON Patch (частичное) через PUT",
                expectedResponses, responses);
    }

    @Test
    @AllureId("24585")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Обновить данные документа заданного типа \"REQUEST\" через JSON Patch (частичное) PATCH")
    @Description("Проверить, что обновляются данные документа заданного типа \"REQUEST\" через JSON Patch со значением false (частичное) PATCH")
    void updateDocumentDataOfTheGivenTypeRequestViaJsonPatchPartialPatch() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_RESPONSE"));
        Response response = AccessSteps.updateDocumentDataOfTheGivenTypeRequestViaJsonPatchPartialPatch
                ("REQUEST", getDocumentValue("ACCESS_CRUD_PATCH_ID_PATCH"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа \"REQUEST\" через JSON" +
                        " Patch со значением false (частичное) PATCH",
                expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_TRUE_RESPONSE"));
        Response responses = updateDocumentDataOfTheGivenTypeRequestViaJsonPatchTruePartialPatch
                ("REQUEST", getDocumentValue("ACCESS_CRUD_PATCH_ID_PATCH"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа \"REQUEST\" через JSON" +
                        " Patch со значением true PATCH",
                expectedResponses, responses);
    }

    @Test
    @AllureId("24587")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Обновить документ заданного типа \"REQUEST\"(полное)")
    @Description("Проверить, что обновляется документ заданного типа \"REQUEST\"(полное)")
    void updateDocumentOfSpecifiedTypeRequestFull() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_RESPONSE"));
        Response response = AccessSteps.updateDocumentOfSpecifiedTypeRequestFull("REQUEST",
                getDocumentValue("ACCESS_CRUD_UPDATE_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляется документ заданного типа \"REQUEST\"(полное)",
                expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_RESPONSE_CODE"));
        Response responses = AccessSteps.updateDocumentOfSpecifiedTypeRequestFullCode("REQUEST",
                getDocumentValue("ACCESS_CRUD_UPDATE_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляется документ заданного типа \"REQUEST\"(полное) с" +
                        " изменённым параметром code, documentNumber, documentDate, code, name, login, fio, organization, " +
                        "mail, extNumber",
                expectedResponses, responses);
    }

    @Test
    @AllureId("24622")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Поиск идентификатора документов заданного типа \"REQUEST\"")
    @Description("Проверить, что получаем поиск идентификатора \"4afa9c3f-56cb-49c6-a0ce-10dd0eff433a\" документов" +
            " заданного типа \"REQUEST\" по параметру \"json_data\"")
    void searchForDocumentIdentifiersOfTheGivenTypeRequestByJsonNodes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_IDS_RESPONSE"));
        Response response = AccessSteps.searchForDocumentIdentifiersOfTheGivenTypeRequestByJsonNodes("REQUEST", SC_OK);
        checkJsonEquality("Проверить, что получаем поиск идентификатора" +
                " \"4afa9c3f-56cb-49c6-a0ce-10dd0eff433a\" документов заданного типа \"REQUEST\" по параметру" +
                " \"json_data\"", expectedResponse, response);
    }

    @Test
    @AllureId("24619")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить поиск документов заданного типа \"REQUEST\" по узлам JSON")
    @Description("Проверить, что получаем по поиску документ заданного типа \"REQUEST\" по узлам JSON")
    @ResourceValidation
    void searchForDocumentsOfTheGivenTypeRequestByJsonNodes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_CRUD_FIND_RESPONSE"));
        Response response = AccessSteps.searchForDocumentsOfTheGivenTypeRequestByJsonNodes("REQUEST", SC_OK);
        checkJsonEquality("Проверить, что получаем по поиску документ заданного типа \"REQUEST\" по узлам JSON",
                expectedResponse, response);
    }

    @Test
    @AllureId("24625")
    @Owner("Kozlov")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить описание типов документов \"REQUEST\", \"MAIL\" по сервису \"ACCESS\"")
    @Description("Проверить получение описания типов документов \"REQUEST\", \"MAIL\" по сервису \"ACCESS\"")
    void getDescriptionAllTypesOfDocumentsAccess() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_DOCUMENT_TYPES_ALL_RESPONSE"));
        Response response = AccessSteps.getDescriptionAllTypesOfDocumentsAccess(SC_OK);
        checkJsonEquality("Проверить получение описания типов документов \"REQUEST\", \"MAIL\" по сервису \"ACCESS\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24624")
    @Owner("Kozlov")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить описание типа документа \"REQUEST\" по сервису \"ACCESS\"")
    @Description("Проверить получение описания типа документа \"REQUEST\" по сервису \"ACCESS\"")
    void getDescriptionOfDocumentTypeAccess() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_DOCUMENT_TYPES_REQUEST_RESPONSE"));
        Response response = AccessSteps.getDescriptionOfDocumentTypeAccess(SC_OK);
        checkJsonEquality("Проверить получение описания типа документа \"REQUEST\" по сервису \"ACCESS\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24628")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить списки пользователей для предоставления прав доступа")
    @Description("Проверить, что по части ФИО получаем пользователей")
    void getListsOfUsersToGrantAccessRightsTo() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_REQUEST_AVAILABLE_FOR_TS_USER_LIST_RESPONSE"));
        Response response = AccessSteps.getListsOfUsersToGrantAccessRightsTo("авто", SC_OK);
        checkJsonEquality("Проверить, что по части ФИО получаем пользователей",
                expectedResponse, response);
    }

    @Test
    @AllureId("24591")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа в access")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа в access")
    void getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAccess() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_LOG_DOC_ID_RESPONSE"));
        Response response = AccessSteps.getLogEntriesOfDocumentVirtualEntityOfCertainTypeInAccess("REQUEST",
                getDocumentValue("ACCESS_LOG_ID_DOC"), "ASC", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа в access",
                expectedResponse,
                response,
                "id",
                getDocumentValue("ACCESS_LOG_ID"));
    }

    @Test
    @AllureId("24600")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить документы заданного типа \"REQUEST\" по массиву идентификаторов")
    @Description("Проверить, что получаем документы заданного типа \"REQUEST\" по массиву идентификаторов")
    void getDocumentsOfTheSpecifiedTypeRequestByArrayOfIdentifiers() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_CRUD_FETCH_RESPONSE"));
        Response response = AccessSteps.getDocumentsOfTheSpecifiedTypeRequestByArrayOfIdentifiers("REQUEST", SC_OK);
        checkJsonEquality("Проверить, что получаем документы заданного типа \"REQUEST\" по массиву идентификаторов",
                expectedResponse, response);
    }

    @Test
    @AllureId("24614")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить документ заданного типа \"REQUEST\" по идентификатору")
    @Description("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору")
    void getDocumentOfTheSpecifiedTypeRequestByIdentifier() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_CRUD_FETCH_ID_RESPONSE"));
        Response response = AccessSteps.getDocumentOfTheSpecifiedTypeRequestByIdentifier("REQUEST",
                getDocumentValue("ACCESS_CRUD_FETCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору",
                expectedResponse, response);
    }

    @Test
    @AllureId("24598")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить общее количество количество документов заданного типа \"REQUEST\"")
    @Description("Проверить, что получаем общее количество количество документов заданного типа \"REQUEST\" на текущий день")
    void getTheNumberOfDocumentsOfTheSpecifiedTypeRequest() {
        Response response = AccessSteps.getTheNumberOfDocumentsOfTheSpecifiedTypeRequest("REQUEST", SC_OK);
        AccessSteps.verifyThatWeReceiveTheNumberOfDocumentsOfTheSpecifiedTypeRequest(response);
    }

    @Test
    @AllureId("24596")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить полную информацию записи лога документа виртуальной сущности в access")
    @Description("Проверить, что получаем полную информацию записи лога документа виртуальной сущности в access")
    void getFullLogEntryInformationForDocumentVirtualEntityInAccess() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_LOG_ROW_RESPONSE"));
        Response response = AccessSteps.getFullLogEntryInformationForDocumentVirtualEntityInAccess(getDocumentValue("ACCESS_LOG_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем полную информацию записи лога документа виртуальной сущности в access",
                expectedResponse, response);
    }

    @Test
    @AllureId("24615")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить постраничные документы заданного типа \"REQUEST\"")
    @Description("Проверить, что получаем постраничные документы заданного типа \"REQUEST\"")
    void getPageByPageDocumentsOfTheSpecifiedTypeRequest() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_CRUD_FETCH_PAGE_NUM_RESPONSE"));
        Response response = AccessSteps.getPageByPageDocumentsOfTheSpecifiedTypeRequest("REQUEST", "0", "16", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем постраничные документы заданного типа \"REQUEST\"",
                expectedResponse,
                response,
                "folderId",
                getDocumentValue("ACCESS_FOLDER_ID"));
    }

    @Test
    @AllureId("24627")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Предоставить права доступа по заявке")
    @Description("Проверить, что получаем права доступа по заявке")
    void grantAccessRightsUponRequest() {
        AccessSteps.grantAccessRightsUponRequest(getDocumentValue("ACCESS_LOG_ID_DOC"), SC_OK);
        AccessSteps.verifyThatWeAreReceivingAccessRightsForTheRequest("ACCESS_LOG_ID", SC_NOT_FOUND);
    }

    @Test
    @Comment(description = "Нельзя создавать документы на проде для access")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("24579")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("onPreprodAndStageOnly")})
    @DisplayName("Создать документ заданного типа \"REQUEST\"")
    @Description("Проверить, что создаётся документ заданного типа \"REQUEST\"")
    void createDocumentOfTheSpecifiedTypeRequest() {
        AccessFolderRequestRoot actualDocumentSend = AccessSteps.createDocumentOfTheSpecifiedTypeRequest("REQUEST", SC_OK);
        AccessSteps.verifyThatDocumentOfTheSpecifiedTypeRequestIsBeingCreated(actualDocumentSend,
                getDocumentValue("ACCESS_CRUD_CODE"), getDocumentValue("ACCESS_CRUD_NAME"));
        String eventId = actualDocumentSend.getId();
        AccessFolderRequestRoot documentDelete = AccessSteps.deleteDocumentOfTheSpecifiedTypeRequest(eventId, "REQUEST", SC_OK);
        AccessSteps.verifyThatDocumentOfTheSpecifiedTypeRequestIsBeingDelete(documentDelete,
                getDocumentValue("ACCESS_CRUD_CODE"), getDocumentValue("ACCESS_CRUD_NAME"));
        ErknmData errorMessage = AccessSteps.deleteAgainDocumentOfTheSpecifiedTypeRequest(eventId, "REQUEST", SC_NOT_FOUND);
        AccessSteps.verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeRequest(errorMessage, DELETE_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("33041")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что обновляется документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    void updateDocumentOfGivenTypeViaPutRequestWithOneEmptyFieldAnyDocumentTypeCode() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaPutRequestWithOneEmptyFieldAnyDocumentTypeCode("NULL",
                getDocumentValue("ACCESS_CRUD_PATCH_ID"), SC_NOT_FOUND);
        AccessSteps.verifyThatDocumentOfTheSpecifiedTypeIsUpdatedViaPutRequestWithOneEmptyFieldAnyDocumentTypeCode(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED_PATCH.content);
    }

    @Test
    @AllureId("33037")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" c флагом \"false\"")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" c флагом \"false\"")
    void updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithTheFalseFlag() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_RESPONSE_TRUE"));
        Response response = updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithTheFalseFlags("REQUEST",
                getDocumentValue("ACCESS_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа через JSON Patch" +
                        " (частичное) через PUT \"REQUEST\" c флагом \"false\"",
                expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_RESPONSE_FALSE"));
        Response responses = updateDocumentDataOfAGivenTypeViaJsonPatchPartialViaPutFalses("REQUEST",
                getDocumentValue("ACCESS_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа со значением false с" +
                        " JSON Patch (частичное) через PUT",
                expectedResponses, responses);
    }

    @Test
    @AllureId("33038")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" c флагом \"--\"")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" c флагом \"--\"")
    void updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithTheEmptyFlag() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_RESPONSE_TRUE"));
        Response response = updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithTheEmptyFlags("REQUEST",
                getDocumentValue("ACCESS_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" c флагом \"--\"",
                expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_RESPONSE_FALSE"));
        Response responses = updateDocumentDataOfAGivenTypeViaJsonPatchPartialViaPutEmptes("REQUEST",
                getDocumentValue("ACCESS_CRUD_PATCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа со значением false с" +
                        " JSON Patch (частичное) через PUT",
                expectedResponses, responses);
    }

    @Test
    @AllureId("33019")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Удалить документ заданного типа \"REQUEST\" с двумя типами документа")
    @Description("Проверить, что удаляется документ заданного типа \"REQUEST\" с двумя типами документа")
    void deleteDocumentOfTheSpecifiedTypeRequestWithTwoDocumentTypes() {
        ErknmData errorMessage = AccessSteps.deleteDocumentOfTheSpecifiedTypeRequestWithTwoDocumentTypes
                ("REQUEST", "REQUEST", "cf7128d6-1fa4-4652-8bdb-1a6788756b5b", SC_BAD_REQUEST);
        AccessSteps.verifyThatDocumentOfTheSpecifiedTypeRequestWithTwoDocumentTypesIsDeleted(errorMessage, DELETING_DOCUMENT_OF_SPECIFIED_TYPE.content);
    }

    @Test
    @AllureId("33023")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Создать документ заданного типа \"REQUEST\" с спецсимволом")
    @Description("Проверить, что создаётся документ заданного типа \"REQUEST\" с спецсимволом")
    void createDocumentOfTheSpecifiedTypeRequestWithSpecialCharacter() {
        ErknmData errorMessage = AccessSteps.createDocumentOfTheSpecifiedTypeRequestWithSpecialCharacter("!", SC_BAD_REQUEST);
        AccessSteps.checkThatDocumentOfTheSpecifiedTypeRequestWithSpecialCharacterIsBeingCreated(errorMessage, ERROR_CALCULATING_SHORT_CODE.content);
    }

    @Test
    @AllureId("33042")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с одним пустым полем \"id\"")
    @Description("Проверить, что обновляется документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с одним пустым полем \"id\"")
    void updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithOneEmptyIdField() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithOneEmptyIdField("REQUEST",
                "NULL", SC_NOT_FOUND);
        AccessSteps.checkThatDocumentOfTheSpecifiedTypeIsUpdatedViaPutRequestWithOneEmptyIdField(errorMessage, DOCUMENT_NOT_FOUND.content);
    }

    @Test
    @AllureId("33030")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Удалить документ заданного типа \"REQUEST\" со всеми пустыми полями")
    @Description("Проверить, что удаляется документ заданного типа \"REQUEST\" со всеми пустыми полями")
    void deleteDocumentOfTheSpecifiedTypeRequestWithAllEmptyFields() {
        ErknmData errorMessage = AccessSteps.deleteDocumentOfTheSpecifiedTypeRequestWithAllEmptyFields
                ("NULL", "NULL", SC_NOT_FOUND);
        AccessSteps.verifyThatDocumentOfTheSpecifiedRequestTypeIsDeletedWithAllEmptyFields(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTES_DELETE.content);
    }

    @Test
    @AllureId("33024")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Создать документ заданного типа \"REQUEST\" с недостающими правами")
    @Description("Проверить, что создаётся документ заданного типа \"REQUEST\" с недостающими правами")
    void createDocumentOfTheSpecifiedRequestTypeWithTheMissingRights() {
        ErknmData errorMessage = AccessSteps.createDocumentOfTheSpecifiedRequestTypeWithTheMissingRights("REQUEST", SC_FORBIDDEN);
        AccessSteps.verifyThatDocumentOfTheSpecifiedRequesTypeIsBeingCreatedWithTheMissingRights(errorMessage, CURRENT_USER_DOES_NOT_HAVE_ACCESS.content);
    }

    @Test
    @AllureId("33043")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с одним пустым полем \"jsonPatch\"")
    @Description("Проверить, что обновляется документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с одним пустым полем \"jsonPatch\"")
    void updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithOneEmptyFieldJsonPatch() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithOneEmptyFieldJsonPatch("REQUEST",
                getDocumentValue("ACCESS_CRUD_PATCH_ID"), SC_BAD_REQUEST);
        AccessSteps.checkThatDocumentOfGivenTypeIsUpdatedViaJsonPatchViaPutRequestWithOneEmptyFieldAnyJsonPatch(errorMessage, JSON_PARSE_ERROR.content);
    }

    @Test
    @AllureId("33031")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Удалить документ заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что удаляется документ заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    void deleteDocumentOfTheSpecifiedTypeRequestWithOneEmptyFieldAnyDocumentTypeCode() {
        ErknmData errorMessage = AccessSteps.deleteDocumentOfTheSpecifiedTypeRequestWithOneEmptyFieldAnyDocumentTypeCode
                ("NULL", "cf7128d6-1fa4-4652-8bdb-1a6788756b5b", SC_NOT_FOUND);
        AccessSteps.verifyThatDocumentOfTheSpecifiedRequestTypeWithOneEmptyAnyDocumentTypeCodeFieldIsDeleted(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTES_DELETE.content);
    }

    @Test
    @AllureId("33025")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Создать документ заданного типа \"REQUEST\" на неподдерживаемый документ")
    @Description("Проверить, что создаётся документ заданного типа \"REQUEST\" на неподдерживаемый документ")
    void createDocumentOfTheSpecifiedTypeRequestForAnUnsupportedDocument() {
        ErknmData errorMessage = AccessSteps.createDocumentOfTheSpecifiedTypeRequestForAnUnsupportedDocument("REQ", SC_NOT_FOUND);
        AccessSteps.checkThatDocumentOfTheSpecifiedTypeRequestIsBeingCreatedForAnUnsupportedDocument(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("33044")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с спецсимволом")
    @Description("Проверить, что обновляется документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с спецсимволом")
    void updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithOneEmptyFieldSpecialCharacter() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithOneEmptyFieldSpecialCharacter("!",
                getDocumentValue("ACCESS_CRUD_PATCH_ID"), SC_BAD_REQUEST);
        AccessSteps.checkThatDocumentOfGivenTypeIsUpdatedViaJsonPatchViaPutRequestWithOneEmptyFieldAnySpecialCharacter(errorMessage, INVALID_DOCUMET_TYPE_SHORT_CODE.content);

    }

    @Test
    @AllureId("33032")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Удалить документ заданного типа \"REQUEST\" с одним пустым полем \"id\"")
    @Description("Проверить, что удаляется документ заданного типа \"REQUEST\" с одним пустым полем \"id\"")
    void deleteDocumentOfTheSpecifiedTypeRequestWithOneEmptyIdField() {
        ErknmData errorMessage = AccessSteps.deleteDocumentOfTheSpecifiedTypeRequestWithOneEmptyIdField
                ("REQUEST", "NULL", SC_NOT_FOUND);
        AccessSteps.checkThatDocumentOfTheSpecifiedTypeRequestWithOneEmptyIdFieldIsDeleted(errorMessage, DELETE_DOCUMENT_ACCESS.content);
    }

    @Test
    @AllureId("33046")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" на неподдерживаемый документ")
    @Description("Проверить, что обновляется документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" на неподдерживаемый документ")
    void updateDocumentOfGivenTypeViaJsonPatchViaPutRequestOnAnUnsupportedDocument() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaJsonPatchViaPutRequestOnAnUnsupportedDocument("REQ",
                getDocumentValue("ACCESS_CRUD_PATCH_ID"), SC_NOT_FOUND);
        AccessSteps.checkThatDocumentOfGivenTypeIsUpdatedViaJsonPatchViaPutRequestWithOnAnUnsupportedDocument(errorMessage, DOCUMENTS_TYPE_IS_NOT_SUPPORTED_UPDATE.content);
    }

    @Test
    @AllureId("33033")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Удалить документ заданного типа \"REQUEST\" с спецсимволом")
    @Description("Проверить, что удаляется документ заданного типа \"REQUEST\" с спецсимволом")
    void deleteDocumentOfTheSpecifiedTypeRequestWithSpecialCharacter() {
        ErknmData errorMessage = AccessSteps.deleteDocumentOfTheSpecifiedTypeRequestWithSpecialCharacter
                ("!", "cf7128d6-1fa4-4652-8bdb-1a6788756b5b", SC_BAD_REQUEST);
        AccessSteps.checkThatTheDocumentBeingDeletedIsOfTheSpecifiedRequestTypeWithSpecialCharacter(errorMessage, INVALID_DOCUMENT_TYPE_SHORT_CODE_DELETE.content);
    }

    @Test
    @AllureId("33047")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с методом GET")
    @Description("Проверить, что обновляется документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с методом GET")
    void updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithTheGetMethod() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithTheGetMethod("REQUEST",
                getDocumentValue("ACCESS_CRUD_PATCH_ID"), SC_INTERNAL_SERVER_ERROR);
        AccessSteps.checkThatDocumentOfGivenTypeIsUpdatedViaJsonPatchViaPutRequestWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2382")
    @AllureId("33045")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod"), @Tag("defect")})
    @DisplayName("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с недостающими правами")
    @Description("Проверить, что обновляется документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с недостающими правами")
    void updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithMissingPermissions() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithMissingPermissions("REQUEST",
                getDocumentValue("ACCESS_CRUD_PATCH_ID"), SC_FORBIDDEN);
    }

    @Test
    @AllureId("33034")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod"), @Tag("defect")})
    @DisplayName("Удалить документ заданного типа \"REQUEST\" с недостающими правами")
    @Description("Проверить, что удаляется документ заданного типа \"REQUEST\" с недостающими правами")
    void deleteDocumentOfTheSpecifiedTypeRequestWithMissingPermissions() {
        ErknmData errorMessage = AccessSteps.deleteDocumentOfTheSpecifiedTypeRequestWithMissingPermissions
                ("REQUEST", getDocumentValue("ACCESS_DELETE_ID"), SC_FORBIDDEN);
        AccessSteps.verifyThatDocumentOfTheSpecifiedRequestTypeWithMissingRightsIsBeingDeleted(errorMessage, CURRENT_USER_DOES_NOT_HAVE_DELETE_ACCESS.content);
    }

    @Test
    @AllureId("33035")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Удалить документ заданного типа \"REQUEST\" на неподдерживаемый документ")
    @Description("Проверить, что удаляется документ заданного типа \"REQUEST\" на неподдерживаемый документ")
    void deleteDocumentOfTheSpecifiedTypeRequestForAnUnsupportedDocument() {
        ErknmData errorMessage = AccessSteps.deleteDocumentOfTheSpecifiedTypeRequestWithMissingPermissions
                ("REQ", "ebc47635-3a29-4a6b-b3b5-227a14306016", SC_NOT_FOUND);
        AccessSteps.verifyThatDocumentOfTheSpecifiedTypeRequestIsBeingDeletedForAnUnsupportedDocument(errorMessage, DOCUMENT_TYPE_IS_NOT_DELETE_SUPPORTES.content);
    }

    @Test
    @AllureId("33036")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Удалить документ заданного типа \"REQUEST\" с методом GET")
    @Description("Проверить, что удаляется документ заданного типа \"REQUEST\" с методом GET")
    void deleteDocumentOfTheSpecifiedTypeRequestWithTheGetMethod() {
        ErknmData errorMessage = AccessSteps.deleteDocumentOfTheSpecifiedTypeRequestWithTheGetMethod
                ("REQUEST", "ebc47635-3a29-4a6b-b3b5-227a14306016", SC_INTERNAL_SERVER_ERROR);
        AccessSteps.checkThatDocumentOfTheSpecifiedRequestTypeWithTheGetMethodIsDeleted(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("33026")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Создать документ заданного типа \"REQUEST\" с методом GET")
    @Description("Проверить, что создаётся документ заданного типа \"REQUEST\" с методом GET")
    void createDocumentOfTheSpecifiedTypeRequestWithThePostMethod() {
        ErknmData errorMessage = AccessSteps.createDocumentOfTheSpecifiedTypeRequestWithTheGetMethod("REQUEST", SC_INTERNAL_SERVER_ERROR);
        AccessSteps.checkThatDocumentOfTheSpecifiedRequestTypeIsCreatedWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("33019")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с двумя типами документа")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" с двумя типами документа")
    void updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithTwoDocumentTypes() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithTwoDocumentTypes("REQUEST", "REQUEST",
                getDocumentValue("ACCESS_CRUD_PATCH_ID"), SC_BAD_REQUEST);
        AccessSteps.checkThatTheDocumentDataOfTheGivenTypeIsUpdatedViaJsonPatchViaPutRequestWithTwoDocumentTypes(errorMessage, INVALID_DOCUMENT_TYPE_SHORT_CODE.content);
    }

    @Test
    @AllureId("33040")
    @Owner("Gordienko")
    @Layer("api")
    @DisplayName("Создать документ заданного типа \"REQUEST\" с двумя типами документа")
    @Description("Проверить, что создаётся документ документ заданного типа \"REQUEST\" с двумя типами документа")
    void createDocumentOfTheSpecifiedTypeRequestWithTwoDocumentTypes() {
        ErknmData errorMessage = AccessSteps.createDocumentOfTheSpecifiedTypeRequestWithTwoDocumentTypes
                ("REQUEST", "REQUEST", SC_BAD_REQUEST);
        AccessSteps.checkThatDocumentOfTheSpecifiedTypeRequestIsCreatedWithTwoDocumentTypes(errorMessage, INVALID_DOCUMENT_TYPE_REQUEST.content);
    }

    @Test
    @AllureId("33040")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Обновить документ заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" со всеми пустыми полями")
    @Description("Проверить, что обновляются данные документа заданного типа через JSON Patch (частичное) через PUT \"REQUEST\" со всеми пустыми полями")
    void updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithAllFieldsEmpty() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaJsonPatchViaPutRequestWithAllFieldsEmpty("NULL",
                "NULL", SC_NOT_FOUND);
        AccessSteps.checkThatTheDocumentDataOfTheGivenTypeIsUpdatedViaJsonPatchViaPutRequestWithAllFieldsEmpty(errorMessage, DOCUMENTS_TYPE_IS_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("33022")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Создать документ заданного типа \"REQUEST\" с одним пустым полем \"json\"")
    @Description("Проверить, что создаётся документ заданного типа \"REQUEST\" с одним пустым полем \"json\"")
    void createDocumentOfTheSpecifiedTypeRequestWithOneEmptyFieldJson() {
        ErknmData errorMessage = AccessSteps.createDocumentOfTheSpecifiedTypeRequestWithOneEmptyFieldJson("REQUEST", SC_INTERNAL_SERVER_ERROR);
        AccessSteps.checkThatDocumentOfTheSpecifiedRequestTypeIsCreatedWithOneEmptyJsonField(errorMessage, ERROR_CREATING_DOCUMENT.content);
    }

    @Test
    @AllureId("33020")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Создать документ заданного типа \"REQUEST\" со всеми пустыми полями")
    @Description("Проверить, что создаётся документ заданного типа \"REQUEST\" со всеми пустыми полями")
    void createDocumentOfTheSpecifiedTypeRequestWithAllFieldsEmpty() {
        ErknmData errorMessage = AccessSteps.createDocumentOfTheSpecifiedTypeRequestWithAllFieldsEmpty("NULL", SC_NOT_FOUND);
        AccessSteps.verifyThatDocumentOfTheSpecifiedRequestTypeIsCreatedWithAllFieldsEmpty(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED_UPDATE.content);
    }

    @Test
    @AllureId("33021")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Создать документ заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что создаётся документ заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    void createDocumentOfTheSpecifiedTypeRequestWithOneEmptyFieldAnyDocumentTypeCode() {
        ErknmData errorMessage = AccessSteps.createDocumentOfTheSpecifiedTypeRequestWithOneEmptyFieldAnyDocumentTypeCode("NULL", SC_NOT_FOUND);
        AccessSteps.checkThatDocumentOfTheSpecifiedTypeRequestIsCreatedWithOneEmptyFieldAnyDocumentTypeCode(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED_UPDATE.content);
    }

    @Test
    @AllureId("33017")
    @Comment(issue = "Нельзя создавать документы на проде для access")
    @OnPreprodAndStageAndLcsOnly
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("onPreprodAndStageOnly")})
    @DisplayName("Создать документ заданного типа \"REQUEST\" c флагом \"false\"")
    @Description("Проверить, что создаётся документ заданного типа \"REQUEST\" c флагом \"false\"")
    void createDocumentOfTheSpecifiedTypeRequestWithTheFlagFalse() {
        AccessFolderRequestRoot actualDocumentSend = AccessSteps.createDocumentOfTheSpecifiedTypeRequestWithTheFlagFalse("REQUEST", SC_OK);
        AccessSteps.verifyThatDocumentOfTheSpecifiedTypeRequestIsBeingCreated(actualDocumentSend,
                getDocumentValue("ACCESS_CRUD_CODE"), getDocumentValue("ACCESS_CRUD_NAME"));
        String eventId = actualDocumentSend.getId();
        AccessFolderRequestRoot documentDelete = AccessSteps.deleteDocumentOfTheSpecifiedTypeRequestWithTheFlagFalse(eventId, "REQUEST", SC_OK);
        AccessSteps.verifyThatDocumentOfTheSpecifiedTypeRequestIsBeingDelete(documentDelete,
                getDocumentValue("ACCESS_CRUD_CODE"), getDocumentValue("ACCESS_CRUD_NAME"));
        ErknmData errorMessage = AccessSteps.deleteDocumentOfTheSpecifiedTypeRequestWithTheFlagFalseAgain(eventId, "REQUEST", SC_NOT_FOUND);
        AccessSteps.verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeRequest(errorMessage, DELETE_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("33018")
    @Comment(issue = "Нельзя создавать документы на проде для access")
    @OnPreprodAndStageAndLcsOnly
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("onPreprodAndStageOnly")})
    @DisplayName("Создать документ заданного типа \"REQUEST\" c флагом \"--\"")
    @Description("Проверить, что создаётся документ заданного типа \"REQUEST\" c флагом \"--\"")
    void createDocumentOfTheSpecifiedTypeRequestWithTheFlagEmpty() {
        AccessFolderRequestRoot actualDocumentSend = AccessSteps.createDocumentOfTheSpecifiedTypeRequestWithTheFlagEmpty("REQUEST", SC_OK);
        AccessSteps.verifyThatDocumentOfTheSpecifiedTypeRequestIsBeingCreated(actualDocumentSend,
                getDocumentValue("ACCESS_CRUD_CODE"), getDocumentValue("ACCESS_CRUD_NAME"));
        String eventId = actualDocumentSend.getId();
        AccessFolderRequestRoot documentDelete = AccessSteps.deleteDocumentOfTheSpecifiedTypeRequestTheFlagEmpty(eventId, "REQUEST", SC_OK);
        AccessSteps.verifyThatDocumentOfTheSpecifiedTypeRequestIsBeingDelete(documentDelete,
                getDocumentValue("ACCESS_CRUD_CODE"), getDocumentValue("ACCESS_CRUD_NAME"));
        ErknmData errorMessage = AccessSteps.deleteAgainDocumentOfTheSpecifiedTypeRequestTheFlagEmptyAgain(eventId, "REQUEST", SC_NOT_FOUND);
        AccessSteps.verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeRequest(errorMessage, DELETE_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("33050")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа через PATCH \"REQUEST\" с двумя типами документа")
    @Description("Проверить, что обновляется документ заданного типа через PATCH \"REQUEST\" с двумя типами документа")
    void updateDocumentOfGivenTypeViaPatchRequestWithTwoDocumentTypes() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaPatchRequestWithTwoDocumentTypes("REQUEST", "REQUEST", getDocumentValue("ACCESS_CRUD_PATCH_ID_PATCH"), SC_BAD_REQUEST);
        AccessSteps.checkThatDocumentOfGivenTypeIsUpdatedViaPatchRequestWithTwoDocumentTypes(errorMessage, ERROR_CALCULATING_SHORT_CODE_REQUEST.content);
    }

    @Test
    @AllureId("33051")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа через PATCH \"REQUEST\" со всеми пустыми полями")
    @Description("Проверить, что обновляется документ заданного типа через PATCH \"REQUEST\" со всеми пустыми полями")
    void updateDocumentOfGivenTypeViaPatchRequestWithAllFieldsEmpty() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaPatchRequestWithAllFieldsEmpty("NULL", "NULL", SC_NOT_FOUND);
        AccessSteps.checkThatTheDocumentOfTheSpecifiedTypeIsUpdatedViaPatchRequestWithAllFieldsEmpty(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED_PATCH.content);
    }

    @Test
    @AllureId("33052")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа через PATCH \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что обновляется документ заданного типа через PATCH \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    void updateDocumentOfGivenTypeViaPatchRequestWithOneEmptyFieldAnyDocumentTypeCode() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaPatchRequestWithOneEmptyFieldAnyDocumentTypeCode
                ("NULL", getDocumentValue("ACCESS_CRUD_PATCH_ID_PATCH"), SC_NOT_FOUND);
        AccessSteps.checkThatTheDocumentOfTheSpecifiedTypeIsUpdatedViaPatchRequestWithOneEmptyFieldAnyDocumentTypeCode(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED_PATCH.content);
    }

    @Test
    @AllureId("33053")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа через PATCH \"REQUEST\" с одним пустым полем \"id\"")
    @Description("Проверить, что обновляется документ заданного типа через PATCH \"REQUEST\" с одним пустым полем \"id\"")
    void updateDocumentOfGivenTypeViaPatchRequestWithOneEmptyFieldId() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaPatchRequestWithOneEmptyFieldId
                ("REQUEST", "NULL", SC_NOT_FOUND);
        AccessSteps.checkThatTheDocumentOfTheSpecifiedTypeIsUpdatedViaPatchRequestWithOneEmptyFieldId(errorMessage, DOCUMENT_PATCH_ERROR.content);
    }

    @Test
    @AllureId("33054")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа через PATCH \"REQUEST\" с одним пустым полем \"jsonPatch\"")
    @Description("Проверить, что обновляется документ заданного типа через PATCH \"REQUEST\" с одним пустым полем \"jsonPatch\"")
    void updateDocumentOfGivenTypeViaPatchRequestWithOneEmptyFieldJsonPatch() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaPatchRequestWithOneEmptyFieldJsonPatch
                ("REQUEST", getDocumentValue("ACCESS_CRUD_PATCH_ID_PATCH"), SC_BAD_REQUEST);
        AccessSteps.checkThatTheDocumentOfTheSpecifiedTypeIsUpdatedViaPatchRequestWithOneEmptyFieldJsonPatch(errorMessage, JSON_PARSE_ERROR.content);
    }

    @Test
    @AllureId("33055")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа через PATCH \"REQUEST\" с спецсимволом")
    @Description("Проверить, что обновляется документ заданного типа через PATCH \"REQUEST\" с спецсимволом")
    void updateDocumentOfGivenTypeUsingPatchRequestWithSpecialCharacter() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeUsingPatchRequestWithSpecialCharacter
                ("!", getDocumentValue("ACCESS_CRUD_PATCH_ID_PATCH"), SC_BAD_REQUEST);
        AccessSteps.checkThatTheDocumentOfTheSpecifiedTypeIsUpdatedViaPatchRequestWithSpecialCharacter(errorMessage, INVALID_DOCUMENT_TYPE_SHORT_CODE_PATCH.content);
    }

    @Test
    @AllureId("33057")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа через PATCH \"REQUEST\" на неподдерживаемый документ")
    @Description("Проверить, что обновляется документ заданного типа через PATCH \"REQUEST\" на неподдерживаемый документ")
    void updateDocumentOfGivenTypeViaPatchRequestToAnUnsupportedDocument() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaPatchRequestToAnUnsupportedDocument
                ("REQ", getDocumentValue("ACCESS_CRUD_PATCH_ID_PATCH"), SC_NOT_FOUND);
        AccessSteps.checkThatTheDocumentOfTheSpecifiedTypeIsUpdatedViaPatchRequestOnAnUnsupportedDocument(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED_PATCH.content);
    }

    @Test
    @AllureId("33058")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа через PATCH \"REQUEST\" с методом GET")
    @Description("Проверить, что обновляется документ заданного типа через PATCH \"REQUEST\" с методом GET")
    void updateDocumentOfGivenTypeViaPatchRequestWithTheGetMethod() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaPatchRequestWithTheGetMethod
                ("REQUEST", getDocumentValue("ACCESS_CRUD_PATCH_ID_PATCH"), SC_INTERNAL_SERVER_ERROR);
        AccessSteps.checkThatTheDocumentOfTheSpecifiedTypeIsUpdatedViaPatchRequestWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("33056")
    @Defect("https://itpm.mos.ru/browse/CDP-2427")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod"), @Tag("defect")})
    @DisplayName("Обновить документ заданного типа через PATCH \"REQUEST\" с недостающими правами")
    @Description("Проверить, что обновляется документ заданного типа через PATCH \"REQUEST\" с недостающими правами")
    void updateDocumentOfGivenTypeViaPatchRequestWithMissingPermissions() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaPatchRequestWithMissingPermissions
                ("REQUEST", getDocumentValue("ACCESS_CRUD_PATCH_ID_PATCH"), SC_FORBIDDEN);
        AccessSteps.verifyThatTheDocumentOfTheSpecifiedTypeIsUpdatedViaPatchRequestWithTheMissingRights(errorMessage, ACCESS_DENIES_UPDATE.content);
    }

    @Test
    @AllureId("33059")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа (полное) через PUT \"REQUEST\" c флагом \"true\"")
    @Description("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" c флагом \"true\"")
    void updateDocumentOfGivenTypeViaPutRequestWithTheTrueFlag() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_RESPONSE"));
        Response response = AccessSteps.updateDocumentOfGivenTypeViaPutRequestWithTheTrueFlag
                ("REQUEST", getDocumentValue("ACCESS_CRUD_UPDATE_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" c флагом \"true\"",
                expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_RESPONSE_CODE"));
        Response responses = AccessSteps.updateDocumentOfSpecifiedTypeRequestFullCodes("REQUEST",
                getDocumentValue("ACCESS_CRUD_UPDATE_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляется документ заданного типа \"REQUEST\"(полное) с" +
                        " изменённым параметром code, documentNumber, documentDate, code, name, login, fio, organization, " +
                        "mail, extNumber",
                expectedResponse, response);
    }

    @Test
    @AllureId("33048")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа через JSON Patch (частичное) через PATCH \"REQUEST\" c флагом \"false\"")
    @Description("Проверить, что обновляется документ заданного типа через JSON Patch (частичное) через PATCH \"REQUEST\" c флагом \"false\"")
    void updateDocumentOfGivenTypeViaJsonPatchViaPatchRequestWithTheFalseFlag() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_RESPONSE"));
        Response response = AccessSteps.updateDocumentOfGivenTypeViaJsonPatchViaPatchRequestWithTheEmptyFlag
                ("REQUEST", getDocumentValue("ACCESS_CRUD_PATCH_ID_PATCH"), SC_OK);
        checkJsonEquality("Проверить, что обновдяется документ заданного типа через JSON Patch (частичное) через PATCH \"REQUEST\" c флагом \"false\"",
                expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_TRUE_RESPONSE"));
        Response responses = updateDocumentDataOfTheGivenTypeRequestViaJsonPatchTruePartialPatchs
                ("REQUEST", getDocumentValue("ACCESS_CRUD_PATCH_ID_PATCH"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа \"REQUEST\" через JSON" +
                        " Patch со значением true PATCH",
                expectedResponses, responses);
    }

    @Test
    @AllureId("33060")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа (полное) через PUT \"REQUEST\" c флагом \"--\"")
    @Description("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" c флагом \"--\"")
    void updateDocumentOfGivenTypeViaPutRequestWithTheEmptyFlag() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_RESPONSE"));
        Response response = AccessSteps.updateDocumentOfGivenTypeViaPutRequestWithTheEmptyFlag
                ("REQUEST", getDocumentValue("ACCESS_CRUD_UPDATE_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" c флагом \"--\"",
                expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("ACCESS_CRUD_UPDATE_ID_RESPONSE_CODE"));
        Response responses = AccessSteps.updateDocumentOfSpecifiedTypeRequestFullsCodes("REQUEST",
                getDocumentValue("ACCESS_CRUD_UPDATE_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляется документ заданного типа \"REQUEST\"(полное) с" +
                        " изменённым параметром code, documentNumber, documentDate, code, name, login, fio, organization, " +
                        "mail, extNumber",
                expectedResponses, responses);
    }

    @Test
    @AllureId("33061")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа (полное) через PUT \"REQUEST\" с двумя типами документа")
    @Description("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" с двумя типами документа")
    void updateDocumentOfGivenTypeViaPutRequestWithTwoDocumentTypes() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaPutRequestWithTwoDocumentTypes
                ("REQUEST", "REQUEST", getDocumentValue("ACCESS_CRUD_PATCH_ID_PATCH"), SC_BAD_REQUEST);
        AccessSteps.checkThatDocumentOfGivenTypeIsUpdatedViaPutRequestWithTwoDocumentTypes(errorMessage, ERROE_CALCULATING_SHORT_DOCUMENT_TYPE_CODE.content);
    }

    @Test
    @AllureId("33049")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа через JSON Patch (частичное) через PATCH \"REQUEST\" c флагом \"--\"")
    @Description("Проверить, что обновляется документ заданного типа через JSON Patch (частичное) через PATCH \"REQUEST\" c флагом \"--\"")
    void updateDocumentOfGivenTypeViaJsonPatchViaPatchRequestWithTheEmptyFlag() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_RESPONSE"));
        Response response = AccessSteps.updateDocumentOfGivenTypeViaJsonPatchViaPatchRequestWithTheEmptyFlag
                ("REQUEST", getDocumentValue("ACCESS_CRUD_PATCH_ID_PATCH"), SC_OK);
        checkJsonEquality("Проверить, что обновдяется документ заданного типа через JSON Patch (частичное) через PATCH \"REQUEST\" c флагом \"false\"",
                expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("ACCESS_CRUD_PATCH_ID_TRUE_RESPONSE"));
        Response responses = updateDocumentDataOfTheGivenTypeRequestViaJsonPatchEmptyPartialPatchs
                ("REQUEST", getDocumentValue("ACCESS_CRUD_PATCH_ID_PATCH"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные документа заданного типа \"REQUEST\" через JSON" +
                        " Patch со значением true PATCH",
                expectedResponses, responses);

    }

    @Test
    @AllureId("33062")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа (полное) через PUT \"REQUEST\" со всеми пустыми полями")
    @Description("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" со всеми пустыми полями")
    void updateDocumentOfGivenTypeViaPutRequestWithAllFieldsEmpty() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaPutRequestWithAllFieldsEmpty
                ("NULL", "NULL", SC_NOT_FOUND);
        AccessSteps.checkThatDocumentOfTheSpecifiedTypeIsUpdatedViaPutRequestWithAllFieldsEmpty(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED_UPDATE.content);
    }

    @Test
    @AllureId("33063")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа (полное) через PUT \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    void updateDocumentOfGivenTypeFullViaPutRequestWithOneEmptyFieldAnyDocumentTypeCode() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeFullViaPutRequestWithOneEmptyFieldAnyDocumentTypeCode
                ("NULL", getDocumentValue("ACCESS_CRUD_UPDATE_ID"), SC_NOT_FOUND);
        AccessSteps.checkThatDocumentOfTheSpecifiedTypeFullIsUpdatedViaPutRequestWithOneEmptyFieldAnyDocumentTypeCode(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED_UPDATE.content);
    }

    @Test
    @AllureId("33064")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа (полное) через PUT \"REQUEST\" с одним пустым полем \"id\"")
    @Description("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" с одним пустым полем \"id\"")
    void updateDocumentOfGivenTypeFullViaPutRequestWithOneEmptyFieldId() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeFullViaPutRequestWithOneEmptyFieldId
                ("REQUEST", "NULL", SC_BAD_REQUEST);
        AccessSteps.checkThatDocumentOfTheSpecifiedTypeFullIsUpdatedViaPutRequestWithOneEmptyFieldId(errorMessage, ERROR_UPDATING_DOCUMENT.content);
    }

    @Test
    @AllureId("33068")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа (полное) через PUT \"REQUEST\" на неподдерживаемый документ")
    @Description("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" на неподдерживаемый документ")
    void updateDocumentOfGivenTypeFullViaPutRequestToAnUnsupportedDocument() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeFullViaPutRequestToAnUnsupportedDocument
                ("REQ", getDocumentValue("ACCESS_CRUD_UPDATE_ID"), SC_NOT_FOUND);
        AccessSteps.checkThatDocumentOfTheSpecifiedTypeFullIsUpdatedViaPutRequestToAnUnsupportedDocument(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED_UPDATE.content);
    }

    @Test
    @AllureId("33065")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа (полное) через PUT \"REQUEST\" с одним пустым полем \"json\"")
    @Description("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" с одним пустым полем \"json\"")
    void updateDocumentOfGivenTypeFullViaPutRequestWithOneEmptyFieldJson() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeFullViaPutRequestWithOneEmptyFieldJson
                ("REQUEST", getDocumentValue("ACCESS_CRUD_UPDATE_ID"), SC_BAD_REQUEST);
        AccessSteps.checkThatDocumentOfTheSpecifiedTypeFullIsUpdatedViaPutRequestWithOneEmptyFieldJson(errorMessage, ERROR_UPDATING_DOCUMENT.content);
    }

    @Test
    @AllureId("33069")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа (полное) через PUT \"REQUEST\" с методом GET")
    @Description("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" с методом GET")
    void updateDocumentOfGivenTypeFullViaPutRequestWithTheGetMethod() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeFullViaPutRequestWithTheGetMethod
                ("REQUEST", getDocumentValue("ACCESS_CRUD_UPDATE_ID"), SC_INTERNAL_SERVER_ERROR);
        AccessSteps.checkThatDocumentOfTheSpecifiedTypeFullIsUpdatedViaPutRequestWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("33488")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с двумя типами документа")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с двумя типами документа")
    void getLogRecordsOfDocumentVirtualEntityOfSpecificRequestTypeWithTwoDocumentTypes() {
        ErknmData errorMessage = AccessSteps.getLogRecordsOfDocumentVirtualEntityOfSpecificRequestTypeWithTwoDocumentTypes
                ("REQUEST", "REQUEST", getDocumentValue("ACCESS_LOG_ID_DOC"), "ASC", SC_BAD_REQUEST);
        AccessSteps.verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfSpecificRequestTypeWithTwoDocumentTypes(errorMessage, INVALID_DOCUMENT_TYPE_REQUEST.content);
    }

    @Test
    @AllureId("33489")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" со всеми пустыми полями")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" со всеми пустыми полями")
    void getLogRecordsOfDocumentVirtualEntityOfCertainTypeRequestWithAllFieldsEmpty() {
        ErknmData errorMessage = AccessSteps.getLogRecordsOfDocumentVirtualEntityOfCertainTypeRequestWithAllFieldsEmpty
                ("NULL", "NULL", "NULL", SC_NOT_FOUND);
        AccessSteps.verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfSpecificRequestWithAllFieldsEmpty(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED_UPDATE.content);
    }

    @Test
    @AllureId("33066")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Обновить документ заданного типа (полное) через PUT \"REQUEST\" с спецсимволом")
    @Description("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" с спецсимволом")
    void updateDocumentOfGivenTypeViaPutRequestWithSpecialCharacter() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeViaPutRequestWithSpecialCharacter
                ("!", getDocumentValue("ACCESS_CRUD_UPDATE_ID"), SC_BAD_REQUEST);
        AccessSteps.checkThatDocumentOfGivenTypeFullIsUpdatedViaPutRequestWithSpecialCharacter(errorMessage, ERROR_CALCULATING_SHORT_CODE.content);
    }

    @Test
    @AllureId("33067")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Обновить документ заданного типа (полное) через PUT \"REQUEST\" с недостающими правами")
    @Description("Проверить, что обновляется документ заданного типа (полное) через PUT \"REQUEST\" с недостающими правами")
    void updateDocumentOfGivenTypeFullViaPutRequestWithMissingPermissions() {
        ErknmData errorMessage = AccessSteps.updateDocumentOfGivenTypeFullViaPutRequestWithMissingPermissions
                ("REQUEST", getDocumentValue("ACCESS_CRUD_UPDATE_ID"), SC_FORBIDDEN);
        AccessSteps.checkThatDocumentOfGivenTypeFullIsUpdatedViaPutRequestWithMissingPermissions(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("33628")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с спецсимволом")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с спецсимволом")
    void getLogEntriesOfDocumentVirtualEntityOfSpecificTypeRequestWithSpecialCharacter() {
        ErknmData errorMessage = AccessSteps.getLogEntriesOfDocumentVirtualEntityOfSpecificTypeRequestWithSpecialCharacter
                ("!", getDocumentValue("ACCESS_LOG_ID_DOC"), "ASC", SC_BAD_REQUEST);
        AccessSteps.checkThatWeReceiveLogEntriesOfDocumentVirtualEntityOfCertainTypeRequestWithSpecialCharacter(errorMessage, ERROR_CALCULATING_SHORT_CODE.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2445")
    @AllureId("33629")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod"), @Tag("defect")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с недостающими правами")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с недостающими правами")
    void getLogEntriesOfDocumentVirtualEntityOfSpecificRequestTypeWithMissingPermissions() {
        ErknmData errorMessage = AccessSteps.getLogEntriesOfDocumentVirtualEntityOfSpecificRequestTypeWithMissingPermissions
                ("REQUEST", getDocumentValue("ACCESS_LOG_ID_DOC"), "ASC", SC_FORBIDDEN);
        AccessSteps.verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfSpecificRequestTypeWithMissingPermissions(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("33526")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod"), @Tag("defect")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    void getLogEntriesOfDocumentVirtualEntityOfSpecificTypeRequestWithOneEmptyFieldAnyDocumentTypeCode() {
        ErknmData errorMessage = AccessSteps.getLogEntriesOfDocumentVirtualEntityOfSpecificTypeRequestWithOneEmptyFieldAnyDocumentTypeCode
                ("NULL", getDocumentValue("ACCESS_LOG_ID_DOC"), "ASC", SC_NOT_FOUND);
        AccessSteps.verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfSpecificRequestTypeWithOneEmptyAnyDocumentTypeCodeField(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED_UPDATE.content);
    }

    @Test
    @AllureId("33630")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" на неподдерживаемый документ")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" на неподдерживаемый документ")
    void getLogEntriesOfDocumentVirtualEntityOfSpecificRequestTypeForAnUnsupportedDocument() {
        ErknmData errorMessage = AccessSteps.getLogEntriesOfDocumentVirtualEntityOfSpecificRequestTypeForAnUnsupportedDocument
                ("REQ", getDocumentValue("ACCESS_LOG_ID_DOC"), "ASC", SC_NOT_FOUND);
        AccessSteps.checkThatWeReceiveLogEntriesOfDocumentVirtualEntityOfCertainTypeRequestTypeForAnUnsupportedDocument(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED_UPDATE.content);
    }

    @Test
    @AllureId("33527")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod"), @Tag("defect")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с одним пустым полем \"docId\"")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с одним пустым полем \"docId\"")
    void getLogEntriesOfDocumentVirtualEntityOfSpecificTypeRequestWithOneEmptyFieldDocId() {
        Response response = AccessSteps.getLogEntriesOfDocumentVirtualEntityOfSpecificTypeRequestWithOneEmptyFieldDocId
                ("REQUEST", "ASC", SC_NOT_FOUND);
        AccessSteps.verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfSpecificRequestTypeWithOneEmptyDocIdField(response);
    }

    @Test
    @AllureId("33631")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с методом POST")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с методом POST")
    void getLogRecordsOfDocumentVirtualEntityOfSpecificRequestTypeWithThePostMethod() {
        ErknmData errorMessage = AccessSteps.getLogRecordsOfDocumentVirtualEntityOfSpecificRequestTypeWithThePostMethod
                ("REQUEST", getDocumentValue("ACCESS_LOG_ID_DOC"), "ASC", SC_INTERNAL_SERVER_ERROR);
        AccessSteps.checkThatWeReceiveLogEntriesOfDocumentVirtualEntityOfCertainTypeRequestTypeWithThePostMethod(errorMessage, REQUEST_METHOD_POST_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("33632")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с направлением сортировки \"DESC\"")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с направлением сортировки \"DESC\"")
    void getLogEntriesOfDocumentVirtualEntityOfSpecificTypeRequestWithSortDirectionDesc() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_LOG_DOC_ID_RESPONSE"));
        Response response = AccessSteps.getLogEntriesOfDocumentVirtualEntityOfSpecificTypeRequestWithSortDirectionDesc
                ("REQUEST", getDocumentValue("ACCESS_LOG_ID_DOC"), "DESC", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа в access",
                expectedResponse,
                response,
                "id",
                getDocumentValue("ACCESS_LOG_ID"));
    }

    @Test
    @AllureId("33528")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с одним пустым полем \"sort\"")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа \"REQUEST\" с одним пустым полем \"sort\"")
    void getLogEntriesOfDocumentVirtualEntityOfSpecificTypeRequestWithOneEmptyFieldSort() {
        ErknmData errorMessage = AccessSteps.getLogEntriesOfDocumentVirtualEntityOfSpecificTypeRequestWithOneEmptyFieldSort
                ("REQUEST", getDocumentValue("ACCESS_LOG_ID_DOC"), "NULL", SC_INTERNAL_SERVER_ERROR);
        AccessSteps.verifyThatWeReceiveLogEntriesForDocumentVirtualEntityOfSpecificRequestTypeWithOneEmptySortField(errorMessage, INVALID_VALUE_NULL.content);
    }

    @Test
    @AllureId("33660")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить записи лога документа/виртуальной сущности с тем же индетификатором  с направлением сортировки \"DESC\"")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности с тем же индетификатором  с направлением сортировки \"DESC\"")
    void getDocumentVirtualEntityLogEntriesWithTheSameIdentifierWithSortDirectionDesc() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_LOG_DOC_ID_RESPONSE"));
        Response response = AccessSteps.getDocumentVirtualEntityLogEntriesWithTheSameIdentifierWithSortDirectionDesc(getDocumentValue("ACCESS_LOG_ID_DOC"), "DESC", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем записи лога документа/виртуальной сущности с тем же индетификатором  с направлением сортировки \"DESC\"",
                expectedResponse,
                response,
                "id",
                getDocumentValue("ACCESS_LOG_ID"));
    }

    @Test
    @AllureId("33002")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить записи лога документа/виртуальной сущности с тем же индетификатором  с направлением сортировки \"ASC\"")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности с тем же индетификатором  с направлением сортировки \"ASC\"")
    void getDocumentVirtualEntityLogEntriesWithTheSameIdentifierWithSortDirectionAsc() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_LOG_DOC_ID_RESPONSE"));
        Response response = AccessSteps.getDocumentVirtualEntityLogEntriesWithTheSameIdentifierWithSortDirectionAsc(getDocumentValue("ACCESS_LOG_ID_DOC"), "ASC", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем записи лога документа/виртуальной сущности с тем же индетификатором  с направлением сортировки \"ASC\"",
                expectedResponse,
                response,
                "id",
                getDocumentValue("ACCESS_LOG_ID"));
    }

    @Test
    @AllureId("33661")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить записи лога документа/виртуальной сущности с тем же индетификатором со всеми пустыми полями")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности с тем же индетификатором со всеми пустыми полями")
    void getLogEntriesOfDocumentVirtualEntityWithTheSameIdentifierWithAllFieldsEmpty() {
        ErknmData errorMessage = AccessSteps.getLogEntriesOfDocumentVirtualEntityWithTheSameIdentifierWithAllFieldsEmpty
                ("NULL", "NULL", SC_INTERNAL_SERVER_ERROR);
        AccessSteps.checkThatWeReceiveLogEntriesForDocumentVirtualEntityWithTheSameIdentifierAndAllFieldsEmpty(errorMessage, INVALID_VALUE_NULL.content);
    }

    @Test
    @AllureId("33662")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить записи лога документа/виртуальной сущности с тем же индетификатором с одним пустым полем \"docId\"")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности с тем же индетификатором с одним пустым полем \"docId\"")
    void getLogEntriesOfDocumentVirtualEntityWithTheSameIdentifierWithOneEmptyDocIdField() {
        Response response = AccessSteps.getLogEntriesOfDocumentVirtualEntityWithTheSameIdentifierWithOneEmptyDocIdField
                ("NULL", "ASC", SC_NOT_FOUND);
        AccessSteps.checkThatWeReceiveLogEntriesForDocumentVirtualEntityWithTheSameIdentifierWithOneEmptyDocIdField(response);
    }

    @Test
    @AllureId("33722")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить записи лога документа/виртуальной сущности с тем же индетификатором с одним пустым полем \"sort\"")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности с тем же индетификатором с одним пустым полем \"sort\"")
    void getDocumentVirtualEntityLogEntriesWithTheSameIdentifierWithOneEmptySortField() {
        ErknmData errorMessage = AccessSteps.getDocumentVirtualEntityLogEntriesWithTheSameIdentifierWithOneEmptySortField(
                getDocumentValue("ACCESS_LOG_ID_DOC"), "NULL", SC_INTERNAL_SERVER_ERROR);
        AccessSteps.checkThatWeReceiveDocumentVirtualEntityLogEntriesWithTheSameIdentifierWithOneEmptySortField(errorMessage, INVALID_VALUE_NULL.content);
    }

    @Test
    @AllureId("33723")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить записи лога документа/виртуальной сущности с тем же индетификатором по docid из спецсимволов")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности с тем же индетификатором по docid из спецсимволов")
    void getLogEntriesOfDocumentVirtualEntityWithTheSameDocidIdentifierFromSpecialCharacters() {
        Response response = AccessSteps.getLogEntriesOfDocumentVirtualEntityWithTheSameDocidIdentifierFromSpecialCharacters(
                "!", "ASC", SC_OK);
        AccessSteps.checkThatTheResponseContainsAnEmptyArray(response);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2454")
    @AllureId("33724")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod"), @Tag("defect")})
    @DisplayName("Получить записи лога документа/виртуальной сущности с тем же индетификатором с недостающими правами")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности с тем же индетификатором с недостающими правами")
    void getLogEntriesOfDocumentVirtualEntityWithTheSameIdentifierWithMissingPermissions() {
        ErknmData errorMessage = AccessSteps.getLogEntriesOfDocumentVirtualEntityWithTheSameIdentifierWithMissingPermissions(
                getDocumentValue("ACCESS_LOG_ID_DOC"), "ASC", SC_FORBIDDEN);
        AccessSteps.verifyThatWeReceiveLogEntriesForDocumentVirtualEntityWithTheSameIdentifierWithMissingPermissions(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("33725")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить записи лога документа/виртуальной сущности с тем же индетификатором с методом POST")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности с тем же индетификатором с методом POST")
    void getLogEntriesOfDocumentVirtualEntityWithTheSameIdentifierUsingThePostMethod() {
        ErknmData errorMessage = AccessSteps.getLogEntriesOfDocumentVirtualEntityWithTheSameIdentifierUsingThePostMethod(
                getDocumentValue("ACCESS_LOG_ID_DOC"), "ASC", SC_INTERNAL_SERVER_ERROR);
        AccessSteps.verifyThatWeReceiveLogEntriesOfTheDocumentVirtualEntityWithTheSameIdentifierWithThePostMethod(errorMessage, REQUEST_METHOD_POST.content);
    }

    @Test
    @AllureId("33844")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить количество документов заданного типа \"REQUEST\" с двумя типами документа")
    @Description("Проверить, что получаем количество документов заданного типа \"REQUEST\" с двумя типами документа")
    void getTheNumberOfDocumentsOfTheGivenTypeRequestWithTwoDocumentTypes() {
        ErknmData errorMessage = AccessSteps.getTheNumberOfDocumentsOfTheGivenTypeRequestWithTwoDocumentTypes(
                "REQUEST", "REQUEST", SC_BAD_REQUEST);
        AccessSteps.checkThatWeGetTheNumberOfDocumentsOfTheSpecifiedTypeRequestWithTwoDocumentTypes(errorMessage, GETTING_NUMBER_OF_DOCUMENTS.content);
    }

    @Test
    @AllureId("33845")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить количество документов заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем количество документов заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    void getTheNumberOfDocumentsOfTheSpecifiedTypeRequestWithOneEmptyFieldAnyDocumentTypeCode() {
        ErknmData errorMessage = AccessSteps.getTheNumberOfDocumentsOfTheSpecifiedTypeRequestWithOneEmptyFieldAnyDocumentTypeCode(
                "NULL", SC_NOT_FOUND);
        AccessSteps.checkThatWeGetTheNumberOfDocumentsOfTheSpecifiedTypeRequestWithOneEmptyFieldAnyDocumentTypeCode(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED_FOR_RECEIPT.content);
    }

    @Test
    @AllureId("33846")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить количество документов заданного типа \"REQUEST\" из спецсимволов")
    @Description("Проверить, что получаем количество документов заданного типа \"REQUEST\" из спецсимволов")
    void getTheNumberOfDocumentsOfTheSpecifiedTypeRequestWithFromSpecialCharacters() {
        ErknmData errorMessage = AccessSteps.getTheNumberOfDocumentsOfTheSpecifiedTypeRequestWithFromSpecialCharacters(
                "!", SC_BAD_REQUEST);
        AccessSteps.checkThatWeGetTheNumberOfDocumentsOfTheSpecifiedTypeRequestWithFromSpecialCharacters(errorMessage, INCCORECT_SHORT_CODE_FOR_DOCUMENT_TYPE_RECEIVED.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2462")
    @AllureId("33847")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod"), @Tag("defect")})
    @DisplayName("Получить количество документов заданного типа \"REQUEST\" с недостающими правами")
    @Description("Проверить, что получаем количество документов заданного типа \"REQUEST\" с недостающими правами")
    void getTheNumberOfDocumentsOfTheSpecifiedRequestTypeWithMissingPermissions() {
        ErknmData errorMessage = AccessSteps.getTheNumberOfDocumentsOfTheSpecifiedRequestTypeWithMissingPermissions(
                "REQUEST", SC_FORBIDDEN);
        AccessSteps.checkThatWeReceiveTheNumberOfDocumentsOfTheSpecifiedRequestTypeWithMissingRights(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("33848")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить количество документов заданного типа \"REQUEST\" на неподдерживаемый документ")
    @Description("Проверить, что получаем количество документов заданного типа \"REQUEST\" на неподдерживаемый документ")
    void getTheNumberOfDocumentsOfTheSpecifiedRequestTypeForAnUnsupportedDocument() {
        ErknmData errorMessage = AccessSteps.getTheNumberOfDocumentsOfTheSpecifiedRequestTypeForAnUnsupportedDocument(
                "REQ", SC_NOT_FOUND);
        AccessSteps.verifyThatWeReceiveTheNumberOfDocumentsOfTheSpecifiedTypeRequestForAnUnsupportedDocument(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED_FOR_RECEIPT.content);
    }

    @Test
    @AllureId("33849")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить количество документов заданного типа \"REQUEST\" с методом POST")
    @Description("Проверить, что получаем количество документов заданного типа \"REQUEST\" с методом POST")
    void getTheNumberOfDocumentsOfTheSpecifiedTypeRequestWithThePostMethod() {
        ErknmData errorMessage = AccessSteps.getTheNumberOfDocumentsOfTheSpecifiedTypeRequestWithThePostMethod(
                "REQUEST", SC_INTERNAL_SERVER_ERROR);
        AccessSteps.checkThatWeGetTheNumberOfDocumentsOfTheSpecifiedTypeRequestWithThePostMethod(errorMessage, REQUEST_METHOD_POST.content);
    }

    @Test
    @AllureId("33851")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить документы  заданного типа \"REQUEST\" по массиву идентификаторов с двумя типами документа")
    @Description("Проверить, что получаем документы  заданного типа \"REQUEST\" по массиву идентификаторов с двумя типами документа")
    void getDocumentsOfTheSpecifiedTypeRequestByAnArrayOfIdentifiersWithTwoDocumentTypes() {
        ErknmData errorMessage = AccessSteps.getDocumentsOfTheSpecifiedTypeRequestByAnArrayOfIdentifiersWithTwoDocumentTypes(
                "REQUEST", "REQUEST", SC_BAD_REQUEST);
        AccessSteps.checkThatWeReceiveDocumentsOfTheSpecifiedRequestTypeByAnArrayOfIdentifiersWithTwoDocumentTypes(errorMessage, IDEENTIFIERS_INVALID_REQUEST.content);
    }

    @Test
    @AllureId("33852")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить документы  заданного типа \"REQUEST\" по массиву идентификаторов со всеми пустыми полями")
    @Description("Проверить, что получаем документы  заданного типа \"REQUEST\" по массиву идентификаторов со всеми пустыми полями")
    void getDocumentsOfTheSpecifiedTypeRequestByArrayOfIdentifiersWithAllFieldsEmpty() {
        ErknmData errorMessage = AccessSteps.getDocumentsOfTheSpecifiedTypeRequestByArrayOfIdentifiersWithAllFieldsEmpty(
                "NULL", SC_BAD_REQUEST);
        AccessSteps.checkThatWeReceiveDocumentsOfTheSpecifiedRequestTypeByArrayOfIdentifiersWithAllFieldsEmpty(errorMessage, JSON_PARSE_ERROR_REQUEST.content);
    }

    @Test
    @AllureId("33853")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить документы  заданного типа \"REQUEST\" по массиву идентификаторов с одним пустым полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем документы  заданного типа \"REQUEST\" по массиву идентификаторов с одним пустым полем \"anyDocumentTypeCode\"")
    void getDocumentsOfTheSpecifiedTypeRequestByAnArrayOfIdentifiersWithOneEmptyFieldAnyDocumentTypeCode() {
        ErknmData errorMessage = AccessSteps.getDocumentsOfTheSpecifiedTypeRequestByAnArrayOfIdentifiersWithOneEmptyFieldAnyDocumentTypeCode(
                "NULL", SC_NOT_FOUND);
        AccessSteps.checkThatWeReceiveDocumentsOfTheSpecifiedRequestTypeByAnArrayOfIdentifiersWithOneEmptyFieldAnyDocumentTypeCode(errorMessage, RETRIEVING_DOCUMENTS_OF_GIVEN_TYPE.content);
    }

    @Test
    @AllureId("33854")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить документы  заданного типа \"REQUEST\" по массиву идентификаторов с одним пустым полем \"ids\"")
    @Description("Проверить, что получаем документы  заданного типа \"REQUEST\" по массиву идентификаторов с одним пустым полем \"ids\"")
    void getDocumentsOfTheSpecifiedTypeRequestByAnArrayOfIdentifiersWithOneEmptyIdsField() {
        ErknmData errorMessage = AccessSteps.getDocumentsOfTheSpecifiedTypeRequestByAnArrayOfIdentifiersWithOneEmptyIdsField(
                "REQUEST", SC_BAD_REQUEST);
        AccessSteps.checkThatWeReceiveDocumentsOfTheSpecifiedRequestTypeByArrayOfIdentifiersWithOneEmptyIdsField(errorMessage, JSON_PARSE_ERROR_REQUEST.content);
    }

    @Test
    @AllureId("33785")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить полную информацию записи лога документа виртуальной сущности с одним пустым полем \"logId\"")
    @Description("Проверить, что получаем полную информацию записи лога документа виртуальной сущности с одним пустым полем \"logId\"")
    void getTheFullLogEntryInformationOfVirtualEntityDocumentWithOneEmptyLogIdField() {
        ErknmData errorMessage = AccessSteps.getTheFullLogEntryInformationOfVirtualEntityDocumentWithOneEmptyLogIdField("NULL", SC_NOT_FOUND);
        AccessSteps.verifyThatWeReceiveCompleteLogEntryInformationForVirtualEntityDocumentWithOneEmptyLogIdField(errorMessage, ERROR_RETRIEVING_LOG_ENTRY.content);
    }

    @Test
    @AllureId("33786")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить полную информацию записи лога документа виртуальной сущности из спецсимволов")
    @Description("Проверить, что получаем полную информацию записи лога документа виртуальной сущности из спецсимволов")
    void getFullLogEntryInformationOfVirtualEntityDocumentFromSpecialCharacters() {
        ErknmData errorMessage = AccessSteps.getFullLogEntryInformationOfVirtualEntityDocumentFromSpecialCharacters("!", SC_NOT_FOUND);
        AccessSteps.verifyThatWeReceiveCompleteLogEntryInformationForVirtualEntityDocumentFromSpecialCharacters(errorMessage, ERROR_RETRIEVING_LOG_ENTRY.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2457")
    @AllureId("33787")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить полную информацию записи лога документа виртуальной сущности с недостающими правами")
    @Description("Проверить, что получаем полную информацию записи лога документа виртуальной сущности с недостающими правами")
    void getFullLogEntryInformationForVirtualEntityDocumentWithMissingPermissions() {
        ErknmData errorMessage = AccessSteps.getFullLogEntryInformationForVirtualEntityDocumentWithMissingPermissions(getDocumentValue("ACCESS_LOG_ID"), SC_FORBIDDEN);
        AccessSteps.verifyThatWeReceiveCompleteLogEntryInformationForVirtualEntityDocumentWithMissingRights(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("33788")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить полную информацию записи лога документа виртуальной сущности с методом POST")
    @Description("Проверить, что получаем полную информацию записи лога документа виртуальной сущности с методом POST")
    void getFullLogEntryInformationOfVirtualEntityDocumentWithThePostMethod() {
        ErknmData errorMessage = AccessSteps.getFullLogEntryInformationOfVirtualEntityDocumentWithThePostMethod(getDocumentValue("ACCESS_LOG_ID"), SC_INTERNAL_SERVER_ERROR);
        AccessSteps.verifyThatWeReceiveCompleteLogEntryInformationForVirtualEntityDocumentWithThePostMethod(errorMessage, REQUEST_METHOD_POST.content);
    }

    @Test
    @AllureId("33881")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить документ заданного типа \"REQUEST\" по идентификатору с двумя типами документа")
    @Description("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору с двумя типами документа")
    void getDocumentOfTheSpecifiedTypeRequestByIdentifierWithTwoDocumentTypes() {
        ErknmData errorMessage = AccessSteps.getDocumentOfTheSpecifiedTypeRequestByIdentifierWithTwoDocumentTypes("REQUEST",
                "REQUEST", getDocumentValue("ACCESS_CRUD_FETCH_ID"), SC_BAD_REQUEST);
        AccessSteps.checkThatWeReceiveDocumentOfTheSpecifiedRequestTypeByIdentifierWithTwoDocumentTypes(errorMessage, INVALID_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("33882")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить документ заданного типа \"REQUEST\" по идентификатору со всеми пустыми полями")
    @Description("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору со всеми пустыми полями")
    void getDocumentOfTheSpecifiedTypeRequestByIdentifierWithAllFieldsEmpty() {
        ErknmData errorMessage = AccessSteps.getDocumentOfTheSpecifiedTypeRequestByIdentifierWithAllFieldsEmpty(
                "NULL", "NULL", SC_NOT_FOUND);
        AccessSteps.checkThatWeReceiveDocumentOfTheSpecifiedRequestTypeByIdentifierWithAllFieldsEmpty(errorMessage, RESOURCE_NOT_FOUND_DOCUMENT.content);
    }

    @Test
    @AllureId("33883")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить документы  заданного типа \"REQUEST\" по массиву идентификаторов из спецсимволов")
    @Description("Проверить, что получаем документы  заданного типа \"REQUEST\" по массиву идентификаторов из спецсимволов")
    void getDocumentsOfTheSpecifiedTypeRequestByAnArrayOfIdentifiersContainingSpecialCharacters() {
        ErknmData errorMessage = AccessSteps.getDocumentsOfTheSpecifiedTypeRequestByAnArrayOfIdentifiersContainingSpecialCharacters(
                "!", SC_BAD_REQUEST);
        AccessSteps.checkThatWeReceiveDocumentsOfTheSpecifiedRequestTypeUsingAnArrayOfIdentifiersContainingSpecialCharacters(errorMessage, RETRIEVING_DOCUMENTS_OF_GIVEN_TYPES.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2475")
    @AllureId("33866")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить документы  заданного типа \"REQUEST\" по массиву идентификаторов с недостающими правами")
    @Description("Проверить, что получаем документы  заданного типа \"REQUEST\" по массиву идентификаторов с недостающими правами")
    void getDocumentsOfTheSpecifiedRequestTypeByAnArrayOfIdentifiersWithMissingRights() {
        ErknmData errorMessage = AccessSteps.getDocumentsOfTheSpecifiedRequestTypeByAnArrayOfIdentifiersWithMissingRights(
                "REQUEST", SC_FORBIDDEN);
        AccessSteps.verifyThatWeReceiveDocumentsOfTheSpecifiedRequestTypeByTheArrayOfIdentifiersWithMissingRights(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("33868")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить документ заданного типа \"REQUEST\" по идентификатору с одним пустым полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору с одним пустым полем \"anyDocumentTypeCode\"")
    void getDocumentOfTheSpecifiedTypeRequestByIdentifierWithOneEmptyFieldAnyDocumentTypeCode() {
        ErknmData errorMessage = AccessSteps.getDocumentOfTheSpecifiedTypeRequestByIdentifierWithOneEmptyFieldAnyDocumentTypeCode
                ("NULL", getDocumentValue("ACCESS_CRUD_FETCH_ID"), SC_NOT_FOUND);
        AccessSteps.checkThatWeReceiveDocumentOfTheSpecifiedRequestTypeByIdentifierWithOneEmptyFieldAnyDocumentTypeCode(errorMessage, RESOURCE_NOT_FOUND_DOCUMENT.content);
    }

    @Test
    @AllureId("33868")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить документы  заданного типа \"REQUEST\" по массиву идентификаторов на неподдерживаемый документ")
    @Description("Проверить, что получаем документы  заданного типа \"REQUEST\" по массиву идентификаторов на неподдерживаемый документ")
    void getDocumentsOfTheSpecifiedTypeRequestByAnArrayOfIdentifiersForAnUnsupportedDocument() {
        ErknmData errorMessage = AccessSteps.getDocumentsOfTheSpecifiedTypeRequestByAnArrayOfIdentifiersForAnUnsupportedDocument(
                "REQ", SC_NOT_FOUND);
        AccessSteps.checkThatWeReceiveDocumentsOfTheSpecifiedRequestTypeUsingAnArrayOfIdentifiersForAnUnsupportedDocument(errorMessage, DOCUMENT_TYPE_NOT_SUPPORTES_ARRAY.content);
    }

    @Test
    @AllureId("33869")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить документы  заданного типа \"REQUEST\" по массиву идентификаторов с методом GET")
    @Description("Проверить, что получаем документы  заданного типа \"REQUEST\" по массиву идентификаторов с методом GET")
    void getDocumentsOfTheSpecifiedTypeRequestByAnArrayOfIdentifiersWithTheGetMethod() {
        ErknmData errorMessage = AccessSteps.getDocumentsOfTheSpecifiedTypeRequestByAnArrayOfIdentifiersWithTheGetMethod(
                "REQUEST", SC_INTERNAL_SERVER_ERROR);
        AccessSteps.checkThatWeReceiveDocumentsOfTheSpecifiedRequestTypeUsingAnArrayOfIdentifiersWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("33884")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить документ заданного типа \"REQUEST\" по идентификатору с одним пустым полем \"id\"")
    @Description("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору с одним пустым полем \"id\"")
    void getDocumentOfTheSpecifiedTypeRequestByIdentifierWithOneEmptyFieldId() {
        ErknmData errorMessage = AccessSteps.getDocumentOfTheSpecifiedTypeRequestByIdentifierWithOneEmptyFieldId
                ("REQUEST", "NULL", SC_NOT_FOUND);
        AccessSteps.checkThatWeReceiveDocumentOfTheSpecifiedRequestTypeByIdentifierWithOneEmptyFieldId(errorMessage, DOCUMENT_NOT_FOUND_ID.content);
    }

    @Test
    @AllureId("33907")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить документ заданного типа \"REQUEST\" по идентификатору из спецсимволов")
    @Description("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору из спецсимволов")
    void getDocumentOfTheSpecifiedTypeRequestByIdentifierWithFromSpecialCharacters() {
        ErknmData errorMessage = AccessSteps.getDocumentOfTheSpecifiedTypeRequestByIdentifierWithFromSpecialCharacters
                ("!", getDocumentValue("ACCESS_CRUD_FETCH_ID"), SC_BAD_REQUEST);
        AccessSteps.checkThatWeReceiveDocumentOfTheSpecifiedRequestTypeByIdentifierWithFromSpecialCharacters(errorMessage, INVALID_DOCUMENT_TYPE_SHORT_CODE_RECEIVING.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2498")
    @AllureId("33911")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить документ заданного типа \"REQUEST\" по идентификатору с недостающими правами")
    @Description("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору с недостающими правами")
    void getDocumentOfTheSpecifiedTypeRequestByIdentifierWithMissingRights() {
        ErknmData errorMessage = AccessSteps.getDocumentOfTheSpecifiedTypeRequestByIdentifierWithMissingRights
                ("REQUEST", getDocumentValue("ACCESS_CRUD_FETCH_ID"), SC_FORBIDDEN);
        AccessSteps.verifyThatWeReceiveDocumentOfTheSpecifiedRequestTypeByIdentifierWithMissingRights(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("33912")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить документ заданного типа \"REQUEST\" по идентификатору на неподдерживаемый документ")
    @Description("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору на неподдерживаемый документ")
    void getDocumentOfTheSpecifiedTypeRequestByIdentifierToAnUnsupportedDocument() {
        ErknmData errorMessage = AccessSteps.getDocumentOfTheSpecifiedTypeRequestByIdentifierToAnUnsupportedDocument
                ("REQ", getDocumentValue("ACCESS_CRUD_FETCH_ID"), SC_NOT_FOUND);
        AccessSteps.checkThatWeReceiveDocumentOfTheSpecifiedRequestTypeByIdentifierToAnUnsupportedDocument(errorMessage, DOCUMENT_TYPE_IS_NOT_SUPPORTED_FOR_RECEIVED.content);
    }

    @Test
    @AllureId("33922")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить документ заданного типа \"REQUEST\" по идентификатору с методом POST")
    @Description("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору с методом POST")
    void getDocumentOfTheSpecifiedTypeRequestByIdentifierWithThePostMethod() {
        ErknmData errorMessage = AccessSteps.getDocumentOfTheSpecifiedTypeRequestByIdentifierWithThePostMethod
                ("REQUEST", getDocumentValue("ACCESS_CRUD_FETCH_ID"), SC_INTERNAL_SERVER_ERROR);
        AccessSteps.checkThatWeReceiveDocumentOfTheSpecifiedRequestTypeByIdentifierWithThePostMethod(errorMessage, REQUEST_METHOD_POST.content);
    }

    @Test
    @AllureId("33928")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить постраничные документы заданного типа \"REQUEST\" с двумя типами документа")
    @Description("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" с двумя типами документа")
    void getPageByPageDocumentsOfTheSpecifiedRequestTypeWithTwoDocumentTypes() {
        ErknmData errorMessage = AccessSteps.getPageByPageDocumentsOfTheSpecifiedRequestTypeWithTwoDocumentTypes
                ("REQUEST", "REQUEST", "0", "16", SC_BAD_REQUEST);
        AccessSteps.verifyThatWeReceivePageByPageDocumentsOfTheSpecifiedRequestTypeWithTwoDocumentTypes(errorMessage, FOR_INPUT_STRING_REQUEST.content);
    }

    @Test
    @AllureId("33929")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить постраничные документы заданного типа \"REQUEST\" со всеми пустыми полями")
    @Description("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" со всеми пустыми полями")
    void getPageByPageDocumentsOfTheSpecifiedRequestTypeWithAllFieldsEmpty() {
        ErknmData errorMessage = AccessSteps.getPageByPageDocumentsOfTheSpecifiedRequestTypeWithAllFieldsEmpty
                ("NULL", "NULL", "NULL", SC_BAD_REQUEST);
        AccessSteps.verifyThatWeReceivePageByPageDocumentsOfTheSpecifiedRequestTypeWithAllFieldsEmpty(errorMessage, FOR_INPUT_STRING_NULL.content);
    }

    @Test
    @AllureId("33930")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить постраничные документы заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    void getPageByPageDocumentsOfTheSpecifiedRequestTypeWithOneEmptyFieldAnyDocumentTypeCode() {
        ErknmData errorMessage = AccessSteps.getPageByPageDocumentsOfTheSpecifiedRequestTypeWithOneEmptyFieldAnyDocumentTypeCode
                ("NULL", "0", "16", SC_NOT_FOUND);
        AccessSteps.verifyThatWeReceivePageByPageDocumentsOfTheSpecifiedRequestTypeWithOneEmptyFieldAnyDocumentTypeCode(errorMessage, PAGE_BY_PAGE_RETRIEVING_DOCUMENTS_OF_GIVEN_TYPE.content);
    }

    @Test
    @AllureId("33931")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить постраничные документы заданного типа \"REQUEST\" с одним пустым полем \"pageNum\"")
    @Description("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" с одним пустым полем \"pageNum\"")
    void getPageByPageDocumentsOfTheSpecifiedRequestTypeWithOneEmptyFieldPageNum() {
        ErknmData errorMessage = AccessSteps.getPageByPageDocumentsOfTheSpecifiedRequestTypeWithOneEmptyFieldPageNum
                ("REQUEST", "NULL", "16", SC_BAD_REQUEST);
        AccessSteps.verifyThatWeReceivePageByPageDocumentsOfTheSpecifiedRequestTypeWithOneEmptyFieldPageNum(errorMessage, FOR_INPUT_STRING_NULL.content);
    }

    @Test
    @AllureId("33933")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить постраничные документы заданного типа \"REQUEST\" с одним пустым полем \"pageSize\"")
    @Description("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" с одним пустым полем \"pageSize\"")
    void getPageByPageDocumentsOfTheSpecifiedRequestTypeWithOneEmptyFieldPageSize() {
        ErknmData errorMessage = AccessSteps.getPageByPageDocumentsOfTheSpecifiedRequestTypeWithOneEmptyFieldPageSize
                ("REQUEST", "0", "NULL", SC_BAD_REQUEST);
        AccessSteps.verifyThatWeReceivePageByPageDocumentsOfTheSpecifiedRequestTypeWithOneEmptyFieldPageSize(errorMessage, FOR_INPUT_STRING_NULL.content);
    }

    @Test
    @AllureId("33934")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить постраничные документы заданного типа \"REQUEST\" из спецсимволов")
    @Description("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" из спецсимволов")
    void getPageByPageDocumentsOfTheSpecifiedRequestTypeFromSpecialCharacters() {
        ErknmData errorMessage = AccessSteps.getPageByPageDocumentsOfTheSpecifiedRequestTypeFromSpecialCharacters
                ("!", "0", "16", SC_BAD_REQUEST);
        AccessSteps.verifyThatWeReceivePageByPageDocumentsOfTheSpecifiedRequestTypeFromSpecialCharacters(errorMessage, PAGE_BY_PAGE_RETRIEVAL_OF_DOCUMENTS_OF_GIVEN_TYPE.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2508")
    @AllureId("33935")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить постраничные документы заданного типа \"REQUEST\" с недостающими правами")
    @Description("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" с недостающими правами")
    void getPageByPageDocumentsOfTheSpecifiedRequestTypeWithMissingRights() {
        ErknmData errorMessage = AccessSteps.getPageByPageDocumentsOfTheSpecifiedRequestTypeWithMissingRights
                ("REQUEST", "0", "16", SC_FORBIDDEN);
        AccessSteps.verifyThatWeReceivePageByPageDocumentsOfTheSpecifiedRequestTypeWithTheMissingRights(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("33936")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить постраничные документы заданного типа \"REQUEST\" на неподдерживаемый документ")
    @Description("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" на неподдерживаемый документ")
    void getPageByPageDocumentsOfTheSpecifiedRequestTypeToAnUnsupportedDocument() {
        ErknmData errorMessage = AccessSteps.getPageByPageDocumentsOfTheSpecifiedRequestTypeToAnUnsupportedDocument
                ("REQ", "0", "16", SC_NOT_FOUND);
        AccessSteps.verifyThatWeReceivePageByPageDocumentsOfTheSpecifiedRequestTypeToAnUnsupportedDocument(errorMessage, PAGE_BY_PAGE_DOCUMENT_TYPE_NOT_SUPPORTES_ARRAY.content);
    }

    @Test
    @AllureId("33937")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить постраничные документы заданного типа \"REQUEST\" с методом POST")
    @Description("Проверить, что получаем постраничные документы заданного типа \"REQUEST\" с методом POST")
    void getPageByPageDocumentsOfTheSpecifiedRequestTypeWithThePostMethod() {
        ErknmData errorMessage = AccessSteps.getPageByPageDocumentsOfTheSpecifiedRequestTypeWithThePostMethod
                ("REQUEST", "0", "16", SC_INTERNAL_SERVER_ERROR);
        AccessSteps.verifyThatWeReceivePageByPageDocumentsOfTheSpecifiedRequestTypeWithThePostMethod(errorMessage, REQUEST_METHOD_POST_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("33943")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Поиск документов заданного типа \"REQUEST\" по узлам JSON с двумя типами документа")
    @Description("Проверить, что получаем поиск документов заданного типа \"REQUEST\" по узлам JSON с двумя типами документа")
    void searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithTwoDocumentTypes() throws IOException {
        ErknmData errorMessage = AccessSteps.searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithTwoDocumentTypes
                ("REQUEST", "REQUEST", SC_BAD_REQUEST);
        AccessSteps.verifyThatWeAreGettingSearchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithTwoDocumentTypes(errorMessage, SEARCH_FOR_DOCUMENTS_OF_GIVEN_TYPE_BY_NODES.content);
    }

    @Test
    @AllureId("33944")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Поиск документов заданного типа \"REQUEST\" по узлам JSON со всеми пустыми полями")
    @Description("Проверить, что получаем поиск документов заданного типа \"REQUEST\" по узлам JSON со всеми пустыми полями")
    void searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithAllFieldsEmpty() throws IOException {
        ErknmData errorMessage = AccessSteps.searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithAllFieldsEmpty
                ("NULL", SC_NOT_FOUND);
        AccessSteps.verifyThatWeAreGettingSearchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithAllFieldsEmpty(errorMessage, SEARCH_DOCUMENT_TYPE_IS_NOT_SUPPORTED_FOR_RECEIVED.content);
    }

    @Test
    @AllureId("33945")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Поиск документов заданного типа \"REQUEST\" по узлам JSON с одним пустым полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем поиск документов заданного типа \"REQUEST\" по узлам JSON с одним пустым полем \"anyDocumentTypeCode\"")
    void searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithOneEmptyFieldAnyDocumentTypeCode() throws IOException {
        ErknmData errorMessage = AccessSteps.searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithOneEmptyFieldAnyDocumentTypeCode
                ("NULL", SC_NOT_FOUND);
        AccessSteps.verifyThatWeAreGettingSearchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithOneEmptyFieldAnyDocumentTypeCode(errorMessage, SEARCH_DOCUMENT_TYPE_IS_NOT_SUPPORTED_FOR_RECEIVED.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2511")
    @AllureId("33946")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Поиск документов заданного типа \"REQUEST\" по узлам JSON с одним пустым полем \"queryNode\"")
    @Description("Проверить, что получаем поиск документов заданного типа \"REQUEST\" по узлам JSON с одним пустым полем \"queryNode\"")
    void searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithOneEmptyFieldQueryNode() throws IOException {
        ErknmData errorMessage = AccessSteps.searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithOneEmptyFieldQueryNode
                ("REQUEST", SC_NOT_FOUND);
        AccessSteps.verifyThatWeAreGettingSearchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithOneEmptyQueryNodeField(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("33951")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Поиск документов заданного типа \"REQUEST\" по узлам JSON из спецсимволов")
    @Description("Проверить, что получаем поиск документов заданного типа \"REQUEST\" по узлам JSON из спецсимволов")
    void searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesFromSpecialCharacters() throws IOException {
        ErknmData errorMessage = AccessSteps.searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesFromSpecialCharacters
                ("!", SC_BAD_REQUEST);
        AccessSteps.verifyThatWeAreGettingSearchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesFromSpecialCharacters(errorMessage, SEARCH_DOCUMENT_TYPE_IS_NOT_SUPPORTED_FOR_RECEIVED_ERRONEOUS_REQUEST.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2514")
    @AllureId("33952")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Поиск документов заданного типа \"REQUEST\" по узлам JSON с недостающими правами")
    @Description("Проверить, что получаем поиск документов заданного типа \"REQUEST\" по узлам JSON с недостающими правами")
    void searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithMissingRights() throws IOException {
        ErknmData errorMessage = AccessSteps.searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithMissingRights
                ("REQUEST", SC_FORBIDDEN);
        AccessSteps.verifyThatWeAreGettingSearchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithMissingPermissions(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("33953")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Поиск документов заданного типа \"REQUEST\" по узлам JSON на неподдерживаемый документ")
    @Description("Проверить, что получаем поиск документов заданного типа \"REQUEST\" по узлам JSON на неподдерживаемый документ")
    void searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesToAnUnsupportedDocument() throws IOException {
        ErknmData errorMessage = AccessSteps.searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesToAnUnsupportedDocument
                ("REQ", SC_NOT_FOUND);
        AccessSteps.verifyThatWeAreGettingSearchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesToAnUnsupportedDocument(errorMessage, SEARCH_DOCUMENT_TYPE_IS_NOT_SUPPORTED_FOR_RECEIVED.content);
    }

    @Test
    @AllureId("33954")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Поиск документов заданного типа \"REQUEST\" по узлам JSON с методом GET")
    @Description("Проверить, что получаем поиск документов заданного типа \"REQUEST\" по узлам JSON с методом GET")
    void searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithTheGetMethod() throws IOException {
        ErknmData errorMessage = AccessSteps.searchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithTheGetMethod
                ("REQUEST", SC_INTERNAL_SERVER_ERROR);
        AccessSteps.verifyThatWeAreGettingSearchForDocumentsOfTheSpecifiedRequestTypeByJsonNodesWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("33961")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Поиск идентификатора документов заданного типа \"REQUEST\" с двумя типами документа")
    @Description("Проверить, что получаем поиск идентификатора документов заданного типа \"REQUEST\" с двумя типами документа")
    void searchForDocumentIdentifierOfTheGivenTypeRequestWithTwoDocumentTypes() throws IOException {
        ErknmData errorMessage = AccessSteps.searchForDocumentIdentifierOfTheGivenTypeRequestWithTwoDocumentTypes
                ("REQUEST", "REQUEST", SC_BAD_REQUEST);
        AccessSteps.verifyThatWeAreGettingSearchForTheDocumentIdentifierOfTheSpecifiedTypeRequestWithTwoDocumentTypes(errorMessage, SEARCH_FOR_DOCUMENT_IDENTIFIERS_OF_GIVEN_TYPE.content);
    }

    @Test
    @AllureId("33962")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Поиск идентификатора документов заданного типа \"REQUEST\" со всеми пустыми полями")
    @Description("Проверить, что получаем поиск идентификатора документов заданного типа \"REQUEST\" со всеми пустыми полями")
    void searchForDocumentIdentifierOfTheGivenTypeRequestWithAllFieldsEmpty() throws IOException {
        ErknmData errorMessage = AccessSteps.searchForDocumentIdentifierOfTheGivenTypeRequestWithAllFieldsEmpty
                ("NULL", SC_NOT_FOUND);
        AccessSteps.verifyThatWeAreGettingSearchForTheDocumentIdentifierOfTheSpecifiedTypeRequestWithAllFieldsEmpty(errorMessage, SEARCH_FOR_DOCUMENT_IDENTIFIERS_DOCUMENT_TYPE_IS_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("33963")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Поиск идентификатора документов заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем поиск идентификатора документов заданного типа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    void searchForDocumentIdentifierOfTheGivenTypeRequestWithOneEmptyFieldAnyDocumentTypeCode() throws IOException {
        ErknmData errorMessage = AccessSteps.searchForDocumentIdentifierOfTheGivenTypeRequestWithOneEmptyFieldAnyDocumentTypeCode
                ("NULL", SC_NOT_FOUND);
        AccessSteps.verifyThatWeAreGettingSearchForTheDocumentIdentifierOfTheSpecifiedTypeRequestWithOneEmptyFieldAnyDocumentTypeCode(errorMessage, SEARCH_FOR_DOCUMENT_IDENTIFIERS_DOCUMENT_TYPE_IS_NOT_SUPPORTED.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2521")
    @AllureId("33964")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Поиск идентификатора документов заданного типа \"REQUEST\" с одним пустым полем \"queryNode\"")
    @Description("Проверить, что получаем поиск идентификатора документов заданного типа \"REQUEST\" с одним пустым полем \"queryNode\"")
    void searchForDocumentIdentifierOfTheGivenTypeRequestWithOneEmptyFieldQueryNode() throws IOException {
        ErknmData errorMessage = AccessSteps.searchForDocumentIdentifierOfTheGivenTypeRequestWithOneEmptyFieldQueryNode
                ("REQUEST", SC_NOT_FOUND);
        AccessSteps.verifyThatWeAreGettingSearchForDocumentIdentifierOfTheSpecifiedTypeRequestWithOneEmptyFieldQueryNode(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("33988")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Поиск идентификатора документов заданного типа \"REQUEST\" из спецсимволов")
    @Description("Проверить, что получаем поиск идентификатора документов заданного типа \"REQUEST\" из спецсимволов")
    void searchForDocumentIdentifierOfTheGivenTypeRequestFromSpecialCharacters() throws IOException {
        ErknmData errorMessage = AccessSteps.searchForDocumentIdentifierOfTheGivenTypeRequestFromSpecialCharacters
                ("!", SC_BAD_REQUEST);
        AccessSteps.verifyThatWeAreGettingSearchForTheDocumentIdentifierOfTheSpecifiedTypeRequestFromSpecialCharacters(errorMessage, SEARCH_FOR_DOCUMENT_IDENTIFIERS_DOCUMENT_INVALID_DOCUMENT.content);
    }

    @Test
    @AllureId("33989")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Поиск идентификатора документов заданного типа \"REQUEST\" на неподдерживаемый документ")
    @Description("Проверить, что получаем поиск идентификатора документов заданного типа \"REQUEST\" на неподдерживаемый документ")
    void searchForDocumentIdentifierOfTheGivenTypeRequestToAnUnsupportedDocument() throws IOException {
        ErknmData errorMessage = AccessSteps.searchForDocumentIdentifierOfTheGivenTypeRequestToAnUnsupportedDocument
                ("REQ", SC_NOT_FOUND);
        AccessSteps.verifyThatWeAreGettingSearchForTheDocumentIdentifierOfTheSpecifiedTypeRequestToAnUnsupportedDocument(errorMessage, SEARCH_FOR_DOCUMENT_IDENTIFIERS_DOCUMENT_TYPE_IS_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("33990")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Поиск идентификатора документов заданного типа \"REQUEST\" с методом GET")
    @Description("Проверить, что получаем поиск идентификатора документов заданного типа \"REQUEST\" с методом GET")
    void searchForDocumentIdentifierOfTheGivenTypeRequestWithTheGetMethod() throws IOException {
        ErknmData errorMessage = AccessSteps.searchForDocumentIdentifierOfTheGivenTypeRequestWithTheGetMethod
                ("REQUEST", SC_INTERNAL_SERVER_ERROR);
        AccessSteps.verifyThatWeAreGettingSearchForTheDocumentIdentifierOfTheSpecifiedTypeRequestWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2540")
    @AllureId("34003")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Поиск идентификатора документов заданного типа \"REQUEST\" с недостающими правами")
    @Description("Проверить, что получаем поиск идентификатора документов заданного типа \"REQUEST\" с недостающими правами")
    void searchForDocumentIdentifierOfTheGivenTypeRequestWithMissingRights() throws IOException {
        ErknmData errorMessage = AccessSteps.searchForDocumentIdentifierOfTheGivenTypeRequestWithMissingRights
                ("REQUEST", SC_FORBIDDEN);
        AccessSteps.verifyThatWeAreReceivingSearchForTheIdentifierOfDocumentsOfTheSpecifiedTypeRequestWithMissingRights(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("34004")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить описание типа документа \"REQUEST\" с двумя типами документа")
    @Description("Проверить, что получаем описание типа документа \"REQUEST\" с двумя типами документа")
    void getDescriptionOfTheDocumentTypeRequestWithTwoDocumentTypes() {
        ErknmData errorMessage = AccessSteps.getDescriptionOfTheDocumentTypeRequestWithTwoDocumentTypes
                ("REQUEST", "REQUEST", SC_BAD_REQUEST);
        AccessSteps.verifyThatWeReceiveRequestDocumentTypeDescriptionWithTwoDocumentTypes(errorMessage, GETTING_DOCUMENT_TYPE_DESCRIPTION_INVALID_REQUEST.content);
    }

    @Test
    @AllureId("34005")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить описание типа документа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    @Description("Проверить, что получаем описание типа документа \"REQUEST\" с одним пустым полем \"anyDocumentTypeCode\"")
    void getDescriptionOfTheDocumentTypeRequestWithOneEmptyFieldAnyDocumentTypeCode() {
        ErknmData errorMessage = AccessSteps.getDescriptionOfTheDocumentTypeRequestWithOneEmptyFieldAnyDocumentTypeCode
                ("NULL", SC_NOT_FOUND);
        AccessSteps.verifyThatWeReceiveRequestDocumentTypeDescriptionWithOneEmptyFieldAnyDocumentTypeCode(errorMessage, GETTING_DOCUMENT_TYPE_DESCRIPTION_RESOURCE_NOT_FOUND.content);
    }

    @Test
    @AllureId("34053")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить описание типа документа \"REQUEST\" из спецсимволов")
    @Description("Проверить, что получаем описание типа документа \"REQUEST\" из спецсимволов")
    void getDescriptionOfTheDocumentTypeRequestFromSpecialCharacters() {
        ErknmData errorMessage = AccessSteps.getDescriptionOfTheDocumentTypeRequestFromSpecialCharacters
                ("!", SC_BAD_REQUEST);
        AccessSteps.verifyThatWeReceiveRequestDocumentTypeDescriptionFromSpecialCharacters(errorMessage, GETTING_DOCUMENT_TYPE_DESCRIPTION_INVALID_REQUEST_SHORT_CODE.content);
    }

    @Test
    @AllureId("34059")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить описания всех типов документов с методом POST")
    @Description("Проверить, что получаем описания всех типов документов с методом POST")
    void getDescriptionsOfAllDocumentTypesWithThePostMethod() {
        ErknmData errorMessage = AccessSteps.getDescriptionsOfAllDocumentTypesWithThePostMethod(SC_INTERNAL_SERVER_ERROR);
        AccessSteps.verifyThatWeReceiveDescriptionsOfAllDocumentTypesWithThePostMethod(errorMessage, REQUEST_METHOD_POST_NOT_SUPPORTED.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2565")
    @AllureId("34054")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить описания всех типов документов с недостающими правами")
    @Description("Проверить, что получаем описания всех типов документов с недостающими правами")
    void getDescriptionsOfAllDocumentTypesWithMissingPermissions() {
        ErknmData errorMessage = AccessSteps.getDescriptionsOfAllDocumentTypesWithMissingPermissions(SC_FORBIDDEN);
        AccessSteps.verifyThatWeReceiveDescriptionsOfAllTypesOfDocumentsWithMissingRights(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("34067")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Предоставить права доступа по заявке на неподдерживаемый id")
    @Description("Проверить, что получаем права доступа по заявке на неподдерживаемый id")
    void grantAccessRightsForRequestToAnUnsupportedId() {
        ErknmData errorMessage = AccessSteps.grantAccessRightsForRequestToAnUnsupportedId("5ff9cf3b-824b-4572-ac32-bc410579225", SC_NOT_FOUND);
        AccessSteps.verifyThatWeAreReceivingAccessRightsForRequestToAnUnsupportedId(errorMessage, GRANT_ACCESS_RIGHTS_FOR_REQUEST_RESOURCE_NOT_FOUND.content);
    }

    @Test
    @AllureId("34068")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Предоставить права доступа по заявке с методом GET")
    @Description("Проверить, что получаем права доступа по заявке с методом GET")
    void grantAccessRightsForRequestWithTheGetMethod() {
        ErknmData errorMessage = AccessSteps.grantAccessRightsForRequestWithTheGetMethod(getDocumentValue("ACCESS_LOG_ID_DOC"), SC_INTERNAL_SERVER_ERROR);
        AccessSteps.verifyThatWeAreReceivingAccessRightsForRequestWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34069")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить списки ролей для предоставления прав доступа с несколькими ролями")
    @Description("Проверить, что получаем списки ролей для предоставления прав доступа с несколькими ролями")
    void getListsOfRolesToGrantAccessRightsToMultipleRoles() {
        RolesListItem[] errorMessage = AccessSteps.getListsOfRolesToGrantAccessRightsToMultipleRoles("Район", "Район", SC_OK);
        verifyThatWeAreReceivingRoleListsToGrantAccessRightsToMultipleRoles(errorMessage);
    }

    @Test
    @AllureId("34064")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Предоставить права доступа по заявке с одним пустым полем \"requestId\"")
    @Description("Проверить, что получаем права доступа по заявке с одним пустым полем \"requestId\"")
    void grantAccessRightsForRequestWithOneEmptyRequestIdField() {
        ErknmData errorMessage = AccessSteps.grantAccessRightsForRequestWithOneEmptyRequestIdField("NULL", SC_NOT_FOUND);
        AccessSteps.verifyThatWeAreReceivingAccessRightsForRequestWithOneEmptyRequestIdField(errorMessage, GRANT_ACCESS_RIGHTS_FOR_REQUEST_RESOURCE_NOT_FOUND.content);
    }

    @Test
    @AllureId("34065")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Предоставить права доступа по заявке из спецсимволов")
    @Description("Проверить, что получаем права доступа по заявке из спецсимволов")
    void grantAccessRightsForRequestFromSpecialCharacters() {
        ErknmData errorMessage = AccessSteps.grantAccessRightsForRequestFromSpecialCharacters("!", SC_NOT_FOUND);
        AccessSteps.verifyThatWeAreReceivingAccessRightsForRequestFromSpecialCharacters(errorMessage, GRANT_ACCESS_RIGHTS_FOR_REQUEST_RESOURCE_NOT_FOUND.content);
    }


    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2573")
    @AllureId("34066")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Предоставить права доступа по заявке с недостающими правами")
    @Description("Проверить, что получаем права доступа по заявке с недостающими правами")
    void grantAccessRightsForRequestWithMissingRights() {
        ErknmData errorMessage = AccessSteps.grantAccessRightsForRequestWithMissingRights(getDocumentValue("ACCESS_LOG_ID_DOC"), SC_FORBIDDEN);
        AccessSteps.verifyThatWeAreReceivingAccessRightsForRequestWithMissingRights(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2565")
    @AllureId("34054")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить описание типа документа \"REQUEST\" с недостающими правами")
    @Description("Проверить, что получаем описание типа документа \"REQUEST\" с недостающими правами")
    void getDescriptionOfTheDocumentTypeRequestWithMissingRights() {
        ErknmData errorMessage = AccessSteps.getDescriptionOfTheDocumentTypeRequestWithMissingRights
                ("REQUEST", SC_FORBIDDEN);
        AccessSteps.verifyThatWeReceiveDescriptionOfTheRequestDocumentTypeWithMissingRights(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("34055")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить описание типа документа \"REQUEST\" с методом POST")
    @Description("Проверить, что получаем описание типа документа \"REQUEST\" с методом POST")
    void getDescriptionOfTheDocumentTypeRequestWithThePostMethod() {
        ErknmData errorMessage = AccessSteps.getDescriptionOfTheDocumentTypeRequestWithThePostMethod
                ("REQUEST", SC_INTERNAL_SERVER_ERROR);
        AccessSteps.verifyThatWeReceiveRequestDocumentTypeDescriptionWithThePostMethod(errorMessage, REQUEST_METHOD_POST.content);
    }

    @Test
    @AllureId("34070")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить списки ролей для предоставления прав доступа с полной ролью")
    @Description("Проверить, что получаем списки ролей для предоставления прав доступа с полной ролью")
    void getListsOfRolesToGrantAccessRightsWithFullRole() {
        RolesListItem[] listRoles = AccessSteps.getListsOfRolesToGrantAccessRightsWithFullRole("Мой район - Гость по планам работ", SC_OK);
        verifyThatWeAreReceivingRoleListsToGrantAccessRightsWithTheFullRole(listRoles, "Мой район - Гость по планам работ", "MYDISTRICT_GUEST_MP");
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2581")
    @AllureId("34073")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить списки ролей для предоставления прав доступа с недостающими правами")
    @Description("Проверить, что получаем списки ролей для предоставления прав доступа с недостающими правами")
    void getListsOfRolesToGrantAccessRightsWithMissingRights() {
        ErknmData errorMessage = AccessSteps.getListsOfRolesToGrantAccessRightsWithMissingRights("Район", SC_FORBIDDEN);
        AccessSteps.verifyThatWeReceiveListsOfRolesToGrantAccessRightsWithMissingRights(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("34071")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить списки ролей для предоставления прав доступа с одним пустым полем \"roleName\"")
    @Description("Проверить, что получаем списки ролей для предоставления прав доступа с одним пустым полем \"roleName\"")
    void getListsOfRolesToGrantAccessRightsWithOneEmptyFieldRoleName() {
        RolesListItem[] listRoles = AccessSteps.getListsOfRolesToGrantAccessRightsWithOneEmptyFieldRoleName("NULL", SC_OK);
        verifyThatWeReceiveListsOfRolesForGrantingAccessRightsWithOneEmptyRoleNameField(listRoles);
    }

    @Test
    @AllureId("34072")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить списки ролей для предоставления прав доступа из спецсимволов")
    @Description("Проверить, что получаем списки ролей для предоставления прав доступа из спецсимволов")
    void getListsOfRolesToGrantAccessRightsFromSpecialCharacters() {
        Response response = AccessSteps.getListsOfRolesToGrantAccessRightsFromSpecialCharacters("%", SC_INTERNAL_SERVER_ERROR);
        verifyThatWeReceiveListsOfRolesForGrantingAccessRightsFromSpecialCharacters(response);
    }

    @Test
    @AllureId("34080")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить списки ролей для предоставления прав доступа на неподдерживаемую роль")
    @Description("Проверить, что получаем списки ролей для предоставления прав доступа на неподдерживаемую роль")
    void getListsOfRolesToGrantAccessRightsToAnUnsupportedRole() {
        Response response = AccessSteps.getListsOfRolesToGrantAccessRightsToAnUnsupportedRole("^", SC_BAD_REQUEST);
        verifyThatWeReceiveListsOfRolesForGrantingAccessRightsToAnUnsupportedRole(response);
    }

    @Test
    @AllureId("34081")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить списки ролей для предоставления прав доступа с методом POST")
    @Description("Проверить, что получаем списки ролей для предоставления прав доступа с методом POST")
    void getListsOfRolesToGrantAccessRightsWithThePostMethod() {
        ErknmData errorMessage = AccessSteps.getListsOfRolesToGrantAccessRightsWithThePostMethod("Район", SC_INTERNAL_SERVER_ERROR);
        AccessSteps.verifyThatWeReceiveListsOfRolesForGrantingAccessRightsWithThePostMethod(errorMessage, REQUEST_METHOD_POST_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34082")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить списки пользователей для предоставления прав доступа c полным ФИО")
    @Description("Проверить, что получаем списки пользователей для предоставления прав доступа c полным ФИО")
    void obtainListsOfUsersToGrantAccessRightsWithFullNames() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_REQUEST_AVAILABLE_FOR_TS_USER_LIST_RESPONSES"));
        Response response = AccessSteps.obtainListsOfUsersToGrantAccessRightsWithFullNames(getDocumentValue("ACCESS_REQUEST_AVAILABLE_FOR_TS_USER_LIST_FIO"), SC_OK);
        checkJsonEquality("Проверить, что получаем списки пользователей для предоставления прав доступа c полным ФИО",
                expectedResponse, response);
    }

    @Test
    @AllureId("34083")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить списки пользователей для предоставления прав доступа с несколькими ФИО")
    @Description("Проверить, что получаем списки пользователей для предоставления прав доступа с несколькими ФИО")
    void obtainListsOfUsersToGrantAccessRightsWithSeveralNames() {
        RolesListItem[] document = AccessSteps.obtainListsOfUsersToGrantAccessRightsWithSeveralNames("Тестовый", "Тестовый", SC_OK);
        verifyThatWeReceiveListsOfUsersForGrantingAccessRightsWithMultipleNames(document);
    }

    @Test
    @AllureId("34084")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить списки пользователей для предоставления прав доступа с одним пустым полем \"fio\"")
    @Description("Проверить, что получаем списки пользователей для предоставления прав доступа с одним пустым полем \"fio\"")
    void obtainListsOfUsersToGrantAccessRightsWithOneEmptyFieldFio() {
        RolesListItem[] document = AccessSteps.obtainListsOfUsersToGrantAccessRightsWithOneEmptyFieldFio("NULL", SC_OK);
        verifyThatWeReceiveListsOfUsersForGrantingAccessRightsWithOneEmptyFieldFio(document);
    }

    @Test
    @AllureId("34085")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить списки пользователей для предоставления прав доступа из спецсимволов")
    @Description("Проверить, что получаем списки пользователей для предоставления прав доступа из спецсимволов")
    void obtainListsOfUsersToGrantAccessRightsFromSpecialCharacters() {
        Response response = AccessSteps.obtainListsOfUsersToGrantAccessRightsFromSpecialCharacters("%", SC_INTERNAL_SERVER_ERROR);
        verifyThatWeReceiveListsOfUsersForGrantingAccessRightsFromSpecialCharacters(response);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2581")
    @AllureId("34086")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить списки пользователей для предоставления прав доступа с недостающими правами")
    @Description("Проверить, что получаем списки пользователей для предоставления прав доступа с недостающими правами")
    void obtainListsOfUsersToGrantAccessRightsWithMissingRights() {
        ErknmData errorMessage = AccessSteps.obtainListsOfUsersToGrantAccessRightsWithMissingRights("Тестовый", SC_FORBIDDEN);
        AccessSteps.verifyThatWeReceiveListsOfUsersToGrantAccessRightsWithMissingRights(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("34087")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить списки пользователей для предоставления прав доступа на неподдерживаемую ФИО")
    @Description("Проверить, что получаем списки пользователей для предоставления прав доступа на неподдерживаемую ФИО")
    void obtainListsOfUsersToGrantAccessRightsToAnUnsupportedFullName() {
        Response response = AccessSteps.obtainListsOfUsersToGrantAccessRightsToAnUnsupportedFullName("^", SC_BAD_REQUEST);
        verifyThatWeReceiveListsOfRolesForGrantingAccessRightsToAnUnsupportedFullName(response);
    }

    @Test
    @AllureId("34088")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Получить списки пользователей для предоставления прав доступа с методом POST")
    @Description("Проверить, что получаем списки пользователей для предоставления прав доступа с методом POST")
    void obtainListsOfUsersToGrantAccessRightsWithThePostMethod() {
        ErknmData errorMessage = AccessSteps.obtainListsOfUsersToGrantAccessRightsWithThePostMethod("Тестовый", SC_INTERNAL_SERVER_ERROR);
        AccessSteps.verifyThatWeReceiveListsOfRolesForGrantingAccessRightsWithThePostMethods(errorMessage, REQUEST_METHOD_POST_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34056")
    @Owner("Gordienko")
    @Layer("api")
    @DisplayName("Получить описание типа документа \"MAIL\"")
    @Description("Проверить, что получаем описание типа документа \"MAIL\"")
    void getDescriptionOfTheDocumentTypeMail() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ACCESS_DOCUMENT_TYPES_MAIL_RESPONSE"));
        Response response = AccessSteps.getDescriptionOfTheDocumentTypeMail("MAIL", SC_OK);
        checkJsonEquality("Проверить, что получаем описание типа документа \"MAIL\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("34104")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Отправить уведомление о предоставлении прав доступа в соответствии с заявкой с одним пустым полем \"documentId\"")
    @Description("Проверить, что получаем уведомление о предоставлении прав доступа в соответствии с заявкой с одним пустым полем \"documentId\"")
    void sendNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestWithOneEmptyDocumentIdField() {
        ErknmData errorMessage = AccessSteps.sendNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestWithOneEmptyDocumentIdField
                ("NULL", SC_NOT_FOUND);
        AccessSteps.verifyThatWeReceiveNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestWithOneEmptyDocumentIdField(errorMessage, SUBMIT_NOTIFICATION_OF_ACCESS_RIGHTS_GRANTED.content);
    }

    @Test
    @AllureId("34105")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Отправить уведомление о результатах рассмотрения заявки на предоставление прав доступа с одним пустым полем \"documentId\"")
    @Description("Проверить, что получаем уведомление о результатах рассмотрения заявки на предоставление прав доступа с одним пустым полем \"documentId\"")
    void sendNotificationAboutTheResultsOfReviewingAnApplicationForGrantingAccessRightsWithOneEmptyDocumentIdField() {
        ErknmData errorMessage = AccessSteps.sendNotificationAboutTheResultsOfReviewingAnApplicationForGrantingAccessRightsWithOneEmptyDocumentIdField
                ("NULL", SC_NOT_FOUND);
        AccessSteps.verifyThatWeReceiveNotificationAboutTheResultsOfTheReviewOfTheApplicationForGrantingAccessRightsWithOneEmptyDocumentIdField(errorMessage, SEND_NOTIFICATION_OF_THE_RESULTS_OF_THE_REVIEW.content);
    }

    @Test
    @AllureId("34092")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Отправить уведомление о предоставлении прав доступа в соответствии с заявкой из спецсимволов")
    @Description("Проверить, что получаем уведомление о предоставлении прав доступа в соответствии с заявкой из спецсимволов")
    void sendNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestFromSpecialCharacters() {
        ErknmData errorMessage = AccessSteps.sendNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestFromSpecialCharacters
                ("!", SC_NOT_FOUND);
        AccessSteps.verifyThatWeReceiveNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestFromSpecialCharacters(errorMessage, SUBMIT_NOTIFICATION_OF_ACCESS_RIGHTS_GRANTED.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2597")
    @AllureId("34106")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Отправить уведомление о результатах рассмотрения заявки на предоставление прав доступа из спецсимволов")
    @Description("Проверить, что получаем уведомление о результатах рассмотрения заявки на предоставление прав доступа из спецсимволов")
    void sendNotificationAboutTheResultsOfReviewingAnApplicationForGrantingAccessRightsFromSpecialCharacters() {
        ErknmData errorMessage = AccessSteps.sendNotificationAboutTheResultsOfReviewingAnApplicationForGrantingAccessRightsFromSpecialCharacters
                ("!", SC_NOT_FOUND);
        AccessSteps.verifyThatWeReceiveNotificationAboutTheResultsOfTheReviewOfTheApplicationForGrantingAccessRightsFromSpecialCharacters(errorMessage, SEND_NOTIFICATION_OF_THE_RESULTS_OF_THE_REVIEW.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2599")
    @AllureId("34106")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Отправить уведомление о предоставлении прав доступа в соответствии с заявкой с недостающими правами")
    @Description("Проверить, что получаем уведомление о предоставлении прав доступа в соответствии с заявкой с недостающими правами")
    void sendNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestWithMissingRights() {
        ErknmData errorMessage = AccessSteps.sendNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestWithMissingRights("a6d9bad2-07d4-424c-9e8f-d72a7088e3d8", SC_FORBIDDEN);
        AccessSteps.verifyThatWeReceiveNotificationAboutTheGrantingOfAccessRightsInAccordanceWithTheRequestWithMissingRights(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2591")
    @AllureId("34093")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Отправить уведомление о результатах рассмотрения заявки на предоставление прав доступа с недостающими правами")
    @Description("Проверить, что получаем уведомление о результатах рассмотрения заявки на предоставление прав доступа с недостающими правами")
    void sendNotificationAboutTheResultsOfReviewingAnApplicationForGrantingAccessRightsWithMissingRights() {
        ErknmData errorMessage = AccessSteps.sendNotificationAboutTheResultsOfReviewingAnApplicationForGrantingAccessRightsWithMissingRights
                ("a6d9bad2-07d4-424c-9e8f-d72a7088e3d8", SC_FORBIDDEN);
        AccessSteps.verifyThatWeReceiveNotificationOfTheResultsOfTheReviewOfTheApplicationForGrantingAccessRightsWithMissingRights(errorMessage, ERROR_UPDATING_DOCUMENT_REQUEST.content);
    }

    @Test
    @AllureId("34107")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Отправить уведомление о предоставлении прав доступа в соответствии с заявкой на неподдерживаемый документ")
    @Description("Проверить, что получаем уведомление о предоставлении прав доступа в соответствии с заявкой на неподдерживаемый документ")
    void sendNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestToAnUnsupportedDocument() {
        ErknmData errorMessage = AccessSteps.sendNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestToAnUnsupportedDocument
                ("a6d9bad2-07d4-424c-9e8f-d72a7088e3d8!", SC_NOT_FOUND);
        AccessSteps.verifyThatWeReceiveNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestToAnUnsupportedDocument(errorMessage, SUBMIT_NOTIFICATION_OF_ACCESS_RIGHTS_GRANTED.content);
    }

    @Test
    @AllureId("34108")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Отправить уведомление о результатах рассмотрения заявки на предоставление прав доступа на неподдерживаемый документ")
    @Description("Проверить, что получаем уведомление о результатах рассмотрения заявки на предоставление прав доступа на неподдерживаемый документ")
    void sendNotificationAboutTheResultsOfReviewingAnApplicationForGrantingAccessRightsToAnUnsupportedDocument() {
        ErknmData errorMessage = AccessSteps.sendNotificationAboutTheResultsOfReviewingAnApplicationForGrantingAccessRightsToAnUnsupportedDocument
                ("a6d9bad2-07d4-424c-9e8f-d72a7088e3d!", SC_NOT_FOUND);
        AccessSteps.verifyThatWeReceiveNotificationAboutTheResultsOfTheReviewOfTheApplicationForGrantingAccessRightsToAnUnsupportedDocument(errorMessage, SEND_NOTIFICATION_OF_THE_RESULTS_OF_THE_REVIEW.content);
    }

    @Test
    @AllureId("34095")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Отправить уведомление о предоставлении прав доступа в соответствии с заявкой с методом GET")
    @Description("Проверить, что получаем уведомление о предоставлении прав доступа в соответствии с заявкой с методом GET")
    void sendNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestWithTheGetMethod() {
        ErknmData errorMessage = AccessSteps.sendNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestWithTheGetMethod
                ("a6d9bad2-07d4-424c-9e8f-d72a7088e3d8!", SC_INTERNAL_SERVER_ERROR);
        AccessSteps.verifyThatWeReceiveNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34095")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Отправить уведомление о результатах рассмотрения заявки на предоставление прав доступа с методом GET")
    @Description("Проверить, что получаем уведомление о результатах рассмотрения заявки на предоставление прав доступа с методом GET")
    void sendNotificationAboutTheResultsOfReviewingAnApplicationForGrantingAccessRightsWithTheGetMethod() {
        ErknmData errorMessage = AccessSteps.sendNotificationAboutTheResultsOfReviewingAnApplicationForGrantingAccessRightsWithTheGetMethod
                ("a6d9bad2-07d4-424c-9e8f-d72a7088e3d8", SC_INTERNAL_SERVER_ERROR);
        AccessSteps.verifyThatWeReceiveNotificationAboutTheResultsOfTheReviewOfTheApplicationForGrantingAccessRightsWithTheGetMethod(errorMessage, REQUEST_METHOD_GET_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("34109")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Отправить уведомление о предоставлении прав доступа в соответствии с заявкой с двумя документами")
    @Description("Проверить, что получаем уведомление о предоставлении прав доступа в соответствии с заявкой с двумя документами")
    void sendNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestWithTwoDocuments() {
        ErknmData errorMessage = AccessSteps.sendNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestWithTwoDocuments
                ("a6d9bad2-07d4-424c-9e8f-d72a7088e3d8", "a6d9bad2-07d4-424c-9e8f-d72a7088e3d8", SC_NOT_FOUND);
        AccessSteps.verifyThatWeReceiveNotificationAboutGrantingAccessRightsInAccordanceWithTheRequestWithTwoDocuments(errorMessage, SUBMIT_NOTIFICATION_OF_ACCESS_RIGHTS_GRANTED.content);
    }

    @Test
    @AllureId("34096")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("access"),
            @Tag("platform")})
    @DisplayName("Отправить уведомление о результатах рассмотрения заявки на предоставление прав доступа с двумя документами")
    @Description("Проверить, что получаем уведомление о результатах рассмотрения заявки на предоставление прав доступа с двумя документами")
    void sendNotificationAboutTheResultsOfReviewingAnApplicationForGrantingAccessRightsWithTwoDocuments() {
        ErknmData errorMessage = AccessSteps.sendNotificationAboutTheResultsOfReviewingAnApplicationForGrantingAccessRightsWithTwoDocuments
                ("a6d9bad2-07d4-424c-9e8f-d72a7088e3d8", "a6d9bad2-07d4-424c-9e8f-d72a7088e3d8", SC_NOT_FOUND);
        AccessSteps.verifyThatWeReceiveNotificationAboutTheResultsOfTheReviewOfTheApplicationForGrantingAccessRightsWithTwoDocuments(errorMessage, SEND_NOTIFICATION_OF_THE_RESULTS_OF_THE_REVIEW.content);
    }
}










