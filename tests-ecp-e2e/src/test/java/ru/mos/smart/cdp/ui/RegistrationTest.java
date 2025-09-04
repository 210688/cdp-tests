package ru.mos.smart.cdp.ui;

import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageOnly;
import helpers.junit.annotations.UserParameter;
import io.qameta.allure.*;
import models.cdp.profileUser.UserData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.testBase.CdpTestBase;

import static data.enums.Sidebar.SETTINGS;
import static data.enums.Sidebar.USER;
import static utils.ErrorMessage.*;


@Epic("OASI")
@Feature("CDP")
@Story("IDP-REG")
public class RegistrationTest extends CdpTestBase {
    private final UserData userData = new UserData();

    private final String login = userData.getLoginUi();
    private final String displayName = userData.getDisplayName();
    private final String job = userData.getJob();
    private final String otdel = userData.getJob();
    private final String cabinet = userData.getJob();
    private final String organization = "Кронверк Лаб";
    private final String snils = userData.getSnils();
    private final String mail = userData.getMail();
    private final String telephone = userData.getTelephone();
    private final String invalidValue = "25";

    @Test
    @Comment("Долгая загрузка страницы пользователя на продуктивной среде, не хватает 3 минут")
    @OnPreprodAndStageOnly
    @AllureId("20518")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(44)
    @DisplayName("Регистрация пользователя с обязательными полями")
    @Description("Проверить, что пользователь успешно зарегистрирован в системе с обязательными полями " +
            "(Учетное имя, ФИО, СНИЛС, Должность, Электронная почта, Телефон, Организация)")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("ldap"), @Tag("cdp"), @Tag("onlyStageAndPreprod"),
            @Tag("platform"), @Tag("flaky")})
    void RegisterUserWithRequiredFields() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER)
                .checkUserPageLoad(USER);
        generalPage
                .clickCreateUser()
                .checkRegistrationPage();
        registrationPage
                .setRequiredFields(login, displayName, snils, job, mail, telephone, organization)
                .clickSaveButton()
                .checkLoginUserInProfile(login)
                .checkFioUserInProfile(displayName);
        userPage
                .blockUser()
                .checkBlockUser(MESSAGE_BLOCK_USER.content);
    }

    @Test
    @OnPreprodAndStageOnly
    @Comment("Долгая загрузка страницы пользователя на продуктивной среде, не хватает 3 минут")
    @AllureId("22593")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(45)
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("ldap"), @Tag("cdp"), @Tag("negative"), @Tag("onlyStageAndPreprod")})
    @DisplayName("Регистрация пользователя c незаполненными обязательными полями" +
            "(Учетное имя, ФИО, СНИЛС, Должность, Электронная почта, Телефон, Организация)")
    @Description("Проверить, что при нажатии кнопки сохранить при незаполненных обязательных полях  на странице регистрации пользователя " +
            "появляется всплывающее сообщение с ошибкой \"Не заполнены обязательные поля\"")
    void createAUserProfileWithEmptyFields() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER)
                .checkUserPageLoad(USER);
        generalPage
                .clickCreateUser()
                .checkRegistrationPage();
        registrationPage
                .clickSaveButton()
                .checkErrorMessage(CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_FIELD.content);
    }

    @Test
    @Flaky
    @Comment("Долгая загрузка страницы пользователя на продуктивной среде, не хватает 3 минут")
    @OnPreprodAndStageOnly
    @AllureId("21172")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(46)
    @DisplayName("Регистрация пользователя cо всеми пустыми полями")
    @Description("Проверить, что при нажатии кнопки сохранить при не заполнении всех полях на странице регистрации пользователя " +
            "появляется всплывающее сообщение с ошибкой \"Не заполнены обязательные поля\"")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("ldap"), @Tag("cdp"), @Tag("onlyStageAndPreprod"),
    @Tag("platform"), @Tag("flaky")})
    void RegisterUserProfileWithEmptyFields() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER)
                .checkUserPageLoad(USER);
        generalPage
                .clickCreateUser()
                .checkRegistrationPage();
        registrationPage
                .clickSaveButton()
                .checkErrorMessage(CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_FIELD.content);
    }

    @Test
    @OnPreprodAndStageOnly
    @Comment("Долгая загрузка страницы пользователя на продуктивной среде, не хватает 3 минут")
    @AllureId("22591")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(47)
    @DisplayName("Регистрация пользователя со всеми полями")
    @Description("Проверить, что пользователь успешно зарегистрирован в системе со всеми полями")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("ldap"), @Tag("cdp"), @Tag("onlyStageAndPreprod"),
            @Tag("platform"), @Tag("flaky")})
    void RegisterUserWithAllFields() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER)
                .checkUserPageLoad(USER);
        generalPage
                .clickCreateUser()
                .checkRegistrationPage();
        registrationPage
                .setAllFields(login, displayName,otdel, snils, job, mail, telephone, telephone, telephone, cabinet, organization)
                .clickSaveButton()
                .checkLoginUserInProfile(login)
                .checkFioUserInProfile(displayName);
        userPage
                .blockUser()
                .checkBlockUser(MESSAGE_BLOCK_USER.content);
    }

    @Test
    @OnPreprodAndStageOnly
    @Comment("Долгая загрузка страницы пользователя на продуктивной среде, не хватает 3 минут")
    @AllureId("22592")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(48)
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("ldap"), @Tag("cdp"), @Tag("onlyStageAndPreprod")})
    @DisplayName("Регистрация пользователя без заполнения обязательного поля \"Логин\"")
    @Description("Проверить, что при нажатии кнопки сохранить при не заполненном обязательном поле \"Логин\" на странице регистрации пользователя " +
            "появляется всплывающее сообщение с ошибкой \"Не заполнены обязательные поля\"")
    void RegisterWithRequiredLogin() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER)
                .checkUserPageLoad(USER);
        generalPage
                .clickCreateUser()
                .checkRegistrationPage();
        registrationPage
                .setRequiredFields("", invalidValue, snils, job, mail, telephone, organization)
                .clickSaveButton()
                .checkErrorMessage(CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_FIELD.content);
    }

    @Test
    @OnPreprodAndStageOnly
    @Comment("Долгая загрузка страницы пользователя на продуктивной среде, не хватает 3 минут")
    @AllureId("21545")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(49)
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("ldap"), @Tag("cdp"), @Tag("onlyStageAndPreprod")})
    @DisplayName("Регистрация пользователя без заполнения обязательного поля \"ФИО\"")
    @Description("Проверить, что при нажатии кнопки сохранить при не заполненном обязательном поле \"ФИО\" на странице регистрации пользователя " +
            "появляется всплывающее сообщение с ошибкой \"Некорректное ФИО!\"")
    void checkRegisterWithRequiredFio() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER)
                .checkUserPageLoad(USER);
        generalPage
                .clickCreateUser()
                .checkRegistrationPage();
        registrationPage
                .setRequiredFields(login, invalidValue, snils, job, mail, telephone, organization)
                .clickSaveButton()
                .checkErrorMessage(CAN_NOT_CREATE_USER_WITHOUT_FIO.content);
    }

    @Test
    @OnPreprodAndStageOnly
    @Comment("Долгая загрузка страницы пользователя на продуктивной среде, не хватает 3 минут")
    @AllureId("21520")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(50)
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("ldap"), @Tag("cdp"), @Tag("onlyStageAndPreprod")})
    @DisplayName("Регистрация пользователя без заполнения обязательного поля \"Снилс\"")
    @Description("Проверить, что при нажатии кнопки сохранить при не заполненном обязательном поле \"Снилс\" на странице регистрации пользователя " +
            "появляется всплывающее сообщение с ошибкой \"Не валидное значение поля СНИЛС!\"")
    void checkRegisterWithRequiredFieldSnils() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER)
                .checkUserPageLoad(USER);
        generalPage
                .clickCreateUser()
                .checkRegistrationPage();

        registrationPage
                .setRequiredFields(login, displayName, invalidValue, job, mail, telephone, organization)
                .clickSaveButton()
                .checkErrorMessage(CAN_NOT_CREATE_USER_WITHOUT_SNILS.content);
    }

    @Test
    @Comment("Долгая загрузка страницы пользователя на продуктивной среде, не хватает 3 минут")
    @OnPreprodAndStageOnly
    @AllureId("21148")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(51)
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("ldap"), @Tag("cdp"), @Tag("onlyStageAndPreprod")})
    @DisplayName("Регистрация пользователя без заполнения обязательного поля \"Должность\"")
    @Description("Проверить, что при нажатии кнопки сохранить при не заполненном обязательном поле \"Должность\" " +
            "на странице регистрации пользователя появляется всплывающее сообщение с ошибкой \"Не заполнены обязательные поля\"")
    void checkRegisterWithRequiredFieldJob() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER)
                .checkUserPageLoad(USER);
        generalPage
                .clickCreateUser()
                .checkRegistrationPage();
        registrationPage
                .setRequiredFields(login, displayName, snils, "", mail, telephone, organization)
                .clickSaveButton()
                .checkErrorMessage(CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_FIELD.content);
    }

    @Test
    @OnPreprodAndStageOnly
    @Comment("Долгая загрузка страницы пользователя на продуктивной среде, не хватает 3 минут")
    @AllureId("22059")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(52)
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("ldap"), @Tag("cdp"), @Tag("onlyStageAndPreprod"),
            @Tag("platform"), @Tag("flaky")})
    @DisplayName("Регистрация пользователя без заполнения обязательного поля \"Электронная почта\"")
    @Description("Проверить, что при нажатии кнопки сохранить при не заполненном обязательном поле \"Электронная почта\" " +
            "на странице регистрации пользователя появляется всплывающее сообщение с ошибкой \"Некорректная электронная почта\"")
    void checkRegisterWithRequiredFieldEmail() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER)
                .checkUserPageLoad(USER);
        generalPage
                .clickCreateUser()
                .checkRegistrationPage();
        registrationPage
                .setRequiredFields(login, displayName, snils, job, invalidValue, telephone, organization)
                .clickSaveButton()
                .checkErrorMessage(CAN_NOT_CREATE_USER_WITHOUT_EMAIL.content);
    }


    @Test
    @Flaky
    @OnPreprodAndStageOnly
    @Comment("Долгая загрузка страницы пользователя на продуктивной среде, не хватает 3 минут")
    @AllureId("22060")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(53)
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("ldap"), @Tag("cdp"), @Tag("onlyStageAndPreprod")})
    @UserParameter(26)
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("ldap"), @Tag("cdp"), @Tag("onlyStageAndPreprod"),
    @Tag("platform"), @Tag("flaky")})
    @DisplayName("Регистрация пользователя без заполнения обязательного поля \"Телефон\"")
    @Description("Проверить, что при нажатии кнопки сохранить при не заполненном обязательном поле \"Телефон\" " +
            "на странице регистрации пользователя появляется всплывающее сообщение с ошибкой \"Не заполнены обязательные поля\"")
    void checkRegisterWithRequiredFieldPhone() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER)
                .checkUserPageLoad(USER);
        generalPage
                .clickCreateUser()
                .checkRegistrationPage();
        registrationPage
                .setRequiredFields(login, displayName, snils, job, mail, "", organization)
                .clickSaveButton()
                .checkErrorMessage(CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_FIELD.content);
    }

    @Test
    @OnPreprodAndStageOnly
    @Comment("Долгая загрузка страницы пользователя на продуктивной среде, не хватает 3 минут")
    @AllureId("21546")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(54)
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("ldap"), @Tag("cdp"), @Tag("onlyStageAndPreprod")})
    @DisplayName("Регистрация пользователя без заполнения обязательного поля \"Организации\"")
    @Description("Проверить, что при нажатии кнопки сохранить при не заполненном обязательном поле \"Организации\" " +
            "на странице регистрации пользователя появляется всплывающее сообщение с ошибкой " +
            "\"Невозможно сохранить пользователя без привязки к организации\"")
    void checkRegisterWithRequiredFieldOrganization() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER)
                .checkUserPageLoad(USER);
        generalPage
                .clickCreateUser()
                .checkRegistrationPage();
        registrationPage
                .setRequiredFields(login, displayName, snils, job, mail, telephone, "")
                .clickSaveButton()
                .checkErrorMessage(CAN_NOT_CREATE_USER_WITHOUT_ORGANIZATION.content);
    }

    @Test
    @OnPreprodAndStageOnly
    @Comment("Долгая загрузка страницы пользователя на продуктивной среде, не хватает 3 минут")
    @AllureId("22208")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(55)
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("ldap"), @Tag("cdp"), @Tag("onlyStageAndPreprod"),
            @Tag("platform"), @Tag("flaky")})
    @DisplayName("Ввод латинских символов в поле \"Должность\" на странице регистрации пользователя")
    @Description("Проверить,что при регистрации пользователя поле должность  может содержать латинские буквы")
    void checkRegisterWithFieldJob() {
        String job = "test";
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER)
                .checkUserPageLoad(USER);
        generalPage
                .clickCreateUser()
                .checkRegistrationPage();
        registrationPage
                .setRequiredFields(login, displayName, snils, job, mail, telephone, organization)
                .clickSaveButton()
                .checkLoginUserInProfile(login)
                .checkFioUserInProfile(displayName);
        userPage
                .blockUser()
                .checkBlockUser(MESSAGE_BLOCK_USER.content);
    }

    @Test
    @AllureId("21213")
    @Owner("Gordienko")
    @Layer("ui")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ldap"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Регистрация пользователя с несуществующим паролем через другие способы входа")
    @Description("Проверить, что при отправке с неверным паролем выбивает ошибку")
    void registeringAUserWithAnIncorrectPassword() {
        loginPage
                .logInUsingOtherLoginMethods()
                .checkIfTheErrorMessage(ENTER_WRONG_LOGIN_OR_PASSWORD.content);
    }
}
