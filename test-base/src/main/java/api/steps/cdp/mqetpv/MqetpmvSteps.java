package api.steps.cdp.mqetpv;

import io.restassured.response.Response;
import ru.mos.smart.models.etp.EtpData;
import ru.mos.smart.models.mqetpmv.MqetpmvModel;

import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationToken;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.Endpoints.MQETPMV_ENDPOINT;
import static ru.mos.smart.data.enums.Endpoints.MQETPMV_MESSAGE_SEND;

public class MqetpmvSteps {

    public void sendMessageToEtpmvQueue(EtpData etpMessage, int httpStatusCode) {
        step("Отправить сообщения в очередь ЕТПМВ", () -> {
            Response response = getAuthorizationToken()
                    .body(etpMessage)
                    .post(MQETPMV_ENDPOINT)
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
            Response response = getAuthorizationToken()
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
