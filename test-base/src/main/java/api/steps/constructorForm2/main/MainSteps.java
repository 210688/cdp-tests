package api.steps.constructorForm2.main;

import api.model.response.formActions.FormActionsResponse;
import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;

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

    public static void checkStructureFormActions(Response response,
                                                 String expectedGuid,
                                                 String expectedCode,
                                                 int expectedId,
                                                 String expectedName) {

        step("Проверить структуру формы возможностей с guid " + expectedGuid, () -> {

            FormActionsResponse obj = response.as(FormActionsResponse.class);

            SoftAssertions softly = new SoftAssertions();

            softly.assertThat(obj.getGuid())
                    .as("Проверить уникальность guid")
                    .isEqualTo(expectedGuid);

            softly.assertThat(obj.getCode())
                    .as("Проверить уникальность code")
                    .isEqualTo(expectedCode);

            softly.assertThat(obj.getId())
                    .as("Проверить уникальность id")
                    .isEqualTo(expectedId);

            softly.assertThat(obj.getName())
                    .as("Проверить уникальность name")
                    .isEqualTo(expectedName);

            softly.assertAll();
        });
    }
}