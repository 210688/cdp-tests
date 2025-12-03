package ru.mos.smart.cdp.api;

import api.steps.cdp.erknm.ErknmApiSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageOnly;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.erknm.ErknmData;
import models.cdp.erknm.ErknmRoot;
import models.cdp.erknm.inspectionDecision;
import models.cdp.eventmanager.EventmanagerCrud;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Collections;

import static api.steps.cdp.erknm.ErknmApiSteps.*;
import static api.steps.cdp.eventmanager.EventmanagerApiSteps.deleteDocumentOfSpecifiedType;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.*;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.ErrorMessage.*;
import static utils.FileUtils.readStringFromFile;


@Epic("OASI")
@Feature("CDP")
@Story("ERKNM")
public class ErknmTests {

    @Test
    @Comment("Создание паспорта проверки, запрещены любые действия с созданием на продуктивной среде")
    @OnPreprodAndStageOnly
    @AllureId("20659")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("erknm"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("catalog-register"), @Tag("onlyStageAndPreprod")})
    @DisplayName("Первичная передача паспорта проверки в ЕРКНМ, получение статуса отправки и номера обращения")
    @Description("Проверить, что при отправке запроса приходит статус \"Отправлено\" и номер обращения отправленного в ЕРКНМ")
    void checkSendRequestToErknm() {
        inspectionDecision inspectionDecisionResponse = sendInspectionDecisionInErknm(getDocumentValue("ERKNM_ID_DOCUMENT"), SC_OK);
        checkCodeSendInErknm(inspectionDecisionResponse, "sent");
        checkStatusSent(inspectionDecisionResponse, "Отправлено");
    }

    @Test
    @AllureId("21902")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("erknm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("catalog-register"), @Tag("platform")})
    @DisplayName("Первичная передача паспорта проверки c id \"0d7bde2c-0262-440e-b415-1b173f7ff1\"")
    @Description("Проверить, что если ввести id - \"0d7bde2c-0262-440e-b415-1b173f7ff1\", то приходит сообщение с ошибками:" +
            "error on ErknmService.inspectionDecisionCreateRequest и \"UserMessage: Первичная передача паспорта проверки: ресурс не найден, " +
            "Ошибка получения документа Решение о проверке., Документ не найден.\" ")
    void sendARequestToErknmWithIncorrectId() {
        ErknmData errorMessage = submitInitialPassportVerification(SC_NOT_FOUND);
        checkMessageFromServer(errorMessage, ERKNM_ERROR_ID.content);
        checkUserMessageError(errorMessage, ERKNM_ERROR_RECEIVING_DOCUMENT.content);
    }

    @Test
    @AllureId("21200")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("erknm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("catalog-register"), @Tag("platform"), @Tag("miss")})
    @DisplayName("Прием входящих сообщений ПСО с несуществующими данными")
    @Description("Проверить, что при вводе несуществующих данных, приходит 500 код c ошибкой: Unsupported bus message type: 1 и UserMessage:" +
            "Прием входящих сообщений ПСО: внутренняя ошибка сервера")
    void completeTheRequestMessageInSynchronousMode() {
        ErknmData errorMessage = receivingIncomingPSOMessages("1", "1", SC_INTERNAL_SERVER_ERROR);
        checkMessageFromServer(errorMessage, UNSUPPORTED_BUS_MESSAGE_TYPE.content);
        checkUserMessageError(errorMessage, ERKNM_PSO_ERROR.content);
    }

    @Test
    @AllureId("24870")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("erknm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("catalog-register"), @Tag("platform")})
    @DisplayName("Получить все количества документов заданного типа \"REQUEST\"")
    @Description("Проверить, получаем все количества документов заданного типа \"REQUEST\"")
    void getAllQuantitiesOfDocumentsOfTheGivenTypeRequest() {
        Response response = ErknmApiSteps.getAllQuantitiesOfDocumentsOfTheGivenTypeRequest("REQUEST", SC_OK);
        ErknmApiSteps.checkWeReceiveAllTheQuantitiesOfDocumentsOfTheGivenTypeRequest(response);
    }

    @Test
    @AllureId("24872")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("erknm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("catalog-register"), @Tag("platform")})
    @DisplayName("Получить описания всех типов документов")
    @Description("Проверить, что получаем описания всех типов документов")
    void getDescriptionsOfAllDocumentTypes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ERHNM_DOCUMENT_TYPES_ALL_RESPONSE"));
        Response response = ErknmApiSteps.getDescriptionsOfAllDocumentTypes(SC_OK);
        checkJsonEquality("Проверить, что получаем описания всех типов документов",
                expectedResponse, response);
    }

    @Test
    @AllureId("24871")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("erknm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("catalog-register"), @Tag("platform")})
    @DisplayName("Получить документ заданного типа \"REQUEST\" по идентификатору")
    @Description("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору \"9c15804a-3b2c-49e3-805e-8e632abce9bd\"")
    void getADocumentOfTheSpecifiedTypeRequestByIdentifier() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("ERHNM_CRUD_FETCH_ID_RESPONSE"));
        Response response = ErknmApiSteps.getADocumentOfTheSpecifiedTypeRequestByIdentifier
                ("REQUEST", getDocumentValue("ERHNM_CRUD_FETCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем документ заданного типа \"REQUEST\" по идентификатору" +
                        " \"9c15804a-3b2c-49e3-805e-8e632abce9bd\"",
                expectedResponse, response);
    }

    @Test
    @Comment("На проде нельзя создвать документы для ERKNM")
    @OnPreprodAndStageOnly
    @AllureId("23838")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("erknm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("catalog-register"), @Tag("platform"), @Tag("onlyStageAndPreprod")})
    @DisplayName("Создать новый документ для проверки отправки в ЕРКНМ")
    @Description("Проверить, что получаем новый документ для проверки отправки в ЕРКНМ")
    void createNewDocumentToVerifySubmissionToTheErcnm() {
        ErknmRoot actualDocumentSend = ErknmApiSteps.createNewDocumentToVerifySubmissionToTheErcnm("INSPECTIONDECISION", SC_OK);
        ErknmApiSteps.checkThatWeReceiveNewDocumentToVerifyTheSubmissionToTheErknm(actualDocumentSend,
                "F454873077DA64F9E0530CB17E0A7662",
                "31F7C04242CA41ABD32A64EBBFC721D6", "70A2997FAAE0D7D9C325711500435C8C");
        String id = actualDocumentSend.getId();
        ErknmRoot documentDelete = deleteDocumentOfTheSpecifiedTypeInspection(id, "INSPECTIONDECISION", SC_OK);
        ErknmApiSteps.deleteDocumentForGivenTypeInspection(documentDelete, "F454873077DA64F9E0530CB17E0A7662",
                "31F7C04242CA41ABD32A64EBBFC721D6", "70A2997FAAE0D7D9C325711500435C8C");
        String ids = actualDocumentSend.getId();
        ErknmData errorMessage = deleteSecondTimeDocumentOfTheSpecifiedTypeInspection(ids, "INSPECTIONDECISION", SC_NOT_FOUND);
        ErknmApiSteps.verifyThatTheDocumentIsDeletedForTheGivenTypeInspection(errorMessage, DELETE_DOCUMENT_SPECIFIED.content);
    }
}

