package api.steps.cdp.bus;

import com.github.javafaker.Faker;
import io.qameta.allure.Param;
import io.restassured.response.Response;
import models.cdp.bus.BusData;
import models.cdp.dicts.ErrorMessageResponse;

import java.io.File;
import java.nio.file.Files;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.BusEndpoint.*;
import static data.endpoints.Endpoints.HEALTH_CONTROLLER_LIVENESS;
import static data.endpoints.Endpoints.METRICS_CONTROLLER_METRICS;
import static data.endpoints.MdmEndpoint.MDM_DICTIONARY;
import static data.enums.ResponseFromServer.CDP_BUS_REST_MODEL_NOTIFICATION;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static org.assertj.core.api.Assertions.assertThat;

public class BusApiSteps {


    public static Response getInfoTablePubmessage(int httpStatusCode) {
        return step("Получить идентификатор messageid таблицы pubmessage", () -> {
            Response response = givenServiceUser()
                    .get(BUS_ENDPOINT.getUrl() + "/v1/pubmessage/messageid/next")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static BusData getCode(BusData registrationAttributes, int httpStatusCode) {
        return step("Получить сообщение в синхронном режиме", () -> {
            Response response = givenServiceUser()
                    .body(registrationAttributes)
                    .post(BUS_ENDPOINT.getUrl() + "/v1/asyncbus")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(BusData.class);
        });
    }

    public static ErrorMessageResponse navigatorDirectoryViaThePOSTMethod(int httpStatusCode) {
        return step("Отправить запрос с не поддерживающим методом", () -> {
            Response response = givenServiceUser()
                    .post(MDM_DICTIONARY.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErrorMessageResponse.class);
        });
    }

    public static BusData receivingInformationFromTheSourceSystem(int httpStatusCode) {
        return step("Получить от системы-источника информации об инициации процесса формирования пользовательского уведомления", () -> {
            Response response = givenServiceUser()
                    .body("")
                    .post(BUS_ENDPOINT.getUrl() + "/v2/notification/register")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(BusData.class);
        });
    }

    public static void checkErrorMessageStatus(BusData errorMessageStatus, String expectedErrorMessageStatus) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessageStatus, () -> {
            String actualErrorMessage = errorMessageStatus.getStatus();
            assertThat(actualErrorMessage)
                    .contains(expectedErrorMessageStatus)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessageStatus, actualErrorMessage);
        });
    }

    public static void checkErrorMessageDict(ErrorMessageResponse errorMessage, String expectedErrorMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому " + expectedErrorMessage, () -> {
            String actualErrorMessage = errorMessage.message();
            assertThat(actualErrorMessage)
                    .contains(expectedErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessage, actualErrorMessage);
        });
    }

    public static void checkFile(
            @Param(mode = HIDDEN) BusData statusMessage,
            @Param(mode = HIDDEN) String expectedStatusMessage) {
        step("Проверить, что в ответе содержится ожидаемый status" + expectedStatusMessage, () -> {
            String actualStatusMessagesValue = statusMessage.getStatus();
            assertThat(actualStatusMessagesValue)
                    .as("Ожидаемый status - %s, фактический - %s", expectedStatusMessage, actualStatusMessagesValue)
                    .isEqualTo(expectedStatusMessage);
        });
    }


    public static void checkFiles(
            @Param(mode = HIDDEN) BusData actualUserMessage,
            @Param(mode = HIDDEN) String expectedUserMessage) {
        step("Проверить, что тело содержит ожидаемый CDP_BUS_REST_MODEL_NOTIFICATION" + expectedUserMessage, () -> {
            String actualUserMessagesValue = String.valueOf(CDP_BUS_REST_MODEL_NOTIFICATION);
            if (actualUserMessage.getUserMessages() != null) {
                actualUserMessagesValue = actualUserMessage.getUserMessages().toString();
            }
            assertThat(actualUserMessagesValue)
                    .as("Ожидаемый код каталога - %s, фактический - %s", expectedUserMessage, actualUserMessagesValue)
                    .isEqualTo(expectedUserMessage);
        });
    }

    public static void checkResponseNotNull(Response response) {
        step("Проверить, что ответ не равен null", () -> {
            assertThat(response)
                    .as("В ответе должно приходить числовое значение")
                    .isNotNull();
        });
    }

    public static Response healthControllerLiveness(int httpStatusCode) {
        return step("Health Controller \"liveness\"", () -> {
            Response response = givenServiceUser()
                    .get(HEALTH_CONTROLLER_LIVENESS.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheResponseIsUp(Response response, String expectedResponse) {
        step("Проверить, что в ответе приходит \"up\"", () -> {
            String actualResponse = response.asString().trim();
            assertThat(actualResponse)
                    .as("Ожидаемое значение '%s', фактическое '%s' ", expectedResponse, actualResponse)
                    .isEqualTo(expectedResponse);
        });
    }

    public static Response getMetrics(int httpStatusCode) {
        return step("Получить метрики", () -> {
            Response response = givenServiceUser()
                    .accept("text/plain")
                    .get(METRICS_CONTROLLER_METRICS.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheResponseIncludesMetrics(Response response) {
        step("Проверить, что в ответе приходят метрики", () -> {
            String actualResponse = response.asString().trim();
            assertThat(actualResponse)
                    .as("Ответ не содержит ожидаемые метрики")
                    .contains("# HELP tomcat_sessions_expired_sessions_total")
                    .contains("# TYPE tomcat_sessions_expired_sessions_total counter");
        });
    }

    public static Response receiveInformationFromTheSourceSystemAboutTheInitiationOfTheProcessOfGeneratingAUserNotification(int httpStatusCode) {
        return step("Получить от системы-источника информации об инициации процесса формирования пользовательского уведомления", () -> {
            String filePath = getDocumentValue("BUS_V2_NOTIFICATION_REGISTER_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Faker faker = new Faker();
            String randomNotificationBusId = faker.internet().uuid();
            requestBody = requestBody.replaceFirst("\"notificationBusId\":\"[^\"]*\"",
                    "\"notificationBusId\":\"" + randomNotificationBusId + "\"");
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(BUS_V2_NOTIFICATION_REGISTER.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkWhatWeReceiveFromTheSourceSystemAbouTheInitiationOfTheProcessOfGeneratingUserNotification(Response response) {
        step("Проверить, что получаем от системы-источника информации об инициации процесса формирования пользовательского уведомления", () -> {
            String status = response.jsonPath().getString("status");
            if (!"1010".equals(status)) {
                throw new AssertionError("Expected status '1010', but got: " + status);
            }
        });
    }

    public static void receiveEventsFromNotificationmanagerAboutOpeningOfOneFinalNotificationWithSavingOfReadStatus(int httpStatusCode) {
        step("Получить от notificationmanager события об открытии одного конечного уведомления с сохранением статуса о прочтении", () -> {
            String filePath = getDocumentValue("BUS_V2_NOTIFICATION_UPDATE_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(BUS_V2_NOTIFICATION_UPDATE.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response processingMessageMrReindexDocumentInAsynchronousMode(int httpStatusCode) {
        return step("Обработка сообщения \"mr_ReindexDocument\" в асинхронном режиме", () -> {
            String url = String.format("%s/", BUS_V1_ASYNC_BUS.getUrl());
            String filePath = getDocumentValue("BUS_V1_ASYNC_BUS_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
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

    public static void checkThatWeReceiveTheProcessingOfTheMessage(Response response) {
        step("Проверить, что получаем сообщение \"mr_ReindexDocument\" в числовом виде", () -> {
            String responseBody = response.getBody().asString();
            try {
                Long numberValue = Long.parseLong(responseBody.trim());
                assertThat(numberValue)
                        .as("В ответе должно приходить числовое значение")
                        .isNotNull();
            } catch (NumberFormatException e) {
                throw new AssertionError("Ответ не является числовым значением: " + responseBody, e);
            }
        });
    }

    public static Response processingOasiAgrRequestPguMessageInAsynchronousModeV2(String systemId, String messageType, int httpStatusCode) {
        return step("Обработка сообщения \"oasi_AgrRequestPgu\" в асинхронном режиме (V2)", () -> {
            String url = String.format("%s/%s/%s/", BUS_CONTROLLER_V2, messageType, systemId);
            String filePath = getDocumentValue("BUS_CONTROLLER_V2_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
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

    public static void checkThatWeReceiveProcessingOfTheMessageOasiAgrRequestPguInAsynchronousModeV2(Response response) {
        step("Проверить, что получаем сообщение \"oasi_AgrRequestPgu\" в числовом виде(V2)", () -> {
            String responseBody = response.getBody().asString();
            try {
                Long numberValue = Long.parseLong(responseBody.trim());
                assertThat(numberValue)
                        .as("В ответе должно приходить числовое значение")
                        .isNotNull();
            } catch (NumberFormatException e) {
                throw new AssertionError("Ответ не является числовым значением: " + responseBody, e);
            }
        });
    }

    public static String sanitize(String fileName) {
        step("Очистить название файла", () -> {
            String sanitized = fileName.replaceAll("[<>:\"/\\\\|?*]", "_").replace(":", "-");
            return sanitized;
        });
        return fileName.replaceAll("[<>:\"/\\\\|?*]", "_").replace(":", "-");
    }

    public static Response findMessagesSentToSubscriberDuringSpecifiedPeriod(String messageTypes, String period, String subscriber,
                                                                             int httpStatusCode) {
        return step("Найти сообщения, отправленные подписчику за указанный период", () -> {
            String url = String.format("%s/%s/%s/%s", BUS_V1_REPORT_FIND_SUBSCR.getUrl(), subscriber, period, messageTypes);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response findTheNumberOfMessagesSentToSubscriberDuringSpecifiedPeriod(String messageTypes, String period, String subscriber,
                                                                                        int httpStatusCode) {
        return step("Найти количество сообщений, отправленных подписчику за указанный период", () -> {
            String url = String.format("%s/%s/%s/%s", BUS_V1_REPORT_FIND_SUBSCR_COUNT.getUrl(), subscriber, period, messageTypes);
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


