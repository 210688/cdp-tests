package pages.feedback;

import config.ConfigHelper;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byName;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;

public class FeedbackPage {

    @Step("Заполнить поле Тип обращения")
    public void fillTypeOfRequest() {
        $$("trv-container formly-field trv-container").get(3).click();
        $(byText("Другое")).click();

        $$("//a[contains(text(),'Технические вопросы')]");
        $(byText(""));
    }

    @Step("Заполнить поле Тема обращения")
    public void fillSubjectField() {
        $(".ng-select-taggable input").click();
        $(".ng-select-taggable input").val("Не заходит на главную страницу").pressEnter();
    }

    @Step("Заполнить поле Ссылка на страницу с ошибкой")
    public void fillErrorPageLinkField() {
        $(byName("pageUrl")).setValue(ConfigHelper.getWebUrl());
        $x("//div/button[contains(text(),'Отправить')]").click();
    }
}
