package ru.mos.newsmart.cdp2;

import data.enums.cdp_2.TestUser;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.Owner;
import io.restassured.response.Response;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;
import static helpers.BaseApiSteps.checkStatusCode;


public class RegressionCdp2Tests {

    @Test
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp2")})
    @ServiceUser()
    void checkUserInOrganizationEo(TestUser user) {
         Response response = givenAs()
                .when()
                .get("/dictionaries/")
                .then()
                .extract().response();
        checkStatusCode(response.statusCode(), 200);
    }
}