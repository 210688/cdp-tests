package api.steps.cdp.bpmManager;

import io.restassured.response.Response;
import models.cdp.erknm.ErknmData;

import java.util.Collections;
import java.util.List;

import static authorization.spec.AuthSpec.givenAuthUser;
import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.BpmManagerEndpoint.BPM_MANAGER_APPREGISTRY_ALL;
import static data.endpoints.BpmManagerEndpoint.BPM_MANAGER_BPMYTASKS;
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

    public static ErknmData getListOfApplicationApplicationsWithTwoAutotest(String systemCode, String systemCodes, int httpStatusCode) {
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

    public static void checkThatWeGetListOfApplicationsWithTwoAutotest(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем список прикладных приложений с двумя \"AUTOTEST\"" , () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getListOfApplicationApplicationsFromSpecialCharacters(String systemCode, int httpStatusCode) {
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

    public static void checkThatWeGetListOfApplicationsFromSpecialCharacters(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем список прикладных приложений из спецсимволов" , () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getListOfApplicationApplicationsWithMissingRights(String systemCode, int httpStatusCode) {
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

    public static void checkThatWeGetListOfApplicationsWithMissingRights(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем список прикладных приложений с недостающими правами" , () -> {
            String actualErrorMessage = String.join(", ", errorMessage.getUserMessages()).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getListOfApplicationApplicationsWithThePostMethod(String systemCode, int httpStatusCode) {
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

    public static void checkThatWeGetListOfApplicationsWithThePostMethod
            (ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что получаем список прикладных приложений c методом post" , () -> {
            List<String> actualErrorMessageList = Collections.singletonList(errorMessage.getMessage());
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }
}
