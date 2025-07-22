package pages.cdp2;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static config.ConfigHelper.getFormRegistersUrlCdp2;
import static data.enums.MainPageCdp2.ACTIONS;
import static data.enums.MainPageCdp2.REGISTERS;
import static java.time.Duration.ofSeconds;

public class FormRegistersPage {
    private static final SelenideElement
            registersBlock = $(".ag-center-cols-clipper"),
            sidebarButtonInformationAndAnalytics = $(byText("Информация и аналитика")),
            sidebarButtonToRegister = $(byText("Реестры")),
            titleOfRegisterPage = $("h4.bs-text-ex__h4"),
            fav = $("div.checked");

    @Step("Открыть страницу \"Реестры\"")
    public FormRegistersPage openFormRegistersPage() {
        sidebarButtonInformationAndAnalytics.click();
        sidebarButtonToRegister.click();
        titleOfRegisterPage.shouldHave(text(REGISTERS.toString()), ofSeconds(5));
        return this;
    }
    @Step("Получаем количество избранных реестров пользователя на форме \"Реестры\"")
    public int countFavouriteFormRegistersPage() {
        openFormRegistersPage();
        registersBlock.shouldBe(visible);
        fav.shouldBe(visible);
        int countFavRigesters = countFavouriteInBlock(registersBlock, "div.checked");
        System.out.println("Перед сравнением: actualCount = " + countFavRigesters);
        return countFavRigesters;
    }

    public int countFavouriteInBlock(SelenideElement block, String favourite) {
        return block.$$(favourite).size();
    }

}