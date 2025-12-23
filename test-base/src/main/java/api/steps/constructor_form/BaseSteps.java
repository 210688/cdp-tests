package api.steps.constructor_form;

import io.restassured.response.Response;
import models.constructorForm.ObjectDto;
import models.constructorForm.RequestBodyModel;

import java.util.List;

import static authorization.spec.AuthSpec.givenServiceUserCdpV2;
import static data.endpoints.ConstructorFormEndpoint.*;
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

    /**
     * Отправка запроса на создание формы.
     */
    public static ObjectDto createObjectData(ObjectDto objectData, int expectedStatus) {
        Response response = givenServiceUserCdpV2()
                .body(objectData)
                .post(META_OBJECT_ENDPOINT.getUrl())
                .then()
                .log().all()
                .extract().response();
        checkStatusCode(response.statusCode(), expectedStatus);
        return response.as(ObjectDto.class);
    }

    public static Response deleteObjects(List<Integer> objectIds) {
        return givenServiceUserCdpV2()
                .body(objectIds)
                .delete(DELETE_OBJECTS_ENDPOINT.getUrl())
                .then()
                .extract()
                .response();
    }
}
