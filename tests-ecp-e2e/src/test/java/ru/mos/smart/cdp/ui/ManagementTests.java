package ru.mos.smart.cdp.ui;

import io.qameta.allure.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.mos.smart.config.LoginConfig;
import ru.mos.smart.helpers.annotations.Layer;
import ru.mos.smart.helpers.annotations.UserParameter;
import ru.mos.smart.tests.TestBase;

import static ru.mos.smart.data.enums.Sidebar.SETTINGS;
import static ru.mos.smart.data.enums.Sidebar.USER;

@Epic("OASI")
@Feature("CDP")
@Story("MANAGEMENT")
public class ManagementTests extends TestBase {
    @Test
    @AllureId("19847")
    @Disabled("Переписан на api AllureId\"21154\"")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(1)
    @DisplayName("Изменения в вкладке \"история изменения профиля пользователя\"")
    @Description("Проверить, что отображаются изменения во вкладке история изменения профиля пользователя")
    void checkHistoryEditInProfileUser() {
        String fio1 = LoginConfig.getLoginEdit();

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