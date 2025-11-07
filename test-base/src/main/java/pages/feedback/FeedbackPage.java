package pages.feedback;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import config.ConfigHelper;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selectors.byTitle;
import static com.codeborne.selenide.Selenide.*;
import static data.endpoints.ConstructorFormEndpoint.OPEN_FROM_BUILDER_CDPMAIN;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;
import static utils.TimeoutProviderForDifferentEnvironments.uiTimeout;

public class FeedbackPage {

    private final SelenideElement
            chooseAnother = $(byText("Другое")),
            fillSubject = $("#formly_26_trv-input_54edfbf6-8065-4b01-8842-eb31a28b66d7_1"),
            fillInTheDetaile = $(".no-scroll"),
            fillErrorPage = $("#formly_32_trv-input_d8e5f7de-0e8f-48ec-bf2e-c45ac062f260_1"),
            clickSend = $(byText("Отправить")),
            checkThatTheLetterWasSent = $(byText("Письмо отправлено!"));


    private final ElementsCollection
            fillType = $$(".selector-parameters-item__value");

    @Step("Заполнить поле \"Тип обращения\"")
    public FeedbackPage fillTypeOfRequest() {
        switchTo().window(1);
        fillType.get(0).click();
        chooseAnother.click();
        return this;
    }

    @Step("Заполнить поле \"Тема обращения\"")
    public FeedbackPage fillSubjectField() {
        fillSubject.setValue("Тест").shouldHave(visible, defaultTimeout());
        return this;
    }

    @Step("Заполнить поле \"Подробное описание:\"")
    public FeedbackPage fillInTheDetailedDescriptionField() {
        fillInTheDetaile.setValue("Тест");
        return this;
    }

    @Step("Заполнить поле \"Ссылка на страницу с ошибкой\"")
    public FeedbackPage fillErrorPageLinkField() {
        fillErrorPage.setValue(ConfigHelper.getWebUrl());
        clickSend.click();
        return this;
    }

    @Step("Проверить, что письмо отправилось успешно!")
    public FeedbackPage checkThatTheLetterWasSentSuccessfully() {
        checkThatTheLetterWasSent.shouldBe(visible);
        return this;
    }

    @Step("Открыть КФ cdpmain")
    public FeedbackPage openCfCdpmain() {
        open((OPEN_FROM_BUILDER_CDPMAIN.getUrl()));
        return this;
    }

    @Step("Проверить, что страница КФ открылась")
    public FeedbackPage checkThatTheCfPageHasOpened() {
        $(".home__title__container").shouldHave(text("Main"), uiTimeout());
        return this;
    }

    @Step("Нажать на кнопку \"Навигатор\"")
    public FeedbackPage clickOnTheNavigatorButton() {
        $("[tab-controls='navigator']").click();
        return this;
    }

    @Step("Ввести в поле \"Найти объекты\" справочник \"dict_appeals\"")
    public FeedbackPage enterTheDictAppealsDirectoryInTheFindObjectsField() {
        $("[placeholder='Найти объекты']").setValue("dict_appeals");
        return this;
    }

    @Step("Нажать на справочник \"Обращения\"")
    public FeedbackPage clickOnTheDirectoryAppeals() {
        $(byText("Обращения")).doubleClick();
        return this;
    }

    @Step("Проверить, что открылся справочник \"Обращения\"")
    public FeedbackPage checkThatTheAppealsDirectoryHasOpened() {
        $("[title='Обращения']").shouldBe(visible);
        return this;
    }

    @Step("Нажать на элемент лонин пользователя \"cdp-test34\"")
    public FeedbackPage selectAllAndClickDeleteUserRecordsTest_Regression() {
        // Находим все элементы с текстом "cdp-test34" (предположительно, строки таблицы)
        //sleep(15000);
        ElementsCollection userElements = $$(byText("cdp-test34")).shouldHave(sizeGreaterThan(0));;
        if (userElements.size() > 0) {
            // Кликаем на первый элемент без модификаторов, чтобы начать выделение
            userElements.first().click();
            // Для остальных элементов кликаем с зажатым Ctrl, чтобы добавить их к выделению (множественный выбор)
            for (int i = 1; i < userElements.size(); i++) {
                actions().keyDown(Keys.CONTROL).click(userElements.get(i)).keyUp(Keys.CONTROL).perform();            }
            // Ожидаем, пока кнопка удаления станет активной (enabled), и кликаем на неё
            $("[title='Удалить элемент']").shouldBe(enabled).click();
        }
            return this;
        }

    @Step("Нажать на кнопку \"Удалить элемент\"")
    public FeedbackPage clickOnTheDeleteElementButton() {
        $("[title='Удалить элемент']").click();
        return this;
    }

    @Step("Проверить, что открылся попап \"Удаление элементов\"")
    public FeedbackPage checkThatTheDeleteElementsPopupHasOpened() {
        $(".modal-title").shouldHave(text("Удаление элементов"));
        return this;
    }

    @Step("Нажать на кнопку \"Да, удалить\"")
    public FeedbackPage clickOnTheYesDeleteButton() {
        $(byText("Да, удалить")).click();
        return this;
    }

    @Step("Нажать на кнопку \"Обновить\"")
    public FeedbackPage clickOnTheUpdateButton() {
        $$(".ui-iconbutton__icon.trvi-refresh").get(1).click();
        return this;
    }

    @Step("Нажать на кнопку \"Сохранить\"")
    public FeedbackPage clickOnTheSaveButton() {
        $(byText("Сохранить")).click();
        return this;
    }

    @Step("Проверить, что удалился элемент \"cdp-test34\"")
    public FeedbackPage checkThatTheTest_RegressionElementHasBeenRemoved() {
        $(byText("cdp-test34")).shouldNot(exist);
        return this;
    }
}


