package api.steps.cdp.bpmManager;

import io.restassured.response.Response;

import static io.qameta.allure.Allure.step;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationToken;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.Endpoints.BPM_MANAGER_BPMYTASKS;

public class BpmManagerApiSteps {
    public static void checkThatTheRequestIsBeingSentAndReceiveCode200(String code, int httpStatusCode) {
        step("Проверить, что запрос отправляется и приходит код 200", () -> {
            Response response = getAuthorizationToken()
                    .body(code)
                    .post(BPM_MANAGER_BPMYTASKS)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }
}
