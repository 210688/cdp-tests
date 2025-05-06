package ru.mos.smart.cdp.api;

import io.qameta.allure.*;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import ru.mos.smart.helpers.annotations.Layer;
import ru.mos.smart.models.gateway.GatewayData;
import ru.mos.smart.models.profileUser.UserAttributes;

import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.apache.http.HttpStatus.SC_UNAUTHORIZED;
import static ru.mos.smart.api.steps.cdp.gateway.GatewaySteps.*;
import static ru.mos.smart.utils.ErrorMessage.POST_NOT_SUPPORTED;
import static ru.mos.smart.utils.ErrorMessageApi.AUTHENTICATION_REQUIRED;
import static ru.mos.smart.utils.SoftAssertUtils.assertAll;

@Epic("OASI")
@Feature("CDP")
@Story("GATEWAY")
public class GatewayTests {

    @Test
    @AllureId("20357")
    @Owner("Soldatov")
    @Layer("api")
    @DisplayName("Получить данные из карточки пользователя(Имя, ФИО, Организация, код организации)")
    @Description("Проверить, что в ответе приходит информация о пользователе(Имя, ФИО, Организация, код организации)")
    @Tags({@Tag("positive"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("gateway"),
            @Tag("platform")})
    void checkCurrentUserInformation() {
        UserAttributes userAttributes = getCurrentUserInformation(HttpStatus.SC_OK);
        checkDataInUserProfile(userAttributes, "serviceuser_autotest", "serviceuser_autotest",
                "Технологические аккаунты", "TECH_ACCOUNTS");
        assertAll();
    }

    @Test
    @AllureId("21904")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("gateway"),
            @Tag("platform")})
    @DisplayName("Ошибка получения данных из профиля пользователя")
    @Description("Проверить, что при отправке с неправильным методом запроса в ответе получаем сообщение с ошибкой: " +
            "Request method 'POST' not supported")
    void informationAboutTheCurrentUserWithThePostMethod() {
        GatewayData errorMessageIsNotPostMethodResponse = getCurrentUserInformationWithPostMethod(SC_INTERNAL_SERVER_ERROR);
        checkPostMethodIsNotSupported(errorMessageIsNotPostMethodResponse, POST_NOT_SUPPORTED.content);
    }

    @Test
    @AllureId("21212")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("ldap"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("gateway"),
            @Tag("platform")})
    @DisplayName("Запрос прав пользователя без авторизации")
    @Description("Проверить, что при отправке запроса без авторизации в ответе получаем сообщение c ошибкой: " +
            "\"Full authentication is required to access this resource\" и \"status 401\" ")
    void executeAppSysAuthUserRequestWithoutAuthorization() {
        GatewayData errorMessage = checkTheActuatorWithoutAuthorization(SC_UNAUTHORIZED);
        checkMessageFromServer(errorMessage, AUTHENTICATION_REQUIRED.content );
        checkErrorStatusCode(errorMessage, "401");
    }
}
