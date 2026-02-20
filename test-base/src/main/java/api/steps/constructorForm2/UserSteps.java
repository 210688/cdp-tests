package api.steps.constructorForm2;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.cdp_2.UserDto;

import static authorization.constructorForm2.spec.AuthorizationSpec.getConstructorForm2ServiceUser;
import static data.endpoints.ConstructorFormEndpoint.GET_USER_BY_ID;
import static data.endpoints.ConstructorFormEndpoint.GET_USER_BY_USER_NAME;
import static helpers.BaseApiSteps.checkStatusCode;

public class UserSteps {

    @Step("Получить пользователя по логину: {username}")
    public static UserDto getUserByUserName(String username, int expectedStatusCode) {
        Response response = getConstructorForm2ServiceUser()
                .get(GET_USER_BY_USER_NAME.getUrlWithParams(username))
                .then()
                .log().all()
                .extract().response();
        checkStatusCode(response.statusCode(), expectedStatusCode);
        return response.as(UserDto.class);
    }

    @Step("Получить пользователя по id: {username}")
    public static UserDto getUserById(String username, int expectedStatusCode) {
        Response response = getConstructorForm2ServiceUser()
                .get(GET_USER_BY_ID.getUrlWithParams(username))
                .then()
                .log().all()
                .extract().response();
        checkStatusCode(response.statusCode(), expectedStatusCode);
        return response.as(UserDto.class);
    }
}