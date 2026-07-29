package api.steps.cdp.bpmManager;

import io.restassured.response.Response;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.BpmManagerEndpoint.BPM_MANAGER_APPREGISTRY_ALL;
import static data.endpoints.BpmManagerEndpoint.BPM_MANAGER_BPMYTASKS;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;

public class BpmManagerApiSteps {


    public static void checkThatTheRequestIsBeingSentAndReceiveCode200(String code, int httpStatusCode) {

        step("Проверить, что запрос отправляется и приходит код 200", () -> {
            Response response = givenServiceUser()
                    .body(code)
                    .post(BPM_MANAGER_BPMYTASKS.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static Response getListOfApplicationApplications(String systemCode, int httpStatusCode) {
        return step("Получить список прикладных приложений", () -> {
            String url = String.format("/%s?systemCode=%s", BPM_MANAGER_APPREGISTRY_ALL.getUrl(), systemCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getListOfApplicationApplicationsWithOneEmptyFieldSystemCode(int httpStatusCode) {
        return step("Получить список прикладных приложений с одним пустым полем \"systemCode\"", () -> {
            String url = String.format("/%s/", BPM_MANAGER_APPREGISTRY_ALL.getUrl());
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}
