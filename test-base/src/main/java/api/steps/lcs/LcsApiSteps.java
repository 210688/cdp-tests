package api.steps.lcs;

import io.restassured.response.Response;
import ru.mos.smart.api.CheckStatus;
import ru.mos.smart.models.lcs.Result;

import java.util.Collections;
import java.util.Map;

import static io.qameta.allure.Allure.step;
import static ru.mos.smart.api.AuthorizationRequestToken.getRequestTokenLcs;
import static ru.mos.smart.config.ConfigHelper.getEnvironment;

public class LcsApiSteps {

    private static final CheckStatus checkStatus = new CheckStatus();

    public Result checkPivotForMainPage() {
        String environment = getEnvironment();
        Map<String, String> endpoints = Map.of(
                "stage", "app/cdpmain/cards/api/FormInstance/456",
                "preprod", "app/cdpmain/cards/api/FormInstance/201",
                "prod", "app/cdpmain/cards/api/FormInstance/185"
        );

        String endpoint = endpoints.getOrDefault(environment, null);
        if (endpoint == null) {
            throw new IllegalArgumentException("Не передали environment: " + environment);
        }

        return step("Проверить доступность пивота", () -> {
            Object requestBody = Collections.emptyList();
            Response response = getRequestTokenLcs()
                    .body(requestBody)
                    .when()
                    .post(endpoint)
                    .then()
                    .extract().response();
            checkStatus.checkResponseCode(response.statusCode(), 200);
            return response.as(Result.class);
        });
    }
}