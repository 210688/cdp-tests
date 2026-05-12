package pages.cdp2;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import java.time.Duration;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byName;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static config.ConfigHelper.getWebUrl;
import static config.ConfigHelper.getWebUrlCdpV2;
import static io.qameta.allure.Allure.step;
import static java.time.Duration.ofSeconds;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;
import static utils.TimeoutProviderForDifferentEnvironments.uiTimeout;

public class LoginPage {
    private static final SelenideElement
            gosSudir = $("#social-oidc"),
            header = $(".system-name"),
            submitButton = $("button#bind"),
            techSupportButton = $("[class='login-page-footer__mail']"),
            registrationProcedureButton = $(".login-page-footer__reg"),
            pageTitle = $(".page-title"),
            newPageTitle = $("h2.system-header__h1"),
            loginInput = $("#login"),
            passwordInput = $("#password");

    @Step("Открыть страницу авторизации Войти как госслужащий")
    public LoginPage openAutorizationPageWithGosSudir() {
        open(getWebUrl());
        return this;
    }

    @Step("Открыть страницу авторизации Войти как госслужащий")
    public LoginPage openAutorizationPageWithGosSudirCdp2() {
        String url = getWebUrlCdpV2();
        open(getWebUrlCdpV2());
        return this;
    }

    @Step("Закрытие браузера")
    public LoginPage closeBrowser() {
        closeWebDriver();
        return this;
    }

    @Step("Проверить доступность страницы авторизации 'Вход в Единую Цифровую Платформу 2.0' ")
    public static void checkAuthorizationPageSudir() {
        pageTitle.shouldHave(text("Вход в Единую Цифровую Платформу")); //после правки страницы со стороны дита строку заменить на pageTitle.shouldHave(text("Вход в Единую Цифровую Платформу 2.0"));
    }

    @Step("Проверить доступность страницы авторизации 'Вход в Единую Цифровую Платформу 2.0' ")
    public static void checkNewAuthorizationPageSudir() {
        try {
            newPageTitle.shouldHave(text("Доступ к внутренним информационным ресурсам города Москвы"),uiTimeout());
        }
        catch (AssertionError e) {
            open("https://sudir-test.mos.ru/blitz/login/methods/password");
            newPageTitle.shouldHave(text("Доступ к внутренним информационным ресурсам города Москвы"));
        }
    }

    @Step("Проверить доступность кнопки 'Войти' на странице 'Вход в Единую Цифровую Платформу 2.0' ")
    public static void checkButtonEnter() {
        try {
            submitButton.shouldHave(text("Войти"),uiTimeout());
        }
        catch (AssertionError e) {
            open("https://sudir-test.mos.ru/blitz/login/methods/password");
            submitButton.shouldHave(text("Войти"));
        }
    }

    @Step("Нажать на кнопку 'Войти как госслужащий' на странице авторизации Единой Цифровой платформы 2.0 ")
    public static void loginSudir() {
        gosSudir.shouldBe(visible, uiTimeout());
        gosSudir.click();
    }

    @Step("Проверка наличия ссылки 'Техподдержка' на странице авторизации")
    public LoginPage checkTechSupportButton() {
        techSupportButton.shouldHave(text("Техподдержка"), uiTimeout()).shouldBe(visible);
        return this;
    }

    @Step("Проверка наличия ссылки 'Порядок регистрации' на странице авторизации")
    public LoginPage checkRegistrationProcedureLink() {
        registrationProcedureButton.shouldHave(text("Порядок регистрации"), uiTimeout()).shouldBe(visible);
        return this;
    }


    @Step("Ввести логин")
    private void enterLogin(String login) {
        loginInput.setValue(login);
    }

    public static void enterPassword(String password) {
        passwordInput.setValue(password);
    }

    @Step("Нажать кнопку 'Войти' ")
    public static void clickButton() {
        submitButton.click();
    }

    public void authorizationInGovernmentEmployee(String login, String password) {
        step("Авторизоваться как государственный служащий в систему 'Единая Цифровая Платформа 2.0' : ", () -> {
            loginSudir();
            checkNewAuthorizationPageSudir();
            checkButtonEnter();
            enterLogin(login);
            enterPassword(password);
            clickButton();
        });
    }
}
