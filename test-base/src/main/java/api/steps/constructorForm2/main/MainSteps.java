package api.steps.constructorForm2.main;

import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;

import java.util.Map;

import static authorization.constructorForm2.spec.AuthorizationSpec.getConstructorForm2ServiceUser;
import static data.endpoints.ConstructorFormEndpoint.GET_OBJECT_FORM;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;

public class MainSteps {

    public static Response getObjectFormAction(String formObject) {
        return step("Получить структуру формы Возможностей", () -> {
            Response response = getConstructorForm2ServiceUser()
                    .get(GET_OBJECT_FORM.getUrlWithParams(formObject))
                    .then()
                    .log().all()
                    .extract().response();
            checkStatusCode(response.statusCode(), 200);
            return response;
        });
    }

    public static void checkStructureFormActions(Response response, String expectedGuid, String expectedCode, int expectedId, String expectedName) {
        step("Проверить структуру формы возможностей с guid " + expectedGuid, () -> {
            Map<String, Object> object = response.as(Map.class);
            SoftAssertions softly = new SoftAssertions();
            softly.assertThat(object.get("guid"))
                    .as("Проверить уникальность guid")
                    .isEqualTo(expectedGuid);

            softly.assertThat(object.get("code"))
                    .as("Проверить уникальность code")
                    .isEqualTo(expectedCode);

            softly.assertThat(object.get("id"))
                    .as("Проверить уникальность id")
                    .isEqualTo(expectedId);

            softly.assertThat(object.get("name"))
                    .as("Проверить уникальность name")
                    .isEqualTo(expectedName);
            softly.assertAll();
        });
    }
}