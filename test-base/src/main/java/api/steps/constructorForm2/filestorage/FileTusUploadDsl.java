package api.steps.constructorForm2.filestorage;

import helpers.BaseApiSteps;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.constructorForm.FileUploadResult;
import models.constructorForm.TusFileUploadResult;
import models.constructorForm.filestore.TusUploadContext;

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

/** DSL полного TUS-потока: создать upload, передать данные PATCH и загрузить файл. */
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

    /**
     * Передать файл несколькими запросами размером не более указанного значения.
     */
    public FileTusUploadDsl withChunkSizeBytes(int chunkSizeBytes) {
        if (chunkSizeBytes <= 0) {
            throw new IllegalArgumentException("Размер части TUS-файла должен быть больше 0 байт");
        }

        this.chunkSizeBytes = chunkSizeBytes;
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

    /**
     * Передаем только начало файла через TUS и пытаемся завершить загрузку.
     * Метод предназначен для негативных сценариев: ответ загрузки возвращается
     * без проверки статуса, так как ожидаемый статус определяем контрактом API.
     */
    @Step("Попытаться завершить неполную TUS-загрузку")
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

    /**
     * Передаем первую часть файла, затем повторяем с неверным offset.
     * Ответ на повтор возвращаем без проверки статуса: ожидаем поведение, которое
     * определяется фактическим контрактом API.
     */
    @Step("Передать часть TUS-файла с неверным offset")
    public Response executeWithInvalidUploadOffset(int firstChunkBytes) throws IOException {
        validateFile();

        byte[] content = Files.readAllBytes(file);
        validateIncompleteUploadSize(firstChunkBytes, content.length);

        String fileName = file.getFileName().toString();
        String tusFileGuid = UUID.randomUUID().toString();

        Response createResponse = createTusUpload(content.length, fileName, tusFileGuid);
        String uploadUrl = requireLocation(createResponse);

        byte[] firstChunk = Arrays.copyOfRange(content, 0, firstChunkBytes);
        uploadChunk(uploadUrl, firstChunk, 0);

        int secondChunkEndIndex = Math.min(firstChunkBytes * 2, content.length);
        byte[] secondChunk = Arrays.copyOfRange(content, firstChunkBytes, secondChunkEndIndex);

        return uploadChunkRaw(uploadUrl, secondChunk, 0);
    }

    @Step("Создать файл по несуществующему TUS-идентификатору")
    public Response executeWithNonexistentTusFileGuid() {
        validateFile();

        return finalizeUploadRaw(
                file.getFileName().toString(),
                UUID.randomUUID().toString()
        );
    }

    @Step("Создать TUS-сессию без имени файла")
    public Response executeWithoutFileNameMetadata() throws IOException {
        validateFile();

        return createTusUploadRaw(
                Files.size(file),
                "fileGuid " + encodeTusMetadata(UUID.randomUUID().toString())
        );
    }

    @Step("Создать TUS-сессию без идентификатора файла")
    public Response executeWithoutFileGuidMetadata() throws IOException {
        validateFile();

        return createTusUploadRaw(
                Files.size(file),
                "fileName " + encodeTusMetadata(file.getFileName().toString())
        );
    }


    @Step("Повторно создать файл по завершённой TUS-загрузке")
    public Response executeRepeatedFinalization(String tusFileGuid) {
        validateFile();

        if (tusFileGuid == null || tusFileGuid.isBlank()) {
            throw new IllegalArgumentException("tusFileGuid обязателен для повторной загрузки");
        }

        return finalizeUploadRaw(file.getFileName().toString(), tusFileGuid);
    }

    @Step("Передать часть TUS-файла без заголовка Upload-Offset")
    public Response executePatchWithoutUploadOffset() throws IOException {
        TusUploadContext upload = prepareTusUpload();

        return givenAs()
                .config(tusEncoderConfig())
                .header("Tus-Resumable", TUS_VERSION)
                .contentType("application/offset+octet-stream")
                .body(upload.content())
                .patch(upload.uploadUrl())
                .then()
                .extract()
                .response();
    }

    @Step("Передать часть TUS-файла с неверным типом содержимого")
    public Response executePatchWithInvalidContentType() throws IOException {
        TusUploadContext upload = prepareTusUpload();

        return givenAs()
                .header("Tus-Resumable", TUS_VERSION)
                .header("Upload-Offset", 0)
                .contentType("application/json")
                .body(upload.content())
                .patch(upload.uploadUrl())
                .then()
                .extract()
                .response();
    }

    private Response createTusUpload(long contentLength, String fileName, String tusFileGuid) {
        Response response = createTusUploadRaw(
                contentLength,
                tusMetadata(fileName, tusFileGuid)
        );

        BaseApiSteps.checkStatusCode(response.statusCode(), expectedCreateStatus);
        return response;
    }

    private Response createTusUploadRaw(long contentLength, String metadata) {
        return givenAs()
                .header("Tus-Resumable", TUS_VERSION)
                .header("Upload-Length", contentLength)
                .header("Upload-Metadata", metadata)
                .post(CREATE_TUS_UPLOAD.getUrl())
                .then()
                .extract()
                .response();
    }

    private void uploadContent(String uploadUrl, byte[] content) {
        if (chunkSizeBytes == null) {
            uploadChunk(uploadUrl, content, 0);
            return;
        }

        for (int offset = 0; offset < content.length; offset += chunkSizeBytes) {
            int endIndex = Math.min(offset + chunkSizeBytes, content.length);
            byte[] chunk = Arrays.copyOfRange(content, offset, endIndex);

            uploadChunk(uploadUrl, chunk, offset);
        }
    }

    @Step("Передать часть TUS-файла с offset {offset}")
    private void uploadChunk(String uploadUrl, byte[] chunk, int offset) {
        Response response = uploadChunkRaw(uploadUrl, chunk, offset);

        BaseApiSteps.checkStatusCode(response.statusCode(), expectedPatchStatus);

        assertThat(response.header("Tus-Resumable"))
                .as("Версия протокола TUS в ответе PATCH")
                .isEqualTo(TUS_VERSION);

        assertThat(response.header("Upload-Offset"))
                .as("Offset после передачи части файла")
                .isEqualTo(String.valueOf(offset + chunk.length));
    }

    private Response uploadChunkRaw(String uploadUrl, byte[] chunk, int offset) {
        return givenAs()
                .config(tusEncoderConfig())
                .header("Tus-Resumable", TUS_VERSION)
                .header("Upload-Offset", offset)
                .contentType("application/offset+octet-stream")
                .body(chunk)
                .patch(uploadUrl)
                .then()
                .extract()
                .response();
    }

    private io.restassured.config.RestAssuredConfig tusEncoderConfig() {
        return config().encoderConfig(
                encoderConfig().appendDefaultContentCharsetToContentTypeIfUndefined(false)
        );
    }

    private FileUploadResult finalizeUpload(String fileName, String tusFileGuid) {
        Response response = finalizeUploadRaw(fileName, tusFileGuid);

        BaseApiSteps.checkStatusCode(response.statusCode(), expectedFinalizeStatus);
        return response.as(FileUploadResult.class);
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

    private void validateFile() {
        if (file == null || !Files.isRegularFile(file)) {
            throw new IllegalArgumentException("Для TUS-загрузки необходимо передать существующий файл");
        }
    }

    private TusUploadContext prepareTusUpload() throws IOException {
        validateFile();

        byte[] content = Files.readAllBytes(file);
        String fileName = file.getFileName().toString();
        String tusFileGuid = UUID.randomUUID().toString();
        Response createResponse = createTusUpload(content.length, fileName, tusFileGuid);

        return new TusUploadContext(
                content,
                fileName,
                tusFileGuid,
                requireLocation(createResponse)
        );
    }

    private void validateIncompleteUploadSize(int uploadedBytes, int contentLength) {
        if (contentLength < 2) {
            throw new IllegalArgumentException(
                    "Для проверки неполной TUS-загрузки файл должен содержать минимум 2 байта"
            );
        }

        if (uploadedBytes <= 0 || uploadedBytes >= contentLength) {
            throw new IllegalArgumentException(
                    "Для неполной TUS-загрузки нужно передать от 1 байта до размера файла - 1"
            );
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
