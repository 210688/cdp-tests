package ru.mos.smart.cdp.api;

import api.steps.cdp.mqetpv.MqetpmvSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageAndLcsOnly;
import io.qameta.allure.*;
import models.cdp.etp.EtpData;
import models.cdp.mqetpmv.MqetpmvModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import static api.steps.cdp.mqetpv.MqetpmvSteps.checkMessageFromServer;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_OK;
import static utils.ErrorMessage.REQUIRED_REQUEST_BODY_IS_EMPTY;


@Epic("OASI")
@Feature("CDP")
@Story("MQETPMV")
public class MqetpmvTests {

    @Test
    @Comment(description = "Отправка сообщения в очередь, отправка запрещена на продуктивной среде")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("19904")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("access"), @Tag("platform"),
            @Tag("stage_preprod")})
    @DisplayName("Отправить сообщение в очередь ЕТПМВ")
    @Description("Проверить, что сообщение успешно отправлено в очередь ЕТПМВ")
    void checkMessageSentToEtpmv() {
        MqetpmvSteps mqetpmvSteps = new MqetpmvSteps();
        EtpData requestEtpMessage = new EtpData()
                .setEtpProfile("ASUR_REQUEST_RINRIF")
                .setMessage("Connection Test")
                .setSystemCode("RINRIF");
        mqetpmvSteps.sendMessageToEtpmvQueue(requestEtpMessage, SC_OK);
        mqetpmvSteps.checkThatAttributeValueIsNotNull(requestEtpMessage);
    }

    @Test
    @AllureId("21226")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("mqetpmv"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Отправить сообщение в очередь ЕТПМВ с пустым полем")
    @Description("Проверить, что при отправке запроса с пустым полем - приходит 400 код c ошибкой: Required request body" +
            " is missing")
    void executeAccetpMessageControllerRequestWithEmptyFields() {
        MqetpmvModel errorMessage = MqetpmvSteps.sendingAMessageToTheUTPMVQueue(SC_BAD_REQUEST);
        checkMessageFromServer(errorMessage, REQUIRED_REQUEST_BODY_IS_EMPTY.content);
    }
}