package api.steps.cdp.bpmManager;

import io.restassured.response.Response;
import models.cdp.erknm.ErknmData;

import java.util.Collections;
import java.util.List;

import static authorization.spec.AuthSpec.givenAuthUser;
import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.BpmManagerEndpoint.*;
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

    public static Response getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithOneEmptyFieldProcessDefinitionKey
            (String processDefinitionKey, String systemCode, int httpStatusCode) {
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

    public static Response getListOfApplicationApplicationsWithOneEmptyFieldSystemCode(
            int httpStatusCode) {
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

    public static void verifyThatWeAreReceivingAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithOneEmptyProcessDefinitionKeyField
            (Response response) {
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

    public static Response getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithOneEmptyFieldSystemCode
            (String processDefinitionKey, String systemCode, int httpStatusCode) {
        return step("Получить прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с одним пустым полем \"systemCode\"", () -> {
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

    public static ErknmData getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithTwoProcessDefinitionKey
            (String processDefinitionKey, String processDefinitionKeys, String systemCode, int httpStatusCode) {
        return step("Получить прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с двумя \"processDefinitionKey\"", () -> {
            String url = String.format("%s%s,%s?systemCode=%s", BPM_MANAGER_APPREGISTRY_FORBP.getUrl(), processDefinitionKey, processDefinitionKeys, systemCode);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreReceivingAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithTwoProcessDefinitionKey
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с двумя \"processDefinitionKey\"", () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithTwoSystemCode
            (String processDefinitionKey, String systemCode, String systemCodes, int httpStatusCode) {
        return step("Получить прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с двумя \"systemCode\"", () -> {
            String url = String.format("%s%s?systemCode=%s,%s", BPM_MANAGER_APPREGISTRY_FORBP.getUrl(), processDefinitionKey, systemCode, systemCodes);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreReceivingAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithTwoSystemCode
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с двумя \"systemCode\"", () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithAllFieldsEmpty
            (String processDefinitionKey, String systemCode, int httpStatusCode) {
        return step("Получить прикладное приложение для бизнес-процесса из Реестра бизнес-процессов со всеми пустыми полями", () -> {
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

    public static void verifyThatWeAreReceivingAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithAllFieldsEmpty
            (Response response) {
        step("Проверить, что получаем прикладное приложение для бизнес-процесса из Реестра бизнес-процессов со всеми пустыми полями", () -> {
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

    public static ErknmData getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryFromSpecialCharacters
            (String processDefinitionKey, String systemCode, int httpStatusCode) {
        return step("Получить прикладное приложение для бизнес-процесса из Реестра бизнес-процессов из спецсимволов", () -> {
            String url = String.format("%s%s?systemCode=%s", BPM_MANAGER_APPREGISTRY_FORBP.getUrl(), processDefinitionKey, systemCode);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreReceivingAnApplicationForBusinessProcessFromTheBusinessProcessRegistryFromSpecialCharacters
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем прикладное приложение для бизнес-процесса из Реестра бизнес-процессов из спецсимволов", () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithMissingRights
            (String processDefinitionKey, String systemCode, int httpStatusCode) {
        return step("Получить прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с недостающими правами", () -> {
            String url = String.format("%s%s?systemCode=%s", BPM_MANAGER_APPREGISTRY_FORBP.getUrl(), processDefinitionKey, systemCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getListOfApplicationApplicationsWithTwoAutotest(String
                                                                                    systemCode, String systemCodes, int httpStatusCode) {
        return step("Получить список прикладных приложений с двумя \"AUTOTEST\"", () -> {
            String url = String.format("/%s?systemCode=%s,%s", BPM_MANAGER_APPREGISTRY_ALL.getUrl(), systemCode, systemCodes);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreReceivingAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем прикладное приложение для бизнес-процесса из Реестра бизнес-процессов с недостающими правами", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatWeGetListOfApplicationsWithTwoAutotest(ErknmData
                                                                               errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем список прикладных приложений с двумя \"AUTOTEST\"", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithThePostMethod
            (String processDefinitionKey, String systemCode, int httpStatusCode) {
        return step("Получить прикладное приложение для бизнес-процесса из Реестра бизнес-процессов c методом post", () -> {
            String url = String.format("%s%s?systemCode=%s", BPM_MANAGER_APPREGISTRY_FORBP.getUrl(), processDefinitionKey, systemCode);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static ErknmData getListOfApplicationApplicationsFromSpecialCharacters
            (String systemCode, int httpStatusCode) {
        return step("Получить список прикладных приложений из спецсимволов", () -> {
            String url = String.format("/%s?systemCode=%s", BPM_MANAGER_APPREGISTRY_ALL.getUrl(), systemCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeGetListOfApplicationsFromSpecialCharacters
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем список прикладных приложений из спецсимволов", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getListOfApplicationApplicationsWithMissingRights
            (String systemCode, int httpStatusCode) {
        return step("Получить список прикладных приложений с недостающими правами", () -> {
            String url = String.format("/%s?systemCode=%s", BPM_MANAGER_APPREGISTRY_ALL.getUrl(), systemCode);
            Response response = givenAuthUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void checkThatWeGetListOfApplicationsWithMissingRights
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем список прикладных приложений с недостающими правами", () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getListOfApplicationApplicationsWithThePostMethod
            (String systemCode, int httpStatusCode) {
        return step("Получить список прикладных приложений c методом post", () -> {
            String url = String.format("/%s?systemCode=%s", BPM_MANAGER_APPREGISTRY_ALL.getUrl(), systemCode);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatWeAreReceivingAnApplicationForBusinessProcessFromTheBusinessProcessRegistryWithThePostMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем прикладное приложение для бизнес-процесса из Реестра бизнес-процессов c методом post", () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkThatWeGetListOfApplicationsWithThePostMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем список прикладных приложений c методом post", () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }
}
