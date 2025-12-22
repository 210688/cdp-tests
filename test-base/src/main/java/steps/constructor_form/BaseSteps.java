package steps.constructor_form;

import io.restassured.response.Response;
import models.constructorForm.RequestBodyModel;

import static authorization.spec.AuthSpec.givenServiceUserCdpV2;
import static data.endpoints.ConstructorFormEndpoint.CLOSE_INSTANCE_ENDPOINT;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;

public abstract class BaseSteps {

    protected static Response postWithCheck(String url, int httpStatusCode) {
        Response response = givenServiceUserCdpV2()
                .body(new RequestBodyModel())
                .post(url)
                .then()
                .extract()
                .response();

        checkStatusCode(response.statusCode(), httpStatusCode);
        return response;
    }

    public static void closeInstance(String instanceId, int httpStatusCode) {
        String url = CLOSE_INSTANCE_ENDPOINT.getUrlWithValue(instanceId);
        step("Закрытие инстанса: " + instanceId, () -> {
            postWithCheck(url, httpStatusCode);
        });
    }
}
