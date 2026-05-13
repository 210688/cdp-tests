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
    @DisplayName("Загрузить файл в хранилище")
    @Description("Проверить успешную загрузку файла в указанное хранилище")
    @ParameterizedTest(name = "Хранилище: {0}")
    @EnumSource(StorageType.class)
    void shouldAddFileToStorage(StorageType storage, @TestDir Path dir) {
        Path file = TestFileFactory.txt(dir, "test", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResult = uploadFile()
                .toStorage(storage.value())
                .withFile(file)
                .expectStatus(200)
                .execute();

        uploadedFileIds.add(uploadResult.getFileId());

        FileUploadResultAssertions.assertThat(uploadResult)
                .hasValidStructure()
                .assertAll();
    }

    @Test
    @AllureId("33354")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить файл в дефолтное хранилище с заданным fileId")
    @Description("Проверить, что файл с заданным fileId загружен в дефолтное хранилище")
    void shouldAddFileWithCustomIdToDefaultStorage(@TestDir Path dir) {
        String expectedFileId = randomUUID().toString();
        Path file = TestFileFactory.txt(dir, "test", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResult = uploadFile()
                .withFileId(expectedFileId)
                .withFile(file)
                .expectStatus(200)
                .execute();

        uploadedFileIds.add(uploadResult.getFileId());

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
    @DisplayName("Загрузить файл в дефолтное хранилище")
    @Description("Проверить, что файл загружен в дефолтное хранилище")
    void shouldAddFileToDefaultStorage(@TestDir Path dir) {
        Path file = TestFileFactory.txt(dir, "test", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResult = uploadFile()
                .withFile(file)
                .expectStatus(200)
                .execute();

        uploadedFileIds.add(uploadResult.getFileId());

        FileUploadResultAssertions.assertThat(uploadResult)
                .hasValidStructure()
                .assertAll();
    }

    @Test
    @AllureId("33332")
    @Owner("Soldatov")
    @Component("Загрузка файлов")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить файл в S3 с заданным fileId")
    @Description("Проверить, что файл с заданным fileId загружен в S3")
    void shouldAddFileWithCustomIdToS3Storage(@TestDir Path dir) {
        String expectedFileId = randomUUID().toString();
        Path file = TestFileFactory.txt(dir, "test", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResult = uploadFile()
                .toStorage("S3")
                .withFileId(expectedFileId)
                .withFile(file)
                .expectStatus(200)
                .execute();

        uploadedFileIds.add(uploadResult.getFileId());

        FileUploadResultAssertions.assertThat(uploadResult)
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
        Path file = TestFileFactory.txt(dir, "test", "Тест загрузки файла в хранилище");

        FileUploadResult uploadResult = uploadFile()
                .toStorage("nginx")
                .withFile(file)
                .expectStatus(200)
                .execute();

        FileUploadResultAssertions.assertThat(uploadResult)
                .hasValidStructure()
                .assertAll();

        uploadedFileIds.add(uploadResult.getFileId());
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

        FileUploadResultAssertions.assertThat(uploadResponse)
                .hasValidStructure()
                .assertAll();

        String fileId = uploadResponse.getFileId();
        uploadedFileIds.add(fileId);

        Response downloadResponse = getFileFromStorage(fileId);

        FileDownloadManager downloadManager = new FileDownloadManager(dir);
        downloadManager.downloadAndValidateFileWithExtension(downloadResponse, ".jpg");

        FilestorageResponseAssertions.assertThat(downloadResponse)
                .fileExists(fileId)
                .assertAll();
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

        FileUploadResultAssertions.assertThat(uploadResponse)
                .hasValidStructure()
                .assertAll();

        String fileId = uploadResponse.getFileId();
        uploadedFileIds.add(fileId);

        Response downloadResponse = getFileFromStorage(fileId);

        FileDownloadManager downloadManager = new FileDownloadManager(dir);
        downloadManager.downloadAndValidateFileWithExtension(downloadResponse, ".pdf");

        FilestorageResponseAssertions.assertThat(downloadResponse)
                .fileExists(fileId)
                .assertAll();
    }


    @Test
    @AllureId("33330")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Вернуть ошибку при не валидном storageType")
    @Description("Проверить, что некорректном storageType возвращается ошибка валидации")
    void shouldReturnErrorWhenStorageTypeIsInvalid(@TestDir Path dir) {
        Path file = TestFileFactory.txt(dir, "test", "Тест загрузки файла в хранилище");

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
    @DisplayName("Вернуть ошибку при не валидном fileId")
    @Description("Проверить, что возвращается ошибка если передан невалидный fileId")
    void shouldReturnErrorWhenFileIdIsInvalid(@TestDir Path dir) {
        Path file = TestFileFactory.txt(dir, "test", "Тест загрузки файла в хранилище");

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
    @DisplayName("Вернуть 404 для несуществующего файла")
    @Description("Проверить, что сервис возвращает 404 Not Found при запросе несуществующего файла")
    void getFileWithUnknownIdShouldReturnNotFound() {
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
    @DisplayName("Вернуть 409 при повторной загрузке файла с существующим fileId")
    @Description("Сервис должен вернуть 409 Conflict, если файл с указанным fileId уже существует")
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

        uploadedFileIds.add(firstUpload.getFileId());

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
    @DisplayName("Получить загруженный файл")
    @Description("Проверить, что загруженный файл доступен для получения из хранилища")
    void shouldGetUploadedFile(@TestDir Path dir) {
        String content = "Download file";

        Path file = TestFileFactory.txt(dir, "test", content);

        FileUploadResult uploadResult = uploadFile()
                .toStorage("S3")
                .withFile(file)
                .expectStatus(200)
                .execute();

        uploadedFileIds.add(uploadResult.getFileId());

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
    @DisplayName("Удалить загруженный файл")
    @Description("Проверить успешное удаление ранее загруженного файла из хранилища")
    void shouldDeleteUploadedFile(@TestDir Path dir) {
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
    @DisplayName("Вернуть 404 после удаления файла")
    @Description("Проверить недоступность файла после его удаления")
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
    @DisplayName("Загрузить пустой файл")
    @Description("Проверить успешную загрузку файла с пустым содержимым")
    void shouldUploadEmptyFile(@TestDir Path dir) throws IOException {
        Path file = fileMb(dir, 0, "empty.txt");

        FileUploadResult uploadResult = uploadFile()
                .toStorage("S3")
                .withFile(file)
                .expectStatus(200)
                .execute();

        uploadedFileIds.add(uploadResult.getFileId());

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
    @DisplayName("Загрузить большой файл")
    @Description("Проверить успешную загрузку файла большого размера")
    void shouldUploadLargeFile(@TestDir Path dir) throws IOException {
        Path file = fileMb(dir, 50, "large.txt");

        FileUploadResult uploadResult = uploadFile()
                .toStorage("S3")
                .withFile(file)
                .expectStatus(200)
                .execute();

        uploadedFileIds.add(uploadResult.getFileId());

        FileUploadResultAssertions.assertThat(uploadResult)
                .hasValidStructure()
                .hasFileId()
                .assertAll();
    }
}