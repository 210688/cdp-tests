import api.model.response.file.ErrorResponse;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.cdp_2.AsServiceUser;
import helpers.junit.annotations.cdp_2.TestDir;
import helpers.junit.annotations.cdp_2.UseTestFiles;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.FileUploadResult;
import org.junit.jupiter.api.*;
import utils.download.FileDownloadManager;
import utils.TestFileFactory;

import java.io.IOException;
import java.nio.file.Path;

import static api.steps.constructorForm2.filestorage.FilestorageSteps.*;
import static api.steps.constructorForm2.filestorage.UploadAssertions.assertThat;
import static java.util.UUID.randomUUID;
import static steps.ConstructorFormSteps.getFileFromStorage;
import static steps.ConstructorFormSteps.removeFileInStorage;
import static utils.TestFileFactory.pdf;
import static utils.constructorFormUtils.TestFileFactory.fileMb;

@AsServiceUser
@UseTestFiles
@Epic("SMART")
@Feature("LCS")
@Story("FileStorage")
public class UploadFileInFilestorageFromConstructorFormTests {

    @Test
    @AllureId("31124")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить файл в хранилище 'Db'")
    @Description("Проверить загрузку файла в хранилище 'Db'")
    void checkLoadFileInDbStorageTest(@TestDir Path dir) throws IOException {
        Path tmp = fileMb(dir, 1, "tmp");
        FileUploadResult uploadResponse = loadFileInStorage("Db", tmp, 200);

        assertThat(uploadResponse)
                .isValid()
                .all();
    }

    @Test
    @AllureId("31121")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить файл в хранилище 'Local'")
    @Description("Проверить загрузку файла в хранилище 'Local' ")
    void checkLoadFileInLocalStorageTest(@TestDir Path dir) throws IOException {
        Path tmp = fileMb(dir, 1, "tmp");
        FileUploadResult uploadResponse = loadFileInStorage("local", tmp, 200);

        assertThat(uploadResponse)
                .isValid()
                .all();
    }

    @Test
    @AllureId("31123")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить файл в хранилище S3")
    @Description("Проверить загрузку файла в хранилище S3")
    void checkLoadFileInS3StorageTest(@TestDir Path dir) throws IOException {
        Path tmp = fileMb(dir, 1, "tmp");
        FileUploadResult uploadResponse = loadFileInStorage("S3", tmp, 200);

        assertThat(uploadResponse)
                .isValid()
                .all();
    }
    //TODO методы УДАЛЕНИЯ

    @Test
    @AllureId("31122")
    @Epic("SMART")
    @Feature("LCS")
    @Story("FileStorage")
    @Component("Загрузка файлов")
    @Comment(description = "Не актуально")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавление файла в хранилище 'Nginx' ")
    @Description("Загрузка, что файл загружается в хранилище 'Nginx' ")
    void checkLoadFileInNginxStorageTest(@TestDir Path dir) throws IOException {
        Path tmp = fileMb(dir, 1, "tmp");
        FileUploadResult uploadResponse = loadFileInStorage("nginx", tmp, 200);

        assertThat(uploadResponse)
                .isValid()
                .all();
    }
    //TODO Перенести в параметризированый тест после принятия мерджа !20

    @Test
    @Component("Скачивание файла")
    @AllureId("21854")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Скачать файл с расширение '.jpg' из хранилища local")
    @Description("Проверить, что файл с расширением '.jpg' скачивается из файлового хранилища local")
    public void checkDownloadFileInLocalStorageTest(@TestDir Path dir) throws IOException {
        Path jpg = TestFileFactory.jpg(dir, "photo");

        FileUploadResult uploadResponse = loadFileInStorage("local", jpg, 200);
        String fileId = uploadResponse.getFileId();

        assertFileUploaded(uploadResponse);

        FileDownloadManager fileDownloadManager = new FileDownloadManager(dir);
        Response response = getFileFromStorage(fileId, 200);

        fileDownloadManager.downloadAndValidate(response, ".jpg");

        removeFileInStorage(fileId, 200);
        getFileFromStorage(fileId, 404);
    }

    @Test
    @Component("Скачивание файла")
    @AllureId("33960")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Скачать файл с расширение '.pdf' из хранилища S3")
    @Description("Проверить, что файл с расширением '.pdf' скачивается из файлового хранилища S3")
    public void checkDownloadFileInS3StorageTest(@TestDir Path dir) throws IOException {
        Path pdf = pdf(dir, "upload_test", "Тест pdf контента");

        FileUploadResult uploadResponse = loadFileInStorage("S3", pdf, 200);
        String fileId = uploadResponse.getFileId();

        assertFileUploaded(uploadResponse);

        FileDownloadManager fileDownloadManager = new FileDownloadManager(dir);
        Response response = getFileFromStorage(fileId, 200);

        fileDownloadManager.downloadAndValidate(response, ".pdf");

        removeFileInStorage(fileId, 200);
        getFileFromStorage(fileId, 404);
    }


    @Test
    @AllureId("33332")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавление файла с заданием его идентификатора")
    @Description("Проверить, что файл c заданным id загружается в хранилище")
    void checkAddFileWithId(@TestDir Path dir) throws IOException {
        String uuid = randomUUID().toString();
        Path tmp = fileMb(dir, 1, "tmp");
        FileUploadResult uploadResult = addFileWithId("S3",
                uuid,
                tmp,
                200
        );

        assertThat(uploadResult)
                .isValid()
                .all();
    }

    @Test
    @AllureId("33330")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Ошибка при добавлении файла с невалидным storageType")
    @Description("Проверить, что при передаче некорректного storageType сервис возвращает ошибку валидации")
    void uploadFileInvalidStorageType(@TestDir Path dir) throws IOException {
        Path tmp = fileMb(dir, 1, "tmp");
        ErrorResponse errorResponse = loadFileInStorageInvalid("INVALID", tmp, 400);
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
    @DisplayName("AddFileWithId без formFile должен возвращать 400 Bad Request")
    @Description("Проверить, что сервис возвращает 400 Bad Request, если при загрузке файла не передано multipart-поле formFile")
    void addFileWithIdWithoutFormFileShouldReturnBadRequest() {
        String fileId = randomUUID().toString();
        ErrorResponse error = loadFileWithIdWithoutFile("S3",
                fileId,
                "test.txt",
                400
        );

        assertValidationError(error, "formFile");
    }
}

