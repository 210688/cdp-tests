package ru.mos.smart.cdp.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import ru.mos.smart.api.steps.cdp.gatekeeperUi.GatekeeperRestApi;
import ru.mos.smart.api.steps.cdp.serviceGatawey.ServiceGataweyApi;
import ru.mos.smart.helpers.annotations.Comment;
import ru.mos.smart.helpers.annotations.Layer;
import ru.mos.smart.models.filestore.FilestoreData;
import ru.mos.smart.models.gatekeeperUi.GatekeeperUi;

import static org.apache.http.HttpStatus.*;
import static ru.mos.smart.api.steps.cdp.fileStore.FileStoreSteps.checkFile;
import static ru.mos.smart.api.steps.cdp.gatekeeperUi.GatekeeperRestApi.*;
import static ru.mos.smart.helpers.utils.FileUtils.readStringFromFile;

@Epic("OASI")
@Feature("CDP")
@Story("SERVICE-GATEWAY")
public class ServiceGatewayTest {
    @Test
    @AllureId("21245")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("service-gateway"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("filestore"), @Tag("platform")})
    @DisplayName("Получить файл на получение с несуществующими данными")
    @Description("Проверить, что при отправке запроса с несуществующими данными, приходит 400 код с ошибкой:" +
            " [Некорректный код системы: 10]")
    void performAGetFileRequest() {
        FilestoreData userMessage = ServiceGataweyApi.getFile("10", "10", SC_BAD_REQUEST);
        checkFile(userMessage, "[Некорректный код системы: 10]");
    }

    @Test
    @AllureId("21207")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("gatekeeper-ui"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Подать заявку с методом POST")
    @Description("Проверить, что запрос с метод POST приходит ответ от сервера 401 код с ошибкой: Full authentication" +
            " is required to access this resource")
    void executeARequestWithThePOSTMethod() {
        GatekeeperUi errorMessage = acceptanceOfPSUSExecutingARequestWithoutAuthorization(SC_UNAUTHORIZED);
        checkMessageFromServer(errorMessage, "Full authentication is required to access this resource");
    }

    @Test
    @AllureId("21209")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("gatekeeper-ui"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"),
            @Tag("platform")})
    @DisplayName("Получить группы прав без авторизации")
    @Description("Проверить, что запрос без авторизации приходит 401 код с ошибкой: Full authentication is required to" +
            " access this resource")
    void executeDomainAuthUserRequestWithoutAuthorization() {
        GatekeeperUi errorMessage = GatekeeperRestApi
                .domainAuthUserRequestWithoutAuthorization(SC_UNAUTHORIZED);
        checkMessageFromServer(errorMessage, "Full authentication is required to access this resource");
    }

    @Test
    @AllureId("20055")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("gatakeeper-ui")})
    @DisplayName("работоспособность gatekeeper ui без авторизации")
    @Description("Проверить получение в ответе списка статусов регистрации пользователя в формате JSON ")
    void performGatekeeperUiFunctionality() throws JsonProcessingException {
        String expectedResponse = readStringFromFile("src/test/resources/filesForTest/gateway/ServiceGateway/ResponseBody.json");
        Response response = getExecuteARequestWithoutAuthorization(SC_OK);
        checkingTheResponseFromTheServer(expectedResponse, response);
    }

    @Test
    @Comment("Нужно переделать метод авторизации по base64")
    @AllureId("20241")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("sg"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("gatakeeper-ui")})
    @DisplayName("Выполнить работоспособность сервиса service-gateway")
    @Description("Проверить работоспособность сервиса service-gateway при помощи запроса /sg/actuator/info")
    void makeTheServiceServiceGatewayOperational() {
        checkTheFunctionalityOfTheServiceGatewayService(SC_OK);
    }
}
