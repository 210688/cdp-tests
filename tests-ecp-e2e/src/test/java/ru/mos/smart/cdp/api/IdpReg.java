package ru.mos.smart.cdp.api;

import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import ru.mos.smart.api.steps.cdp.idpReg.IdpRegApiSteps;
import ru.mos.smart.helpers.annotations.Layer;

import static org.apache.http.HttpStatus.SC_OK;
import static ru.mos.smart.data.enums.DocumentValueProvider.getDocumentValue;
import static ru.mos.smart.helpers.utils.FileUtils.readStringFromFile;

@Epic("OASI")
@Feature("CDP")
@Story("IDP-REG")
public class IdpReg {
    @Test
    @AllureId("24821")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("idp-reg"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Первый поток входа в систему")
    @Description("Проверить, что происходит первый поток входа в систему")
    void firstLoginFlow() {
        String expectedResponse = readStringFromFile(getDocumentValue("IDP_REG_FIRST_LOGIN_FLOW_RESPONSE"));
        Response response = IdpRegApiSteps.firstLoginFlow(SC_OK);
        IdpRegApiSteps.checkThatTheFirstLoginFlowIsHappening(expectedResponse, response);
    }
}
