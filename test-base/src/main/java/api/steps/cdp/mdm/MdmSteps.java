package api.steps.cdp.mdm;

import io.restassured.response.Response;

import static authorization.spec.AuthSpec.getAuthCookieForConstructorForm;
import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.MdmEndpoint.WEEK_STATUS_DATE;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.IsEqual.equalTo;

public class MdmSteps {

    public static Response checkThatDateHasWeekStatus(String weekDate, int httpStatusCode) {
        return step("Проверить, что дата имеет статус выходного дня", () -> {
            String endpoint = WEEK_STATUS_DATE.getUrl().replace("{weekDate}", weekDate);
            Response response = givenServiceUser()
                    .get(endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkResponseDate(Response response, String expectedValue) {
        step("Проверить, что тело ответа соответствует ожидаемому значению", () -> {
            String responseBody = response.getBody().asString();
            assertThat("Response body должен быть '" + expectedValue + "'", responseBody, equalTo(expectedValue));
        });
    }

    public static Response getUserInfo(int httpStatusCode) {
        return step("Проверить, что в ответе приходят данные пользователя", () -> {
            Response response = givenServiceUser()
                    .get("/srv/mdm/api/v1/users/user/test_regression")
                    .then()
                    .log().all()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkUserInfo(Response response, String expectedAccountName) {
        step(format("Проверить, что в ответе приходит логин пользователя: '%s'", expectedAccountName), () -> {
            String actualAccountName = response.jsonPath().getString("accountName");
            assertThat(actualAccountName)
                    .as("Проверить логин пользователя")
                    .withFailMessage("Ожидаемый логин пользователя - %s, фактический - %s", expectedAccountName, actualAccountName)
                    .isEqualTo(expectedAccountName);
        });
    }

    public static Response getUserGroup(int httpStatusCode) {
        return step("Проверить, что в ответе приходят данные пользователя", () -> {
            Response response = getAuthCookieForConstructorForm()
                    .get("/srv/mdm/api/v1/users/userGroups/test_regression")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkUserGroup(Response response, String expectedAccountName) {
        step(format("Проверить, что в ответе приходит логин пользователя: '%s'", expectedAccountName), () -> {
            String actualAccountName = response.jsonPath().getString("accountName");
            assertThat(actualAccountName)
                    .as("Проверить логин пользователя")
                    .withFailMessage("Ожидаемый логин пользователя - %s, фактический - %s", expectedAccountName, actualAccountName)
                    .isEqualTo(expectedAccountName);
        });
    }
}
