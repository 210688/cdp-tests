package ru.mos.smart.cdp.api;

import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import ru.mos.smart.api.steps.cdp.mqetpv.MqetpmvSteps;
import ru.mos.smart.helpers.annotations.Comment;
import ru.mos.smart.helpers.annotations.Layer;
import ru.mos.smart.helpers.annotations.OnPreprodAndStageOnly;
import ru.mos.smart.models.etp.EtpData;
import ru.mos.smart.models.mqetpmv.MqetpmvModel;

import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_OK;
import static ru.mos.smart.api.steps.cdp.mqetpv.MqetpmvSteps.checkMessageFromServer;
import static ru.mos.smart.utils.ErrorMessage.REQUIRED_REQUEST_BODY_IS_EMPTY;

@Epic("OASI")
@Feature("CDP")
@Story("MQETPMV")
public class MqetpmvTests {

    @Test
    @Comment("Отправка сообщения в очередь, отправка запрещена на продуктивной среде")
    @OnPreprodAndStageOnly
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