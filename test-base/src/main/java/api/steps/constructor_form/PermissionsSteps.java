package api.steps.constructor_form;

import io.restassured.response.Response;

import java.util.List;

import static authorization.spec.cdp_2.AuthorizationSpec.givenServiceUser;
import static data.endpoints.ConstructorFormEndpoint.SEARCH_USERS_FOR_USER_NAME;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static java.lang.String.format;

public class PermissionsSteps {

    public String searchUserForConstructorForm(String userName, int expectedStatusCode) {
        return step(format("Поиск пользователя %s в Конструкторе Форм", userName), () -> {
            String url = SEARCH_USERS_FOR_USER_NAME.getUrlWithParams(userName); // TODO: API bug — Swagger описывает object, фактически возвращается array.
            // После фикса бэка заменить на response.as(ExtendedUserDto.class)

            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedStatusCode);
            List<String> ids = response.jsonPath().getList("id");
            if (ids == null || ids.isEmpty()) {
                throw new AssertionError("Пользователь с логином " + userName + " не найден");
            }

            return ids.get(0);
        });
    }


}
