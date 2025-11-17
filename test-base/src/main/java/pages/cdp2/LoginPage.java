package pages.cdp2;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.*;
import static config.ConfigHelper.getWebUrl;
import static config.ConfigHelper.getWebUrlCdpV2;
import static io.qameta.allure.Allure.step;

public class LoginPage {
    private static final SelenideElement
            gosSudir = $(".kc-form-button"),
            header = $(".system-name"),
            techSupportButton = $("a[href='mailto:smart_support@mos.ru']"),
            registrationProcedureButton = $("a[href='https://newsmart-dev.mos.ru/static/Reg_gos.pdf"),
            submitButton = $("#bind"),
            pageTitle = $(".page-title"),
            loginInput = $("#login"),
            passwordInput = $("#password");

    @Step("Открыть страницу авторизации Войти как госслужащий")
    public LoginPage openAutorizationPageWithGosSudir() {
        open(getWebUrl());
        return this;
    }

    @Step("Открыть страницу авторизации Войти как госслужащий")
    public LoginPage openAutorizationPageWithGosSudirCdp2() {
        open(getWebUrlCdpV2());
        sleep(0);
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

    @Step("Проверить доступность кнопки 'Войти' на странице 'Вход в Единую Цифровую Платформу 2.0' ")
    public static void checkButtonEnter() {
        submitButton.shouldHave(text("Войти"));
    }

    @Step("Нажать на кнопку 'Войти как госслужащий' на странице авторизации Единой Цифровой платформы 2.0 ")
    public static void loginSudir() {
        gosSudir.click();
    }

    @Step("Проверка наличия ссылки 'Техподдержка' на странице авторизации")
    public LoginPage checkTechSupportButton() {
        techSupportButton.shouldHave(text("Техподдержка")).shouldBe(visible);
        return this;
    }

    @Step("Проверка наличия ссылки 'Порядок регистрации' на странице авторизации")
    public LoginPage checkRegistrationProcedureButton() {
        registrationProcedureButton.shouldHave(text("Порядок регистрации")).shouldBe(visible);
        return this;
    }

    @Step("Проверка наличия наличия базовых кнопок и ссылок на странице авторизации")
    public LoginPage checkBasicButtonsAndLinksOnLoginPage() {
        checkTechSupportButton()
                .checkRegistrationProcedureButton();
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
            checkAuthorizationPageSudir();
            checkButtonEnter();
            enterLogin(login);
            enterPassword(password);
            clickButton();
        });
    }
}
