package api.steps.cdp.bpmManager;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static authorization.spec.AuthSpec.getSpecWithUser;
import static data.endpoints.Endpoints.BPM_MANAGER_BPMYTASKS;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;

public class BpmManagerApiSteps {
    private static final RequestSpecification specServiceUser = getSpecWithUser(4);

    private static RequestSpecification givenServiceUser() {
        return given(specServiceUser);
    }

    public static void checkThatTheRequestIsBeingSentAndReceiveCode200(String code, int httpStatusCode) {

        step("Проверить, что запрос отправляется и приходит код 200", () -> {
            Response response = givenServiceUser()
                    .body(code)
                    .post(BPM_MANAGER_BPMYTASKS)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }
}
