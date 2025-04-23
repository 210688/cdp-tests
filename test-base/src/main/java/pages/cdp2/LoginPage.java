package pages.cdp2;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static config.ConfigHelper.getAuthorizationUrlEcp;
import static config.ConfigHelper.getWebUrl;
import static io.qameta.allure.Allure.step;

public class LoginPage {
    private static final SelenideElement
            gosSudir = $(byText("Войти как госслужащий")),
            gosSudirr = $("#social-oidc"),
            header = $(".system-name"),
            submitButton = $("#bind"),
            pageTitle = $(".page-title"),
            loginInput = $("#login"),
            passwordInput = $("#password");


    @Step("Открыть страницу авторизации Войти как госслужащий")
    public void openAutorizationPageWithGosSudir() {
        open(getAuthorizationUrlEcp());
    }

    @Step("Проверить доступность страницы авторизации 'Вход в Единую Цифровую Платформу 2.0' ")
    public static void checkAuthorizationPageSudir() {
        pageTitle.shouldHave(text("Вход в Единую Цифровую Платформу 2.0"));
    }

    @Step("Проверить доступность кнопки 'Войти' на странице 'Вход в Единую Цифровую Платформу 2.0' ")
    public static void checkButtonEnter() {
        submitButton.shouldHave(text("Войти"));
    }

    @Step("Нажать на кнопку 'Войти как госслужащий' на странице авторизации Единой Цифровой платформы 2.0 ")
    public static void loginSudir() {
        gosSudirr.click();
    }

    @Step("Ввести логин")
    private void enterLogin(String login) {
        loginInput.setValue(login);
    }

    @Step("Ввести пароль")
    public static void enterPassword(String login) {
        passwordInput.setValue(login);
    }

    @Step("Нажать кнопку 'Войти' ")
    public static void clickButton() {
        submitButton.click();
    }

    public LoginPage authorizationInGovernmentEmployee(String login, String password) {
        step("Авторизоваться как государственный служащий в систему 'Единая Цифровая Платформа 2.0' : ", () -> {
            loginSudir();
            checkAuthorizationPageSudir();
            checkButtonEnter();
            enterLogin(login);
            enterPassword(password);
            clickButton();
        });
        return this;
    }






}
