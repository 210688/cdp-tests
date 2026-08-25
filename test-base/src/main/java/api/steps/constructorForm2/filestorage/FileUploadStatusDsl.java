package api.steps.constructorForm2.filestorage;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;
import static data.endpoints.ConstructorFormEndpoint.GET_UPLOAD_STATUS;
import static java.time.Duration.ofSeconds;
import static org.awaitility.Awaitility.await;

/** DSL получения статуса загрузки, переданной через TUS. */
public class FileUploadStatusDsl {

    private String fileGuid;
    private int expectedStatus = 200;

    public static FileUploadStatusDsl getUploadStatus() {
        return new FileUploadStatusDsl();
    }

    public FileUploadStatusDsl withFileGuid(String fileGuid) {
        this.fileGuid = fileGuid;
        return this;
    }

    public FileUploadStatusDsl expectStatus(int status) {
        this.expectedStatus = status;
        return this;
    }

    @Step("Получить статус TUS-загрузки")
    public Response execute() {
        if (fileGuid == null || fileGuid.isBlank()) {
            throw new IllegalArgumentException("fileGuid обязателен для получения статуса TUS-загрузки");
        }

        return givenAs()
                .get(GET_UPLOAD_STATUS.getUrlWithParams(fileGuid))
                .then()
                .statusCode(expectedStatus)
                .extract()
                .response();
    }

    @Step("Дождаться успешного статуса TUS-загрузки")
    public Response executeUntilStatus(String expectedUploadStatus, Duration timeout) {
        AtomicReference<Response> lastResponse = new AtomicReference<>();

        await()
                .pollInSameThread()
                .atMost(timeout)
                .pollInterval(ofSeconds(1))
                .until(() -> {
                    Response response = execute();
                    lastResponse.set(response);

                    return expectedUploadStatus.equals(
                            response.jsonPath().getString("status")
                    );
                });

        return lastResponse.get();
    }
}
