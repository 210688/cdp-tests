package ru.mos.smart.cdp.ui;

import com.codeborne.selenide.FileDownloadMode;
import data.enums.HeaderTableCdp;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageOnly;
import helpers.junit.annotations.UserParameter;
import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.testBase.CdpTestBase;

import static com.codeborne.selenide.Configuration.fileDownload;
import static data.enums.HeaderTableCdp.*;
import static data.enums.OpportunityList.ADD_A_NEW_EVENT_SUBSCRIPTION_REGISTRY_ENTRY;
import static data.enums.OpportunityList.FEEDBACK_FORM;
import static data.enums.QuickLinksBlock.LINKS1;
import static data.enums.QuickLinksBlock.NAME1;
import static data.enums.RegistersList.ADDRESSES;
import static data.enums.Sidebar.*;

@Epic("OASI")
@Feature("CDP")
@Story("CDPMAIN")
public class CdpMainTests extends CdpTestBase {

    //@Test
    @Flaky
    @AllureId("21197")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(15)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("main"), @Tag("cdp"), @Tag("negative"), @Tag("cdpmain"),
            @Tag("platform"), @Tag("flakyTest")})
    @DisplayName("Найти несуществующую задачу через спец. символы")
    @Description("Проверить, что при вводе спец. символов в поиске не находит несуществующую задачу")
    public void searchPerformanceOnTheTasksPageForSpecialPurposesSymbols() {
        sidebarPage
                .clickSidebarMenu(SERVICES_AND_FUNCTION)
                .goToSubMenu(SERVICES_AND_FUNCTION, TASK);
        loginPage
                .checkLoadMainPage();
        cdpMainPage
                .enterSpecialInTheFieldSymbols()
                .checkThatTheTableIsEmpty();
    }

    //@Test
    @Flaky
    @AllureId("20365")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("main"), @Tag("positive"), @Tag("platform"), @Tag("cdp"),
            @Tag("flakyTest")})
    @DisplayName("Найти возможности")
    @Description("Проверить функционал поиска возможностей доступных пользователю")
    void checkSearchOpportunities() {
        sidebarPage
                .clickSidebarMenu(SERVICES_AND_FUNCTION)
                .goToSubMenu(SERVICES_AND_FUNCTION, OPPORTUNITIES);
        actionsPage
                .checkOpportunitiesPageLoad()
                .searchOpportunities(FEEDBACK_FORM)
                .applyButtonClick()
                .checkListOpportunities(FEEDBACK_FORM);
    }

/*    @Test
    @AllureId("20364")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(15)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("main"), @Tag("positive"), @Tag("platform"), @Tag("cdp")})
    @DisplayName("Найти задачи")
    @Description("Проверить поиска задач доступных пользователю")
    void checkSearchTasks() {
        sidebarPage.clickSidebarMenu(SERVICES_AND_FUNCTION)
                .goToSubMenu(SERVICES_AND_FUNCTION, TASK);
        taskPage.checkListTasks()
                .searchTasks(VVOD_DATA_AFS)
                .checkSearchTask(VVOD_DATA_AFS);
    }*/

    @Test
    @Comment("Создание любых документов, справочников запрещено на продуктивной среде")
    @OnPreprodAndStageOnly
    @AllureId("21488")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("main"), @Tag("positive"), @Tag("onlyStageAndPreprod")})
    @DisplayName("Скачать новости")
    @Description("Проверить скачивание новостей из блока \"Новости\"")
    void checkDownloadNews() {
        fileDownload = FileDownloadMode.FOLDER;
        mainPage.checkLoadBlockFormNews()
                .expandListAllNews()
                .checkDownloadNews();
    }

    //@Test
    @Flaky
    @AllureId("20609")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("main"), @Tag("positive"), @Tag("platform"), @Tag("cdp"),
            @Tag("flakyTest")})
    @DisplayName("Добавить реестры в блок \"Избранные реестры\"")
    @Description("Проверить добавление реестров в блок избранные реестры")
    void RegistersInFavoritesBlockShouldBeDisplayedAfterSuccessLogin() {
        mainPage
                .checkLoadBlockFormRegisterInFavorites();
        sidebarPage
                .clickSidebarMenu(INFORMATION)
                .goToSubMenu(INFORMATION, REGISTERS);
        registersPage
                .checkRegistryListNotEmpty()
                .searchInRegistry(ADDRESSES);
        mainPage
                .addQuickLinksRegisters()
                .checkRegistersMainPage();
        sidebarPage
                .clickSidebarMenu(INFORMATION)
                .goToSubMenu(INFORMATION, REGISTERS);
        registersPage
                .checkRegistryListNotEmpty()
                .searchInRegistry(ADDRESSES);
        mainPage
                .deleteQuickLinksRegister()
                .unchekRegistersMainPage();
    }

    @Test
    @Comment("Не стабильные локаторы, поиск более стабильных локаторов")
    @AllureId("22038")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("main"), @Tag("positive"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Добавить возможности в блок \"Возможностей в избранном\"")
    @Description("Проверить добавление возможностей в блок \"Возможностей в избранном\"")
    void AddOpportunitiesToTheOpportunitiesInFavoritesBlock() {
        mainPage
                .checkLoadBlockFormRegisterInFavorites();
        sidebarPage
                .clickSidebarMenu(SERVICES_AND_FUNCTION)
                .goToSubMenu(SERVICES_AND_FUNCTION, OPPORTUNITIES);
        actionsPage
                .checkOpportunitiesPageLoad()
                .searchOpportunities(FEEDBACK_FORM)
                .applyButtonClick()
                .checkListOpportunities(FEEDBACK_FORM)
                .addFeaturesToTheBlock()
                .checkTheDisplayOfTheOpportunityInTheOpportunitiesinFavoritesBlock();
        sidebarPage
                .clickSidebarMenu(SERVICES_AND_FUNCTION)
                .goToSubMenu(SERVICES_AND_FUNCTION, OPPORTUNITIES);
        actionsPage
                .checkOpportunitiesPageLoad()
                .searchOpportunities(FEEDBACK_FORM)
                .applyButtonClick()
                .checkListOpportunities(FEEDBACK_FORM)
                .removeAnOpportunityFromTheOpportunitiesInFavoritesBlock()
                .unchekRegistersMainPage();
    }

    //@Test
    @Flaky
    @AllureId("21312")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("auth"), @Tag("positive"), @Tag("platform"), @Tag("cdp"),
            @Tag("ldap"), @Tag("keycloak"), @Tag("flakyTest")})
    @DisplayName("Открыть ссылку из блока \"Возможности в избранном\"")
    @Description("Проверить, что открывается ссылка из блока \"Возможности в избранном\"")
    void openLinkFromTheFeaturesInFavoritesBlock() {
        mainPage
                .checkLoadBlockFormRegisterInFavorites();
        sidebarPage
                .clickSidebarMenu(SERVICES_AND_FUNCTION)
                .goToSubMenu(SERVICES_AND_FUNCTION, OPPORTUNITIES);
        actionsPage
                .checkOpportunitiesPageLoad()
                .searchOpportunities(ADD_A_NEW_EVENT_SUBSCRIPTION_REGISTRY_ENTRY)
                .applyButtonClick()
                .checkListOpportunities(ADD_A_NEW_EVENT_SUBSCRIPTION_REGISTRY_ENTRY)
                .addFeaturesToTheBlock()
                .checkTheDisplayOfTheOptionSendAnInvitationToRegisterInTheSystem()
                .clickOnTheLinkFromTheOpportunityBlock()
                .checkThatTheLinkOpened();
        sidebarPage
                .clickSidebarMenu(SERVICES_AND_FUNCTION)
                .goToSubMenu(SERVICES_AND_FUNCTION, OPPORTUNITIES);
        actionsPage
                .checkOpportunitiesPageLoad()
                .searchOpportunities(ADD_A_NEW_EVENT_SUBSCRIPTION_REGISTRY_ENTRY)
                .applyButtonClick()
                .checkListOpportunities(ADD_A_NEW_EVENT_SUBSCRIPTION_REGISTRY_ENTRY)
                .removeAnOpportunityFromTheOpportunitiesInFavoritesBlock()
                .unchekRegistersMainPage();
    }

    //@Test
    @Flaky
    @AllureId("21308")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("auth"), @Tag("positive"), @Tag("platform"), @Tag("cdp"),
            @Tag("ldap"), @Tag("keycloak"), @Tag("flakyTest")})
    @DisplayName("Открыть реестр в блоке \"Реестры в избранном\"")
    @Description("Проверить, что открываются реестры из блока \"Реестры в избранном\"")
    void openTheRegistryInTheRegistryInFavoritesBlock() {
        mainPage
                .checkLoadBlockFormRegisterInFavorites();
        sidebarPage
                .clickSidebarMenu(INFORMATION)
                .goToSubMenu(INFORMATION, REGISTERS);
        registersPage
                .checkRegistryListNotEmpty()
                .searchInRegistry(ADDRESSES);
        mainPage
                .addQuickLinksRegisters()
                .checkRegistersMainPage();
        actionsPage
                .clickOnTheLinkAddressRegister()
                .checkThatTheAddressRegistryIsOpen();
        sidebarPage
                .clickSidebarMenu(INFORMATION)
                .goToSubMenu(INFORMATION, REGISTERS);
        registersPage
                .checkRegistryListNotEmpty()
                .searchInRegistry(ADDRESSES);
        mainPage
                .deleteQuickLinksRegister()
                .unchekRegistersMainPage();
    }

    @Test
    @AllureId("21310")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("auth"), @Tag("positive"), @Tag("platform"), @Tag("cdp"),
            @Tag("ldap"), @Tag("keycloak")})
    @DisplayName("Открыть ссылку из меню блока \"Информационные системы\"")
    @Description("Поверить, что ссылка открывается из меню блока \"Информационные системы\"")
    void openTheLinkFromTheMenuOfTheInformationSystemsBlock() {
        HeaderTableCdp[] buttons = {FORGOT_YOUR_PASSWORD, LOGIN, LOGIN_VIA_OPERATING_SYSTEM_SESSION, INCOGNITA};
        mainPage
                .checkLoadBlockFormInformSystem()
                .openTheMenuInTheInformationSystemsBlock()
                .checkThatTheInformationSystemsBlockIsOpen()
                .clickOnTheLinkFromTheBlock()
                .checkThatTheButtonsArePresent(buttons);
    }

    @Test
    @AllureId("21309")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("auth"), @Tag("positive"), @Tag("platform"), @Tag("cdp"),
            @Tag("ldap"), @Tag("keycloak")})
    @DisplayName("Открыть ccылку из блока \"Информационные системы\"")
    @Description("Проверить, что ссылка открывается на прямую из блока \"Информационные системы\"")
    void openLinkFromTheInformationSystemsBlock() {
        HeaderTableCdp[] buttons = {FORGOT_YOUR_PASSWORD, LOGIN, LOGIN_VIA_OPERATING_SYSTEM_SESSION, INCOGNITA};
        mainPage
                .checkLoadBlockFormInformSystem()
                .openLinkDirectlyFromBlockd()
                .checkThatTheButtonsArePresent(buttons);
    }

    @Test
    @AllureId("21258")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("auth"), @Tag("positive"), @Tag("platform"), @Tag("cdp"),
            @Tag("ldap"), @Tag("keycloak")})
    @DisplayName("Редактировать ссылку в блоке быстрые ссылки")
    @Description("Проверить, что при редактировании ссылки(mos.ru/), всё сохраняется успешно")
    void editLinkInQuickLinksBlock() {
        mainPage
                .checkLoadBlockFormQuickLinks()
                .clickOnThePencilButtonInTheQuickLinksBlock()
                .renameTheLinkField(LINKS1)
                .renameTheNameField(NAME1)
                .clickTheSaveButton()
                .clickTheCancelButton()
                .waitForFormMainPage()
                .checkLoadingOfBlockNamedTwo();
    }

    //@Test
    @Flaky
    @AllureId("21198")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(15)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("main"), @Tag("negative"), @Tag("platform"), @Tag("cdp"),
            @Tag("cdpmain"), @Tag("flakyTest")})
    @DisplayName("Проверить работу поиска на странице \"Задачи\" по латинским буквам")
    @Description("Проверить, что при вводе латинских букв в поиске - ничего не находит")
    void checkTheSearchOnTheTasksPageUsingLatinLetters() {
        sidebarPage
                .clickSidebarMenu(SERVICES_AND_FUNCTION)
                .goToSubMenu(SERVICES_AND_FUNCTION, TASK);
        loginPage
                .checkLoadMainPage();
        cdpMainPage
                .enterLatinLettersInTheFindTaskField()
                .checkThatTheTableIsEmpty();
    }
}
