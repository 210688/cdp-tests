package ru.mos.smart.cdp.ui;

import config.LoginConfig;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.UserParameter;
import io.qameta.allure.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import utils.testBase.CdpTestBase;

import static config.LoginConfig.getLoginEdit;
import static data.enums.Sidebar.SETTINGS;
import static data.enums.Sidebar.USER;


@Epic("OASI")
@Feature("CDP")
@Story("MANAGEMENT")
public class ManagementTests extends CdpTestBase {
    @Test
    @AllureId("19847")
    @Disabled("Переписан на api AllureId\"21154\"")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(1)
    @DisplayName("Изменения в вкладке \"история изменения профиля пользователя\"")
    @Description("Проверить, что отображаются изменения во вкладке история изменения профиля пользователя")
    void checkHistoryEditInProfileUser() {
        String fio1 = getLoginEdit();

        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, USER);
        userPage
                .checkLoadUserPage()
                .searchUser(fio1)
                .checkLoadUserList()
                .goToCardUser(fio1)
                .goToProFileChangeHistory();
    }
}