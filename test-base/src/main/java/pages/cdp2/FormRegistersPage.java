package pages.cdp2;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static data.enums.MainPageCdp2.REGISTERS;
import static java.time.Duration.ofSeconds;
import static utils.TimeoutProviderForDifferentEnvironments.uiTimeout;

public class FormRegistersPage {
    private static final SelenideElement
            registersBlock = $(".ag-center-cols-clipper"),
            sidebarButtonInformationAndAnalytics = $(byText("Информация и аналитика")),
            sidebarButtonToRegister = $(byText("Реестры")),
            titleOfRegisterPage = $("h1.bs-text-ex__h1"),
            clickOnTheFilterButton = $(byText("filter_list")),
            fav = $("div.checked");

    @Step("Открыть страницу \"Реестры\"")
    public FormRegistersPage openFormRegistersPage() {
        sidebarButtonInformationAndAnalytics.click();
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

    @Step("Нажать на кнопку \"Фильтр\"")
    public FormRegistersPage clickOnTheFilterButton() {
        clickOnTheFilterButton.shouldBe(visible, uiTimeout()).click();
        return this;
    }

}