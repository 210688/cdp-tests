package api.steps.constructorForm2;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.constructorForm.DeleteMetaObjectStateDto;
import models.constructorForm.RequestBodyModel;
import models.constructorForm.SuccessObjectDto;

import java.util.List;

import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;
import static authorization.constructorForm2.spec.AuthorizationSpec.givenAsServiceUser;
import static data.endpoints.ConstructorFormEndpoint.*;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;

public abstract class BaseSteps {

    protected static Response postWithCheck(String url, int httpStatusCode) {
        Response response = givenAs()
                .body(new RequestBodyModel())
                .post(url)
                .then()
                .extract()
                .response();

        checkStatusCode(response.statusCode(), httpStatusCode);
        return response;
    }

    public static List<DeleteMetaObjectStateDto> deleteObjects(List<Integer> objectIds) {
        return step("Удалить объекты: " + objectIds, () ->
                givenAs()
                        .body(objectIds)
                        .delete(DELETE_OBJECTS_ENDPOINT.getUrl())
                        .then()
                        .statusCode(200)
                        .extract()
                        .body()
                        .jsonPath()
                        .getList(".", DeleteMetaObjectStateDto.class)
        );
    }

    public static Response deleteObjectsAsService(List<Integer> objectIds) {
        return givenAsServiceUser()
                .body(objectIds)
                .delete(DELETE_OBJECTS_ENDPOINT.getUrl())
                .then()
                .extract()
                .response();
    }


    public static void closeInstance(String instanceId, int httpStatusCode) {
        String url = CLOSE_INSTANCE_ENDPOINT.getUrlWithParams(instanceId);
        step("Закрытие инстанса: " + instanceId, () -> {
            postWithCheck(url, httpStatusCode);
        });
    }

    /**
     * Отправка запроса и получение тела ответа
     */
    static String createObjectData(SuccessObjectDto requestBody, int expectedStatus) {
        Response response = givenAs()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(requestBody)
                .post(META_OBJECT_ENDPOINT.getUrl())
                .then()
                .extract()
                .response();

        System.out.println("STATUS = " + response.statusCode());
        System.out.println("CONTENT-TYPE = " + response.contentType());
        System.out.println("BODY = \n" + response.getBody().asString());

        checkStatusCode(response.statusCode(), expectedStatus);

        return response.getBody().asString();
    }
}
