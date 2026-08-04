package pages.cdp2;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static data.enums.MainPageCdp2.REGISTERS;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;

public class FormRegistersPage {
    private static final SelenideElement
            registersBlock = $(".ag-center-cols-clipper"),
            sidebarButtonInformationAndAnalytics = $(byText("Информация и аналитика")),
            sidebarButtonToRegister = $(byText("Реестры")),
            titleOfRegisterPage = $("h1.bs-text-ex__h1"),
            fav = $("div.checked"),
            clickOnTheFilterButton = $(byText("filter_list")),
            enterTheRegistryNameRegisterOfCalendar = $(".formly-input-text__control"),
            clickTheApplyButton = $(byText("Применить"));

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
        clickOnTheFilterButton.click();
        return this;
    }

    @Step("Ввести в поле \"Наименование реестра\" название реестра \"Реестр календарно-сетевых графиков\"")
    public FormRegistersPage enterTheRegistryNameRegisterOfCalendar() {
        enterTheRegistryNameRegisterOfCalendar.setValue("Реестр календарно-сетевых графиков");
        return this;
    }

    @Step("Нажать кнопку \"Применить\"")
    public FormRegistersPage clickTheApplyButton() {
        clickTheApplyButton.click();
        return this;
    }
}