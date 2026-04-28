package ru.mos.smart.cdp.api;

import api.steps.cdp.rnip.RnipSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Defect;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageAndLcsOnly;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.erknm.ErknmData;
import models.cdp.rnip.*;
import models.cdp.rnip.chargeCreate.ResponseCharge;
import models.cdp.rnip.rnipPayment.PaymentResponse;
import models.cdp.rnip.rnipquittance.ResponseQuittance;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static api.steps.cdp.rnip.RnipSteps.*;
import static data.enums.ResponseFromServer.UNRECOGNIZED_TOKEN;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.*;
import static utils.AssertionUtils.JsonAssertions.*;
import static utils.ErrorMessageApi.DELETE_DOCUMENT_SERVICE;
import static utils.FileUtils.readStringFromFile;

@Epic("OASI")
@Feature("CDP")
@Story("RNIP")
public class RnipTest {
    RnipSteps rnipSteps = new RnipSteps();

    @Test
    @OnPreprodAndStageAndLcsOnly
    @AllureId("19888")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("onlyStageAndPreprod")})
    @DisplayName("Отправить id catalogs в рнип")
    @Description("Проверить, что в ответе на запрос содержится информация об" +
            "\"каталоге государственных услуг Комитета по архитектуре и градостроительству города Москвы\"")
    void checkStatusRnip() {
        RnipCatalog catalog = getCatalogRnip(SC_OK);
        rnipSteps.checkNameCatalogRnip(catalog,
                "Каталог государственных услуг Комитета по архитектуре и градостроительству города Москвы");
    }

    @Test
    @AllureId("21243")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Создание начисления с json из сваггера")
    @Description("Проверить, что при отправке запроса с json из сваггера - приходит 400 код с ошибкой: JSON parse error")
    void executeChargeCreateRequestWithIncorrectData() {
        RnipModel errorMessage = creatingAnAccrual(SC_BAD_REQUEST);
        checkMessageFromServer(errorMessage, String.valueOf(UNRECOGNIZED_TOKEN));
    }

    @Test
    @OnPreprodAndStageAndLcsOnly
    @AllureId("20409")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("onlyStageAndPreprod")})
    @DisplayName("Создать начисления РНИП")
    @Description("Проверить, что в РНИП создаётся начисление")
    void checkCreateChargesRnip() {
        RnipCharge charge = createChargeRnip(SC_OK);
        rnipSteps.checkDocumentStatusCharge(charge, "CREATED");
    }

    @Test
    @AllureId("25217")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить записи очереди запросов для заданного документа")
    @Description("Проверить, что получаем запись очереди запросов заданного документа")
    void getRequestQueueEntriesForGivenDocument() {
        RnipResponseItem[] documentDocId = getRequestQueueEntries(SC_OK);
        RnipSteps.checkThatDataIsReceivedForTheSpecifiedDocument(documentDocId,
                "CATALOG",
                "2c49988d-8519-409c-b31a-0f14621c4069",
                "EXPORT");
    }

    @Test
    @AllureId("25219")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp")})
    @DisplayName("Получить запись запроса со статусом отправки 'NEW' и этапом операции 'GET_STATUS' ")
    @Description("Проверить, что ответе получаем документ со статусом отправки 'NEW' ")
    void getRequestQueueRecordsWithAGivenStageAndSubmissionStatus() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_SENDING_STATUS_STAGE"));
        Response response = getRequestQueueRecords(SC_OK);
        checkJsonBlockEqualityExcludingField("Проверить получение документа со статусом отправки 'NEW' ",
                expectedResponse,
                response,
                "id",
                getDocumentValue("RNIP_ID_SENDING_STATUS"),
                "request");
    }

    @Test
    @AllureId("25226")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить услугу")
    @Description("Проверить, что приходят данные на получение услуги")
    void getService() {
        RnipService service = RnipSteps.getService("54742502-41b9-44eb-9eb0-df8af59360a2", SC_OK);
        RnipSteps.checkThatTheDataForReceivingTheServiceIsReceived(service,
                "54742502-41b9-44eb-9eb0-df8af59360a2",
                "2c49988d-8519-409c-b31a-0f14621c4069",
                "NZPR000007");
    }

    @Test
    @AllureId("25228")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp")})
    @DisplayName("Очистить информацию об обновлении данных каталога")
    @Description("Проверить, что получаем информацию об обновлениях данных каталога")
    void clearCatalogDataUpdateInformation() {
        RnipService clear = RnipSteps.clearCatalogData("54742502-41b9-44eb-9eb0-df8af59360a2", SC_OK);
        RnipSteps.checkThatDataIsComingToUpdateTheData(clear, "54742502-41b9-44eb-9eb0-df8af59360a2",
                "54742502-41b9-44eb-9eb0-df8af59360a2",
                "2c49988d-8519-409c-b31a-0f14621c4069", "NZPR000007");
    }

    @Test
    @OnPreprodAndStageAndLcsOnly
    @AllureId("25220")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("onlyStageAndPreprod")})
    @DisplayName("Обновить информацию о сообщении в очереди запросов")
    @Description("Проверить, что получаем обновленную информацию в очереди запросов")
    void updateMessageInformationInTheRequestQueue() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_REQUEST_POOL_UPDATE_RESPONSE"));
        Response response = RnipSteps.updateMessageInformationInTheRequestQueue(SC_OK);
        checkJsonEquality("Проверить, что получаем обновленную информацию в очереди запросов", expectedResponse, response);
    }

    @Test
    @OnPreprodAndStageAndLcsOnly
    @AllureId("25218")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("onlyStageAndPreprod")})
    @DisplayName("Переотправить сообщение в очереди запросов")
    @Description("Проверить, что переотправляется сообщенрие в очереди запросов")
    void resendMessageInRequestQueue() {
        RnipSteps.resendMessageInRequestQueue("4d6af3c4-8c36-4ec0-bf89-27cb7926ba84", SC_OK);
    }

    @Test
    @OnPreprodAndStageAndLcsOnly
    @Defect({"https://itpm.mos.ru/browse/CDP-1488"})
    @AllureId("25120")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"), @Tag("onlyStageAndPreprod"),
            @Tag("defect")})
    @DisplayName("Получить все начисления")
    @Description("Проверить, что приходят все начисления")
    void getAllAccruals() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_CHARGE_ID_RESPONSE"));
        Response response = RnipSteps.getAllAccruals(SC_OK);
        checkJsonBlockEquality("Проверить, что приходят все начисления",
                expectedResponse,
                response,
                "id",
                getDocumentValue("RNIP_CHARGE_ID"));
    }

    @Test
    @AllureId("25127")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить информацию обо всех платежах")
    @Description("Проверить, что приходит информация обо всех платежах")
    void getInformationAboutAllPayments() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_PAYMENT_CONTROLLER_ID_RESPONSE"));
        Response response = RnipSteps.getInformationAboutAllPayments(SC_OK);
        checkJsonBlockEquality("Проверить, что приходит информация обо всех платежах",
                expectedResponse,
                response,
                "id",
                getDocumentValue("RNIP_PAYMENT_CONTROLLER_ID"));
    }

    @Test
    @AllureId("25129")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить информацию обо всех платежах с заданным уникальным идентификатором начисления(УИН)")
    @Description("Проверить, что получаем информацию обо всех платежах с заданным уникальным идентификатором начисления(УИН)")
    void getInformationAboutAllPaymentsWithASpecifiedUniqueAccrualIdentifier() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_PAYMENT_CHARGE_UIN_RESPONSE"));
        Response response = RnipSteps.getInformationAboutAllPaymentsWithASpecifiedUniqueAccrualIdentifier
                (getDocumentValue("RNIP_PAYMENT_CHARGE_UIN"), SC_OK);
        RnipSteps.checkThatWeReceiveInformationAboutAllPaymentsWithASpecifiedUniqueAccrualIdentifier(expectedResponse, response);
    }

    @Test
    @AllureId("25126")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить информацию обо всех типах дисконтирования с их описанием")
    @Description("Проверить, что получаем информацию обо всех типах дисконтирования с их описанием")
    void getInformationAboutAllTypesOfDiscountingWithTheirDescription() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_DISCOUNT_TYPE_RESPONSE"));
        Response response = RnipSteps.getInformationAboutAllTypesOfDiscountingWithTheirDescription(SC_OK);
        checkJsonEquality("Проверить, что получаем информацию обо всех типах дисконтирования с их описанием",
                expectedResponse, response);
    }

    @Test
    @AllureId("25216")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить информацию обо всех типах квитирования с их описанием")
    @Description("Проверить, что получаем информацию обо всех типах квитирования с их описанием")
    void getInformationAboutAllTypesOfAcknowledgementWithTheirDescription() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_QUITTANCE_TYPE_RESPONSE"));
        Response response = RnipSteps.getInformationAboutAllTypesOfAcknowledgementWithTheirDescription(SC_OK);
        RnipSteps.checkThatWeReceiveInformationAboutAllTypesOfAcknowledgementWithTheirDescription(expectedResponse, response);
    }

    @Test
    @AllureId("25208")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить информацию о квитанции")
    @Description("Проверить, что получаем информацию о квитанции")
    void getReceiptInformation() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_QUITTANCE_ID_RESPONSE"));
        Response response = RnipSteps.getReceiptInformation(getDocumentValue("RNIP_QUITTANCE_ID"), SC_OK);
        RnipSteps.checkThatWeReceiveReceiptInformation(expectedResponse, response);
    }

    @Test
    @AllureId("25221")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить каталог отправителя")
    @Description("Проверить, что получаем каталог отправителя")
    void getSenderCatalog() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_CATALOG_SENDER_RESPONSE"));
        Response response = RnipSteps.getSenderCatalog("362dfa", SC_OK);
        RnipSteps.checkThatWeReceiveTheSendersDirectory(expectedResponse, response);
    }

    @Test
    @AllureId("25206")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить набор профилей поддерживаемых ЕЦП РНИП")
    @Description("Проверить, что получаем набор профилей поддерживаемых ЕЦП РНИП")
    void getASetOfProfilesSupportedByTheEcpRnip() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_PROFILES_RESPONSE"));
        Response response = RnipSteps.getASetOfProfilesSupportedByTheEcpRnip(SC_OK);
        RnipSteps.checkThatWeReceiveASetOfProfilesSupportedByTheEcpRnip(expectedResponse, response);
    }

    @Test
    @AllureId("25121")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить начисления по id")
    @Description("Проверить, что получаем начисления по id")
    void getYourAccrualsId() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_CHARGE_ID_RESPONSE"));
        Response response = RnipSteps.getAccrualsById(getDocumentValue("RNIP_CHARGE_ID"), SC_OK);
        RnipSteps.checkThatWeReceiveAccrualsById(expectedResponse, response);
    }

    @Test
    @AllureId("25224")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Формировать идентификатор начисления по идентификатору отправителя и номеру начисления")
    @Description("Проверить, что формируется идентификатор начисления по идентификатору отправителя и номеру начисления")
    void generateAnAccrualIdentifierBasedOnTheSenderIdentifierAndAccrualNumber() {
        String expectedResponse = "031624000000000undefined0";
        Response response = RnipSteps.generateAnAccrualIdentifierBasedOnTheSenderIdentifierAndAccrualNumber(SC_OK);
        RnipSteps.checkThatTheAccrualIdentifierIsGeneratedByTheSenderIdentifierAndTheAccrualNumber(expectedResponse, response);
    }

    @Test
    @AllureId("25124")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить информацию о платежах по начислению")
    @Description("Проверить, что получаем информацию о платежах по начислению")
    void getInformationAboutPaymentsOnAccrual() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_CHARGE_ID_PAYMENTS_RESPONSE"));
        Response response = RnipSteps.getInformationAboutPaymentsOnAccrual(getDocumentValue("RNIP_CHARGE_ID_PAYMENTS"), SC_OK);
        RnipSteps.checkThatWeReceiveInformationAboutPaymentsOnAccrual(expectedResponse, response);
    }

    @Test
    @AllureId("25128")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить информацию о платеже")
    @Description("Проверить, что получаем информацию о платеже")
    void getPaymentInformation() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_PAYMENT_ID_RESPONSE"));
        Response response = RnipSteps.getPaymentInformation(getDocumentValue("RNIP_PAYMENT_ID"), SC_OK);
        RnipSteps.checkThatWeReceivePaymentInformation(expectedResponse, response);
    }

    @Test
    @AllureId("25119")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить каталог с наименованием \"Каталог государственных услуг Комитета по архитектуре и градостроительству города Москвы\"")
    @Description("Проверить, что получаем каталог по наименованию \"Каталог государственных услуг Комитета по архитектуре и градостроительству города Москвы\"")
    void getCatalogById() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_CATALOG_ID"));
        Response response = RnipSteps.getCatalogId("2c49988d-8519-409c-b31a-0f14621c4069", SC_OK);
        RnipSteps.checkThatWeGetTheDirectoryById(expectedResponse, response);
    }

    @Test
    @OnPreprodAndStageAndLcsOnly
    @AllureId("25122")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
            @Tag("onlyStageAndPreprod")})
    @DisplayName("Обновить данные начисления со статусом \"SEND_NEW\"")
    @Description("Проверить, что получаем обновленые данные начисления со статусом \"SEND_NEW\"")
    void updateAccrualData() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_UPDATE_RESPONSE"));
        Response response = RnipSteps.updateAccrualDatagetCatalogId(getDocumentValue("RNIP_UPDATE_ID"), SC_OK);
        RnipSteps.checkThatWeAreReceivingUpdatedAccrualData(expectedResponse, response);
    }

    @Test
    @AllureId("25223")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Формировать идентификатор начисления по идентификатору отправителя")
    @Description("Проверить, что получаем формирование идентификатора начисления по идентификатору отправителя")
    void generateAccrualIdentifierBasedOnSenderIdentifier() {
        Response response = RnipSteps.generateAccrualIdentifierBasedOnSenderIdentifier("111111", SC_OK);
        RnipSteps.checkThatWeReceiveTheFormationOfTheAccrualIdentifierByTheSenderIdentifier(response, 25);
    }

    @Test
    @AllureId("25225")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Формировать идентификатор услуги по идентификатору отправителя")
    @Description("Проверить, что формируется идентификатор услуги по идентификатору отправителя")
    void generateServiceIdentifierBasedOnSenderIdentifier() {
        Response response = RnipSteps.generateServiceIdentifierBasedOnSenderIdentifier("362dfa", SC_OK);
        RnipSteps.checkThatServiceIdentifierIsGeneratedBasedOnSenderIdentifier(response, "362dfa");
    }

    @Test
    @AllureId("25209")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Обновить данные квитанции со статусом \"QUITTANCE\"")
    @Description("Проверить, что обновляются данные квитанции со статусом \"QUITTANCE\"")
    void updateReceiptDataWithTheStatusQuittance() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_PATCH_QUITTANCE_RESPONSE"));
        Response response = RnipSteps.updateReceiptDataWithTheStatusQuittance(getDocumentValue("RNIP_PATCH_QUITTANCE_REQUEST_ID"), SC_OK);
        checkJsonEquality("Проверить, что обновляются данные квитанции со статусом \"QUITTANCE\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("25117")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Очистить информацию об обновлении данных каталога по системе кода")
    @Description("Проверить, что очищается информация об обновлении данных каталога")
    void clearCatalogDataUpdateInformationController() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_CATALOG_UPDATE_CLEAR_RESPONSE"));
        Response response = RnipSteps.clearCatalogDataUpdateInformationController(getDocumentValue("RNIP_CATALOG_UPDATE_CLEAR_ID"), SC_OK);
        RnipSteps.verifyThatTheDirectoryDataUpdateInformationIsCleared(expectedResponse, response);
    }

    @Test
    @OnPreprodAndStageAndLcsOnly
    @Comment(description = "На проде нельзя создавать новые квитанции. Здесь проверяется ещё тест 25210")
    @AllureId("25213")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
            @Tag("onlyStageAndPreprod")})
    @DisplayName("Создать квитанцию по типу \"FORCED\"")
    @Description("Проверить, что создаётся новая квитанция по типу \"FORCED\"")
    void createAReceipt() {
        ResponseQuittance quittance = RnipSteps.createAReceipt(SC_OK);
        RnipSteps.checkThatANewReceiptIsBeingCreated(quittance, getDocumentValue("RNIP_QUITTANCE_CREATE_CHARGE_ID"),
                getDocumentValue("RNIP_QUITTANCE_CREATE_QUITTANCE_TYPE"), "R_087f6fd9-db2b-4813-8ba5-62cb923b9b25");
        String eventId = quittance.getId();
        RnipSteps.generateARequestInTheRnipIsToExportAReceipt(eventId, SC_OK);

    }

    @Test
    @OnPreprodAndStageAndLcsOnly
    @Comment(description = "На проде нельзя создавать новые начисления")
    @AllureId("25125")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
            @Tag("onlyStageAndPreprod")})
    @DisplayName("Создать начисление")
    @Description("Проверить, что создаётся новое начисление")
    void createAnAccrual() {
        ResponseCharge paramerts = RnipSteps.createAnAccrual(SC_OK);
        RnipSteps.checkThatANewChargeIsBeingCreated(paramerts, "54742502-41b9-44eb-9eb0-df8af59360a2",
                "CREATED", "AAAA362DFA0000102051");
    }

    @Test
    @OnPreprodAndStageAndLcsOnly
    @Comment(description = "На проде нельзя создавать новые платежи")
    @AllureId("25205")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
            @Tag("onlyStageAndPreprod")})
    @DisplayName("Создать платёж")
    @Description("Проверить, что создаётся новый платёж")
    void createPayment() {
        PaymentResponse parametrs = RnipSteps.createPayment(SC_OK);
        RnipSteps.checkThatANewPaymentIsBeingCreated(parametrs, getDocumentValue("RNIP_PAYMENT_CREATE_CHARGE_ID"),
                getDocumentValue("RNIP_PAYMENT_CREATE_PAYMENT_ID"), "303E1D");
    }

    @Test
    @OnPreprodAndStageAndLcsOnly
    @Comment(description = "На проде нельзя формировать запросы в ИС РНИП")
    @AllureId("25123")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
            @Tag("onlyStageAndPreprod")})
    @DisplayName("Формировать запрос в ИС РНИП для получение квитанции для заданного начисления")
    @Description("Проверить, что формируется запрос в ИС РНИП для получение квитанции для заданного начисления c типом \"CHARGE\"")
    void generateARequestInTheRnipIsToReceiveAReceiptForAGivenAccrual() {
        RnipSteps.generateARequestInTheRnipIsToReceiveAReceiptForAGivenAccrual(getDocumentValue("RNIP_CHARGE_ID_ACKNOWLEDGMENT"), SC_OK);
    }

    @Test
    @AllureId("25207")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
            @Tag("prod")})
    @DisplayName("Получить информацию документов обо всех квитанциях в системе рнип")
    @Description("Проверить, что получаем информацию документов обо всех квитанциях в системе рнип")
    void getInformationAboutAllReceipts() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_QUITTANCE_RESPONSE"));
        Response response = RnipSteps.getInformationAboutAllReceipts(SC_OK);
        checkJsonBlockEquality("Проверить, что получаем информацию документов обо всех квитанциях в системе рнип",
                expectedResponse,
                response,
                "id",
                getDocumentValue("RNIP_QUITTANCE_RESPONSE_ID"));
    }

    @Test
    @AllureId("25211")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
            @Tag("prod")})
    @DisplayName("Получить информацию документов обо всех квитанциях с заданным идентификатором начисления в системе рнип")
    @Description("Проверить, что получаем информацию документов обо всех квитанциях с заданным идентификатором" +
            " \"f62d8724-e4af-48a4-b1ab-87875a280b9b\" начисления в системе рнип")
    void getInformationAboutAllReceiptsWithAGivenAccrualId() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_QUITTANCE_RESPONSE"));
        Response response = RnipSteps.getInformationAboutAllReceiptsWithAGivenAccrualId(getDocumentValue("RNIP_QUITTANCE_CHARGE_ID"), SC_OK);
        checkJsonBlockEquality("Проверить, что получаем информацию документов обо всех квитанциях с" +
                        " заданным идентификатором \"f62d8724-e4af-48a4-b1ab-87875a280b9b\" начисления в системе рнип",
                expectedResponse,
                response,
                "id",
                getDocumentValue("RNIP_QUITTANCE_RESPONSE_ID"));
    }

    @Test
    @AllureId("25215")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
            @Tag("prod")})
    @DisplayName("Получить информацию документов обо всех квитанциях с заданным идентификатором платежа в системе РНИП")
    @Description("Проверить, что получаем информацию документов обо всех квитанциях с заданным идентификатором" +
            " \"10445252254490403005202310949943\" платежа в системе РНИП")
    void getInformationAboutAllReceiptsWithAGivenPaymentIdentifierInTheRnipSystem() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_QUITTANCE_RESPONSE"));
        Response response = RnipSteps.getInformationAboutAllReceiptsWithAGivenPaymentIdentifierInTheRnipSystem(getDocumentValue
                ("RNIP_QUITTANCE_RNIP_PAYMENT_ID"), SC_OK);
        checkJsonBlockEquality("Проверить, что получаем информацию документов обо всех квитанциях с" +
                        " заданным идентификатором \"10445252254490403005202310949943\" платежа в системе РНИП",
                expectedResponse,
                response,
                "id",
                getDocumentValue("RNIP_QUITTANCE_RESPONSE_ID"));
    }

    @Test
    @AllureId("25214")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
            @Tag("prod")})
    @DisplayName("Получить информацию документов обо всех квитанциях с заданным идентификатором плательщика в системе рнип")
    @Description("Проверить, что получаем информацию документов обо всех квитанциях с заданным идентификатором" +
            " \"2007722739668772201001\" плательщика в системе рнип")
    void getInformationAboutAllReceiptsWithAGivenPayerId() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_QUITTANCE_PAYER_RESPONSE"));
        Response response = RnipSteps.getInformationAboutAllReceiptsWithAGivenPayerId(getDocumentValue("RNIP_QUITTANCE_PAYER_ID"), SC_OK);
        checkJsonBlockEquality("Проверить, что получаем информацию документов обо всех квитанциях с" +
                        " заданным идентификатором \"2007722739668772201001\"  плательщика в системе рнип",
                expectedResponse,
                response,
                "id",
                getDocumentValue("RNIP_QUITTANCE_PAYER_IDENTIFIER"));
    }

    @Test
    @AllureId("25212")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
            @Tag("prod")})
    @DisplayName("Получить информацию документов обо всех квитанциях с заданным уникальным идентификатором начисления(УИН) в системе рнип")
    @Description("Проверить, что получаем информацию документов обо всех квитанциях с заданным уникальным идентификатором" +
            " \"0316240000000000000923521\" начисления(УИН) в системе рнип")
    void getInformationAboutAllReceiptsWithASpecifiedUniqueAccrualIdentifierUin() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_QUITTANCE_PAYER_RESPONSE"));
        Response response = RnipSteps.getInformationAboutAllReceiptsWithASpecifiedUniqueAccrualIdentifierUin
                (getDocumentValue("RNIP_QUITTANCE_CHARGE_UIN_BILL_ID"), SC_OK);
        checkJsonBlockEquality("Проверить, что получаем информацию документов обо всех квитанциях с заданным" +
                        " уникальным идентификатором \"0316240000000000000923521\" начисления(УИН) в системе рнип",
                expectedResponse,
                response,
                "id",
                getDocumentValue("RNIP_QUITTANCE_PAYER_IDENTIFIER"));
    }

    @Test
    @OnPreprodAndStageAndLcsOnly
    @AllureId("25227")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
            @Tag("onPreprodAndStageAndLcsOnly")})
    @DisplayName("Обновить данные услуги")
    @Description("Проверить, что обновляются данные услуги")
    void updateServiceData() {
        RnipService update = RnipSteps.updateServiceData("54742502-41b9-44eb-9eb0-df8af59360a2", SC_OK);
        RnipSteps.checkThatDataIsComingToUpdateTheData(update, "54742502-41b9-44eb-9eb0-df8af59360a2",
                "54742502-41b9-44eb-9eb0-df8af59360a2",
                "2c49988d-8519-409c-b31a-0f14621c4069", "NZPR000007");
        RnipService clear = RnipSteps.clearCatalogData("54742502-41b9-44eb-9eb0-df8af59360a2", SC_OK);
        RnipSteps.checkThatDataIsComingToUpdateTheData(clear, "54742502-41b9-44eb-9eb0-df8af59360a2",
                "54742502-41b9-44eb-9eb0-df8af59360a2",
                "2c49988d-8519-409c-b31a-0f14621c4069", "NZPR000007");
    }

    @Test
    @Comment(description = "На проде нельзя создавать услуги для рнип")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("25229")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
            @Tag("onPreprodAndStageOnly")})
    @DisplayName("Создать услугу")
    @Description("Проверить, что создаётся услуга")
    void createService() {
        RnipService create = RnipSteps.createService(SC_OK);
        RnipSteps.checkThatDataIsBeingReceivedToCreateTheService(create, "2c49988d-8519-409c-b31a-0f14621c4069",
                "CREATED", "NZPR000007");
        String eventId = create.getId();
        RnipService documentDelete = RnipSteps.deleteDocumentOfTheSpecifiedTypeService(eventId, "SERVICE", SC_OK);
        RnipSteps.checkThatDataIsBeingReceivedToDeleteTheService(documentDelete, "2c49988d-8519-409c-b31a-0f14621c4069",
                "CREATED", "NZPR000007");
        ErknmData errorMessage = RnipSteps.getServiceForService(eventId, SC_NOT_FOUND);
        RnipSteps.verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeService(errorMessage, DELETE_DOCUMENT_SERVICE.content);
    }
}


