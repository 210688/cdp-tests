package api.steps.cdp.bpmManager;

import io.restassured.response.Response;

import static authorization.spec.AuthSpec.givenAuthUser;
import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.BpmEndpoint.BPM_MANAGER_BPMYTASKS;
import static data.endpoints.BpmManagerEndpoint.BPM_MANAGER_APPREGISTRY_FORBP;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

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

    public static Response getAnApplicationForBusinessProcessFromTheBusinessProcessRegistry(String processDefinitionKey, String systemCode, int httpStatusCode) {
        return step("Получить прикладное приложение для бизнес-процесса из Реестра бизнес-процессов", () -> {
            String url = String.format("%s%s?systemCode=%s", BPM_MANAGER_APPREGISTRY_FORBP.getUrl(), processDefinitionKey, systemCode);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithOneEmptyFieldProcessDefinitionKey(String processDefinitionKey, String systemCode, int httpStatusCode) {
        return step("Получить прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с одним пустым полем \"processDefinitionKey\"", () -> {
            String url = String.format("%s%s?systemCode=%s", BPM_MANAGER_APPREGISTRY_FORBP.getUrl(), processDefinitionKey, systemCode);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeAreReceivingAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithOneEmptyProcessDefinitionKeyField(Response response) {
        step("Проверить, что получаем прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с одним пустым полем \"processDefinitionKey\"", () -> {
            assertThat(response.statusCode()).isEqualTo(404);

            // Assert: Проверяем Content-Type
            assertThat(response.contentType()).isEqualTo("text/html;charset=utf-8");

            // Assert: Проверяем тело — содержит стандартную HTML-страницу 404
            String responseBody = response.asString();
            assertThat(responseBody).contains("<h1>HTTP Status 404 – Not Found</h1>");
            assertThat(responseBody).contains("<title>HTTP Status 404 – Not Found</title>");
            assertThat(responseBody).contains("</html>");

            // Assert: Проверяем ключевые заголовки безопасности (опционально, но рекомендуется)
            assertThat(response.header("X-Content-Type-Options")).isEqualTo("nosniff");
            assertThat(response.header("X-Frame-Options")).isEqualTo("DENY");
            assertThat(response.header("Cache-Control")).contains("no-cache");
            assertThat(response.header("Content-Language")).isEqualTo("en");
        });
    }
}
