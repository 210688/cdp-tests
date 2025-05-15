package api.steps.cdp.notificationmanager;

import io.restassured.response.Response;
import models.cdp.bus.NotificationData;
import models.cdp.bus.NotificationRequest;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.BusEndpoint.BUS_NOTIFICATION_REGISTER;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

public record NotificationmanagerApiSteps() {
    public static Response checkThatTheRequestIsProcessedByCode200(NotificationRequest informationNotification, int httpStatusCode) {
        return step("Проверить, что запрос отправляется и приходит код 200", () -> {
            Response response = givenServiceUser()
                    .body(informationNotification)
                    .post(BUS_NOTIFICATION_REGISTER.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static void checkStatusFromServer(NotificationData actualStatus, String expectedStatus) {
        step("Проверить, что тело ответа содержит ожидаемое имя каталога " + expectedStatus, () -> {
            String actualStatusValue = actualStatus.getStatus();
            assertThat(actualStatusValue)
                    .as("Ожидаемый код каталога - %s, фактический - %s", expectedStatus, actualStatusValue)
                    .isEqualTo(expectedStatus);
        });
    }
}



