package pages.cdp2;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import utils.ValuesOfCreatedProcessFields;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static data.enums.MainPageCdp2.*;
import static java.time.Duration.ofSeconds;
import static pages.cdp2.NavigatorPage.*;

public class FormActionsPage {
    public ValuesOfCreatedProcessFields valuesOfProcess = new ValuesOfCreatedProcessFields();
    private static final SelenideElement
            registersBlock = $(".ag-center-cols-clipper"),
            allActionsButton = $(byText("Все возможности")),
            sidebarButtonGovermentServiceAndFunctions = $(byText("Госуслуги и функции")),
            sidebarButtonToActions = $(byText("Возможности")),
            titleOfActionsPage = $("h1.bs-text-ex__h1"),
            fav = $("div.checked"),
            notFav = $("div.cell-check:not(.checked)"),
            filterFieldInput = $("input.formly-input-text__control"),
            favoritesButton = $(byText("Избранное")),
            anyActionInRegister = $("div.hyperlinkCell"),
            paginationButtons = $("bsc-ui-pager.grid-pager"),
            titleOfPublicateNewsActionCard = $("h4.bs-text-ex__h4"),
            navigationChainInActionCard = $(byText("Карточка возможности")),
            publicateNewsAction = $("div[title=' Опубликовать новость']"),
            changeNewsAction = $("div[title=' Изменить новость']"),
            createdAction = $("div[title=' Процесс для автотестов']"),
            editAppButton = $("button[title='Редактировать приложение']"),
            filterButton = $("button.btn-type-text"),
            resetButton = $(byText("Сбросить")),
            titleOfCreatedAction = $("h4.bs-text-ex__h4"),
            titleOfRunningActionRegister = $("h4.bs-text-ex__h4"),
            titleOfTasksSection = $("h3.bs-text-ex__h3"),
            filledActionCard = $("div.card-page-view__card"),
            launchButton = $(byText("Запустить")),
            launchHistoryButton = $(byText("История запуска")),
            registryOfRunningActionsButton = $(byText("Перейти к реестру запущенных возможностей")),
            runningActionRegisterTable = $("div.ag-center-cols-clipper"),
            confirmFiltrationButton = $("button.btn-type-main");
    private static final ElementsCollection
            favouriteRegistersBlockOfActionsPage = $$(".ag-center-cols-clipper"),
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
        checkExistFilterElementsOnActionPage();
        checkExistFavoritesElementsOnActionPage();
        checkingCompletenessOfTheActionRegisterOnActionPage();
        checkExistPaginationElementsOnActionPage();
        return this;
    }

    @Step("Проверка наличия элементов фильтрации на странице \"Возможности\"")
    public FormActionsPage checkExistFilterElementsOnActionPage() {
        filterButton.shouldBe(visible).click();
        filterFieldInput.shouldBe(visible);
        return this;
    }

    @Step("Проверка наличия элементов избранного на странице \"Возможности\"")
    public FormActionsPage checkExistFavoritesElementsOnActionPage() {
        favoritesButton.shouldBe(visible);
        return this;
    }

    @Step("Проверка наполнения реестра возможностей на странице \"Возможности\"")
    public FormActionsPage checkingCompletenessOfTheActionRegisterOnActionPage() {
        anyActionInRegister.shouldBe(visible);
        return this;
    }

    @Step("Проверка наличия элементов пагинации на странице \"Возможности\"")
    public FormActionsPage checkExistPaginationElementsOnActionPage() {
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
        titleOfActionsPage.shouldHave(text(ACTIONS.toString()), ofSeconds(5));
        filterButton.shouldBe(visible).click();
        filterFieldInput.shouldBe(visible).setValue(String.valueOf(FILTER_VALUE));
        confirmFiltrationButton.click();
        changeNewsAction.shouldBe(visible, ofSeconds(5));
        resetButton.click();
        publicateNewsAction.shouldBe(visible, ofSeconds(5));
        return this;
    }

    @Step("Проверка добавления возможности в 'Избранное'")
    public FormActionsPage checkAddingActionInFavourites() {
        int currentFavActionsCount = countFavouriteFormActionsPage();
        notFav.click();
        favoritesButton.click();
        int expectedFavActionsOnFavoriteActionsPageCount = countFavouriteFormFavoriteActionsPage();
        assert (expectedFavActionsOnFavoriteActionsPageCount - currentFavActionsCount) == 1 :
                "Количество избранных возможностей до добавления возможности (" + currentFavActionsCount +
                        ") не совпадает с количеством после добавления (" + expectedFavActionsOnFavoriteActionsPageCount + ")";
        return this;
    }


    @Step("Получаем количество избранных возможностей пользователя на форме \"Возможности\"")
    public int countFavouriteFormActionsPage() {
        openFormActionsPage();
        registersBlock.shouldBe(visible);
        fav.shouldBe(visible);
        stackOfFav.shouldHave(sizeGreaterThan(2));
        int countFavActions = countFavouriteInBlock(registersBlock, "div.checked");
        return countFavActions;
    }

    @Step("Получаем количество избранных возможностей пользователя на форме \"Избранное\"")
    public int countFavouriteFormFavoriteActionsPage() {
        allActionsButton.shouldBe(visible, ofSeconds(5));
        favouriteRegistersBlockOfActionsPage.get(1).shouldBe(visible, ofSeconds(5));
        int countFavActions = countFavouriteInChosenBlock(favouriteRegistersBlockOfActionsPage, "div.checked");
        return countFavActions;
    }

    public int countFavouriteInBlock(SelenideElement block, String favourite) {
        return block.$$(favourite).size();
    }

    public int countFavouriteInChosenBlock(ElementsCollection block, String favourite) {
        return block.get(1).$$(favourite).size();
    }

    @Step("Открыть созданную возможность в реестре 'Возможности'")
    public FormActionsPage openCreatedActionInActionsPage() {
        openFormActionsPage();
        titleOfActionsPage.shouldHave(text(ACTIONS.toString()), ofSeconds(5));
        filterButton.shouldBe(visible).click();
        filterFieldInput.shouldBe(visible).setValue(valuesOfProcess.getNameOfProcess());
        confirmFiltrationButton.click();
        createdAction.shouldBe(visible, ofSeconds(5)).click();
        return this;
    }

    @Step("Проверить название заголовка карточки созданной возможности 'Процесс для автотестов'")
    public FormActionsPage shouldVisibleTitleOfCreatedAction() {
        titleOfCreatedAction.shouldHave(text(valuesOfProcess.getNameOfProcess()));
        return this;
    }

    @Step("Проверить название заголовка раздела 'Задачи' после редиректа")
    public FormActionsPage shouldVisibleTitleOfTasksSection() {
        titleOfTasksSection.shouldHave(text(TASKS.toString()));
        return this;
    }

    @Step("Проверить название заголовка раздела 'Реестр запущенных возможностей' после редиректа")
    public FormActionsPage shouldVisibleTitleOfRunningActionRegister() {
        titleOfRunningActionRegister.shouldHave(text(REGISTER_OF_RUNNING_ACTIONS.toString()));
        return this;
    }

    @Step("Нажать на кнопку 'Запустить' для запуска возможности")
    public FormActionsPage clickLaunchButton() {
        launchButton.click();
        shouldVisibleTitleOfTasksSection();
        return this;
    }

    @Step("Нажать на кнопку 'История запуска' в карточке возможности")
    public FormActionsPage clickLaunchHistoryButton() {
        launchHistoryButton.click();
        registryOfRunningActionsButton.shouldBe(visible);
        return this;
    }

    @Step("Нажать на кнопку 'Перейти к реестру запущенных возможностей' в карточке возможности")
    public FormActionsPage clickRegistryOfRunningActionsButton() {
        registryOfRunningActionsButton.click();
        shouldVisibleTitleOfRunningActionRegister();
        return this;
    }

    @Step("Проверка наличия в таблице записи о запущенной возможности")
    public FormActionsPage checkTableHasRecordOfRunningAction() {
        runningActionRegisterTable.shouldHave(text(valuesOfProcess.getNameOfProcess()));
        return this;
    }

    @Step("Нажать на кнопку 'Редактировать приложение' для перехода в навигатор")
    public FormActionsPage clickEditAppButton() {
        editAppButton.click();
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