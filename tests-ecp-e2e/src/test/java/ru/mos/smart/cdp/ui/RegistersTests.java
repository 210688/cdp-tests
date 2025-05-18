package ru.mos.smart.cdp.ui;

import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import ru.mos.smart.helpers.annotations.Component;
import ru.mos.smart.helpers.annotations.Layer;
import ru.mos.smart.helpers.annotations.UserParameter;
import ru.mos.smart.tests.TestBase;

import static ru.mos.smart.data.enums.RegistersList.ADDRESSES;
import static ru.mos.smart.data.enums.RegistersList.DIT;
import static ru.mos.smart.data.enums.Sidebar.INFORMATION;
import static ru.mos.smart.data.enums.Sidebar.REGISTERS;

@Epic("OASI")
@Feature("CDP")
@Story("CATALOGS")
public class RegistersTests extends TestBase {
    @Test
    @Component("Реестры")
    @AllureId("21325")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("registers"), @Tag("platform"),
            @Tag("positive"), @Tag("mdm"), @Tag("dicts"), @Tag("catalogs")})
    @DisplayName("Поиск реестров по названию")
    @Description("Проверить, что в результатах поиска по названию отображается нужный реестр указанный в поиске")
    void checkSearchRegistersByName() {
        sidebarPage
                .clickSidebarMenu(INFORMATION)
                .goToSubMenu(INFORMATION, REGISTERS);
        registersPage
                .checkRegistryListNotEmpty()
                .searchInRegistry(ADDRESSES)
                .checkRegistersInList(ADDRESSES);
    }

    @Test
    @Component("Реестры")
    @AllureId("21326")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("registers"), @Tag("platform"), @Tag("positive"),
            @Tag("mdm"), @Tag("dicts"), @Tag("catalogs")})
    @DisplayName("Поиск реестров по обладатель информации")
    @Description("Проверить, что в результатах поиска по обладатель информации отображается нужный реестр указанный в поиске")
    void checkSearchRegistersByInformation() {
        sidebarPage
                .clickSidebarMenu(INFORMATION)
                .goToSubMenu(INFORMATION, REGISTERS);
        registersPage
                .checkRegistryListNotEmpty()
                .searchByInformation(DIT)
                .checkRegistersInListInfo(DIT);
    }
}
