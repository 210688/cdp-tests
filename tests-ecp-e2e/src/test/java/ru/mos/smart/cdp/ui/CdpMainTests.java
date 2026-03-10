package ru.mos.smart.cdp.ui;

import com.codeborne.selenide.FileDownloadMode;
import data.enums.HeaderTableCdp;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageAndLcsOnly;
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
import static utils.RandomUtils.getRandomLatinsCharacters;
import static utils.RandomUtils.getRandomSpecSymbol;

@Epic("OASI")
@Feature("CDP")
@Story("CDPMAIN")
public class CdpMainTests extends CdpTestBase {

    @Test
    @AllureId("21197")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(4)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("main"), @Tag("cdp"), @Tag("negative"), @Tag("cdpmain"),
            @Tag("platform")})
    @DisplayName("Найти несуществующую задачу через спец. символы")
    @Description("Проверить, что при вводе спец. символов в поиске не находит несуществующую задачу")
    public void searchPerformanceOnTheTasksPageForSpecialPurposesSymbols() {
        String values = getRandomSpecSymbol(5);
        loginPage
                .checkLoadMainPage();
        sidebarPage
                .clickSidebarMenu(SERVICES_AND_FUNCTION)
                .goToSubMenu(SERVICES_AND_FUNCTION, TASK);
        cdpMainPage
                .enterSpecialInTheFieldSymbols(values)
                .checkThatTheTableIsEmpty();
    }

    @Test
    @AllureId("20365")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(5)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("main"), @Tag("positive"), @Tag("platform"), @Tag("cdp")})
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
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("main"), @Tag("positive"), @Tag("platform"), @Tag("cdp"),
     @Tag("flaky")})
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
    @Comment(description = "Создание любых документов, справочников запрещено на продуктивной среде")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("21488")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(6)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("main"), @Tag("positive"), @Tag("onlyStageAndPreprod"), @Tag("platform")})
    @DisplayName("Скачать новости")
    @Description("Проверить скачивание новостей из блока \"Новости\"")
    void checkDownloadNews() {
        fileDownload = FileDownloadMode.FOLDER;
        mainPage.checkLoadBlockFormNews()
                .expandListAllNews()
                .checkDownloadNews();
    }

    @Test
    @AllureId("20609")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(7)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("main"), @Tag("positive"), @Tag("platform"), @Tag("cdp"),
            @Tag("positive")})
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
    @Comment(description = "Нестабильные локаторы, поиск более стабильных локаторов")
    @AllureId("22038")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(71)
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

    @Test
    @AllureId("21312")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(8)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("auth"), @Tag("positive"), @Tag("platform"), @Tag("cdp"),
            @Tag("ldap"), @Tag("keycloak")})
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

    @Test
    @AllureId("21308")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(9)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("auth"), @Tag("positive"), @Tag("platform"), @Tag("cdp"),
            @Tag("ldap"), @Tag("keycloak")})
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
    @UserParameter(10)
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
    @UserParameter(11)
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
    @UserParameter(12)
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
//                .clickTheCancelButton()
//                .checkLoadMainPage()
//                .checkLoadingOfBlockNamedTwo()
//                .clickOnThePencilButtonInTheQuickLinksBlock()
                .clickTheDeleteElementButton()
                .clickTheYesDeleteButton()
                .clickTheSaveButton()
                .clickTheCloseButton()
                .checkTheDisplayOfRecordsInABlock();
    }

    @Test
    @AllureId("21198")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(13)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("main"), @Tag("negative"), @Tag("platform"), @Tag("cdp"),
            @Tag("cdpmain")})
    @DisplayName("Проверить работу поиска на странице \"Задачи\" по латинским буквам")
    @Description("Проверить, что при вводе латинских букв в поиске - ничего не находит")
    void checkTheSearchOnTheTasksPageUsingLatinLetters() {
        String value = getRandomLatinsCharacters(5);
        loginPage
                .checkLoadMainPage();
        sidebarPage
                .clickSidebarMenu(SERVICES_AND_FUNCTION)
                .goToSubMenu(SERVICES_AND_FUNCTION, TASK);
        cdpMainPage
                .enterLatinLettersInTheFindTaskField(value)
                .checkThatTheTableIsEmpty();
    }
}
