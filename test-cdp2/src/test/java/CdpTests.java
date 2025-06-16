import com.codeborne.selenide.Condition;
import com.codeborne.selenide.selector.ByText;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import io.restassured.http.Cookie;
import models.user.LoadTestUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.testBase.Cdp2TestBase;
import utils.testBase.CdpTestBase;

import java.util.Set;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static config.ConfigHelper.getWebUrl;
import static config.ConfigHelper.getWebUrlCdp2;
import static data.endpoints.AccessEndpoint.ACCESS_CRUD_PATCH_ID;
import static data.endpoints.AccessEndpoint.FORM_ADDIDNG_GU;
import static data.enums.Sidebar.OPPORTUNITIES;
import static data.enums.Sidebar.SERVICES_AND_FUNCTION;
import static java.time.Duration.ofSeconds;


@Epic("ОАСИ")
@Feature("CDP2")
@Story("AUTOTEST")

public class CdpTests extends Cdp2TestBase {

    LoadTestUser user = new LoadTestUser(29);

    @Test
    @AllureId("29390")
    @Owner("Soldatov")
    @Layer("UI")
    @Tags({@Tag("preprod_cdp2"), @Tag("prod_cdp2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Авторизация")
    @Description("Проверить успешную авторизацию в систему 'ЕЦП2.0' ")
    void successfulLoginTest() {
        String urlFormAddingGU = getWebUrlCdp2() + FORM_ADDIDNG_GU.getUrl();
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage.checkVisibleMessage();
    }

    @Test
    @AllureId("29385")
    @Owner("Soldatov")
    @Layer("UI")
    @Tags({@Tag("preprod_cdp2"), @Tag("prod_cdp2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Главная страница")
    @Description("Проверить отображения элементов Главной страницы")
    void checkElementMainPageTest() {
        loginPage
                .openAutorizationPageWithGosSudir()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleSidebar();
    }

    @Test
    @AllureId("29386")
    @Owner("Soldatov")
    @Layer("UI")
    @Tags({@Tag("preprod_cdp2"), @Tag("prod_cdp2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Отображение формы Возможности")
    @Description("Проверить отображения формы Возможности")
    void checkVisibleTest() {
        loginPage
                .openAutorizationPageWithGosSudir()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleSidebar();
        sidebarPage
                .shouldSeeMenuItem(SERVICES_AND_FUNCTION)
                .clickSidebarMenu(SERVICES_AND_FUNCTION)
                .goToSubMenu(SERVICES_AND_FUNCTION, OPPORTUNITIES)
                .shouldVisibleActions()
                .shouldVisibleButtonFilter()
                .shouldVisibleButtonFavourites();
    }
}
