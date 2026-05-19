import api.model.response.file.ErrorResponse;
import api.steps.constructorForm2.filestorage.FileStorageAssertions;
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

import static api.steps.constructorForm2.filestorage.FileGetDsl.getFile;
import static api.steps.constructorForm2.filestorage.FileGetDsl.getFileAsBase64;
import static api.steps.constructorForm2.filestorage.FileStorageAssertions.*;
import static api.steps.constructorForm2.filestorage.FileStorageSettingsDsl.getDefaultStorageType;
import static api.steps.constructorForm2.filestorage.FileUploadDsl.uploadFile;
import static api.steps.constructorForm2.filestorage.FileUploadResultAssertions.assertThat;
import static api.steps.constructorForm2.filestorage.FilestorageErrorAssertions.assertValidationError;
import static java.util.UUID.randomUUID;
import static steps.ConstructorFormSteps.getFileFromStorage;
import static steps.ConstructorFormSteps.removeFileFromStorage;
import static utils.TestFileFactory.pdf;
import static utils.TestFileFactory.txt;
import static utils.constructorFormUtils.TestFileFactory.fileMb;

@Slf4j
@AsServiceUser
@UseTestFiles
@Epic("SMART")
@Feature("LCS")
@Story("FileStorage")
public class FileStorageUploadTests {

    private final List<String> uploadedFileIds = new ArrayList<>();

    @AfterEach
    void cleanUploadedFileIds() {
        for (String fileId : uploadedFileIds) {
            try {
                removeFileFromStorage(fileId);
            } catch (Exception e) {
                log.warn("Failed to remove file with id {}", fileId, e);
            }
        }

        uploadedFileIds.clear();
    }

    @AllureId("34142")
    @Owner("Soldatov")
    @Component("Загрузка файлов")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузка файла в файловое хранилище")
    @Description("Проверить успешную загрузку файла в указанное файловое хранилище")
    @ParameterizedTest(name = "Хранилище: {0}")
    @EnumSource(StorageType.class)
    void shouldAddFileToStorage(StorageType storage, @TestDir Path dir) {
        Path file = txt(dir, "test", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResponse = uploadFile()
                .toStorage(storage.value())
                .withFile(file)
                .expectStatus(200)
                .execute();

        uploadedFileIds.add(uploadResponse.getFileId());

        assertThat(uploadResponse)
                .hasValidStructure()
                .assertAll();
    }

    @Test
    @AllureId("33354")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузка файла с заданным fileId в хранилище по умолчанию")
    @Description("Проверить использование файлового хранилища по умолчанию при загрузке файла с заданным fileId")
    void shouldAddFileWithCustomIdToDefaultStorage(@TestDir Path dir) {
        String expectedFileId = randomUUID().toString();
        Path file = txt(dir, "test", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResponse = uploadFile()
                .withFileId(expectedFileId)
                .withFile(file)
                .expectStatus(200)
                .execute();

        uploadedFileIds.add(uploadResponse.getFileId());

        assertThat(uploadResponse)
                .hasValidStructure()
                .hasFileId(expectedFileId)
                .assertAll();
    }

    @Test
    @AllureId("34141")
    @Owner("Soldatov")
    @Component("Загрузка файлов")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Сервис использует файловое хранилище по умолчанию при отсутствии storageType")
    @Description("Проверить, что сервис использует файловое хранилище по умолчанию при отсутствии storageType")
    void shouldAddFileToDefaultStorage(@TestDir Path dir) {
        Path file = txt(dir, "test", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResponse = uploadFile()
                .withFile(file)
                .expectStatus(200)
                .execute();

        uploadedFileIds.add(uploadResponse.getFileId());

        assertThat(uploadResponse)
                .hasValidStructure()
                .assertAll();
    }

    @Test
    @AllureId("33332")
    @Owner("Soldatov")
    @Component("Загрузка файлов")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Сервис успешно загружает файл с заданным fileId в S3-хранилище")
    @Description("Проверить загрузку файла с заданным fileId в S3-хранилище")
    void shouldAddFileWithCustomIdToS3Storage(@TestDir Path dir) {
        String expectedFileId = randomUUID().toString();
        Path file = txt(dir, "test", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResponse = uploadFile()
                .toStorage("S3")
                .withFileId(expectedFileId)
                .withFile(file)
                .expectStatus(200)
                .execute();

        uploadedFileIds.add(uploadResponse.getFileId());

        assertThat(uploadResponse)
                .hasValidStructure()
                .hasFileId(expectedFileId)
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
    @Description("Проверить, что файл успешно загружается в хранилище Nginx и возвращается статус 200")
    void shouldUploadFileToNginxStorage(@TestDir Path dir) {
        Path file = txt(dir, "test", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResponse = uploadFile()
                .toStorage("nginx")
                .withFile(file)
                .expectStatus(200)
                .execute();

        assertThat(uploadResponse)
                .hasValidStructure()
                .assertAll();

        String fileId = uploadResponse.getFileId();
        uploadedFileIds.add(fileId);
    }

    @Test
    @Component("Скачивание файла")
    @AllureId("21854")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Скачать JPG-файл из локального хранилища")
    @Description("Проверить, что JPG-файл успешно скачивается из локального хранилища, удаляется и становится недоступен")
    void shouldDownloadJpgFileFromLocalStorage(@TestDir Path dir) {
        Path file = TestFileFactory.jpg(dir, "photo");

        FileUploadResult uploadResponse = uploadFile()
                .toStorage("local")
                .withFile(file)
                .expectStatus(200)
                .execute();

        assertThat(uploadResponse)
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
    @DisplayName("Скачать PDF-файл из хранилища S3")
    @Description("Проверить, что PDF-файл успешно скачивается из хранилища S3, удаляется и становится недоступен")
    void shouldDownloadPdfFileFromS3Storage(@TestDir Path dir) throws IOException {
        Path file = pdf(dir, "upload_test", "Тест pdf контента");

        FileUploadResult uploadResponse = uploadFile()
                .toStorage("S3")
                .withFile(file)
                .expectStatus(200)
                .execute();

        assertThat(uploadResponse)
                .hasValidStructure()
                .assertAll();

        String fileId = uploadResponse.getFileId();
        uploadedFileIds.add(fileId);

        Response downloadResponse = getFileFromStorage(fileId);

        FileDownloadManager downloadManager = new FileDownloadManager(dir);
        downloadManager.downloadAndValidate(downloadResponse, ".pdf");
    }


    @Test
    @AllureId("33330")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Сервис возвращает ошибку валидации при передаче некорректного storageType")
    @Description("Проверить обработку некорректного значения storageType")
    void shouldReturnErrorWhenStorageTypeIsInvalid(@TestDir Path dir) {
        Path file = txt(dir, "test", "Тест загрузки файла в хранилище");

        ErrorResponse response = uploadFile()
                .toStorage("INVALID_STORAGE")
                .withFile(file)
                .expectStatus(400)
                .executeExpectError();

        FilestorageErrorAssertions.assertInvalidStorageType(response);
    }

    @Test
    @Comment(description = "Фактическое поведение: сервис возвращает 500 Internal Server Error из-за NullReferenceException в AddFileAsync.",
            issue = "   https://itpm.mos.ru/browse/CDP-2418, https://itpm.mos.ru/browse/CDP-2419, "
    )
    @AllureId("33331")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Вернуть ошибку при загрузке без файла")
    @Description("Проверить, что возвращается ошибка, если при загрузке файла не передано multipart-поле formFile")
    void shouldReturnErrorWhenFileIsMissing(@TestDir Path dir) {
        Path file = txt(dir, "test", "Тест загрузки файла в хранилище");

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
    @DisplayName("Сервис возвращает ошибку Bad Request при передаче некорректного fileId")
    @Description("Проверить, что сервис возвращает 400 Bad Request при передаче невалидного fileId")
    void shouldReturnErrorWhenFileIdIsInvalid(@TestDir Path dir) {
        Path file = txt(dir, "test", "Тест загрузки файла в хранилище");

        ErrorResponse response = uploadFile()
                .toStorage("S3")
                .withFileId("not-uuid")
                .withFile(file)
                .expectStatus(400)
                .executeExpectError();

        FilestorageErrorAssertions.assertInvalidUuidError(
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
    @DisplayName("Запрос несуществующего файла возвращает Not Found")
    @Description("Проверить, что сервис возвращает Not Found при запросе несуществующего файла")
    void shouldReturnNotFoundWhenFileDoesNotExist() {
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
    @DisplayName("Сервис запрещает повторное использование существующего fileId")
    @Description("Проверить, что сервис запрещает загрузку файла с уже существующим fileId и возвращает 409 Conflict")
    void shouldReturnConflictWhenFileIdAlreadyExists(@TestDir Path dir) {
        String duplicatedFileId = randomUUID().toString();

        Path firstFile = txt(dir, "firstFile", "Тест загрузки файла в хранилище");
        Path twoFile = txt(dir, "twoFile", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResponse = uploadFile()
                .toStorage("S3")
                .withFileId(duplicatedFileId)
                .withFile(firstFile)
                .expectStatus(200)
                .execute();

        uploadedFileIds.add(uploadResponse.getFileId());

        Response response = uploadFile()
                .toStorage("S3")
                .withFileId(duplicatedFileId)
                .withFile(twoFile)
                .expectStatus(409)
                .executeExpectErrorResponse();
    }

    @Test
    @Component("Скачивание файла")
    @AllureId("34147")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Сервис возвращает загруженный файл по fileId")
    @Description("Проверить получение загруженного файла по fileId")
    void shouldGetUploadedFile(@TestDir Path dir) {
        String content = "Download file";

        Path file = txt(dir, "test", content);

        FileUploadResult uploadResponse = uploadFile()
                .toStorage("S3")
                .withFile(file)
                .expectStatus(200)
                .execute();

        uploadedFileIds.add(uploadResponse.getFileId());

        Response response = getFileFromStorage(uploadResponse.getFileId());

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
    @DisplayName("Сервис успешно удаляет загруженный файл")
    @Description("Проверить успешное удаление загруженного файла")
    void shouldDeleteUploadedFile(@TestDir Path dir) {
        Path file = txt(
                dir,
                "test",
                "Тест загрузки файла в хранилище"
        );

        FileUploadResult uploadResponse = uploadFile()
                .toStorage("S3")
                .withFile(file)
                .expectStatus(200)
                .execute();

        assertThat(uploadResponse)
                .hasValidStructure()
                .assertAll();

        String fileId = uploadResponse.getFileId();

        Response deleteResponse = removeFileFromStorage(fileId);

        FilestorageResponseAssertions.assertThat(deleteResponse)
                .deleted()
                .assertAll();

        getFile()
                .withFileId(fileId)
                .expectStatus(404)
                .execute();
    }

    @Test
    @Component("Удаление файла")
    @AllureId("34143")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Сервис возвращает Not Found при запросе удаленного файла")
    @Description("Проверить, что сервис возвращает Not Found при попытке получить удаленный файл")
    void shouldReturnNotFoundAfterDelete(@TestDir Path dir) {
        Path file = txt(dir, "test", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResponse = uploadFile()
                .toStorage("S3")
                .withFile(file)
                .expectStatus(200)
                .execute();

        Response deleteResponse = removeFileFromStorage(uploadResponse.getFileId());

        FilestorageResponseAssertions.assertThat(deleteResponse)
                .deleted()
                .assertAll();

        Response getResponse = getFileFromStorage(uploadResponse.getFileId());

        FilestorageResponseAssertions.assertThat(getResponse)
                .fileNotFound()
                .assertAll();
    }

    @Test
    @Component("Загрузка файлов")
    @AllureId("34146")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузка пустого файла")
    @Description("Проверить загрузку пустого файла")
    void shouldUploadEmptyFile(@TestDir Path dir) throws IOException {
        Path file = fileMb(dir, 0, "empty.txt");

        FileUploadResult uploadResponse = uploadFile()
                .toStorage("S3")
                .withFile(file)
                .expectStatus(200)
                .execute();

        uploadedFileIds.add(uploadResponse.getFileId());

        assertThat(uploadResponse)
                .hasValidStructure()
                .hasFileId()
                .assertAll();
    }

    @Test
    @Component("Загрузка файлов")
    @AllureId("34144")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузка файла размером 50 MB")
    @Description("Проверить поведение сервиса при загрузке файла размером 50 MB")
    void shouldUploadLargeFile(@TestDir Path dir) throws IOException {
        Path file = fileMb(dir, 50, "large.txt");

        FileUploadResult uploadResponse = uploadFile()
                .toStorage("S3")
                .withFile(file)
                .expectStatus(200)
                .execute();

        uploadedFileIds.add(uploadResponse.getFileId());

        assertThat(uploadResponse)
                .hasValidStructure()
                .hasFileId()
                .assertAll();
    }

    @Test
    @Component("Обновление файлов")
    @AllureId("34191")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Сервис успешно обновляет файл по fileId")
    @Description("Проверить успешное обновление файла по fileId")
    void shouldUpdateFileById(@TestDir Path dir) throws IOException {
        String expectedFileId = randomUUID().toString();

        Path newFile = TestFileFactory.txt(dir, "original", "Старое содержимое файла");
        Path updatedFile = TestFileFactory.txt(dir, "updateFile", "Новое содержимое файла");

        FileUploadResult uploadResponse = uploadFile()
                .withFileId(expectedFileId)
                .withFile(newFile)
                .expectStatus(200)
                .execute();

        assertThat(uploadResponse)
                .hasValidStructure()
                .hasFileId(expectedFileId)
                .assertAll();

        String fileId = uploadResponse.getFileId();
        uploadedFileIds.add(fileId);

        uploadFile()
                .withFileId(fileId)
                .withFile(updatedFile)
                .expectStatus(200)
                .executeUpdate();

        Response downloadResponse = getFileFromStorage(fileId);

        FileDownloadManager downloadManager = new FileDownloadManager(dir);
        Path downloadedFile = downloadManager.downloadAndValidate(downloadResponse, ".txt");

        FileStorageAssertions.assertTxtContent(downloadedFile, updatedFile);
    }

    @Test
    @Component("Загрузка файлов")
    @AllureId("34190")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Сервис возвращает файл в формате Base64 по fileId")
    @Description("Проверить получение файла в формате Base64 по fileId")
    void shouldGetFileAsBase64(@TestDir Path dir) throws IOException {
        Path file = TestFileFactory.txt(dir, "base64_test", "Тест base64 контента");

        FileUploadResult uploadResponse = uploadFile()
                .withFile(file)
                .expectStatus(200)
                .execute();

        assertThat(uploadResponse)
                .hasValidStructure()
                .assertAll();

        String fileId = uploadResponse.getFileId();
        uploadedFileIds.add(fileId);

        String base64Content = getFileAsBase64()
                .withFileId(fileId)
                .expectStatus(200)
                .executeBase64();
        assertBase64NotBlank(base64Content);
        assertBase64Content(
                base64Content,
                file
        );
    }

    @Test
    @Component("Загрузка файлов")
    @AllureId("34192")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Получение storageType по умолчанию")
    @Description("Проверить, что сервис возвращает storageType по умолчанию")
    void shouldGetDefaultStorageType() {
        String storageType = getDefaultStorageType()
                .expectStatus(200)
                .execute();

        assertDefaultStorageType(storageType);
    }
}