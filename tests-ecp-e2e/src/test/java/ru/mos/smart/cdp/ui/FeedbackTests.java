package ru.mos.smart.cdp.ui;

import helpers.junit.annotations.*;
import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.testBase.CdpTestBase;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static data.endpoints.ConstructorFormEndpoint.OPEN_FROM_BUILDER_CDPMAIN;
import static data.enums.OpportunityList.FEEDBACK_FORM;
import static data.enums.Sidebar.OPPORTUNITIES;
import static data.enums.Sidebar.SERVICES_AND_FUNCTION;

@Epic("OASI")
@Feature("CDP")
@Story("FEEDBACK")
@UserParameter(1)
@Layer("ui")
public class FeedbackTests extends CdpTestBase {

    @Test
    @Comment("Надо разобраться куда отправляется письмо и как-то чистить их? Конструктор Форм локаторы отсутствуют")
    @AllureId("17114")
    @Owner("Soldatov")
    @Component("FEEDBACK")
    @OnPreprodAndStageOnly
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("onlyStageAndPreprod"), @Tag("feedback"), @Tag("platform")})
    @DisplayName("Возможность инициировать обращение в техническую поддержку.")
    @Description("Проверить, что отправляется письмо в тех поддержку")
    void SupportRequestForward() {
        sidebarPage
                .clickSidebarMenu(SERVICES_AND_FUNCTION)
                .goToSubMenu(SERVICES_AND_FUNCTION, OPPORTUNITIES);
        actionsPage
                .openToBusinessProcess(FEEDBACK_FORM);
        feedbackPage
                .fillTypeOfRequest()
                .fillSubjectField()
                .fillInTheDetailedDescriptionField()
                .fillErrorPageLinkField()
                .checkThatTheLetterWasSentSuccessfully()
                .openCfCdpmain()
                .checkThatTheCfPageHasOpened()
                .clickOnTheNavigatorButton()
                .enterTheDictAppealsDirectoryInTheFindObjectsField()
                .clickOnTheDirectoryAppeals()
                .checkThatTheAppealsDirectoryHasOpened()
                .clickOnTheUsersLoginElementTest_Regression()
                .clickOnTheDeleteElementButton()
                .checkThatTheDeleteElementsPopupHasOpened()
                .clickOnTheYesDeleteButton()
                .clickOnTheUpdateButton()
                .clickOnTheSaveButton()
                .clickOnTheUpdateButton()
                .checkThatTheTest_RegressionElementHasBeenRemoved();
        //open((OPEN_FROM_BUILDER_CDPMAIN.getUrl()));
        //  $(".home__title__container").shouldHave(text("Main"));
        // $("[tab-controls='navigator']").click();
        // $("[placeholder='Найти объекты']").setValue("dict_appeals");
        //$(byText("Обращения")).doubleClick();
        // $(byText("Обращения")).shouldHave(text("Обращения"));
        // $(byText("test_regression")).click();
        // $("[title='Удалить элемент']").click();
        // $(".modal-title").shouldHave(text("Удаление элементов"));
        //$(byText("Да, удалить")).click();
        // $$(".ui-iconbutton__icon.trvi-refresh").get(1).click();
        //$(byText("Сохранить")).click();
        //$$(".ui-iconbutton__icon.trvi-refresh").get(1).click();
                // $(byText("test_regression")).shouldNot(exist);
    }
}

