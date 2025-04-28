package api.steps.cdp.bpm;

import io.restassured.response.Response;

import java.io.File;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationTokenNotServiceUser;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.BpmEndpoint.*;
import static ru.mos.smart.data.enums.DocumentValueProvider.getDocumentValue;

public class BpmApiSteps {
    public static Response checkThatUserTasksAreComingTakingIntoAccountDelegation(String login, int httpStatusCode) {
        return step("Проверить, что приходят задачи пользователя, учитывая делегирование с кодом 200", () -> {
            String endpoint = BPM_GET_ALL_TASKS_USER.getUrl().replace("{user}", login);
            Response response = getAuthorizationTokenNotServiceUser()
                    .get(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response assignATaskToAUser(String taskId, int httpStatusCode) {
        return step("Назначить задачу пользователю", () -> {
            String endpoint = BPM_RUNTIME_TASKS_TASK_ID.getUrl() + taskId;
            File requestMessage = new File(getDocumentValue("BPM_RUNTIME_TASKS_TASK_ID_REQUEST"));
            Response response = getAuthorizationTokenNotServiceUser()
                    .body(requestMessage)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response takeTheTaskIntoWorkAccordingToTheProcess(String taskId, int httpStatusCode) {
        return step("Взять задачу в работу по процессу", () -> {
            String endpoint = BPM_TASKS_TAKEON_TASK_ID.getUrl() + taskId;
            Response response = getAuthorizationTokenNotServiceUser()
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkResponseNotNull(Response response) {
        step("Проверить, что ответ не равен null", () -> {
            assertThat(response)
                    .as("В ответе должно приходить числовое значение")
                    .isNotNull();
        });
    }
    public static void checkThatTheResponseContainsTheCurrentVersionOfTheBpmApplication(Response response, String expectedValue) {
        step("Проверить, что приходит в ответе актуальная версия BPM-приложения", () -> {
            String actualValue = response.getBody().asString().trim();
            assertThat(actualValue)
                    .as("В ответе должно приходить числовое значение")
                    .isEqualTo(expectedValue);
        });
    }

    public static Response returningATaskToWork(String taskId, int httpStatusCode) {
        return step("Возврат задачи в работу", () -> {
            String endpoint = BPM_TASK_TAKEOFF_TASK_ID.getUrl() + taskId;
            Response response = getAuthorizationTokenNotServiceUser()
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response reRequestToReturnATaskToWork(String taskId, int httpStatusCode) {
        return step("Повторный запрос возврата задачи в работу", () -> {
            String endpoint = BPM_TASK_TAKEOFF_TASK_ID.getUrl() + taskId;
            Response response = getAuthorizationTokenNotServiceUser()
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response getTheBpmApplicationServerVersion(int httpStatusCode) {
        return step("Получить версию сервера BPM-приложения", () -> {
            String endpoint = BPM_INFO_SERVER_VERSION.getUrl();
            Response response = getAuthorizationTokenNotServiceUser()
                    .get(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response getBpVersionsByBpDefinitionKey(int httpStatusCode) {
        return step("Получить версии БП", () -> {
            String endpoint = BPM_BP_DEFINITIONS_VERSIONS_INFO.getUrl();
            Response response = getAuthorizationTokenNotServiceUser()
                    .get(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response getBpByBpDefinitionId(String processDefinitionId, int httpStatusCode) {
        return step("Получить БП по идентификатору", () -> {
            String endpoint = BPM_BP_DEFINITIONS_INFO.getUrl() + processDefinitionId + "/info";
            Response response = getAuthorizationTokenNotServiceUser()
                    .get(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response getBpmnDescriptionsOfABpByBpDefinitionId(String processDefinitionId, int httpStatusCode) {
        return step("Получить BPMN-описания БП по идентификатору определения БП", () -> {
            String endpoint = BPM_BP_DEFINITIONS_BPMN.getUrl() + processDefinitionId + "/bpmn";
            Response response = getAuthorizationTokenNotServiceUser()
                    .get(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateListOfAllowedBpPrefixesFromMdm(int httpStatusCode) {
        return step("Обновить список разрешенных префиксов БП из МДМ", () -> {
            String endpoint = BPM_BP_DEFINITIONS_PREFIXES_RELOAD.getUrl();
            Response response = getAuthorizationTokenNotServiceUser()
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchForBpByPartOfTheKeySysregLibsReturnsTheLatestVersions(String processDefinitionKeyLike, int httpStatusCode) {
        return step("Поиск БП по части ключа \"sysreg_Libs\" (возвращает последние версии)", () -> {
            String endpoint = BPM_BP_DEFINITIONS_QUERY.getUrl() + processDefinitionKeyLike + "&suppressErrors=true";
            Response response = getAuthorizationTokenNotServiceUser()
                    .get(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}
