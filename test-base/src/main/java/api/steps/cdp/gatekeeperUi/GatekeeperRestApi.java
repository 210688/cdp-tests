package api.steps.cdp.gatekeeperUi;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import models.cdp.gatekeeperUi.GatekeeperUi;

import static config.ConfigHelper.getApplicationUrl;
import static config.ConfigHelper.getWebUrl;
import static data.endpoints.Endpoints.SG_ACTUATOR_INFO;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class GatekeeperRestApi {
    private static final String APPLICATION_URL = getApplicationUrl();
    private static final String WEB_URL = getWebUrl();

    public static Response getExecuteARequestWithoutAuthorization(int httpStatusCode) {
        return step("Получение статусов регистрации пользователей", () -> {
            Response response = requestWithoutAuthorization()
                    .baseUri(WEB_URL)
                    .get(EXECUTIONG_A_REQUEST_WITHOUT_AUTHORIZATION.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static GatekeeperUi acceptanceOfPSUSExecutingARequestWithoutAuthorization(int httpStatusCode) {
        return step("Выполнить запрос без авторизации", () -> {
            Response response = requestWithoutAuthorization()
                    .baseUri(WEB_URL)
                    .post(EXECUTIONG_A_REQUEST_WITHOUT_AUTHORIZATION.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(GatekeeperUi.class);
        });
    }

    public static void checkMessageFromServer(GatekeeperUi errorMessage, String expectedErrorMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessage, () -> {
            String actualErrorMessage = errorMessage.getError();
            assertThat(actualErrorMessage).contains(expectedErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessage, actualErrorMessage);
        });
    }

    public static GatekeeperUi domainAuthUserRequestWithoutAuthorization(int httpStatusCode) {
        return step("Выполнить запрос без авторизации", () -> {
            Response response = requestWithoutAuthorization()
                    .baseUri(APPLICATION_URL)
                    .get(DOMAIN_AUTH_USER.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(GatekeeperUi.class);
        });
    }

    public static void checkingTheResponseFromTheServer(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить ответ json от сервера", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static void checkTheFunctionalityOfTheServiceGatewayService(int httpStatusCode) {
        step("Проверить работоспособность сервиса service-gateway", () -> {
            Response response = getAuthorizationBase64()
                    .get(SG_ACTUATOR_INFO)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }
}





