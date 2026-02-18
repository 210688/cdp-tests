import data.enums.UserDataEnvironmentConfig;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import models.constructorForm.UserInfo;
import models.constructorForm.UserInfoByUserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static data.enums.ConstructorFormEnvironmentIds.getStringValue;
import static steps.AssertionService.checkUserData;
import static steps.AssertionService.checkUserDataByIdentificator;
import static steps.ConstructorFormSteps.getUserInfoById;
import static steps.ConstructorFormSteps.userInfo;

@ServiceUser
public class AuthorizationTests {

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
        UserDataEnvironmentConfig userData = UserDataEnvironmentConfig.getConfig();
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
        UserDataEnvironmentConfig userData = UserDataEnvironmentConfig.getByIdConfig();
        UserInfoByUserId expectedUserInfo = getUserInfoById((userIdentificator));
        checkUserDataByIdentificator(expectedUserInfo,
                userData.roles,
                userData.username,
                userData.email,
                userData.displayName,
                userData.firstName,
                userData.lastName);
    }
}
