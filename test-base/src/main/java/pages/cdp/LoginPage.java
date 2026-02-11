package pages.cdp;

import authorization.CookieAuthorization;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.Cookie;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Map;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.WebDriverRunner.getWebDriver;
import static config.ConfigHelper.getWebSecureUrl;
import static config.ConfigHelper.getWebUrl;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.AllureAttachments.attachScreenshot;
import static io.qameta.allure.Allure.addAttachment;
import static io.qameta.allure.Allure.step;
import static java.time.Duration.ofSeconds;
import static org.junit.jupiter.api.Assertions.fail;
import static utils.TimeoutProviderForDifferentEnvironments.*;


public class LoginPage {
    public static LoginSmsVerificationPage loginSmsVerificationPage = new LoginSmsVerificationPage();
    private final Logger log = LoggerFactory.getLogger(LoginPage.class);
    private static final String redirectUrl = getWebUrl();
    private static final SelenideElement
            usernameInput = $("#username"),
            loginInput = $("#login"),
            passwordInput = $("#password"),
            submitButton = $("#kc-login"),
            submitButtonSudir = $("#bind"),
            errorContainer = $(".blockMessage"),
            loginUsernameAndPassword = $(".login-page__login"),
            wrongPassword = $(".kc-feedback-text"),
            wrongLoginOrPasswordSudir = $(".blockquote-danger"),
            logoMain = $("#sidebar_header"),
            messageEnterPassword = $(".parsley-required"),
            recoverPasswordButton = $(".restore_open"),
            enterAnIncorrectLogin = $("#inputLogin"),
            restoreButton = $(".full-width.m-r-sm"),
            errorMessage = $(".error"),
            blockingPasswordRecovery = $("sub-frame-error"),
            incorrectUsernameOrPassword = $(".alert"),
            loginMethodsButton = $(byText("Другие способы входа")),
            phoneNumber = $("#login"),
            passwordField = $("#password"),
            loginButton = $("#bind"),
            theErrorMessage = $(".blockquote-danger"),
            systemHeaderSudir = $(".system-name"),
            systemHeaderLoginMethods = $(".system-header__desc"),
            systemHeader = $(".login-page__title"),
            gosSudir = $(byText("Войти как госслужащий")),
            logoutButton = $(".fa-sign-out"),
            userIsLoggedOutFromTheMainPage = $(".logout-success__text"),
            popupInTwoFactorAuthentication = $(".timeLeft-inject"),
            sidebarSystemName = $("#sidebar_system-name"),
            sudirLogin = $("#login"),
            sudirPassword = $("#password");


    private static void setCookies(Map<String, String> cookiesMap) {
        open("/reg/favicon.ico");
        cookiesMap.forEach((k, v) -> getWebDriver().manage().addCookie(new Cookie(k, v)));
        open(redirectUrl);
    }

    @Step("Проверить сообщение на странице авторизации войти по логину и паролю")
    public LoginPage checkLoginPage() {
        systemHeader.shouldHave(text("Правительство Москвы"));
        loginUsernameAndPassword.shouldHave(text("Войти по логину и паролю"));
        return this;
    }

    @Step("Проверить сообщение на странице авторизации другие способы входа")
    public static void checkTheMessageOnTheLoginPageForOtherLoginMethods() {
        systemHeaderLoginMethods.shouldHave(text(getDocumentValue("UNIFED_ACCESS_SYSTEM")));
        submitButtonSudir.shouldHave(text("Войти"));
    }

    @Step("Проверить сообщение на странице авторизации войти как госслужащий")
    public static void checkLoginPageGosSudir() {
        systemHeaderSudir.shouldHave(text("Единая система доступа"));
        submitButtonSudir.shouldHave(text("Войти"));
    }

    @Step("Проверить видимость логотипа на главной странице")
    public void checkLoadMainPage() {
        logoMain.shouldBe(visible, defaultTimeout());
    }

    @Step("Проверить открытие попапа в двухфакторной авторизации")
    public void checkTheOpeningOfThePopupInTwoFactorAuthentication() {
        popupInTwoFactorAuthentication.should(visible, defaultTimeout());
    }

    @Step("Нажать кнопку \"Выйти\" на главной странице")
    public void clickTheLogoutButtonOnTheMainPage() {
        logoutButton.click();
    }

    @Step("Проверить, сообщение 'Выход успешно завершен'")
    public void checkThatTheUserIsLoggedOutFromTheMainPage() {
        switchTo().window(1);
        userIsLoggedOutFromTheMainPage.shouldHave(text("Выход успешно завершен"));
    }

    @Step("Проверить сообщение об ошибке: {error}.")
    public void checkMessageWrongPasswordOrName(String error) {
        wrongLoginOrPasswordSudir.shouldHave(text(error), uiTimeout());
    }

    @Step("Проверить сообщение об ошибке: {error}")
    public void checkError(String error) {
        errorContainer.shouldHave(text(error));
        attachScreenshot("Аккаунт заблокирован");
    }

    @Step("Проверить сообщение об ошибке: \"{error}\" ")
    public void checkMessageEnterPassword(String error) {
        messageEnterPassword.shouldHave(text(error));
    }

    @Step("Ввести логин")
    public static void enterLoginSudir(String login) {
        loginInput.setValue(login);
    }

    @Step("Ввести логин")
    public void enterLoginCdp(String login) {
        usernameInput.shouldBe(visible, defaultTimeout()).val(login);
    }

    public static void enterPassword(String password) {
        passwordInput.shouldBe(visible, defaultTimeout()).val(password);
    }

    @Step("Нажать кнопку \"войти\" на странице входа по логину и паролю")
    public static void clickEnter() {
        submitButton.shouldBe(visible).click();
        if (!checkErrorMessageDisplay()) {
            sidebarSystemName.shouldBe(visible, longestTimeout());

        }
    }

    @Step("Проверить отображение логотипа 'Правительство Москвы' на главной странице")
    public static void logoMainPageShouldVisible() {
        SelenideElement logo = sidebarSystemName;
        logo.shouldBe(visible, defaultTimeout());

    }

    private static boolean checkErrorMessageDisplay() {
        if (wrongPassword.isDisplayed()) {
            addAttachment("Ошибка", "Проверить правильность введенных данных для авторизации");
            fail("Проверить правильность введенных данных для авторизации");
            return true;
        }
        return false;
    }

    @Step("Нажать кнопку \"Войти\" на странице авторизации через СУДИР")
    public static void clickEnterSudir() {
        submitButtonSudir.click();
    }

    @Step("Нажать кнопку \"Войти по логину и паролю\"")
    public LoginPage enterButtonLoginAndPassword() {
        loginUsernameAndPassword.click();
        return this;
    }

    @Step("Нажать кнопку \"Войти как госслужащий\" ")
    public static void loginGosSudir() {
        gosSudir.click();
    }

    @Step("Открыть страницу авторизации Войти как госслужащий")
    public LoginPage openAutorizationPageWithGosSudir() {
        open(getWebUrl());
        return this;
    }

    @Step("Открыть страницу авторизации с логином и паролем")
    public LoginPage openAutorizationPageWithLoginAndPassword() {
        open(getWebSecureUrl());
        return this;
    }

    public void mainAuthWithLoginAndPassword(String login, String password) {
        step("Авторизоваться в УЗ", () -> {
            log.info("Нажимаем 'Вход по логину и паролю'");
            try {
                enterButtonLoginAndPassword();
            } catch (Exception e) {
                log.error("Ошибка при нажатии кнопки входа по логину и паролю", e);
                throw e;
            }

            log.info("👤 Вводим логин: {}", login);
            try {
                enterLoginCdp(login);
            } catch (Exception e) {
                log.error("Ошибка при вводе логина", e);
                throw e;
            }

            log.info("Вводим пароль");
            try {
                enterPassword(password);
            } catch (Exception e) {
                log.error("Ошибка при вводе пароля", e);
                throw e;
            }

            log.info("➡Нажимаем кнопку 'Войти'");
            try {
                clickEnter();
            } catch (Exception e) {
                log.error("Ошибка при клике на 'Войти'", e);
                throw e;
            }

            log.info("Проверяем, что логотип главной страницы виден");
            try {
                logoMainPageShouldVisible();
            } catch (Exception e) {
                log.error("Логотип не отобразился — возможно, авторизация не удалась", e);
                throw e;
            }

            log.info("Успешная авторизация за пользователя: {}", login);
        });
    }

    public LoginPage mainAuthInSudirGos(String login, String password) {
        step("Авторизоваться как государственный служащий: ", () -> {
            loginGosSudir();
            checkLoginPageGosSudir();
            enterLoginSudir(login);
            enterPassword(password);
            clickEnterSudir();
        });
        return this;
    }

    public LoginPage logInUsingOtherLoginMethods(String login, String password) {
        step("Авторизоваться через другие способы входа: ", () -> {
            loginGosSudir();
            checkTheMessageOnTheLoginPageForOtherLoginMethods();
            enterLoginSudir(login);
            enterPassword(password);
            clickEnterSudir();
        });
        return this;
    }

    public LoginPage mainAuthSudirWithoutPassword(String login) {
        step("Авторизоваться как государственный служащий с не заполненным полем пароль", () -> {
            loginGosSudir();
            enterLoginSudir(login);
            clickEnterSudir();
        });
        return this;
    }

    public static void openUrlWithAuthorizationAPI(String login, String password) {
        step("Авторизоваться на портале используя учетную запись", (step) -> {
            step.parameter("Login", login);
            CookieAuthorization authorization = new CookieAuthorization();
            setCookies(authorization.getAuthCookie(login, password));
        });
    }

    @Step("Нажать кнопку \"Войти\"")
    public LoginPage submitButtonErrorCredentials() {
        submitButton.click();
        return this;
    }


    @Step("Нажать на кнопку \"Восстановить пароль\"")
    public LoginPage clickOnTheRecoverPasswordButton() {
        recoverPasswordButton.click();
        return this;
    }

    @Step("Ввести неправильный логин в поле \"Восстановление пароля\"")
    public LoginPage enterAnIncorrectLoginInThePasswordRecoveryField(String value) {
        switchTo().frame(0);
        enterAnIncorrectLogin.setValue(value);
        return this;
    }

    @Step("Нажать кнопку \"Восстановить\"")
    public LoginPage clickTheRestoreButton() {
        restoreButton.click();
        return this;

    }

    @Step("Проверить сообщение об ошибке: \"{error}\"")
    public void checkTheErrorMessage(String error) {
        errorMessage.shouldHave(text(error));
    }

    @Step("Проверить окно блокировки восстановления пароля")
    public void checkTheBlockingRecoveryPassword() {
        blockingPasswordRecovery.should(visible);
    }


    public LoginPage logInToTheLoginPageWithAPasswordOnly(String password) {
        step("Авторизоваться на странице авторизации только c паролем", () -> {
            enterButtonLoginAndPassword();
            enterPassword(password);
            submitButtonErrorCredentials();
        });
        return this;
    }

    public LoginPage loginOnLoginPageWithEmptyFields() {
        step("Авторизоваться на странице авторизации с пустыми полями", () -> {
            enterButtonLoginAndPassword();
            submitButtonErrorCredentials();
        });
        return this;
    }

    public LoginPage logInToTheLoginPageUsingOnlyYourLogin(String username, String password) {
        step("Авторизоваться на странице авторизации только с логином", () -> {
            enterButtonLoginAndPassword();
            enterLoginCdp(username);
            enterPassword(password);
            submitButtonErrorCredentials();
        });
        return this;
    }

    @Step("Авторизоваться через другие способы входа")
    public LoginPage logInUsingOtherLoginMethods() {
        open(getWebUrl());
        clickOnTheOtherLoginMethodsButton();
        enterYourPhoneNumberInTheField();
        enterAnIncorrectPasswordInThePasswordField();
        clickTheLoginButton();
        return this;
    }

    @Step("Нажать на кнопку \"Другие способы входа\"")
    public void clickOnTheOtherLoginMethodsButton() {
        loginMethodsButton.click();
    }

    @Step("Ввести в поле \"Телефон, электронная почта или СНИЛС\" номер телефона")
    public void enterYourPhoneNumberInTheField() {
        phoneNumber.setValue("+79998882569");
    }

    @Step("Ввести в поле \"пароль\" - неверный пароль")
    public void enterAnIncorrectPasswordInThePasswordField() {
        passwordField.setValue("123");
    }

    @Step("Нажать кнопку \"Войти\"")
    public static void clickTheLoginButton() {
        loginButton.click();
    }

    @Step("Проверить, cообщение об ошибке - \"Введен некорректный логин или пароль.\"")
    public void checkIfTheErrorMessage(String error) {
        theErrorMessage.shouldHave(text(error));
    }

    @Step("Проверить сообщение об ошибке: \"Неправильное имя пользователя или пароль.\"")
    public void checkErrorIncorrectUsernameOrPassword(String error) {
        incorrectUsernameOrPassword.shouldHave(text(error));
    }

    @Step("Авторизоваться на портале как госслужащий")
    public static void logInToThePortalAsACivilServant() {

        open(getWebUrl());
        gosSudir.click();
        checkLoginPageGosSudir();
        clickTheLoginButton();
        //loginSmsVerificationPage.verifyBySms("79449440028");
    }
}

