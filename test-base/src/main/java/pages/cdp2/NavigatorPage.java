package pages.cdp2;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import utils.testBase.Cdp2TestBaseForPages;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selectors.byTitle;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static config.ConfigHelper.getWebUrlNavigatorCdp2;
import static data.enums.NavigatorPageCdp2.*;
import static java.time.Duration.ofSeconds;
import static org.apache.http.HttpStatus.SC_OK;
import static pages.cdp2.ModellerPage.deployId;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;


public class NavigatorPage extends Cdp2TestBaseForPages {
    private static final SelenideElement
            enterToNavigatorSearch = $(".home__main__item__icon.home__icon__navigator"),
            searchField = $("input[placeholder='Найти объекты']"),
            resultSearchDict = $(".navigator__search_results__item__name"),
            nameOfCreatedGuInDict = $("div[title='Госуслуга для автотестов']"),
            nameOfCreatedGfInDict = $("div[title='Госфункция для автотестов']"),
            buttonDeleteElement = $("button[title='Удалить элемент']"),
            buttonConfirmDeleteElement = $(".btn-red"),
            buttonSaveChangeOfDict = $(".trvi-save"),
            sortByRealIdButton = $(("span[ref = 'eMenu']"),2),
            searchFieldByRealId = $("input[placeholder='Найти']"),
            applyFoundButtonInSearchMenu = $(byText("Применить найденные")),
            welcomeMessage = $("h1.home__title");




    @Step("Открыть страницу навигатора на портале ЕЦП 2.0")
    public NavigatorPage openNavigatorPageCdp2() {
        open(getWebUrlNavigatorCdp2());
        return this;
    }

    @Step("Проверить приветственное сообщение после успешного входа в навигатор авторизованным пользователем")
    public NavigatorPage checkVisibleMessageOnNavigatorHomePage() {
        welcomeMessage.shouldHave(text("Добро пожаловать"), ofSeconds(15));
        return this;
    }

    @Step("Открыть Менеджер объектов платформы")
    public NavigatorPage openNavigatorSearch() {
        enterToNavigatorSearch.click();
        searchField.should(exist);
        return this;
    }

    @Step("Ввести в поле поиска \"Найти объекты\" значение \"DICT_GU\"")
    public NavigatorPage searchOfDictGuInTree() {
        searchField.setValue(String.valueOf(DICTIONARY_OF_GOVERNMENT_SERVICE));
        return this;
    }

    @Step("Ввести в поле поиска \"Найти объекты\" значение \"DICT_GF\"")
    public NavigatorPage searchOfDictGfInTree() {
        searchField.setValue(String.valueOf(DICTIONARY_OF_GOVERNMENT_FUNCTION));
        return this;
    }
    @Step("Ввести в поле поиска \"Найти объекты\" значение \"EXTDICT_Definitions\"")
    public NavigatorPage searchOfExtDictDefInTree() {
        searchField.setValue(String.valueOf(EXT_DICTIONARY_DEFINITIONS));
        return this;
    }

    @Step("Открыть найденный в результатах поиска справочник \"DICT_GU\"")
    public NavigatorPage openOfDictGuInSearchResult() {
        resultSearchDict
                .shouldHave(text("Реестр ГУ"))
                .shouldBe(visible)
                .doubleClick();
        return this;
    }
    @Step("Открыть найденный в результатах поиска справочник \"EXTDICT_Definitions\"")
    public NavigatorPage openOfExtDictDefInSearchResult() {
        resultSearchDict
                .shouldHave(text("Definitions"))
                .shouldBe(visible)
                .doubleClick();
        return this;
    }

    @Step("Открыть найденный в результатах поиска справочник \"DICT_GF\"")
    public NavigatorPage openOfDictGfInSearchResult() {
        resultSearchDict
                .shouldHave(text("Реестр ГФ"))
                .shouldBe(visible)
                .doubleClick();
        return this;
    }

    @Step("Проверка справочника \"DICT_GU\" на наличие созданных госуслуг 'Госуслуга для автотестов' и их удаление")
    public NavigatorPage checkAndDeleteDictGuInForCreatedGu() {
        if (navigatorCdp2Steps.checkCreatedGuInDictionary(SC_OK)) {
            nameOfCreatedGuInDict.should(Condition.exist);
            deleteCreatedGu();
        }
        return this;
    }

    @Step("Проверка справочника \"DICT_GF\" на наличие созданных госфункций 'Госфункция для автотестов' и их удаление")
    public NavigatorPage checkAndDeleteDictGfInForCreatedGf() {
        if (navigatorCdp2Steps.checkCreatedGfInDictionary(SC_OK)) {
            nameOfCreatedGfInDict.should(Condition.exist);
            deleteCreatedGf();
        }
        return this;
    }

    @Step("Удаление созданной госуслуги 'Госуслуга для автотестов' из справочника \"DICT_GU\"")
    public NavigatorPage deleteCreatedGu() {
        while (navigatorCdp2Steps.checkCreatedGuInDictionary(SC_OK)) {
            while (nameOfCreatedGuInDict.exists()) {
                nameOfCreatedGuInDict.click();
                buttonDeleteElement.click();
                buttonConfirmDeleteElement.click();
                buttonSaveChangeOfDict.click();
            }
        }
        nameOfCreatedGuInDict.shouldNot(exist);
        return this;
    }

    @Step("Удаление созданной госфункции 'Госфункция для автотестов' из справочника \"DICT_GF\"")
    public NavigatorPage deleteCreatedGf() {
        while (navigatorCdp2Steps.checkCreatedGfInDictionary(SC_OK)) {
            while (nameOfCreatedGfInDict.exists()) {
                nameOfCreatedGfInDict.click();
                buttonDeleteElement.click();
                buttonConfirmDeleteElement.click();
                buttonSaveChangeOfDict.click();
            }
        }
        nameOfCreatedGfInDict.shouldNot(exist);
        return this;
    }
    @Step("Проверка наличия созданного деплоя по id в справочнике 'EXTDICT_Definitions'")
    public NavigatorPage checkExistCreatedDeployById() {
        String processIdLocator;
        sortByRealIdButton.click();
        searchFieldByRealId.setValue(deployId);
        applyFoundButtonInSearchMenu.click();
        //SelenideElement createdProcessInDict = $(".cellDiv").$(byTitle(deployId));
        SelenideElement createdProcessInDict = $(byText(deployId));
        createdProcessInDict.should(exist,ofSeconds(5));
        /*processIdLocator = String.format("div[title='%s']",deployId);
        SelenideElement createdProcessInDict = $(processIdLocator);//Идентификатор версии процесса: process_febr:27:d107f81f-7d63-11f0-9808-3a10b83bf867
        createdProcessInDict.should(exist,ofSeconds(5));*/
        return this;
    }




}
