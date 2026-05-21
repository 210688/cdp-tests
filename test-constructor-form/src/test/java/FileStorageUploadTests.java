import api.model.response.file.ErrorResponse;
import api.steps.constructorForm2.filestorage.FileUploadResultAssertions;
import api.steps.constructorForm2.filestorage.FilestorageErrorAssertions;
import api.steps.constructorForm2.filestorage.FilestorageResponseAssertions;
import data.enums.constructorForm2.StorageType;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.cdp_2.AsServiceUser;
import helpers.junit.annotations.cdp_2.TestDir;
import helpers.junit.annotations.cdp_2.UseTestFiles;
import io.qameta.allure.*;
import io.restassured.response.Response;
import lombok.extern.slf4j.Slf4j;
import models.constructorForm.FileUploadResult;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import utils.FileDownloadManager;
import utils.TestFileFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static api.steps.constructorForm2.filestorage.FileUploadDsl.uploadFile;
import static api.steps.constructorForm2.filestorage.FilestorageErrorAssertions.*;
import static java.util.UUID.randomUUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static steps.ConstructorFormSteps.*;
import static utils.TestFileFactory.pdf;
import static utils.constructorFormUtils.TestFileFactory.fileMb;

@Slf4j
@AsServiceUser
@UseTestFiles
@Epic("SMART")
@Feature("LCS")
@Story("FileStorage")
public class FileStorageUploadTests {

    private final List<String> uploadedFileIds = new ArrayList<>();

    private void markFileForCleanup(String fileId) {
        uploadedFileIds.add(fileId);
    }

    @AfterEach
    void cleanupUploadedFiles() {
        uploadedFileIds.forEach(this::removeUploadedFileSafely);
        uploadedFileIds.clear();
    }

    private void removeUploadedFileSafely(String fileId) {
        try {
            removeFileFromStorage(fileId);
        } catch (Exception e) {
            log.warn("Failed to remove uploaded file with id {}", fileId, e);
        }
    }

    @AllureId("34142")
    @Owner("Soldatov")
    @Component("Загрузка файлов")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить файл в файловое хранилище")
    @Description("Проверить успешную загрузку файла в указанное файловое хранилище")
    @ParameterizedTest(name = "Хранилище: {0}")
    @EnumSource(StorageType.class)
    void shouldAddFileToStorage(StorageType storage, @TestDir Path dir) {
        Path file = TestFileFactory.txt(dir, "test", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResult = uploadFile()
                .toStorage(storage.value())
                .withFile(file)
                .expectStatus(200)
                .execute();

        markFileForCleanup(uploadResult.getFileId());

        FileUploadResultAssertions.assertThat(uploadResult)
                .hasValidStructure()
                .assertAll();
    }

    @Test
    @AllureId("33354")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить файл с заданным fileId в хранилище по умолчанию")
    @Description("Проверить, что сервис использует файловое хранилище по умолчанию при загрузке файла с заданным fileId")
    void uploadFileToDefaultStorageWithCustomId(@TestDir Path dir) {
        String expectedFileId = randomUUID().toString();
        Path file = TestFileFactory.txt(dir, "test", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResult = uploadFile()
                .withFileId(expectedFileId)
                .withFile(file)
                .expectStatus(200)
                .execute();

        markFileForCleanup(uploadResult.getFileId());

        FileUploadResultAssertions.assertThat(uploadResult)
                .hasValidStructure()
                .hasFileId(expectedFileId)
                .assertAll();
    }

    @Test
    @AllureId("34141")
    @Owner("Soldatov")
    @Component("Загрузка файлов")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить файл в хранилище по умолчанию при отсутствии storageType")
    @Description("Проверить, что при отсутствии storageType сервис загружает файл в хранилище по умолчанию")
    void addFileToDefaultStorageWhenStorageTypeIsMissing(@TestDir Path dir) {
        Path file = TestFileFactory.txt(dir, "test", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResult = uploadFile()
                .withFile(file)
                .expectStatus(200)
                .execute();

        markFileForCleanup(uploadResult.getFileId());

        FileUploadResultAssertions.assertThat(uploadResult)
                .hasValidStructure()
                .assertAll();
    }

    @Test
    @AllureId("33332")
    @Owner("Soldatov")
    @Component("Загрузка файлов")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить файл с заданным UUID в S3-хранилище")
    @Description("Проверить, что файл с заданным fileId загружается в S3-хранилище")
    void addFileWithCustomIdToS3Storage(@TestDir Path dir) {
        String customFileId = randomUUID().toString();
        Path file = TestFileFactory.txt(dir, "test", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResult = uploadFile()
                .toStorage("S3")
                .withFileId(customFileId)
                .withFile(file)
                .expectStatus(200)
                .execute();

        markFileForCleanup(uploadResult.getFileId());

        FileUploadResultAssertions.assertThat(uploadResult)
                .hasValidStructure()
                .hasFileId(customFileId)
                .assertAll();
    }

    @Test
    @Disabled
    @AllureId("31122")
    @Epic("SMART")
    @Feature("LCS")
    @Story("FileStorage")
    @Component("Загрузка файлов")
    @Comment(description = "Не актуально")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить файл в хранилище Nginx")
    @Description("Проверить, что файл загружается в Nginx-хранилище")
    void uploadFileToNginxStorage(@TestDir Path dir) {
        Path file = TestFileFactory.txt(dir, "test", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResult = uploadFile()
                .toStorage("nginx")
                .withFile(file)
                .expectStatus(200)
                .execute();

        FileUploadResultAssertions.assertThat(uploadResult)
                .hasValidStructure()
                .assertAll();

        String fileId = uploadResult.getFileId();
        uploadedFileIds.add(fileId);
    }

    @Test
    @Component("Скачивание файла")
    @AllureId("21854")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Скачать ранее загруженный JPG-файл из S3-хранилища")
    @Description("Проверить, что после успешного скачивания ранее загруженный файл удаляется из S3-хранилища и становится недоступен")
    void downloadJpgFileFromS3Storage(@TestDir Path dir) {
        Path file = TestFileFactory.jpg(dir, "photo");

        FileUploadResult uploadResponse = uploadFile()
                .toStorage("S3")
                .withFile(file)
                .expectStatus(200)
                .execute();

        FileUploadResultAssertions.assertThat(uploadResponse)
                .hasValidStructure()
                .assertAll();

        String fileId = uploadResponse.getFileId();
        uploadedFileIds.add(fileId);

        Response downloadResponse = getFileFromStorage(fileId);

        FileDownloadManager downloadManager = new FileDownloadManager(dir);
        downloadManager.downloadAndValidate(downloadResponse, ".jpg");
    }

    @Test
    @Component("Скачивание файла")
    @AllureId("33960")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Скачать ранее загруженный PDF-файл из S3-хранилища")
    @Description("Проверить, что после успешного скачивания ранее загруженный файл удаляется из S3-хранилища и становится недоступен")
    void downloadPdfFileFromS3Storage(@TestDir Path dir) {
        Path file = pdf(dir, "upload_test", "Тест pdf контента");

        FileUploadResult uploadResponse = uploadFile()
                .toStorage("S3")
                .withFile(file)
                .expectStatus(200)
                .execute();

        FileUploadResultAssertions.assertThat(uploadResponse)
                .hasValidStructure()
                .assertAll();

        String fileId = uploadResponse.getFileId();
        markFileForCleanup(fileId);

        Response downloadResponse = getFileFromStorage(fileId);

        FileDownloadManager downloadManager = new FileDownloadManager(dir);
        downloadManager.downloadAndValidate(downloadResponse, ".pdf");
    }

    @Test
    @AllureId("33330")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Получить ошибку при указании некорректного storageType")
    @Description("Проверить, что при передаче некорректного значения storageType сервис возвращает ошибку валидации")
    void returnValidationErrorWhenStorageTypeIsInvalid(@TestDir Path dir) {
        Path file = TestFileFactory.txt(dir, "test", "Тест загрузки файла в хранилище");

        ErrorResponse response = uploadFile()
                .toStorage("INVALID_STORAGE")
                .withFile(file)
                .expectStatus(400)
                .executeExpectError();

        assertInvalidStorageType(response);
    }

    @Test
    @Comment(description = "Фактическое поведение: сервис возвращает 500 Internal Server Error из-за NullReferenceException в AddFileAsync.",
            issue = "   https://itpm.mos.ru/browse/CDP-2418, https://itpm.mos.ru/browse/CDP-2419, "
    )
    @AllureId("33331")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Получить ошибку при загрузке файла без multipart-поля formFile")
    @Description("Проверить, что при загрузке файла без multipart-поля formFile сервис возвращает ошибку")
    void shouldReturnErrorWhenFormFileMultipartFieldIsMissing(@TestDir Path dir) {
        Path file = TestFileFactory.txt(dir, "test", "Тест загрузки файла в хранилище");

        ErrorResponse response = uploadFile()
                .toStorage("S3")
                .withFile(file)
                .expectStatus(400)
                .executeExpectErrorWithoutFile();

        assertValidationError(response, "formFile");
    }

    @Test
    @AllureId("33352")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Запросить файл с некорректным UUID")
    @Description("Проверить, что при запросе файла с некорректным UUID сервис возвращает ошибку 400 Bad Request")
    void returnBadRequestWhenFileIdIsInvalid(@TestDir Path dir) {
        Path file = TestFileFactory.txt(dir, "test", "Тест загрузки файла в хранилище");

        ErrorResponse response = uploadFile()
                .toStorage("S3")
                .withFileId("not-uuid")
                .withFile(file)
                .expectStatus(400)
                .executeExpectError();

        assertFieldErrorContains(
                response,
                "fileId",
                "not valid"
        );
    }

    @Test
    @AllureId("33351")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Запросить файл по несуществующему UUID")
    @Description("Проверить, что при запросе файла по несуществующему UUID сервис возвращает ошибку 404 Not Found")
    void returnNotFoundWhenFileDoesNotExist() {
        String fileId = UUID.randomUUID().toString();

        Response response = getFileFromStorage(fileId);

        FilestorageResponseAssertions.assertThat(response)
                .fileNotFound()
                .assertAll();
    }

    @Test
    @AllureId("34140")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @Comment(description = "API возвращает 500 Internal Server Error вместо 409 Conflict при повторной загрузке файла с существующим fileId.",
            issue = "https://itpm.mos.ru/browse/CDP-2626"
    )
    @DisplayName("Загрузить файл с уже существующим UUID")
    @Description("Проверить, что при загрузке файла с уже существующим UUID сервис возвращает ошибку")
    void shouldReturnConflictWhenFileIdAlreadyExists(@TestDir Path dir) {
        String duplicatedFileId = randomUUID().toString();

        Path firstFile = TestFileFactory.txt(dir, "firstFile", "Тест загрузки файла в хранилище");
        Path twoFile = TestFileFactory.txt(dir, "twoFile", "Тест загрузки файла в хранилище");

        FileUploadResult firstUpload = uploadFile()
                .toStorage("S3")
                .withFileId(duplicatedFileId)
                .withFile(firstFile)
                .expectStatus(200)
                .execute();

        markFileForCleanup(firstUpload.getFileId());

        Response response = uploadFile()
                .toStorage("S3")
                .withFileId(duplicatedFileId)
                .withFile(twoFile)
                .expectStatus(409)
                .executeExpectErrorResponse();
    }

    @Test
    @Component("Загрузка файлов")
    @AllureId("34147")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Запросить ранее загруженный файл по UUID")
    @Description("Проверить, что сервис возвращает файл по UUID")
    void getUploadedFileByUuid(@TestDir Path dir) {
        String content = "Download file";

        Path file = TestFileFactory.txt(dir, "test", content);

        FileUploadResult uploadResult = uploadFile()
                .toStorage("S3")
                .withFile(file)
                .expectStatus(200)
                .execute();

        markFileForCleanup(uploadResult.getFileId());

        Response response = getFileFromStorage(uploadResult.getFileId());

        FilestorageResponseAssertions.assertThat(response)
                .hasStatusCode(200)
                .hasContentType("text/plain")
                .hasContentDispositionFileName("test.txt")
                .hasBody(content)
                .assertAll();
    }

    @Test
    @Component("Удаление файла")
    @AllureId("34145")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Удалить ранее загруженный файл по UUID")
    @Description("Проверить, что сервис успешно удаляет файл по UUID")
    void deleteUploadedFileByUuid(@TestDir Path dir) {
        Path file = TestFileFactory.txt(dir, "test", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResult = uploadFile()
                .toStorage("S3")
                .withFile(file)
                .expectStatus(200)
                .execute();

        Response response = removeFileFromStorage(uploadResult.getFileId());

        FilestorageResponseAssertions.assertThat(response)
                .deleted()
                .assertAll();
    }

    @Test
    @Component("Удаление файла")
    @AllureId("34143")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Запросить ранее удаленный файл")
    @Description("Проверить, что при запросе ранее удаленного файла сервис возвращает ошибку")
    void shouldReturnNotFoundAfterDelete(@TestDir Path dir) {
        Path file = TestFileFactory.txt(dir, "test", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResult = uploadFile()
                .toStorage("S3")
                .withFile(file)
                .expectStatus(200)
                .execute();

        Response deleteResponse = removeFileFromStorage(uploadResult.getFileId());

        FilestorageResponseAssertions.assertThat(deleteResponse)
                .deleted()
                .assertAll();

        Response getResponse = getFileFromStorage(uploadResult.getFileId());

        FilestorageResponseAssertions.assertThat(getResponse)
                .fileNotFound()
                .assertAll();
    }

    @Test
    @Component("Загрузка файлов")
    @AllureId("34146")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить пустой файл в файловое хранилище")
    @Description("Проверить загрузку пустого файла в файловое хранилище")
    void uploadEmptyFile(@TestDir Path dir) throws IOException {
        Path file = fileMb(dir, 0, "empty.txt");

        FileUploadResult uploadResult = uploadFile()
                .toStorage("S3")
                .withFile(file)
                .expectStatus(200)
                .execute();

        markFileForCleanup(uploadResult.getFileId());

        FileUploadResultAssertions.assertThat(uploadResult)
                .hasValidStructure()
                .hasFileId()
                .assertAll();
    }

    @Test
    @Component("Загрузка файлов")
    @AllureId("34144")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить файл размером 50 MB в файловое хранилище")
    @Description("Проверить загрузку файла размером 50 MB в файловое хранилище")
    void upload50MbFile(@TestDir Path dir) throws IOException {
        Path file = fileMb(dir, 50, "large.txt");

        FileUploadResult uploadResult = uploadFile()
                .toStorage("S3")
                .withFile(file)
                .expectStatus(200)
                .execute();

        markFileForCleanup(uploadResult.getFileId());

        FileUploadResultAssertions.assertThat(uploadResult)
                .hasValidStructure()
                .hasFileId()
                .assertAll();
    }
}