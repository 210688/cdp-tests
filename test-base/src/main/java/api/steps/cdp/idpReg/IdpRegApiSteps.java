package api.steps.cdp.idpReg;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.Endpoints.IDP_REG_API_V1_ACQUIRE;
import static data.endpoints.Endpoints.IDP_REG_FIRST_LOGIN_FLOW;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class IdpRegApiSteps {
    public static Response firstLoginFlow(int httpStatusCode) {
        return step("Первый поток входа в систему", () -> {
            Response response = givenServiceUser()
                    .get(IDP_REG_FIRST_LOGIN_FLOW.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static void checkThatTheFirstLoginFlowIsHappening(String expectedResponse, Response response) {
        step("Проверить, что происходит первый поток входа в систему", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response getProfile(int httpStatusCode) {
        return step("Получить профиль", () -> {
            Response response = givenServiceUser()
                    .post(IDP_REG_API_V1_ACQUIRE.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}
