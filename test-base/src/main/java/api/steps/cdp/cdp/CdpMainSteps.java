package api.steps.cdp.cdp;

import io.restassured.response.Response;
import ru.mos.smart.api.CheckStatus;
import ru.mos.smart.models.lcs.ObjectCreator;

import java.util.Map;

import static io.qameta.allure.Allure.step;
import static ru.mos.smart.api.AuthorizationRequestToken.getRequestTokenLcs;
import static ru.mos.smart.config.ConfigHelper.getEnvironment;

public class CdpMainSteps {

    private static final CheckStatus checkStatus = new CheckStatus();
    private static final Map<String, Map<String, String>> endpointsMap = Map.of(
            "stage", Map.of(
                    "FORM_MAIN_PAGE", "app/cdpmain/repository/api/MetaObjects/456",
                    "FORM_OPPORTUNITIES", "app/cdpmain/repository/api/MetaObjects/507",
                    "FORM_REGISTERS", "app/cdpmain/repository/api/MetaObjects/1624",
                    "FORM_NEWS_REGISTER", "app/cdpmain/repository/api/MetaObjects/1623"
            ),
            "preprod", Map.of(
                    "FORM_MAIN_PAGE", "app/cdpmain/repository/api/MetaObjects/201",
                    "FORM_OPPORTUNITIES", "app/cdpmain/repository/api/MetaObjects/183",
                    "FORM_REGISTERS", "app/cdpmain/repository/api/MetaObjects/559",
                    "FORM_NEWS_REGISTER", "app/cdpmain/repository/api/MetaObjects/536"
            ),
            "prod", Map.of(
                    "FORM_MAIN_PAGE", "app/cdpmain/repository/api/MetaObjects/185",
                    "FORM_OPPORTUNITIES", "app/cdpmain/repository/api/MetaObjects/167",
                    "FORM_REGISTERS", "app/cdpmain/repository/api/MetaObjects/230",
                    "FORM_NEWS_REGISTER", "app/cdpmain/repository/api/MetaObjects/207"
            )
    );

    private static ObjectCreator getIdForm(String formName) {
        String environment = getEnvironment();
        Map<String, String> endpoints = endpointsMap.get(environment);
        if (endpoints == null) {
            throw new IllegalArgumentException("Не передан environment: " + environment);
        }
        String endpoint = endpoints.get(formName);
        if (endpoint == null) {
            throw new IllegalArgumentException("Для environment: " + environment + " не найдена точка доступа для формы: " + formName);
        }
        return step("Проверить доступность " + formName, () -> {
            Response response = getRequestTokenLcs()
                    .get(endpoint)
                    .then()
                    .extract().response();
            checkStatus.checkResponseCode(response.statusCode(), 200);
            return response.as(ObjectCreator.class);
        });
    }

    public static ObjectCreator getIdFormMainPage() {
        return getIdForm("FORM_MAIN_PAGE");
    }

    public static ObjectCreator getIdFormOpportunities() {
        return getIdForm("FORM_OPPORTUNITIES");
    }

    public static ObjectCreator getIdFormNewsRegister() {
        return getIdForm("FORM_NEWS_REGISTER");
    }

    public static ObjectCreator getIdFormRegister() {
        return getIdForm("FORM_REGISTERS");
    }
}
