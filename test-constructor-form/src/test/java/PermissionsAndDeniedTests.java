import api.steps.constructorForm2.FormRegistry;
import api.steps.constructorForm2.PermissionsSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.DeleteObjectFromCreate;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp_2.UserDto;
import models.constructorForm.FormSetupResult;
import models.constructorForm.permissions.PermissionObject;
import models.constructorForm.permissions.PermissionsDtoItem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Collections;
import java.util.List;

import static api.steps.constructorForm2.AccessGroupSteps.checkAccessGroupAdded;
import static api.steps.constructorForm2.AccessGroupSteps.checkAccessGroupRemoved;
import static api.steps.constructorForm2.PermissionsSteps.*;
import static api.steps.constructorForm2.UserSteps.getUserById;
import static helpers.constructorForm.ModelHelper.setupTestDictionaryWithCleanup;
import static helpers.constructorForm.ModelHelper.setupTestDictionaryWithoutCleanup;
import static helpers.constructorForm.ObjectType.DICTIONARY;
import static org.apache.http.HttpStatus.SC_OK;
import static org.awaitility.Awaitility.await;
import static steps.AssertionService.*;
import static steps.ConstructorFormSteps.*;

@ServiceUser
@DeleteObjectFromCreate
public class PermissionsAndDeniedTests {
    private final PermissionsSteps permissionsSteps = new PermissionsSteps();

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Права и доступы")
    @Component("Выдача прав")
    @AllureId("31627")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Выдача прав доступа на чтение справочника тестовому пользователю")
    @Description("Проверить права тестового пользователя на чтение справочника")
    void grantReadAccessDictionaryUser(FormRegistry formRegistry) {
        FormSetupResult result = setupTestDictionaryWithoutCleanup(DICTIONARY);
        int dictionaryId = result.getDictionaryId();
        PermissionsDtoItem item = new PermissionsDtoItem()
                .setSubjectId("test_user_01")
                .setPermissions("Read")
                .setPermissionObject(new PermissionObject()
                        .setDiscriminator("SimplePermissionObjectDto")
                        .setMetaObjectId(dictionaryId));
        List<PermissionsDtoItem> payload = Collections.singletonList(item);
        addDictionaryReadAccess(payload, 200);
        List<PermissionsDtoItem> responseItems = getUserAccessRightToTheObject(String.valueOf(dictionaryId), 200);
        checkContainsPermission(responseItems, "test_user_01", "Read");
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Права и доступы")
    @Component("Удаление прав доступа")
    @AllureId("31628")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Удалить всех пользователей из прав доступа к справочнику")
    @Description("Проверить удаление всех пользователей из прав доступа к справочнику")
    void deleteAccessDictionaryAllUser(FormRegistry formRegistry) {
        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
        int dictionaryId = result.getDictionaryId();
        PermissionsDtoItem item = new PermissionsDtoItem()
                .setSubjectId("cdp_autotest")
                .setPermissions("Read")
                .setPermissionObject(new PermissionObject()
                        .setDiscriminator("SimplePermissionObjectDto")
                        .setMetaObjectId(dictionaryId));
        List<PermissionsDtoItem> payload = Collections.singletonList(item);
        addDictionaryReadAccess(payload, 200);
        deleteAllAccessToObject(String.valueOf(dictionaryId), 200);
        List<PermissionsDtoItem> responseItems = getUserAccessRightToTheObject(String.valueOf(dictionaryId), 200);
        checkPermissionsEmpty(responseItems);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Права и доступы")
    @Component("Выдача прав")
    @AllureId("31629")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Отзыв прав")
    @Description("Проверить, что тестовый пользователь удаляется из прав доступа на объект")
    void revokeAccessDictionaryUser(FormRegistry formRegistry) {
        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
        int dictionaryId = result.getDictionaryId();
        PermissionsDtoItem item = new PermissionsDtoItem()
                .setSubjectId("test_user_01")
                .setPermissionObject(new PermissionObject()
                        .setDiscriminator("SimplePermissionObjectDto")
                        .setMetaObjectId(dictionaryId))
                .setPermissions("All");
        List<PermissionsDtoItem> payload = Collections.singletonList(item);
        Response response = revokeSubjectsPermission(payload, 404);
        checkMessage(response, String.format("Не найдены права доступа субъекта test_user_01 для объекта репозитория %s.", dictionaryId));
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Права и доступы")
    @Component("Отзыв группы")
    @AllureId("32682")
    @Owner("Soldatov")
    @Comment(issue = "https://itpm.mos.ru/browse/CDP-2277")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Снятие группы доступа с пользователя")
    @Description("Проверить, что группа доступа «Внешний пользователь» корректно удаляется у пользователя")
    void checkUserAccessGroupRemoved() {
        String groupToRemove = "Внешний пользователь";
        String groupShouldRemain = "NEW_USER";
        List<String> roles = List.of(groupToRemove);

        String userId = permissionsSteps.searchUserForConstructorForm("autotest_test_user_add_group", SC_OK);


        addAccessGroupToUser(userId, roles, 200);

        await().atMost(Duration.ofSeconds(15))
                .pollInterval(Duration.ofMillis(300))
                .untilAsserted(() -> {
                    UserDto user = getUserById(userId, 200);
                    checkGroupExistsForUser(user, groupToRemove, groupShouldRemain);
                });

        Response deleteResponse = deleteAccessGroupToUser(userId, roles, 200);
        checkAccessGroupRemoved("autotest_test_user_add_group", groupToRemove, deleteResponse);

        await().atMost(Duration.ofSeconds(15))
                .pollInterval(Duration.ofMillis(500))
                .untilAsserted(() -> {
                    UserDto user = getUserById(userId, 200);
                    checkAccessGroupRemovedForUserName(user, groupToRemove, groupShouldRemain);
                });

        Response addResponse = addAccessGroupToUser(userId, roles, 200);
        checkAccessGroupAdded("autotest_test_user_add_group", groupToRemove, addResponse);

        await().atMost(Duration.ofSeconds(15))
                .pollInterval(Duration.ofMillis(500))
                .untilAsserted(() -> {
                    UserDto user = getUserById(userId, 200);
                    checkGroupExistsForUser(user, groupToRemove, groupShouldRemain);
                });
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Права и доступы")
    @Component("Отзыв группы")
    @AllureId("32685")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить группу доступа пользователю")
    @Description("Проверить, что тестовому пользователя назначается группа доступа 'Внешний пользователь' ")
    void checkUserAccessAddGroup() {
        List<String> roles = List.of("Внешний пользователь");

        String userId = permissionsSteps.searchUserForConstructorForm("autotest_test_user_addd_group", SC_OK);
        Response response = addAccessGroupToUser(userId, roles, 200);
        checkAccessGroupAdded("autotest_test_user_addd_group", "Внешний пользователь", response);
        deleteAccessGroupToUser(userId, roles, 200);
        UserDto userAddAccessGroup = getUserById(userId, 200);
        checkGroupAddForUser(userAddAccessGroup);
    }
}