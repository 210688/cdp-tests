package pages.oasi;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import data.enums.HeaderTableOasi;
import data.enums.RegistersList;
import helpers.AllureAttachments;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Random;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.CollectionCondition.textsInAnyOrder;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.switchTo;
import static data.enums.RegistersList.AEROFOTO;
import static helpers.AllureAttachments.attachScreenshot;
import static io.qameta.allure.Allure.addAttachment;

public class OasiPage {
    private static final Logger logger = LoggerFactory.getLogger(OasiPage.class);
    private final ElementsCollection tableHeaders = $$("table th");
    private final ElementsCollection tableFieldData = $$(".table-striped");
    private final ElementsCollection searchResultTable = $$("table.search-result-table tr");
    private final SelenideElement link = searchResultTable.get(2).$$("td").get(1).$("a");
    private final ElementsCollection checkingThePresenceOfCardsInTheRegistry =
            $$(".search-result-table>tbody>tr");
    private final ElementsCollection availabilityOfCardsInTheRegistry = $$(".search-result-table>tbody>tr");
    private final ElementsCollection checkHeaderTableInCard = $$(".nav.nav-tabs>li");

    private void switchToWindow() {
        switchTo().window(1);
    }

    @Step("Проверить наполненность карточки")
    public void goToCardDrone() {
        switchToWindow();
        String linkName = link.getAttribute("href");
        link.click();
        assert linkName != null;
        Allure.addAttachment("Ссылка на карточку", linkName);
        attachScreenshot("Карточка реестра" + AEROFOTO);
    }


    @Step("Проверить, что в реестре {registerName} есть данные и присутствуют колонки таблицы {list}")
    public void checkFilter(String registerName, List<String> list) {
        String table = String.join(", ", list);
        tableHeaders.filter(visible).shouldHave(textsInAnyOrder(list));
        attachScreenshot("Скриншот реестра" + " " + registerName);
        tableFieldData.shouldHave(sizeGreaterThan(0));
    }

    @Step("Проверка отображения колонок в таблице реестра АПГР")
    public OasiPage tableContainingColumnNames(HeaderTableOasi[] columnNames) {
        ElementsCollection tds = $$(".table-hover tr");
        for (int i = 8; i < tds.size(); i++) {
            columnNames[i] = HeaderTableOasi.valueOf(tds.get(i).getText());
        }
        return this;

    }

    @Step("Проверка наличия карточек в реестре Апгр")
    public void checkingThePresenceOfCardsInTheRegistry() {
        checkingThePresenceOfCardsInTheRegistry.shouldHave(sizeGreaterThan(1));

    }

    @Step("Проверка отображения вкладок в форме")
    public OasiPage checkingTheDisplayOfColumnsInTheForm(HeaderTableOasi[] columnNames) {
        ElementsCollection ths = $$(".dx-popup-title > table");
        for (int i = 5; i < ths.size(); i++) {
            columnNames[i] = HeaderTableOasi.valueOf(ths.get(i).getText());
        }
        return this;
    }

    @Step("Проверка наличия карточек в реестрах ДПХ")
    public OasiPage availabilityOfCardsInTheRegistry() {
        switchTo().window(1);
        availabilityOfCardsInTheRegistry.shouldHave(sizeGreaterThan(1));
        return this;
    }

    @Step("Перейти в случайную  карточку реестра ДПХ.Документы {registerName}")
    public void goToInRandomCardInRegistry(RegistersList registerName) {
        // Переключаемся на окно с индексом 1
        switchTo().window(1);
        // Получаем коллекцию строк в таблице
        ElementsCollection rows = $$(".search-result-table>tbody>tr");
        // Генерируем случайный индекс строки
        Random random = new Random();
        int randomRowIndex = random.nextInt(10);
        // Получаем случайную строку по индексу
        SelenideElement randomRow = rows.get(randomRowIndex);
        logger.info("Выбрана случайная строка: {}", randomRow);
        // Получаем коллекцию ячеек в выбранной строке
        ElementsCollection cells = randomRow.$$("tr");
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
            randomCell = randomRow.$$("tr").get(randomCellIndex);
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

    @Step("Проверить заголовки в карточке")
    public void checkHeaderTableInCard(HeaderTableOasi[] expectedHeadingsInTheCard) {
        //   checkHeaderTableInCard.shouldHave(texts(String.valueOf(expectedHeadingsInTheCard)));
        for (int i = 4; i < expectedHeadingsInTheCard.length; i++) {
            checkHeaderTableInCard.get(i)
                    .shouldHave(text(String.valueOf(expectedHeadingsInTheCard[i])));
        }
    }

    @Step("Проверка отображения колонок в таблице реестра АПГР")
    public OasiPage presenceOfTabsInTheTable(HeaderTableOasi[] expectedTabs) {
        ElementsCollection tds = $$(".table-hover tr");
        for (int i = 7; i < tds.size(); i++) {
            expectedTabs[i] = HeaderTableOasi.valueOf(tds.get(i).getText());
        }
        return this;
    }
}
















