package pages.cdp2;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;
import static config.ConfigHelper.getFormGfRegisterUrlCdp2;
import static pages.cdp2.FormAddingGfPage.*;
import static pages.cdp2.FormAddingGuPage.valueOfCircleOfApplicants;
import static pages.cdp2.FormAddingGuPage.valueOfbasisOfGuField;

public class FormGfRegisterPage {

    private static final SelenideElement
            formGfRegisterText = $("h2.bs-text-ex__h2"),
            createdGfInRegister = $$("span.hyperlinkText")
                    .findBy(Condition.exactText("Госфункция для автотестов")),
            titleOfCreatedGf = $("h3.bs-text-ex__h3"),
            searchFieldInRegisterOfGf = $("input.formly-input-text__control"),
            filledGfCard = $("div.card-page-view__card");
    private static final ElementsCollection
            listOfGfInRegister = $$("span.hyperlinkText"),
            allCreatedGuInRegister = $$("span.hyperlinkText")
            .filter(Condition.exactText("Госфункция для автотестов"));


    String valueOfAgencyOfGfField = "Правительство Москвы";


    @Step("Открыть страницу \"Реестр государственных функций\"")
    public FormGfRegisterPage openFormGfRegisterPage() {
        open(getFormGfRegisterUrlCdp2());
        return this;
    }

    @Step("Проверить название заголовка формы 'Реестр государственных функций'")
    public FormGfRegisterPage shouldVisibleFormGfRegister() {
        formGfRegisterText.shouldHave(text("Реестр государственных функций"));
        return this;
    }

    @Step("Проверить наличие созданной ГФ '{gfName}' в реестре 'Реестр государственных функций'")
    public FormGfRegisterPage shouldExistCreatedGf(String gfName) {
        searchInRegisterCreatedGf(gfName);
        listOfGfInRegister.findBy(Condition.exactText(gfName)).shouldBe(Condition.exist);
        return this;
    }

    @Step("Поиск госуслуги '{gfName}' в реестре 'Реестр государственных услуг'")
    public FormGfRegisterPage searchInRegisterCreatedGf(String gfName) {
        searchFieldInRegisterOfGf.setValue(gfName);
        return this;
    }

    @Step("Открыть созданную ГФ '{gfName}' в реестре 'Реестр государственных функций'")
    public FormGfRegisterPage openCreatedGf(String gfName) {
        listOfGfInRegister.findBy(Condition.exactText(gfName)).click();
        return this;
    }

    @Step("Проверить название заголовка карточки созданной госфункции 'Госфункция для автотестов'")
    public FormGfRegisterPage shouldVisibleTitleOfCreatedGf() {
        titleOfCreatedGf.shouldHave(text("Госфункция для автотестов"));
        return this;
    }

    @Step("Проверить название заголовка карточки госуслуги '{gfName}'")
    public FormGfRegisterPage checkTitleOfGfCard(String gfName) {
        titleOfCreatedGf.shouldHave(text(gfName));
        return this;
    }

    @Step("Проверить наличие заполненных при создании карточки значений во всех полях")
    public FormGfRegisterPage checkOfCreatedGfFields() {
        filledGfCard.shouldHave(text(valueOfAgencyOfGfField));
        filledGfCard.shouldHave(text(valueOfListOfRegulatoryLegalActs));
        filledGfCard.shouldHave(text(valueOfResultExecution));
        filledGfCard.shouldHave(text(valueOfObjectsInRelationToWhichStateFunctions));
        filledGfCard.shouldHave(text(valueOfSubjectOfStateFunction));
        return this;
    }

    @Step("Проверить внесенные изменения в полях после редактирования карточки")
    public FormGfRegisterPage checkChangesToTheFieldsAfterEditingGfFields() {
        filledGfCard.shouldHave(text(valueOfListOfRegulatoryLegalActs));
        filledGfCard.shouldHave(text(valueOfObjectsInRelationToWhichStateFunctions));
        return this;
    }

}
