package ru.mos.smart.cdp.api;

import api.steps.cdp.eventmanager.EventmanagerApiSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Defect;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageOnly;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.eventmanager.EventmanagerCrud;
import models.cdp.eventmanager.SubscriptionDocument;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static api.steps.cdp.eventmanager.EventmanagerApiSteps.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.SC_OK;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.FileUtils.readStringFromFile;


@Epic("OASI")
@Feature("CDP")
@Story("EVENTMANAGER")
public class EventmanagerTests {

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-1992")
    @AllureId("25152")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("eventmanager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить xsd-схему по типу документа")
    @Description("Проверить, что получаем xsd-схему по типу документа")
    void getXsdSchemaByDocumentType() throws IOException {
        String expectedResponse = readStringFromFile("filesForTests/eventmanager/responseBody.xml");
        Response response = getXsdSchema(SC_OK);
        checkThatTheXsdSchemaIsComingByDocumentType(expectedResponse, response);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-1992")
    @OnPreprodAndStageOnly
    @AllureId("25146")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("eventmanager"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("onlyStageAndPreprod"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Удалить документ заданного типа")
    @Description("Проверить, что удаляется документ заданного типа")
    void deleteADocumentOfAGivenType() {
        EventmanagerCrud actualDocumentSend = createADocumentOfAGivenType(SC_OK);
        EventmanagerApiSteps.checkThatTheDocumentIsCreatedForTheSpecifiedType(actualDocumentSend,
                "code_lrsp", "UGD_UPSD",
                "8fd60b14-a8ce-4ebb-bfeb-3ba71cb64855");
        String eventId = actualDocumentSend.id();
        EventmanagerCrud documentDelete = deleteDocumentOfSpecifiedType(eventId, SC_OK);
        EventmanagerApiSteps.checkThatTheDocumentIsDeleteForTheSpecifiedType(documentDelete,
                "code_lrsp", "UGD_UPSD",
                "8fd60b14-a8ce-4ebb-bfeb-3ba71cb64855");
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-1992")
    @OnPreprodAndStageOnly
    @AllureId("25154")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("eventmanager"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("onlyStageAndPreprod"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Заархивировать подписку")
    @Description("Проверить, что подписка заархивировалась")
    void archiveSubscription() {
        SubscriptionDocument model = EventmanagerApiSteps.checkThatTheSubscriptionHasBeenArchived
                (getDocumentValue("EVENTMANAGER_ARCHIVESUBSCRIPTIONS"), SC_OK);
        EventmanagerApiSteps.checkThatTheSubscriptionHasBeenArchived(model, getDocumentValue("EVENTMANAGER_ID"),
                getDocumentValue("EVENTMANAGER_FOLDERID"));
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-1992")
    @OnPreprodAndStageOnly
    @AllureId("25147")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("eventmanager"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("onlyStageAndPreprod"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Обновить документ заданного типа")
    @Description("Проверить, что приходит обновленный документ заданного типа")
    void updateADocumentOfAGivenType() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("EVENTMANAGER_СRUD_UPDATE_RESPONSE"));
        Response response = EventmanagerApiSteps.updateADocumentOfAGivenType
                ("SUBSCRIPTION", getDocumentValue("EVENTMANAGER_СRUD_UPDATE_REQUEST"), SC_OK);
        checkJsonEquality("Проверить, что приходит обновленный документ заданного типа", expectedResponse,
                response);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-1992")
    @AllureId("25150")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("event-manager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
    @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить количество документов с заданным типом \"SUBSCRIPTION\"")
    @Description("Проверить, что получаем количество документов с заданным типом \"SUBSCRIPTION\"")
    void getTheNumberOfDocumentsOfAGivenType() {
        Response response = getTheNumberOfDocumentsWithTheGivenType("SUBSCRIPTION", SC_OK);
        checkThatTheNumberOfDocumentsOfAGivenType(response.getBody().asString());
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-1992")
    @AllureId("25148")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("eventmanager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить описания всех типов документов")
    @Description("Проверить, что получаем описания всех типов документов")
    void getDescriptionsOfAllDocumentTypes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("EVENTMANAGER_DOCUMENT_TYPES_ALL"));
        Response response = EventmanagerApiSteps.getDescriptionsOfAllDocumentTypes(SC_OK);
        checkJsonEquality("Проверить, что получаем описания всех типов документов", expectedResponse, response);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-1992")
    @AllureId("25149")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("eventmanager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить описания типа документа \"SUBSCRIPTION\"")
    @Description("Проверить, что получаем описания типа документов \"SUBSCRIPTION\"")
    void getDescriptionsOfDocumentTypeSubscription() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("EVENTMANAGER_DOCUMENT_TYPES_ANY_DOCUMENT_TYPE_CODE"));
        Response response = EventmanagerApiSteps.getDescriptionsOfDocumentTypeSubscription("SUBSCRIPTION", SC_OK);
        checkJsonEquality("Проверить, что получаем описания типа документов \"SUBSCRIPTION\"",
                expectedResponse, response);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-1992")
    @AllureId("25151")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("eventmanager"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить документ \"SUBSCRIPTION\" с заданным идентификатором документа")
    @Description("Проверить, что получаем документ \"SUBSCRIPTION\" по заданному идентификатору")
    void getDocumentGivenTypeById() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("EVENTMANAGER_DOCUMENT_ID_IDENTIFICATOR_RESPONSE"));
        Response response = getTheReceiveDocumentSpecifiedByIdentifier("SUBSCRIPTION",
                getDocumentValue("EVENTMANAGER_DOCUMENT_SPECIFIED_BY_IDENTIFIER_ID"), 200);
        checkJsonEquality("Проверить, что получаем документ \"SUBSCRIPTION\" по заданному идентификатору", expectedResponse, response);
    }
}