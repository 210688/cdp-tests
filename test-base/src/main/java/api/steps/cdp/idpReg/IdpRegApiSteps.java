package api.steps.cdp.idpReg;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.Endpoints.IDP_REG_FIRST_LOGIN_FLOW;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationToken;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.Endpoints.IDP_REG_FIRST_LOGIN_FLOW;

public class IdpRegApiSteps {
    public static Response firstLoginFlow(int httpStatusCode) {
        return step("Первый поток входа в систему", () -> {
            Response response = givenServiceUser()
                    .get(IDP_REG_FIRST_LOGIN_FLOW)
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
}
