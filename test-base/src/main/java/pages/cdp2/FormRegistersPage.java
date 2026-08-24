package pages.cdp2;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static data.enums.MainPageCdp2.REGISTERS;
import static java.time.Duration.ofSeconds;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;
import static utils.TimeoutProviderForDifferentEnvironments.uiTimeout;

public class FormRegistersPage {
    private static final SelenideElement
            registersBlock = $(".ag-center-cols-clipper"),
            sidebarButtonInformationAndAnalytics = $(byText("Информация и аналитика")),
            sidebarButtonToRegister = $(byText("Реестры")),
            titleOfRegisterPage = $("h1.bs-text-ex__h1"),
            clickOnTheFilterButton = $(byText("filter_list")),
            checkThatTheRegisterOfPublicServicesRegistryHasOpened = $(byText("Реестр государственных услуг")),
            clickOnTheRegistryRegisterOfPublicServices = $(byText("Реестр государственных услуг")),
            enterTheNamePreparationInTheEnterTheNameField = $("input[placeholder='Введите наименование']"),
            checkTheDisplayOfTheNameGovernmentOfMoscow = $(byText("Правительство Москвы")),
            allRegistriesInTheStateFunctionRegistryAreDisplayed = $(".ag-layout-normal.ag-row-animation"),
            clickTheApplyButton = $(byText("Применить")),
            clickTheResetButton = $(byText("Сбросить")),
            enterTheNameCommitteeInTheEnterResponsiblePersonField = $("input[placeholder='Введите ответственного']"),
            allRegistriesInTheRegistryCommitteeForArchitectureAndUrbanDevelopmentOfTheCityOfMoscowAreDisplayed = $(".ag-layout-normal.ag-row-animation"),
            committeeForArchitectureAndUrbanDevelopmentOfTheCityOfMoscow = $(byText("Комитет по архитектуре и градостроительству города Москвы")),
            checkThatThePopUpWithFilterHasOpened = $(".bs-text-ex__h3.bs-text-ex__h3.ng-star-inserted"),
            checkThatTheFilterPopUpHasOpenedInTheGovernmentFunctionsRegistry = $(byText("Фильтр")),
            checkThatTheFilterPopupIsClosed = $(byText("Фильтр")),
            makeSureTheColumnVisibilityPopupOpens = $(byText("Видимость столбцов")),
            clickOnTheSelectAllCheckbox = $(".check_container.ng-valid"),
            clickOnTheSelectNumberCheckbox = $("div[title='№']"),
            clickTheDoneButton = $(byText("Готово")),
            enterTheNameCommitteeInTheSearchTheRegistryField = $("input[placeholder='Поиск по реестру']"),
            checkThatTheRegisterOfStateFunctionsRegistryHasOpened = $(byText("Реестр государственных функций")),
            clickOnTheRegisterRegisterOfStateFunctions = $(byText("Реестр государственных функций")),
            checkTheOpeningOfTheRegisterRegisterOfStateFunctions = $(byText("Реестр государственных функций")),
            checkTheNameColumnNumber = $("span[title='№']"),
            fav = $("div.checked");

    private final ElementsCollection

            checkTheDisplayOfTheFollowingInformationCodeNameResponsible = $$(".ag-header-row.ag-header-row-column"),
            closeTheFilterPopup = $$(".material-icons-outlined.ng-star-inserted"),
            checkTheDisplayOfTheColumnsInTheRegistryCodeNameResponsible = $$(".ag-header-viewport"),
            checkTheDisplayOfAllValuesInTheRegisterOfStateServicesRegistry = $$(".ag-header-row.ag-header-row-column"),
            clickOnTheColumnVisibilityButton = $$(".new-large.user-color.custom-btn"),
            clickOnTheFilterButtonInTheRegisterOfPublicServicesRegister = $$(".material-icons-outlined.ng-star-inserted");


    @Step("Открыть страницу \"Реестры\"")
    public FormRegistersPage openFormRegistersPage() {
        sidebarButtonInformationAndAnalytics.shouldBe(visible, defaultTimeout()).click();
        sidebarButtonToRegister.click();
        titleOfRegisterPage.shouldHave(text(REGISTERS.toString()), ofSeconds(15));
        return this;
    }

    @Step("Получаем количество избранных реестров пользователя на форме \"Реестры\"")
    public int countFavouriteFormRegistersPage() {
        openFormRegistersPage();
        registersBlock.shouldBe(visible);
        fav.shouldBe(visible);
        int countFavRigesters = countFavouriteInBlock(registersBlock, "div.checked");
        return countFavRigesters;
    }

    public int countFavouriteInBlock(SelenideElement block, String favourite) {
        return block.$$(favourite).size();
    }

    @Step("Нажать на кнопку 'Фильтр'")
    public FormRegistersPage clickOnTheFilterButton() {
        clickOnTheFilterButton.shouldBe(visible, uiTimeout()).click();
        return this;
    }

    @Step("Нажать на реестр 'Реестр государственных услуг'")
    public FormRegistersPage clickOnTheRegistryRegisterOfPublicServices() {
        clickOnTheRegistryRegisterOfPublicServices.shouldBe(visible, defaultTimeout()).click();
        return this;
    }

    @Step("Проверить, что открылся реестр 'Реестр государственных услуг'")
    public FormRegistersPage checkThatTheRegisterOfPublicServicesRegistryHasOpened() {
        checkThatTheRegisterOfPublicServicesRegistryHasOpened.shouldHave(text("Реестр государственных услуг"));
        return this;
    }

    @Step("Проверить отображение следующей информации: 'Код', 'Наименование', 'Ответственный'")
    public FormRegistersPage checkTheDisplayOfTheFollowingInformationCodeNameResponsible() {
        checkTheDisplayOfTheFollowingInformationCodeNameResponsible.get(1).shouldHave(visible);
        return this;
    }

    @Step("Нажать на кнопку 'Фильтр' в реестре 'Реестр государственных услуг'")
    public FormRegistersPage clickOnTheFilterButtonInTheRegisterOfPublicServicesRegister() {
        clickOnTheFilterButtonInTheRegisterOfPublicServicesRegister.get(2).click();
        return this;
    }

    @Step("Проверить, что открылся попап с 'Фильтром'")
    public FormRegistersPage checkThatThePopUpWithFilterHasOpened() {
        checkThatThePopUpWithFilterHasOpened.shouldHave(text("Фильтр"));
        return this;
    }

    @Step("Ввести в поле 'Введите наименование' наименование 'Подготовка'")
    public FormRegistersPage enterTheNamePreparationInTheEnterTheNameField() {
        enterTheNamePreparationInTheEnterTheNameField.setValue("Подготовка");
        return this;
    }

    @Step("Нажать кнопку 'Применить'")
    public FormRegistersPage clickTheApplyButton() {
        clickTheApplyButton.click();
        return this;
    }

    @Step("Проверить отображение наименования 'Комитет по архитектуре и градостроительству города Москвы'")
    public FormRegistersPage committeeForArchitectureAndUrbanDevelopmentOfTheCityOfMoscow() {
        committeeForArchitectureAndUrbanDevelopmentOfTheCityOfMoscow.shouldHave(text("Комитет по архитектуре и градостроительству города Москвы"));
        return this;
    }

    @Step("Нажать кнопку 'Сбросить'")
    public FormRegistersPage clickTheResetButton() {
        clickTheResetButton.click();
        return this;
    }

    @Step("Отображаются все реестры в реестре 'Комитет по архитектуре и градостроительству города Москвы'")
    public FormRegistersPage allRegistriesInTheRegistryCommitteeForArchitectureAndUrbanDevelopmentOfTheCityOfMoscowAreDisplayed() {
        allRegistriesInTheRegistryCommitteeForArchitectureAndUrbanDevelopmentOfTheCityOfMoscowAreDisplayed.shouldHave(text("Комитет по архитектуре и градостроительству города Москвы"));
        return this;
    }

    @Step("Ввести в поле 'Введите ответственного' наименование 'Комитет'")
    public FormRegistersPage enterTheNameCommitteeInTheEnterResponsiblePersonField() {
        enterTheNameCommitteeInTheEnterResponsiblePersonField.setValue("Комитет");
        return this;
    }

    @Step("Закрыть попап 'Фильтр'")
    public FormRegistersPage closeTheFilterPopup() {
        closeTheFilterPopup.get(4).click();
        return this;
    }

    @Step("Проверить, что попап 'Фильтр' закрыт")
    public FormRegistersPage checkThatTheFilterPopupIsClosed() {
        checkThatTheFilterPopupIsClosed.shouldNotHave(text("Фильтр"));
        return this;
    }

    @Step("Нажать на кнопку 'Видимость столбцов'")
    public FormRegistersPage clickOnTheColumnVisibilityButton() {
        clickOnTheColumnVisibilityButton.get(1).click();
        return this;
    }

    @Step("Проверить, что открылся попап 'Видимость столбцов'")
    public FormRegistersPage makeSureTheColumnVisibilityPopupOpens() {
        makeSureTheColumnVisibilityPopupOpens.shouldHave(text("Видимость столбцов"));
        return this;
    }

    @Step("Нажать на чек-бокс 'Выбрать всё'")
    public FormRegistersPage clickOnTheSelectAllCheckbox() {
        clickOnTheSelectAllCheckbox.click();
        return this;
    }

    @Step("Нажать на чек-бокс '№'")
    public FormRegistersPage clickOnTheSelectNumberCheckbox() {
        clickOnTheSelectNumberCheckbox.click();
        return this;
    }

    @Step("Нажать на кнопку 'Готово'")
    public FormRegistersPage clickTheDoneButton() {
        clickTheDoneButton.click();
        return this;
    }

    @Step("Проверить колонку с наименованием '№'")
    public FormRegistersPage checkTheNameColumnNumber() {
        checkTheNameColumnNumber.shouldHave(text("№"));
        return this;
    }

    @Step("Проверить отображение всех занчений в реестре 'Реестр государственных услуг'")
    public FormRegistersPage checkTheDisplayOfAllValuesInTheRegisterOfStateServicesRegistry() {
        checkTheDisplayOfAllValuesInTheRegisterOfStateServicesRegistry.get(1).shouldHave(visible);
        return this;
    }

    @Step("Ввести в поле 'Поиск по реестру' наименование 'Комитет'")
    public FormRegistersPage enterTheNameCommitteeInTheSearchTheRegistryField() {
        enterTheNameCommitteeInTheSearchTheRegistryField.setValue("Комитет");
        return this;
    }

    @Step("Проверить, что открылся реестр 'Реестр государственных функций'")
    public FormRegistersPage checkThatTheRegisterOfStateFunctionsRegistryHasOpened() {
        checkThatTheRegisterOfStateFunctionsRegistryHasOpened.shouldHave(text("Реестр государственных функций"));
        return this;
    }

    @Step("Нажать на реестр 'Реестр государственных функций'")
    public FormRegistersPage clickOnTheRegisterRegisterOfStateFunctions() {
        clickOnTheRegisterRegisterOfStateFunctions.click();
        return this;
    }

    @Step("Проверить открытие реестра 'Реестр государственных функций'")
    public FormRegistersPage checkTheOpeningOfTheRegisterRegisterOfStateFunctions() {
        checkTheOpeningOfTheRegisterRegisterOfStateFunctions.shouldHave(text("Реестр государственных функций"));
        return this;
    }

    @Step("Проверить отображение в реестре колонок: 'Код', 'Наименование', 'Ответственный'")
    public FormRegistersPage checkTheDisplayOfTheColumnsInTheRegistryCodeNameResponsible() {
        checkTheDisplayOfTheColumnsInTheRegistryCodeNameResponsible.get(0).shouldBe(visible);
        return this;
    }

    @Step("Проверить, что открылся попап с 'Фильтром' в реестре 'Госфункций'")
    public FormRegistersPage checkThatTheFilterPopUpHasOpenedInTheGovernmentFunctionsRegistry() {
        checkThatTheFilterPopUpHasOpenedInTheGovernmentFunctionsRegistry.shouldHave(text("Фильтр"));
        return this;
    }

    @Step("Ввести в поле 'Введите наименование' наименование 'Госфункция'")
    public FormRegistersPage enterTheNameStateFunctionInTheEnterTheNameField() {
        enterTheNamePreparationInTheEnterTheNameField.setValue("Госфункция");
        return this;
    }

    @Step("Проверить отображение наименования 'Правительство Москвы'")
    public FormRegistersPage checkTheDisplayOfTheNameGovernmentOfMoscow() {
        checkTheDisplayOfTheNameGovernmentOfMoscow.shouldHave(text("Правительство Москвы"));
        return this;
    }

    @Step("Отображаются все реестры в реестре 'ГосФункция'")
    public FormRegistersPage allRegistriesInTheStateFunctionRegistryAreDisplayed() {
        allRegistriesInTheStateFunctionRegistryAreDisplayed.shouldHave(text("Госфункция 08/09/25"));
        return this;
    }

    @Step("Ввести в поле 'Введите ответственного' наименование 'Правительство'")
    public FormRegistersPage enterTheNameGovernmentInTheEnterResponsiblePersonField() {
        enterTheNameCommitteeInTheEnterResponsiblePersonField.setValue("Правительство");
        return this;
    }

    @Step("Ввести в поле 'Поиск по реестру' наименование 'Правительство'")
    public FormRegistersPage enterTheNameGovernmentInTheSearchRegistryField() {
        enterTheNameCommitteeInTheSearchTheRegistryField.setValue("Правительство");
        return this;
    }
}
