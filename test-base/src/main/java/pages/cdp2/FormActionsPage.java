package pages.cdp2;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static config.ConfigHelper.getFormActionsUrlCdp2;

public class FormActionsPage {
    private static final SelenideElement
            registersBlock = $(".ag-center-cols-clipper"),
            fav = $("div.checked");

    @Step("Открыть страницу \"Реестры\"")
    public FormActionsPage openFormActionsPage() {
        open(getFormActionsUrlCdp2());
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