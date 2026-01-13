package pages.cdp2;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import data.enums.Sidebar;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;

public class SidebarPage {

    private static final Logger log = LoggerFactory.getLogger(SidebarPage.class);

    // Берутся только прямые потомки меню, чтобы избежать вложенных div
    private final SelenideElement
            bsText = $("h1.bs-text-ex__h1"),
            buttonFilter = $("button.btn-type-custom"),
            buttonFavourites = $("button.btn-type-basic");

    private final ElementsCollection sidebarItems = $$(".ng-trigger-expandCollapseSidebar > div").first().$$(":scope > div");

    @Step("Раскрыть список \"{sidebarMenu}\"")
    public SidebarPage clickSidebarMenu(Sidebar sidebarMenu) {
        log.info("Кликаем по пункту меню: {}", sidebarMenu.value());
        sidebarItems
                .find(text(sidebarMenu.value()))
                .should(visible, defaultTimeout())
                .click();
        return this;
    }

    @Step("Открыть раздел \"{menuName}\" в подраздел \"{subMenuName}\"")
    public SidebarPage goToSubMenu(Sidebar menuName, Sidebar subMenuName) {
        SelenideElement parentMenu = $(byText(menuName.value())).parent().parent();
        parentMenu
                .sibling(0).$$("span.child-items__text")
                .find(text(subMenuName.value()))
                .shouldBe(visible, defaultTimeout())
                .click();
        return this;
    }

    @Step("Проверить видимость меню \"{sidebarMenu}\" ")
    public SidebarPage shouldSeeMenuItem(Sidebar sidebarMenu) {
        sidebarItems
                .find(text(sidebarMenu.value()))
                .shouldBe(visible, defaultTimeout());
        return this;
    }

    @Step("Проверить наличие заголовка 'Возможности' ")
    public SidebarPage shouldVisibleActions() {
        bsText.shouldHave(text("Возможности"), defaultTimeout());
        return this;
    }

    @Step("Проверить наличие кнопки фильтрации ")
    public SidebarPage shouldVisibleButtonFilter() {
        buttonFilter.shouldBe(visible, defaultTimeout());
        return this;
    }

    @Step("Проверить наличие кнопки 'Избранное' ")
    public SidebarPage shouldVisibleButtonFavourites() {
        buttonFavourites.shouldHave(text("Избранное"), defaultTimeout());
        return this;
    }
}

