package pages.cdp;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import data.enums.HeaderTableAndButtonsMkasdprv;
import data.enums.RegistersList;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pages.rinrif.RinrifPage;

import java.util.List;
import java.util.Random;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThanOrEqual;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static helpers.AllureAttachments.attachScreenshot;
import static io.qameta.allure.Allure.addAttachment;
import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;
import static utils.TimeoutProviderForDifferentEnvironments.uiTimeout;

public class RegistersPage {
    private static final Logger logger = LoggerFactory.getLogger(RinrifPage.class);

    private final SelenideElement
            filter = $(".btn.btn-type-basic");

    private final ElementsCollection
            registryName = $$("trv-input"),
            listRegistry = $$(".ag-center-cols-container > div");

    @Step("Перейти в реестр {registerName}")
    public void goToRegistry(RegistersList registerName) {
        filter.should(visible, defaultTimeout()).click();
        registryName.get(0).$("input").val(registerName.value());
        $(byText(registerName.value())).should(visible).click();
        attachScreenshot("Скриншот реестра" + registerName);
    }

    @Step("Проверить наличие списка реестров на странице реестров")
    public RegistersPage checkRegistryListNotEmpty() {
        $$(".ag-center-cols-container div").shouldHave(sizeGreaterThanOrEqual(1), uiTimeout());
        return this;
    }

    @Step("Перейти в реестр {registerName}")
    public RegistersPage goToRegisters(RegistersList registerName) {
        filter.should(visible, defaultTimeout()).click();
        registryName.get(0).$("input").val(registerName.value());
        $(byText(registerName.value())).should(visible).click();
        attachScreenshot("Скриншот реестра" + registerName);
        return this;
    }

    @Step("Проверить поиск реестра {registerName} по названию")
    public RegistersPage searchInRegistry(RegistersList registerName) {
        filter.should(visible, defaultTimeout()).click();
        registryName.get(0).$("input").val(registerName.value());
        return this;
    }

    @Step("Проверить отображение реестра {registerName} после поиска в списке реестров")
    public void checkRegistersInList(RegistersList registerName) {
        String registerNameString = registerName.value();
        String registers = format("div[title='%s']", registerNameString);
        $(registers).shouldHave(text(registerNameString));
    }

    @Step("Проверить поиск обладателя информации \"{registerName}\" содержащий реестры")
    public RegistersPage searchByInformation(RegistersList registerName) {
        filter.should(visible, defaultTimeout()).click();
        registryName.get(1).$("input").val(registerName.value());
        return this;
    }

    @Step("Проверить отображение реестров содержащих {registersInfo} после поиска по обладателям информации")
    public void checkRegistersInListInfo(RegistersList registersInfo) {
        $$(".ag-center-cols-container > div").filterBy(text(registersInfo.value()))
                .shouldHave(sizeGreaterThanOrEqual(1));
    }


    @Step("Проверить наличие колонок")
    public void checkColumns(List<String> columns) {
        SelenideElement catalog = $(".catalog-showcase-wrapper");
        SelenideElement showColumns = catalog.$(".showcase-builder-settings #dropdown-columns-basic")
                .$(byText("Выбрать колонки таблицы"))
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
                step("Проверить наличие колонки " + column, () -> {
                    catalog.$(".reinform-cdp-columns-switcher #dropdown-columns-basic").$(byText(column))
                            .closest("tr").$(".cdp-checkbox").shouldHave(cssClass("checked"));
                    catalog.$(".search-result-table thead").$(byText(column)).shouldBe(visible);
                }));

    }

    public RegistersPage checkColumns(List<String> columns, List<String> hiddenColumns) {
        SelenideElement catalog = $(".catalog-showcase-wrapper");
        checkColumns(columns);
        hiddenColumns.forEach(column ->
                step("Проверить скрытые колонки " + column, () -> {
                    catalog.$(".reinform-cdp-columns-switcher #dropdown-columns-basic").$(byText(column))
                            .closest("tr").$(".cdp-checkbox").shouldNotHave(cssClass("checked"));
                    catalog.$(".search-result-table thead").$(byText(column)).shouldNotBe(visible);
                }));
        return this;
    }

    private final SelenideElement register = $(".h3");

    @Step("Нажать на ссылку \"Порядок регистрации\"")
    public void clickButton() {
        $(".reg").click();
    }

    @Step("Нажать на ссылку \"Государственного служащего\" ")
    public void gosButton() {
        $(".reg_gos").click();
    }

    @Step("Нажать на ссылку \"Юридического лица\" ")
    public void urButton() {
        $(".reg_ur").click();
    }

    @Step("Открыть случайную карточку")
    public void openRandomCard(RegistersList registerName) {
        switchTo().window(1);

        // Получаем коллекцию строк в таблице
        ElementsCollection rows = $$(".search-result-table>tbody>tr>td");

        // Генерируем случайный индекс строки
        Random random = new Random();
        int randomRowIndex = random.nextInt(10);

        // Получаем случайную строку по индексу
        SelenideElement randomRow = rows.get(randomRowIndex);
        logger.info("Выбрана случайная строка: {}", randomRow);

        // Получаем коллекцию ячеек в выбранной строке
        ElementsCollection cells = randomRow.$$("td");

        // Проверяем, есть ли ячейки в выбранной строке
        if (cells.isEmpty()) {
            logger.info("В выбранной строке нет ячеек.");
            addAttachment("Ошибка", "Строка не содержит ячеек.");
            return;
        }

        // Генерируем случайный индекс ячейки
        int randomCellIndex = random.nextInt(cells.size());

        // Получаем случайную ячейку по индексу
        SelenideElement randomCell = cells.get(randomCellIndex);
        logger.info("Выбрана случайная ячейка: {}", randomCell);

        // Проверяем, содержит ли выбранная ячейка пустую строку ("")
        while (randomCell.getText().isEmpty()) {
            randomRowIndex = random.nextInt(10);
            randomRow = rows.get(randomRowIndex);
            randomCell = randomRow.$$("td").get(randomCellIndex);
            logger.info("Выбрана новая случайная ячейка: {}", randomCell);
        }

        // Получаем ссылку из ячейки
        SelenideElement linkElement = randomCell.$("a");

        // Проверяем, есть ли ссылка в ячейке
        if (!linkElement.exists()) {
            logger.info("Ячейка не содержит ссылку.");
            throw new AssertionError("Ячейка не содержит ссылку.");
        }

        // Получаем атрибут href из ссылки
        String hrefLink = linkElement.getAttribute("href");

        // Проверяем, что атрибут href не равен null
        if (hrefLink == null) {
            logger.info("Ссылка на карточку {} равна null.", registerName);
            throw new AssertionError("Ссылка на карточку " + registerName + " равна null.");
        }

        // Кликаем по ссылке
        linkElement.click();
        logger.info("Кликнуто по ссылке на карточку в реестре {}, ссылка на карточку: {}", registerName, hrefLink);
        addAttachment("Ссылка на карточку " + registerName, hrefLink);
    }

    @Step("Проверить отображение вкладок в карточке")
    public void tableNameColumnNames(HeaderTableAndButtonsMkasdprv[] columnNames) {
        ElementsCollection tds = $$(".tab-container>ul>li");
        for (int i = 3; i < tds.size(); i++) {
            columnNames[i] = HeaderTableAndButtonsMkasdprv.valueOf(tds.get(i).getText());
        }
    }

    @Step("Проверить наличие кнопок")
    public void checkForButtons(HeaderTableAndButtonsMkasdprv[] buttons) {
        ElementsCollection tds = $$(".buttons-container");
        for (int i = 3; i < tds.size(); i++) {
            buttons[i] = HeaderTableAndButtonsMkasdprv.valueOf(tds.get(i).getText());
        }
    }
}
