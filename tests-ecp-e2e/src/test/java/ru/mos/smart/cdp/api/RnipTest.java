//package ru.mos.smart.cdp.api;
// package ru.mos.smart.tests.cdp.api;
//
//import com.fasterxml.jackson.core.JsonProcessingException;
//import io.qameta.allure.*;
//import io.restassured.response.Response;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Tag;
//import org.junit.jupiter.api.Tags;
//import org.junit.jupiter.api.Test;
//import ru.mos.smart.api.steps.cdp.rnip.RnipSteps;
//
//import ru.mos.smart.helpers.annotations.Comment;
//import ru.mos.smart.helpers.annotations.Defect;
//import ru.mos.smart.helpers.junit.Layer;
//import ru.mos.smart.helpers.junit.OnPreprodAndStageOnly;
//import ru.mos.smart.models.rnip.*;
//import ru.mos.smart.models.rnip.chargeCreate.ResponseCharge;
//import ru.mos.smart.models.rnip.rnipPayment.PaymentResponse;
//import ru.mos.smart.models.rnip.rnipquittance.ResponseQuittance;
//
//import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
//import static org.apache.http.HttpStatus.SC_OK;
//import static ru.mos.smart.api.steps.cdp.rnip.RnipSteps.*;
//import static ru.mos.smart.data.enums.DocumentValueProvider.getDocumentValue;
//import static ru.mos.smart.data.enums.ResponseFromServer.UNRECOGNIZED_TOKEN;
//import static ru.mos.smart.helpers.utils.FileUtils.readStringFromFile;
//import static ru.mos.smart.testutils.AssertionJsonUtils.JsonAssertions.*;
//import static ru.mos.smart.testutils.AssertionJsonUtils.JsonAssertions.checkJsonBlockEquality;
//
//@Epic("OASI")
//@Feature("CDP")
//@Story("RNIP")
//public class RnipTest {
//    RnipSteps rnipSteps = new RnipSteps();
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("19888")
//    @Owner("Soldatov")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("onlyStageAndPreprod")})
//    @DisplayName("Отправить id catalogs в рнип")
//    @Description("Проверить, что в ответе на запрос содержится информация об" +
//            "\"каталоге государственных услуг Комитета по архитектуре и градостроительству города Москвы\"")
//    void checkStatusRnip() {
//        RnipCatalog catalog = getCatalogRnip(SC_OK);
//        rnipSteps.checkNameCatalogRnip(catalog,
//                "Каталог государственных услуг Комитета по архитектуре и градостроительству города Москвы");
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("21243")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("negative"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Создание начисления с json из сваггера")
//    @Description("Проверить, что при отправке запроса с json из сваггера - приходит 400 код с ошибкой: JSON parse error")
//    void executeChargeCreateRequestWithIncorrectData() {
//        RnipModel errorMessage = creatingAnAccrual(SC_BAD_REQUEST);
//        checkMessageFromServer(errorMessage, String.valueOf(UNRECOGNIZED_TOKEN));
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("20409")
//    @Owner("Soldatov")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("onlyStageAndPreprod")})
//    @DisplayName("Создать начисления РНИП")
//    @Description("Проверить, что в РНИП создаётся начисление")
//    void checkCreateChargesRnip() {
//        RnipCharge charge = createChargeRnip(SC_OK);
//        rnipSteps.checkDocumentStatusCharge(charge, "CREATED");
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25217")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Получить записи очереди запросов для заданного документа")
//    @Description("Проверить, что получаем запись очереди запросов заданного документа")
//    void getRequestQueueEntriesForGivenDocument() {
//        RnipResponseItem[] documentDocId = getRequestQueueEntries(SC_OK);
//        RnipSteps.checkThatDataIsReceivedForTheSpecifiedDocument(documentDocId,
//                "REQUEST",
//                "CATALOG",
//                "2c49988d-8519-409c-b31a-0f14621c4069",
//                "EXPORT");
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25219")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp")})
//    @DisplayName("Получить запись запроса со статусом отправки 'NEW' и этапом операции 'GET_STATUS' ")
//    @Description("Проверить, что ответе получаем документ со статусом отправки 'NEW' ")
//    void getRequestQueueRecordsWithAGivenStageAndSubmissionStatus() {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_SENDING_STATUS_STAGE"));
//        Response response = getRequestQueueRecords(SC_OK);
//        checkJsonBlockEqualityExcludingField("Проверить получение документа со статусом отправки 'NEW' ",
//                expectedResponse,
//                response,
//                "id",
//                getDocumentValue("RNIP_ID_SENDING_STATUS"),
//                "request");
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25226")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Получить услугу")
//    @Description("Проверить, что приходят данные на получение услуги")
//    void getService() {
//        RnipService service = RnipSteps.getService("54742502-41b9-44eb-9eb0-df8af59360a2", SC_OK);
//        RnipSteps.checkThatTheDataForReceivingTheServiceIsReceived(service,
//                "54742502-41b9-44eb-9eb0-df8af59360a2",
//                "2c49988d-8519-409c-b31a-0f14621c4069",
//                "NZPR000007");
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25228")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("onlyStageAndPreprod")})
//    @DisplayName("Очистить информацию об обновлении данных каталога")
//    @Description("Проверить, что получаем информацию об обновлениях данных каталога")
//    void clearCatalogDataUpdateInformation() {
//        RnipService clear = RnipSteps.clearCatalogData("54742502-41b9-44eb-9eb0-df8af59360a2", SC_OK);
//        RnipSteps.checkThatDataIsComingToUpdateTheData(clear, "54742502-41b9-44eb-9eb0-df8af59360a2",
//                "54742502-41b9-44eb-9eb0-df8af59360a2",
//                "2c49988d-8519-409c-b31a-0f14621c4069", "NZPR000007");
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25220")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("onlyStageAndPreprod")})
//    @DisplayName("Обновить информацию о сообщении в очереди запросов")
//    @Description("Проверить, что получаем обновленную информацию в очереди запросов")
//    void updateMessageInformationInTheRequestQueue() throws JsonProcessingException {
//        String expectedResponse = readStringFromFile("src/test/resources/filesForTest/rnip/request-poolUpdate/responseBody.json");
//        Response response = RnipSteps.updateMessageInformationInTheRequestQueue(SC_OK);
//        RnipSteps.checkThatWeAreReceivingUpdatedInformationInTheRequestQueue(expectedResponse, response);
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25218")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("onlyStageAndPreprod")})
//    @DisplayName("Переотправить сообщение в очереди запросов")
//    @Description("Проверить, что переотправляется сообщенрие в очереди запросов")
//    void resendMessageInRequestQueue() {
//        RnipSteps.resendMessageInRequestQueue("4d6af3c4-8c36-4ec0-bf89-27cb7926ba84", SC_OK);
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @Defect({"https://itpm.mos.ru/browse/CDP-1488"})
//    @AllureId("25120")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Получить все начисления")
//    @Description("Проверить, что приходят все начисления")
//    void getAllAccruals() {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_CHARGE_ID_RESPONSE"));
//        Response response = RnipSteps.getAllAccruals(SC_OK);
//        checkJsonBlockEquality("Проверить, что приходят все начисления",
//                expectedResponse,
//                response,
//                "id",
//                getDocumentValue("RNIP_CHARGE_ID"));
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25127")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Получить информацию обо всех платежах")
//    @Description("Проверить, что приходит информация обо всех платежах")
//    void getInformationAboutAllPayments() {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_PAYMENT_CONTROLLER_ID_RESPONSE"));
//        Response response = RnipSteps.getInformationAboutAllPayments(SC_OK);
//        checkJsonBlockEquality("Проверить, что приходит информация обо всех платежах",
//                expectedResponse,
//                response,
//                "id",
//                getDocumentValue("RNIP_PAYMENT_CONTROLLER_ID"));
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25129")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Получить информацию обо всех платежах с заданным уникальным идентификатором начисления(УИН)")
//    @Description("Проверить, что получаем информацию обо всех платежах с заданным уникальным идентификатором начисления(УИН)")
//    void getInformationAboutAllPaymentsWithASpecifiedUniqueAccrualIdentifier() throws JsonProcessingException {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_PAYMENT_CHARGE_UIN_RESPONSE"));
//        Response response = RnipSteps.getInformationAboutAllPaymentsWithASpecifiedUniqueAccrualIdentifier
//                (getDocumentValue("RNIP_PAYMENT_CHARGE_UIN"), SC_OK);
//        RnipSteps.checkThatWeReceiveInformationAboutAllPaymentsWithASpecifiedUniqueAccrualIdentifier(expectedResponse, response);
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25126")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Получить информацию обо всех типах дисконтирования с их описанием")
//    @Description("Проверить, что получаем информацию обо всех типах дисконтирования с их описанием")
//    void getInformationAboutAllTypesOfDiscountingWithTheirDescription() throws JsonProcessingException {
//        String expectedResponse = readStringFromFile("src/test/resources/filesForTest/rnip/rnip-discount-type/response.json");
//        Response response = RnipSteps.getInformationAboutAllTypesOfDiscountingWithTheirDescription(SC_OK);
//        RnipSteps.checkThatWeReceiveInformationAboutAllTypesOfDiscountingWithTheirDescription(expectedResponse, response);
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25216")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Получить информацию обо всех типах квитирования с их описанием")
//    @Description("Проверить, что получаем информацию обо всех типах квитирования с их описанием")
//    void getInformationAboutAllTypesOfAcknowledgementWithTheirDescription() throws JsonProcessingException {
//        String expectedResponse = readStringFromFile("src/test/resources/filesForTest/rnip/rnip-quittance-type/response.json");
//        Response response = RnipSteps.getInformationAboutAllTypesOfAcknowledgementWithTheirDescription(SC_OK);
//        RnipSteps.checkThatWeReceiveInformationAboutAllTypesOfAcknowledgementWithTheirDescription(expectedResponse, response);
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25208")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Получить информацию о квитанции")
//    @Description("Проверить, что получаем информацию о квитанции")
//    void getReceiptInformation() {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_QUITTANCE_ID_RESPONSE"));
//        Response response = RnipSteps.getReceiptInformation(getDocumentValue("RNIP_QUITTANCE_ID"), SC_OK);
//        RnipSteps.checkThatWeReceiveReceiptInformation(expectedResponse, response);
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25221")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Получить каталог отправителя")
//    @Description("Проверить, что получаем каталог отправителя")
//    void getSenderCatalog() throws JsonProcessingException {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_CATALOG_SENDER_RESPONSE"));
//        Response response = RnipSteps.getSenderCatalog("362dfa", SC_OK);
//        RnipSteps.checkThatWeReceiveTheSendersDirectory(expectedResponse, response);
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25206")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Получить набор профилей поддерживаемых ЕЦП РНИП")
//    @Description("Проверить, что получаем набор профилей поддерживаемых ЕЦП РНИП")
//    void getASetOfProfilesSupportedByTheEcpRnip() throws JsonProcessingException {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_PROFILES_RESPONSE"));
//        Response response = RnipSteps.getASetOfProfilesSupportedByTheEcpRnip(SC_OK);
//        RnipSteps.checkThatWeReceiveASetOfProfilesSupportedByTheEcpRnip(expectedResponse, response);
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25121")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Получить начисления по id")
//    @Description("Проверить, что получаем начисления по id")
//    void getYourAccrualsId() throws JsonProcessingException {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_CHARGE_ID_RESPONSE"));
//        Response response = RnipSteps.getAccrualsById(getDocumentValue("RNIP_CHARGE_ID"), SC_OK);
//        RnipSteps.checkThatWeReceiveAccrualsById(expectedResponse, response);
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25224")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Формировать идентификатор начисления по идентификатору отправителя и номеру начисления")
//    @Description("Проверить, что формируется идентификатор начисления по идентификатору отправителя и номеру начисления")
//    void generateAnAccrualIdentifierBasedOnTheSenderIdentifierAndAccrualNumber() {
//        String expectedResponse = "031624000000000undefined0";
//        Response response = RnipSteps.generateAnAccrualIdentifierBasedOnTheSenderIdentifierAndAccrualNumber(SC_OK);
//        RnipSteps.checkThatTheAccrualIdentifierIsGeneratedByTheSenderIdentifierAndTheAccrualNumber(expectedResponse, response);
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25124")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Получить информацию о платежах по начислению")
//    @Description("Проверить, что получаем информацию о платежах по начислению")
//    void getInformationAboutPaymentsOnAccrual() throws JsonProcessingException {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_CHARGE_ID_PAYMENTS_RESPONSE"));
//        Response response = RnipSteps.getInformationAboutPaymentsOnAccrual(getDocumentValue("RNIP_CHARGE_ID_PAYMENTS"), SC_OK);
//        RnipSteps.checkThatWeReceiveInformationAboutPaymentsOnAccrual(expectedResponse, response);
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25128")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Получить информацию о платеже")
//    @Description("Проверить, что получаем информацию о платеже")
//    void getPaymentInformation() throws JsonProcessingException {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_PAYMENT_ID_RESPONSE"));
//        Response response = RnipSteps.getPaymentInformation(getDocumentValue("RNIP_PAYMENT_ID"), SC_OK);
//        RnipSteps.checkThatWeReceivePaymentInformation(expectedResponse, response);
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25119")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Получить каталог с наименованием \"Каталог государственных услуг Комитета по архитектуре и градостроительству города Москвы\"")
//    @Description("Проверить, что получаем каталог по наименованию \"Каталог государственных услуг Комитета по архитектуре и градостроительству города Москвы\"")
//    void getCatalogById() throws JsonProcessingException {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_CATALOG_ID"));
//        Response response = RnipSteps.getCatalogId("2c49988d-8519-409c-b31a-0f14621c4069", SC_OK);
//        RnipSteps.checkThatWeGetTheDirectoryById(expectedResponse, response);
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25122")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Обновить данные начисления со статусом \"SEND_NEW\"")
//    @Description("Проверить, что получаем обновленые данные начисления со статусом \"SEND_NEW\"")
//    void updateAccrualData() {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_UPDATE_RESPONSE"));
//        Response response = RnipSteps.updateAccrualDatagetCatalogId(getDocumentValue("RNIP_UPDATE_ID"), SC_OK);
//        RnipSteps.checkThatWeAreReceivingUpdatedAccrualData(expectedResponse, response);
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25223")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Формировать идентификатор начисления по идентификатору отправителя")
//    @Description("Проверить, что получаем формирование идентификатора начисления по идентификатору отправителя")
//    void generateAccrualIdentifierBasedOnSenderIdentifier() {
//        Response response = RnipSteps.generateAccrualIdentifierBasedOnSenderIdentifier("111111", SC_OK);
//        RnipSteps.checkThatWeReceiveTheFormationOfTheAccrualIdentifierByTheSenderIdentifier(response, 25);
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25225")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Формировать идентификатор услуги по идентификатору отправителя")
//    @Description("Проверить, что формируется идентификатор услуги по идентификатору отправителя")
//    void generateServiceIdentifierBasedOnSenderIdentifier() {
//        Response response = RnipSteps.generateServiceIdentifierBasedOnSenderIdentifier("362dfa", SC_OK);
//        RnipSteps.checkThatServiceIdentifierIsGeneratedBasedOnSenderIdentifier(response, "362dfa");
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25209")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Обновить данные квитанции со статусом \"QUITTANCE\"")
//    @Description("Проверить, что обновляются данные квитанции со статусом \"QUITTANCE\"")
//    void updateReceiptDataWithTheStatusQuittance() {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_PATCH_QUITTANCE_RESPONSE"));
//        Response response = RnipSteps.updateReceiptDataWithTheStatusQuittance(getDocumentValue("RNIP_PATCH_QUITTANCE_REQUEST_ID"), SC_OK);
//        RnipSteps.checkThatTheReceiptDataWithTheStatusQuittanceIsUpdated(expectedResponse, response);
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25117")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Очистить информацию об обновлении данных каталога по системе кода")
//    @Description("Проверить, что очищается информация об обновлении данных каталога")
//    void clearCatalogDataUpdateInformationController() {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_CATALOG_UPDATE_CLEAR_RESPONSE"));
//        Response response = RnipSteps.clearCatalogDataUpdateInformationController(getDocumentValue("RNIP_CATALOG_UPDATE_CLEAR_ID"), SC_OK);
//        RnipSteps.verifyThatTheDirectoryDataUpdateInformationIsCleared(expectedResponse, response);
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @Comment("На проде нельзя создавать новые квитанции. Здесь проверяется ещё тест 25210")
//    @AllureId("25213")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
//            @Tag("onlyStageAndPreprod")})
//    @DisplayName("Создать квитанцию по типу \"FORCED\"")
//    @Description("Проверить, что создаётся новая квитанция по типу \"FORCED\"")
//    void createAReceipt() {
//        ResponseQuittance quittance = RnipSteps.createAReceipt(SC_OK);
//        RnipSteps.checkThatANewReceiptIsBeingCreated(quittance, getDocumentValue("RNIP_QUITTANCE_CREATE_CHARGE_ID"),
//                getDocumentValue("RNIP_QUITTANCE_CREATE_QUITTANCE_TYPE"), "R_087f6fd9-db2b-4813-8ba5-62cb923b9b25");
//        String eventId = quittance.getId();
//        RnipSteps.generateARequestInTheRnipIsToExportAReceipt(eventId, SC_OK);
//
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @Comment("На проде нельзя создавать новые начисления")
//    @AllureId("25125")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform")})
//    @DisplayName("Создать начисление")
//    @Description("Проверить, что создаётся новое начисление")
//    void createAnAccrual() {
//        ResponseCharge paramerts = RnipSteps.createAnAccrual(SC_OK);
//        RnipSteps.checkThatANewChargeIsBeingCreated(paramerts, "54742502-41b9-44eb-9eb0-df8af59360a2",
//                "CREATED", "AAAA362DFA0000102051");
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @Comment("На проде нельзя создавать новые платежи")
//    @AllureId("25205")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
//            @Tag("onlyStageAndPreprod")})
//    @DisplayName("Создать платёж")
//    @Description("Проверить, что создаётся новый платёж")
//    void createPayment() {
//        PaymentResponse parametrs = RnipSteps.createPayment(SC_OK);
//        RnipSteps.checkThatANewPaymentIsBeingCreated(parametrs, getDocumentValue("RNIP_PAYMENT_CREATE_CHARGE_ID"),
//                getDocumentValue("RNIP_PAYMENT_CREATE_PAYMENT_ID"), "303E1D");
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @Comment("На проде нельзя формировать запросы в ИС РНИП")
//    @AllureId("25123")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
//            @Tag("onlyStageAndPreprod")})
//    @DisplayName("Формировать запрос в ИС РНИП для получение квитанции для заданного начисления")
//    @Description("Проверить, что формируется запрос в ИС РНИП для получение квитанции для заданного начисления c типом \"CHARGE\"")
//    void generateARequestInTheRnipIsToReceiveAReceiptForAGivenAccrual() {
//        RnipSteps.generateARequestInTheRnipIsToReceiveAReceiptForAGivenAccrual(getDocumentValue("RNIP_CHARGE_ID_ACKNOWLEDGMENT"), SC_OK);
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25207")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
//            @Tag("prod")})
//    @DisplayName("Получить информацию документов обо всех квитанциях в системе рнип")
//    @Description("Проверить, что получаем информацию документов обо всех квитанциях в системе рнип")
//    void getInformationAboutAllReceipts() {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_QUITTANCE_RESPONSE"));
//        Response response = RnipSteps.getInformationAboutAllReceipts(SC_OK);
//        checkJsonBlockEquality("Проверить, что получаем информацию документов обо всех квитанциях в системе рнип",
//                expectedResponse,
//                response,
//                "id",
//                getDocumentValue("RNIP_QUITTANCE_RESPONSE_ID"));
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25211")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
//            @Tag("prod")})
//    @DisplayName("Получить информацию документов обо всех квитанциях с заданным идентификатором начисления в системе рнип")
//    @Description("Проверить, что получаем информацию документов обо всех квитанциях с заданным идентификатором" +
//            " \"f62d8724-e4af-48a4-b1ab-87875a280b9b\" начисления в системе рнип")
//    void getInformationAboutAllReceiptsWithAGivenAccrualId() {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_QUITTANCE_RESPONSE"));
//        Response response = RnipSteps.getInformationAboutAllReceiptsWithAGivenAccrualId(getDocumentValue("RNIP_QUITTANCE_CHARGE_ID"), SC_OK);
//        checkJsonBlockEquality("Проверить, что получаем информацию документов обо всех квитанциях с" +
//                        " заданным идентификатором \"f62d8724-e4af-48a4-b1ab-87875a280b9b\" начисления в системе рнип",
//                expectedResponse,
//                response,
//                "id",
//                getDocumentValue("RNIP_QUITTANCE_RESPONSE_ID"));
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25215")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
//            @Tag("prod")})
//    @DisplayName("Получить информацию документов обо всех квитанциях с заданным идентификатором платежа в системе РНИП")
//    @Description("Проверить, что получаем информацию документов обо всех квитанциях с заданным идентификатором" +
//            " \"10445252254490403005202310949943\" платежа в системе РНИП")
//    void getInformationAboutAllReceiptsWithAGivenPaymentIdentifierInTheRnipSystem() {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_QUITTANCE_RESPONSE"));
//        Response response = RnipSteps.getInformationAboutAllReceiptsWithAGivenPaymentIdentifierInTheRnipSystem(getDocumentValue
//                ("RNIP_QUITTANCE_RNIP_PAYMENT_ID"), SC_OK);
//        checkJsonBlockEquality("Проверить, что получаем информацию документов обо всех квитанциях с" +
//                        " заданным идентификатором \"10445252254490403005202310949943\" платежа в системе РНИП",
//                expectedResponse,
//                response,
//                "id",
//                getDocumentValue("RNIP_QUITTANCE_RESPONSE_ID"));
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25214")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
//            @Tag("prod")})
//    @DisplayName("Получить информацию документов обо всех квитанциях с заданным идентификатором плательщика в системе рнип")
//    @Description("Проверить, что получаем информацию документов обо всех квитанциях с заданным идентификатором" +
//            " \"2007722739668772201001\" плательщика в системе рнип")
//    void getInformationAboutAllReceiptsWithAGivenPayerId() {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_QUITTANCE_PAYER_RESPONSE"));
//        Response response = RnipSteps.getInformationAboutAllReceiptsWithAGivenPayerId(getDocumentValue("RNIP_QUITTANCE_PAYER_ID"), SC_OK);
//        checkJsonBlockEquality("Проверить, что получаем информацию документов обо всех квитанциях с" +
//                        " заданным идентификатором \"2007722739668772201001\"  плательщика в системе рнип",
//                expectedResponse,
//                response,
//                "id",
//                getDocumentValue("RNIP_QUITTANCE_PAYER_IDENTIFIER"));
//    }
//
//    @Test
//    @OnPreprodAndStageOnly
//    @AllureId("25212")
//    @Owner("Gordienko")
//    @Layer("api")
//    @Tags({@Tag("positive"), @Tag("rnip"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"),
//            @Tag("prod")})
//    @DisplayName("Получить информацию документов обо всех квитанциях с заданным уникальным идентификатором начисления(УИН) в системе рнип")
//    @Description("Проверить, что получаем информацию документов обо всех квитанциях с заданным уникальным идентификатором" +
//            " \"0316240000000000000923521\" начисления(УИН) в системе рнип")
//    void getInformationAboutAllReceiptsWithASpecifiedUniqueAccrualIdentifierUin() {
//        String expectedResponse = readStringFromFile(getDocumentValue("RNIP_QUITTANCE_PAYER_RESPONSE"));
//        Response response = RnipSteps.getInformationAboutAllReceiptsWithASpecifiedUniqueAccrualIdentifierUin
//                (getDocumentValue("RNIP_QUITTANCE_CHARGE_UIN_BILL_ID"), SC_OK);
//        checkJsonBlockEquality("Проверить, что получаем информацию документов обо всех квитанциях с заданным" +
//                        " уникальным идентификатором \"0316240000000000000923521\" начисления(УИН) в системе рнип",
//                expectedResponse,
//                response,
//                "id",
//                getDocumentValue("RNIP_QUITTANCE_PAYER_IDENTIFIER"));
//    }
//}
//
//
//

