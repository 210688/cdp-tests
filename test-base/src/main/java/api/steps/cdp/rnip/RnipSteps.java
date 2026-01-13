package api.steps.cdp.rnip;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import models.cdp.erknm.ErknmData;
import models.cdp.rnip.*;
import models.cdp.rnip.RnipDocument.RnipIteam;
import models.cdp.rnip.chargeCreate.ResponseCharge;
import models.cdp.rnip.rnipPayment.PaymentResponse;
import models.cdp.rnip.rnipquittance.ResponseQuittance;

import java.util.List;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.Endpoints.CREATING_AN_ACCRUAL;
import static data.endpoints.RnipEndpoint.*;
import static data.endpoints.SearchEndpoint.SEARCH_V1_SOLR_ADMIN_EXPORT_DICTIONARIES;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static utils.FileUtils.readStringFromFile;
import static utils.JsonUtils.jsonStringToListObjects;
import static utils.JsonUtils.jsonStringToObject;


public class RnipSteps {
    private static int lastNumber = 0;

    public static RnipCatalog getCatalogRnip(int httpStatusCode) {
        return step("Отправить id каталога в рнип", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_CATALOG_ENDPOINT.getUrl() + "2c49988d-8519-409c-b31a-0f14621c4069")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RnipCatalog.class);
        });
    }

    public static RnipModel creatingAnAccrual(int httpStatusCode) {
        return step("Создать начисление", () -> {
            Response response = givenServiceUser()
                    .body("src/test/resources/filesForTest/rnip")
                    .post(CREATING_AN_ACCRUAL.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RnipModel.class);
        });
    }

    public static RnipCharge createChargeRnip(int httpStatusCode) {
        return step("Создать начисление в рнип", () -> {
            String requestMessage = readStringFromFile("filesForTests/rnip/createCharges.json");
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post("rnip/charge/create")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RnipCharge.class);
        });
    }

    public void checkNameCatalogRnip(RnipCatalog actualRnipCatalogName, String expectedRnipCatalogName) {
        step("Проверить, что тело ответа содержит ожидаемое имя каталога " + expectedRnipCatalogName, () -> {
            String actualCatalogCodeValue = actualRnipCatalogName.catalog().name();
            assertThat(actualCatalogCodeValue)
                    .as("Ожидаемый код каталога - %s, фактический - %s", expectedRnipCatalogName, actualCatalogCodeValue)
                    .isEqualTo(expectedRnipCatalogName);
        });
    }

    public void checkDocumentStatusCharge(RnipCharge actualDocumentStatusCharge, String expectedDocumentStatusCharge) {
        step("Проверить, что тело ответа содержит ожидаемый статус начисления " + expectedDocumentStatusCharge, () -> {
            String actualCatalogCodeValue = actualDocumentStatusCharge.charge().documentStatus();
            assertThat(actualCatalogCodeValue)
                    .as("Ожидаемый статус создания начисления - %s, фактический - %s", expectedDocumentStatusCharge, actualCatalogCodeValue)
                    .isEqualTo(expectedDocumentStatusCharge);
        });
    }

    public static void checkMessageFromServer(RnipModel errorMessage, String expectedErrorMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage();
            assertThat(actualErrorMessage)
                    .contains(expectedErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessage, actualErrorMessage);
        });
    }

    public static RnipResponseItem[] getRequestQueueEntries(int httpStatusCode) {
        return step("Получить записи очереди запросов для заданного документа", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_REQUEST_POOL_DOCUMENT.getUrl() + "2c49988d-8519-409c-b31a-0f14621c4069")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RnipResponseItem[].class);
        });
    }

    public static void checkThatTheResponseBodyContainsTheExpectedDocumentDataModel(RnipIteam[] actualRnipDocument, String expectedRnipDocumentJson) {
        step("Проверить, что тело ответа содержит ожидаемую модель данных документа", () -> {
            List<RnipIteam> expectedDocumentJson = jsonStringToListObjects(expectedRnipDocumentJson, RnipIteam.class);
            assertThat(actualRnipDocument)
                    .as("Ожидаемая модель - %s, фактическая модель - %s", expectedRnipDocumentJson, actualRnipDocument)
                    .containsExactlyElementsOf(expectedDocumentJson);
        });
    }

    public static Response getRequestQueueRecords(int httpStatusCode) {
        return step("Получить записи очереди запросов для заданного документа", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_REQUEST_POOL_STAGE.getUrl() + "status" + "/NEW")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static RnipService getService(String id, int httpStatusCode) {
        return step("Получить услугу", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_SERVICE_ID.getUrl() + id)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RnipService.class);
        });
    }

    public static void checkDocumentsJson(RnipService actualRnipDocument, String expectedRnipDocumentJson) {
        step("Проверить, что тело ответа содержит ожидаемую модель данных документа" + expectedRnipDocumentJson, () -> {
            RnipService expectedDocumentJson = jsonStringToObject(expectedRnipDocumentJson, RnipService.class);
            assertThat(actualRnipDocument)
                    .as("Ожидаемая модель - %s, фактическая модель - %s", expectedRnipDocumentJson, actualRnipDocument)
                    .isEqualTo(expectedDocumentJson);
        });
    }

    public static void checkThatWeReceiveReceiptInformation(String expectedResponse, Response response) {
        step("Проверить, что получаем информацию о квитанции", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static void checkThatTheIdArrivesToReceiveTheService(RnipService actualServiceSend, String expectedIdSend) {
        step("Проверить, что прихоит id на получение услуги" + expectedIdSend, () -> {
            String actualSendIdValue = actualServiceSend.getId();
            assertThat(actualSendIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedIdSend, actualSendIdValue)
                    .isEqualTo(expectedIdSend);
        });
    }

    public static void checkThatTheCatalogIdIsReceivedToReceiveTheService(RnipService actualServiceSend, String
            expectedCatalogIdSend) {
        step("Проверить, что прихоит catalogId на получение услуги" + expectedCatalogIdSend, () -> {
            String actualSendCatalogIdValue = actualServiceSend.getService().getCatalogId();
            assertThat(actualSendCatalogIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedCatalogIdSend, actualSendCatalogIdValue)
                    .isEqualTo(expectedCatalogIdSend);
        });
    }

    public static void checkWhatDocumentStatusIsComingToReceiveTheService(RnipService actualServiceSend, String
            expectedDocumentStatusSend) {
        step("Проверить, что прихоит catalogId на получение услуги" + expectedDocumentStatusSend, () -> {
            String actualSendDocumentStatusValue = actualServiceSend.getService().getServiceCategory().getCode();
            assertThat(actualSendDocumentStatusValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedDocumentStatusSend, actualSendDocumentStatusValue)
                    .isEqualTo(expectedDocumentStatusSend);
        });
    }

    public static void checkThatTheDataForReceivingTheServiceIsReceived(RnipService actualServiceSend, String
            expectedIdSend, String expectedCatalogIdSend, String expectedDocumentStatusSend) {
        step("Проверить, что приходят данные на получение услуги", () -> {
            checkThatTheIdArrivesToReceiveTheService(actualServiceSend, expectedIdSend);
            checkThatTheCatalogIdIsReceivedToReceiveTheService(actualServiceSend, expectedCatalogIdSend);
            checkWhatDocumentStatusIsComingToReceiveTheService(actualServiceSend, expectedDocumentStatusSend);
        });
    }

    public static void checkThatTheSendingStageForTheGivenDocumentIsReceived(RnipResponseItem[] actualDocumentSend, String
            expectedDocumentSendingStageSend) {
        step("Проверить, что прихоит sendingStage для заданного документа" + expectedDocumentSendingStageSend, () -> {
            String actualSendDocumentSendingStageValue = actualDocumentSend[0].getSendingStage();
            assertThat(actualSendDocumentSendingStageValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedDocumentSendingStageSend, actualSendDocumentSendingStageValue)
                    .isEqualTo(expectedDocumentSendingStageSend);
        });
    }

    public static void checkThatTheDocTypeForTheGivenDocumentIsReceived(RnipResponseItem[] actualDocumentSend, String
            expectedDocumentDocTypeSend) {
        step("Проверить, что прихоит docType для заданного документа" + expectedDocumentDocTypeSend, () -> {
            String actualSendDocumentDocTypeValue = actualDocumentSend[0].getDocType();
            assertThat(actualSendDocumentDocTypeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedDocumentDocTypeSend, actualSendDocumentDocTypeValue)
                    .isEqualTo(expectedDocumentDocTypeSend);
        });
    }

    public static void checkThatTheDocIdForTheGivenDocumentIsReceived(RnipResponseItem[] actualDocumentSend, String
            expectedDocumentDocIdSend) {
        step("Проверить, что прихоит docId для заданного документа" + expectedDocumentDocIdSend, () -> {
            String actualSendDocumentDocIdValue = actualDocumentSend[0].getDocId();
            assertThat(actualSendDocumentDocIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedDocumentDocIdSend, actualSendDocumentDocIdValue)
                    .isEqualTo(expectedDocumentDocIdSend);
        });
    }

    public static void checkThatTheActionTypeForTheGivenDocumentIsReceived(RnipResponseItem[] actualDocumentSend, String
            expectedDocumentActionTypeSend) {
        step("Проверить, что прихоит docId для заданного документа" + expectedDocumentActionTypeSend, () -> {
            String actualSendDocumentActionTypeValue = actualDocumentSend[0].getActionType();
            assertThat(actualSendDocumentActionTypeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedDocumentActionTypeSend, actualSendDocumentActionTypeValue)
                    .isEqualTo(expectedDocumentActionTypeSend);
        });
    }

    public static void checkThatDataIsReceivedForTheSpecifiedDocument(RnipResponseItem[] actualDocumentSend, String
            expectedDocumentDocTypeSend, String expectedDocumentDocIdSend, String expectedDocumentActionTypeSend) {
        step("Проверить, что приходят данные для заданного документа", () -> {
            checkThatTheDocTypeForTheGivenDocumentIsReceived(actualDocumentSend, expectedDocumentDocTypeSend);
            checkThatTheDocIdForTheGivenDocumentIsReceived(actualDocumentSend, expectedDocumentDocIdSend);
            checkThatTheActionTypeForTheGivenDocumentIsReceived(actualDocumentSend, expectedDocumentActionTypeSend);
        });
    }

    public static RnipService clearCatalogData(String id, int httpStatusCode) {
        return step("Очистить информацию об обновлении данных каталога", () -> {
            Response response = givenServiceUser()
                    .post(RNIP_SERVICE_UPDATE.getUrl() + id + "/update" + "/clear")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RnipService.class);
        });
    }

    public static void checkThatTheIdComesToUpdateTheData(RnipService actualServiceClearSend, String
            expectedIdSend) {
        step("Проверить, что прихоит id на обновление данных" + expectedIdSend, () -> {
            String actualSendIdValue = actualServiceClearSend.getId();
            assertThat(actualSendIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedIdSend, actualSendIdValue)
                    .isEqualTo(expectedIdSend);
        });
    }

    public static void checkThatTheDocumentIdComesToUpdateTheData(RnipService actualServiceClearSend, String
            expectedDocumentIdSend) {
        step("Проверить, что прихоит documentId на обновление данных" + expectedDocumentIdSend, () -> {
            String actualSendDocumentIdValue = actualServiceClearSend.getService().getDocumentId();
            assertThat(actualSendDocumentIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedDocumentIdSend, actualSendDocumentIdValue)
                    .isEqualTo(expectedDocumentIdSend);
        });
    }

    public static void checkThatTheCatalogIdComesToUpdateTheData(RnipService actualServiceClearSend, String
            expectedCatalogIdSend) {
        step("Проверить, что прихоит documentId на обновление данных" + expectedCatalogIdSend, () -> {
            String actualSendCatalogIdValue = actualServiceClearSend.getService().getCatalogId();
            assertThat(actualSendCatalogIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedCatalogIdSend, actualSendCatalogIdValue)
                    .isEqualTo(expectedCatalogIdSend);
        });
    }

    public static void checkThatTheCodeComesToUpdateTheData(RnipService actualServiceClearSend, String
            expectedCodeSend) {
        step("Проверить, что прихоит documentId на обновление данных" + expectedCodeSend, () -> {
            String actualSendCodeValue = actualServiceClearSend.getService().getServiceCategory().getCode();
            assertThat(actualSendCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedCodeSend, actualSendCodeValue)
                    .isEqualTo(expectedCodeSend);
        });
    }

    public static void checkThatDataIsComingToUpdateTheData(RnipService actualServiceClearSend, String
            expectedIdSend, String expectedDocumentIdSend, String expectedCatalogIdSend,
                                                            String expectedCodeSend) {
        step("Проверить, что приходят данные на обновление данных", () -> {
            checkThatTheIdComesToUpdateTheData(actualServiceClearSend, expectedIdSend);
            checkThatTheDocumentIdComesToUpdateTheData(actualServiceClearSend, expectedDocumentIdSend);
            checkThatTheCatalogIdComesToUpdateTheData(actualServiceClearSend, expectedCatalogIdSend);
            checkThatTheCodeComesToUpdateTheData(actualServiceClearSend, expectedCodeSend);
        });
    }

    public static Response updateMessageInformationInTheRequestQueue(int httpStatusCode) {
        return step("Обновить информацию о сообщении в очереди запросов", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("RNIP_REQUEST_POOL_UPDATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(RNIP_REQUEST_POOL_UPDATE.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void resendMessageInRequestQueue(String poolId, int httpStatusCode) {
        step("Переотправить сообщение в очереди запросов", () -> {
            Response response = givenServiceUser()
                    .post(RNIP_REQUEST_POOL_RESEND.getUrl() + poolId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static Response getAllAccruals(int httpStatusCode) {
        return (step("Получить все начисления", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_CHARGE_CONTROLLER.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        }));
    }

    public static Response getInformationAboutAllPayments(int httpStatusCode) {
        return step("Получить информацию обо всех платежах", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_PAYMENT_CONTROLLER.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getInformationAboutAllPaymentsWithASpecifiedUniqueAccrualIdentifier
            (String uin, int httpStatusCode) {
        return step("Получить информацию обо всех платежах с заданным уникальным идентификатором начисления(УИН)", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_PAYMENT_CHARGE_UIN.getUrl() + uin)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getInformationAboutAllTypesOfDiscountingWithTheirDescription(int httpStatusCode) {
        return step("Получить информацию обо всех типах дисконтирования с их описанием", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_DISCOUNT_TYPE.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getInformationAboutAllTypesOfAcknowledgementWithTheirDescription(int httpStatusCode) {
        return step("Получить информацию обо всех типах квитирования с их описанием", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_QUITTANCE_TYPE.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getReceiptInformation(String id, int httpStatusCode) {
        return step("Получить информацию о квитанции", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_QUITTANCE_ID.getUrl() + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getSenderCatalog(String senderId, int httpStatusCode) {
        return step("Получить каталог отправителя", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_CATALOG_SENDER.getUrl() + senderId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeReceiveTheSendersDirectory(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что получаем каталог отправителя", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static void checkThatWeAreReceivingUpdatedInformationInTheRequestQueue(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что получаем обновленную информацию в очереди запросов", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static void checkThatAllPaymentsAreReceived(String expectedResponse, Response response) {
        step("Проверить, что приходят все начисления", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static void checkThatInformationAboutAllPaymentsIsReceived(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что приходит информация обо всех платежах", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static void checkThatWeReceiveInformationAboutAllPaymentsWithASpecifiedUniqueAccrualIdentifier(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что получаем информацию обо всех платежах с заданным уникальным идентификатором начисления(УИН)", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static void checkThatWeReceiveInformationAboutAllTypesOfDiscountingWithTheirDescription
            (String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что получаем информацию обо всех типах дисконтирования с их описанием", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static void checkThatWeReceiveInformationAboutAllTypesOfAcknowledgementWithTheirDescription
            (String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что получаем информацию обо всех типах квитирования с их описанием", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response getASetOfProfilesSupportedByTheEcpRnip(int httpStatusCode) {
        return step("Получить набор профилей поддерживаемых ЕЦП РНИП", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_PROFILES.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeReceiveASetOfProfilesSupportedByTheEcpRnip(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что получаем набор профилей поддерживаемых ЕЦП РНИП", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response getAccrualsById(String id, int httpStatusCode) {
        return step("Получить начисления по id", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_CHARGE_ID.getUrl() + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeReceiveAccrualsById(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что получаем начисления по id", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response generateAnAccrualIdentifierBasedOnTheSenderIdentifierAndAccrualNumber(int httpStatusCode) {
        return step("Формировать идентификатор начисления по идентификатору отправителя и номеру начисления", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_IDENTIFIER_SENDER.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheAccrualIdentifierIsGeneratedByTheSenderIdentifierAndTheAccrualNumber(String expectedResponse, Response response) {
        step("Проверить, что формируется идентификатор начисления по идентификатору отправителя и номеру начисления", () -> {
            String actualResponse = response.asString();
            assertEquals(expectedResponse, actualResponse, "Ответ не совпадает с ожидаемым.");
        });
    }

    public static Response getInformationAboutPaymentsOnAccrual(String id, int httpStatusCode) {
        return step("Получить информацию о платежах по начислению", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_CHARGE_ID_PAYMENTS.getUrl() + id + "/payments")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeReceiveInformationAboutPaymentsOnAccrual(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что получаем информацию о платежах по начислению", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response getPaymentInformation(String id, int httpStatusCode) {
        return step("Получить информацию о платеже", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_PAYMENT_ID.getUrl() + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeReceivePaymentInformation(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что получаем информацию о платеже", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response getCatalogId(String id, int httpStatusCode) {
        return step("Получить каталог с наименованием \"Каталог государственных услуг Комитета по архитектуре и градостроительству города Москвы\"", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_CATALOG_ID.getUrl() + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeGetTheDirectoryById(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что получаем каталог по наименованию \"Каталог государственных услуг Комитета по архитектуре и градостроительству города Москвы\"", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response updateAccrualDatagetCatalogId(String id, int httpStatusCode) {
        return step("Обновить данные начисления со статусом \"SEND_NEW\"", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("RNIP_UPDATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(RNIP_UPDATE_CHARGE_ID.getUrl() + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeAreReceivingUpdatedAccrualData(String expectedResponse, Response response) {
        step("Проверить, что получаем обновленые данные начисления со статусом \"SEND_NEW\"", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response generateAccrualIdentifierBasedOnSenderIdentifier(String sender_id, int httpStatusCode) {
        return step("Формировать идентификатор начисления по идентификатору отправителя", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_INDENTIFIER_SENDER.getUrl() + "sender/" + sender_id + "/bill")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatWeReceiveTheFormationOfTheAccrualIdentifierByTheSenderIdentifier(Response response, int expectedLength) {
        step("Проверить, что получаем формирование идентификатора начисления по идентификатору отправителя", () -> {
            String actualResponse = response.asString().trim();
            assertThat(actualResponse.length())
                    .as("Ответ должен содержать %d чисел, но фактически содержит %d", expectedLength, actualResponse.length())
                    .isEqualTo(expectedLength);
            assertThat(actualResponse)
                    .as("Ответ должен содержать только цифры, но фактически содержит '%s'", actualResponse)
                    .matches("\\d+");
        });
    }

    public static Response generateServiceIdentifierBasedOnSenderIdentifier(String sender_id, int httpStatusCode) {
        return step("Формировать идентификатор услуги по идентификатору отправителя", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_INDENTIFIER_SENDER_SERVICE.getUrl() + sender_id + "/service")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatServiceIdentifierIsGeneratedBasedOnSenderIdentifier(Response response, String senderId) {
        step("Проверить, что формируется идентификатор услуги по идентификатору отправителя", () -> {
            String actualResponse = response.asString().trim();
            String numberPart = actualResponse.replaceAll("[^0-9]", "");
            long currentNumber = Long.parseLong(numberPart);
            assertThat(currentNumber)
                    .as("Текущее число должно быть больше или равно последнему числу: %d", lastNumber)
                    .isGreaterThanOrEqualTo(lastNumber);
            lastNumber = (int) currentNumber;
            String expectedPattern = "^[А-Я]{4}" + senderId + "0{0,9}[0-9]+$";
            assertThat(actualResponse)
                    .as("Ответ не соответствует ожидаемому формату: '%s'", expectedPattern)
                    .matches(expectedPattern);
        });
    }

    public static Response updateReceiptDataWithTheStatusQuittance(String id, int httpStatusCode) {
        return step("Обновить данные квитанции со статусом \"QUITTANCE\"", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("RNIP_PATCH_QUITTANCE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(RNIP_PATCH_QUITTANCE_ID.getUrl() + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheReceiptDataWithTheStatusQuittanceIsUpdated(String expectedResponse, Response response) {
        step("Проверить, что обновляются данные квитанции со статусом \"QUITTANCE\"", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response clearCatalogDataUpdateInformationController(String id, int httpStatusCode) {
        return step("Очистить информацию об обновлении данных каталога по системе кода", () -> {
            Response response = givenServiceUser()
                    .post(RNIP_CATALOG_UPDATE_CLEAR.getUrl() + id + "/update" + "/clear")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatTheDirectoryDataUpdateInformationIsCleared(String expectedResponse, Response response) {
        step("Проверить, что очищается информация об обновлении данных каталога", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static ResponseQuittance createAReceipt(int httpStatusCode) {
        return step("Создать квитанцию по типу \"FORCED\"", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("RNIP_QUITTANCE_CREATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(RNIP_QUITTANCE_CREATE.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ResponseQuittance.class);
        });
    }

    public static void checkThatChargeIdIsComingToCreateData(ResponseQuittance actualQuittanceCreateSend, String
            expectedChargeIdSend) {
        step("Проверить, что прихоит chargeId на создание данных" + expectedChargeIdSend, () -> {
            String actualSendChargeIdValue = actualQuittanceCreateSend.getQuittance().getChargeId();
            assertThat(actualSendChargeIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedChargeIdSend, actualSendChargeIdValue)
                    .isEqualTo(expectedChargeIdSend);
        });
    }

    public static void checkThatQuittanceTypeIsComingToCreateData(ResponseQuittance actualQuittanceCreateSend, String
            expectedQuittanceTypeSend) {
        step("Проверить, что прихоит quittanceType на создание данных" + expectedQuittanceTypeSend, () -> {
            String actualSendQuittanceTypeValue = actualQuittanceCreateSend.getQuittance().getQuittanceType();
            assertThat(actualSendQuittanceTypeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedQuittanceTypeSend, actualSendQuittanceTypeValue)
                    .isEqualTo(expectedQuittanceTypeSend);
        });
    }

    public static void checkThatrReconcileIdIsComingToCreateData(ResponseQuittance actualQuittanceCreateSend, String
            expectedReconcileIdSend) {
        step("Проверить, что прихоит reconcileId на создание данных" + expectedReconcileIdSend, () -> {
            String actualSendReconcileIdValue = actualQuittanceCreateSend.getQuittance().getReconcileId();
            assertThat(actualSendReconcileIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedReconcileIdSend, actualSendReconcileIdValue)
                    .isEqualTo(expectedReconcileIdSend);
        });
    }

    public static void checkThatANewReceiptIsBeingCreated(ResponseQuittance actualQuittanceCreateSend, String
            expectedChargeIdSend, String expectedQuittanceTypeSend, String expectedReconcileIdSend) {
        step("Проверить, что создаётся новая квитанция по типу \"FORCED\"", () -> {
            checkThatChargeIdIsComingToCreateData(actualQuittanceCreateSend, expectedChargeIdSend);
            checkThatQuittanceTypeIsComingToCreateData(actualQuittanceCreateSend, expectedQuittanceTypeSend);
            checkThatrReconcileIdIsComingToCreateData(actualQuittanceCreateSend, expectedReconcileIdSend);
        });
    }

    public static ResponseCharge createAnAccrual(int httpStatusCode) {
        return step("Создать начисление", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("RNIP_CHARGE_CREATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(RNIP_CHARGE_CREATE.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ResponseCharge.class);
        });
    }

    public static void checkThatrServiceIdIsComingToCreateData(ResponseCharge actualChargeCreateSend, String
            expectedServiceIdSend) {
        step("Проверить, что прихоит serviceId на создание данных" + expectedServiceIdSend, () -> {
            String actualSendServiceIdValue = actualChargeCreateSend.getCharge().getServiceId();
            assertThat(actualSendServiceIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedServiceIdSend, actualSendServiceIdValue)
                    .isEqualTo(expectedServiceIdSend);
        });
    }

    public static void checkThatrDocumentStatusIsComingToCreateData(ResponseCharge actualChargeCreateSend, String
            expectedDocumentStatusSend) {
        step("Проверить, что прихоит documentStatus на создание данных" + expectedDocumentStatusSend, () -> {
            String actualSendDocumentStatusValue = actualChargeCreateSend.getCharge().getDocumentStatus();
            assertThat(actualSendDocumentStatusValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedDocumentStatusSend, actualSendDocumentStatusValue)
                    .isEqualTo(expectedDocumentStatusSend);
        });
    }

    public static void checkThatrServiceCodeIsComingToCreateData(ResponseCharge actualChargeCreateSend, String
            expectedServiceCodeSend) {
        step("Проверить, что прихоит documentStatus на создание данных" + expectedServiceCodeSend, () -> {
            String actualSendServiceCodeValue = actualChargeCreateSend.getCharge().getServiceCode();
            assertThat(actualSendServiceCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedServiceCodeSend, actualSendServiceCodeValue)
                    .isEqualTo(expectedServiceCodeSend);
        });
    }

    public static void checkThatANewChargeIsBeingCreated(ResponseCharge actualChargeCreateSend, String
            expectedServiceIdSend, String expectedDocumentStatusSend, String expectedServiceCodeSend) {
        step("Проверить, что создаётся новое начисление", () -> {
            checkThatrServiceIdIsComingToCreateData(actualChargeCreateSend, expectedServiceIdSend);
            checkThatrDocumentStatusIsComingToCreateData(actualChargeCreateSend, expectedDocumentStatusSend);
            checkThatrServiceCodeIsComingToCreateData(actualChargeCreateSend, expectedServiceCodeSend);
        });
    }

    public static PaymentResponse createPayment(int httpStatusCode) {
        return step("Создать платеж", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("RNIP_PAYMENT_CREATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(RNIP_PAYMENT_CREATE.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(PaymentResponse.class);
        });
    }

    public static void checkThatChargeIdIsComingToCreateData(PaymentResponse actualPaymentCreateSend, String
            expectedChargeIdSend) {
        step("Проверить, что прихоит chargeId на создание данных" + expectedChargeIdSend, () -> {
            String actualSendChargeIdValue = actualPaymentCreateSend.getPayment().getChargeId();
            assertThat(actualSendChargeIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedChargeIdSend, actualSendChargeIdValue)
                    .isEqualTo(expectedChargeIdSend);
        });
    }

    public static void checkThatPaymentIdIsComingToCreateData(PaymentResponse actualPaymentCreateSend, String
            expectedPaymentIdSend) {
        step("Проверить, что прихоит paymentId на создание данных" + expectedPaymentIdSend, () -> {
            String actualSendPaymentIdValue = actualPaymentCreateSend.getPayment().getPaymentId();
            assertThat(actualSendPaymentIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedPaymentIdSend, actualSendPaymentIdValue)
                    .isEqualTo(expectedPaymentIdSend);
        });
    }

    public static void checkThatUfkIsComingToCreateData(PaymentResponse actualPaymentCreateSend, String
            expectedUfkSend) {
        step("Проверить, что прихоит UFK на создание данных" + expectedUfkSend, () -> {
            String actualSendUfkValue = actualPaymentCreateSend.getPayment().getPaymentOrg().getUFK();
            assertThat(actualSendUfkValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedUfkSend, actualSendUfkValue)
                    .isEqualTo(expectedUfkSend);
        });
    }

    public static void checkThatANewPaymentIsBeingCreated(PaymentResponse actualPaymentCreateSend, String
            expectedChargeIdSend, String expectedPaymentIdSend, String expectedUfkSend) {
        step("Проверить, что создаётся новый платёж", () -> {
            checkThatChargeIdIsComingToCreateData(actualPaymentCreateSend, expectedChargeIdSend);
            checkThatPaymentIdIsComingToCreateData(actualPaymentCreateSend, expectedPaymentIdSend);
            checkThatUfkIsComingToCreateData(actualPaymentCreateSend, expectedUfkSend);
        });
    }

    public static Response generateARequestInTheRnipIsToReceiveAReceiptForAGivenAccrual(String id, int httpStatusCode) {
        return step("Формировать запрос в ИС РНИП для получение квитанции для заданного начисления", () -> {
            Response response = givenServiceUser()
                    .post(RNIP_CHARGE_ID_ACKNOWLEDGMENT.getUrl() + id + "/acknowledgment")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response generateARequestInTheRnipIsToExportAReceipt(String id, int httpStatusCode) {
        return step("Формировать запрос в ИС РНИП на экспорт квитанции", () -> {
            Response response = givenServiceUser()
                    .post(RNIP_QUITTANCE_ID_EXPORT.getUrl() + id + "/export")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getInformationAboutAllReceipts(int httpStatusCode) {
        return step("Получить информацию документов обо всех квитанциях в системе рнип", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_QUITTANCE.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getInformationAboutAllReceiptsWithAGivenAccrualId(String chargeId, int httpStatusCode) {
        return step("Получить информацию документов обо всех квитанциях с заданным идентификатором начисления в системе рнип", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_QUITTANCE_CHARGE.getUrl() + chargeId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getInformationAboutAllReceiptsWithAGivenPaymentIdentifierInTheRnipSystem(String paymentId, int httpStatusCode) {
        return step("Получить информацию документов обо всех квитанциях с заданным идентификатором платежа в системе РНИП", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_QUITTANCE_RNIP_PAYMENT.getUrl() + paymentId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getInformationAboutAllReceiptsWithAGivenPayerId(String payerIdentifier, int httpStatusCode) {
        return step("Получить информацию документов обо всех квитанциях с заданным идентификатором плательщика в системе рнип", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_QUITTANCE_PAYER.getUrl() + payerIdentifier)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getInformationAboutAllReceiptsWithASpecifiedUniqueAccrualIdentifierUin(String uin, int httpStatusCode) {
        return step("Получить информацию документов обо всех квитанциях с заданным уникальным идентификатором начисления(УИН) в системе рнип", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_QUITTANCE_CHARGE_UIN.getUrl() + uin)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static RnipService updateServiceData(String id, int httpStatusCode) {
        return step("Обновить данные услуги", () -> {
            String url = String.format("%s/%s", RNIP_SERVICE.getUrl(), id);
            String requestMessage = readStringFromFile(getDocumentValue("RNIP_SERVICE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RnipService.class);
        });
    }

    public static RnipService createService(int httpStatusCode) {
        return step("Создать услугу", () -> {
            String url = String.format("%s/", RNIP_SERVICE_CREATE.getUrl());
            String requestMessage = readStringFromFile(getDocumentValue("RNIP_SERVICE_CREATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RnipService.class);
        });
    }

    public static void checkThatTheCatalogIdIsReceivedWhenCreatingService(RnipService actualServiceSend, String expectedCatalogIdSend) {
        step("Проверить, что приходит catalogId на создания услуги" + expectedCatalogIdSend, () -> {
            String actualSendIdValue = actualServiceSend.getService().getCatalogId();
            assertThat(actualSendIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedCatalogIdSend, actualSendIdValue)
                    .isEqualTo(expectedCatalogIdSend);
        });
    }

    public static void checkThatTheDocumentStatusIsReceivedWhenCreatingService(RnipService actualServiceSend, String expectedDocumentStatusSend) {
        step("Проверить, что приходит documentStatus на создания услуги" + expectedDocumentStatusSend, () -> {
            String actualSendIdValue = actualServiceSend.getService().getDocumentStatus();
            assertThat(actualSendIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedDocumentStatusSend, actualSendIdValue)
                    .isEqualTo(expectedDocumentStatusSend);
        });
    }

    public static void checkThatTheCodeIsReceivedWhenCreatingService(RnipService actualServiceSend, String expectedCodeSend) {
        step("Проверить, что приходит code на создания услуги" + expectedCodeSend, () -> {
            String actualSendIdValue = actualServiceSend.getService().getServiceCategory().getCode();
            assertThat(actualSendIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedCodeSend, actualSendIdValue)
                    .isEqualTo(expectedCodeSend);
        });
    }

    public static void checkThatDataIsBeingReceivedToCreateTheService(RnipService actualServiceSend, String
            expectedCatalogIdSend, String expectedDocumentStatusSend, String expectedCodeSend) {
        step("Проверить, что приходят данные на создания услуги", () -> {
            checkThatTheCatalogIdIsReceivedWhenCreatingService(actualServiceSend, expectedCatalogIdSend);
            checkThatTheDocumentStatusIsReceivedWhenCreatingService(actualServiceSend, expectedDocumentStatusSend);
            checkThatTheCodeIsReceivedWhenCreatingService(actualServiceSend, expectedCodeSend);
        });
    }

    public static RnipService deleteDocumentOfTheSpecifiedTypeService(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"SERVICE\"", () -> {
            String url = String.format("%s/%s/%s?flagReindex=true", RNIP_CRUD_DELETE.getUrl(), id, anyDocumentTypeCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(RnipService.class);
        });
    }

    public static void checkThatDataIsBeingReceivedToDeleteTheService(RnipService actualServiceSend, String
            expectedCatalogIdSend, String expectedDocumentStatusSend, String expectedCodeSend) {
        step("Проверить, что приходят данные на удаление услуги", () -> {
            checkThatTheCatalogIdIsReceivedWhenCreatingService(actualServiceSend, expectedCatalogIdSend);
            checkThatTheDocumentStatusIsReceivedWhenCreatingService(actualServiceSend, expectedDocumentStatusSend);
            checkThatTheCodeIsReceivedWhenCreatingService(actualServiceSend, expectedCodeSend);
        });
    }

    public static void verifyThatTheDocumentWasActuallyDeletedForTheGivenTypeService(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что документ действительно удалился для заданного типа \"SERVICE\"" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static ErknmData getServiceForService(String id, int httpStatusCode) {
        return step("Получить услугу для SERVICE", () -> {
            Response response = givenServiceUser()
                    .get(RNIP_SERVICE_ID.getUrl() + id)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }
}