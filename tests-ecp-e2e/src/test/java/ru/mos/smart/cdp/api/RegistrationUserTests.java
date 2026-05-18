package ru.mos.smart.cdp.api;

import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import models.cdp.mdm.MessageErrorUserRegistration;
import models.cdp.profileUser.UserAttributes;
import models.cdp.profileUser.UserData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import static api.steps.cdp.userProfile.UserProfileSteps.*;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_OK;
import static pages.cdp.UserPage.checkAccountState;
import static pages.cdp.UserPage.checkMessageBlockAccountUser;
import static utils.DataUtils.generateRandomEmailAddressEn;
import static utils.DataUtils.generateRuPhoneNumber;
import static utils.ErrorMessageApi.*;
import static utils.ProfileMessage.LOCK_CODE;
import static utils.RandomSnils.generateRandomSnils;

@Epic("OASI")
@Feature("CDP")
@Story("IDP-REG")
public class RegistrationUserTests {
    UserData userData = new UserData();

    private final String login = userData.getLogin();
    private final String displayName = userData.getDisplayName();
    private final String job = userData.getJob();
    private final String organization = userData.getOrganization();
    private final String snils = userData.getSnils();
    private final String email = userData.getEmail();
    private final String telephone = userData.getTelephone();

    @Test
    @AllureId("22018")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ldap"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Регистрация пользователя в системе")
    @Description("Проверить, что пользователь успешно зарегистрирован в системе")
    void registerUserAndBlockAccount() {
        UserAttributes regRequestData = new UserAttributes()
                .setUid(login)
                .setDisplayName(displayName)
                .setCn(displayName)
                .setGivenName(displayName)
                .setSn(displayName)
                .setTitle(job)
                .setSnils(snils)
                .setMail(email)
                .setTelephoneNumber(telephone)
                .setOrgDn(organization);

        createUser(regRequestData, SC_OK);

        UserAttributes createdUser  = requestUserInfo(login, SC_OK);

        checkUserData(
                createdUser,
                login,
                displayName,
                email,
                job,
                snils,
                telephone,
                "Автотесты (AUTOTEST_REG)"
        );
        UserAttributes blockedUser = new UserAttributes()
                .setDn(createdUser.getDn())
                .setLockCode(LOCK_CODE);

        blockUserAccount(blockedUser, SC_OK);

        UserAttributes blockUserInfo = requestUserInfo(login, SC_OK);

        checkAccountState(blockUserInfo, true);
        checkMessageBlockAccountUser(blockUserInfo, "Учетная запись заблокирована");


    }

    @Test
    @AllureId("22053")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ldap"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Регистрация пользователя без обязательного поля \"ФИО\"")
    @Description("Проверить отображение сообщения \"Не указано ФИО пользователя\"")
    void shouldFailWhenFioIsMissing() {
        UserAttributes attributes = new UserAttributes()
                .setUid(login)
                .setCn(displayName)
                .setSn(displayName)
                .setGivenName(displayName)
                .setTitle(job)
                .setSnils(generateRandomSnils())
                .setMail(generateRandomEmailAddressEn())
                .setTelephoneNumber(generateRuPhoneNumber())
                .setOrgDn(organization);
        MessageErrorUserRegistration fioList = errorMessageCreateUser(attributes, SC_BAD_REQUEST);
        checkRegisterWithRequiredField(fioList, CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_FIO.content);
    }

    @Test
    @AllureId("22115")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ldap"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Регистрация пользователя без обязательного поля \"Идентификатор пользователя\"")
    @Description("Проверить отображение сообщения \"Не указан идентификатор пользователя\"")
    void checkRegisterWithRequiredFieldUid() {
        UserAttributes registrationAttributes = new UserAttributes()
                .setCn(displayName)
                .setSn(displayName)
                .setGivenName(displayName)
                .setTitle(job)
                .setSnils(generateRandomSnils())
                .setMail(generateRandomEmailAddressEn())
                .setTelephoneNumber(generateRuPhoneNumber())
                .setOrgDn(organization);
        MessageErrorUserRegistration uidList = errorMessageCreateUser(registrationAttributes, SC_BAD_REQUEST);
        checkRegisterWithRequiredField(uidList, CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_UID.content);
    }

    @Test
    @AllureId("22057")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ldap"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Регистрация пользователя без обязательного поля \"СНИЛС\"")
    @Description("Проверить отображение сообщение \"Не указан СНИЛС пользователя\"")
    void checkRegisterWithRequiredFieldSnils() {
        UserAttributes registrationAttributes = new UserAttributes()
                .setUid(login)
                .setDisplayName(displayName)
                .setCn(displayName)
                .setGivenName(displayName)
                .setSn(displayName)
                .setTitle(job)
                .setMail(generateRandomEmailAddressEn())
                .setTelephoneNumber(generateRuPhoneNumber())
                .setOrgDn(organization);

        MessageErrorUserRegistration snils = errorMessageCreateUser(registrationAttributes, SC_BAD_REQUEST);
        checkRegisterWithRequiredField(snils, CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_SNILS.content);
    }

    @Test
    @AllureId("22056")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ldap"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Регистрация пользователя без обязательного поля  \"Должность\"")
    @Description("Проверить отображение сообщения \"Не указана Должность пользователя\"")
    void checkRegisterWithRequiredFieldJob() {
        UserAttributes registrationAttributes = new UserAttributes()
                .setUid(login)
                .setDisplayName(displayName)
                .setCn(displayName)
                .setGivenName("Тестовый")
                .setSn("Пользователь")
                .setSnils(generateRandomSnils())
                .setMail(generateRandomEmailAddressEn())
                .setTelephoneNumber(generateRuPhoneNumber())
                .setOrgDn(organization);
        MessageErrorUserRegistration job = errorMessageCreateUser(registrationAttributes, SC_BAD_REQUEST);
        checkRegisterWithRequiredField(job, CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_TITLE.content);
    }

    @Test
    @AllureId("22054")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ldap"), @Tag("cdp")})
    @DisplayName("Регистрация пользователя без обязательного поля \"Электронная почта\"")
    @Description("Проверить отображение сообщения \"Не указан адрес электронной почты пользователя\"")
    void checkRegisterWithRequiredFieldEmail() {
        UserAttributes registrationAttributes = new UserAttributes()
                .setUid(login)
                .setDisplayName(displayName)
                .setCn(displayName)
                .setGivenName(displayName)
                .setSn(displayName)
                .setTitle(job)
                .setSnils(generateRandomSnils())
                .setTelephoneNumber(generateRuPhoneNumber())
                .setOrgDn(organization);
        MessageErrorUserRegistration emailList = errorMessageCreateUser(registrationAttributes, SC_BAD_REQUEST);
        checkRegisterWithRequiredField(emailList, CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_EMAIL.content);
    }

    @Test
    @AllureId("22055")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ldap"), @Tag("cdp")})
    @DisplayName("Регистрация пользователя без обязательного поля \"Телефон\"")
    @Description("Проверить отображение сообщения \"Не указан телефон пользователя\"")
    void checkRegisterWithRequiredFieldPhone() {
        UserAttributes registrationAttributes = new UserAttributes()
                .setUid(login)
                .setDisplayName(displayName)
                .setCn(displayName)
                .setGivenName(displayName)
                .setSn(displayName)
                .setSn(displayName)
                .setTitle(job)
                .setSnils(generateRandomSnils())
                .setMail(generateRandomEmailAddressEn())
                .setOrgDn(organization);
        MessageErrorUserRegistration phone = errorMessageCreateUser(registrationAttributes, SC_BAD_REQUEST);
        checkRegisterWithRequiredField(phone, CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_PHONE.content);
    }
}