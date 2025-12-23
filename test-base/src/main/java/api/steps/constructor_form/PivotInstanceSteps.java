package api.steps.constructor_form;

import io.restassured.response.Response;
import models.dictionary.dictionaryPivotInstanceId.FormElementModel;

import static data.endpoints.ConstructorFormEndpoint.GET_INSTANCE_ID_ENDPOINT;
import static io.qameta.allure.Allure.step;
import static java.net.HttpURLConnection.HTTP_OK;

public class PivotInstanceSteps extends BaseSteps {

    public static String getPivotInstanceId(String formId) {
        return step(
                "Получить pivotInstanceId для формы " + formId,
                () -> fetchPivotInstanceId(formId)
        );
    }

    private static String fetchPivotInstanceId(String formId) {
        String url = GET_INSTANCE_ID_ENDPOINT.getUrlWithParams(formId);

        Response response = postWithCheck(url, HTTP_OK);

        FormElementModel form = response.as(FormElementModel.class);
        String instanceId = form.getInstanceId();

        if (instanceId == null || instanceId.isBlank()) {
            throw new IllegalStateException("pivotInstanceId отсутствует или пустое");
        }
        return instanceId;
    }
}
