package pages.cdp2;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;
import static config.ConfigHelper.getFormGuRegisterUrlCdp2;

public class FormGuRegisterPage {

    private static final SelenideElement
            formGuRegisterText = $(".bs-text-ex__h4"),
            createdGuInRegister = $$("span.hyperlinkText")
            .findBy(Condition.exactText("Госуслуга для автотестов")),
            titleOfCreatedGu = $("h3.bs-text-ex__h3"),
            checkAgencyOfGuField = $("p.bs-text-ex__text");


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
    @Step("Проверить наличие созданной ГУ в реестре 'Реестр государственных услуг'")
    public FormGuRegisterPage shouldExistCreatedGu() {
        createdGuInRegister.shouldBe(Condition.exist);
        return this;
    }
    @Step("Открыть созданную ГУ в реестре 'Реестр государственных услуг'")
    public FormGuRegisterPage openCreatedGu() {
        createdGuInRegister.click();
        return this;
    }
    @Step("Проверить название заголовка карточки созданной госуслуги 'Госуслуга для автотестов'")
    public FormGuRegisterPage shouldVisibleTitleOfCreatedGu() {
        titleOfCreatedGu.shouldHave(text("Госуслуга для автотестов"));
        return this;
    }
    @Step("Проверить наличие заполненного значения \"Правительство Москвы\" в поле \"Орган, предоставляющий государственную услугу\"")
    public FormGuRegisterPage shouldVisibleAgencyOfGuField() {
        checkAgencyOfGuField.shouldHave(text("Правительство Москвы"));
        return this;
    }

}
