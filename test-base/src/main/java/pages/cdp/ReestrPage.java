package pages.cdp;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import data.enums.RegistersList;
import io.qameta.allure.Step;

import java.util.List;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.CollectionCondition.sizeLessThanOrEqual;
import static com.codeborne.selenide.Condition.cssClass;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static helpers.AllureAttachments.attachScreenshot;
import static io.qameta.allure.Allure.step;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;

public class ReestrPage {
    private final SelenideElement
            filter = $(".btn.btn-type-basic"),
            nameRegistry = $("span[class='ng-star-inserted']");

    private final ElementsCollection
            registryName = $$("trv-input"),
            listRegistry = $$(".ag-center-cols-container > div"),
            resultsAllCardsInRegistry = $$(".search-result-table > tbody > tr > td");

    @Step("Переход в реестр {registerName}")
    public void goToRegistry(RegistersList registerName) {
        filter.should(visible, defaultTimeout()).click();
        registryName.get(0).$("input").val(registerName.value());
        $(byText(registerName.value())).should(visible).click();
    }

    @Step("Проверить наличие списка элементов в реестре")
    public void checkListRegistry() {
        listRegistry.shouldHave(sizeLessThanOrEqual(1));
        attachScreenshot("Скриншот реестра");
    }

    @Step("Проверить наличие карточек в реестре")
    public void checkCardInRegistry() {
        resultsAllCardsInRegistry.shouldHave(sizeGreaterThan(1));

    }

    @Step("В реестре содержится поле для поиска")
    public void searchField() {
        $(".search-form").$("input").shouldBe(visible, defaultTimeout());
    }


    @Step("Проверить наличия колонок")
    public void checkColumns(List<String> columns) {
        SelenideElement catalog = $(".catalog-showcase-wrapper");
        SelenideElement showColumns = catalog.$(".showcase-builder-settings #dropdown-columns-basic").$(byText("Выбор колонок таблицы"))
                .closest("tr").$(".cdp-checkbox");
        step("Включить настройку колонок и раскрыть список колонок", () -> {
            catalog.$(".fa.fa-cogs").click();
            showColumns.shouldBe(visible);
            if (!showColumns.has(cssClass("checked"))) {
                showColumns.click();
            }
            catalog.$(".fa.fa-cogs").click();
            catalog.$(".fa.fa-bars").click();
        });
        columns.forEach(column ->
                step("Проверка наличия колонки " + column, () -> {
                    catalog.$(".reinform-cdp-columns-switcher #dropdown-columns-basic").$(byText(column))
                            .closest("tr").$(".cdp-checkbox").shouldHave(cssClass("checked"));
                    catalog.$(".search-result-table thead").$(byText(column)).shouldBe(visible);
                }));

    }

    public ReestrPage checkColumns(List<String> columns, List<String> hiddenColumns) {
        SelenideElement catalog = $(".catalog-showcase-wrapper");
        checkColumns(columns);
        hiddenColumns.forEach(column ->
                step("Проверка скрытой колонки " + column, () -> {
                    catalog.$(".reinform-cdp-columns-switcher #dropdown-columns-basic").$(byText(column))
                            .closest("tr").$(".cdp-checkbox").shouldNotHave(cssClass("checked"));
                    catalog.$(".search-result-table thead").$(byText(column)).shouldNotBe(visible);
                }));
        return this;
    }

    @Step("Проверка вкладок в карточке")
    public void checkAvailabilityHeadersInCard() {
        step("В карточке присутствуют вкладки:", () -> {
            $x("//span[contains(text(),'Сведения о заявлении')]").shouldBe(visible);
            $x("//span[contains(text(),'Документы')]").shouldBe(visible);
            $x("//span[contains(text(),'МВ запросы')]").shouldBe(visible);
            $x("//span[contains(text(),'Внешние согласования')]").shouldBe(visible);
            $x("//span[contains(text(),'Заключение')]").shouldBe(visible);
            $x("//span[contains(text(),'Статусы ПГУ')]").shouldBe(visible);
            $x("//span[contains(text(),'ИАИС ОГД')]").shouldBe(visible);
            $x("//span[contains(text(),'Комментарии')]").shouldBe(visible);
            $x("//span[contains(text(),'История БП')]").shouldBe(visible);
        });

        step("В карточке присутствуют кнопки:", () -> {
            $(byText("Назад")).shouldBe(visible);
            $(byText("В реестр")).shouldBe(visible);
            $(byText("Выдать на руки")).shouldBe(visible);
        });
    }

}