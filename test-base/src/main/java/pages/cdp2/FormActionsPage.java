package pages.cdp2;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static data.enums.MainPageCdp2.ACTIONS;
import static data.enums.MainPageCdp2.PUBLICATE_NEWS;
import static java.time.Duration.ofSeconds;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;

public class FormActionsPage {
    private static final SelenideElement
            registersBlock = $(".ag-center-cols-clipper"),
            sidebarButtonGovermentServiceAndFunctions = $(byText("Госуслуги и функции")),
            sidebarButtonToActions = $(byText("Возможности")),
            titleOfActionsPage = $("h3.bs-text-ex__h3"),
            fav = $("div.checked"),
            filterFieldInput = $("input.formly-input-text__control"),
            favoritesButton = $(byText("Избранное")),
            anyActionInRegister = $("div.hyperlinkCell"),
            paginationButtons = $("bsc-ui-pager.grid-pager"),
            titleOfPublicateNewsActionCard = $("h4.bs-text-ex__h4"),
            navigationChainInActionCard = $(byText("Карточка возможности")),
            publicateNewsAction = $("div[title=' Опубликовать новость']"),
            filterButton = $("button.btn-type-text");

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