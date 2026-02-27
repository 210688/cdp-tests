package ru.mos.smart.cdp.ui;

import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageAndLcsOnly;
import helpers.junit.annotations.UserParameter;
import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.testBase.CdpTestBase;

import static data.enums.NamesOfFieldsInBpm.*;
import static data.enums.OpportunityList.CREATE_A_REQUEST_FOR_AERIAL_PHOTOGRAPHY;
import static data.enums.Sidebar.OPPORTUNITIES;
import static data.enums.Sidebar.SERVICES_AND_FUNCTION;


@Epic("OASI")
@Feature("CDP")
@Story("BPM")
public class BpmTest extends CdpTestBase {

    @Test
    @Comment(description = "Создание БП запрещено на продуктивной среде, дроны отключены на всех площадках по поручению ДИТ")
    @AllureId("21193")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(15)
    @Tags({@Tag("negative"), @Tag("onlyStageAndPreprod"), @Tag("bpm"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"),
            @Tag("form-data"), @Tag("mdm"), @Tag("bpm-manager"), @Tag("flaky")})
    @OnPreprodAndStageAndLcsOnly
    @DisplayName("Удалить заявку \"Согласовать заявку на аэрофотосъемку\"")
    @Description("Проверить, что заявка \"Создать заявку на аэрофотосъемку\" удаляется успешно")
    void deleteRequestCreateRequestForAerialPhotography() {
        sidebarPage
                .clickSidebarMenu(SERVICES_AND_FUNCTION)
                .goToSubMenu(SERVICES_AND_FUNCTION, OPPORTUNITIES);
        actionsPage
                .openToBusinessProcess(CREATE_A_REQUEST_FOR_AERIAL_PHOTOGRAPHY);
        bpmPage
                .fillInTheFieldOrganizationInitiatingTheApplication(BSA_LUZHNIKI)
                .fillInTheObjectNameField(VDNH_NORTH_BUS_STATION)
                .fillInTheSurveyTypeField(PANORAMA)
                .fillInTheShootingRequirementField(SHOOTING_REQUIREMENTS)
                .selectPriority(SHORT)
                .selectDate()
                .fillInTheMaterialCategoryField(FOR_PUBLIC_ACCESS)
                .clickTheCreateRequestButton()
                .checkTheLoadingOfTheTasksPage()
                .openTaskApproveRequestForAerialPhotography()
                .clickOnTheTakeButton()
                .clickTheDeleteButton()
                .checkPopupOpening()
                .enterTheReasonInTheField("Тест")
                .clickTheDeleteButtonInThePopup()
                .checkThatTheTaskHasBeenDeleted();
    }
}

