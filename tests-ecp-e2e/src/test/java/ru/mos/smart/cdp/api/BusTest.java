package ru.mos.smart.cdp.api;

import api.steps.cdp.bus.BusApiSteps;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Defect;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.OnPreprodAndStageAndLcsOnly;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.bus.BusData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.download.FileDownloadManager;

import java.nio.file.Path;

import static api.steps.cdp.bus.BusApiSteps.*;
import static helpers.filestore.FileStoreHelper.clearTempDirectory;
import static java.lang.System.getProperty;
import static java.nio.file.Paths.get;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.apache.http.HttpStatus.SC_OK;
import static utils.ErrorMessage.REQUIRED_REQUEST_BODY_IS_EMPTY;
import static utils.ErrorMessageApi.PUBMESSAGE_NOT_FOUND;

@Epic("OASI")
@Feature("CDP")
@Story("BUS")
public class BusTest {

    private static final String TEMP_PATH =  get(getProperty("user.dir"), "test-base", "filesForTemp").toString();
    private static final String FILE_NAME = "subscrMessagesReport_2025-05-07-07-39.xlsx";

    @Test
    @AllureId("19856")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bus"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Новый идентификатор messageid таблицы pubmessage")
    @Description("Проверить, что в ответе приходит новый идентификатора")
    void checkJsonSchemaDictsNavigator() {
        Response response = getInfoTablePubmessage(SC_OK);
        checkResponseNotNull(response);
    }

    @Test
    @AllureId("21194")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("bus"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Отправить сообщения в синхронном режиме с пустым телом")
    @Description("Проверить, что в ответе на запрос содержится сообщение об ошибке и приходит 500 код")
    void completeTheRequestMessageInSynchronousMode() {
        BusData busData = new BusData()
                .setDocument("");
        BusData blockUserInfo = getCode(busData, SC_INTERNAL_SERVER_ERROR);
        checkFile(blockUserInfo, PUBMESSAGE_NOT_FOUND.content);
    }

    @Test
    @AllureId("21229")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("bus"), @Tag("stage"), @Tag("preprod"),
            @Tag("prod"), @Tag("cdp"), @Tag("ldap"), @Tag("notificationmanager"), @Tag("platform")})
    @DisplayName("Информация о процессе формирования пользовательского уведомления с пустым телом")
    @Description("Проверить, что при отправке запроса с пустым телом в ответ приходит сообщение Required request body is missing")
    void executeV2NotificationRegisterRequestWithIncorrectData() {
        BusData errorMessageStatus = receivingInformationFromTheSourceSystem(SC_INTERNAL_SERVER_ERROR);
        checkErrorMessageStatus(errorMessageStatus, REQUIRED_REQUEST_BODY_IS_EMPTY.content);
    }

    @Test
    @AllureId("24940")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bus"), @Tag("stage"), @Tag("preprod"),
            @Tag("prod"), @Tag("cdp"), @Tag("ldap"), @Tag("notificationmanager"), @Tag("platform")})
    @DisplayName("Получить контролер здравоохранения \"liveness\"")
    @Description("Проверить, что в ответе приходит \"up\"")
    void healthControllerLivens() {
        Response response = healthControllerLiveness(SC_OK);
        checkThatTheResponseIsUp(response, "up");
    }

    @Test
    @AllureId("24941")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bus"), @Tag("stage"), @Tag("preprod"),
            @Tag("prod"), @Tag("cdp"), @Tag("ldap"), @Tag("notificationmanager"), @Tag("platform")})
    @DisplayName("Получить метрики")
    @Description("Проверить, что в ответе приходят метрики")
    void getMetrics() {
        Response response = BusApiSteps.getMetrics(SC_OK);
        checkThatTheResponseIncludesMetrics(response);
    }

    @Test
    @AllureId("24815")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bus"), @Tag("stage"), @Tag("preprod"),
            @Tag("prod"), @Tag("cdp"), @Tag("ldap"), @Tag("notificationmanager"), @Tag("platform")})
    @DisplayName("Получить от системы-источника информации об инициации процесса формирования пользовательского уведомления")
    @Description("Проверить, что получаем от системы-источника информации об инициации процесса формирования пользовательского уведомления")
    void receiveInformationFromTheSourceSystemAboutTheInitiationOfTheProcessOfGeneratingAUserNotification() {
        Response response = BusApiSteps.receiveInformationFromTheSourceSystemAboutTheInitiationOfTheProcessOfGeneratingAUserNotification(SC_OK);
        checkWhatWeReceiveFromTheSourceSystemAbouTheInitiationOfTheProcessOfGeneratingUserNotification(response);
    }

    @Test
    @Defect({
            "https://itpm.mos.ru/browse/CDP-1532",
            "https://itpm.mos.ru/browse/CDP-1533"
    })
    @Comment(description = "Заведены дефекты на отсутствие правильных ответов от сервера")
    @AllureId("24942")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bus"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("ldap"),
            @Tag("notificationmanager"), @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить от notificationmanager события об открытии одного конечного уведомления с сохранением статуса о прочтении")
    @Description("Проверить, что получаем от notificationmanager события об открытии одного конечного уведомления с сохранением статуса о прочтении")
    void receiveEventsFromNotificationmanagerAboutOpeningOfOneFinalNotificationWithSavingOfReadStatus() {
        BusApiSteps.receiveEventsFromNotificationmanagerAboutOpeningOfOneFinalNotificationWithSavingOfReadStatus(SC_OK);
    }

    @Test
    @Comment(description = "На проде нельзя запускать такой тест, приходит заявка")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("23894")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bus"), @Tag("stage"), @Tag("preprod"),
            @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("ldap"), @Tag("notificationmanager"), @Tag("platform")})
    @DisplayName("Обработка сообщения \"mr_ReindexDocument\" в асинхронном режиме")
    @Description("Проверить, что получаем сообщение \"mr_ReindexDocument\" в числовом виде")
    void processingMessageMrReindexDocumentInAsynchronousMode() {
        Response response = BusApiSteps.processingMessageMrReindexDocumentInAsynchronousMode(SC_OK);
        checkThatWeReceiveTheProcessingOfTheMessage(response);
    }

    @Test
    @Comment(description = "На проде нельзя запускать такой тест, приходит заявка")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("24939")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bus"), @Tag("stage"), @Tag("preprod"),
            @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("ldap"), @Tag("notificationmanager"), @Tag("platform")})
    @DisplayName("Обработка сообщения \"oasi_AgrRequestPgu\" в асинхронном режиме (V2)")
    @Description("Проверить, что получаем сообщение \"oasi_AgrRequestPgu\" в числовом виде(V2)")
    void processingOasiAgrRequestPguMessageInAsynchronousModeV2() {
        Response response = BusApiSteps.processingOasiAgrRequestPguMessageInAsynchronousModeV2("oasi_AgrRequestPgu", "sys_etp", SC_OK);
        checkThatWeReceiveProcessingOfTheMessageOasiAgrRequestPguInAsynchronousModeV2(response);
    }

    @Test
    @AllureId("24685")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bus"), @Tag("stage"), @Tag("preprod"),
            @Tag("prod"), @Tag("cdp"), @Tag("ldap"), @Tag("notificationmanager"), @Tag("platform")})
    @DisplayName("Найти сообщения, отправленные подписчику за указанный период с полной информацией")
    @Description("Проверить, что получаем сообщения по подсистеме mkapidspp, отправленные подписчику " +
            "за указанные периоды с полной информацией")
    void findMessagesSentToSubscriberDuringSpecifiedPeriod() {
        final String expectedHeader =
                "Тип сообщения Время отправки Тело сообщения Тип события Информация о событии";
        final Path downloadPath = Path.of(TEMP_PATH);

        String sanitizedFileName =
                BusApiSteps.sanitize(BusTest.FILE_NAME);

        FileDownloadManager fileDownloadManager =
                new FileDownloadManager(downloadPath, sanitizedFileName);

        Response response =
                BusApiSteps.findMessagesSentToSubscriberDuringSpecifiedPeriod(
                        "mka_PidsppRequestPgu",
                        "2024-08-10-00-00&2024-08-15-12-00",
                        "mkapidspp",
                        SC_OK
                );

        Path downloadedFile =
                fileDownloadManager.downloadAndValidate(response, ".xlsx");

        fileDownloadManager.checkXlsxFileContent(
                downloadedFile.getFileName().toString(),
                expectedHeader
        );

        clearTempDirectory(TEMP_PATH);

        String sanitizedSecondFileName =
                BusApiSteps.sanitize(BusTest.FILE_NAME);

        FileDownloadManager secondFileDownloadManager =
                new FileDownloadManager(downloadPath, sanitizedSecondFileName);

        Response secondResponse =
                BusApiSteps.findMessagesSentToSubscriberDuringSpecifiedPeriod(
                        "mka_PidsppRequestPgu",
                        "2024-12-25-00-00&2025-01-02-12-00",
                        "mkapidspp",
                        SC_OK
                );

        Path secondDownloadedFile =
                secondFileDownloadManager.downloadAndValidate(secondResponse, ".xlsx");

        secondFileDownloadManager.checkXlsxFileContent(
                secondDownloadedFile.getFileName().toString(),
                expectedHeader
        );

        clearTempDirectory(TEMP_PATH);
    }

    @Test
    @AllureId("24686")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("positive"), @Tag("bus"), @Tag("stage"), @Tag("preprod"),
            @Tag("prod"), @Tag("cdp"), @Tag("ldap"), @Tag("notificationmanager"), @Tag("platform")})
    @DisplayName("Найти количество сообщений, отправленных подписчику за указанный период")
    @Description("Проверить, что получаем количество сообщений по подсистеме mkapidspp, " +
            "отправленных подписчику за указанный период")
    void findTheNumberOfMessagesSentToSubscriberDuringSpecifiedPeriod() {
        final String expectedHeader = "Тип сообщения Количество сообщений";
        final Path downloadPath = Path.of(TEMP_PATH);

        String sanitizedFileName =
                BusApiSteps.sanitize(BusTest.FILE_NAME);

        FileDownloadManager fileDownloadManager =
                new FileDownloadManager(downloadPath, sanitizedFileName);

        Response response =
                BusApiSteps.findTheNumberOfMessagesSentToSubscriberDuringSpecifiedPeriod(
                        "mka_PidsppRequestPgu",
                        "2024-08-10-00-00&2024-08-15-12-00",
                        "mkapidspp",
                        SC_OK
                );

        Path downloadedFile =
                fileDownloadManager.downloadAndValidate(response, ".xlsx");

        fileDownloadManager.checkXlsxFileContent(
                downloadedFile.getFileName().toString(),
                expectedHeader
        );

        clearTempDirectory(TEMP_PATH);
    }
}


