package api.steps.cdp.dssign;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.Param;
import io.restassured.response.Response;
import models.cdp.catalog.CatalogDoc;
import models.cdp.dssign.DssSignProfile;
import models.cdp.dssign.DssignData;

import java.io.File;
import java.util.List;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.DsssignEndpoint.*;
import static data.enums.ResponseFromServer.DOCUMENT_INFO;
import static data.enums.ResponseFromServer.OPERATION_NOT_FOUND;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static data.enums.loadTestFiles.DocumentValueProvider.getTempFileFromResource;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static java.lang.String.format;
import static java.util.Objects.requireNonNull;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static utils.FileUtils.readStringFromFile;

public class DssSignApiSteps {
    public static DssSignProfile getSignUser(int httpStatusCode) {
        return (step("Получить данные из профиля пользователя для подписи", () -> {
            Response response = givenServiceUser()
                    .get(DSSSIGN_ENDPOINT.getUrl() + "api/v1/profile")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(DssSignProfile.class);
        }));
    }

    public static DssignData getSigningOperation(String id, int httpStatusCode) {
        return step("Получить операцию подписания", () -> {
            Response response = givenServiceUser()
                    .get(DSSSIGN_ENDPOINT.getUrl() + "api/v1/admin/sign-transaction/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(DssignData.class);
        });
    }

    public static DssignData getUserProfileForSignatureWithPostMethod(int httpStatusCode) {
        return step("Получить профиль пользователя для подписи с методом POST", () -> {
            Response response = givenServiceUser()
                    .post(DSSSIGN_ENDPOINT.getUrl() + "api/v1/profile")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(DssignData.class);
        });
    }

    public static DssignData getSigningOperationWithId0(String id, int httpStatusCode) {
        return step("Получить операцию подписания", () -> {
            Response response = givenServiceUser()
                    .get(DSSSIGN_ENDPOINT + "/v1/admin/sign-transaction/" + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(DssignData.class);
        });
    }

    public static void checkUsernameInDssSignProfile(DssSignProfile profile, String expectedUsername) {
        requireNonNull(profile, "Профиль не должен быть null");
        requireNonNull(expectedUsername, "Ожидаемое имя пользователя не должно быть null");
        step(format("Проверить, что в профиле содержится ожидаемый username '%s'", expectedUsername), () -> {
            String actualUsername = profile.username();
            assertThat(actualUsername)
                    .as("Ожидаемый username - %s, фактический - %s", expectedUsername, actualUsername)
                    .isEqualTo(expectedUsername);
        });
    }

    public static void checkDssEnabledInDssSignProfile(DssSignProfile profile, Boolean expectedDssEnabled) {
        step(format("Проверить, что в профиле содержится ожидаемый профиль пользователя '%s'", expectedDssEnabled), () -> {
            Boolean actualDssEnabled = profile.dssEnabled();
            assertThat(actualDssEnabled)
                    .as("Ожидаемый username - %s, фактический - %s", expectedDssEnabled, actualDssEnabled)
                    .isEqualTo(expectedDssEnabled);
        });
    }

    public static void bodyCheck(@Param(mode = HIDDEN) DssignData actualUserMessage,
                                 @Param(mode = HIDDEN) String expectedUserMessage) {
        step("Проверить, что тело содержит ожидаемый DOCUMENT_INFO" + expectedUserMessage, () -> {
            String actualUserMessagesValue = String.valueOf(DOCUMENT_INFO);
            if (actualUserMessage.getUserMessages() != null) {
                actualUserMessagesValue = actualUserMessage.getUserMessages().toString();
            }
            assertThat(actualUserMessagesValue)
                    .as("Ожидаемый код каталога - %s, фактический - %s", expectedUserMessage, actualUserMessagesValue)
                    .isEqualTo(expectedUserMessage);
        });
    }

    public static void requestMethodPostNotSupported(DssignData errorMessage, String expectedErrorMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage();
            assertThat(actualErrorMessage)
                    .contains(expectedErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s ", expectedErrorMessage, actualErrorMessage);
        });
    }

    public static void operationNotFound
            (@Param(mode = HIDDEN) DssignData actualUserMessage,
             @Param(mode = HIDDEN) String expectedUserMessage) {
        step("Проверить, что тело содержит ожидаемый OPERATION_NOT_FOUND" + expectedUserMessage, () -> {
            String actualUserMessagesValue = String.valueOf(OPERATION_NOT_FOUND);
            if (actualUserMessage.getUserMessages() != null) {
                actualUserMessagesValue = actualUserMessage.getUserMessages().toString();
            }
            assertThat(actualUserMessagesValue)
                    .as("Ожидаемый код каталога - %s, фактический - %s", expectedUserMessage, actualUserMessagesValue)
                    .isEqualTo(expectedUserMessage);
        });
    }

    public static void checkFullNameCode(
            @Param(mode = HIDDEN) CatalogDoc actualFullNameCode,
            @Param(mode = HIDDEN) String expectedSourceFullNameCode) {
        step("Проверить, что тело ответа содержит ожидаемый источник данных " + expectedSourceFullNameCode, () -> {
            String actualSourceValue = actualFullNameCode.catalog().fullName();
            assertThat(actualSourceValue)
                    .as("Ожидаемый  источник данных - %s, фактический - %s", expectedSourceFullNameCode, actualSourceValue)
                    .isEqualTo(expectedSourceFullNameCode);
        });
    }

    public static void checkMessageFromServer(DssignData errorMessage, String expectedErrorMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);

        });
    }

    public static void checkErrorUserMessage(DssignData errorMessage, String expectedErrorMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);

        });
    }

    public static void checkUserMessageError(DssignData errorMessageDssign, String expectedErrorUserMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList  = errorMessageDssign.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response changeMyDSSProviderDetails(String id, int httpStatusCode) {
        return step("Изменить данные провайдера myDSS", () -> {
            File requestMessage = getTempFileFromResource(getDocumentValue("DSSSIGN_API_V1_USER_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(DSSSIGN_API_V1_USER.getUrl() + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void changeProvider(String id, int httpStatusCode) {
        step("Изменить данные провайдера myDSS", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("DSSSIGN_API_V1_ADMIN_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .patch(DSSSIGN_API_V1_ADMIN.getUrl() + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getUserById(String id, int httpStatusCode) {
        return step("Получить пользователя по id", () -> {
            Response response = givenServiceUser()
                    .get(DSSSIGN_API_V1_ADMIN_USER_ID.getUrl() + id)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatMyDssProviderDataHasBeenChanged(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что изменены данные провайдера myDSS", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response getProviderById(String id, int httpStatusCode) {
        return step("Получить провайдера по id", () -> {
            Response response = givenServiceUser()
                    .get(DSSSIGN_API_V1_ADMIN_PROVIDER_ID.getUrl() + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheProviderIsChanging(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что изменяется провайдер", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }

    public static Response mySignatureProfile(int httpStatusCode) {
        return step("Мой профиль для подписи", () -> {
            Response response = givenServiceUser()
                    .get(DSSSIGN_API_V1_PROFILE.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response createNewUser(int httpStatusCode) {
        return step("Создать нового пользователя", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("DSSSIGN_API_V1_ADMIN_USER_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(DSSSIGN_API_V1_ADMIN_USER.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response deleteUser(String id, int httpStatusCode) {
        return step("Удалить пользователя", () -> {
            Response response = givenServiceUser()
                    .delete(DSSSIGN_API_V1_ADMIN_USER_DELETE.getUrl() + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response getUserByIds(String id, int httpStatusCode) {
        return step("Получить пользователя по id", () -> {
            Response response = givenServiceUser()
                    .get(DSSSIGN_API_V1_ADMIN_USER_DELETE.getUrl() + id)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}

