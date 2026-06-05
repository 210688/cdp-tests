import data.enums.constructorForm2.userInfo.ExpectedUserById;
import data.enums.constructorForm2.userInfo.ExpectedUserByLogin;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp_2.UserDto;
import models.constructorForm.UserInfo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static api.steps.constructorForm2.PermissionsSteps.searchUserForLogin;
import static api.steps.constructorForm2.userInfo.UserInfoAssertions.verifyUsersResponse;
import static api.steps.constructorForm2.userInfo.UserInfoSteps.*;
import static data.enums.constructorForm2.DataKey.USER_IDENTIFICATOR;
import static data.enums.constructorForm2.userInfo.ExpectedUserById.currentUserById;
import static data.enums.constructorForm2.userInfo.ExpectedUserByLogin.currentUserByLogin;
import static helpers.constructorForm.DataValueProviderConstructorForm.stringValue;
import static org.apache.http.HttpStatus.SC_OK;
import static steps.ConstructorFormSteps.getAuthorizationUserInfo;
import static steps.ConstructorFormSteps.getUserById;
import static steps.constructor_form.UserAssertions.*;

@ServiceUser
public class UserInfoTests {

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Запросы к ecp-subjects")
    @Component("Пользователи")
    @AllureId("20728")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Получить информацию об авторизованном пользователе.")
    @Description("Проверить соответствие данных авторизованного пользователя ожидаемым значениям")
    public void authorizationUserInfo() {
        ExpectedUserByLogin userData = currentUserByLogin();
        UserInfo actualUser = getAuthorizationUserInfo();
        checkAuthorizationUserInfo(actualUser,
                userData.username,
                userData.login,
                userData.givenName,
                userData.familyName,
                userData.email
        );
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Запросы к ecp-subjects")
    @Component("Пользователи")
    @Owner("Soldatov")
    @AllureId("31117")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Получить пользователя по идентификатору")
    @Description("Проверить, что сервис возвращает корректные данные пользователя")
    public void userInfoByIdentificatorTest() {
        String userIdentificator = stringValue(USER_IDENTIFICATOR);
        ExpectedUserById userData = currentUserById();
        UserDto expectedUserInfo = getUserById(userIdentificator, 200);
        checkUserDataByIdentificator(expectedUserInfo,
                userData.roles,
                userData.username,
                userData.email,
                userData.displayName,
                userData.firstName,
                userData.lastName);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Запросы к ecp-subjects")
    @Component("Пользователи")
    @Owner("Soldatov")
    @AllureId("20741")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Проверить список пользователей Конструктора форм")
    @Description("""
            Проверить, что:
            - список пользователей не пустой
            - значения id и username уникальны
            - элементы соответствуют модели ExtendedUserDto
            """)
    public void getInfoAllUserFromConstructorFormTest() {
        List<Map<String, Object>> users = getAllUsersListFromConstructorForm();
        verifyUsersResponse(users);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Запросы к ecp-subjects")
    @Component("Пользователи")
    @Owner("Soldatov")
    @AllureId("32686")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Отфильтровать пользователей по несуществующим ролям")
    @Description("Проверить, что в ответе корректно возвращается список пользователей с несуществующей ролью ")
    public void filterUsersByNotRoleRoleTest() {
        String roleName = "NotRole";
        List<Map<String, Object>> users = getListUserFromNotRoles(roleName);
        verifyUsersListIsEmptyForRole(users, roleName);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Запросы к ecp-subjects")
    @Component("Пользователи")
    @AllureId("33896")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Поиск пользователя по логину")
    @Description("Проверить, что найденный пользователь соответствует ожидаемым данным")
    void checkUserAccessAddGroup() {
        String user = searchUserForLogin("check_user_from_autotest", SC_OK);
        UserDto actualUser = getUserById(user, 200);
        checkUserData(
                actualUser,
                List.of("NEW_USER"),
                "check_user_from_autotest",
                "autotest@krlb.ru",
                "Иванов Иван",
                "Иванов",
                "Иван"
        );
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Запросы к ecp-subjects")
    @Component("Пользователи")
    @Owner("Soldatov")
    @AllureId("32691")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Проверить соответствие ответа схеме пользователей")
    @Description("Проверить, что структура ответа списка пользователей соответствует JSON Schema")
    public void validateSchemaUserTest() {
        Response resp = getAllUsersListWithSchema();
        checkUserResponseSchema(resp);

    }
}
