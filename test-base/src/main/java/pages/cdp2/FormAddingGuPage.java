package pages.cdp2;

import com.codeborne.selenide.SelenideElement;

import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static config.ConfigHelper.getFormAddingGuUrlCdp2;

public class FormAddingGuPage {
    private static final SelenideElement
    formAddingGuText = $(".bs-text-ex__h3"),
    guNameField = $("input[placeholder='Укажите наименование']"),
    agencyOfGuField = $(byText("Укажите орган")),
    filledFieldAgencyOfGu = $("a[text()='Правительство Москвы']"),
    chooseAgencyOfGuField = $(byText("Правительство Москвы")),
    legalBasisOfGuField = $("textarea[placeholder='Укажите правовые основания']"),
    resultProvisionOfGuField = $("textarea[placeholder='Укажите наименование результата']"),
    requestProvisionApplicantOfGuField = $("textarea[placeholder='Укажите требования']"),
    serviceProvisionPeriodOfGuField = $("input[placeholder='Укажите срок']"),
    requiredListOfDocumentsOfGuField = $("textarea[placeholder='Укажите перечень документов']"),
    circleApplicantsOfGuField = $("textarea[placeholder='Укажите круг заявителей']");




    @Step("Открыть страницу Добавление/изменение ГУ")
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
        guNameField.setValue("Госуслуга для автотестов");
        return this;
    }

    @Step("Ввести в поле \"Наименование органа, предоставляющего государственную услугу\" наименование \"Орган госуслуги для автотестов\"")
    public FormAddingGuPage enterAgencyOfGuField() {
        agencyOfGuField.click();
        chooseAgencyOfGuField.click();
        //filledFieldAgencyOfGu.shouldBe(visible);
        return this;
    }

    @Step("Ввести в поле \"Правовые основания для предоставления государственной услуги\" основание \"Правовое основание для тестовой госуслуги\"")
    public FormAddingGuPage enterLegalBasisOfGuField() {
        legalBasisOfGuField.click();
        legalBasisOfGuField.setValue("Правовое основание для тестовой госуслуги");
        return this;
    }

    @Step("Ввести в поле \"Результат предоставления государственной услуги\" результат \"Тестовый результат\"")
    public FormAddingGuPage enterResultProvisionOfGuField() {
        resultProvisionOfGuField.setValue("Тестовый результат");
        return this;
    }
    @Step("Ввести в поле \"Круг заявителей\" результат \"Тестовый круг\"")
    public FormAddingGuPage enterCircleOfApplicants() {
        circleApplicantsOfGuField.setValue("Тестовый круг");
        return this;
    }
    @Step("Ввести в поле \"Требование предоставления заявителю государственной услуги\" результат \"Тестовое требование\"")
    public FormAddingGuPage enterRequestProvisionApplicant() {
        requestProvisionApplicantOfGuField.setValue("Тестовое требование");
        return this;
    }
    @Step("Ввести в поле \"Срок предоставления государственной услуги\" срок в днях \"2\"")
    public FormAddingGuPage enterServiceProvisionPeriod() {
        serviceProvisionPeriodOfGuField.setValue("2");
        return this;
    }
    @Step("Ввести в поле \"Перечень документов, необходимых для предоставления государственной услуги\" срок в днях \"Тестовый перечень\"")
    public FormAddingGuPage enterRequiredListOfDocuments() {
        requiredListOfDocumentsOfGuField.setValue("2");
        return this;
    }

}
