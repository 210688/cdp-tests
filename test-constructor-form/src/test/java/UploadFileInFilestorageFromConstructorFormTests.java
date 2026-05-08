import api.model.response.file.ErrorResponse;
import api.steps.constructorForm2.filestorage.FileUploadResultAssertions;
import api.steps.constructorForm2.filestorage.FilestorageResponseAssertions;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.cdp_2.AsServiceUser;
import helpers.junit.annotations.cdp_2.TestDir;
import helpers.junit.annotations.cdp_2.UseTestFiles;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.FileUploadResult;
import org.junit.jupiter.api.*;
import utils.FileDownloadManager;
import utils.TestFileFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.UUID;

import static api.steps.constructorForm2.filestorage.FileUploadDsl.uploadFile;
import static api.steps.constructorForm2.filestorage.FileUploadResultAssertions.assertThat;
import static api.steps.constructorForm2.filestorage.FilestorageErrorAssertions.*;
import static java.util.UUID.randomUUID;
import static steps.ConstructorFormSteps.*;
import static utils.TestFileFactory.pdf;
import static utils.constructorFormUtils.TestFileFactory.fileKb;
import static utils.constructorFormUtils.TestFileFactory.fileMb;

@AsServiceUser
@UseTestFiles
@Epic("SMART")
@Feature("LCS")
@Story("FileStorage")
public class UploadFileInFilestorageFromConstructorFormTests {

    @Test
    @AllureId("33332")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить файл с заданным идентификатором в S3 хранилище")
    @Description("Проверить, что файл с заданным id успешно загружается в хранилище S3")
    void shouldAddFileWithCustomIdToS3Storage(@TestDir Path dir) throws IOException {

        String expectedFileId = randomUUID().toString();

        Path file = fileMb(dir, 1, "tmp");

        FileUploadResult uploadResult = uploadFile()
                .toStorage("S3")
                .withFileId(expectedFileId)
                .withFile(file)
                .expectStatus(200)
                .execute();

        FileUploadResultAssertions.assertThat(uploadResult)
                .hasValidStructure()
                .hasFileId(expectedFileId)
                .assertAll();

        String fileId = uploadResult.getFileId();

        Response getResponse = getFileFromStorage(fileId);

        FilestorageResponseAssertions.assertThat(getResponse)
                .fileExists(fileId)
                .assertAll();

        Response deleteResponse = removeFileFromStorage(fileId);

        FilestorageResponseAssertions.assertThat(deleteResponse)
                .deleted()
                .assertAll();

        Response afterDelete = getFileFromStorage(fileId);

        FilestorageResponseAssertions.assertThat(afterDelete)
                .fileNotFound()
                .assertAll();
    }

    @Test
    @AllureId("33354")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить файл с заданным идентификатором в хранилище по умолчанию")
    @Description("Проверить, что файл с заданным id успешно загружается в файловое хранилище по умолчанию.")
    void uploadFileWithIdShouldSucceed (@TestDir Path dir) throws IOException {
        String expectedFileId  = randomUUID().toString();

        Path file = fileMb(dir, 1, "tmp");

        FileUploadResult uploadResult = uploadFile()
                .withFileId(expectedFileId)
                .withFile(file)
                .expectStatus(200)
                .execute();

        FileUploadResultAssertions.assertThat(uploadResult)
                .hasValidStructure()
                .hasFileId(expectedFileId)
                .assertAll();

        String actualFileId = uploadResult.getFileId();

        Response getResponse = getFileFromStorage(actualFileId);

        FilestorageResponseAssertions.assertThat(getResponse)
                .fileExists(actualFileId)
                .assertAll();

        Response deleteResponse = removeFileFromStorage(actualFileId );

        FilestorageResponseAssertions.assertThat(deleteResponse)
                .deleted()
                .assertAll();

        Response afterDelete = getFileFromStorage(actualFileId);

        FilestorageResponseAssertions.assertThat(afterDelete)
                .fileNotFound()
                .assertAll();
    }

    @Test
    @AllureId("31124")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузка файла в хранилище Db")
    @Description("Проверить, что файл успешно загружается в хранилище Db и возвращается статус 200")
    void shouldUploadFileToDbStorage(@TestDir Path dir) throws IOException {

        Path file = fileMb(dir, 1, "tmp");

        FileUploadResult uploadResponse = uploadFile()
                .toStorage("Db")
                .withFile(file)
                .expectStatus(200)
                .execute();

        FileUploadResultAssertions.assertThat(uploadResponse)
                .hasValidStructure()
                .assertAll();

        String fileId = uploadResponse.getFileId();

        Response getResponse = getFileFromStorage(fileId);

        FilestorageResponseAssertions.assertThat(getResponse)
                .fileExists(fileId)
                .assertAll();

        Response deleteResponse = removeFileFromStorage(fileId);

        FilestorageResponseAssertions.assertThat(deleteResponse)
                .deleted()
                .assertAll();

        Response afterDelete = getFileFromStorage(fileId);

        FilestorageResponseAssertions.assertThat(afterDelete)
                .fileNotFound()
                .assertAll();
    }

    @Test
    @AllureId("31121")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить файл в локальное хранилище")
    @Description("Проверить, что файл успешно загружается в локальное хранилище и возвращается статус 200")
    void shouldUploadFileToLocalStorage(@TestDir Path dir) throws IOException {

        Path file = fileMb(dir, 1, "tmp");

        FileUploadResult uploadResponse = uploadFile()
                .toStorage("local")
                .withFile(file)
                .expectStatus(200)
                .execute();

        FileUploadResultAssertions.assertThat(uploadResponse)
                .hasValidStructure()
                .assertAll();

        String fileId = uploadResponse.getFileId();

        Response getResponse = getFileFromStorage(fileId);

        FilestorageResponseAssertions.assertThat(getResponse)
                .fileExists(fileId)
                .assertAll();

        Response deleteResponse = removeFileFromStorage(fileId);

        FilestorageResponseAssertions.assertThat(deleteResponse)
                .deleted()
                .assertAll();

        Response afterDelete = getFileFromStorage(fileId);

        FilestorageResponseAssertions.assertThat(afterDelete)
                .fileNotFound()
                .assertAll();
    }

    @Test
    @AllureId("31123")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить файл в хранилище S3")
    @Description("Проверить, что файл успешно загружается в хранилище S3 и возвращается статус 200")
    void shouldUploadFileToS3Storage(@TestDir Path dir) throws IOException {

        Path file = fileMb(dir, 1, "tmp");

        FileUploadResult uploadResponse = uploadFile()
                .toStorage("S3")
                .withFile(file)
                .expectStatus(200)
                .execute();

        FileUploadResultAssertions.assertThat(uploadResponse)
                .hasValidStructure()
                .assertAll();

        String fileId = uploadResponse.getFileId();

        Response getResponse = getFileFromStorage(fileId);

        FilestorageResponseAssertions.assertThat(getResponse)
                .fileExists(fileId)
                .assertAll();

        Response deleteResponse = removeFileFromStorage(fileId);

        FilestorageResponseAssertions.assertThat(deleteResponse)
                .deleted()
                .assertAll();

        Response afterDelete = getFileFromStorage(fileId);

        FilestorageResponseAssertions.assertThat(afterDelete)
                .fileNotFound()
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
    void shouldUploadFileToNginxStorage(@TestDir Path dir) throws IOException {

        Path file = fileMb(dir, 1, "tmp");

        FileUploadResult uploadResponse = uploadFile()
                .toStorage("nginx")
                .withFile(file)
                .expectStatus(200)
                .execute();

        FileUploadResultAssertions.assertThat(uploadResponse)
                .hasValidStructure()
                .assertAll();

        String fileId = uploadResponse.getFileId();

        Response getResponse = getFileFromStorage(fileId);

        FilestorageResponseAssertions.assertThat(getResponse)
                .fileExists(fileId)
                .assertAll();

        Response deleteResponse = removeFileFromStorage(fileId);

        FilestorageResponseAssertions.assertThat(deleteResponse)
                .deleted()
                .assertAll();

        Response afterDelete = getFileFromStorage(fileId);

        FilestorageResponseAssertions.assertThat(afterDelete)
                .fileNotFound()
                .assertAll();
    }

    @Test
    @Component("Скачивание файла")
    @AllureId("21854")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Скачать JPG-файл из локального хранилища")
    @Description("Проверить, что JPG-файл успешно скачивается из локального хранилища, удаляется и становится недоступен")
    void shouldDownloadJpgFileFromLocalStorage(@TestDir Path dir) throws IOException {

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

        try {
            Response downloadResponse = getFileFromStorage(fileId);

            FileDownloadManager downloadManager = new FileDownloadManager(dir);
            downloadManager.downloadAndValidateFileWithExtension(downloadResponse, ".jpg");

            FilestorageResponseAssertions.assertThat(downloadResponse)
                    .fileExists(fileId)
                    .assertAll();
        } finally {
            Response deleteResponse = removeFileFromStorage(fileId);

            FilestorageResponseAssertions.assertThat(deleteResponse)
                    .deleted()
                    .assertAll();

            Response afterDelete = getFileFromStorage(fileId);

            FilestorageResponseAssertions.assertThat(afterDelete)
                    .fileNotFound()
                    .assertAll();
        }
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

        try {
            Response downloadResponse = getFileFromStorage(fileId);

            FileDownloadManager downloadManager = new FileDownloadManager(dir);
            downloadManager.downloadAndValidateFileWithExtension(downloadResponse, ".jpg");

            FilestorageResponseAssertions.assertThat(downloadResponse)
                    .fileExists(fileId)
                    .assertAll();
        } finally {
            Response deleteResponse = removeFileFromStorage(fileId);

            FilestorageResponseAssertions.assertThat(deleteResponse)
                    .deleted()
                    .assertAll();

            Response afterDelete = getFileFromStorage(fileId);

            FilestorageResponseAssertions.assertThat(afterDelete)
                    .fileNotFound()
                    .assertAll();
        }
    }

    @Test
    @AllureId("33330")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Ошибка при добавлении файла с невалидным storageType")
    @Description("Проверить, что при передаче некорректного storageType сервис возвращает ошибку валидации")
    void shouldRejectUploadWithInvalidStorageType(@TestDir Path dir) throws IOException {
        Path file = fileMb(dir, 1, "tmp");

        ErrorResponse errorResponse = uploadFile()
                .toStorage("INVALID")
                .withFile(file)
                .expectStatus(400)
                .executeExpectError();

        assertInvalidStorageType(errorResponse);
    }

    @Test
    @Comment(description = "Фактическое поведение: сервис возвращает 500 Internal Server Error из-за NullReferenceException в AddFileAsync.",
            issue = "   https://itpm.mos.ru/browse/CDP-2418, https://itpm.mos.ru/browse/CDP-2419, "
    )
    @AllureId("33331")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("AddFileWithId без formFile возвращает 400 Bad Request")
    @Description("Проверить, что сервис возвращает 400 Bad Request, если при загрузке файла не передано multipart-поле formFile")
    void shouldReturnBadRequestWhenFormFileIsMissing(@TestDir Path dir) {

        String fileId = randomUUID().toString();

        ErrorResponse error = uploadFile()
                .toStorage("S3")
                .withFileId(fileId)
                .expectStatus(400)
                .executeExpectError();

        assertValidationError(error, "formFile");
    }

    @Test
    @AllureId("33352")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Вернуть 400 при загрузке файла с fileId не в формате UUID")
    @Description("Проверить, что сервис возвращает 400 Bad Request, если fileId не соответствует формату UUID.")
    void uploadFileWithIdWithInvalidFileIdShouldReturnBadRequest(@TestDir Path dir) throws IOException {

        Path file = fileKb(dir, 1, "txt");

        ErrorResponse response = uploadFile()
                .toStorage("S3")
                .withFileId("not-uuid")
                .withFile(file)
                .expectStatus(400)
                .executeExpectError();

        assertInvalidUuidError(response, "fileId", "not valid");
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
}
