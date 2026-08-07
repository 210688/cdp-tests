package api.steps.constructorForm2.filestorage;

import helpers.BaseApiSteps;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.constructorForm.FileUploadResult;
import models.constructorForm.TusFileUploadResult;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.UUID;

import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;
import static data.endpoints.ConstructorFormEndpoint.ADD_FILE_WITH_TUS_WITH_DEFAULT_STORAGE_TYPE;
import static data.endpoints.ConstructorFormEndpoint.CREATE_TUS_UPLOAD;
import static io.restassured.RestAssured.config;
import static io.restassured.config.EncoderConfig.encoderConfig;

/** DSL полного TUS-потока: создать upload, передать данные PATCH и финализировать файл. */
public class FileTusUploadDsl {

    private static final String TUS_VERSION = "1.0.0";

    private Path file;
    private int expectedCreateStatus = 201;
    private int expectedPatchStatus = 204;
    private int expectedFinalizeStatus = 200;

    public static FileTusUploadDsl uploadFileWithTus() {
        return new FileTusUploadDsl();
    }

    public FileTusUploadDsl withFile(Path file) {
        this.file = file;
        return this;
    }

    public FileTusUploadDsl expectCreateStatus(int status) {
        this.expectedCreateStatus = status;
        return this;
    }

    public FileTusUploadDsl expectPatchStatus(int status) {
        this.expectedPatchStatus = status;
        return this;
    }

    public FileTusUploadDsl expectFinalizeStatus(int status) {
        this.expectedFinalizeStatus = status;
        return this;
    }

    @Step("Загрузить файл через TUS в хранилище по умолчанию")
    public TusFileUploadResult execute() throws IOException {
        validateFile();

        byte[] content = Files.readAllBytes(file);
        String fileName = file.getFileName().toString();
        String tusFileGuid = UUID.randomUUID().toString();

        Response createResponse = createTusUpload(content.length, fileName, tusFileGuid);
        String uploadUrl = requireLocation(createResponse);

        uploadContent(uploadUrl, content);
        FileUploadResult fileUploadResult = finalizeUpload(fileName, tusFileGuid);

        return new TusFileUploadResult(tusFileGuid, fileUploadResult);
    }

    private Response createTusUpload(long contentLength, String fileName, String tusFileGuid) {
        Response response = givenAs()
                .header("Tus-Resumable", TUS_VERSION)
                .header("Upload-Length", contentLength)
                .header("Upload-Metadata", tusMetadata(fileName, tusFileGuid))
                .post(CREATE_TUS_UPLOAD.getUrl())
                .then()
                .extract()
                .response();

        BaseApiSteps.checkStatusCode(response.statusCode(), expectedCreateStatus);
        return response;
    }

    private void uploadContent(String uploadUrl, byte[] content) {
        Response response = givenAs()
                .config(config().encoderConfig(
                        encoderConfig().appendDefaultContentCharsetToContentTypeIfUndefined(false)
                ))
                .header("Tus-Resumable", TUS_VERSION)
                .header("Upload-Offset", 0)
                .contentType("application/offset+octet-stream")
                .body(content)
                .patch(uploadUrl)
                .then()
                .extract()
                .response();

        BaseApiSteps.checkStatusCode(response.statusCode(), expectedPatchStatus);
    }

    private FileUploadResult finalizeUpload(String fileName, String tusFileGuid) {
        Response response = givenAs()
                .queryParam("fileName", fileName)
                .queryParam("tusFileGuid", tusFileGuid)
                .post(ADD_FILE_WITH_TUS_WITH_DEFAULT_STORAGE_TYPE.getUrl())
                .then()
                .extract()
                .response();

        BaseApiSteps.checkStatusCode(response.statusCode(), expectedFinalizeStatus);
        return response.as(FileUploadResult.class);
    }

    private void validateFile() {
        if (file == null || !Files.isRegularFile(file)) {
            throw new IllegalArgumentException("Для TUS-загрузки необходимо передать существующий файл");
        }
    }

    private String requireLocation(Response response) {
        String location = response.header("Location");
        if (location == null || location.isBlank()) {
            throw new IllegalStateException("TUS-сервер не вернул Location для созданной загрузки");
        }
        return location;
    }

    private String tusMetadata(String fileName, String fileGuid) {
        return "fileName " + encodeTusMetadata(fileName)
                + ",fileGuid " + encodeTusMetadata(fileGuid);
    }

    private String encodeTusMetadata(String value) {
        return Base64.getEncoder()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }
}
