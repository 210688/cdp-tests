package ru.mos.smart.cdp.api;

import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import models.cdp.profileUser.UserAttributes;
import models.cdp.profileUser.UserData;
import org.junit.jupiter.api.*;


import static api.steps.cdp.userProfile.UserProfileSteps.*;
import static org.apache.http.HttpStatus.SC_OK;
import static pages.cdp.UserPage.checkAccountState;
import static pages.cdp.UserPage.checkMessageBlockAccountUser;
import static utils.ProfileMessage.LOCK_CODE;
import static utils.SoftAssertUtils.assertAll;


@Epic("OASI")
@Feature("CDP")
@Story("IDP-REG")
public class UserRegistrationTest {

    UserData userData = new UserData();
    String login = userData.getLogin();
    String displayName = userData.getDisplayName();
    String job = userData.getJob();
    String organization = userData.getOrganization();
    String snils = userData.getSnils();
    String mail = userData.getMail();
    String telephone = userData.getTelephone();
    private String blockedUserDn;


    @Test
    @AllureId("22018")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ldap"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Регистрация пользователя в системе")
    @Description("Проверить, что пользователь успешно зарегистрирован в системе")
    void userRegistration() {
        UserAttributes regRequestData = new UserAttributes()
                .setUid(login)
                .setDisplayName(displayName)
                .setCn(displayName)
                .setGivenName(displayName)
                .setSn(displayName)
                .setTitle(job)
                .setSnils(snils)
                .setMail(mail)
                .setTelephoneNumber(telephone)
                .setOrgDn(organization);
        createUser(regRequestData, SC_OK);
    }
}
/*        UserAttributes userAttributes = requestUserInfo(login, SC_OK);
        checkUserData(userAttributes, displayName, login, mail, job, snils);
        assertAll();
        blockedUserDn = userAttributes.getDn();
        UserAttributes blockedUser = new UserAttributes()
                .setDn(blockedUserDn)
                .setLockCode(LOCK_CODE);
        blockUserAccount(blockedUser, SC_OK);
        UserAttributes blockUserInfo = requestUserInfo(login, SC_OK);
        checkAccountState(blockUserInfo, true);
        checkMessageBlockAccountUser(blockUserInfo, "Учетная запись заблокирована");
    }*/

/*    @AfterEach
    @Step("Блокировка аккаунта пользователя после регистрации")
    void blockAccount() {
        UserAttributes blockedUser = new UserAttributes()
                .setDn(blockedUserDn)
                .setLockCode(LOCK_CODE);
        blockUserAccount(blockedUser, SC_OK);
    }*/


