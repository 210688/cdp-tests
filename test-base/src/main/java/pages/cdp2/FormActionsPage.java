package pages.cdp2;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import utils.ValuesOfCreatedProcessFields;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static data.enums.MainPageCdp2.*;
import static java.time.Duration.ofSeconds;
import static pages.cdp2.NavigatorPage.valueOfDescriptionOfProcess;
import static pages.cdp2.NavigatorPage.valueOfDescriptionOfResult;
import static utils.TimeoutProviderForDifferentEnvironments.uiTimeout;

public class FormActionsPage {
    private String createdNewsTitle;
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
            titleOfPublicateNewsActionCard = $("h1.bs-text-ex__h1"),
            navigationChainInActionCard = $(byText("Опубликовать новость")),
            publicateNewsAction = $("div[title=' Публикация новости']"),
            changeNewsAction = $("div[title=' Изменение новости']"),
            createdAction = $("div[title=' Задача для автотестов №1']"),
            editAppButton = $("button[title='Редактировать приложение']"),
            filterButton = $("button.btn-type-custom"),
            resetButton = $(byText("Сбросить")),
            titleOfCreatedAction = $("h4.bs-text-ex__h4"),
            titleOfRunningActionRegister = $("h4.bs-text-ex__h4"),
            titleOfTasksSection = $("h3.bs-text-ex__h3"),
            filledActionCard = $("div.card-page-view__card"),
            launchButton = $(byText("Запустить")),
            launchHistoryButton = $(byText("История запуска")),
            registryOfRunningActionsButton = $(byText("Перейти к реестру запущенных возможностей")),
            runningActionRegisterTable = $("div.ag-center-cols-clipper"),
            confirmFiltrationButton = $("button.btn-type-main"),
            newsTitleInput = $("input[placeholder='Введите заголовок новости']"),
            newsShortDescriptionInput = $("textarea[placeholder='Введите краткое описание новости']"),
            newsTextInput = $("textarea[placeholder='Введите текст новости']"),
            newsFileInput = $("input[type='file']"),
            signFileButton = $(byText("Подписать")),
            newsColorSelector = $("a.selector-parameters-item__value.selector-parameters-combo__value"),
            delayedNewsColor = $("path[fill='#BA1A1A']"),
            publishNewsSubmitButton = $("div.card-page-view__card button.btn-type-main");
    private static final ElementsCollection
            favouriteRegistersBlockOfActionsPage = $$(".ag-center-cols-clipper"),
            stackOfFav = $$("div.checked"),
            newsDateTimeInputs = $$("input[placeholder='Введите значение']");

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

    public String getCreatedNewsTitle() {
        return createdNewsTitle;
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

    @Step("Найти созданную возможность в реестре 'Возможности'")
    public FormActionsPage findCreatedActionInActionsPage() {
        openFormActionsPage();
        titleOfActionsPage.shouldHave(text(ACTIONS.toString()), ofSeconds(5));
        filterButton.shouldBe(visible).click();
        filterFieldInput.shouldBe(visible).setValue(valuesOfProcess.getNameOfTask1());
        confirmFiltrationButton.click();
        createdAction.shouldBe(visible, ofSeconds(5));
        return this;
    }

    @Step("Заполнить и отправить форму отложенной новости")
    public FormActionsPage createDelayedNewsItem() {
        prepareDelayedNewsTitle();
        fillNewsTitle(createdNewsTitle);
        fillNewsShortDescription("автотесты");
        fillNewsText("автотесты");
        uploadNewsFile("filesForTests/cdp2/news/autotest-news.png");
        waitUntilFileIsSigned();
        selectDelayedNewsColor();
        fillNewsPublicationPeriod(
                LocalDateTime.now().minusMinutes(2),
                LocalDateTime.now().plusMonths(1)
        );
        submitPublishNewsForm();
        waitUntilNewsFormClosed();
        return this;
    }
    @Step("Подготовить заголовок отложенной новости")
    public FormActionsPage prepareDelayedNewsTitle() {
        createdNewsTitle = "Новость для автотестов " + System.currentTimeMillis();
        return this;
    }
    @Step("Заполнить заголовок новости: {title}")
    public FormActionsPage fillNewsTitle(String title) {
        newsTitleInput.shouldBe(visible, uiTimeout()).setValue(title);
        return this;
    }
    @Step("Заполнить краткое описание новости: {shortDescription}")
    public FormActionsPage fillNewsShortDescription(String shortDescription) {
        newsShortDescriptionInput.setValue(shortDescription);
        return this;
    }
    @Step("Заполнить текст новости: {text}")
    public FormActionsPage fillNewsText(String text) {
        newsTextInput.setValue(text);
        return this;
    }
    @Step("Загрузить файл новости: {classpathResource}")
    public FormActionsPage uploadNewsFile(String classpathResource) {
        newsFileInput.uploadFromClasspath(classpathResource);
        return this;
    }
    @Step("Дождаться кнопки подписания файла")
    public FormActionsPage waitUntilFileIsSigned() {
        signFileButton.shouldBe(visible, uiTimeout());
        return this;
    }
    @Step("Выбрать цвет отложенной новости")
    public FormActionsPage selectDelayedNewsColor() {
        newsColorSelector.shouldBe(visible).click();
        delayedNewsColor.shouldBe(visible, ofSeconds(5)).click();
        return this;
    }
    @Step("Заполнить период публикации новости")
    public FormActionsPage fillNewsPublicationPeriod(LocalDateTime start, LocalDateTime end) {
        DateTimeFormatter dateTimeFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        newsDateTimeInputs.shouldHave(sizeGreaterThan(1));
        fillDateTime(newsDateTimeInputs.get(0), start.format(dateTimeFormat));
        fillDateTime(newsDateTimeInputs.get(1), end.format(dateTimeFormat));
        return this;
    }
    @Step("Заполнить дату и время: {dateTime}")
    public FormActionsPage fillDateTime(SelenideElement dateTimeInput, String dateTime) {
        dateTimeInput.shouldBe(visible, uiTimeout()).click();
        dateTimeInput.setValue(dateTime);
        return this;
    }
    @Step("Отправить форму публикации новости")
    public FormActionsPage submitPublishNewsForm() {
        publishNewsSubmitButton.shouldBe(visible, enabled).scrollIntoView(true).click();
        return this;
    }
    @Step("Дождаться закрытия формы новости")
    public FormActionsPage waitUntilNewsFormClosed() {
        newsTitleInput.should(disappear, uiTimeout());
        return this;
    }

    @Step("Проверить название заголовка карточки созданной возможности 'Задача для автотестов №1'")
    public FormActionsPage shouldVisibleTitleOfCreatedAction() {
        titleOfCreatedAction.shouldHave(text(valuesOfProcess.getNameOfTask1()));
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
        filledActionCard.shouldHave(text(valuesOfProcess.getEmployeeOfExecutiveAuthorityOwner()));
        filledActionCard.shouldHave(text(valueOfDescriptionOfProcess));
        filledActionCard.shouldHave(text(valueOfDescriptionOfResult));
        filledActionCard.shouldHave(text(valuesOfProcess.getProcessExecutionTime()));
        filledActionCard.shouldHave(text(valuesOfProcess.getNameOfTask1()));
        filledActionCard.shouldHave(text(valuesOfProcess.getNameOfTask2()));
        return this;
    }

}