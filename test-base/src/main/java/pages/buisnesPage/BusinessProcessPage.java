package pages.buisnesPage;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selectors.byTitle;
import static com.codeborne.selenide.Selenide.*;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;

public class BusinessProcessPage {

    @Step("Переход к задаче")
    public static void clickTask(String task) {
        $(byText(task)).parent().parent().$(byTitle("Открыть задачу"))
                .should(visible, defaultTimeout()).click();
    }

    @Step("Взять задачу в работу ")
    public void takeUnusedTask() {
        if ($(".modal-content").getText().equals("Взять")) {
            $(".btn btn-warning").click();
            $$(".toast-message").findBy(text("Задача взята в работу!")).shouldBe(visible);
            $("div.description a").shouldHave((attributeMatching("href", "(.*)/app/rs/card(.*)/common"))).click();
        } else {
            $("div.description a").shouldHave((attributeMatching("href", "(.*)/app/rs/card(.*)/common"))).click();
        }
    }

    @Step("Принять задачу в работу ")
    public void takeUsedTask() {
        $(".modal-content").$(byText("Взять")).click();
        $(".toast-message").shouldBe(visible);
        $$(".toast-message").findBy(text("Задача взята в работу!")).shouldBe(visible);
    }


    @Step("Принять в работу задачу «{taskName}»")
    public void takeTask(String taskName) {
        $("#my-task-showcase").shouldBe(visible, defaultTimeout());
        $("cdp-my-tasks-menu").$(byText(taskName)).click();
        $("#my-task-showcase").$(byText(taskName)).click();
        $("h1").shouldHave(text(taskName), defaultTimeout());
    }

    @Step("Открыть задачу по имени документа «{testId}»")
    public void openTaskByTestId(String testId) {
        $(".table-responsive").shouldBe(visible, defaultTimeout());
        $x("//*[@id='my-task-showcase']//*[contains(text(), '" + testId + "')]").click();
    }

    @Step("Проверить ссылку скачиваемого документа")
    public void downloadCard() {
        ElementsCollection files = $$("cdp-ex-file");
        for (SelenideElement file : files) {
            file.$(byText("Скачать"))
                    .shouldHave(attributeMatching("href", "(.*)/filestore/v1/files/(.*)?systemCode=mkapmii"));
        }
    }
}
