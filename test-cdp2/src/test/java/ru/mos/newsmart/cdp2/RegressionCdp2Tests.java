package ru.mos.newsmart.cdp2;

import io.qameta.allure.Owner;
import io.restassured.response.Response;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import static authorization.spec.AuthSpec.givenServiceUserCdpV2;
import static helpers.BaseApiSteps.checkStatusCode;

//import helper.junit.annotations.Annotation;
//import io.qameta.allure.AllureId;
//import io.qameta.allure.Description;
//import io.qameta.allure.Owner;
//import io.restassured.response.Response;
//import models.cdp.user.UserModelItem;
//import models.cdp.roles.RoleModelItem;
//import org.junit.jupiter.api.*;
//
//import java.util.List;
//
//import static api.steps.cdp.mdm.MdmSteps.checkUserInfo;
//import static helpers.BaseApiSteps.checkStatusCode;
//import static steps.AssertionService.checkUserInGroup;
//
//
public class RegressionCdp2Tests {

    @Test
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp2")})
    void checkUserInOrganizationEo() {
        Response response = givenServiceUserCdpV2()
                .get("/dictionaries/")
                .then()
                .extract().response();
        checkStatusCode(response.statusCode(), 200);
    }
}
//
//    @Test
//    @Disabled
//    void getSource() {
//        Response response = getAuthorizationBearTokenForCdp()
//                .get("camunda7-integration/api/CamundaDataSources/GetSources")
//                .then()
//                .extract().response();
//        checkStatusCode(response.statusCode(), 200);//
//    }
//
//    }
//
//    @Test
//    @Disabled
//    @AllureId("28642")
//    @Owner("Soldatov")
//    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp2")})
//    @DisplayName("Наличие пользователя 'cdp_autotest' в группе с ролью 'Эксплуатирующая организация' ")
//    @Description("Проверить, что пользователь 'cdp_autotest' есть в группе с ролью'Эксплуатирующая организация'")
//    void checkUserInGroupEo() {
//        RoleModelItem[] roleModelItems = listRoles(200);
//        checkUserInGroup(
//                List.of(roleModelItems),
//                "cdp_autotest",
//                "Эксплуатирующая организация (ЭО)"
//        );
//    }
//}
