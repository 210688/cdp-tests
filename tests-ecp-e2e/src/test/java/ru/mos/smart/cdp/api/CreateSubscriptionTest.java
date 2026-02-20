package ru.mos.smart.cdp.api;

import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageAndLcsOnly;
import io.qameta.allure.*;
import models.cdp.eventmanager.CreateSubscription;
import models.cdp.eventmanager.EventmanagerCrud;
import org.junit.jupiter.api.*;

import static api.steps.cdp.eventmanager.EventmanagerApiSteps.*;
import static java.time.LocalDate.now;
import static java.time.format.DateTimeFormatter.ofPattern;
import static org.apache.http.HttpStatus.SC_OK;
import static utils.SoftAssertUtils.assertAll;

@Epic("OASI")
@Feature("CDP")
@Story("EVENTMANAGER")
public class CreateSubscriptionTest {
    private String subscriptionId;

    @Test
    @Comment(description = "На проде нельзя создавать объекты, отдаёт 503")
    @AllureId("25153")
    @Owner("Gordienko")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("positive"), @Tag("eventmanager"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
            @Tag("onlyStageAndPreprod")})
    @DisplayName("Создать объект подписки по json-объекту")
    @Description("Проверить, что создаётся объект подписки \"Прием решений из агр\" по json-объекту")
    void createCheckAndDeleteSubscription() {
        CreateSubscription regSubscriptionData = new CreateSubscription()
                .setArchive(false)
                .setReason("Прием решений из агр")
                .setSubscriberCode("UGD_NSI")
                .setSubscriptionDate(now().format(ofPattern("yyyy-MM-dd")))
                .setSubscriptionTypeCode("oasi_agr_inwork")
                .setUser("auth_test");
        EventmanagerCrud parameters = createASubscriptionObject(regSubscriptionData, 200);
        subscriptionId = parameters.id();
        checkThatTheSubscriptionObjectIsCreatedByTheJsonObject(parameters, "oasi_agr_inwork",
                "UGD_NSI", "Прием решений из агр", "false");
        assertAll();
        deleteADocumentOfTheSpecifiedTypeSubscription("SUBSCRIPTION", subscriptionId, SC_OK);
        checkDeleteDocumentOfSpecifiedTypeById("SUBSCRIPTION", subscriptionId, 404);
    }

    @AfterEach
    @Step("Удалить объект подписки")
    void deleteSubscriptionForId() {
        if (subscriptionId != null) {
            if (checkSubscriptionExist(subscriptionId)) {
                deleteADocumentOfTheSpecifiedTypeSubscription("SUBSCRIPTION", subscriptionId, SC_OK);
            }
            subscriptionId = null;
        }
    }

    boolean checkSubscriptionExist(String subscriptionId) {
        try {
            checkDeleteDocumentOfSpecifiedTypeById("SUBSCRIPTION", subscriptionId, 404);
            return false;
        } catch (AssertionError e) {
            return true;
        }
    }
}
