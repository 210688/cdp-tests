package pages.cdp2;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import utils.ValuesOfCreatedProcessFields;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static data.enums.MainPageCdp2.*;
import static java.time.Duration.ofSeconds;
import static pages.cdp2.NavigatorPage.*;

public class FormTasksPage {
    public ValuesOfCreatedProcessFields valuesOfProcess = new ValuesOfCreatedProcessFields();
    private static final SelenideElement
            sidebarButtonGovermentServiceAndFunctions = $(byText("Госуслуги и функции")),
            sidebarButtonToTasks = $x("//span[text()='Задачи']"),
            filterFieldInputByName = $("input[placeholder='Введите наименование']"),
            filterFieldInputByDescription = $("input[placeholder='Введите описание']"),
            anyTaskInRegister = $("div.hyperlinkCell"),
            paginationButtons = $("bsc-ui-pager.grid-pager"),
            newUserRegistrationTask = $("div[title=' Регистрация пользователя']"),
            alertMessage = $("div[role='alert']"),
            currentActiveTasksTab = $("button.trv-tabset__link_active"),
            completedTasksTab = $(byText(" Завершенные задачи ")),
            filterButton = $("button.btn-type-text"),
            titleOfTasksSection = $("h3.bs-text-ex__h3");



    @Step("Открыть страницу 'Задачи'")
    public FormTasksPage openFormTasksPage() {
        sidebarButtonGovermentServiceAndFunctions.click();
        sidebarButtonToTasks.click();
        shouldVisibleTitleOfTasksSection();
        return this;
    }

    @Step("Проверить название заголовка раздела 'Задачи'")
    public FormTasksPage shouldVisibleTitleOfTasksSection() {
        titleOfTasksSection.shouldHave(text(TASKS.toString()), ofSeconds(15));
        return this;
    }

    @Step("Проверка наличия элементов на странице 'Задачи'")
    public FormTasksPage checkExistElements() {
        shouldVisibleTitleOfTasksSection();
        filterButton.shouldBe(visible).click();
        filterFieldInputByName.shouldBe(visible);
        filterFieldInputByDescription.shouldBe(visible);
        anyTaskInRegister.shouldBe(visible);
        paginationButtons.shouldBe(visible);
        return this;
    }

    @Step("Проверка наличия задачи с названием 'Регистрация пользователя' на странице 'Задачи'")
    public FormTasksPage checkExistRegistrationTaskInTasksRegister() {
        newUserRegistrationTask.shouldBe(visible, ofSeconds(5));
        return this;
    }

    @Step("Проверка отсутствия задачи 'Регистрация пользователя' на вкладке 'Новые задачи'")
    public FormTasksPage checkNotExistRegistrationTaskInNewTasksTab() {
        currentActiveTasksTab.shouldHave(text(" Новые задачи "));
        newUserRegistrationTask.shouldNotBe(visible);
        return this;
    }
    @Step("Перейти на вкладку 'Завершенные задачи'")
    public FormTasksPage openCompletedTasksTab() {
        completedTasksTab.shouldHave(text(" Завершенные задачи ")).click();
        currentActiveTasksTab.shouldHave(text(" Завершенные задачи "));
        return this;
    }

    @Step("Проверка отображения задачи 'Регистрация пользователя' на вкладке 'Завершенные задачи'")
    public FormTasksPage checkExistRegistrationTaskInCompletedTasksTab() {
        currentActiveTasksTab.shouldHave(text(" Завершенные задачи "));
        newUserRegistrationTask.shouldBe(visible, ofSeconds(5));
        return this;
    }

    @Step("Открыть задачу 'Регистрация пользователя'")
    public FormTasksPage openRegistrationTask() {
        //newUserRegistrationTask.shouldBe(visible).click();
        return this;
    }

    @Step("Проверка появления уведомления 'Статус вашей заявки изменился на \"На рассмотрении\"'")
    public FormTasksPage checkAlertMessage() {
        alertMessage.shouldHave(text("Статус вашей заявки изменился на "))
                .shouldHave(text(" \"На рассмотрении\" "));
        return this;
    }

}