package pages.cdp2;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static data.enums.MainPageCdp2.REGISTERS;
import static data.enums.NavigatorPageCdp2.REGISTRY_FOR_AUTOMATED_TESTS;
import static data.enums.RegistriesCdp2.*;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;
import static utils.TimeoutProviderForDifferentEnvironments.uiTimeout;

public class FormRegistersPage {
    private static final SelenideElement

            registersBlock = $(".ag-center-cols-clipper"),
            sidebarButtonInformationAndAnalytics = $(byText("Информация и аналитика")),
            sidebarButtonToRegister = $(byText("Реестры")),
            titleOfRegisterPage = $("h1.bs-text-ex__h1"),
            fav = $("div.checked"),
            clickOnTheFilterButton = $(byText("filter_list")),
            enterTheRegistryNameRegisterOfCalendar = $(".formly-input-text__control"),
            clickTheApplyButton = $(byText("Применить")),
            registryRegisterOfCalendarAndNetworkSchedulesIsDisplayed = $(byText("Реестр календарно-сетевых графиков")),
            clickOnTheRegistryRegisterOfCalendarAndNetworkSchedules = $(byText("Реестр календарно-сетевых графиков")),
            checkThatTheRegistryRegisterOfCalendarAndNetworkSchedulesIsOpen = $(byText("Реестр календарно-сетевых графиков")),
            clickOnTheColumnVisibilityButton = $(byText("Видимость столбцов")),
            checkThatTheColumnVisibilityPopUpHasOpened = $(byText("Видимость столбцов")),
            clickOnTheSelectAllButton = $(byText("Выбрать все")),
            clickOnTheCheckboxReady = $(byText("Готово")),
            checkTheVisibilityOfTheRegisterOfCalendarAndNetworkSchedulesColumnsNumber = $(".ag-header-cell-text[title='№']"),
            checkTheVisibilityOfTheRegisterOfCalendarAndNetworkSchedulesColumnsName = $(".ag-header-cell-text[title='Наименование ']"),
            checkTheVisibilityOfTheRegisterOfCalendarAndNetworkSchedulesColumnsKsgSerialNumber = $(".ag-header-cell-text[title='Порядковый номер КСГ']"),
            checkThatTheColumnIsNumber = $(".ag-header-cell-text[title='№']"),
            checkThatTheColumnIsName = $(".ag-header-cell-text[title='Наименование ']"),
            checkThatTheColumnIsKsgSerialNumber = $(".ag-header-cell-text[title='Порядковый номер КСГ']"),
            checkThatTheColumnIsKsgSerialOrganization = $(".ag-header-cell-text[title='Организация']"),
            checkThatTheColumnIsKsgSerialRepresentativeOfTheOrganization = $(".ag-header-cell-text[title='Представитель организации']"),
            checkThatTheColumnIsKsgSerialStatus = $(".ag-header-cell-text[title='Статус']"),
            checkThatTheColumnIsKsgSerialDateOfCreation = $(".ag-header-cell-text[title='Дата создания']"),
            checkThatTheColumnIsKsgSerialIndustry = $(".ag-header-cell-text[title='Отрасль']"),
            checkThatTheColumnIsKsgSerialPresenceOfGeometry = $(".ag-header-cell-text[title='Наличие геометрии']"),
            checkThatTheColumnIsKsgSerialIdKsg = $(".ag-header-cell-text[title='ИД КСГ']"),
            checkThatTheColumnIsKsgSerialKsgVersion = $(".ag-header-cell-text[title='Версия КСГ']"),
            checkThatTheColumnIsKsgSerialSetiD = $(".ag-header-cell-text[title='ИД набора']"),
            checkThatTheColumnIsKsgSerialNameOfTheSet = $(".ag-header-cell-text[title='Наименование набора']"),
            checkThatTheColumnIsKsgSerialSetCode = $(".ag-header-cell-text[title='Код набора']"),
            enterTheRegistryNameRegistryForAutotestsInTheRegistryNameField = $(".formly-input-text__control"),
            verifyThatTheRegistryIsDisplayedInTheRegistryForAutotestsBlock = $x("//div[@class='cellDiv cell-text-ellipsis hyperlinkCell']//span[text()='Реестр для автотестов']"),
            verifyThatTheRegistryIsDisplayedInTheRegisterOfPublicServicesBlock = $x("//div[@class='cellDiv cell-text-ellipsis hyperlinkCell']//span[text()='Реестр государственных услуг']"),
           clickOnTheFavoritesButton = $(byText("Избранное")),
            clickOnTheAllRegistriesButton = $(byText("Все реестры")),
            clickOnTheStarButtonFavorites = $("div.cell-text-ellipsis.cell-check"),
            verifyThatTheNotRegistryIsDisplayedInTheRegistryForAutotestsBlock = $x("//div[@class='cellDiv cell-text-ellipsis hyperlinkCell']//span[text()='Реестр для автотестов']"),
            verifyThatTheNotRegistryIsDisplayedInTheRegisterOfPublicServicesBlock = $x("//div[@class='cellDiv cell-text-ellipsis hyperlinkCell']//span[text()='Реестр государственных услуг']"),
            clickOnTheResetButton = $(byText("Сбросить")),
            clickOnTheRegistryRegisterOfPublicServices = $(byText("Реестр государственных услуг")),
            checkThatTheRegisterOfStateServicesRegistryHasOpened = $(byText("Реестр государственных услуг")),
            clickOnTheRegistryButtonInTheBreadcrumbsMenu = $(".bs-text-ex__link.ng-star-inserted"),
            checkIfTheRegistryPageIsDisplayed = $(byText("Реестры")),
            enterTheNameOfTheRegisterApplicationsInTheRegisterNameField = $(".formly-input-text__control"),
            verifyThatTheApplicationsRegistryIsDisplayed = $(byText("Заявления на выдачу Градостроительных планов земельных участков")),
            enterTheRegistryNameAbgdInTheRegistryNameField = $(".formly-input-text__control"),
            checkThatTheRegistryNamedAbgdIsNotDisplayed = $(".ag-center-cols-container"),
            checkThatAllRegistriesAreDisplayed = $(byText("Реестр государственных услуг")),
            clickOnTheFieldSelectTheOwnerOfTheInformation = $(byText("Выберите обладателя информации")),
            inTheSelectTheInformationOwnerFieldSelectTheNameCommitteeForArchitectureAndUrbanDevelopmentOfTheCityOfMoscow = $(".selector-parameters__search.ng-pristine"),
            clickOnTheCheckboxSelectFound = $(byText("Выбрать найденные")),
            checkWhatIsDisplayedByTheNameCommitteeForArchitectureAndUrbanPlanningOfTheCityOfMoscow = $(byText("Комитет по архитектуре и градостроительству города Москвы")),
            clickOnTheFieldSelectTheResponsibleDit = $(byText("Выберите ответственного ДИТ")),
            selectTheNameAdminInTheSelectTheResponsibleDitField = $(".selector-parameters__search.ng-pristine"),
            clickOnTheAdminCheckbox = $(byText("Захарова Полина Андреевна")),
            checkWhatIsDisplayedUnderTheNameAdmin = $(byText("Захарова Полина Андреевна"));

    private final ElementsCollection

            clickOnTheCheckboxNumber = $$("label.ng-star-inserted .text"),
            clickOnTheCheckboxName = $$("label.ng-star-inserted .text"),
            clickOnTheCheckboxKsgSerialNumber = $$("label.ng-star-inserted .text"),
            clickTheSecondTimeOnTheStarButtonFavorites = $$("div.cell-text-ellipsis.cell-check");



    @Step("Открыть страницу \"Реестры\"")
    public FormRegistersPage openFormRegistersPage() {
        sidebarButtonInformationAndAnalytics.click();
        sidebarButtonToRegister.click();
        titleOfRegisterPage.shouldHave(text(REGISTERS.toString()), defaultTimeout());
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

    @Step("Нажать на кнопку \"Фильтр\"")
    public FormRegistersPage clickOnTheFilterButton() {
        clickOnTheFilterButton.shouldBe(visible, uiTimeout()).click();
        return this;
    }

    @Step("Ввести в поле \"Наименование реестра\" название реестра \"Реестр календарно-сетевых графиков\"")
    public FormRegistersPage enterTheRegistryNameRegisterOfCalendar() {
        enterTheRegistryNameRegisterOfCalendar.setValue(String.valueOf(REGISTER_OF_CALENDAR_AND_NETWORK_SCHEDULES));
        return this;
    }

    @Step("Нажать кнопку \"Применить\"")
    public FormRegistersPage clickTheApplyButton() {
        clickTheApplyButton.click();
        return this;
    }

    @Step("Проверить, что отображается реестр \"Реестр календарно-сетевых графиков\"")
    public FormRegistersPage checkThatTheRegistryRegisterOfCalendarAndNetworkSchedulesIsDisplayed() {
        registryRegisterOfCalendarAndNetworkSchedulesIsDisplayed.shouldHave(text(String.valueOf(REGISTER_OF_CALENDAR_AND_NETWORK_SCHEDULES)));
        return this;
    }

    @Step("Нажать на реестр \"Реестр календарно-сетевых графиков\"")
    public FormRegistersPage clickOnTheRegistryRegisterOfCalendarAndNetworkSchedules() {
        clickOnTheRegistryRegisterOfCalendarAndNetworkSchedules.click();
        return this;
    }

    @Step("Проверить, что открылся реестр \"Реестр календарно-сетевых графиков\"")
    public FormRegistersPage checkThatTheRegistryRegisterOfCalendarAndNetworkSchedulesIsOpen() {
        checkThatTheRegistryRegisterOfCalendarAndNetworkSchedulesIsOpen.shouldHave(text(String.valueOf(REGISTER_OF_CALENDAR_AND_NETWORK_SCHEDULES)));
        return this;
    }

    @Step("Нажать на кнопку \"Видимость столбцов\"")
    public FormRegistersPage clickOnTheColumnVisibilityButton() {
        clickOnTheColumnVisibilityButton.click();
        return this;
    }

    @Step("Проверить что открылся попап \"Видимость столбцов\"")
    public FormRegistersPage checkThatTheColumnVisibilityPopUpHasOpened() {
        checkThatTheColumnVisibilityPopUpHasOpened.shouldHave(text(String.valueOf(COLUMN_VISIBILITY)));
        return this;
    }

    @Step("Нажать на кнопку \"Выбрать всё\"")
    public FormRegistersPage clickOnTheSelectAllButton() {
        clickOnTheSelectAllButton.click();
        return this;
    }

    @Step("Нажать на чек-бокс \"№\"")
    public FormRegistersPage clickOnTheCheckboxNumber() {
        clickOnTheCheckboxNumber.filter(Condition.text(String.valueOf(NUMBER))).first().click();
        return this;
    }

    @Step("Нажать на чек-бокс \"Наименование\"")
    public FormRegistersPage clickOnTheCheckboxName() {
        clickOnTheCheckboxName.filter(Condition.text(String.valueOf(NAME))).first().click();
        return this;
    }

    @Step("Нажать на чек-бокс \"Порядковый номер КСГ\"")
    public FormRegistersPage clickOnTheCheckboxKsgSerialNumber() {
        clickOnTheCheckboxKsgSerialNumber.filter(Condition.text(String.valueOf(KSG_SERIAL_NUMBER))).first().click();
        return this;
    }

    @Step("Нажать на чек-бокс \"Готово\"")
    public FormRegistersPage clickOnTheCheckboxReady() {
        clickOnTheCheckboxReady.click();
        return this;
    }

    @Step("Проверить видимость столбцов в реестре \"Реестр календарно-сетевых графиков\"")
    public FormRegistersPage checkTheVisibilityOfTheRegisterOfCalendarAndNetworkSchedulesColumns() {
        checkTheVisibilityOfTheRegisterOfCalendarAndNetworkSchedulesColumnsNumber.shouldBe(Condition.visible);
        checkTheVisibilityOfTheRegisterOfCalendarAndNetworkSchedulesColumnsName.shouldBe(Condition.visible);
        checkTheVisibilityOfTheRegisterOfCalendarAndNetworkSchedulesColumnsKsgSerialNumber.shouldBe(Condition.visible);
        return this;
    }

    @Step("Проверить видимость всех столбцов в реестре \"Реестр календарно-сетевых графиков\"")
    public FormRegistersPage checkTheVisibilityOfAllColumnsInTheRegistryRegistryOfCalendarAndNetworkSchedules() {
        checkThatTheColumnIsNumber.shouldBe(Condition.visible);
        checkThatTheColumnIsName.shouldBe(Condition.visible);
        checkThatTheColumnIsKsgSerialNumber.shouldBe(Condition.visible);
        checkThatTheColumnIsKsgSerialOrganization.shouldBe(Condition.visible);
        checkThatTheColumnIsKsgSerialRepresentativeOfTheOrganization.shouldBe(Condition.visible);
        checkThatTheColumnIsKsgSerialStatus.shouldBe(Condition.visible);
        checkThatTheColumnIsKsgSerialDateOfCreation.shouldBe(Condition.visible);
        checkThatTheColumnIsKsgSerialIndustry.shouldBe(Condition.visible);
        checkThatTheColumnIsKsgSerialPresenceOfGeometry.shouldBe(Condition.visible);
        checkThatTheColumnIsKsgSerialIdKsg.shouldBe(Condition.visible);
        checkThatTheColumnIsKsgSerialKsgVersion.shouldBe(Condition.visible);
        checkThatTheColumnIsKsgSerialSetiD.shouldBe(Condition.visible);
        checkThatTheColumnIsKsgSerialNameOfTheSet.shouldBe(Condition.visible);
        checkThatTheColumnIsKsgSerialSetCode.shouldBe(Condition.visible);
        return this;
    }

    @Step("Ввести в поле 'Наименование реестра' название реестра 'Реестр для автотестов'")
    public FormRegistersPage enterTheRegistryNameRegistryForAutotestsInTheRegistryNameField() {
        enterTheRegistryNameRegistryForAutotestsInTheRegistryNameField.setValue(String.valueOf(REGISTRY_FOR_AUTOMATED_TESTS));
        return this;
    }

    @Step("Проверить, что отображается реестр в блоке 'Реестр для автотестов'")
    public FormRegistersPage verifyThatTheRegistryIsDisplayedInTheRegistryForAutotestsBlock() {
        verifyThatTheRegistryIsDisplayedInTheRegistryForAutotestsBlock.shouldHave(text(String.valueOf(REGISTRY_FOR_AUTOMATED_TESTS)), defaultTimeout());
        return this;
    }

    @Step("Нажать на кнопку 'Избранное'")
    public FormRegistersPage clickOnTheFavoritesButton() {
        clickOnTheFavoritesButton.shouldBe(visible, defaultTimeout()).click();
        return this;
    }

    @Step("Нажать на кнопку 'Все реестры'")
    public FormRegistersPage clickOnTheAllRegistriesButton() {
        clickOnTheAllRegistriesButton.shouldBe(visible, defaultTimeout()).click();
        return this;
    }

    @Step("Нажать на кнопку звёздочка 'Избранное'")
    public FormRegistersPage clickOnTheStarButtonFavorites() {
        clickOnTheStarButtonFavorites.shouldBe(visible, defaultTimeout()).click();
        return this;
    }

    @Step("Проверить, что не отображается реестр в блоке 'Реестр для автотестов'")
    public FormRegistersPage verifyThatTheNotRegistryIsDisplayedInTheRegistryForAutotestsBlock() {
        verifyThatTheNotRegistryIsDisplayedInTheRegistryForAutotestsBlock.shouldNotHave(text(String.valueOf(REGISTRY_FOR_AUTOMATED_TESTS)), defaultTimeout());
        return this;
    }

    @Step("Нажать второй раз на кнопку звёздочка 'Избранное'")
    public FormRegistersPage clickTheSecondTimeOnTheStarButtonFavorites() {
        clickTheSecondTimeOnTheStarButtonFavorites.get(1).shouldBe(visible, uiTimeout()).click();
        return this;
    }

    @Step("Нажать на кнопку 'Сбросить'")
    public FormRegistersPage clickOnTheResetButton() {
        clickOnTheResetButton.click();
        return this;
    }

    @Step("Нажать на реестр 'Реестр государственных услуг'")
    public FormRegistersPage clickOnTheRegistryRegisterOfPublicServices() {
        clickOnTheRegistryRegisterOfPublicServices.click();
        return this;
    }

    @Step("Проверить, что открылся реестр 'Реестр государственных услуг'")
    public FormRegistersPage checkThatTheRegisterOfStateServicesRegistryHasOpened() {
        checkThatTheRegisterOfStateServicesRegistryHasOpened.shouldHave(text(String.valueOf(REGISTER_OF_PUBLIC_SERVICES)));
        return this;
    }

    @Step("Нажать на кнопку 'Реестры' в меню хлебные крошки")
    public FormRegistersPage clickOnTheRegistryButtonInTheBreadcrumbsMenu() {
        clickOnTheRegistryButtonInTheBreadcrumbsMenu.click();
        return this;
    }

    @Step("Проверить, отображение страницы 'Реестры'")
    public FormRegistersPage checkIfTheRegistryPageIsDisplayed() {
        checkIfTheRegistryPageIsDisplayed.shouldHave(text(" Реестры  "));
        return this;
    }

    @Step("Ввести в поле \"Наименование реестра\" название реестра \"Заявления\"")
    public FormRegistersPage enterTheNameOfTheRegisterApplicationsInTheRegisterNameField() {
        enterTheNameOfTheRegisterApplicationsInTheRegisterNameField.setValue(String.valueOf(STATEMENTS));
        return this;
    }

    @Step("Проверить, что отображается реестр \"Заявления на выдачу Градостроительных планов земельных участков\"")
    public FormRegistersPage verifyThatTheApplicationsRegistryIsDisplayed() {
        verifyThatTheApplicationsRegistryIsDisplayed.shouldHave(text(String.valueOf(APPLICATIONS_FOR_THE_ISSUANCE_OF_URBAN_DEVELOPMENT_PLANS_FOR_LAND_PLOTS)));
        return this;
    }

    @Step("Ввести в поле \"Наименование реестра\" название реестра \"абгд\"")
    public FormRegistersPage enterTheRegistryNameAbgdInTheRegistryNameField() {
        enterTheRegistryNameAbgdInTheRegistryNameField.setValue("абгд");
        return this;
    }

    @Step("Проверить, что не отображается реестр с названием \"абгд\"")
    public FormRegistersPage checkThatTheRegistryNamedAbgdIsNotDisplayed() {
        checkThatTheRegistryNamedAbgdIsNotDisplayed.shouldNot(text("абгд"));
        return this;
    }

    @Step("Проверить, что отображается  все реестры")
    public FormRegistersPage checkThatAllRegistriesAreDisplayed() {
        checkThatAllRegistriesAreDisplayed.shouldHave(text(String.valueOf(REGISTER_OF_PUBLIC_SERVICES)));
        return this;
    }

    @Step("Нажать на поле 'Выберите обладателя информации'")
    public FormRegistersPage clickOnTheFieldSelectTheOwnerOfTheInformation() {
        clickOnTheFieldSelectTheOwnerOfTheInformation.click();
        return this;
    }

    @Step("Выбрать в поле 'Выберите обладателя информации' наименование 'Комитет по архитектуре и градостроительству города Москвы'")
    public FormRegistersPage inTheSelectTheInformationOwnerFieldSelectTheNameCommitteeForArchitectureAndUrbanDevelopmentOfTheCityOfMoscow() {
        inTheSelectTheInformationOwnerFieldSelectTheNameCommitteeForArchitectureAndUrbanDevelopmentOfTheCityOfMoscow.setValue(String.valueOf(COMMITTEE_FOR_ARCHITECTURE_AND_URBAN_DEVELOPMENT_OF_THE_CITY_OF_MOSCOW));
        return this;
    }

    @Step("Нажать на чек-бокс 'Выбрать найденные'")
    public FormRegistersPage clickOnTheCheckboxSelectFound() {
        clickOnTheCheckboxSelectFound.click();
        return this;
    }

    @Step("Проверить, что отображается по названию \"Комитет по архитектуре и градостроительству города Москвы\"")
    public FormRegistersPage checkWhatIsDisplayedByTheNameCommitteeForArchitectureAndUrbanPlanningOfTheCityOfMoscow() {
        checkWhatIsDisplayedByTheNameCommitteeForArchitectureAndUrbanPlanningOfTheCityOfMoscow.shouldHave(text(String.valueOf(COMMITTEE_FOR_ARCHITECTURE_AND_URBAN_DEVELOPMENT_OF_THE_CITY_OF_MOSCOW)));
        return this;
    }

    @Step("Нажать на поле 'Выберите ответственного ДИТ'")
    public FormRegistersPage clickOnTheFieldSelectTheResponsibleDit() {
        clickOnTheFieldSelectTheResponsibleDit.click();
        return this;
    }

    @Step("Выбрать в поле 'Выберите ответственного ДИТ' наименование 'Захарова Полина Андреевна'")
    public FormRegistersPage selectTheNameAdminInTheSelectTheResponsibleDitField() {
        selectTheNameAdminInTheSelectTheResponsibleDitField.setValue(String.valueOf(ADMIN));
        return this;
    }

    @Step("Нажать на чек-бокс 'админ'")
    public FormRegistersPage clickOnTheAdminCheckbox() {
        clickOnTheAdminCheckbox.click();
        return this;
    }

    @Step("Проверить, что отображается по названию 'Захарова Полина Андреевна'")
    public FormRegistersPage checkWhatIsDisplayedUnderTheNameAdmin() {
        checkWhatIsDisplayedUnderTheNameAdmin.shouldHave(text(String.valueOf(ADMIN)));
        return this;
    }

    @Step("Ввести в поле 'Наименование реестра' название реестра 'Реестр государственных услуг'")
    public FormRegistersPage enterTheRegistryNameRegistryForAutotestsInTheRegisterOfPublicServices() {
        enterTheRegistryNameRegistryForAutotestsInTheRegistryNameField.setValue(String.valueOf(REGISTER_OF_PUBLIC_SERVICES));
        return this;
    }

    @Step("Проверить, что отображается реестр в блоке 'Реестр государственных услуг'")
    public FormRegistersPage verifyThatTheRegistryIsDisplayedInTheRegisterOfPublicServicesBlock() {
        verifyThatTheRegistryIsDisplayedInTheRegisterOfPublicServicesBlock.shouldHave(text(String.valueOf(REGISTER_OF_PUBLIC_SERVICES)), defaultTimeout());
        return this;
    }

    @Step("Проверить, что не отображается реестр в блоке 'Реестр государственных услуг'")
    public FormRegistersPage verifyThatTheNotRegistryIsDisplayedInTheRegisterOfPublicServicesBlock() {
        verifyThatTheNotRegistryIsDisplayedInTheRegisterOfPublicServicesBlock.shouldNotHave(text(String.valueOf(REGISTER_OF_PUBLIC_SERVICES)), defaultTimeout());
        return this;
    }
}