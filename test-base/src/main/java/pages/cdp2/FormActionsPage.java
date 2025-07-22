package pages.cdp2;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static config.ConfigHelper.getFormActionsUrlCdp2;
import static data.enums.MainPageCdp2.ACTIONS;
import static data.enums.MainPageCdp2.MORE_NEWS;
import static java.time.Duration.ofSeconds;

public class FormActionsPage {
    private static final SelenideElement
            registersBlock = $(".ag-center-cols-clipper"),
            sidebarButtonGovermentServiceAndFunctions = $(byText("Госуслуги и функции")),
            sidebarButtonToActions = $(byText("Возможности")),
            titleOfActionsPage = $("h3.bs-text-ex__h3"),
            fav = $("div.checked");

    @Step("Открыть страницу \"Реестры\"")
    public FormActionsPage openFormActionsPage() {
        sidebarButtonGovermentServiceAndFunctions.click();
        sidebarButtonToActions.click();
        titleOfActionsPage.shouldHave(text(ACTIONS.toString()), ofSeconds(5));
        return this;
    }

    @Step("Получаем количество избранных возможностей пользователя на форме \"Возможности\"")
    public int countFavouriteFormActionsPage() {
        openFormActionsPage();
        registersBlock.shouldBe(visible);
        fav.shouldBe(visible);
        int count = countFavouriteInBlock(registersBlock, "div.checked");
        System.out.println("Перед сравнением: actualCount = " + count);
        return count;
    }

    public int countFavouriteInBlock(SelenideElement block, String favourite) {
        return block.$$(favourite).size();
    }

}