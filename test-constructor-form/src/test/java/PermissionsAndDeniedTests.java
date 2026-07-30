import api.steps.constructorForm2.FormRegistry;
import api.steps.constructorForm2.PermissionsSteps;
import helpers.constructorForm.ModelHelper;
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

import java.util.Collections;
import java.util.List;

import static api.steps.constructorForm2.AccessGroupSteps.checkAccessGroupAdded;
import static api.steps.constructorForm2.AccessGroupSteps.checkAccessGroupRemoved;
import static api.steps.constructorForm2.PermissionsSteps.*;
import static api.steps.constructorForm2.UserSteps.getUserById;
import static helpers.constructorForm.ObjectType.DICTIONARY;
import static org.apache.http.HttpStatus.SC_OK;
import static steps.AssertionService.checkContainsPermission;
import static steps.AssertionService.checkPermissionsEmpty;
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
        FormSetupResult result = ModelHelper.dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .create();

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
        FormSetupResult result = ModelHelper.dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .create();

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

/*    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Права и доступы")
    @Component("Выдача прав")
    @AllureId("31629")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Удалить пользователя из прав доступа к элементам справочника")
    @Description("Проверить, что у тестового пользователя отзываются права доступа к элементам справочника")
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
    }*/

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Права и доступы")
    @Component("Отзыв группы")
    @AllureId("32682")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Проверить снятие группы доступа с пользователя")
    @Description(
            "Проверить, что у пользователя 'autotest_test_user_add_group' "
                    + "удаляется группа доступа 'Внешний пользователь'"
    )
    void checkUserAccessGroupRemoval() {
        String userName = "autotest_test_user_add_group";
        String groupToRemove = "Внешний пользователь";
        String groupShouldRemain = "NEW_USER";
        List<String> roles = List.of(groupToRemove);

        String userId = getUserIdByLogin(userName);

        UserDto userBeforeRemoval = getUserById(userId, SC_OK);
        checkGroupExistsForUser(
                userBeforeRemoval,
                groupToRemove,
                groupShouldRemain
        );

        Response deleteResponse = deleteAccessGroupToUser(
                userId,
                roles,
                SC_OK
        );

        checkAccessGroupRemoved(
                userName,
                groupToRemove,
                deleteResponse
        );

        UserDto userAfterRemoval = getUserById(userId, SC_OK);
        checkAccessGroupRemovedForUserName(
                userAfterRemoval,
                groupToRemove,
                groupShouldRemain
        );

        Response addResponse = addAccessGroupToUser(
                userId,
                roles,
                SC_OK
        );

        checkAccessGroupAdded(
                userName,
                groupToRemove,
                addResponse
        );

        UserDto userAfterRestoration = getUserById(userId, SC_OK);
        checkGroupExistsForUser(
                userAfterRestoration,
                groupToRemove,
                groupShouldRemain
        );
    }


    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Права и доступы")
    @Component("Отзыв группы")
    @AllureId("32685")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить группу доступа пользователю")
    @Description("Проверить, что тестовому пользователю назначается группа доступа 'Внешний пользователь'")
    void checkUserAccessAddGroup() {
        String userName = "autotest_test_user_addd_group";
        String groupToAdd = "Внешний пользователь";
        List<String> roles = List.of(groupToAdd);

        String userId = getUserIdByLogin(userName);

        Response addResponse = addAccessGroupToUser(
                userId,
                roles,
                SC_OK
        );

        checkAccessGroupAdded(
                userName,
                groupToAdd,
                addResponse
        );

        UserDto userAfterAddingGroup = getUserById(userId, SC_OK);
        checkGroupAddedForUser(userAfterAddingGroup, groupToAdd);

        Response deleteResponse = deleteAccessGroupToUser(
                userId,
                roles,
                SC_OK
        );

        checkAccessGroupRemoved(
                userName,
                groupToAdd,
                deleteResponse
        );

        UserDto userAfterDeletingGroup = getUserById(userId, SC_OK);
        System.out.println(userAfterDeletingGroup.getRoles());
        checkGroupRemovedForUser(userAfterDeletingGroup, groupToAdd);
    }
}