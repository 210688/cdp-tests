package pages.cdp2;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static data.enums.MainPageCdp2.ACTIONS;
import static java.time.Duration.ofSeconds;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;

public class FormActionsPage {
    private static final SelenideElement
            registersBlock = $(".ag-center-cols-clipper"),
            sidebarButtonGovermentServiceAndFunctions = $(byText("Госуслуги и функции")),
            sidebarButtonToActions = $(byText("Возможности")),
            titleOfActionsPage = $("h3.bs-text-ex__h3"),
            fav = $("div.checked");

    @Step("Открыть страницу \"Возможности\"")
    public FormActionsPage openFormActionsPage() {
        sidebarButtonGovermentServiceAndFunctions.click();
        sidebarButtonToActions.click();
        titleOfActionsPage.shouldHave(text(ACTIONS.toString()), ofSeconds(15));
        return this;
    }

    @Step("Получаем количество избранных возможностей пользователя на форме \"Возможности\"")
    public int countFavouriteFormActionsPage() {
        openFormActionsPage();
        registersBlock.shouldBe(visible);
        fav.shouldBe(visible);
        int countFavActions = countFavouriteInBlock(registersBlock, "div.checked");
        return countFavActions;
    }

    public int countFavouriteInBlock(SelenideElement block, String favourite) {
        return block.$$(favourite).size();
    }

}