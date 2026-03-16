package api.steps.cdp.bpmManager;

import io.restassured.response.Response;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.BpmEndpoint.BPM_MANAGER_BPMYTASKS;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;

public class BpmManagerApiSteps {


    public static void checkThatTheRequestIsBeingSentAndReceiveCode200(String code, int httpStatusCode) {

        step("Проверить, что запрос отправляется и приходит код 200", () -> {
            Response response = givenServiceUser()
                    .body(code)
                    .post(BPM_MANAGER_BPMYTASKS.getUrl())
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }
}
