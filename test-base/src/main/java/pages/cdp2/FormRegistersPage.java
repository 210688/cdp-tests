package pages.cdp2;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static config.ConfigHelper.getFormRegistersUrlCdp2;

public class FormRegistersPage {
    private static final SelenideElement
            registersBlock = $(".ag-center-cols-clipper"),
            fav = $("div.checked");

    @Step("Открыть страницу \"Реестры\"")
    public FormRegistersPage openFormRegistersPage() {
        open(getFormRegistersUrlCdp2());
        return this;
    }
    @Step("Получаем количество избранных реестров пользователя на форме \"Реестры\"")
    public int countFavouriteFormRegistersPage() {
        openFormRegistersPage();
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