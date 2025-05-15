package pages.eventmanager;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import data.enums.HeaderTableCdp;
import data.enums.RegistersList;
import helpers.AllureAttachments;
import io.qameta.allure.Step;

import java.util.List;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.CollectionCondition.textsInAnyOrder;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;

public class EventmanagerPage {

    private final ElementsCollection
            cardHeaders = $$(".wrapper-content > div"),
            cardInTheRegistry = $$(".ng-star-inserted tr td");
    private final SelenideElement
            searchField = $(".input-lg.ng-untouched"),
            foundInTheValueTable = $(".m-t-md"),
            eventNotificationSubscriptionsRegistryIsOpen = $(byText("Подписки на уведомления о событиях")),
            cardHasOpenedInTheRegistry = $(".nav-link.active-tab-bottom");


    private void switchToWindow() {
        switchTo().window(1);
    }

    @Step("В карточке Подписка на уведомления о событиях содержатся вкладки Сведения о подписке и Возможности")
    public void checkingCardTabs() {
        $x("//a[contains(text(),'Сведения о подписке')]").should(visible);
        $x("//a[contains(text(),'Возможности')]").should(visible);
    }

    @Step("В карточке {registerName} присутствуют заголовки {list}")
    public void checkingCardHeaders(RegistersList registerName, List<String> list) {
        verifyTableHeaders(list);
        attachScreenshot(registerName);
        verifyTableFieldData();
    }

    private void verifyTableHeaders(List<String> list) {
        String table = String.join(", ", list);
        cardHeaders.shouldHave(textsInAnyOrder(list));
    }

    private void attachScreenshot(RegistersList registerName) {
        AllureAttachments.attachScreenshot("Скриншот карточки" + " " + registerName.value());
    }

    private void verifyTableFieldData() {
        cardHeaders.shouldHave(size(2));
    }

    @Step("Ввести в поле поиск латиницу")
    public EventmanagerPage enterTheLatinAlphabetInTheSearchField() {
        switchTo().window(1);
        searchField.setValue("Document").pressEnter();
        return this;
    }

    @Step("Проверить, что в таблице значений найдено 0")
    public EventmanagerPage checkThatZeroIsFoundInTheValueTable() {
        foundInTheValueTable.shouldHave(text("0"));
        return this;
    }

    @Step("Проверить, что открылся реестр \"Подписки на уведомления о событиях\"")
    public EventmanagerPage checkThatTheEventNotificationSubscriptionsRegistryIsOpen() {
        switchTo().window(1);
        eventNotificationSubscriptionsRegistryIsOpen.shouldHave(text("Подписки на уведомления о событиях"));
        return this;
    }

    @Step("Открыть рандомную карточку в реестре")
    public EventmanagerPage openARandomCardInTheRegistry() {
        cardInTheRegistry.get(1).click();
        return this;
    }

    @Step("Проверить, что карточка открылась в реестре")
    public EventmanagerPage checkThatTheCardHasOpenedInTheRegistry() {
        cardHasOpenedInTheRegistry.shouldHave(text("Сведения о подписке"));
        return this;
    }

    @Step("Проверка отображения вкладок в карточке ")
    public EventmanagerPage checkingTheDisplayOfTabsInTheCard(HeaderTableCdp[] columnNames) {
        ElementsCollection a = $$(".nav.nav-tabs");
        for (int i = 2; i < a.size(); i++) {
            columnNames[i] = HeaderTableCdp.valueOf(a.get(i).getText());
        }
        return this;
    }
}
