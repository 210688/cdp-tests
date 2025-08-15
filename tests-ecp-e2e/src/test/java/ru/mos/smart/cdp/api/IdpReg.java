package ru.mos.smart.cdp.api;

import api.steps.cdp.idpReg.IdpRegApiSteps;
import helpers.junit.annotations.Defect;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.SC_OK;
import static utils.FileUtils.readStringFromFile;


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
    void firstLoginFlow() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("IDP_REG_FIRST_LOGIN_FLOW_RESPONSE"));
        Response response = IdpRegApiSteps.firstLoginFlow(SC_OK);
        IdpRegApiSteps.checkThatTheFirstLoginFlowIsHappening(expectedResponse, response);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-1940")
    @AllureId("24820")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("idp-reg"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform"),
            @Tag("defect")})
    @DisplayName("Получить профиль")
    @Description("Проверить, что приходит профиль")
    void getProfile() {
        IdpRegApiSteps.getProfile(SC_OK);
    }
}
