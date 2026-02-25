package ru.mos.smart.cdp.api;

import api.steps.cdp.dssign.DssSignApiSteps;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageAndLcsOnly;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.dssign.DssSignProfile;
import models.cdp.dssign.DssignData;
import models.cdp.dssign.UserAttributesResponse;
import models.cdp.dssign.UserRegisterData;
import models.cdp.erknm.ErknmData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static api.steps.cdp.dssign.DssSignApiSteps.*;
import static data.enums.ResponseFromServer.DOCUMENT_INFO;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.*;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.ErrorMessage.*;
import static utils.ErrorMessageApi.DELETE_DOCUMENT_PROVIDER;
import static utils.FileUtils.readStringFromFile;
import static utils.RandomUtils.getRandomLatinsCharacters;


@Epic("OASI")
@Feature("CDP")
@Story("DSSSIGN")
public class DssSignTests {

    @Test
    @AllureId("21315")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp")})
    @DisplayName("Получить данные пользователя из профиля для подписи")
    @Description("Проверить, что при получении данных профиля пользователя в ответе приходит тело ответа 'username': 'serviceuser_autotest' ")
    void getUserDataFromSignProfile() {
        DssSignProfile profile = getSignUser(SC_OK);
        checkUsernameInDssSignProfile(profile, "serviceuser_autotest");
        boolean expectedFlag = Boolean.parseBoolean(getDocumentValue("SIGN_PROFILE"));
        checkDssEnabledInDssSignProfile(profile, expectedFlag);
    }

    @Test
    @AllureId("20381")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("dsssign"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить операцию подписания")
    @Description("Проверить, что запрос отрабатывает с 200 кодом и приходит ответ от сервера json")
    void sendRequestApiV1AdminSignTransactionId() {
        DssignData userMessage = getSigningOperation("1", SC_OK);
        bodyCheck(userMessage, String.valueOf(DOCUMENT_INFO)); //TODO переделать на модель
    }

    @Test
    @AllureId("21899")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("dsssign"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Профиль для подписи с методом POST")
    @Description("Проверить, что метод POST не поддерживается")
    void signatureProfileWithPostMethod() {
        DssignData errorMessage = getUserProfileForSignatureWithPostMethod(SC_INTERNAL_SERVER_ERROR);
        requestMethodPostNotSupported(errorMessage, POST_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("21900")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("dsssign"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Запросить операцию подписания с невалидным ID")
    @Description("Проверить, что в ответе приходит сообщение об ошибке \"operation not found\" при id=0")
    void sendRequestApiV1AdminSignTransactionIdWithNonExistentId() {
        DssignData errorMessage = getSigningOperation("0", SC_NOT_FOUND);
        checkMessageFromServer(errorMessage, OPERATION_NOT_FOUND_ERROR.content);
        checkUserMessageError(errorMessage, DSSIGN_ERROR_USER_MESSAGE.content);
    }

    @Test
    @AllureId("25029")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("dsssign"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Изменить данные провайдера myDSS")
    @Description("Проверить, что изменены данные провайдера myDSS")
    void changeMyDSSProviderDetails() throws IOException {
        DssSignApiSteps.changeMyDSSProviderDetails(getDocumentValue("DSSSIGN_API_V1_USER_ID"), SC_OK);
        String expectedResponse = readStringFromFile(getDocumentValue("DSSSIGN_API_V1_USER_RESPONSE"));
        Response response = DssSignApiSteps.getUserById(getDocumentValue("DSSSIGN_API_V1_USER_ID"), SC_OK);
        checkJsonEquality("Проверить, что изменены данные провайдера myDSS", expectedResponse, response);
    }

    @Test
    @AllureId("25024")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("dsssign"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Изменить провайдер")
    @Description("Проверить, что изменяется провайдер")
    void changeProvider() throws IOException {
        DssSignApiSteps.changeProvider(getDocumentValue("DSSSIGN_API_V1_ADMIN_ID"), SC_OK);
        String expectedResponse = readStringFromFile(getDocumentValue("DSSSIGN_API_V1_ADMIN_RESPONSE"));
        Response response = DssSignApiSteps.getProviderById(getDocumentValue("DSSSIGN_API_V1_ADMIN_ID"), SC_OK);
        checkJsonEquality("Проверить, что изменяется провайдер", expectedResponse, response);
    }

    @Test
    @AllureId("25035")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("dsssign"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Мой профиль для подписи")
    @Description("Проверить, что приходит мой профиль для подписи")
    void mySignatureProfile() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("DSSSIGN_API_V1_PROFILE_RESPONSE"));
        Response response = DssSignApiSteps.mySignatureProfile(SC_OK);
        checkJsonEquality("Проверить, что приходит мой профиль для подписи", expectedResponse, response);
    }

    @Test
    @AllureId("25025")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("dsssign"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Создать нового пользователя")
    @Description("Проверить, что создаётся новый пользователь")
    void createNewUser() {
        String usernameDss = getRandomLatinsCharacters(4);
        String username = getRandomLatinsCharacters(4);
        UserRegisterData userRegisterData = new UserRegisterData()
                .setDssProviderId(4)
                .setDssUsername(usernameDss)
                .setUsername(username);
        DssSignApiSteps.createNewUser(userRegisterData, SC_OK);
        UserAttributesResponse userAttributesResponse = getUserByIds(username, 200);
        checkUserData(userAttributesResponse, username, usernameDss);
        DssSignApiSteps.deleteUser(username, SC_OK);
        UserAttributesResponse userAttributesResponse1 = getUserByIds(username, 404);
        checkUserNotFound(userAttributesResponse1, "Пользователь не найден.");
    }

    @Test
    @AllureId("25034")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("dsssign"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить конкретную операцию подписания по id у пользователя")
    @Description("Проверить, что получаем конкретную операцию подписания по id у пользователя")
    void getSigningOperationFromUser() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("DSSSIGN_API_V1_ADMIN_SIGN_TRANSACTION_RESPONSE"));
        Response response = DssSignApiSteps.getSigningOperationFromUser(getDocumentValue("DSSSIGN_API_V1_ADMIN_SIGN_TRANSACTION_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем конкретную операцию подписания по id у пользователя", expectedResponse, response);
    }

    @Test
    @AllureId("25036")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("dsssign"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить список поставщиков УЦ")
    @Description("Проверить, что получаем список поставщиков удостоверяющего центра")
    void getListOfCaProviders() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("DSSSIGN_API_V1_PROVIDER_STATUS_RESPONSE"));
        Response response = DssSignApiSteps.getListOfCaProviders("ACTIVE", SC_OK);
        checkJsonEquality("Проверить, что получаем список поставщиков удостоверяющего центра",
                expectedResponse, response);
    }

    @Test
    @Comment(description = "На проде нельзя создавать документы для dssign")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("25021")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("dsssign"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("platform"), @Tag("onPreprodAndStageOnly")})
    @DisplayName("Создать новый провайдер в контроллере поставщиков")
    @Description("Проверить, что получаем новый провайдер в контроллере поставщиков")
    void createNewProviderInTheProviderController() throws JsonProcessingException {
        Response response = DssSignApiSteps.createNewProviderInTheProviderController(SC_OK);
        DssSignApiSteps.verifyThatWeReceiveNewProviderInTheProviderController(response);
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(response.getBody().asString());
        int providerId = jsonNode.get("id").asInt();
        DssSignApiSteps.deleteNewProviderInTheProviderController(String.valueOf(providerId), SC_OK);
        ErknmData errorMessage = DssSignApiSteps.deleteAgainNewProviderInTheProviderController(String.valueOf(providerId), SC_NOT_FOUND);
        DssSignApiSteps.checkThatTheDocumentHasActuallyBeenDeletedInTheSupplierController(errorMessage, DELETE_DOCUMENT_PROVIDER.content);

    }
}
