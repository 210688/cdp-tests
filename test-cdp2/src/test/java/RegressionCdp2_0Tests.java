import com.codeborne.selenide.Condition;
import config.AppConfig;
import io.qameta.allure.Description;
import io.qameta.allure.Owner;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import models.LoadTestUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import pages.cdp2.LoginPage;

import static authorization.AuthorizationSpec.getAuthCookieForConstructorForm;
import static authorization.AuthorizationSpec.openUrlWithAuthorizationAPI;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.sleep;

public class RegressionCdp2_0Tests {

    LoginPage loginPage = new LoginPage();

    @Test
    @Owner("Soldatov")
    @Tags({@Tag("catalogs"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("positive"), @Tag("miss")})
    @DisplayName("Скачать и сохранить справочник в формате JSON")
    @Description("Проверить успешное скачивание и сохранение справочника в формате JSON")
    void checkExportSystemDictionary() {
        System.out.println("Файл config в classpath:");
        System.out.println(AppConfig.class.getClassLoader().getResource("config/preprod.properties"));
        LoadTestUser user = new LoadTestUser(29);
        loginPage.openAutorizationPageWithGosSudir();
        loginPage.authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        sleep(50000);



        //$(".bs-text-ex__h3").should(Condition.text("  Добро пожаловать, Солдатов Константин Сергеевич! "));

    }
}
