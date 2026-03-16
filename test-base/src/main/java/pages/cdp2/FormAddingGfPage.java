package pages.cdp2;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import utils.testBase.Cdp2TestBaseForPages;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static config.ConfigHelper.getFormAddingGfUrlCdp2;

public class FormAddingGfPage extends Cdp2TestBaseForPages {

    private static final SelenideElement

            formAddingGfText = $(".bs-text-ex__h3"),
            gfNameField = $("input[placeholder='Укажите наименование']"),
            agencyOfGfField = $(byText("Укажите орган")),
            statusOfGfField = $(byText("Укажите статус")),
            chooseStatusOfGfField = $(byText("Активен")),
            chooseAgencyOfGfField = $(byText("Правительство Москвы")),
            listOfRegulatoryLegalActsOfGfField = $("textarea[placeholder='Укажите перечень']"),
            resultExecutionOfGfField = $("textarea[placeholder='Укажите результат']"),
            buttonOfSelectorOfGf = $("div.parameters__item bsc-ui-tree-combo"),
            objectsInRelationToWhichStateFunctionsOfGfField = $("textarea[placeholder='Укажите объекты']"),
            subjectOfStateFunction = $("textarea[placeholder='Укажите предмет']"),
            searchFieldOfGf = $("input.selector-parameters__search"),
            gfSelector = $("div.selector-parameters__body"),
            selectorOfGf = $("a.selector-parameters-item__value.selector-parameters-combo__value"),
            selectCreateGf = $("div[title='Госфункция для автотестов']"),
            addOrChangeButton = $(byText("Добавить/изменить"));
    static String valueOfListOfRegulatoryLegalActs;
    static String valueOfResultExecution;
    static String valueOfObjectsInRelationToWhichStateFunctions;
    static String valueOfSubjectOfStateFunction;


    @Step("Открыть страницу \"Добавление/изменение ГФ\"")
    public FormAddingGfPage openFormAddingGfPage() {
        open(getFormAddingGfUrlCdp2());
        return this;
    }

    @Step("Проверить название заголовка формы 'Добавление/изменение ГФ'")
    public FormAddingGfPage shouldVisibleFormAddingGf() {
        formAddingGfText.shouldHave(text("Добавление/изменение ГФ"));
        return this;
    }

    @Step("Ввести в поле \"Наименование государственной (муниципальной) функции\" наименование \"Госфункция для автотестов\"")
    public FormAddingGfPage enterNameGf() {
        gfNameField.setValue(valuesOfGf.getNameGf());
        return this;
    }

    @Step("Выбрать в поле \"Наименование органа, исполняющего государственную (муниципальную) функцию\" значение \"Правительство Москвы\"")
    public FormAddingGfPage enterAgencyOfGfField() {
        agencyOfGfField.click();
        chooseAgencyOfGfField.click();
        return this;
    }

    @Step("Ввести в поле \"Перечень нормативных правовых актов, регулирующих исполнение государственной (муниципальную) функции\" тестовое значение")
    public FormAddingGfPage enterListOfRegulatoryLegalActsOfGfField() {
        valueOfListOfRegulatoryLegalActs = valuesOfGf.getListOfRegulatoryLegalActs();
        listOfRegulatoryLegalActsOfGfField.setValue(valueOfListOfRegulatoryLegalActs);
        return this;
    }

    @Step("Ввести в поле \"Описание результата исполнения государственной (муниципальной) функции\" тестовое значение")
    public FormAddingGfPage enterResultExecutionOfGfField() {
        valueOfResultExecution = valuesOfGf.getResultExecution();
        resultExecutionOfGfField.setValue(valueOfResultExecution);
        return this;
    }

    @Step("Ввести в поле \"Объекты в отношении которых применяются государственные (муниципальные) функции\" тестовое значение")
    public FormAddingGfPage enterObjectsInRelationToWhichStateFunctions() {
        valueOfObjectsInRelationToWhichStateFunctions = valuesOfGf.getObjectsInRelationToWhichStateFunctions();
        objectsInRelationToWhichStateFunctionsOfGfField.setValue(valueOfObjectsInRelationToWhichStateFunctions);
        return this;
    }

    @Step("Ввести в поле \"Предмет государственной (муниципальной) функции\" тестовое значение")
    public FormAddingGfPage enterSubjectOfStateFunction() {
        valueOfSubjectOfStateFunction = valuesOfGf.getSubjectOfStateFunction();
        subjectOfStateFunction.setValue(valueOfSubjectOfStateFunction);
        return this;
    }

    @Step("Выбрать в поле \"Статус госфункции\" значение \"Активен\"")
    public FormAddingGfPage setActiveStatusOfGfField() {
        statusOfGfField.click();
        chooseStatusOfGfField.click();
        return this;
    }

    @Step("Нажать на кнопку \"Добавить/изменить\" для создания госфункции")
    public FormAddingGfPage clickAddingChangeGfButton() {
        addOrChangeButton.click();
        return this;
    }

    @Step("Заполнение полей и создание госфункции \"Госфункция для автотестов\" на форме \"Добавление/изменение ГФ\"")
    public FormAddingGfPage createTestGf() {
        enterNameGf()
                .enterAgencyOfGfField()
                .enterListOfRegulatoryLegalActsOfGfField()
                .enterResultExecutionOfGfField()
                .enterObjectsInRelationToWhichStateFunctions()
                .enterSubjectOfStateFunction()
                .setActiveStatusOfGfField()
                .clickAddingChangeGfButton();
        return this;
    }

    @Step("Проверить создание госфункции \"Госфункция для автотестов\" на форме \"Добавление/изменение ГФ\"")
    public FormAddingGfPage checkOfCreateGf() {
        selectorOfGf
                .shouldHave(text("Госфункция для автотестов"))
                .shouldBe(visible);
        sleep(1500);
        return this;
    }

    @Step("Проверить выбор госуслуги '{gfName}' на форме \"Добавление/изменение ГУ\"")
    public FormAddingGfPage checkSelectionOfCreateGf(String gfName) {
        selectorOfGf
                .shouldHave(text(gfName))
                .shouldBe(visible);
        sleep(1500);
        return this;
    }

    @Step("Получение списка наименований госфункций в справочнике DICT_GF и проверка на добавление в справочник созданной госфункции")
    public FormAddingGfPage getListOfNameGfInDictionary(int httpStatusCode, String gfName) {
        navigatorCdp2Steps
                .getListOfNameGfInDictionary(httpStatusCode, gfName);
        return this;
    }

    @Step("Выбрать в выпадающем списке созданную госфункции '{gfName}' на форме \"Добавление/изменение ГФ\"")
    public FormAddingGfPage chooseOfCreatedGf(String gfName) {
        buttonOfSelectorOfGf.click();
        searchFieldOfGf.setValue(gfName);
        gfSelector.$("div[title='"+gfName+"']").click();
        return this;
    }

    @Step("Редактирование полей созданной госфункции '{gfName}' на форме \"Добавление/изменение ГУ\"")
    public FormAddingGfPage changeOfCreatedGfFields(String gfName) {
        enterListOfRegulatoryLegalActsOfGfField()
                .enterObjectsInRelationToWhichStateFunctions()
                .clickAddingChangeGfButton()
                .checkSelectionOfCreateGf(gfName);
        return this;
    }
}
