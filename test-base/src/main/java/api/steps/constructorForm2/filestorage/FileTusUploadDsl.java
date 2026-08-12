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
import java.util.Arrays;
import java.util.Base64;
import java.util.UUID;

import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;
import static data.endpoints.ConstructorFormEndpoint.ADD_FILE_WITH_TUS_WITH_DEFAULT_STORAGE_TYPE;
import static data.endpoints.ConstructorFormEndpoint.CREATE_TUS_UPLOAD;
import static io.restassured.RestAssured.config;
import static io.restassured.config.EncoderConfig.encoderConfig;
import static org.assertj.core.api.Assertions.assertThat;

/** DSL полного TUS-потока: создать upload, передать данные PATCH и финализировать файл. */
public class FileTusUploadDsl {

    private static final String TUS_VERSION = "1.0.0";

    private Path file;
    private int expectedCreateStatus = 201;
    private int expectedPatchStatus = 204;
    private int expectedFinalizeStatus = 200;
    private Integer chunkSizeBytes;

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

        if (chunkSizeBytes == null) {
            uploadContent(uploadUrl, content);
        } else {
            uploadContentInChunks(uploadUrl, content);
        }

        FileUploadResult fileUploadResult = finalizeUpload(fileName, tusFileGuid);

        return new TusFileUploadResult(tusFileGuid, fileUploadResult);
    }

    /**
     * Передать начало файла через TUS и попытаться финишировать загрузку.
     * Метод предназначен для негативных сценариев возвращается
     * без проверки статуса, так как ожидаемый статус определяем контрактом API.
     */
    @Step("Попытаться финишировать неполную TUS-загрузку")
    public Response executeWithIncompleteUpload(int uploadedBytes) throws IOException {
        validateFile();

        byte[] content = Files.readAllBytes(file);
        validateIncompleteUploadSize(uploadedBytes, content.length);

        String fileName = file.getFileName().toString();
        String tusFileGuid = UUID.randomUUID().toString();

        Response createResponse = createTusUpload(content.length, fileName, tusFileGuid);
        String uploadUrl = requireLocation(createResponse);

        byte[] firstChunk = Arrays.copyOfRange(content, 0, uploadedBytes);
        uploadChunk(uploadUrl, firstChunk, 0);

        return finalizeUploadRaw(fileName, tusFileGuid);
    }

    private void validateIncompleteUploadSize(int uploadedBytes, int contentLength) {
        if (contentLength < 2) {
            throw new IllegalArgumentException(
                    "Для проверки неполной TUS-загрузки файл должен содержать минимум 2 байта"
            );
        }

        if (uploadedBytes <= 0 || uploadedBytes >= contentLength) {
            throw new IllegalArgumentException(
                    "Для неполной TUS-загрузки нужно передать от 1 байта "
                            + "до размера файла - 1"
            );
        }
    }

    private Response finalizeUploadRaw(String fileName, String tusFileGuid) {
        return givenAs()
                .queryParam("fileName", fileName)
                .queryParam("tusFileGuid", tusFileGuid)
                .post(ADD_FILE_WITH_TUS_WITH_DEFAULT_STORAGE_TYPE.getUrl())
                .then()
                .extract()
                .response();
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

    public FileTusUploadDsl withChunkSizeBytes(int chunkSizeBytes) {
        if (chunkSizeBytes <= 0) {
            throw new IllegalArgumentException("Размер части TUS-файла должен быть больше 0 байт");
        }

        this.chunkSizeBytes = chunkSizeBytes;
        return this;
    }

    private void uploadContentInChunks(String uploadUrl, byte[] content) {
        for (int offset = 0; offset < content.length; offset += chunkSizeBytes) {
            int endIndex = Math.min(offset + chunkSizeBytes, content.length);
            byte[] chunk = Arrays.copyOfRange(content, offset, endIndex);

            uploadChunk(uploadUrl, chunk, offset);
        }
    }

    private void uploadChunk(String uploadUrl, byte[] chunk, int offset) {
        Response response = givenAs()
                .config(config().encoderConfig(
                        encoderConfig().appendDefaultContentCharsetToContentTypeIfUndefined(false)
                ))
                .header("Tus-Resumable", TUS_VERSION)
                .header("Upload-Offset", offset)
                .contentType("application/offset+octet-stream")
                .body(chunk)
                .patch(uploadUrl)
                .then()
                .extract()
                .response();

        BaseApiSteps.checkStatusCode(response.statusCode(), expectedPatchStatus);

        assertThat(response.header("Tus-Resumable"))
                .as("Версия протокола TUS в ответе PATCH")
                .isEqualTo(TUS_VERSION);

        assertThat(response.header("Upload-Offset"))
                .as("Offset после передачи части файла")
                .isEqualTo(String.valueOf(offset + chunk.length));
    }


}
