package api.steps.constructorForm2;

import io.restassured.response.Response;
import models.dictionary.dictionaryPivotInstanceId.FormElementModel;

import java.util.UUID;

import static data.endpoints.ConstructorFormEndpoint.GET_INSTANCE_ID_ENDPOINT;
import static io.qameta.allure.Allure.step;
import static java.net.HttpURLConnection.HTTP_OK;
import static org.assertj.core.api.Assertions.assertThat;

public class PivotInstanceSteps extends BaseSteps {

    public static String getPivotInstanceId(String formId) {
        return step(
                "Получить instanceId для формы " + formId,
                () -> fetchPivotInstanceId(formId)
        );
    }

    private static String fetchPivotInstanceId(String formId) {
        String url = GET_INSTANCE_ID_ENDPOINT.getUrlWithParams(formId);

        Response response = postWithCheck(url, HTTP_OK);

        FormElementModel form = response.as(FormElementModel.class);
        String instanceId = form.getInstanceId();

        if (instanceId == null || instanceId.isBlank()) {
            throw new IllegalStateException("instanceId отсутствует или значение пустое");
        }
        return instanceId;
    }

    public static void verifyInstanceIdIsValidUuid(String instanceId) {
        step("Проверить, что instanceId присутствует в ответе и является корректным UUID", () -> {
            assertThat(instanceId)
                    .as("instanceId не должен быть пустым")
                    .isNotNull()
                    .isNotEmpty();
            UUID.fromString(instanceId);
        });
    }
}