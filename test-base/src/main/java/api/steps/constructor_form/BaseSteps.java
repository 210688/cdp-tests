package api.steps.constructor_form;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.constructorForm.SuccessObjectDto;
import models.constructorForm.RequestBodyModel;

import java.util.List;

import static authorization.spec.AuthSpec.givenServiceUserCdpV2;
import static data.endpoints.ConstructorFormEndpoint.*;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;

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
     * Отправка запроса и получение тела ответа
     */
    static String createObjectData(SuccessObjectDto requestBody, int expectedStatus) {
        Response response = givenServiceUserCdpV2()
                .body(requestBody)
                .post(META_OBJECT_ENDPOINT.getUrl())
                .then()
                .log().all()
                .extract()
                .response();
        checkStatusCode(response.statusCode(), expectedStatus);

        return response.getBody().asString();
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
