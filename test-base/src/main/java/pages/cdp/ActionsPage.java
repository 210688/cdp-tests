package pages.cdp;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import data.enums.OpportunityList;
import io.qameta.allure.Step;

import java.time.Duration;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byName;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static helpers.AllureAttachments.attachScreenshot;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;
import static utils.TimeoutProviderForDifferentEnvironments.longTimeout;

/**
 * Страница Возможности
 */

public class ActionsPage {
    private final SelenideElement
            businessProcessInputField = $("trv-input input"),
            buttonFilter = $("lib-button"),
            opportunitiesUser = $("div[title='Провести консультирование']"),
            filterButton = $(".btn.btn-type-basic"),
            inputOpportunities = $("trv-input").$("input"),
            applyButton = $(".btn.btn-type-main"),

    listSearchOpportunities = $(".hyperlinkText"),
            clickOnTheStar = $(".ag-cell-normal-height.ag-cell-range-right>div"),
            moscowGovernmentButton = $("#sidebar_system-name"),
            checkingTheDisplayCapability = $(".ag-cell-range-right.ag-cell-range-left"),
            linkOpened = $(".ibox.float-e-margins"),
            linkFromTheOpportunityBlock = $("div[title*='на события']>span"),
            linkAddressRegister = $("div[title='Адресный реестр']>span"),
            addressRegistryIsOpen = $(byText("Адресный реестр"));

    private final ElementsCollection
            listOpportunities = $$(".ag-center-cols-container div");
    //   linkFromTheOpportunityBlock = $$("span.hyperlinkText");

    @Step("Запустить бизнес-процесс {businessProcess}")
    public void openToBusinessProcess(OpportunityList businessProcess) {
        buttonFilter.should(visible).click();
        businessProcessInputField.should(visible);
        businessProcessInputField.setValue(businessProcess.value());
        $(byText(businessProcess.value())).click();
    }

    @Step("Проверить список возможностей доступных пользователю")
    public void checkActionsTask() {
        opportunitiesUser.should(visible);
        attachScreenshot("Список возможностей пользователя");
    }

    @Step("Проверить отображение списка возможностей доступных для данного пользователю")
    public ActionsPage checkHeadersAction(String opportunities) {
        $("h3").shouldHave(text(opportunities)).should(visible);
        attachScreenshot("Меню Возможности");
        return this;
    }

    @Step("Проверить результат поиска возможностей, в результатах отображаются возможности удовлетворяющие поиску \"{opportunitiesName}\" ")
    public ActionsPage checkListOpportunities(OpportunityList opportunitiesName) {
        $(byText(opportunitiesName.value())).should(visible, defaultTimeout());
        return this;
    }

    @Step("Переход в меню Возможности {actionName}")
    public void goToActions(String actionName) {
        $(byName("common")).setValue(actionName);
        $(byText(actionName)).click();
    }

    @Step("Найти возможности \"{opportunitiesName}\" ")
    public ActionsPage searchOpportunities(OpportunityList opportunitiesName) {
        filterButton.should(visible, defaultTimeout()).click();
        inputOpportunities.val(opportunitiesName.value());
        return this;
    }

    @Step("Нажать кнопку Применить")
    public ActionsPage applyButtonClick() {
        applyButton.click();
        return this;
    }

    @Step("Проверить загрузку страницы Возможности")
    public ActionsPage checkOpportunitiesPageLoad() {
        $(".bs-text-ex").shouldHave(text("Возможности"), defaultTimeout());
        return this;
    }

    @Step("Добавить возможность в блок \"Возможностей в избранном\"")
    public ActionsPage addFeaturesToTheBlock() {
        filterButton.click();
        sleep(15000);
        clickOnTheStar.click();
        sleep(5000);
        return this;
    }

    @Step("Проверить отображение возможности \"Инициировать обращение в техническую поддержку\" в блоке \"Возможностей" +
            " в избранном\"")
    public ActionsPage checkTheDisplayOfTheOpportunityInTheOpportunitiesinFavoritesBlock() {
        moscowGovernmentButton.click();
        checkingTheDisplayCapability.shouldHave(text("Инициировать обращение в техническую поддержку"), Duration.ofSeconds(60));
        return this;
    }

    @Step("Удалить возможность из блока \"Возможностей в избранном\"")
    public ActionsPage removeAnOpportunityFromTheOpportunitiesInFavoritesBlock() {
        filterButton.click();
        sleep(25000);
        clickOnTheStar.click();
        sleep(8000);
        return this;
    }


    @Step("Проверить отсутствие возможности в блоке \"Возможностей в избранном\"")
    public ActionsPage unchekRegistersMainPage() {
        moscowGovernmentButton.click();
        checkingTheDisplayCapability.shouldNot(visible);
        return this;
    }

    @Step("Проверить отображение возможности \"Добавить новую запись реестра подписок на события\" в блоке \"Возможностей" +
            " в избранном\"")
    public ActionsPage checkTheDisplayOfTheOptionSendAnInvitationToRegisterInTheSystem() {
        moscowGovernmentButton.click();
        checkingTheDisplayCapability.shouldHave(text("Добавить новую запись реестра подписок на события"), longTimeout());
        return this;
    }

    @Step("Нажать на ссылку из блока возможности")
    public ActionsPage clickOnTheLinkFromTheOpportunityBlock() {
        linkFromTheOpportunityBlock.click();
        return this;
    }

    @Step("Проверить, что ссылка открылась")
    public ActionsPage checkThatTheLinkOpened() {
        switchTo().window(1);
        linkOpened.shouldBe(visible);
        return this;
    }

    @Step("Нажать на ссылку \"Адресный реестр\"")
    public ActionsPage clickOnTheLinkAddressRegister() {
        linkAddressRegister.click();
        return this;
    }

    @Step("Проверить, что открылся реестр \"Адресный реестр\"")
    public ActionsPage checkThatTheAddressRegistryIsOpen() {
        switchTo().window(1);
        addressRegistryIsOpen.shouldHave(text("Адресный реестр"));
        return this;
    }
}
