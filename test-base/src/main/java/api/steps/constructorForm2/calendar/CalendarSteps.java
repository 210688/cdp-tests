package api.steps.constructorForm2.calendar;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.cdp_2.UserRegistrationRequest;

import static authorization.constructorForm2.spec.AuthorizationSpec.getConstructorForm2ServiceUser;
import static data.endpoints.ConstructorFormEndpoint.CREATE_USER;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

public class CalendarSteps {

    public static Response registryUser(UserRegistrationRequest userDto, int expectedStatus) {
       return step("Регистрация пользователя в Конструктор Форм", () -> {
            String url = CREATE_USER.getUrlWithParams();

            Response response = getConstructorForm2ServiceUser()
                    .body(userDto)
                    .log().body()
                    .put(url)
                    .then()
                    .log().all()
                    .extract()
                    .response();

            checkStatusCode(response.statusCode(), expectedStatus);
           return response;
        });
    }

    @Step("Проверить успешную регистрацию пользователя")
    public static void checkSuccessfulRegistration(Response response) {
        Boolean result = Boolean.valueOf(response.asString().trim());
        assertThat(result)
                .as("Регистрация должна вернуть true")
                .isTrue();
    }
}
