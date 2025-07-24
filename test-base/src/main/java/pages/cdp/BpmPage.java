package pages.cdp;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import data.enums.NamesOfFieldsInBpm;
import io.qameta.allure.Step;

import java.time.Duration;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byName;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;
import static utils.TimeoutProviderForDifferentEnvironments.uiTimeout;

public class BpmPage {
    private final ElementsCollection
            chooseAName = $$(".ng-option-label"),
            selectTheDesiredName = $$(".ng-dropdown-panel"),
            selectPanorama = $$(".ng-dropdown-panel"),
            selectShort = $$(".ng-option-label"),
            forPublicAccess = $$(".ng-option-label"),
            taskHasBeenDeleted = $$(".semibold.mobile-task-title");
    private final SelenideElement
            fieldOrganizationInitiatingTheApplication = $(byName("initiator_org")),
            objectNameField = $(byName("object")),
            surveyTypeField = $(byName("shooting_type")),
            shootingRequirementField = $(byName("requirements")),
            priority = $(byName("priority_type")),
            materialCategoryField = $(byName("materialsCategory")),
            date = $("input[placeholder='__.__.____']"),
            loadingOfTheTasksPage = $(".m-r-xs"),
            aerialPhotography = $x("//tbody/tr[1]/td[2]/a[1]/span[1]"),
            takeButton = $(byText("Взять")),
            createRequestButton = $(byText("Создать заявку")),
            deleteButton = $(byText("Удалить")),
            popupOpening = $(byText("Вы действительно хотите удалить заявку?")),
            reasonInTheField = $("#deleteReason"),
            deleteButtonInThePopup = $(".btn-warning");
    @Step("Заполнить поле \"Организация-инициатор заявки\"")
    public BpmPage fillInTheFieldOrganizationInitiatingTheApplication(NamesOfFieldsInBpm namesOfFieldsInBpm) {
        switchTo().window(1);
        fieldOrganizationInitiatingTheApplication.click();
        chooseAName.findBy(text(namesOfFieldsInBpm.getValue())).click();
        return this;
    }

    @Step("Заполнить поле \"Наименование объекта\"")
    public BpmPage fillInTheObjectNameField(NamesOfFieldsInBpm namesOfFieldsInBpm) {
        objectNameField.click();
        selectTheDesiredName.findBy(text(namesOfFieldsInBpm.getValue())).click();
        return this;
    }

    @Step("Заполнить поле \"Тип съёмки\"")
    public BpmPage fillInTheSurveyTypeField(NamesOfFieldsInBpm namesOfFieldsInBpm) {
        surveyTypeField.click();
        selectPanorama.findBy(text(namesOfFieldsInBpm.getValue())).click();
        return this;
    }

    @Step("Заполнить поле \"Требование к съёмке\"")
    public BpmPage fillInTheShootingRequirementField(NamesOfFieldsInBpm namesOfFieldsInBpm) {
        shootingRequirementField.setValue(namesOfFieldsInBpm.getValue());
        return this;
    }

    @Step("Выбрать приоритет")
    public BpmPage selectPriority(NamesOfFieldsInBpm namesOfFieldsInBpm) {
        priority.click();
        selectShort.findBy(text(namesOfFieldsInBpm.getValue())).click();
        return this;
    }

    @Step("Заполнить поле \"Категория материалов\"")
    public BpmPage fillInTheMaterialCategoryField(NamesOfFieldsInBpm namesOfFieldsInBpm) {
        materialCategoryField.click();
        forPublicAccess.findBy(text(namesOfFieldsInBpm.getValue())).click();
        return this;
    }

    @Step("Выбрать дату")
    public BpmPage selectDate() {
        date.setValue("05.04.2024").pressEnter();
        return this;
    }

    @Step("Нажать кнопку \"Создать завку\"")
    public BpmPage clickTheCreateRequestButton() {
        createRequestButton.click();
        return this;
    }

    @Step("Проверить загрузку страницы \"Задачи\"")
    public BpmPage checkTheLoadingOfTheTasksPage() {
        loadingOfTheTasksPage.shouldHave(text("Все задачи"), defaultTimeout());
        return this;
    }

    @Step("Открыть задачу \"Согласовать заявку на аэрофотосъёмку\"")
    public BpmPage openTaskApproveRequestForAerialPhotography() {
        aerialPhotography.click();
        return this;
    }

    @Step("Нажать на кнопку \"Взять\"")
    public BpmPage clickOnTheTakeButton() {
        takeButton.click();
        return this;
    }

    @Step("Нажать кнопку \"Удалить\"")
    public BpmPage clickTheDeleteButton() {
        deleteButton.click();
        return this;
    }

    @Step("Проверить открытие попапа")
    public BpmPage checkPopupOpening() {
        popupOpening.shouldBe(visible);
        return this;
    }

    @Step("Ввести в поле причину")
    public BpmPage enterTheReasonInTheField(String text) {
        reasonInTheField.setValue(text).shouldBe(visible, defaultTimeout());
        return this;
    }

    @Step("Нажать кнопку \"Удалить\" в попапе")
    public BpmPage clickTheDeleteButtonInThePopup() {
        deleteButtonInThePopup.click();
        return this;
    }

    @Step("Проверить, что задача удалилась")
    public void checkThatTheTaskHasBeenDeleted() {
        taskHasBeenDeleted.get(0).shouldNotHave(text("Согласовать заявку на аэрофотосъемку"), uiTimeout());

    }
}