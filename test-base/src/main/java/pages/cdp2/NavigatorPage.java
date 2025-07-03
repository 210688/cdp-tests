package pages.cdp2;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static config.ConfigHelper.getWebUrlCdp2;
import static config.ConfigHelper.getWebUrlNavigatorCdp2;
import static java.time.Duration.ofSeconds;

public class NavigatorPage {

    private static final SelenideElement
            enterToNavigatorSearch = $(".home__main__item__icon.home__icon__navigator"),
            searchField = $("input[placeholder='Найти объекты']"),
            welcomeMessage = $("h1.home__title");



    @Step("Открыть страницу навигатора на портале ЕЦП 2.0")
    public NavigatorPage openNavigatorPageCdp2() {
        open(getWebUrlNavigatorCdp2());
        return this;
    }
    @Step("Проверить приветственное сообщение после успешного входа в навигатор авторизованным пользователем")
    public NavigatorPage checkVisibleMessageOnNavigatorHomePage() {
        welcomeMessage.shouldHave(text("Добро пожаловать"),ofSeconds(15));
        return this;
    }
    @Step("Открыть Менеджер объектов платформы")
    public NavigatorPage openNavigatorSearch() {
        enterToNavigatorSearch.click();
        searchField.should(exist);
        return this;
    }
    @Step("Ввести в поле поиска \"Найти объекты\" значение \"DICT_GU\"")
    public NavigatorPage searchOfDictGuInTree() {
        searchField.setValue("DICT_GU");
        return this;
    }

}
