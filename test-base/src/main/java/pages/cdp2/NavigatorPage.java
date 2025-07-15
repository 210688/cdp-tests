package pages.cdp2;

import api.steps.cdp2.NavigatorCdp2Steps;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static config.ConfigHelper.getWebUrlNavigatorCdp2;
import static java.time.Duration.ofSeconds;
import static org.apache.http.HttpStatus.SC_OK;


public class NavigatorPage {
    public FormAddingGuPage formAddingGuPage = new FormAddingGuPage();
    public NavigatorCdp2Steps navigatorCdp2Steps = new NavigatorCdp2Steps();

    private static final SelenideElement
            enterToNavigatorSearch = $(".home__main__item__icon.home__icon__navigator"),
            searchField = $("input[placeholder='Найти объекты']"),
            resultSearchDict = $(".navigator__search_results__item__name"),
            nameOfCreatedGuInDict = $("div[title='Госуслуга для автотестов']"),
            nameOfCreatedGfInDict = $("div[title='Госфункция для автотестов']"),
            buttonDeleteElement = $("button[title='Удалить элемент']"),
            buttonConfirmDeleteElement = $(".btn-red"),
            buttonSaveChangeOfDict = $(".trvi-save"),
            buttonRefreshOfDict = $(".trvi-refresh"),
            welcomeMessage = $("h1.home__title");



    @Step("Открыть страницу навигатора на портале ЕЦП 2.0")
    public NavigatorPage openNavigatorPageCdp2() {
        open(getWebUrlNavigatorCdp2());
        return this;
    }
    @Step("Проверить приветственное сообщение после успешного входа в навигатор авторизованным пользователем")
    public NavigatorPage checkVisibleMessageOnNavigatorHomePage() {
        welcomeMessage.shouldHave(text("Добро пожаловать"),ofSeconds(15));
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
        searchField.setValue("DICT_GU");
        return this;
    }
    @Step("Ввести в поле поиска \"Найти объекты\" значение \"DICT_GF\"")
    public NavigatorPage searchOfDictGfInTree() {
        searchField.setValue("DICT_GF");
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
        if (navigatorCdp2Steps.checkCreatedGuInDictionary(SC_OK)){
            nameOfCreatedGuInDict.should(Condition.exist);
            deleteCreatedGu();
        }
        return null;
    }    @Step("Проверка справочника \"DICT_GF\" на наличие созданных госфункций 'Госфункция для автотестов' и их удаление")
    public NavigatorPage checkAndDeleteDictGfInForCreatedGf() {
        if (navigatorCdp2Steps.checkCreatedGfInDictionary(SC_OK)){
            nameOfCreatedGfInDict.should(Condition.exist);
            deleteCreatedGf();
        }
        return null;
    }
    @Step("Удаление созданной госуслуги 'Госуслуга для автотестов' из справочника \"DICT_GU\"")
    public NavigatorPage deleteCreatedGu() {
        while (navigatorCdp2Steps.checkCreatedGuInDictionary(SC_OK)){ //nameOfCreatedGuInDict.exists()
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


}
