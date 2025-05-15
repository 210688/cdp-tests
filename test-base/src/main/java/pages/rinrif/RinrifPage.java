package pages.rinrif;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import data.enums.HeaderTableRinRif;
import data.enums.RegistersList;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import static java.lang.String.valueOf;

import java.util.List;
import java.util.Random;

import static com.codeborne.selenide.CollectionCondition.*;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.*;
import static helpers.AllureAttachments.attachScreenshot;
import static io.qameta.allure.Allure.addAttachment;
import static io.qameta.allure.Allure.step;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Описание реестров RinRif.
 */

public class RinrifPage {

    private static final Logger logger = LoggerFactory.getLogger(RinrifPage.class);

    private final SelenideElement
            searchForm = $("input.form-control"),
            registryCardsTable = $("table.search-result-table tr"),
            heading = $("span[class='ng-star-inserted']");


    private final ElementsCollection
            headersCard = $$(".tab-container li"),
            resultsAllCardsInRegistry = $$(".search-result-table > tbody > tr"),
            headingTableInRegistry = $$(".search-result-table th"),
            cardSearchResultTable = $$(".search-result-table"),
            checkingTableHeaders = registryCardsTable.$$("th");


    private void switchToWindow() {
        switchTo().window(1);
    }

    private void attachScreenshotCard(RegistersList registerName) {
        attachScreenshot("Скриншот карточки" + " " + registerName.value());
    }

    @Step("Проверить наличие карточек в реестре {registerName}")
    public boolean checkPresenceCardInRegistry(RegistersList registerName) {
        switchToWindow();

        boolean isCardsPresent = !resultsAllCardsInRegistry.isEmpty() &&
                !resultsAllCardsInRegistry
                        .get(0)
                        .text()
                        .contains("Ничего не найдено");

        attachScreenshot((isCardsPresent ? "Наличие" : "Отсутствие") +
                " карточек в реестре" + " " + registerName.value());

        if (isCardsPresent) {
            resultsAllCardsInRegistry.shouldHave(sizeGreaterThan(0));
        }

        return isCardsPresent;
    }

    @Step("Проверить заполненность данными в карточке")
    public void checkInformationTheTab() {
        $(".description").shouldBe(visible);
        addAttachment("Карточка", "Данные в карточке");
    }

    private void headersInCard(List<String> expectedHeaders) {
        String headers = String.join(", ", expectedHeaders);
        headersCard.shouldHave(texts(expectedHeaders));
    }


    @Step("Доступность поиска карточки в реестре")
    public void searchToCardInRegistry() {
        switchToWindow();
        resultsAllCardsInRegistry.shouldHave(sizeGreaterThan(0));
        SelenideElement cardLinkElement = resultsAllCardsInRegistry.find(text("ЕНО"));
        String originalText = cardLinkElement.getText();
        int startIndex = originalText.indexOf("ЕНО") + 4;
        String enoNumber = originalText.substring(startIndex);
        searchForm.val(enoNumber).pressEnter();
        cardSearchResultTable.find(visible).shouldHave(text(enoNumber));
    }

    @Step("Переход в карточку реестра {registerName}")
    //TODO пока оставим, но уйдем в сторону рандомного выбора из пула карточек
    public void goToRegistryCard(RegistersList registerName) {
        switchToWindow();
        SelenideElement cardLinkElement = resultsAllCardsInRegistry.first().$$("td").get(0).$("a");
        String linkName = cardLinkElement.getAttribute("href");
        cardLinkElement.click();
        assert linkName != null;
        addAttachment("Ссылка на карточку " + registerName, linkName);
    }

    /**
     * Метод для перехода к случайной карточке в реестре.
     *
     * @param registerName Имя реестра, для которого нужно открыть случайную карточку.
     */
    @Step("Перейти в случайную  карточку реестра {registerName}")
    public void goToInRandomCardInRegistry(RegistersList registerName) {
        // Переключаемся на окно с индексом 1
        switchTo().window(1);

        // Получаем коллекцию строк в таблице
        ElementsCollection rows = $$(".table > tbody > tr");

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

    @Step("Доступность заголовков {list} и наличие данных в карточке {registerName}")
    public void checkAvailabilityHeadersInCard(RegistersList registerName, List<String> list) {
        switchToWindow();
        headersInCard(list);
        attachScreenshotCard(registerName);
    }

    @Step("Реестр содержит хотя бы одну карточку, отображаются заголовки таблицы {list}")
    public void registryContainsCardsHeadersCheck(RegistersList registerName, List<String> list) {
        switchToWindow();
        verifyTableFieldDataSize();
        verifyTableHeadersMatchExpected(list);
        heading.shouldHave(text(valueOf(registerName))).should(visible);
        attachScreenshotCard(registerName);
    }

    private void verifyTableHeadersMatchExpected(List<String> expectedHeaders) {
        String table = String.join(", ", expectedHeaders);
        checkingTableHeaders.shouldHave(textsInAnyOrder(expectedHeaders));
    }

    private void verifyTableFieldDataSize() {
        resultsAllCardsInRegistry.shouldHave(sizeGreaterThan(1));
    }


    @Step("В карточке отображается вкладка с таблицей документов")
    public void checkDataTabsDocuments() {
        $x("//span[contains(text(),'Документы')]").should(visible).click();
        $$(".table-bordered").find(text("Печатное представление заявки на оказание ГУ")).should(visible);
        attachScreenshot("Вкладка документы");
    }

    public ElementsCollection getTableHeaders() {
        return checkingTableHeaders;
    }

    /**
     * Метод проверки заголовков в карточках ринриф, который проверят,
     * что каждый заголовок соответствует своему значению
     * (Пример:Заголовок Дело, находится на 2 позиции, а не на 1.)
     * <p>
     * /**
     * Получить заголовки таблицы в карточке.
     *
     * @return Коллекция элементов заголовков.
     */
    private ElementsCollection getHeaderTableCard() {
        return headersCard;
    }

    /**
     * Проверка соответствия заголовка колонки ожидаемому значению.
     *
     * @param expectedCardHeader Ожидаемый заголовок колонки.
     * @param index              Индекс колонки.
     */
    public void checkColumnCardHeader(HeaderTableRinRif expectedCardHeader, int index) {
        ElementsCollection headers = getHeaderTableCard();
        String actualCardHeader = headers.get(index).getText();

        String errorMessage = String.format("Значение заголовка с индексом %d не соответствует ожидаемому. Ожидаемый: %s, Фактический: %s",
                index, expectedCardHeader.getValue(), actualCardHeader);

        step("Проверить, что заголовок '" + expectedCardHeader.getValue() + "' соответствует ожидаемому. Фактическое значение: "
                + actualCardHeader, () -> {
            assertEquals(expectedCardHeader.getValue(), actualCardHeader, errorMessage);
        });
    }

    /**
     * Проверить заголовки в карточке.
     *
     * @param headers Массив ожидаемых заголовков.
     */
    public void checkHeaderTableInCard(HeaderTableRinRif[] headers) {
        step("Проверить заголовки в карточке", () -> {
            for (int i = 0; i < headers.length; i++) {
                checkColumnCardHeader(headers[i], i);
            }
        });
    }

    /**
     * Метод проверки заголовков в реестрах ринриф, который проверят,
     * что каждый заголовок соответствует своему значению
     * (Пример:Заголовок Дело, находится на 2 позиции, а не на 1.)
     *
     * @return headingTableInRegistry - получение заголовков в реестре
     * @checkColumnHeaderInRegistry - соответствие заголовка колонки ожидаемому значению
     * @checkHeaderInRegistry - Проверка заголовков
     */
    private ElementsCollection getHeadingTableInRegistry() {
        switchToWindow();
        return headingTableInRegistry;
    }

    public void checkColumnHeaderInRegistry(HeaderTableRinRif expectedRegistryHeader, int index) {
        ElementsCollection headers = getHeadingTableInRegistry();
        String actualCardHeader = headers.get(index).getText();

        String errorMessage = String.format("Значение заголовка с индексом %d не соответствует ожидаемому. Ожидаемый: %s, Фактический: %s",
                index, expectedRegistryHeader.getValue(), actualCardHeader);

        step("Проверить, что заголовок '" + expectedRegistryHeader.getValue() + "' соответствует ожидаемому. Фактическое значение: "
                + actualCardHeader, () -> {
            assertEquals(expectedRegistryHeader.getValue(), actualCardHeader, errorMessage);
        });
    }

    public void checkHeaderTableInRegistry(HeaderTableRinRif[] headers) {
        step("Проверить заголовки в реестре", () -> {
            for (int i = 0; i < headers.length; i++) {
                checkColumnHeaderInRegistry(headers[i], i);
            }
        });
    }
}
