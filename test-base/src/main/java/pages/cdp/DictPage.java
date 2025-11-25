package pages.cdp;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import data.enums.Dicts;
import io.qameta.allure.Step;
import models.cdp.dicts.DictionaryData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.time.Duration;
import java.util.List;
import java.util.Random;

import static com.codeborne.selenide.CollectionCondition.*;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byName;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static helpers.AllureAttachments.attachScreenshot;
import static io.qameta.allure.Allure.addAttachment;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;
import static utils.TimeoutProviderForDifferentEnvironments.uiTimeout;

public class DictPage {
    static Logger logger = LoggerFactory.getLogger(DictPage.class);


    private final SelenideElement
            exportDictionary = $(".fa-upload"),
            registryCardsTable = $(".table-hover > thead"),
            searchDictCode = $("input[placeholder='Код']"),
            searchDictName = $("input[placeholder='Наименование']"),
            nickDictionary = $(byName("en")),
            nameDictionary = $(byName("job1")),
            systemName = $(byName("ni")),
            comment = $(byName("ti")),
            addAttributeNick = $(byName("elve")),
            addAttributeName = $(byName("tolv")),
            addDataType = $("option[value='string']"),
            requiredAttribute = $("option[value='1']"),
            createDict = $x("//button[contains(text(),'Создать справочник')]"),
            editDictionary = $(".fa-pencil"),
            buttonCreateElement = $x("//button[contains(text(),'Создать элемент')]"),
            statusDictionary = $x("//option[contains(text(),'Удален')]"),
            statusDictionaryUsed = $x("//option[contains(text(),'Используется')]"),
            setStatusDeleteDictionary = $x("//label[contains(text(),'Удален')]"),
            statusUsed = $x("//label[contains(text(),'Используется')]"),
            navigator = $x("//a[contains(text(),'Тестовый справочник для редактирования')]"),
            sectionCodeField = $("#idCode"),
            saveButton = $(byText("Сохранить")),
            errorMessage = $x("//div[@id='toast-container']"),
            clearSearchButton = $(".fa-ban"),
            fieldsAreCleared = $(byText("2")),
            nameOfTheDirectory = $(byName("job1")),
            nickname = $(byName("elve")),
            nameField = $(byName("tolv")),
            dataType = $(byName("navn1")),
            string = $("option[value='string']"),
            directoryNickname = $(byName("en")),
            typeError = $("#toast-container"),
            groupGrantingAccessField = $("#idGroup"),
            regErrorMessage = $(byText("Не заполнены обязательные поля.")),
            regErrorMessages = $(byText("Не заполнены обязательные поля!")),
            sectionCodeFields = $("#idCode"),
            groupGivingAccessField = $("#idGroup"),
            referenceCode = $(".fa-pencil");

    private final ElementsCollection
            listDictsInTable = $$(".table-hover > tbody > tr > td"),
            listSystemDict = $$(".table-hover > tbody > tr"),
            checkingTableHeaders = registryCardsTable.$("tr").$$("th"),
            formEditDict = $$(".form-horizontal div");
    //referenceCode = $$(".table.table-hover>tbody>tr>td>a");


    private void switchToWindow() {
        switchTo().window(1);
    }

    @Step("Проверить загрузку страницы справочников")
    public DictPage checkDictsPageLoad() {
        $(".table-responsive").shouldBe(visible, longTimeout());
        return this;
    }

    @Step("Проверить наличие системных справочников")
    public void checkListSystemDictionaries() {
        listDictsInTable.shouldHave(sizeGreaterThanOrEqual(1));
        attachScreenshot("Список системных справочников");
    }

    @Step("Проверить доступность системных справочников")
    public void checkAvailabilitySystemDicts() {
        listDictsInTable.shouldHave(sizeGreaterThanOrEqual(1));
        attachScreenshot("Системные справочники");
    }

    public void checkExportDictionary() {

        step("Нажать на кнопку \"Экспорт справочника в JSON файл\"", () -> {
            try {
                File exportedFile = downloadAndCheckFile();
                verifyFileExtension(exportedFile);
            } catch (FileNotFoundException e) {
                handleFileNotFound(e);
            } catch (Exception e) {
                handleUnexpectedError(e);
            }
        });
    }

    private File downloadAndCheckFile() throws FileNotFoundException {
        File exportedFile = exportDictionary.download();
        if (!Files.exists(exportedFile.toPath())) {
            throw new FileNotFoundException("Файл не найден после экспорта.");
        }
        return exportedFile;
    }

    private void verifyFileExtension(File file) {
        step("Проверить, что файл успешно экспортирован и имеет расширение JSON", () -> {
            assertThat(file.getName()).matches(".*_complete\\.json");
        });
    }

    private void handleFileNotFound(FileNotFoundException e) throws FileNotFoundException {
        logger.error("Не удалось найти файл: {}", e.getMessage());
        throw e;
    }

    private void handleUnexpectedError(Exception e) {
        logger.error("Произошла ошибка при экспорте справочника: {}", e.getMessage(), e);
    }


    @Step("Найти справочник \"{dictCode}\" по его коду")
    public DictPage searchDictCode(Dicts dictCode) {
        searchDictCode.val(dictCode.getName());
        return this;
    }

    @Step("Найти справочник \"{dictCode}\" по его коду")
    public DictPage searchDictCode1(String dictCode) {
        searchDictCode.val(dictCode);
        return this;
    }

    @Step("Найти справочник \"{dictName}\" по его наименованию")
    public DictPage searchDictName(Dicts dictName) {
        searchDictName.val(dictName.getName());
        return this;
    }

    @Step("Проверить, что справочник \"{dictName}\" отображается в результатах поиска")
    public DictPage checkSearchDict(Dicts dictName) {
        listSystemDict
                .findBy(text((dictName.getName())))
                .shouldBe(visible, defaultTimeout());
        return this;
    }


    @Step("Проверить, что справочник \"{dictName}\" отображается в результатах и имеет статус 'Удален'")
    public DictPage checkDeleteDictionary(Dicts dictName) {
        listSystemDict.findBy(text(dictName.getName())).should(visible);
        return this;
    }

    @Step("Открыть случайный системный справочник")
    public DictPage goToSystemDict() {
        listSystemDict.shouldHave(sizeGreaterThan(1));
        int randomIndex = new Random().nextInt(7) + 1;
        SelenideElement randomCard = listSystemDict.get(randomIndex).$$("td").get(1).$("a");
        String dictName = randomCard.text();
        String linkName = randomCard.getAttribute("href");
        randomCard.click();
        assert linkName != null;
        addAttachment("Ссылка на системный справочник " + dictName, linkName);
        return this;
    }

    @Step("Открыть справочник \"{dictName}\"")
    public DictPage goToDict(Dicts dictsName) {
        searchDictName.val(dictsName.getName());
        $(byText(dictsName.getName())).click();
        return this;
    }

    @Step("Перейти в справочник {username}")
    public DictPage goToDict(String username) {
        $(byText("Тестовый справочник для редактирования")).click();
        // $(format("a[href*='%s']", username)).click();
        return this;
    }

    @Step("Открыть справочник в режиме редактирования")
    public DictPage goToDictsEdit() {
        referenceCode.click();
        return this;
    }

    @Step("Проверить наличие заголовков \"{list}\" таблицы в справочнике {dictsName}")
    public void checkAvailabilityHeadersDicts(Dicts dictsName, List<String> list) {
        headersInDicts(list);
        attachScreenshotDicts(dictsName);
    }

    private void headersInDicts(List<String> expectedHeaders) {
        String headers = String.join(", ", expectedHeaders);
        checkingTableHeaders.shouldHave(texts(expectedHeaders));
    }

    private void attachScreenshotDicts(Dicts dictsName) {
        attachScreenshot("Скриншот справочника" + " " + dictsName.getName());
    }

    @Step("Нажать на кнопку \"Сохранить\"")
    public DictPage saveButton() {
        $(".btn-primary").shouldBe(visible, defaultTimeout()).click();
        return this;
    }

    @Step("Нажать на кнопку \"Создать справочник\"")
    public DictPage createDictsButton() {
        createDict.click();
        return this;
    }

    @Step("Проверить доступность формы редактирования справочника")
    public DictPage checkFormCreateDictionary() {
        $(".form-horizontal").should(visible);
        return this;
    }

    @Step("Ввести \"{nick}\" в поле для ввода ника справочника")
    public DictPage setNick(String nick) {
        nickDictionary.setValue(nick);
        return this;
    }

    @Step("Ввести \"{name}\" в поле для ввода наименование справочника")
    public DictPage setName(String name) {
        nameDictionary.setValue(name);
        return this;
    }

    @Step("Ввести \"{system}\" в поле для ввода наименование системы")
    public DictPage setSystem(String system) {
        systemName.setValue(system);
        return this;
    }

    @Step("Ввести \"{commented}\" в поле для ввода комментарий")
    public DictPage setComment(String commented) {
        comment.setValue(commented);
        return this;
    }

    @Step("Ввести \"{nick}\" в поле для ввода ник в атрибуты справочника")
    public DictPage setAddAttributeNick(String nick) {
        addAttributeNick.setValue(nick);
        return this;
    }

    @Step("Ввести \"{name}\" в поле для ввода наименование в атрибуты справочника")
    public DictPage setAddAttributeName(String name) {
        addAttributeName.setValue(name);
        return this;
    }

    @Step("Выбрать тип данных для атрибутов справочника")
    public DictPage setDataType() {
        addDataType.click();
        return this;
    }

    @Step("Выбрать опцию \"Обязательно для заполнения\" в выпадающем списке для атрибутов справочника")
    public DictPage setRequiredAttribute() {
        requiredAttribute.click();
        return this;
    }

    @Step("Проверить создание справочника:")
    public DictPage checkSaveDictionary(String dictionary, String nameDictionary, String systemName, String status, String type) {
        searchDictCode.val(dictionary).shouldBe(visible, uiTimeout());
        listDictsInTable.shouldHave(texts(dictionary, nameDictionary, systemName, status, type, " ", " "));
        return this;
    }

    @Step("Нажать на кнопку \"Редактировать\" в справочнике")
    public DictPage editDictionary() {
        referenceCode.click();
        return this;
    }

    @Step("Нажать на кнопку \"Карандаш\" в справочнике")
    public DictPage clickOnThePencilButtonInTheDirectory() {
        editDictionary.click();
        return this;
    }

    @Step("Добавить значение в поле \"Группа дающая доступ\"")
    public DictPage addAValueToTheGroupGivingAccessField() {
        groupGivingAccessField.setValue("text");
        return this;
    }

    @Step("Установить статус \"Удален\" в форме редактирования справочника")
    public DictPage addStatusDeleteDictionary() {
        setStatusDeleteDictionary.click();
        return this;
    }

    @Step("Установить статус \"Используется\" в форме редактирования справочника")
    public DictPage addStatusUsedDictionary() {
        statusUsed.click();
        return this;
    }


    @Step("Установить фильтр на статус \"Удален\" в графе \"Статус\" для доступа к удаленным справочникам")
    public DictPage inputFilterDeleteInStatus() {
        statusDictionary.click();
        return this;
    }

    @Step("Установить фильтр на статус \"Используется\" в графе \"Статус\" для доступа к используемым справочникам")
    public DictPage inputFilterUsedInStatus() {
        statusDictionaryUsed.click();
        return this;
    }


    @Step("Ввести \"Наименование системы\" \"{randomName}\" в форму редактирования справочника")
    public DictPage editSysName(String randomName) {
        systemName.val(randomName);
        return this;
    }

    @Step("Проверить, что отображается новое наименование \"{randomComment}\" после редактирования справочника")
    public void checkEditDictionary(String randomComment) {
        listSystemDict.shouldHave(texts(randomComment));
    }

    public DictPage checkDataDictionary(DictionaryData dictData) {
        ElementsCollection dictElements = formEditDict;
        if (dictElements.size() >= 2) {
            DictionaryData actual = new DictionaryData()
                    .setNameDictionary(dictElements.get(2).getText());
            assertThat(actual.getNameDictionary())
                    .isEqualTo(dictData.getComment());

        }
        return null;
    }


    @Step("Открыть тестовый справочник")
    public DictPage openNavigator() {
        navigator.click();
        return this;
    }

    @Step("Нажать на иконку карандаша для входа в режим редактирования элемента справочника")
    public DictPage changeDataInTheReferenceCode() {
        referenceCode.click();
        return this;
    }

    @Step("Очистить поле для ввода \"Код раздела\"")
    public DictPage clearingTheSectionCodeField() {
        sectionCodeField.clear();
        return this;
    }

    @Step("Добавить значение в поле \"Код раздела\"")
    public DictPage addAValueToTheSectionCodeField() {
        sectionCodeFields.setValue("test");
        return this;
    }

    @Step("Очистить поле \"Группа дающая доступ\"")
    public DictPage clearTheGroupGrantingAccessField() {
        groupGrantingAccessField.val("");
        return this;
    }

    @Step("Проверить, что поле пустое")
    public DictPage GroupGrantingAccessNotField() {
        groupGrantingAccessField.shouldHave(value(""));
        return this;
    }

    @Step("Нажать кнопку \"Сохранить\"")
    public DictPage clickTheSaveButton() {
        saveButton.click();
        return this;
    }

    @Step("Проверить сообщение об ошибке \"Ошибка при обработке запроса\"")
    public void checkTheErrorMessage() {
        errorMessage.shouldHave(text("Ошибка при обработке запроса"));
    }

    @Step("Нажать на кнопку \"Очистить поиск")
    public DictPage clickOnTheClearSearchButton() {
        clearSearchButton.click();
        return this;
    }

    @Step("Проверить, что поля очищены")
    public DictPage checkThatFieldsAreCleared() {
        fieldsAreCleared.shouldBe(visible);
        return this;
    }

    @Step("Нажать на кнопку создать элемент")
    public DictPage createElement() {
        buttonCreateElement.should(visible).click();
        return this;
    }

    @Step("Заполнить поле \"Наименование справочника\"")
    public DictPage fillInTheFieldNameOfTheDirectory(String dictionaryName) {
        nameOfTheDirectory.setValue(dictionaryName);
        return this;
    }

    @Step("Очистить поле \"Наименование справочника\"")
    public DictPage clearFieldNameOfTheDirectory() {
        nameOfTheDirectory.val("");
        return this;
    }

    @Step("Проверить, что в поле \"Ник справочника\" присутствует значение")
    public DictPage checkFillFieldNameofDictionary(String originalNickValue) {
        nickDictionary.shouldNotHave(value(originalNickValue), defaultTimeout());
        return this;
    }

    @Step("Заполнить поле \"Ник\"")
    public DictPage fillInTheNicknameField(String nickDictionary) {
        nickname.setValue(nickDictionary);
        return this;
    }

    @Step("Заполнить поле \"Наименование\"")
    public DictPage fillInTheNameField() {
        nameField.setValue("Код");
        return this;
    }

    @Step("Заполнить поле \"Тип данных\"")
    public DictPage fillInTheDataTypeField() {
        dataType.click();
        string.click();
        return this;
    }

    @Step("Заполнить поле \"Ник справочника\"")
    public DictPage fillInTheDirectoryNicknameField(String nickName) {
        directoryNickname.setValue(nickName);
        return this;
    }

    @Step("Проверить сообщение об ошибке \"TypeErore\"")
    public DictPage checkTheErrorMessageTypeErore() {
        typeError.shouldHave(text("TypeError: Cannot read properties of undefined (reading 'match')"));
        return this;
    }

    @Step("Проверить сообщение: {error}")
    public DictPage checkErrorMessage(String error) {
        typeError.shouldHave(text(error));
        return this;
    }

    @Step("Проверить сообщение: {error}")
    public void checkErrorMessages(String error) {
        typeError.shouldHave(text(error));
    }

    @Step("Проверить сообщение 'Не заполнены обязательные поля'")
    public void checkError() {
        typeError.should(appear).shouldHave(text("Не заполнены обязательные поля."));
    }
}
