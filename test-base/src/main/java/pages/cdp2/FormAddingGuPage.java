package pages.cdp2;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import utils.testBase.Cdp2TestBaseForPages;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static config.ConfigHelper.getFormAddingGuUrlCdp2;


public class FormAddingGuPage extends Cdp2TestBaseForPages {

    private static final SelenideElement
            formAddingGuText = $(".bs-text-ex__h3"),
            guNameField = $("input[placeholder='Укажите наименование']"),
            agencyOfGuField = $(byText("Укажите орган")),
            statusOfGuField = $(byText("Укажите статус госуслуги")),
            chooseStatusOfGuField = $(byText("Активен")),
            chooseAgencyOfGuField = $(byText("Правительство Москвы")),
            legalBasisOfGuField = $("textarea[placeholder='Укажите правовые основания']"),
            resultProvisionOfGuField = $("textarea[placeholder='Укажите наименование результата']"),
            requestProvisionApplicantOfGuField = $("textarea[placeholder='Укажите требования']"),
            serviceProvisionPeriodOfGuField = $("input[placeholder='Укажите срок']"),
            requiredListOfDocumentsOfGuField = $("textarea[placeholder='Укажите перечень документов']"),
            amountOfFeeChargedToTheApplicantOfGuField = $("textarea[placeholder='Укажите размер платы']"),
            otherRequirementsOfGuField = $("textarea[placeholder='Укажите иные требования']"),
            codeOfGuField = $x("//h5[contains(text(), 'Код госуслуги')]" +
                    "/ancestor::div[contains(@class, 'justify-content-between')]//input[@placeholder='Введите значение']"),
            shortNameOfGuField = $x("//h5[contains(text(), 'Краткое наименование')]" +
                    "/ancestor::div[contains(@class, 'justify-content-between')]//input[@placeholder='Введите значение']"),
            shortNameForGenerateAppNumberOfGuField = $x("//h5[contains(text(), 'Краткое наименование для формирования номера заявления')]" +
                    "/ancestor::div[contains(@class, 'justify-content-between')]//input[@placeholder='Введите значение']"),
            additionalInformationFormOfGuField = $x("//h5[contains(text(), 'Код формы дополнительных сведений')]" +
                    "/ancestor::div[contains(@class, 'justify-content-between')]//input[@placeholder='Введите значение']"),
            selectorOfGu = $("a.selector-parameters-item__value.selector-parameters-combo__value"),
            buttonOfSelectorOfGu = $("div.parameters__item"),
            searchFieldOfGu = $("input.selector-parameters__search"),
            guSelector = $("div.selector-parameters__body"),
            selectPreCreateGu = $("div[title='Автогосуслуга']"),
            addOrChangeButton = $(byText("Добавить/изменить")),
            addNewElementInListOfGroundsForRefusalAcceptDocumentsOfGuField = $("button.btn-type-text"),
            newElementInListOfGroundsForRefusalAcceptDocumentsOfGuField = $("div[title='Новый элемент']"),
            editWindowOfNewElementInListOfGroundsForRefusalAcceptDocumentsOfGuField = $("bsc-ui-agcell-editor.cellEditorComponent textarea.ng-star-inserted"),
            circleApplicantsOfGuField = $("textarea[placeholder='Укажите круг заявителей']");
    static String valueOfbasisOfGuField;
    static String valueOfResultProvision;
    static String valueOfCircleOfApplicants;
    static String valueOfRequestProvisionApplicant;
    static String valueOfListOfGroundsForRefusalAcceptDocuments;
    static String valueOfShortNameForGenerateAppNumberOfGu;
    static String valueOfAdditionalInformationFormOfGu;
    static String valueOfCodeOfGuField;
    static String valueOfShortNameOfGuField;
    static String valueOfAmountOfFeeChargedToTheApplicant;
    static String valueOfOtherRequirements;
    static String valueOfServiceProvisionPeriod;
    static String valueOfRequiredListOfDocuments;


    @Step("Открыть страницу \"Добавление/изменение ГУ\"")
    public FormAddingGuPage openFormAddingGuPage() {
        open(getFormAddingGuUrlCdp2());
        return this;
    }

    @Step("Проверить название заголовка формы 'Добавление/изменение ГУ'")
    public FormAddingGuPage shouldVisibleFormAddingGu() {
        formAddingGuText.shouldHave(text("Добавление/изменение ГУ"));
        return this;
    }

    @Step("Ввести в поле \"Наименование государственной услуги\" наименование \"Госуслуга для автотестов\"")
    public FormAddingGuPage enterNameGu() {
        guNameField.setValue(valuesOfGu.getNameGu());
        return this;
    }

    @Step("Выбрать в поле \"Наименование органа, предоставляющего государственную услугу\" значение \"Правительство Москвы\"")
    public FormAddingGuPage enterAgencyOfGuField() {
        agencyOfGuField.click();
        chooseAgencyOfGuField.click();
        return this;
    }

    @Step("Ввести в поле \"Правовые основания для предоставления государственной услуги\" тестовое значение")
    public FormAddingGuPage enterLegalBasisOfGuField() {
        valueOfbasisOfGuField = valuesOfGu.getBasisOfGuField();
        legalBasisOfGuField.setValue(valueOfbasisOfGuField);
        return this;
    }

    @Step("Ввести в поле \"Результат предоставления государственной услуги\" тестовое значение")
    public FormAddingGuPage enterResultProvisionOfGuField() {
        valueOfResultProvision = valuesOfGu.getResultProvision();
        resultProvisionOfGuField.setValue(valueOfResultProvision);
        return this;
    }

    @Step("Ввести в поле \"Круг заявителей\" тестовое значение")
    public FormAddingGuPage enterCircleOfApplicants() {
        valueOfCircleOfApplicants = valuesOfGu.getCircleOfApplicants();
        circleApplicantsOfGuField.setValue(valueOfCircleOfApplicants);
        return this;
    }

    @Step("Ввести в поле \"Требование предоставления заявителю государственной услуги\" тестовое значение")
    public FormAddingGuPage enterRequestProvisionApplicant() {
        valueOfRequestProvisionApplicant = valuesOfGu.getRequestProvisionApplicant();
        requestProvisionApplicantOfGuField.setValue(valueOfRequestProvisionApplicant);
        return this;
    }

    @Step("Добавить в поле \"Перечень оснований для отказа в приеме документов, необходимых для предоставления государственной услуги\" тестовую причину")
    public FormAddingGuPage enterListOfGroundsForRefusalAcceptDocuments() {
        addNewElementInListOfGroundsForRefusalAcceptDocumentsOfGuField.click();
        newElementInListOfGroundsForRefusalAcceptDocumentsOfGuField.shouldBe(visible).doubleClick();
        valueOfListOfGroundsForRefusalAcceptDocuments = valuesOfGu.getListOfGrounds();
        editWindowOfNewElementInListOfGroundsForRefusalAcceptDocumentsOfGuField.setValue(valueOfListOfGroundsForRefusalAcceptDocuments).pressEnter();
        return this;
    }

    @Step("Ввести в поле \"Код госуслуги\" тестовое значение")
    public FormAddingGuPage enterCodeOfGu() {
        valueOfCodeOfGuField = valuesOfGu.getCodeOfGu();
        codeOfGuField.setValue(valueOfCodeOfGuField);
        return this;
    }

    @Step("Ввести в поле \"Краткое наименование\" тестовое значение")
    public FormAddingGuPage enterShortNameOfGu() {
        valueOfShortNameOfGuField = valuesOfGu.getShortNameOfGu();
        shortNameOfGuField.setValue(valueOfShortNameOfGuField);
        return this;
    }

    @Step("Ввести в поле \"Краткое наименование для формирования номера заявления\" тестовое значение")
    public FormAddingGuPage enterShortNameForGenerateAppNumberOfGu() {
        valueOfShortNameForGenerateAppNumberOfGu = valuesOfGu.getShortNameForGenerateAppNumberOfGu();
        shortNameForGenerateAppNumberOfGuField.setValue(valueOfShortNameForGenerateAppNumberOfGu);
        return this;
    }

    @Step("Ввести в поле \"Код формы дополнительных сведений\" тестовое значение")
    public FormAddingGuPage enterAdditionalInformationFormOfGu() {
        valueOfAdditionalInformationFormOfGu = valuesOfGu.getAdditionalInformationFormOfGu();
        additionalInformationFormOfGuField.setValue(valueOfAdditionalInformationFormOfGu);
        return this;
    }

    @Step("Ввести в поле \"Размер платы, взимаемой с заявителя при предоставлении государственной услуги, и способы ее взимания\" тестовое значение")
    public FormAddingGuPage enterAmountOfFeeChargedToTheApplicant() {
        valueOfAmountOfFeeChargedToTheApplicant = valuesOfGu.getAmountOfFeecharged();
        amountOfFeeChargedToTheApplicantOfGuField.setValue(valueOfAmountOfFeeChargedToTheApplicant);
        return this;
    }

    @Step("Ввести в поле \"Иные требования к предоставлению государственной услуги\" тестовое значение")
    public FormAddingGuPage enterOtherRequirements() {
        valueOfOtherRequirements = valuesOfGu.getOtherRequirements();
        otherRequirementsOfGuField.setValue(valueOfOtherRequirements);
        return this;
    }

    @Step("Ввести в поле \"Срок предоставления государственной услуги\" срок в днях")
    public FormAddingGuPage enterServiceProvisionPeriod() {
        valueOfServiceProvisionPeriod = valuesOfGu.getServiceProvisionPeriod();
        serviceProvisionPeriodOfGuField.setValue(valueOfServiceProvisionPeriod);
        return this;
    }

    @Step("Ввести в поле \"Перечень документов, необходимых для предоставления государственной услуги\" тестовое значение")
    public FormAddingGuPage enterRequiredListOfDocuments() {
        valueOfRequiredListOfDocuments = valuesOfGu.getRequiredListOfDocuments();
        requiredListOfDocumentsOfGuField.setValue(valueOfRequiredListOfDocuments);
        return this;
    }

    @Step("Выбрать в поле \"Статус госуслуги\" значение \"Активен\"")
    public FormAddingGuPage enterStatusOfGuField() {
        statusOfGuField.click();
        chooseStatusOfGuField.click();
        return this;
    }

    @Step("Нажать на кнопку \"Добавить/изменить\" для создания госуслуги")
    public FormAddingGuPage clickAddingChangeGuButton() {
        sleep(2000);
        addOrChangeButton.click();
        return this;
    }

    @Step("Заполнение полей и создание госуслуги \"Госуслуга для автотестов\" на форме \"Добавление/изменение ГУ\"")
    public FormAddingGuPage createTestGu() {
        enterNameGu()
                .enterAgencyOfGuField()
                .enterLegalBasisOfGuField()
                .enterResultProvisionOfGuField()
                .enterCircleOfApplicants()
                .enterRequestProvisionApplicant()
                .enterServiceProvisionPeriod()
                .enterRequiredListOfDocuments()
                .enterAmountOfFeeChargedToTheApplicant()
                .enterOtherRequirements()
                .enterStatusOfGuField()
                .enterCodeOfGu()
                .enterShortNameOfGu()
                .enterShortNameForGenerateAppNumberOfGu()
                .enterAdditionalInformationFormOfGu()
                .enterListOfGroundsForRefusalAcceptDocuments()
                .clickAddingChangeGuButton();
        return this;
    }

    @Step("Проверить создание госуслуги \"Госуслуга для автотестов\" на форме \"Добавление/изменение ГУ\"")
    public FormAddingGuPage checkOfCreateGu() {
        selectorOfGu
                .shouldHave(text("Госуслуга для автотестов"))
                .shouldBe(visible);
        sleep(1500);
        return this;
    }

    @Step("Проверить выбор госуслуги '{guName}' на форме \"Добавление/изменение ГУ\"")
    public FormAddingGuPage checkSelectionOfCreateGu(String guName) {
        selectorOfGu
                .shouldHave(text(guName))
                .shouldBe(visible);
        sleep(1500);
        return this;
    }

    @Step("Получение списка наименований госуслуг в справочнике DICT_GU и проверка на добавление в справочник созданной госуслуги")
    public FormAddingGuPage getListOfNameGuInDictionary(int httpStatusCode, String guName) {
        navigatorCdp2Steps
                .getListOfNameGuInDictionary(httpStatusCode, guName);
        return this;
    }

    @Step("Выбрать в выпадающем списке созданную госуслугу '{guName}' на форме \"Добавление/изменение ГУ\"")
    public FormAddingGuPage chooseOfCreatedGu(String guName) {
        buttonOfSelectorOfGu.click();
        searchFieldOfGu.setValue(guName);
        guSelector.$("div[title='"+guName+"']").click();
        return this;
    }

    @Step("Редактирование полей созданной госуслуги '{guName}' на форме \"Добавление/изменение ГУ\"")
    public FormAddingGuPage changeOfCreatedGuFields(String guName) {
        enterLegalBasisOfGuField()
                .enterCircleOfApplicants()
                .clickAddingChangeGuButton()
                .checkSelectionOfCreateGu(guName);
        return this;
    }

}
