package pages.cdp2;

import com.codeborne.selenide.SelenideElement;

import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.attribute;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static config.ConfigHelper.getFormAddingGuUrlCdp2;

public class FormAddingGuPage {
    private static final SelenideElement
    formAddingGuText = $(".bs-text-ex__h3"),
    guNameField = $("input[placeholder='Укажите наименование']"),
    agencyOfGuField = $(byText("Укажите орган")),
    filledFieldAgencyOfGu = $(".selector-parameters-item__value selector-parameters-combo__value ng-star-inserted"),
    chooseAgencyOfGuField = $(byText("Правительство Москвы")),
    legalBasisOfGuField = $("input[placeholder='Укажите правовые основания']"),
    resultProvisionOfGuField = $("input[placeholder='Укажите наименование результата']");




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
        filledFieldAgencyOfGu.shouldHave(attribute("title","Правительство Москвы"));
        return this;
    }

    @Step("Ввести в поле \"Правовые основания для предоставления государственной услуги\" основание \"Правовое основание для тестовой госуслуги\"")
    public FormAddingGuPage enterLegalBasisOfGuField() {
        legalBasisOfGuField.setValue("Правовое основание для тестовой госуслуги");
        return this;
    }

    @Step("Ввести в поле \"Результат предоставления государственной услуги\" результат \"Тестовый результат\"")
    public FormAddingGuPage enterResultProvisionOfGuField() {
        resultProvisionOfGuField.setValue("Тестовый результат");
        return this;
    }
}
