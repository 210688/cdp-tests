import helper.junit.annotations.Layer;
import io.qameta.allure.*;
import models.LoadTestUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import pages.cdp2.LoginPage;
import pages.cdp2.MainPage;
import pages.cdp2.SidebarPage;

import static data.enums.Sidebar.OPPORTUNITIES;
import static data.enums.Sidebar.SERVICES_AND_FUNCTION;


@Epic("ОАСИ")
@Feature("CDP2")
@Story("AUTOTEST")
public class Cdp2Tests {

    LoginPage loginPage = new LoginPage();
    MainPage mainPage = new MainPage();
    SidebarPage sidebar = new SidebarPage();
    LoadTestUser user = new LoadTestUser(29);

    @Test
    @AllureId("29390")
    @Owner("Soldatov")
    @Layer("UI")
    @Tags({@Tag("stage_cdp"), @Tag("preprod_cdp"), @Tag("prod_cdp"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Авторизация")
    @Description("Проверить успешную авторизацию в систему 'ЕЦП2.0' ")
    void successfulLoginTest() {
        loginPage
                .openAutorizationPageWithGosSudir()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage.checkVisibleMessage();
    }

    @Test
    @AllureId("29385")
    @Owner("Soldatov")
    @Layer("UI")
    @Tags({@Tag("stage_cdp"), @Tag("preprod_cdp"), @Tag("prod_cdp"), @Tag("cdp_2"), @Tag("autorization")})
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
    @Tags({@Tag("stage_cdp"), @Tag("preprod_cdp"), @Tag("prod_cdp"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Отображение формы Возможности")
    @Description("Проверить отображения формы Возможности")
    void checkVisibleTest() {
        loginPage
                .openAutorizationPageWithGosSudir()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleSidebar();
        sidebar
                .shouldSeeMenuItem(SERVICES_AND_FUNCTION)
                .clickSidebarMenu(SERVICES_AND_FUNCTION)
                .goToSubMenu(SERVICES_AND_FUNCTION, OPPORTUNITIES)
                .shouldVisibleActions()
                .shouldVisibleButtonFilter()
                .shouldVisibleButtonFavourites();
    }
}
