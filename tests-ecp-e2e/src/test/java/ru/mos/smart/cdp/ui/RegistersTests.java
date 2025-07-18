package ru.mos.smart.cdp.ui;

import helpers.junit.annotations.Component;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.UserParameter;
import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.testBase.CdpTestBase;

import static data.enums.RegistersList.ADDRESSES;
import static data.enums.RegistersList.DIT;
import static data.enums.Sidebar.INFORMATION;
import static data.enums.Sidebar.REGISTERS;

@Epic("OASI")
@Feature("CDP")
@Story("CATALOGS")
public class RegistersTests extends CdpTestBase {

    //@Test
    @Flaky
    @Component("Реестры")
    @AllureId("21325")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("registers"), @Tag("platform"),
            @Tag("positive"), @Tag("mdm"), @Tag("dicts"), @Tag("catalogs"), @Tag("flakyTest")})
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
