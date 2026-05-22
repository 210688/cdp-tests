package pages.cdp2;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;
import static config.ConfigHelper.getFormGuRegisterUrlCdp2;
import static pages.cdp2.FormAddingGuPage.*;

public class FormGuRegisterPage {
    private static final SelenideElement

            formGuRegisterText = $("h1.bs-text-ex__h1"),
            createdGuInRegister = $$("span.hyperlinkText")
                    .findBy(Condition.exactText("Госуслуга для автотестов")),
            titleOfCreatedGu = $("h3.bs-text-ex__h3"),
            searchFieldInRegisterOfGu = $("input.formly-input-text__control"),
            filledGuCard = $("div.card-page-view__card");
    private static final ElementsCollection
            listOfGuInRegister = $$("span.hyperlinkText"),
            allCreatedGuInRegister = $$("span.hyperlinkText")
            .filter(Condition.exactText("Госуслуга для автотестов"));

    String valueOfAgencyOfGuField = "Правительство Москвы";


    @Step("Открыть страницу \"Реестр государственных услуг\"")
    public FormGuRegisterPage openFormGuRegisterPage() {
        open(getFormGuRegisterUrlCdp2());
        return this;
    }

    @Step("Проверить название заголовка формы 'Реестр государственных услуг'")
    public FormGuRegisterPage shouldVisibleFormGuRegister() {
        formGuRegisterText.shouldHave(text("Реестр государственных услуг"));
        return this;
    }

    @Step("Проверить наличие созданной ГУ '{guName}' в реестре 'Реестр государственных услуг'")
    public FormGuRegisterPage shouldExistCreatedGu(String guName) {
        searchInRegisterCreatedGu(guName);
        listOfGuInRegister.findBy(Condition.exactText(guName)).shouldBe(Condition.exist);
        return this;
    }

    @Step("Поиск госуслуги '{guName}' в реестре 'Реестр государственных услуг'")
    public FormGuRegisterPage searchInRegisterCreatedGu(String guName) {
        searchFieldInRegisterOfGu.setValue(guName);
        return this;
    }

    @Step("Открыть созданную ГУ '{guName}' в реестре 'Реестр государственных услуг'")
    public FormGuRegisterPage openCreatedGu(String guName) {
        listOfGuInRegister.findBy(Condition.exactText(guName)).click();
        return this;
    }

    @Step("Проверить название заголовка карточки созданной госуслуги 'Госуслуга для автотестов'")
    public FormGuRegisterPage shouldVisibleTitleOfCreatedGu() {
        titleOfCreatedGu.shouldHave(text("Госуслуга для автотестов"));
        return this;
    }

    @Step("Проверить название заголовка карточки госуслуги '{guName}'")
    public FormGuRegisterPage checkTitleOfGuCard(String guName) {
        titleOfCreatedGu.shouldHave(text(guName));
        return this;
    }

    @Step("Проверить наличие заполненных при создании карточки значений во всех полях")
    public FormGuRegisterPage checkOfCreatedGuFields() {
        filledGuCard.shouldHave(text(valueOfAgencyOfGuField));
        filledGuCard.shouldHave(text(valueOfbasisOfGuField));
        filledGuCard.shouldHave(text(valueOfResultProvision));
        filledGuCard.shouldHave(text(valueOfCircleOfApplicants));
        filledGuCard.shouldHave(text(valueOfRequestProvisionApplicant));
        //filledGuCard.shouldHave(text(valueOfListOfGroundsForRefusalAcceptDocuments));
        //filledGuCard.shouldHave(text(valueOfShortNameForGenerateAppNumberOfGu));
        filledGuCard.shouldHave(text(valueOfAmountOfFeeChargedToTheApplicant));
        filledGuCard.shouldHave(text(valueOfOtherRequirements));
        /*filledGuCard.shouldHave(text(valueOfAdditionalInformationFormOfGu));
        filledGuCard.shouldHave(text(valueOfCodeOfGuField));
        filledGuCard.shouldHave(text(valueOfShortNameOfGuField));*/
        filledGuCard.shouldHave(text(valueOfServiceProvisionPeriod));
        filledGuCard.shouldHave(text(valueOfRequiredListOfDocuments));
        return this;
    }
    @Step("Проверить внесенные изменения в полях после редактирования карточки")
    public FormGuRegisterPage checkChangesToTheFieldsAfterEditingGuFields() {
        filledGuCard.shouldHave(text(valueOfbasisOfGuField));
        filledGuCard.shouldHave(text(valueOfCircleOfApplicants));
        return this;
    }

}
