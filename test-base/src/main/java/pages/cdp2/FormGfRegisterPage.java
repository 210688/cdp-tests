package pages.cdp2;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;
import static config.ConfigHelper.getFormGfRegisterUrlCdp2;
import static pages.cdp2.FormAddingGfPage.*;

public class FormGfRegisterPage {
    FormAddingGfPage formAddingGfPage = new FormAddingGfPage();

    private static final SelenideElement
            formGfRegisterText = $(".bs-text-ex__h2"),
            createdGfInRegister = $$("span.hyperlinkText")
            .findBy(Condition.exactText("Госфункция для автотестов")),
            titleOfCreatedGf = $("h3.bs-text-ex__h3"),
            filledGfCard = $("div.card-page-view__card");
    private static final ElementsCollection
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
    @Step("Проверить наличие созданной ГФ в реестре 'Реестр государственных функций'")
    public FormGfRegisterPage shouldExistCreatedGf() {
        createdGfInRegister.shouldBe(Condition.exist);
        return this;
    }
    @Step("Открыть созданную ГФ в реестре 'Реестр государственных функций'")
    public FormGfRegisterPage openCreatedGf() {
        allCreatedGuInRegister.last().click();
        return this;
    }
    @Step("Проверить название заголовка карточки созданной госфункции 'Госфункция для автотестов'")
    public FormGfRegisterPage shouldVisibleTitleOfCreatedGf() {
        titleOfCreatedGf.shouldHave(text("Госфункция для автотестов"));
        return this;
    }
    @Step("Проверить наличие заполненных при создании карточки значений во всех полях")
    public FormGfRegisterPage checkOfCreatedGfFields () {
        filledGfCard.shouldHave(text(valueOfAgencyOfGfField));
        filledGfCard.shouldHave(text(valueOfListOfRegulatoryLegalActs));
        filledGfCard.shouldHave(text(valueOfResultExecution));
        filledGfCard.shouldHave(text(valueOfObjectsInRelationToWhichStateFunctions));
        filledGfCard.shouldHave(text(valueOfSubjectOfStateFunction));
        return this;
    }

}
