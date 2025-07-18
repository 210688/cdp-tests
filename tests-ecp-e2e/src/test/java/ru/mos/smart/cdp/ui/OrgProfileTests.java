package ru.mos.smart.cdp.ui;

import helpers.junit.annotations.Defect;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.UserParameter;
import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.testBase.CdpTestBase;

import static data.enums.RegistersList.ORGPROFILE;
import static data.enums.Sidebar.*;

@Epic("OASI")
@Feature("CDP")
@Story("ORGPROFILE")
public class OrgProfileTests extends CdpTestBase {

    private static final Logger logger = LoggerFactory.getLogger(OrgProfileTests.class);
    @Test
    @AllureId("21185")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("negative"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ui"), @Tag("cdp"), @Tag("orgprofile"),
            @Tag("platform")})
    @DisplayName("Ввод спец. символов в фильтр \"Название\"")
    @Description("Проверить, что при вводе спец. символов в фильтр \"Название\" отображается пустая страница возможностей ")
    void searchForOpportunitiesByNameThroughSpecialSymbols() {
        sidebarPage
                .clickSidebarMenu(SERVICES_AND_FUNCTION)
                .goToSubMenu(SERVICES_AND_FUNCTION, OPPORTUNITIES);
        registersPage
                .checkRegistryListNotEmpty();
        orgProfilePage
                .clickOnTheFilterButton()
                .enterInTheNameFieldSpecialSymbols("*<.?")
                .clickTheApplyButton()
                .checkThatThereAreNoEntriesInTheCapabilities();
    }

    //@Test
    @Flaky
    @AllureId("21184")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("negative"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ui"), @Tag("cdp"), @Tag("orgprofile"),
            @Tag("platform"), @Tag("flakyTest")})
    @DisplayName("Ввод латинских букв в фильтр \"Название\" ")
    @Description("Проверить, что при вводе латинских букв в фильтр \"Название\" отображается пустая страница возможностей")
    void executeByNameToSearchForOpportunitiesUsingTheLatinAlphabet() {
        sidebarPage
                .clickSidebarMenu(SERVICES_AND_FUNCTION)
                .goToSubMenu(SERVICES_AND_FUNCTION, OPPORTUNITIES);
        registersPage
                .checkRegistryListNotEmpty();
        orgProfilePage
                .clickOnTheFilterButton()
                .enterTheLatinAlphabetInTheNameField("Mos")
                .clickTheApplyButton()
                .checkThatThereAreNoEntriesInTheCapabilities();
    }

    @Test
    @AllureId("21180")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("negative"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ui"), @Tag("cdp"), @Tag("orgprofile"),
            @Tag("platform")})
    @DisplayName("Не находит \"Название реестра\" при вводе латиницы")
    @Description("Проверить, что при вводе латинских букв в фильтр \"Название реестра\" отображается пустая страница реестров")
    void searchForRegistersByNameUsingTheLatinAlphabet() {
        sidebarPage
                .clickSidebarMenu(INFORMATION)
                .goToSubMenu(INFORMATION, REGISTERS);
        registersPage
                .checkRegistryListNotEmpty();
        orgProfilePage
                .clickOnTheFilterButton()
                .enterLatinLettersInTheRegistryNameField("Mos")
                .checkThatThereAreNoEntriesInTheRegistries();
    }

    //@Test
    @Flaky
    @AllureId("21181")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("negative"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ui"), @Tag("cdp"), @Tag("orgprofile"),
            @Tag("platform"), @Tag("flakyTest")})
    @DisplayName("Ввод спец. символов в фильтр \"Название реестра\" ")
    @Description("Проверить, что при вводе спец. символов в фильтр \"Название реестра\" отображается пустая страница реестров")
    void searchForRegistersByNameUsingSpecialSymbols() {
        sidebarPage
                .clickSidebarMenu(INFORMATION)
                .goToSubMenu(INFORMATION, REGISTERS);
        registersPage
                .checkRegistryListNotEmpty();
        orgProfilePage
                .clickOnTheFilterButton()
                .enterSpecialInTheRegisterNameFieldSymbols("<.@#")
                .checkThatThereAreNoEntriesInTheRegistries();
    }

    @Test
    @AllureId("21182")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("negative"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ui"), @Tag("cdp"), @Tag("orgprofile"),
            @Tag("platform")})
    @DisplayName("Ввод латинских букв в фильтр \"Обладатель информации\"")
    @Description("Проверить, что при вводе латинских букв в фильтр \"Обладатель информации\" отображается пустая страница реестров")
    void searchForRegistersByOwnerOfInformationUsingTheLatinAlphabet() {
        sidebarPage
                .clickSidebarMenu(INFORMATION)
                .goToSubMenu(INFORMATION, REGISTERS);
        registersPage
                .checkRegistryListNotEmpty();
        orgProfilePage
                .clickOnTheFilterButton()
                .enterTheLatinAlphabetInTheInformationHolderField("UGD")
                .checkThatThereAreNoEntriesInTheRegistries();
    }

    //@Test
    @Flaky
    @AllureId("21183")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("negative"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ui"), @Tag("cdp"), @Tag("orgprofile"),
            @Tag("platform"), @Tag("flakyTest")})
    @DisplayName("Поиск Обладателя информации реестра по фильтру \"Обладатель информации\" через специальные символы")
    @Description("Проверить, что при вводе специальных символов в фильтр \"Обладатель информации\" отображается пустая страница реестров")
    void searchForRegistersByOwnerOfInformationThroughSpecialSymbols() {
        sidebarPage
                .clickSidebarMenu(INFORMATION)
                .goToSubMenu(INFORMATION, REGISTERS);
        registersPage
                .checkRegistryListNotEmpty();
        orgProfilePage
                .clickOnTheFilterButton()
                .enterSpecialInformationInTheInformationHolderFieldSymbols(">,/^%")
                .checkThatThereAreNoEntriesInTheRegistries();
    }

    @Test
    @Defect({"https://itpm.mos.ru/browse/CDP-1481"})
    @AllureId("20157")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("positive"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ui"), @Tag("cdp"), @Tag("orgprofile")})
    @DisplayName("Открыть карточку профиля организации")
    @Description("Проверить, что открывается карточка в реестре \"Профиль организации\"")
    void openOrganizationProfileCard() {
        sidebarPage
                .clickSidebarMenu(INFORMATION)
                .goToSubMenu(INFORMATION, REGISTERS);
        registersPage
                .goToRegistry(ORGPROFILE);
        orgProfilePage
                .checkThatTheOrganizationProfilesRegistryOpens()
                .enterTheNameInTheSearchField()
                .clickTheFindButton()
                .clickOnTheNameInTheTable()
                .checkThatTheCardOpens();
    }
}

