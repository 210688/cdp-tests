package ru.mos.smart.cdp.ui;

import helpers.junit.annotations.*;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageAndLcsOnly;
import helpers.junit.annotations.UserParameter;
import helpers.junit.annotations.UserParameterFromVault;
import io.qameta.allure.*;
import models.user.LoadTestUser;
import models.user.LoadUserFromVault;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.testBase.CdpTestBase;

import java.util.Optional;

import static data.enums.QuickLinksBlock.LINKS;
import static data.enums.QuickLinksBlock.NAME;
import static utils.DataUtils.*;
import static utils.ErrorMessage.*;

@Epic("OASI")
@Feature("CDP")
@Story("AUTH")
public class LoginTests extends CdpTestBase {

    private static final Logger log = LoggerFactory.getLogger(LoginTests.class);

    @Test
    @AllureId("21204")
    @NoAuth
    @Owner("Soldatov")
    @Layer("ui")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("negative"), @Tag("ldap"),
            @Tag("cdp-gateway"), @Tag("keyckloack"), @Tag("auth"), @Tag("platform")})
    @DisplayName("Авторизоваться как госслужащий c неверным  логином")
    @Description("Проверить, что при вводе неправильного логина приходит сообщение \"Введен некорректный логин или" +
            " пароль или ваша учетная запись заблокирована\"")
    void checkAuthorizationWrongLogin() {
        String username = generateRandomUsernameEn();
        String password = generateRandomNegativePassword(LOCALE_EN);
        loginPage.openAutorizationPageWithGosSudir()
                .logInUsingOtherLoginMethods(username, password)
                .checkMessageWrongPasswordOrName(WRONG_NAME_OR_PASSWORD_SUDIR.content);
    }

    @Test
    @AllureId("21227")
    @NoAuth
    @OnPreprodAndStageAndLcsOnly
    @Comment(issue = "Ждём правок от судир, когда задача выйдет в прод на конец марта")
    @Owner("Soldatov")
    @Layer("ui")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("negative"), @Tag("ldap"),
            @Tag("cdp-gateway"), @Tag("keyckloack"), @Tag("auth"), @Tag("platform"), @Tag("onPreprodAndStageAndLcsOnly")})
    @DisplayName("Авторизоваться как госслужащий c неверным паролем")
    @Description("Проверить, что с неверным паролем приходит сообщение \"Введен некорректный логин или пароль или ваша" +
            " учетная запись заблокирована\"")
    void checkAuthorizationWrongPassword() {
        String username = "79449440513";
        String password = generateRandomNegativePassword(LOCALE_EN);
        loginPage.openAutorizationPageWithGosSudir()
                .logInUsingOtherLoginMethods(username, password)
                .checkMessageWrongPasswordOrName(WRONG_NAME_OR_PASSWORD_SUDIR.content);

    }

    @Test
    @AllureId("21122")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(76)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("positive"), @Tag("ldap"),
            @Tag("cdp-gateway"), @Tag("keyckloack"), @Tag("auth"), @Tag("platform")})
    @DisplayName("Авторизоваться на портале с отсутствием любых прав на портале")
    @Description("Проверить, что при авторизации если пользователь не имеет  любые права, " +
            "то появляется сообщение -  \"Пользователь не имеет прав Read на объект репозитория с идентификатором 201\"")
    void checkNotLoadFormMainPage() {
        mainPage
                .checkMessageErrorMainPage();
    }

    @Test
    @AllureId("21179")
    @NoAuth
    @Owner("Gordienko")
    @Layer("ui")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("negative"), @Tag("ldap"),
            @Tag("cdp-gateway"), @Tag("keyckloack"), @Tag("auth"), @Tag("platform")})
    @DisplayName("Авторизоваться как госслужащий c пустым полем пароля")
    @Description("Проверить, что при авторизации, если нажимаем кнопку \"Войти\" с пустым полем пароля возникает ошибка" +
            " \"Введите пароль\"")
    void checkAuthorizationWithEmptyPassword() {
        String username = generateRandomUsernameEn();
        loginPage.openAutorizationPageWithGosSudir()
                .mainAuthSudirWithoutPassword(username)
                .checkMessageEnterPassword(ENTER_PASSWORD.content);
    }

    @Test
    @AllureId("21177")
    @NoAuth
    @Owner("Gordienko")
    @Layer("ui")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("negative"), @Tag("ldap"),
            @Tag("cdp-gateway"), @Tag("keyckloack"), @Tag("auth")})
    @DisplayName("Авторизоваться с неверным логином в форме \"Восстановление пароля\"")
    @Description("Проверить, что при авторизации ввода неверного логина выдаёт ошибку \"Пользователь не найден\"")
    void checkingPasswordRecoveryWithIncorrectLogin() {
        String login = "1";
        loginPage
                .openAutorizationPageWithLoginAndPassword()
                .checkLoginPage()
                .enterButtonLoginAndPassword()
                .clickOnTheRecoverPasswordButton()
                .enterAnIncorrectLoginInThePasswordRecoveryField(login)
                .clickTheRestoreButton()
                .checkTheErrorMessage(USER_IS_NOT_FOUND.content);
    }
    @Test
    @AllureId("21174")
    @NoAuth
    @Owner("Gordienko")
    @Layer("ui")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("negative"), @Tag("ldap"),
            @Tag("cdp-gateway"), @Tag("keyckloack"), @Tag("auth"), @Tag("platform")})
    @DisplayName("Авторизоваться на странице авторизации с пустыми полями")
    @Description("Проверить, что пользователь при авторизации с пустыми полями," +
            " получает ошибку  \"Неправильное имя пользователя или пароль.\"")
    void loginOnLoginPageWithEmptyFields() {
        loginPage.openAutorizationPageWithLoginAndPassword()
                .enterButtonLoginAndPassword()
                .submitButtonErrorCredentials()
                .checkErrorIncorrectUsernameOrPassword(WRONG_NAME_OR_PASSWORD.content);
    }

    @Test
    @AllureId("21176")
    @NoAuth
    @Owner("Gordienko")
    @Layer("ui")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("negative"), @Tag("ldap"),
            @Tag("cdp-gateway"), @Tag("keyckloack"), @Tag("auth"), @Tag("platform")})
    @DisplayName("Авторизоваться на странице авторизации только c паролем")
    @Description("Проверить, что при авторизации с одним паролем - пользователь получает ошибку" +
            " \"Неправильное имя пользователя или пароль.\"")
    void loginToTheAuthorizationPageWithAPasswordOnly() {
        String password = "*****";
        loginPage.openAutorizationPageWithLoginAndPassword()
                .logInToTheLoginPageWithAPasswordOnly(password)
                .checkErrorIncorrectUsernameOrPassword(WRONG_NAME_OR_PASSWORD.content);
    }

    @Test
    @AllureId("21175")
    @NoAuth
    @Owner("Gordienko")
    @Layer("ui")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("negative"), @Tag("ldap"),
            @Tag("cdp-gateway"), @Tag("keyckloack"), @Tag("auth"), @Tag("platform")})
    @DisplayName("Авторизоваться на страницу авторизации только с логином")
    @Description("Проверить, что при авторизации с одним логином - пользователь получает ошибку" +
            " \"Неправильное имя пользователя или пароль.\"")
    void loginToTheAuthorizationPageOnlyWithLogin() {
        String username = "79449440513";
        String password = "";
        loginPage.openAutorizationPageWithLoginAndPassword()
                .logInToTheLoginPageUsingOnlyYourLogin(username, password)
                .checkErrorIncorrectUsernameOrPassword(WRONG_NAME_OR_PASSWORD.content);
    }

    @Test
    @AllureId("20607")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("positive"), @Tag("ldap"), @Tag("cdp-gateway"),
            @Tag("keyckloack"), @Tag("auth"), @Tag("platform")})
    @DisplayName("Добавить быстрые ссылки в блок")
    @Description("Проверить возможность добавления быстрых ссылок")
    void quickLinksBlockShouldBeDisplayedAfterSuccessLogin() {
        mainPage
                .checkLoadBlockFormQuickLinks()
                .clickOnThePencilButtonInTheQuickLinksBlock()
                .fillInTheLinkField(LINKS)
                .fillInTheNameField(NAME)
                .clickTheSaveButton()
                .clickTheDeleteElementButton()
                .clickTheYesDeleteButton()
                .clickTheSaveButton()
                .clickTheCloseButton()
                .checkLoadMainPage();

    }

    @Test
    @AllureId("21259")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("negative"), @Tag("ldap"),
            @Tag("cdp-gateway"), @Tag("keyckloack"), @Tag("auth"), @Tag("platform")})
    @DisplayName("Удалить ссылку в блоке \"Быстрые ссылки\"")
    @Description("Проверить, что удаляется созданная ссылка")
    void deleteALinkInTheQuickLinksBlock() {
        mainPage
                .checkLoadBlockFormQuickLinks()
                .clickOnThePencilButtonInTheQuickLinksBlock()
                .fillInTheLinkField(LINKS)
                .fillInTheNameField(NAME)
                .clickTheDeleteElementButton()
                .clickTheYesDeleteButton()
                .clickTheSaveButton()
                .clickTheCloseButton()
                .checkTheDisplayOfRecordsInABlock();
    }

    @Test
    @AllureId("21260")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(3)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("negative"), @Tag("ldap"),
            @Tag("cdp-gateway"), @Tag("keyckloack"), @Tag("auth"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Добавить некорректные ссылки в блок \"Быстрые ссылки\"")
    @Description("Проверить, что при добавлении некорректных ссылок - всплывает ошибка об предупреждении: \"Внимание\n" +
            "Сохранение заблокировано формулами контроля: \"Ссылка на внешние ресурсы недопустима.\"")
    void addIncorrectLinksToTheQuickLinksBlock() {
        mainPage
                .checkLoadBlockFormQuickLinks()
                .clickOnThePencilButtonInTheQuickLinksBlock()
                .enterAnIncorrectLinkInTheLinkField()
                .clickTheSaveButton()
                .checkTheErrorSavingIsBlockedByControlFormulas();
    }

    @Test
    @AllureId("20335")
    @NoAuth
    @Owner("Gordienko")
    @Layer("ui")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("positive"), @Tag("ldap"),
            @Tag("gatekeeper-ui"), @Tag("mdm"), @Tag("auth"), @Tag("platform"), @Tag("flaky")})
    @DisplayName("Авторизация на портале как госслужащий")
    @Description("Проверить, что авторизация как гос. служащий проходит успешно!")
    void authorizationOnThePortalAsACivilServant() {
        LoadTestUser user = new LoadTestUser(75);
        loginPage.openAutorizationPageWithGosSudir();
        loginPage.mainAuthInSudirGos(user.getLogin(), user.getPassword());
        loginSmsVerificationPage.verifyBySms(user.getPhone());
        trustBrowserPage.trustBrowser();
        loginPage.checkLoadMainPage();
    }

    @Test
    @AllureId("20346")
    @NoAuth
    @Owner("Gordienko")
    @Layer("ui")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("positive"), @Tag("ldap"),
            @Tag("gatekeeper-ui"), @Tag("mdm"), @Tag("auth"), @Tag("platform"), @Tag("flaky")})
    @DisplayName("Функции Back-channel Logout для внутреннего контура")
    @Description("Проверить функцию Back-channel Logout для внутреннего контура")
    void backchannelLogoutFunctionsForInnerLoop() {
        LoadTestUser user = new LoadTestUser(75);
        loginPage.openAutorizationPageWithGosSudir();
        loginPage.mainAuthInSudirGos(user.getLogin(), user.getPassword());
        loginSmsVerificationPage.verifyBySms(user.getPhone());
        trustBrowserPage.trustBrowser();
        loginPage.checkLoadMainPage();
        loginPage.clickTheLogoutButtonOnTheMainPage();
        loginPage.checkThatTheUserIsLoggedOutFromTheMainPage();
    }

    @Test
    @UserParameterFromVault(1)
    void checkLoadUserFromVault() {
        Optional<LoadUserFromVault> optionalUserParameterFromVault = LoadUserFromVault.loadUser(1);
        LoadUserFromVault loadUserFromVault = optionalUserParameterFromVault.orElseThrow();

        log.info("Берем пользователя из Vault: {} / {}", loadUserFromVault.login(), loadUserFromVault.password());
    }
}


