package pages.mka;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import config.ConfigHelper;
import data.enums.HeaderTableAndButtonsMkapmii;
import data.enums.RegistersList;
import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.FileUtils;

import java.io.IOException;
import java.util.Random;

import static authorization.spec.AuthSpec.givenServiceUser;
import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.addAttachment;
import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;

public class MkapmiiPage {
    private static final Logger logger = LoggerFactory.getLogger(MkapmiiPage.class);
    private final ElementsCollection checkHeaderTableInCard = $$(".nav.nav-tabs");

    @Step("В поле «Принять решение по заявлению» выбрать радиобаттон «Отказать в приеме документов»")
    public void selectRefuseDocsRadioButton() {
        sleep(300);
        $("input[ng-reflect-value=NEGATIVE_DOC_REFUSED]").shouldNotHave(attribute("[disabled]")).click();
        $(byText("Сформировать файл решения")).shouldBe(visible);
    }

    public void selectTakeToWorkRadioButton() {
        step("В поле «Принять решение по заявлению» выбрать радиобаттон «Принять в работу»", () -> {
            sleep(500);
            $("input[ng-reflect-value=POSITIVE]").shouldNotHave(attribute("[disabled]")).click();
            $(byText("Сформировать файл решения")).shouldNotBe(visible);
        });
    }

    public void addRefuseReason() {
        step("Нажать кнопку добавления причины отказа", () ->
                $(".fas.fa-plus").click());
    }

    public void deleteRefuseReason() {
        step("Нажать кнопку удаления причины отказа", () ->
                $(".fas.fa-minus").click());
    }

    public void selectReason() {
        step("В поле «Причина отказа» выбрать причину из выпадающего списка", () -> {
            $("[placeholder=Причина]").click();
            $("ng-dropdown-panel").$(".ng-option").click();
        });
    }

    public void createDecisionFile() {
        step("Нажать на кнопку «Сформировать файл решения»", () -> {
            $("button.btn-file-generation").click();
            $$(".toast-message").findBy(text("Заключение успешно сформировано!")).shouldBe(visible);
        });
    }

    public void createDecisionFile(String error) {
        step("Нажать на кнопку «Сформировать файл решения»", () ->
                $("button.btn-file-generation").click());
        step("Проверить, что всплывает алерт с ошибкой с указанием" +
                " на отсутствие причины отказа " + error, () -> {
            $$(".toast-message").findBy(text(error)).shouldBe(visible);
        });
    }

    public void addRefuseComment(String commentText) {
        step("В поле «Комментарий» ввести произвольное текстовое значение", () -> {
            $("textarea.form-control").setValue(commentText);
        });
    }

    @Step("Проверить выпадающий список причины отказа")
    public void otkaz() {
        $("[placeholder=Причина]").click();
        $$(".ng-dropdown-panel-items").shouldHave(sizeGreaterThan(0));
    }

    @Step("Создать заявление по API")
    public void createTask(String name) throws IOException {
        String requestMessage = FileUtils.readStringFromFile("src/test/resources/files_for_tests/mkapmii/mkapmii_request.xml");
        //requestMessage = requestMessage.replace("{STREET}", name);
        //requestMessage = requestMessage.replace("{STREET}", name);

        /*    PguMockRequest request = new PguMockRequest();
            request.setId(0);
            request.setMessage(requestMessage);
            request.setMessageType("string");*/
        given()
                .baseUri(ConfigHelper.getApplicationUrl())
                .header("Authorization", "Bearer " + givenServiceUser())
                .contentType(ContentType.JSON)
                .body(requestMessage)
                .when()
                .post("app/mkapmii/order/pgu/pgu_mock_request")
                .then()
                .statusCode(200);
    }

    @Step("Перейти в случайную  карточку реестра {registerName}")
    public void goToInRandomCardInRegistry(RegistersList registerName) {
        // Переключаемся на окно с индексом 1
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

    @Step("Проверить заголовки в карточке")
    public void checkHeaderTableInCard(HeaderTableAndButtonsMkapmii[] expectedHeadingsInTheCard) {
        //   checkHeaderTableInCard.shouldHave(texts(String.valueOf(expectedHeadingsInTheCard)));
        for (int i = 7; i < expectedHeadingsInTheCard.length; i++) {
            checkHeaderTableInCard.get(i)
                    .shouldHave(text(String.valueOf(expectedHeadingsInTheCard[i])));
        }
    }

    @Step("Проверка отображения колонок в таблице реестра \"Реестр оказания услуги по размещению инженерных" +
            " изысканий\"")
    public void tableNameColumnNames(HeaderTableAndButtonsMkapmii[] columnNames) {
        ElementsCollection tds = $$(".table-striped tr th");
        for (int i = 11; i < tds.size(); i++) {
            columnNames[i] = HeaderTableAndButtonsMkapmii.valueOf(tds.get(i).getText());
        }
    }

    @Step("Проверить наличие кнопок")
    public void checkForButtons(HeaderTableAndButtonsMkapmii[] buttons) {
        ElementsCollection tds = $$(".buttons-container");
        for (int i = 3; i < tds.size(); i++) {
            buttons[i] = HeaderTableAndButtonsMkapmii.valueOf(tds.get(i).getText());
        }
    }
}