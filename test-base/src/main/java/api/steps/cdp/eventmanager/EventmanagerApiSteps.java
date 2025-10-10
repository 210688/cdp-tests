package api.steps.cdp.eventmanager;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import io.restassured.response.Response;
import models.cdp.eventmanager.CreateSubscription;
import models.cdp.eventmanager.EventmanagerCrud;
import models.cdp.eventmanager.SubscriptionDocument;
import models.cdp.filestore.FilestoreData;
import utils.FileUtils;

import java.io.File;
import java.util.List;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.EventmanagerEndpoint.*;
import static data.endpoints.ExelEndpoint.EXEL_CRUD_UPDATE;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static utils.JsonUtils.jsonStringToObject;
import static utils.SoftAssertUtils.softAssertions;

public class EventmanagerApiSteps {
    public static Response getXsdSchema(int httpStatusCode) {
        return step("Получить xsd-схему по типу документа", () -> {
            Response response = givenServiceUser()
                    .get(EVENTMANAGER_SCHEMA_DOCTYPE.getUrl() + "SUBSCRIPTION")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheXsdSchemaIsComingByDocumentType(String expectedResponse, Response response) {
        step("Проверить, что приходит xsd-схема по типу документа", () -> {
            XmlMapper xmlMapper = new XmlMapper();
            JsonNode expectedJson = xmlMapper.readTree(expectedResponse);
            JsonNode actualJson = xmlMapper.readTree(response.getBody().asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static EventmanagerCrud createADocumentOfAGivenType(int httpStatusCode) {
        return step("Создать документ заданного типа", () -> {
            String requestBody = FileUtils.readStringFromFile(getDocumentValue("EVENTMANAGER_BODY_JSON"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(EVENTMANAGER_CRUD_CREATE.getUrl() + "SUBSCRIPTION" + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(EventmanagerCrud.class);
        });
    }

    public static EventmanagerCrud deleteDocumentOfSpecifiedType(String eventId, int httpStatusCode) {
        return step("Удалить документ заданного типа", () -> {
            Response response = givenServiceUser()
                    .delete(EVENTMANAGER_CRUD_DELETE.getUrl() + eventId + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(EventmanagerCrud.class);
        });
    }

    public static void checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreated(EventmanagerCrud actualDocumentSend, String
            expectedSubscriptionTypeCodeSend) {
        step("Проверить, что создаётся id документа заданного типа" + expectedSubscriptionTypeCodeSend, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.subscription().subscriptionData().subscriptionTypeCode();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeCodeSend, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeCodeSend);
        });
    }

    public static void checkThatAsubscriberCodeOfTheSpecifiedTypeIsCreated(EventmanagerCrud actualDocumentSend, String
            expectedSubscriberCodeSend) {
        step("Проверить, что создаётся id документа заданного типа" + expectedSubscriberCodeSend, () -> {
            String actualSendSubscriberCodeValue = actualDocumentSend.subscription().subscriptionData().subscriberCode();
            assertThat(actualSendSubscriberCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriberCodeSend, actualSendSubscriberCodeValue)
                    .isEqualTo(expectedSubscriberCodeSend);
        });
    }

    public static void checkThatAsubscriberCodeOfTheFileIdIsCreated(EventmanagerCrud actualDocumentSend, String
            expectedFileIdSend) {
        step("Проверить, что создаётся id документа заданного типа" + expectedFileIdSend, () -> {
            String actualSendFileIdValue = actualDocumentSend.subscription().subscriptionData().fileId();
            assertThat(actualSendFileIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedFileIdSend, actualSendFileIdValue)
                    .isEqualTo(expectedFileIdSend);
        });
    }

    public static void checkThatTheDocumentIsCreatedForTheSpecifiedType(EventmanagerCrud actualDocumentSend, String
            expectedSubscriptionTypeCodeSend, String expectedSubscriberCodeSend, String expectedFileIdSend) {
        step("Проверить, что документ создаётся для заданного типа", () -> {
            checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreated(actualDocumentSend, expectedSubscriptionTypeCodeSend);
            checkThatAsubscriberCodeOfTheSpecifiedTypeIsCreated(actualDocumentSend, expectedSubscriberCodeSend);
            checkThatAsubscriberCodeOfTheFileIdIsCreated(actualDocumentSend, expectedFileIdSend);
        });
    }

    public static void checkThatTheDocumentIsDeleteForTheSpecifiedType(EventmanagerCrud actualDocumentSend, String
            expectedSubscriptionTypeCodeSend, String expectedSubscriberCodeSend, String expectedFileIdSend) {
        step("Проверить, что документ удаляется для заданного типа", () -> {
            checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreated(actualDocumentSend, expectedSubscriptionTypeCodeSend);
            checkThatAsubscriberCodeOfTheSpecifiedTypeIsCreated(actualDocumentSend, expectedSubscriberCodeSend);
            checkThatAsubscriberCodeOfTheFileIdIsCreated(actualDocumentSend, expectedFileIdSend);
        });
    }

    public static SubscriptionDocument checkThatTheSubscriptionHasBeenArchived(String subscriptionId, int httpStatusCode) {
        return step("Заархивировать подписку", () -> {
            Response response = givenServiceUser()
                    .body(subscriptionId)
                    .put(EVENTMANAGER_ARCHIVESUBSCRIPTIONS.getUrl() + subscriptionId)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(SubscriptionDocument.class);
        });
    }

    public static void checkSubscriptionDataModelJson(Response actualCatalogModel, String expectedCatalogModelJson) {
        step("Проверить, что тело ответа содержит ожидаемую модель subscription-document" + expectedCatalogModelJson, () -> {
            Response expectedAddressesModel = jsonStringToObject(expectedCatalogModelJson, Response.class);
            assertThat(actualCatalogModel)
                    .as("Ожидаемый - %s, фактический  - %s", expectedAddressesModel, actualCatalogModel)
                    .isEqualTo(expectedAddressesModel);
        });
    }

    public static void checkThatTheIdIsComingForTheSubscription(SubscriptionDocument actualSubscriptionSend, String
            expectedIdSend) {
        step("Проверить, что прихоит Id на подписку" + expectedIdSend, () -> {
            String actualSendIdValue = actualSubscriptionSend.getId();
            assertThat(actualSendIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedIdSend, actualSendIdValue)
                    .isEqualTo(expectedIdSend);
        });
    }

    public static void checkThatTheFolderIdIsComingForTheSubscription(SubscriptionDocument actualSubscriptionSend, String
            expectedFolderIdSend) {
        step("Проверить, что прихоит folderId на подписку" + expectedFolderIdSend, () -> {
            String actualSendFolderIdValue = actualSubscriptionSend.getFolderId();
            assertThat(actualSendFolderIdValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedFolderIdSend, actualSendFolderIdValue)
                    .isEqualTo(expectedFolderIdSend);
        });
    }

    public static void checkThatTheSubscriptionHasBeenArchived(SubscriptionDocument actualSubscriptionSend, String
            expectedIdSend, String expectedFolderIdSend) {
        step("Проверить, что подписка заархивировалась", () -> {
            checkThatTheIdIsComingForTheSubscription(actualSubscriptionSend, expectedIdSend);
            checkThatTheFolderIdIsComingForTheSubscription(actualSubscriptionSend, expectedFolderIdSend);
        });
    }

    public static Response updateADocumentOfAGivenType(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить документ заданного типа", () -> {
            String requestBody = FileUtils.readStringFromFile(getDocumentValue("EVENTMANAGER_СRUD_UPDATE_BODY"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(EXEL_CRUD_UPDATE.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=" + "true&skipUnchanged=false")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getTheNumberOfDocumentsWithTheGivenType(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов с заданным типом \"SUBSCRIPTION\"", () -> {
            Response response = givenServiceUser()
                    .get(EVENTMANAGER_CRUD_COUNT.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheNumberOfDocumentsOfAGivenType(String response) {
        step("Проверить что приходит количество документов с заданным типом \"SUBSCRIPTION\"", () -> {
            assertThat(response)
                    .as("В ответе должно приходить числовое значение, получен:")
                    .isNotBlank()
                    .matches("\\d+");
        });
    }


    public static Response getTheReceiveDocumentSpecifiedByIdentifier(String anyDocumentTypeCode, String documentId, int httpStatusCode) {
        return step("Проверить, что получаем документ \"SUBSCRIPTION\" заданного типа по идентификатору", () -> {
            Response response = givenServiceUser()
                    .get(DOCUMENT_SPECIFIED_BY_IDENTIFIER.getUrl() + anyDocumentTypeCode + "/" + documentId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDescriptionsOfAllDocumentTypes(int httpStatusCode) {
        return step("Получить описания всех типов документов", () -> {
            Response response = givenServiceUser()
                    .get(EVENTMANAGER_DOCUMENT_TYPES_ALL.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDescriptionsOfDocumentTypeSubscription(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить описания типа документа \"SUBSCRIPTION\"", () -> {
            Response response = givenServiceUser()
                    .get(EVENTMANAGER_DOCUMENT_TYPES_ANY_DOCUMENT_TYPE_CODE.getUrl() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static EventmanagerCrud createASubscriptionObjectFromAJsonObject(int httpStatusCode) {
        return step("Создать объект подписки по json-объекту", () -> {
            File requestMessage = new File(getDocumentValue("EVENTMANAGER_CREATE_SUBSCRIPTION_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(EVENTMANAGER_CREATE_SUBSCRIPTION.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(EventmanagerCrud.class);
        });
    }

    public static EventmanagerCrud createASubscriptionObject(CreateSubscription regAttributesSubscription, int httpStatusCode) {
        return step("Создать объект подписки", () -> {
            Response response = givenServiceUser()
                    .body(regAttributesSubscription)
                    .post(EVENTMANAGER_CREATE_SUBSCRIPTION.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(EventmanagerCrud.class);
        });
    }

    public static void checkThatSubscriptionTypeCodeComesToTheObjectCreation(EventmanagerCrud actualSubscriptionCreateSend, String
            expectedSubscriptionTypeCodeSend) {
        step("Проверить, что приходит subscriptionData на создание объекта" + expectedSubscriptionTypeCodeSend, () -> {
            String actualSendSubscriptionTypeCodeValue = actualSubscriptionCreateSend.subscription().subscriptionData().subscriptionTypeCode();
            softAssertions()
                    .assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionTypeCodeSend, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionTypeCodeSend);
        });
    }

    public static void checkThatSubscriberCodeComesToTheObjectCreation(EventmanagerCrud actualSubscriptionCreateSend, String
            expectedSubscriberCodeSend) {
        step("Проверить, что приходит subscriberCode на создание объекта" + expectedSubscriberCodeSend, () -> {
            String actualSendSubscriberCodeValue = actualSubscriptionCreateSend.subscription().subscriptionData().subscriberCode();
            softAssertions()
                    .assertThat(actualSendSubscriberCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriberCodeSend, actualSendSubscriberCodeValue)
                    .isEqualTo(expectedSubscriberCodeSend);
        });
    }

    public static void checkThatReasonComesToTheObjectCreation(EventmanagerCrud actualSubscriptionCreateSend, String
            expectedReasonSend) {
        step("Проверить, что приходит reason на создание объекта" + expectedReasonSend, () -> {
            String actualSendReasonValue = actualSubscriptionCreateSend.subscription().subscriptionData().reason();
            softAssertions()
                    .assertThat(actualSendReasonValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedReasonSend, actualSendReasonValue)
                    .isEqualTo(expectedReasonSend);
        });
    }

    public static void checkThatArchiveComesToTheObjectCreation(EventmanagerCrud actualSubscriptionCreateSend, String
            expectedArchiveSend) {
        step("Проверить, что приходит archive на создание объекта" + expectedArchiveSend, () -> {
            String actualSendArchiveValue = String.valueOf(actualSubscriptionCreateSend.subscription().subscriptionData().archive());
            softAssertions()
                    .assertThat(actualSendArchiveValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedArchiveSend, actualSendArchiveValue)
                    .isEqualTo(expectedArchiveSend);
        });
    }

    public static void checkThatTheSubscriptionObjectIsCreatedByTheJsonObject(EventmanagerCrud actualSubscriptionCreateSend, String
            expectedSubscriptionTypeCodeSend, String expectedSubscriberCodeSend, String expectedReasonSend, String expectedArchiveSend) {
        step("Проверить, что создаётся объект подписки \"Прием решений из агр\" по json-объекту", () -> {
            checkThatSubscriptionTypeCodeComesToTheObjectCreation(actualSubscriptionCreateSend, expectedSubscriptionTypeCodeSend);
            checkThatSubscriberCodeComesToTheObjectCreation(actualSubscriptionCreateSend, expectedSubscriberCodeSend);
            checkThatReasonComesToTheObjectCreation(actualSubscriptionCreateSend, expectedReasonSend);
            checkThatArchiveComesToTheObjectCreation(actualSubscriptionCreateSend, expectedArchiveSend);
        });
    }

    public static EventmanagerCrud archiveSubscription(String subscriptionId, int httpStatusCode) {
        return step("Заархивировать подписку", () -> {
            Response response = givenServiceUser()
                    .body("{}")
                    .put(EVENTMANAGER_ARCHIVE_SUBSCRIPTION.getUrl() + subscriptionId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(EventmanagerCrud.class);
        });
    }

    public static EventmanagerCrud deleteADocumentOfTheSpecifiedTypeSubscription(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа \"SUBSCRIPTION\"", () -> {
            Response response = givenServiceUser()
                    .delete(EVENTMANAGER_CRUD_DELETE_SUBSCRIPTION.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(EventmanagerCrud.class);
        });
    }

    public static void verifyThatTheDocumentBeingDeletedIsOfTheSpecifiedTypeSubscription(EventmanagerCrud actualSubscriptionCreateSend, String
            expectedSubscriptionTypeCodeSend, String expectedSubscriberCodeSend, String expectedReasonSend, String expectedArchiveSend) {
        step("Проверить, что удаляется документ заданного типа \"SUBSCRIPTION\"", () -> {
            checkThatSubscriptionTypeCodeComesToTheObjectCreation(actualSubscriptionCreateSend, expectedSubscriptionTypeCodeSend);
            checkThatSubscriberCodeComesToTheObjectCreation(actualSubscriptionCreateSend, expectedSubscriberCodeSend);
            checkThatReasonComesToTheObjectCreation(actualSubscriptionCreateSend, expectedReasonSend);
            checkThatArchiveComesToTheObjectCreation(actualSubscriptionCreateSend, expectedArchiveSend);
        });
    }

    public static FilestoreData deleteDocumentOfSpecifiedTypeAgainSubscription(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Удалить документ заданного типа повторно \"SUBSCRIPTION\"", () -> {
            Response response = givenServiceUser()
                    .delete(EVENTMANAGER_CRUD_DELETE_SUBSCRIPTION.getUrl() + anyDocumentTypeCode + "/" + id + "?flagReindex=true")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FilestoreData.class);
        });
    }

    public static void checkDeleteDocumentOfSpecifiedTypeById(String documentTypeCode, String id, int httpStatusCode) {
        Response response = step("Поиск документа заданного типа по идентификатору после удаления", () ->
                givenServiceUser()
                        .get(String.format("%s%s/%s", DOCUMENT_SPECIFIED_BY_IDENTIFIER.getUrl(), documentTypeCode, id))
                        .then()
                        .extract()
                        .response()
        );

        step("Проверить статус-код ответа", () ->
                checkStatusCode(response.statusCode(), httpStatusCode)
        );

        step("Проверить, что в userMessages есть сообщение 'Документ не найден.'", () -> {
            List<String> userMessages = response.jsonPath().getList("userMessages", String.class);
            assertThat(userMessages)
                    .as("Проверка наличия сообщения 'Документ не найден.'")
                    .isNotNull()
                    .contains("Документ не найден.");
        });
    }

    public static void checkThatTheDocumentOfTheSpecifiedTypeSubscriptionIsDeletedFromTheDatabase(FilestoreData actualUserMessage, String expectedUserMessage) {
        step("Проверить, что удаляется документ заданного типа \"SUBSCRIPTION\" из бд" + expectedUserMessage, () -> {
            String actualUserMessagesValue = actualUserMessage.getUserMessages().toString();
            assertThat(actualUserMessagesValue)
                    .as("Ожидаемый код каталога - %s, фактический - %s", expectedUserMessage, actualUserMessagesValue)
                    .isEqualTo(expectedUserMessage);
        });
    }
}
