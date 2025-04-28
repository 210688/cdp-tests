package api.steps.cdp.notificationmanager;

import io.restassured.response.Response;
import ru.mos.smart.models.bus.NotificationData;
import ru.mos.smart.models.bus.NotificationRequest;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationToken;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.Endpoints.BUS_NOTIFICATION_REGISTER;


public record NotificationmanagerApiSteps() {
    public static Response checkThatTheRequestIsProcessedByCode200(NotificationRequest informationNotification, int httpStatusCode) {
        return step("Проверить, что запрос отправляется и приходит код 200", () -> {
            Response response = getAuthorizationToken()
                    .body(informationNotification)
                    .post(BUS_NOTIFICATION_REGISTER)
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



