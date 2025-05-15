package api.steps.cdp.mqetpv;

import io.restassured.response.Response;
import models.cdp.etp.EtpData;
import models.cdp.mqetpmv.MqetpmvModel;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.Endpoints.MQETPMV_ENDPOINT;
import static data.endpoints.Endpoints.MQETPMV_MESSAGE_SEND;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;

public class MqetpmvSteps {

    public void sendMessageToEtpmvQueue(EtpData etpMessage, int httpStatusCode) {
        step("Отправить сообщения в очередь ЕТПМВ", () -> {
            Response response = givenServiceUser()
                    .body(etpMessage)
                    .post(MQETPMV_ENDPOINT.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public void checkThatAttributeValueIsNotNull(EtpData etpMessage) {
        step("Проверить, что в ответе содержится ID", () -> {
            assertThat(etpMessage)
                    .overridingErrorMessage(format("В ответе %s пусто", etpMessage))
                    .isNotNull();
        });
    }

    public static MqetpmvModel sendingAMessageToTheUTPMVQueue(int httpStatusCode) {
        return step("Отправить сообщения в очередь ЕТПМВ", () -> {
            Response response = givenServiceUser()
                    .body("")
                    .post(MQETPMV_MESSAGE_SEND.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(MqetpmvModel.class);
        });
    }

    public static void checkMessageFromServer(MqetpmvModel errorMessage, String expectedErrorMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage();
            assertThat(actualErrorMessage).contains(expectedErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessage, actualErrorMessage);
        });
    }
}
