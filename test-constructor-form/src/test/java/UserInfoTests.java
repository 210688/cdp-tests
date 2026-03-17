import data.enums.UserDataEnvironmentConfig;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.UserInfo;
import models.constructorForm.UserInfoByUserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static api.steps.constructorForm2.userInfo.UserInfoAssertions.verifyUsersResponse;
import static api.steps.constructorForm2.userInfo.UserInfoSteps.*;
import static data.enums.ConstructorFormEnvironmentIds.getStringValue;
import static data.enums.UserDataEnvironmentConfig.getEnvironmentUser;
import static steps.AssertionService.checkUserData;
import static steps.AssertionService.checkUserDataByIdentificator;
import static steps.ConstructorFormSteps.getUserInfoById;
import static steps.ConstructorFormSteps.userInfo;

@ServiceUser
public class UserInfoTests {

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Запросы к ecp-subjects")
    @AllureId("20728")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Получить данные о пользователе")
    @Description("Получить фио, логин, почту, УЗ под которой ведутся работы")
    public void userInfoTest() {
        UserDataEnvironmentConfig userData = getEnvironmentUser();
        UserInfo actualUser = userInfo();
        checkUserData(actualUser,
                userData.username,
                userData.email,
                userData.displayName
        );
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Запросы к ecp-subjects")
    @Owner("Soldatov")
    @AllureId("31117")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Получить данные о пользователе по идентификатору")
    @Description("Проверить, что в ответе приходят данные о пользователе ('userName, email, displayName, firstName, lastName),")
    public void userInfoByIdentificatorTest() {
        String userIdentificator = getStringValue("USER_IDENTIFICATOR");
        UserDataEnvironmentConfig userData = getEnvironmentUser();
        UserInfoByUserId expectedUserInfo = getUserInfoById((userIdentificator));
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
    @Owner("Soldatov")
    @AllureId("32686")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Отфильтровать пользователей по ролям")
    @Description("Проверить, что возвращается список пользователей, не имеющих указанной роли")
    public void filterUsersNotRoleInConstructorFormTest() {
        String roleName = "NotRole";
        List<Map<String, Object>> users = getUsersForRole(roleName);
        verifyUsersHaveRoleAdministrator(users, roleName);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Запросы к ecp-subjects")
    @Owner("Soldatov")
    @AllureId("32691")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Проверить соответствие ответа схеме пользователей")
    @Description("Проверить, что структура ответа списка пользователей соответствует JSON Schema")
    public void validateSchemaUserTest() throws IOException {
        Response resp = getAllUsersListWithSchema();
        assertUserListSchema(resp);
    }
}
