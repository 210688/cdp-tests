package ru.mos.newsmart.cdp2;

import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.Owner;
import io.restassured.response.Response;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import static authorization.constructorForm2.spec.AuthorizationSpec.getConstructorForm2ServiceUser;
import static helpers.BaseApiSteps.checkStatusCode;

@ServiceUser
public class RegressionCdp2Tests {

    @Test
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp2")})
    void checkUserInOrganizationEo() {
       Response response = getConstructorForm2ServiceUser()
                .when()
                .get("/dictionaries/")
                .then()
                .extract().response();
        checkStatusCode(response.statusCode(), 200);
    }
}
