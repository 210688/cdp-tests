package pages.feedback;

import config.ConfigHelper;
import io.qameta.allure.Step;

import java.time.Duration;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;

public class FeedbackPage {

    @Step("Заполнить поле \"Тип обращения\"")
    public FeedbackPage fillTypeOfRequest() {
        switchTo().window(1);
        $$(".selector-parameters-item__value").get(0).click();
        $(byText("Другое")).click();
        return this;
    }

    @Step("Заполнить поле \"Тема обращения\"")
    public FeedbackPage fillSubjectField() {
        $("#formly_26_trv-input_54edfbf6-8065-4b01-8842-eb31a28b66d7_1").setValue("Тест").shouldHave(visible, Duration.ofSeconds(5));
        return this;
    }

    @Step("Заполнить поле \"Подробное описание:\"")
    public FeedbackPage fillInTheDetailedDescriptionField() {
        $(".no-scroll").setValue("Тест");
        return this;
    }

    @Step("Заполнить поле \"Ссылка на страницу с ошибкой\"")
    public FeedbackPage fillErrorPageLinkField() {
        $("#formly_32_trv-input_d8e5f7de-0e8f-48ec-bf2e-c45ac062f260_1").setValue(ConfigHelper.getWebUrl());
        $(byText("Отправить")).click();
        return this;
    }

    @Step("Проверить, что письмо отправилось успешно!")
    public FeedbackPage checkThatTheLetterWasSentSuccessfully() {
        $(byText("Письмо отправлено!")).shouldBe(visible);
        return this;
    }
}
