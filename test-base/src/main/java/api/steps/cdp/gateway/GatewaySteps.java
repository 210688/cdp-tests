package api.steps.cdp.gateway;

import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;
import ru.mos.smart.models.gateway.GatewayData;
import ru.mos.smart.models.profileUser.UserAttributes;

import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static ru.mos.smart.api.AuthorizationRequestToken.*;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.Endpoints.AUTH_ENDPOINT;
import static ru.mos.smart.utils.SoftAssertUtils.softAssertions;

public class GatewaySteps {

    public static UserAttributes getCurrentUserInformation(int httpStatusCode) {
        return (step("Получить информацию о текущем пользователе", () -> {
            Response response = getAuthorizationToken()
                    .get(AUTH_ENDPOINT)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(UserAttributes.class);
        }));
    }

    public static GatewayData getCurrentUserInformationWithPostMethod(int httpStatusCode) {
        return step("Получить информацию о текущем пользователе", () -> {
            Response response = getAuthorizationToken()
                    .post(AUTH_ENDPOINT)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(GatewayData.class);
        });
    }

    public static GatewayData checkTheActuatorWithoutAuthorization(int httpStatusCode) {
        return step("Проверить актуатор без авторизации", () -> {
            Response response = requestWithoutAuthorization()
                    .baseUri(APPLICATION_URL)
                    .get(AUTH_ENDPOINT)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(GatewayData.class);
        });
    }

    /**
     * Проверить данные пользователя
     *
     * @param userAttributes             Атрибуты пользователя
     * @param expectedAccountName        Ожидаемое имя аккаунта
     * @param expectedName               Ожидаемое имя
     * @param expectedDepartmentFullName Ожидаемое название отдела
     * @param expectedDepartmentCode     Ожидаемый код отдела
     */
    public static void checkDataInUserProfile(UserAttributes userAttributes, String expectedAccountName, String expectedName,
                                              String expectedDepartmentFullName, String expectedDepartmentCode) {
        step("Проверить данные пользователя", () -> {
            checkAccountNameInProfileUser(userAttributes, expectedAccountName);
            checkNameInProfileUser(userAttributes, expectedName);
            checkDepartmentFullNameInProfileUser(userAttributes, expectedDepartmentFullName);
            checkDepartmentCodeInProfileUser(userAttributes, expectedDepartmentCode);
        });
    }

    public static void checkAccountNameInProfileUser(UserAttributes userAttributes, String expectedAccountName) {
        step(format("Проверить, что в профиле пользователя содержится ожидаемое имя аккаунта '%s' ", expectedAccountName), () -> {
            String actualAccountName = userAttributes.getAccountName();
            softAssertions()
                    .assertThat(actualAccountName)
                    .as("Ожидаемое имя аккаунта - %s, фактическое - %s", expectedAccountName, actualAccountName)
                    .isEqualTo(expectedAccountName);
        });
    }

    public static void checkNameInProfileUser(UserAttributes userAttributes, String expectedName) {
        step(format("Проверить, что в профиле пользователя содержится ожидаемое имя пользователя '%s'", expectedName), () -> {
            String actualName = userAttributes.getName();
            softAssertions()
                    .assertThat(actualName)
                    .as("Ожидаемое имя пользователя - %s, фактическое- %s", expectedName, actualName)
                    .isEqualTo(expectedName);
        });
    }

    public static void checkDepartmentFullNameInProfileUser(UserAttributes userAttributes, String expectedDepartmentFullName) {
        step(format("Проверить, что в профиле пользователя содержится ожидаемая организация '%s'", expectedDepartmentFullName), () -> {
            String actualDepartmentFullName = userAttributes.getDepartmentFullName();
            softAssertions()
                    .assertThat(actualDepartmentFullName)
                    .as("Ожидаемая организация пользователя - %s, фактическая - %s", expectedDepartmentFullName, actualDepartmentFullName)
                    .isEqualTo(expectedDepartmentFullName);
        });
    }

    public static void checkDepartmentCodeInProfileUser(UserAttributes userAttributes, String expectedDepartmentCode) {
        step(format("Проверить, что в профиле пользователя содержится ожидаемый код отдела пользователя '%s'", expectedDepartmentCode), () -> {
            String actualDepartmentCode = userAttributes.getDepartmentCode();
            softAssertions()
                    .assertThat(actualDepartmentCode)
                    .as("Ожидаемый код отдела пользователя - %s, фактический - %s", expectedDepartmentCode, actualDepartmentCode)
                    .isEqualTo(expectedDepartmentCode);
        });
    }

    public static void checkPostMethodIsNotSupported(GatewayData actualErrorData, String expectedErrorMessage) {
        step(format("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению '%s'", expectedErrorMessage), () -> {
            String actualErrorMessage = actualErrorData.getMessage();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessage, actualErrorMessage)
                    .contains(expectedErrorMessage);
        });
    }

    public static void checkMessageFromServer(GatewayData actualError, String expectedErrorMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessage, () -> {
            String actualErrorMessage = actualError.getError();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessage, actualErrorMessage)
                    .contains(expectedErrorMessage);

        });
    }

    public static void checkErrorStatusCode(GatewayData actualError, String expectedErrorStatusCode) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorStatusCode, () -> {
            String actualErrorStatusCodeValue = actualError.getStatus();
            assertThat(actualErrorStatusCodeValue)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorStatusCode,
                            actualErrorStatusCodeValue)
                    .isEqualTo(expectedErrorStatusCode);

        });
    }

    public static void verifyUserProfile1(UserAttributes userAttributes, String expectedAccountName, String expectedName,
                                          String expectedDepartmentFullName) {
        step("Проверить профиль пользователя", () -> {
            SoftAssertions softAsserts = new SoftAssertions();

            String actualAccountName = userAttributes.getAccountName();
            softAsserts.assertThat(actualAccountName)
                    .as("Ожидаемое имя пользователя - %s, фактическое - %s", expectedAccountName, actualAccountName)
                    .isEqualTo(expectedAccountName);

            String actualName = userAttributes.getName();
            softAsserts.assertThat(actualName)
                    .as("Ожидаемое имя аккаунта - %s, фактическое - %s", expectedName, actualAccountName)
                    .isEqualTo(expectedName);

            String actualDepartmentFullName = userAttributes.getDepartmentFullName();
            softAsserts.assertThat(actualDepartmentFullName)
                    .as("Ожидаемая организация пользователя - %s, фактическая - %s", expectedDepartmentFullName, actualDepartmentFullName)
                    .isEqualTo(expectedDepartmentFullName);

            softAsserts.assertAll();
        });
    }
}
