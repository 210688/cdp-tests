package pages.cdp2;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import io.qameta.allure.Step;
import utils.ValuesOfCreatedProcessFields;
import utils.testBase.Cdp2TestBaseForPages;

import java.util.Set;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static data.enums.MainPageCdp2.*;
import static java.time.Duration.ofSeconds;
import static pages.cdp2.NavigatorPage.*;

public class FormActionsPage {
    public ValuesOfCreatedProcessFields valuesOfProcess = new ValuesOfCreatedProcessFields();
    private static final SelenideElement
            registersBlock = $(".ag-center-cols-clipper"),
            favouriteRegistersBlockOfActionsPage = $((".ag-center-cols-clipper"),1),
            allActionsButton = $(byText("Все возможности")),
            sidebarButtonGovermentServiceAndFunctions = $(byText("Госуслуги и функции")),
            sidebarButtonToActions = $(byText("Возможности")),
            titleOfActionsPage = $("h3.bs-text-ex__h3"),
            fav = $("div.checked"),
            notFav = $("div.cell-check:not(.checked)"),
            favouriteActionsFormFavoriteActionsPage = favouriteRegistersBlockOfActionsPage.$("div.checked"),
            filterFieldInput = $("input.formly-input-text__control"),
            favoritesButton = $(byText("Избранное")),
            anyActionInRegister = $("div.hyperlinkCell"),
            paginationButtons = $("bsc-ui-pager.grid-pager"),
            titleOfPublicateNewsActionCard = $("h4.bs-text-ex__h4"),
            navigationChainInActionCard = $(byText("Карточка возможности")),
            publicateNewsAction = $("div[title=' Опубликовать новость']"),
            changeNewsAction = $("div[title=' Изменить новость']"),
            createdAction = $("div[title=' Процесс для автотестов']"),
            filterButton = $("button.btn-type-text"),
            resetButton = $(byText("Сбросить")),
            titleOfCreatedAction = $("h4.bs-text-ex__h4"),
            filledActionCard = $("div.card-page-view__card"),
            openMainPageApp = $("button[title='Открыть приложение']"),
            confirmFiltrationButton = $("button.btn-type-main");
    private static final ElementsCollection
            stackOfFav = $$("div.checked");

    @Step("Открыть страницу \"Возможности\"")
    public FormActionsPage openFormActionsPage() {
        sidebarButtonGovermentServiceAndFunctions.click();
        sidebarButtonToActions.click();
        titleOfActionsPage.shouldHave(text(ACTIONS.toString()), ofSeconds(15));
        return this;
    }
    @Step("Проверка наличия элементов на странице \"Возможности\"")
    public FormActionsPage checkExistElements() {
        titleOfActionsPage.shouldHave(text(ACTIONS.toString()), ofSeconds(5));
        filterButton.shouldBe(visible).click();
        filterFieldInput.shouldBe(visible);
        favoritesButton.shouldBe(visible);
        anyActionInRegister.shouldBe(visible);
        paginationButtons.shouldBe(visible);
        return this;
    }
    @Step("Проверка перехода по гиперссылке возможности 'Опубликовать новость'")
    public FormActionsPage checkTheRedirectOfActionHyperlink() {
        publicateNewsAction.shouldBe(visible).click();
        navigationChainInActionCard.shouldBe(visible, ofSeconds(5));
        titleOfPublicateNewsActionCard.shouldHave(text(String.valueOf(PUBLICATE_NEWS)));
        return this;
    }
    @Step("Проверка фильтрации по полю 'Наименование возможности'")
    public FormActionsPage checkFiltrationByActionNameField() {
        openFormActionsPage();
        titleOfActionsPage.shouldHave(text(ACTIONS.toString()), ofSeconds(5));
        filterButton.shouldBe(visible).click();
        filterFieldInput.shouldBe(visible).setValue(String.valueOf(FILTER_VALUE));
        confirmFiltrationButton.click();
        changeNewsAction.shouldBe(visible,ofSeconds(5));
        resetButton.click();
        publicateNewsAction.shouldBe(visible,ofSeconds(5));
        return this;
    }
    @Step("Проверка добавления возможности в 'Избранное'")
    public FormActionsPage checkAddingActionInFavourites() {
        int currentFavActionsCount = countFavouriteFormActionsPage();
        notFav.click();
        favoritesButton.click();
        int expectedFavActionsOnFavoriteActionsPageCount = countFavouriteFormFavoriteActionsPage();
        assert (expectedFavActionsOnFavoriteActionsPageCount - currentFavActionsCount) == 1 :
                "Количество избранных возможностей до добавления возможности ("+ currentFavActionsCount +
                        ") не совпадает с количеством после добавления ("+ expectedFavActionsOnFavoriteActionsPageCount + ")";
        return this;
    }


    @Step("Получаем количество избранных возможностей пользователя на форме \"Возможности\"")
    public int countFavouriteFormActionsPage() {
        openFormActionsPage();
        registersBlock.shouldBe(visible);
        fav.shouldBe(visible);
        stackOfFav.shouldHave(sizeGreaterThan(3));
        int countFavActions = countFavouriteInBlock(registersBlock, "div.checked");
        return countFavActions;
    }
    @Step("Получаем количество избранных возможностей пользователя на форме \"Избранное\"")
    public int countFavouriteFormFavoriteActionsPage() {
        allActionsButton.shouldBe(visible, ofSeconds(5));
        favouriteActionsFormFavoriteActionsPage.shouldBe(visible, ofSeconds(5));
        int countFavActions = countFavouriteInBlock(favouriteRegistersBlockOfActionsPage, "div.checked");
        return countFavActions;
    }

    public int countFavouriteInBlock(SelenideElement block, String favourite) {
        return block.$$(favourite).size();
    }
    @Step("Открыть созданную возможность в реестре 'Возможности'")
    public FormActionsPage openCreatedActionInActionsPage() {
        clickOpenAppButton();
        openFormActionsPage();
        titleOfActionsPage.shouldHave(text(ACTIONS.toString()), ofSeconds(5));
        filterButton.shouldBe(visible).click();
        filterFieldInput.shouldBe(visible).setValue(valuesOfProcess.getNameOfProcess());
        confirmFiltrationButton.click();
        createdAction.shouldBe(visible,ofSeconds(5)).click();
        return this;
    }
    @Step("Проверить название заголовка карточки созданной возможности 'Процесс для автотестов'")
    public FormActionsPage shouldVisibleTitleOfCreatedAction() {
        titleOfCreatedAction.shouldHave(text("Процесс для автотестов"));
        return this;
    }
    @Step("Нажать на кнопку 'Открыть приложение' для перехода на главную страницу")
    public FormActionsPage clickOpenAppButton() {
        String navigatorWindow = WebDriverRunner.getWebDriver().getWindowHandle();
        openMainPageApp.click();
        Set<String> allWindows = WebDriverRunner.getWebDriver().getWindowHandles();
        for (String windowHandle : allWindows) {
            if (!windowHandle.equals(navigatorWindow)) {
                WebDriverRunner.getWebDriver().switchTo().window(windowHandle);
                break;
            }
        }
        return this;
    }
    @Step("Проверить наличие, заполненных при создании карточки процесса, значений во всех полях")
    public FormActionsPage checkOfCreatedActionFields() {
        filledActionCard.shouldHave(text(valuesOfProcess.getResponsibleOrganization()));
        filledActionCard.shouldHave(text(valuesOfProcess.getOperatingOrganizationRoleOwner()));
        filledActionCard.shouldHave(text(valuesOfProcess.getBPResponsibleRoleOwner()));
        filledActionCard.shouldHave(text(valuesOfProcess.getDITSystemOperatorRoleOwner()));
        filledActionCard.shouldHave(text(valueOfDescriptionOfProcess));
        filledActionCard.shouldHave(text(valueOfDescriptionOfResult));
        filledActionCard.shouldHave(text(valueOfListOfRegulatoryLegalActs));
        filledActionCard.shouldHave(text(valuesOfProcess.getProcessExecutionTime()));
        filledActionCard.shouldHave(text(valuesOfProcess.getNameOfTask1()));
        filledActionCard.shouldHave(text(valuesOfProcess.getNameOfTask2()));
        return this;
    }

}