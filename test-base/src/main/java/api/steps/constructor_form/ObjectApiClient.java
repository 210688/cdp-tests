package api.steps.constructor_form;

import io.restassured.response.Response;
import models.constructorForm.ObjectDto;

import java.util.List;

import static authorization.spec.AuthSpec.givenServiceUserCdpV2;
import static data.endpoints.ConstructorFormEndpoint.DELETE_OBJECTS_ENDPOINT;
import static data.endpoints.ConstructorFormEndpoint.META_OBJECT_ENDPOINT;
import static helpers.BaseApiSteps.checkStatusCode;

public class ObjectApiClient {

    /**
     * Отправка запроса на создание формы.
     */
    public static ObjectDto createObjectData(ObjectDto objectData) {
        Response response = givenServiceUserCdpV2()
                .body(objectData)
                .post(META_OBJECT_ENDPOINT.getUrl())
                .then()
                .extract().response();
        checkStatusCode(response.statusCode(), 200);
        return response.as(ObjectDto.class);
    }

    public static Response deleteObjects(List<Integer> objectIds) {
        return givenServiceUserCdpV2()
                .body(objectIds)
                .delete(DELETE_OBJECTS_ENDPOINT.getUrl())
                .then()
                .log().all()
                .extract()
                .response();
    }
}
