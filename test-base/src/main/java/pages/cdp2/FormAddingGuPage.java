package pages.cdp2;

import api.steps.cdp2.NavigatorCdp2Steps;
import com.codeborne.selenide.SelenideElement;

import io.qameta.allure.Step;
import utils.ValuesOfCreatedGuFields;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static config.ConfigHelper.getFormAddingGuUrlCdp2;
import static org.apache.http.HttpStatus.SC_OK;


public class FormAddingGuPage {

    ValuesOfCreatedGuFields values = new ValuesOfCreatedGuFields();
    NavigatorCdp2Steps navigatorCdp2Steps = new NavigatorCdp2Steps();

    private static final SelenideElement
            formAddingGuText = $(".bs-text-ex__h3"),
            guNameField = $("input[placeholder='Укажите наименование']"),
            agencyOfGuField = $(byText("Укажите орган")),
            statusOfGuField = $(byText("Укажите статус госуслуги")),
            chooseStatusOfGuField = $(byText("Активен")),
            filledFieldAgencyOfGu = $("a[text()='Правительство Москвы']"),
            chooseAgencyOfGuField = $(byText("Правительство Москвы")),
            legalBasisOfGuField = $("textarea[placeholder='Укажите правовые основания']"),
            resultProvisionOfGuField = $("textarea[placeholder='Укажите наименование результата']"),
            requestProvisionApplicantOfGuField = $("textarea[placeholder='Укажите требования']"),
            serviceProvisionPeriodOfGuField = $("input[placeholder='Укажите срок']"),
            requiredListOfDocumentsOfGuField = $("textarea[placeholder='Укажите перечень документов']"),
            amountOfFeeChargedToTheApplicantOfGuField = $("textarea[placeholder='Укажите размер платы']"),
            otherRequirementsOfGuField = $("textarea[placeholder='Укажите иные требования']"),
            selectorOfGu = $("a.selector-parameters-item__value.selector-parameters-combo__value"),
            selectCreateGu = $("div[title='Госуслуга для автотестов']"),
            addOrChangeButton = $(byText("Добавить/изменить")),
            listOfGroundsForRefusalAcceptDocumentsOfGuField = $$("textarea[placeholder='Укажите перечень оснований']").first(),
            listOfGroundsForSuspensionOfProvisionOrRefusalPublicServicesOfGuField = $$("textarea[placeholder='Укажите перечень оснований']").last(),
            circleApplicantsOfGuField = $("textarea[placeholder='Укажите круг заявителей']");

    static String valueOfnameOfGu = "Госуслуга для автотестов";
    static String valueOfbasisOfGuField;
    static String valueOfresultProvision;
    static String valueOfCircleOfApplicants;
    static String valueOfRequestProvisionApplicant;
    static String valueOFListOfGroundsForRefusalAcceptDocuments;
    static String valueOFListOfGroundsForSuspensionOfProvisionOrRefusalPublicServices;
    static String valueOFAmountOfFeeChargedToTheApplicant;
    static String valueOFOtherRequirements;
    static String valueOFServiceProvisionPeriod;
    static String valueOFRequiredListOfDocuments;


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
        guNameField.setValue(valueOfnameOfGu);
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
        valueOfbasisOfGuField = values.getBasisOfGuField();
        legalBasisOfGuField.setValue(valueOfbasisOfGuField);
        return this;
    }

    @Step("Ввести в поле \"Результат предоставления государственной услуги\" тестовое значение")
    public FormAddingGuPage enterResultProvisionOfGuField() {
        valueOfresultProvision = values.getResultProvision();
        resultProvisionOfGuField.setValue(valueOfresultProvision);
        return this;
    }

    @Step("Ввести в поле \"Круг заявителей\" тестовое значение")
    public FormAddingGuPage enterCircleOfApplicants() {
        valueOfCircleOfApplicants = values.getCircleOfApplicants();
        circleApplicantsOfGuField.setValue(valueOfCircleOfApplicants);
        return this;
    }

    @Step("Ввести в поле \"Требование предоставления заявителю государственной услуги\" тестовое значение")
    public FormAddingGuPage enterRequestProvisionApplicant() {
        valueOfRequestProvisionApplicant = values.getRequestProvisionApplicant();
        requestProvisionApplicantOfGuField.setValue(valueOfRequestProvisionApplicant);
        return this;
    }

    @Step("Ввести в поле \"Перечень оснований для отказа в приеме документов, необходимых для предоставления государственной услуги\" тестовое значение")
    public FormAddingGuPage enterListOfGroundsForRefusalAcceptDocuments() {
        valueOFListOfGroundsForRefusalAcceptDocuments = values.getListOfGrounds();
        listOfGroundsForRefusalAcceptDocumentsOfGuField.setValue(valueOFListOfGroundsForRefusalAcceptDocuments);
        return this;
    }

    @Step("Ввести в поле \"Перечень оснований для приостановления предоставления государственной услуги или отказа в предоставлении государственной услуги\" тестовое значение")
    public FormAddingGuPage enterListOfGroundsForSuspensionOfProvisionOrRefusalPublicServices() {
        valueOFListOfGroundsForSuspensionOfProvisionOrRefusalPublicServices = values.getListOfGroundsForSuspension();
        listOfGroundsForSuspensionOfProvisionOrRefusalPublicServicesOfGuField.setValue(valueOFListOfGroundsForSuspensionOfProvisionOrRefusalPublicServices);
        return this;
    }

    @Step("Ввести в поле \"Размер платы, взимаемой с заявителя при предоставлении государственной услуги, и способы ее взимания\" тестовое значение")
    public FormAddingGuPage enterAmountOfFeeChargedToTheApplicant() {
        valueOFAmountOfFeeChargedToTheApplicant = values.getAmountOfFeecharged();
        amountOfFeeChargedToTheApplicantOfGuField.setValue(valueOFAmountOfFeeChargedToTheApplicant);
        return this;
    }

    @Step("Ввести в поле \"Иные требования к предоставлению государственной услуги\" тестовое значение")
    public FormAddingGuPage enterOtherRequirements() {
        valueOFOtherRequirements = values.getOtherRequirements();
        otherRequirementsOfGuField.setValue(valueOFOtherRequirements);
        return this;
    }

    @Step("Ввести в поле \"Срок предоставления государственной услуги\" срок в днях")
    public FormAddingGuPage enterServiceProvisionPeriod() {
        valueOFServiceProvisionPeriod = values.getServiceProvisionPeriod();
        serviceProvisionPeriodOfGuField.setValue(valueOFServiceProvisionPeriod);
        return this;
    }

    @Step("Ввести в поле \"Перечень документов, необходимых для предоставления государственной услуги\" тестовое значение")
    public FormAddingGuPage enterRequiredListOfDocuments() {
        valueOFRequiredListOfDocuments = values.getRequiredListOfDocuments();
        requiredListOfDocumentsOfGuField.setValue(valueOFRequiredListOfDocuments);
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
                .enterListOfGroundsForRefusalAcceptDocuments()
                .enterListOfGroundsForSuspensionOfProvisionOrRefusalPublicServices()
                .enterAmountOfFeeChargedToTheApplicant()
                .enterOtherRequirements()
                .enterStatusOfGuField()
                .clickAddingChangeGuButton();
        return this;
    }

    @Step("Проверить создание госуслуги \"Госуслуга для автотестов\" на форме \"Добавление/изменение ГУ\"")
    public FormAddingGuPage checkOfCreateGu() {
        selectorOfGu
                .shouldHave(text("Госуслуга для автотестов"))
                .shouldBe(visible);
        return this;
    }

    @Step("Получение списка наименований госуслуг в справочнике DICT_GU и проверка на добавление в справочник созданной госуслуги")
    public FormAddingGuPage getListOfNameGuInDictionary() {
        navigatorCdp2Steps
                .getBearerToken()
                .getListOfNameGuInDictionary(SC_OK);
        return this;
    }

    @Step("Выбор в выпадающем списке созданную госуслугу \"Госуслуга для автотестов\" на форме \"Добавление/изменение ГУ\"")
    public FormAddingGuPage chooseOfCreatedGu() {
        selectorOfGu.click();
        selectCreateGu.click();
        return this;
    }

    @Step("Редактирование полей созданной госуслуги \"Госуслуга для автотестов\" на форме \"Добавление/изменение ГУ\"")
    public FormAddingGuPage changeOfCreatedGuFields() {
        enterLegalBasisOfGuField()
                .enterCircleOfApplicants()
                .clickAddingChangeGuButton()
                .checkOfCreateGu();
        return this;
    }

}
