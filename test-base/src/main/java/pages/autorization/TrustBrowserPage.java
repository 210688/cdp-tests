package pages.autorization;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;

public class TrustBrowserPage {

    private final SelenideElement browserHeader = $(".browser-header");
    private final SelenideElement browserText = $(".browser-text");
    private final SelenideElement dontTrustButton = $("#disagree");
    private final SelenideElement trustButton = $("#agree");

    @Step("Проверить название страницы")
    public void checkBrowserHeader() {
        browserHeader.shouldHave(text("Доверять этому браузеру?"), defaultTimeout());
    }

    @Step("Проверить текст оповещения")
    public void checkBrowserText() {
        browserText.shouldHave(
                text("Если вы решили доверять этому браузеру, то при последующих входах с этого браузера не будет запрашиваться подтверждение"),
                defaultTimeout());
    }

    @Step("Нажать кнопку 'Не доверять'")
    public void clickDontTrustButton() {
        dontTrustButton.click();
    }

    @Step("Нажать кнопку 'Доверять'")
    public void clickTrustButton() {
        trustButton.click();
    }

    @Step("Доверять браузеру")
    public void trustBrowser() {
        checkBrowserHeader();
        checkBrowserText();
        clickTrustButton();

    }

    @Step("Не доверять браузеру")
    public void dontTrustBrowser() {
        checkBrowserHeader();
        checkBrowserText();
        clickDontTrustButton();
    }
}
