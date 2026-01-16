package ru.mos.newsmart.cdp2;

import helpers.junit.annotations.cdp_2.AuthorizedAs;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.Owner;
import io.restassured.response.Response;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import static authorization.spec.cdp_2.AuthorizationSpec.givenServiceUser;
import static helpers.BaseApiSteps.checkStatusCode;

@ServiceUser
public class RegressionCdp2Tests {

    @Test
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp2")})
    void checkUserInOrganizationEo() {
       Response response = givenServiceUser()
                .when()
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
