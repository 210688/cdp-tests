package pages.cdp;

import io.qameta.allure.Step;

import static config.ConfigHelper.getWebSecureUrl;

public class WelcomePage {

    public static final String URL = getWebSecureUrl();

    @Step("Вход по логину и паролю")
    public LoginPage doLogin() {
        return new LoginPage();
    }

}
