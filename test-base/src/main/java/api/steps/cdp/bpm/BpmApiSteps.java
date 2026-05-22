package api.steps.cdp.bpm;

import io.qameta.allure.internal.shadowed.jackson.databind.JsonNode;
import io.qameta.allure.internal.shadowed.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import models.cdp.filestore.FilestoreData;

import java.util.List;

import static authorization.spec.AuthSpec.givenAuthUser;
import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.BpmEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static utils.FileUtils.readStringFromFile;

public class BpmApiSteps {

    
    public static Response getUserTasksAreComingTakingIntoAccountDelegation(String login, int httpStatusCode) {
        return step("Получить список задач пользователя, учитывая делегирование", () -> {
            String endpoint = BPM_GET_ALL_TASKS_USER.getUrl() + "login=" + login;
            Response response = givenAuthUser()
                    .get(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void assignATaskToAUser(String taskId, int httpStatusCode) {
        step("Назначить задачу пользователю", () -> {
            String endpoint = BPM_RUNTIME_TASKS_TASK_ID.getUrl() + taskId;
            String requestMessage = readStringFromFile(getDocumentValue("BPM_RUNTIME_TASKS_TASK_ID_REQUEST"));
            Response response = givenAuthUser()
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
            Response response = givenAuthUser()
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkResponseNotNull(Response response) {
        step("Проверить, что задача взята в работу по процессу", () -> {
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

    public static void returningATaskToWork(String taskId, int httpStatusCode) {
        step("Возврат задачи в работу, которая не назначена исполнителем", () -> {
            String endpoint = BPM_TASK_TAKEOFF_TASK_ID.getUrl() + taskId;
            Response response = givenAuthUser()
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static FilestoreData reRequestToReturnATaskToWork(String taskId, int httpStatusCode) {
        return step("Повторный запрос возврата задачи в работу", () -> {
            String endpoint = BPM_TASK_TAKEOFF_TASK_ID.getUrl() + taskId;
            Response response = givenAuthUser()
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FilestoreData.class);
        });
    }

    public static void checkThatTheTaskIsReturnedToWork(FilestoreData actualUserMessage, String expectedUserMessage) {
        step("Проверить что возвращается задача в работу" + expectedUserMessage, () -> {
            String actualUserMessagesValue = actualUserMessage.getUserMessages().toString();
            assertThat(actualUserMessagesValue)
                    .as("Ожидаемый код каталога - %s, фактический - %s", expectedUserMessage, actualUserMessagesValue)
                    .isEqualTo(expectedUserMessage);
        });
    }

    public static void checkThatTheListOfAllowedBpPrefixesFromMdmIsUpdated(Response actualResponse, String expectedJson) {
        step("Проверить, что обновляется список разрешенных префиксов БП из МДМ", () -> {
            ObjectMapper mapper = new ObjectMapper();
            try {
                // Парсим ожидаемый JSON
                JsonNode expectedRoot = mapper.readTree(expectedJson);
                if (!expectedRoot.isArray()) {
                    fail("Ожидаемый ответ должен быть JSON-массивом, но получен: " + expectedRoot.getNodeType());
                }
                JsonNode expectedArray = expectedRoot;

                // Парсим фактический ответ
                JsonNode actualRoot = mapper.readTree(actualResponse.getBody().asString());
                if (!actualRoot.isArray()) {
                    fail("Фактический ответ должен быть JSON-массивом, но получен: " + actualRoot.getNodeType());
                }
                JsonNode actualArray = actualRoot;

                // Проверяем размеры
                if (expectedArray.size() < 10 || actualArray.size() < 10) {
                    fail("Ожидается как минимум 10 элементов в массиве, но получено: " +
                            "expected=" + expectedArray.size() + ", actual=" + actualArray.size());
                }

                // Сравниваем первые 10 элементов
                for (int i = 0; i < 10; i++) {
                    String expectedPrefix = expectedArray.get(i).asText();
                    String actualPrefix = actualArray.get(i).asText();

                    if (!expectedPrefix.equals(actualPrefix)) {
                        fail("Элемент #" + (i + 1) + " не совпадает: ожидается '" + expectedPrefix + "', получено '" + actualPrefix + "'");
                    }
                }

                System.out.println("✅ Успешно проверены первые 10 префиксов: " +
                        expectedArray.get(0).asText() + ", " +
                        expectedArray.get(1).asText() + ", " +
                        expectedArray.get(2).asText() + ", " +
                        expectedArray.get(3).asText() + ", " +
                        expectedArray.get(4).asText() + ", " +
                        expectedArray.get(5).asText() + ", " +
                        expectedArray.get(6).asText() + ", " +
                        expectedArray.get(7).asText() + ", " +
                        expectedArray.get(8).asText() + ", " +
                        expectedArray.get(9).asText());

            } catch (Exception e) {
                fail("Ошибка парсинга JSON: " + e.getMessage());
            }
        });
    }


    public static Response getTheBpmApplicationServerVersion(int httpStatusCode) {
        return step("Получить версию сервера BPM-приложения", () -> {
            String endpoint = BPM_INFO_SERVER_VERSION.getUrl();
            Response response = givenServiceUser()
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
            Response response = givenServiceUser()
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
            Response response = givenServiceUser()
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
            Response response = givenServiceUser()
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
            Response response = givenServiceUser()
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
            Response response = givenServiceUser()
                    .get(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getCurrentTaskIds(int httpStatusCode) {
        return step("Получить идентификаторы текущих задач", () -> {
            String endpoint = BPM_MY_TASKS_IDS.getUrl();
            Response response = givenAuthUser()
                    .get(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response checkThatWeGetTheIdsOfTheCurrentTasks(Response response) {
        step("Проверить, что получаем идентификаторы текущих задач", () -> {
            List<Integer> actualIds = response.jsonPath().getList("$", Integer.class);
            assertNotNull(actualIds, "Ответ не содержит список ID");
            assertFalse(actualIds.isEmpty(), "Список ID пуст");
            for (Integer id : actualIds) {
                assertTrue(id > 0, "ID задачи должен быть положительным числом");
            }
        });
        return response;
    }


    public static Response getAvailableJavaDelegatesInServiceTasks(int httpStatusCode) {
        return step("Получить доступные java-делегаты в сервисных задачах", () -> {
            String endpoint = BPM_JAVA_DELEGATE.getUrl();
            Response response = givenServiceUser()
                    .get(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getAvailableEventHandlersInServiceTasks(int httpStatusCode) {
        return step("Получить доступные обработчиков событий в сервисных задачах", () -> {
            String endpoint = BPM_JAVA_DELEGATE_LISTENERS.getUrl();
            Response response = givenServiceUser()
                    .get(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getBpInstanceDiagramById(String processInstanceId, int httpStatusCode) {
        return step("Получить диаграмму инстанса БП по идентификатору", () -> {
            String url = String.format("%s%s/diagram", BPM_BP_DEFINITIONS.getUrl(), processInstanceId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response checkThatWeGetTheBpInstanceDiagramById(Response response) {
        return step("Проверить, что получаем диаграмму инстанса БП по идентификатору", () -> {
            // Проверка Content-Type
            assertEquals("image/png", response.getHeader("Content-Type"), "Неверный Content-Type");
            // Проверка, что тело не пустое
            byte[] bodyBytes = response.asByteArray();
            assertTrue(bodyBytes.length > 0, "Тело ответа пустое, диаграмма не получена");
            return response;
        });
    }



    public static Response getDescriptionOfTheStartEventAndUserTasksOfTheBpById(String processDefinitionId, int httpStatusCode) {
        return step("Получить описание стартового события и пользовательских задач БП по идентификатору", () -> {
            String url = String.format("%s%s/formsDefinition", BPM_DEFINITIONS_FORMS.getUrl(), processDefinitionId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response getDescriptionOfBpTasksById(String processDefinitionId, int httpStatusCode) {
        return step("Получить описание задач БП по идентификатору", () -> {
            String url = String.format("%s%s/allTasksDefinition", BPM_DEFINITIONS.getUrl(), processDefinitionId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response getKeysBpUserTaskFormsById(String processDefinitionId, int httpStatusCode) {
        return step("Получить ключи форм пользовательских задач БП по идентификатору", () -> {
            String url = String.format("%s%s/formKeys", BPM_DEFINITIONS_FORM_KEYS.getUrl(), processDefinitionId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getTheDescriptionOfTheBpStartEventByIdentifier(String processDefinitionId, int httpStatusCode) {
        return step("Получить описание стартового события БП по идентификатору", () -> {
            String url = String.format("%s%s/startEventDefinition", BPM_DEFINITIONS_FORMS.getUrl(), processDefinitionId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response getTheSystemCodeForTheBpmApplication(int httpStatusCode) {
        return step("Получить код системы для BPM-приложения", () -> {
            String url = String.format("%s/", BPM_INFO_SYSTEM.getUrl());
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getDescriptionOfUserBpTasksById(String processDefinitionId, int httpStatusCode) {
        return step("Получить описание пользовательских задач БП по идентификатору", () -> {
            String url = String.format("%s%s/userTasksDefinition", BPM_DEFINITIONS_FORMS.getUrl(), processDefinitionId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getAnArrayOfBpsByAnArrayOfIdentifiers(int httpStatusCode) {
        return step("Получить массив БП по массиву идентификаторов", () -> {
            String url = String.format("%s?suppressErrors=true", BPM_DEFINITIONS_INFO.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("BPM_DEFINITIONS_INFO_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeAreReceivingTheSystemCodeForTheBpmApplication(Response response, String expectedValue) {
        step("Проверить, что получаем код системы для BPM-приложения", () -> {
            String actualValue = response.getBody().asString().trim();
            assertThat(actualValue)
                    .as("В ответе должен приходить код системы")
                    .isEqualTo(expectedValue);
        });
    }


    public static Response getListOfAllowedBpPrefixes(int httpStatusCode) {
        return step("Получить список разрешенных префиксов БП", () -> {
            String url = String.format("%s/", BPM_BP_DEFINITIONS_PREFIXES.getUrl());
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getStatisticsOnBp(String processDefinitionKey, int httpStatusCode) {
        return step("Получить статистику по БП", () -> {
            String url = String.format("%s/%s/", BPM_BP_STATS_PROCSESS_DEFINITION.getUrl(), processDefinitionKey);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getTheLatestVersionOfBpByKeyAndDownloadId(String deploymentId, String processDefinitionKey, int httpStatusCode) {
        return step("Получить последнюю версию БП по ключу и идентификатору загрузки", () -> {
            String url = String.format("%s/info", BPM_BP_DEFINITIONS_LAST_VERSION.getUrl() + processDefinitionKey + "/byDeployment/" + deploymentId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response getTheTaskDescriptionForTheLatestVersionOfTheBpUsing(String processDefinitionKey, int httpStatusCode) {
        return step("Получить описание задач последней версии БП по ключу \"sysreg_Libs\"", () -> {
            String url = String.format("%s/lastversion/allTasksDefinition", BPM_BP_DEFINITIONS_LAST_VERSION.getUrl() + processDefinitionKey);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getListOfExternalPowerSupplyCallsFromThePowerSupplyByIdentifier(String processDefinitionId, int httpStatusCode) {
        return step("Получить список вызовов внешних БП из БП по идентификатору", () -> {
            String url = String.format("%s/%s/externalBPCalls", BPM_BP_DEFINITIONS_EXTERNAL.getUrl(), processDefinitionId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response getStatisticsOnTheBpVersion(String processDefinitionId, int httpStatusCode) {
        return step("Получить статистику по версии БП", () -> {
            String url = String.format("%s/%s/version", BPM_BP_STATS_VERSION.getUrl(), processDefinitionId);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response getStatisticsForSeveralPowerSupplies(int httpStatusCode) {
        return step("Получить статистику по нескольким БП", () -> {
            String url = String.format("%s/", BPM_BP_STATS_PROCESS_DEFINITIONS_QUERY.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("BPM_BP_STATS_PROCESS_DEFINITIONS_QUERY_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response checkingBpInstanceVersionsByArrayOfIdentifiers(int httpStatusCode) {
        return step("Проверка версий инстансов БП по массиву идентификаторов", () -> {
            String url = String.format("%s?suppressErrors=true", BPM_DEFINITIONS_CHECK_BP_VERSION.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("BPM_DEFINITIONS_CHECK_BP_VERSION_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getTheBpDiagramByIdSysregRegisterUsersPrc(String processDefinitionId, int httpStatusCode) {
        return step("Получить диаграмму БП по идентификатору \"sysreg_RegisterUsers_prc:15:247508\"", () -> {
            String url = String.format("%s/%s/%s", BPM_DEFINITIONS_DIAGRAM.getUrl(), processDefinitionId, "/diagram");
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response verifyThatWeAreReceivingTheBpDiagramByTheIdentifier(Response response) {
        return step("Проверить, что получаем диаграмму БП по идентификатору \"sysreg_RegisterUsers_prc:15:247508\"", () -> {
            // Проверка Content-Type
            assertEquals("image/png", response.getHeader("Content-Type"), "Неверный Content-Type");
            // Проверка, что тело не пустое
            byte[] bodyBytes = response.asByteArray();
            assertTrue(bodyBytes.length > 0, "Тело ответа пустое, диаграмма не получена");
            return response;
        });
    }
}
