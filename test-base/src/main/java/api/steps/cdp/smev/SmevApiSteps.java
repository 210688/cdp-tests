package api.steps.cdp.smev;

import io.restassured.response.Response;
import ru.mos.smart.models.smev.SmevModel;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationToken;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.Endpoints.*;
import static ru.mos.smart.data.enums.DocumentValueProvider.getDocumentValue;
import static ru.mos.smart.helpers.utils.FileUtils.readFileToString;

public class SmevApiSteps {
    public static void checkListSmevDocuments(int httpStatusCode) {
        step("Получить список поддерживаемых типов запросов", () -> {
            Response response = getAuthorizationToken()
                    .get(SMEV_ENDPOINT)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static SmevModel createBrRequest(int httpStatusCode) {
        return step("Создать запрос БР", () -> {
            Response response = getAuthorizationToken()
                    .body("src/test/resources/filesForTest/smev")
                    .post(SMEV_REQUESTS_CREATE)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(SmevModel.class);
        });
    }

    public static void checkMessageFromServer(SmevModel errorMessage, String expectedErrorMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage();
            assertThat(actualErrorMessage)
                    .contains(expectedErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessage, actualErrorMessage);
        });
    }

    public static SmevModel getAListOfSupportedRequestTypesWithThePostMethod(int httpStatusCode) {
        return step("Получить список поддерживаемых типов запросов с методом POST", () -> {
            Response response = getAuthorizationToken()
                    .post(SMEV_ENDPOINT)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(SmevModel.class);
        });
    }

    public static SmevModel getGetEgrnExtractRealtyMessage(String messageType, String messageId, int expectedHttpsStatusCode) {
        return step("Прием сообщения 'getEgrnExtractRealty' ", () -> {
            String xmlContent = readFileToString(getDocumentValue("EGRN_EXTRACT_REALTY_DATA"));
            Response response = getAuthorizationToken()
                    .body(xmlContent)
                    .post(SMEV_BUS_MESSAGE + "/{messageType}/{messageId}", messageType, messageId)
                    .then()

                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpsStatusCode);
            return response.as(SmevModel.class);
        });
    }

    public static void checkIdFromServer(SmevModel smevModel, String expectedId) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedId, () -> {
            String actualId = smevModel.getId();
            assertThat(actualId)
                    .as("Ожидаемый id - %s, фактический - %s", expectedId, actualId)
                    .isEqualTo(expectedId);
        });
    }
}
