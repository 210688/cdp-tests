package ru.mos.smart.cdp.api;

import api.steps.cdp.notificationmanager.NotificationmanagerApiSteps;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import models.cdp.bus.NotificationData;
import models.cdp.bus.NotificationRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static api.steps.cdp.notificationmanager.NotificationmanagerApiSteps.checkThatTheRequestIsProcessedByCode200;
import static org.apache.http.HttpStatus.SC_OK;


@Epic("OASI")
@Feature("CDP")
@Story("NOTIFICATIONMANAGER")
public class NotificationmanagerTest {
    NotificationData notificationData = new NotificationData();
    String name = notificationData.getName();
    String id = notificationData.getId();
    String code = notificationData.getCode();
    String link = notificationData.getLink();
    String groups = notificationData.getGroups();
    String users = notificationData.getUsers();
    String codes = notificationData.getCodes();
    String address = notificationData.getAddress();
    String status = notificationData.getStatus();


    @Test
    @AllureId("20512")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("notificationmanager"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod"), @Tag("platform")})
    @DisplayName("Отправить пользовательское уведомление через контроллер")
    @Description("Проверить отправку пользовательского уведомления через контроллер")
    void sendCustomNotificationViaController() {
        List<String> placeHolderValues = new ArrayList<>();
        placeHolderValues.add("270223-У009");
        placeHolderValues.add("Переоформлено");
        placeHolderValues.add("<br><br>");
        NotificationRequest informationNotification = new NotificationRequest()
                .setSenderName(name)
                .setNotificationBusId(id)
                .setNotificationCode(code)
                .setDocumentLink(link)
                .setPlaceHolderValues(placeHolderValues)
                .setRecipientGroups(groups)
                .setRecipientUsers(Collections.singletonList(users))
                .setSenderCode(codes)
                .setSenderAddress(address);
        checkThatTheRequestIsProcessedByCode200(informationNotification, SC_OK);
        NotificationmanagerApiSteps.checkStatusFromServer(notificationData, status);
    }
}
