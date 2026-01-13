package ru.mos.newsmart.cdp2;

import helpers.junit.CdpV2RestAssuredAuthExtension;
import io.qameta.allure.Owner;
import io.restassured.response.Response;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static authorization.spec.AuthSpec.givenServiceUserCdpV2;
import static data.enums.TestUser.SERVICE_USER_CDP_V2;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.restassured.RestAssured.given;

public class RegressionCdp2Tests {

    private static final int USER_ID = 1;
    @RegisterExtension
    static CdpV2RestAssuredAuthExtension auth =
            new CdpV2RestAssuredAuthExtension(USER_ID);
    @Test
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp2")})
    void checkUserInOrganizationEo() {
        given()
                .log().headers()
                .when()
                .get("/dictionaries/")
                .then()
                .statusCode(200);
/*                .extract().response();
        checkStatusCode(response.statusCode(), 200);*/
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
