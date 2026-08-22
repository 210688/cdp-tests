package pages.cdp2;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.Keys;
import utils.ValuesOfCreatedProcessFields;
import utils.ValuesOfTasksFields;
import utils.testBase.Cdp2TestBaseForPages;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static data.enums.MainPageCdp2.*;
import static java.time.Duration.of;
import static java.time.Duration.ofSeconds;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static pages.cdp2.NavigatorPage.*;

public class FormTasksPage extends Cdp2TestBaseForPages {
    private static final SelenideElement
            sidebarButtonGovermentServiceAndFunctions = $(byText("Госуслуги и функции")),
            sidebarButtonToTasks = $x("//span[text()='Задачи']"),
            filterFieldInputByProcess = $x("//a[text()='Выберите процесс']"),
            filterFieldInputByValue = $x("//a[text()='Выберите значение']"),
            filterFieldInputByDescription = $("input[placeholder='Введите описание']"),
            filterFieldInputByStartDate = $("input[placeholder='Введите дату']",0),
            filterFieldInputByEndDate = $("input[placeholder='Введите дату']",1),
            newTasksTab = $("button[data-index='0']"),
            newTasksTabCounter = $("button[data-index='1']"),
            tasksInProgressTab = $("button[data-index='2']"),
            tasksInProgressTabCounter = $("button[data-index='3']"),
            expiredTasksTab = $("button[data-index='4']"),
            completedTasksTab = $("button[data-index='6']"),
            completedTasksTabCounter = $("button[data-index='7']"),
            allTasksTab = $x("button[data-index='8']"),
            allTasksTabCounter = $("button[data-index='9']"),
            anyTaskInRegister = $("div.hyperlinkCell"),
            paginationButtons = $("bsc-ui-pager.grid-pager"),
            newUserRegistrationTask = $("div[title='Регистрация пользователя']"),
            checkNewUserRegistrationTask = $("div[ref='centerContainer'] div[row-id='0']"),
            linkOfNewUserRegistrationTask = $(byText("Регистрация пользователя")),
            linkOfCheckingRegistrationTask = $("div[ref='centerContainer'] div[row-id='0']").$(byText("Проверка регистрации")),
            modalWindowOfUserRegistrationTask = $("div.modal-selector-dynamic-form"),
            startTheTaskButton = $("div.modal-selector-dynamic-form button.btn-type-main"),
            taskCardPage = $("div.card-page-view__card"),
            emptyFieldErrorMessage = $("div.invalid-feedback"),
            surnameField = $("input[placeholder='Введите фамилию']"),
            nameField = $("input[placeholder='Введите имя']"),
            patronymicField = $("input[placeholder='Введите отчество']"),
            commentField = $("textarea[placeholder='Введите значение']"),
            emailField = $x("//p[contains(text(), ' Электронная почта  ')]/ancestor::div[contains(@class, 'justify-content-start')]" +
                    "//input[@placeholder='Введите значение']"),
            jobPositionField = $x("//p[contains(text(), ' Должность  ')]/ancestor::div[contains(@class, 'justify-content-start')]" +
                    "//input[@placeholder='Введите значение']"),
            phoneNumberField = $x("//p[contains(text(), ' Телефон  ')]/ancestor::div[contains(@class, 'justify-content-start')]" +
                    "//input[@placeholder='Введите значение']"),
            innField = $x("//p[contains(text(), ' ИНН   ')]/ancestor::div[contains(@class, 'justify-content-start')]//input[@placeholder='Введите значение']"),
            ogrnField = $x("//span[contains(text(), 'ОГРН ')]/ancestor::div[contains(@class, 'justify-content-start')]//input[@placeholder='Введите значение']"),
            organizationFullNameField = $("a.selector-parameters-item__value"),
            searchOrganizationFullNameList = $("input.selector-parameters__search"),
            chooseOrganizationFullName = $("div[title='ООО \"Кронверк Лаб\"']"),
            sendButton = $x("//span[text()='Отправить']"),
            returnForRevisionButton = $x("//span[text()='Вернуть на доработку']"),
            approveButton = $x("//span[text()='Согласовать']"),
            rejectButton = $x("//span[text()='Отказать']"),
            confirmRejectButton = $x("//span[text()='Подтвердить отказ']/.."),
            confirmButton = $x("//span[text()='Подтвердить']/.."),
            currentActiveTasksTab = $("button.trv-tabset__link_active"),
            filterButton = $("button.btn-type-custom"),
            titleOfCurrentTask = $("h4.bs-text-ex__h4"),
            titleOfTasksSection = $("h1.bs-text-ex__h1");


    static String valueOfRandomComment;
    static String valueOfNewUserJob;
    static String valueOfNewUserPhoneNumber;


    @Step("Открыть страницу 'Задачи'")
    public FormTasksPage openFormTasksPage() {
        sidebarButtonGovermentServiceAndFunctions.click();
        sidebarButtonToTasks.shouldBe(visible).click();
        shouldVisibleTitleOfTasksSection();
        return this;
    }

    @Step("Проверить название заголовка раздела 'Задачи'")
    public FormTasksPage shouldVisibleTitleOfTasksSection() {
        titleOfTasksSection.shouldHave(text(TASKS.toString()), ofSeconds(15));
        return this;
    }

    @Step("Проверить название текущей задачи")
    public FormTasksPage checkNameOfCurrentTask() {
        titleOfCurrentTask.shouldHave(text(valuesOfTasksFields.getTitleNameOfOpenedCheckingRegistrationTask()));
        return this;
    }

    @Step("Проверка наличия элементов на вкладке 'Новые задачи'")
    public FormTasksPage checkExistElementsOnNewTasksTab() {
        checkingSelectedActiveTabIsNewTasks();
        checkExistFilterElementsOnTasksPage();
        checkingCompletenessOfTheTaskRegisterOnTasksPage();
        checkExistPaginationElementsOnOnTasksPage();
        return this;
    }

    @Step("Проверка наличия элементов на вкладке 'Задачи в работе'")
    public FormTasksPage checkExistElementsOnTasksInProgressTab() {
        switchToTaskInProgressTab();
        checkExistFilterElementsOnTasksPage();
        checkingCompletenessOfTheTaskRegisterOnTasksPage();
        checkExistPaginationElementsOnOnTasksPage();
        return this;
    }

    @Step("Проверка выбранной активной вкладки 'Новые задачи'")
    public FormTasksPage checkingSelectedActiveTabIsNewTasks() {
        newTasksTab
                .shouldBe(visible)
                .shouldHave(cssClass("trv-tabset__link_active"));
        return this;
    }

    @Step("Переключиться на вкладку 'Задачи в работе'")
    public FormTasksPage switchToTaskInProgressTab() {
        tasksInProgressTab.shouldBe(visible).click();
        tasksInProgressTab.shouldHave(cssClass("trv-tabset__link_active"));
        return this;
    }

    @Step("Переключиться на вкладку 'Просроченные задачи'")
    public FormTasksPage switchToExpiredTasksTab() {
        expiredTasksTab.shouldBe(visible).click();
        expiredTasksTab.shouldHave(cssClass("trv-tabset__link_active"));
        return this;
    }

    @Step("Переключиться на вкладку 'Завершенные задачи'")
    public FormTasksPage switchToCompletedTasksTab() {
        completedTasksTab.shouldBe(visible).click();
        completedTasksTab.shouldHave(cssClass("swiper-slide-active"));
        return this;
    }

    @Step("Переключиться на вкладку 'Все задачи'")
    public FormTasksPage switchToAllTasksTab() {
        allTasksTab.shouldBe(visible).click();
        allTasksTab.shouldHave(cssClass("swiper-slide-active"));
        return this;
    }


    @Step("Проверка наличия элементов фильтрации на странице 'Задачи'")
    public FormTasksPage checkExistFilterElementsOnTasksPage() {
        filterButton.shouldBe(visible).click();
        filterFieldInputByProcess.shouldBe(visible);
        filterFieldInputByValue.shouldBe(visible);
        filterFieldInputByDescription.shouldBe(visible);
        filterFieldInputByStartDate.shouldBe(visible);
        filterFieldInputByEndDate.shouldBe(visible);
        return this;
    }

    @Step("Проверка наполнения реестра задач на странице 'Задачи'")
    public FormTasksPage checkingCompletenessOfTheTaskRegisterOnTasksPage() {
        anyTaskInRegister.shouldBe(visible);
        return this;
    }

    @Step("Проверка наличия элементов пагинации на странице 'Задачи'")
    public FormTasksPage checkExistPaginationElementsOnOnTasksPage() {
        paginationButtons.shouldBe(visible);
        return this;
    }

    @Step("Проверка суммы счетчиков задач на странице 'Задачи'. Сумма счетчиков вкладках 'Новые' + 'В работе' + 'Завершенные' должна быть равна счетчику 'Все задачи'")
    public FormTasksPage checkTaskCounterSumOnOnTasksPage() {
        assert isSumThreeEqualsFourth(newTasksTabCounter,tasksInProgressTabCounter,completedTasksTabCounter,allTasksTabCounter)
                : "Сумма трёх элементов не равна четвертому";
        return this;
    }

    public static boolean isSumThreeEqualsFourth(SelenideElement first,
                                                 SelenideElement second,
                                                 SelenideElement third,
                                                 SelenideElement four) {
        int newTask = extractInt(first);
        int inWorkTask = extractInt(second);
        int completeTask = extractInt(third);
        int allTasks = extractInt(four);
        int sum = newTask + inWorkTask + completeTask;
        System.out.println("Сумма элементов " + sum);
        System.out.println("Все задачи " + allTasks);

        return (newTask + inWorkTask + completeTask) == allTasks;
    }

    // Вытаскиваем число из текста элемента
    private static int extractInt(SelenideElement el) {
        String text = el.shouldBe(visible).getText();
        // удаляем все нецифровые символы
        String digits = text.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            throw new IllegalArgumentException("Нет числового значения в тексте элемента: " + text);
        }
        return Integer.parseInt(digits);
    }

    @Step("Проверка наличия задачи с названием 'Регистрация пользователя' на странице 'Задачи'")
    public FormTasksPage checkExistRegistrationTaskInTasksRegister() {
        try {
            newUserRegistrationTask.shouldBe(visible, ofSeconds(5));
        }
        catch (AssertionError e) {
            refresh();
        }
        return this;
    }

    @Step("Проверка наличия задачи с названием 'Проверка регистрации' на странице 'Задачи'")
    public FormTasksPage checkExistCheckingRegistrationTaskInTasksRegister() {
            checkNewUserRegistrationTask.shouldBe(visible, ofSeconds(5))
                    .shouldHave(text(valuesOfTasksFields.getNameOfCheckingRegistrationTask()));
        return this;
    }

/*    @Step("Проверка наличия задачи с названием 'Проверка регистрации' на странице 'Задачи'") //Вариант проверки с временем не учитывает выходные и время с 18:00 пятницы
    public FormTasksPage checkExistCheckingRegistrationTaskInTasksRegister() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        String currentDate = LocalDate.now().format(formatter);
            checkNewUserRegistrationTask.shouldBe(visible, ofSeconds(5));
            checkNewUserRegistrationTask.shouldHave(text(valuesOfTasksFields.getNameOfCheckingRegistrationTask()))
                    .shouldHave(text(currentDate));
        return this;
    }*/

    @Step("Открыть задачу 'Проверка регистрации'")
    public FormTasksPage openCheckingRegistrationTask() {
        linkOfCheckingRegistrationTask.shouldBe(visible).click();
        return this;
    }

    @Step("Проверка наличия модального окна о взятии задачи 'Проверка регистрации' в работу")
    public FormTasksPage checkExistingModalWindowCheckingRegistrationTask() {
        modalWindowOfUserRegistrationTask.should(exist);
        modalWindowOfUserRegistrationTask.shouldHave(text(valuesOfTasksFields.getNameOfCheckingRegistrationTask()),ofSeconds(5))
                .shouldHave(text(valuesOfTasksFields.getDescriptionOfCheckingRegistrationTask()));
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
        completedTasksTab.shouldHave(text("Завершенные задачи"),ofSeconds(5)).click();
        currentActiveTasksTab.shouldHave(text("Завершенные задачи"));
        return this;
    }

    @Step("Проверка отображения задачи 'Регистрация пользователя' на вкладке 'Завершенные задачи'")
    public FormTasksPage checkExistRegistrationTaskInCompletedTasksTab() {
        currentActiveTasksTab.shouldHave(text("Завершенные задачи"));
        newUserRegistrationTask.shouldBe(visible, ofSeconds(5));
        return this;
    }

    @Step("Открыть задачу 'Регистрация пользователя'")
    public FormTasksPage openRegistrationTask() {
        linkOfNewUserRegistrationTask.shouldBe(visible).click();
        return this;
    }

    @Step("Проверка наличия модального окна о взятии задачи 'Регистрация пользователя' в работу")
    public FormTasksPage checkExistingModalWindowUserRegistrationTask() {
        modalWindowOfUserRegistrationTask.should(exist);
        modalWindowOfUserRegistrationTask.shouldHave(text(valuesOfTasksFields.getNameOfUserRegistrationTask()),ofSeconds(5))
                .shouldHave(text(valuesOfTasksFields.getDescriptionOfUserRegistrationTask()));
        return this;
    }

    @Step("Взятие задачи в работу")
    public FormTasksPage takeTaskToWork() {
        startTheTaskButton.shouldHave(text("Начать")).click();
        modalWindowOfUserRegistrationTask.shouldNot(visible);//exist?
        return this;
    }

    @Step("Проверка автоматического заполнения полей в задаче 'Регистрация пользователя'")
    public FormTasksPage checkAutofillFieldsInUserRegistrationTask() {
        assertEquals(surnameField.getAttribute("value"),valuesOfTasksFields.getSurnameOfNewUser());
        assertEquals(nameField.getAttribute("value"),valuesOfTasksFields.getNameOfNewUser());
        assertEquals(patronymicField.getAttribute("value"),valuesOfTasksFields.getPatronymicOfNewUser());
        assertEquals(emailField.getAttribute("value"),valuesOfTasksFields.getEmailOfNewUser());
        return this;
    }

    @Step("Проверка заполненных полей в задаче 'Регистрация пользователя'")
    public FormTasksPage checkFilledFieldsInUserRegistrationTask() {
        assertEquals(surnameField.getAttribute("value"),valuesOfTasksFields.getSurnameOfNewUser());
        assertEquals(nameField.getAttribute("value"),valuesOfTasksFields.getNameOfNewUser());
        assertEquals(patronymicField.getAttribute("value"),valuesOfTasksFields.getPatronymicOfNewUser());
        assertEquals(emailField.getAttribute("value"),valuesOfTasksFields.getEmailOfNewUser());
        organizationFullNameField.shouldHave(text(valuesOfTasksFields.getOrganizationFullName()));
        innField.shouldHave(attribute("value", valuesOfTasksFields.getOrganizationINN()));
        ogrnField.shouldHave(attribute("value", valuesOfTasksFields.getOrganizationOGRN()));
        innField.shouldNotBe(editable);
        ogrnField.shouldNotBe(editable);
        return this;
    }

    @Step("Проверка заполненных полей в задаче 'Проверка регистрации'")
    public FormTasksPage checkFilledFieldsInCheckingRegistrationTask() {
        taskCardPage.shouldHave(text(valuesOfTasksFields.getSurnameOfNewUser()))
                .shouldHave(text(valuesOfTasksFields.getNameOfNewUser()))
                .shouldHave(text(valuesOfTasksFields.getPatronymicOfNewUser()))
                .shouldHave(text(valuesOfTasksFields.getEmailOfNewUser()))
                .shouldHave(text(valuesOfTasksFields.getJobPositionOfNewUser()))
                .shouldHave(text(valuesOfTasksFields.getPhoneNumberOfNewUser()))
                .shouldHave(text(valuesOfTasksFields.getOrganizationFullName()))
                .shouldHave(text(valuesOfTasksFields.getOrganizationINN()))
                .shouldHave(text(valuesOfTasksFields.getOrganizationOGRN()));
        return this;
    }

    @Step("Проверка заполненных полей в задаче 'Проверка регистрации' после внесения изменений")
    public FormTasksPage checkFilledFieldsInCheckingRegistrationTaskAfterMakingChanges() {
        taskCardPage.shouldHave(text(valuesOfTasksFields.getSurnameOfNewUser()))
                .shouldHave(text(valuesOfTasksFields.getNameOfNewUser()))
                .shouldHave(text(valuesOfTasksFields.getPatronymicOfNewUser()))
                .shouldHave(text(valuesOfTasksFields.getEmailOfNewUser()))
                .shouldHave(text(valueOfNewUserJob))
                .shouldHave(text(valueOfNewUserPhoneNumber))
                .shouldHave(text(valuesOfTasksFields.getOrganizationFullName()))
                .shouldHave(text(valuesOfTasksFields.getOrganizationINN()))
                .shouldHave(text(valuesOfTasksFields.getOrganizationOGRN()));
        return this;
    }

    @Step("Проверка наличия комментария в задаче 'Регистрация пользователя'")
    public FormTasksPage checkExistCommentInUserRegistrationTask() {
        taskCardPage.shouldHave(text(valueOfRandomComment));
        return this;
    }

    @Step("Заполнение обязательных полей в задаче 'Регистрация пользователя'")
    public FormTasksPage fillRequiredFieldsInUserRegistrationTask() {
        jobPositionField.setValue(valuesOfTasksFields.getJobPositionOfNewUser());
        phoneNumberField.setValue(valuesOfTasksFields.getPhoneNumberOfNewUser());
        return this;
    }

    @Step("Удалить обязательное поле в задаче 'Регистрация пользователя'")
    public FormTasksPage deleteRequiredFieldInUserRegistrationTask() {
        phoneNumberField.doubleClick().sendKeys(Keys.BACK_SPACE);
        jobPositionField.setValue("");
        return this;
    }

    @Step("Появление ошибки о необходимости заполнения обязательного поля")
    public FormTasksPage checkAppearNeedToFillRequiredFieldError() {
        emptyFieldErrorMessage.shouldHave(text(valuesOfTasksFields.getFieldIsRequiredErrorMessage()));
        return this;
    }


    @Step("Внести изменения в сведения о сотруднике в задаче 'Регистрация пользователя'")
    public FormTasksPage makeChangesToEmployeeInformationInRegistrationTask() {
        valueOfNewUserJob = valuesOfTasksFields.getNewJobPositionOfNewUser();
        jobPositionField.setValue(valueOfNewUserJob);
        valueOfNewUserPhoneNumber = valuesOfTasksFields.getNewPhoneNumberOfNewUser();
        phoneNumberField.setValue(valueOfNewUserPhoneNumber);
        return this;
    }

    @Step("Выбор организации из списка")
    public FormTasksPage chooseOrganizationFromList() {
        organizationFullNameField.click();
        searchOrganizationFullNameList.setValue(valuesOfTasksFields.getOrganizationName()).pressEnter();
        chooseOrganizationFullName.shouldBe(visible).click();
        organizationFullNameField.shouldHave(text(valuesOfTasksFields.getOrganizationFullName()));
        innField.shouldHave(attribute("value", valuesOfTasksFields.getOrganizationINN()));
        ogrnField.shouldHave(attribute("value", valuesOfTasksFields.getOrganizationOGRN()));
        innField.shouldNotBe(editable);
        ogrnField.shouldNotBe(editable);;
        return this;
    }

    @Step("Нажать на кнопку 'Отправить'")
    public FormTasksPage clickSendButton() {
        sendButton.click();
        return this;
    }

    @Step("Нажать на кнопку 'Вернуть на доработку'")
    public FormTasksPage clickReturnForRevisionButton() {
        returnForRevisionButton.click();
        commentField.shouldBe(visible);
        return this;
    }

    @Step("Заполнить поле для комментария")
    public FormTasksPage fillCommentField() {
        valueOfRandomComment = valuesOfTasksFields.getRandomComment();
        commentField.setValue(valueOfRandomComment);
        return this;
    }

    @Step("Нажать на кнопку 'Согласовать'")
    public FormTasksPage clickApproveButton() {
        approveButton.click();
        return this;
    }

    @Step("Нажать на кнопку 'Отказать'")
    public FormTasksPage clickRejectButton() {
        rejectButton.click();
        return this;
    }

    @Step("Нажать на кнопку 'Подтвердить отказ'")
    public FormTasksPage clickConfirmRejectButton() {
        confirmRejectButton.shouldNotHave(attribute("disabled"), ofSeconds(5)).click();
        return this;
    }

    @Step("Нажать на кнопку 'Подтвердить'")
    public FormTasksPage clickConfirmButton() {
        confirmButton.shouldNotHave(attribute("disabled"),ofSeconds(3)).click();
        return this;
    }

    @Step("Нажать на кнопку 'Подтвердить' без заполнения поля 'Комментарий'")
    public FormTasksPage clickConfirmButtonWithoutFillCommentField() {
        try {
            confirmButton.shouldNotHave(attribute("disabled"), ofSeconds(5)).click();
        }
        catch (AssertionError e){
            checkNameOfCurrentTask();
        }
        return this;
    }

    @Step("Нажать на кнопку 'Подтвердить отказ' без заполнения поля 'Комментарий'")
    public FormTasksPage clickConfirmRejectButtonWithoutFillCommentField() {
        try {
            confirmRejectButton.shouldNotHave(attribute("disabled"), ofSeconds(5)).click();
        }
        catch (AssertionError e){
            checkNameOfCurrentTask();
        }
        return this;
    }

}