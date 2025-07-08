package ru.mos.smart;/*
package ru.mos.smart.tests.cdp;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static ru.mos.smart.helpers.AuthorizationHelper.CLIENT_ID;

public class LoginKeycloakServiceTest {


    @Test
    public void testLogin() {
        RestAssured.baseURI = "https://smart-id-test.mos.ru";

        Response response = RestAssured.given()
                .auth()
                .preemptive()
                .//basic(CLIENT_ID, CLIENT_SECRET)
                .//formParam("username", USERNAME)
                .formParam("password", PASSWORD)
                .formParam("grant_type", GRANT_TYPE)
                .formParam("refresh_token", "refreshToken")
                          .when()
                .post("/iam/auth/realms/master/protocol/openid-connect/token");

        if (response.getStatusCode() == 200) {
            String accessToken = response.jsonPath().getString("access_token");
            System.out.println("Access Token: " + accessToken);
        } else {
            System.out.println("Failed to obtain access token. Status code: " + response.getStatusCode());
            System.out.println("Response body: " + response.getBody().asString());
        }
    }
}
*/
