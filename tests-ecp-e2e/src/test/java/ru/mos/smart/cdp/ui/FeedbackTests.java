package ru.mos.smart.cdp.ui;

import helpers.junit.annotations.*;
import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.testBase.CdpTestBase;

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
    @Owner("Gordienko")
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
    }
}

