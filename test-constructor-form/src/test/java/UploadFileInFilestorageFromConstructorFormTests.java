import helpers.junit.annotations.Component;
import helpers.junit.annotations.cdp_2.ServiceUser;
import helpers.junit.annotations.cdp_2.TestDir;
import helpers.junit.annotations.cdp_2.UseTestFiles;
import io.qameta.allure.*;
import models.constructorForm.FileUploadResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.FileDownloadManager;

import java.io.IOException;
import java.nio.file.Path;

import static api.steps.constructorForm2.filestorage.FilestorageSteps.loadFileInStorage;
import static api.steps.constructorForm2.filestorage.FilestorageSteps.validateUploadResponse;
import static java.lang.System.getProperty;
import static java.nio.file.Paths.get;
import static utils.constructorFormUtils.TestFileFactory.fileMb;

@ServiceUser
@UseTestFiles
public class UploadFileInFilestorageFromConstructorFormTests {
    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "filesForTemp").toString();

    @Test
    @AllureId("31124")
    @Epic("SMART")
    @Feature("LCS")
    @Story("FileStorage")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузка файла в хранилище 'Db' ")
    @Description("Проверить, что файл загружается в хранилище 'Db' ")
    void checkLoadFileInDbStorageTest(@TestDir Path dir) throws IOException {
        Path tmp = fileMb(dir, 1, "tmp");
        FileUploadResult uploadResponse = loadFileInStorage("Db", tmp, 200);
        validateUploadResponse(uploadResponse);
    }

    @Test
    @AllureId("31121")
    @Epic("SMART")
    @Feature("LCS")
    @Story("FileStorage")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузка файла в хранилище 'Local' ")
    @Description("Проверить, что файл загружается в хранилище 'Local' ")
    void checkLoadFileInLocalStorageTest(@TestDir Path dir) throws IOException {
        Path tmp = fileMb(dir, 1, "tmp");
        FileUploadResult uploadResponse = loadFileInStorage("local", tmp, 200);
        validateUploadResponse(uploadResponse);
    }

    @Test
    @AllureId("31123")
    @Epic("SMART")
    @Feature("LCS")
    @Story("FileStorage")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузка файла в хранилище 'S3' ")
    @Description("Проверить, что файл загружается в хранилище 'S3' ")
    void checkLoadFileInS3StorageTest(@TestDir Path dir) throws IOException {
        Path tmp = fileMb(dir, 1, "tmp");
        FileUploadResult uploadResponse = loadFileInStorage("local", tmp, 200);
        validateUploadResponse(uploadResponse);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("FileStorage")
    @Component("Скачивание файла")
    @AllureId("21854")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Скачать файл с расширение .jpg")
    @Description("Проверить, что файл с расширением '.jpg' скачивается")
    public void checkDownloadFileWithExtensionJpg(@TestDir Path dir) throws IOException {
        Path tmp = fileMb(dir, 1, ".jpg");

        FileUploadResult upload = loadFileInStorage("local", tmp, 200);
        validateUploadResponse(upload);

        FileDownloadManager fdm = new FileDownloadManager(dir);
        fdm.downloadSaveAndValidate(fdm.downloadById(upload.getFileId()), ".jpg");
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("FileStorage")
    @Component("Скачивание файла")
    @AllureId("21847")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Скачать файл с расширение .pdf")
    @Description("Проверить, что файл с расширением '.pdf' скачивается")
    public void checkDownloadFileWithExtensionPdf(@TestDir Path dir) throws IOException {
        Path tmp = fileMb(dir, 1, ".pdf");

        FileUploadResult upload = loadFileInStorage("local", tmp, 200);
        validateUploadResponse(upload);

        FileDownloadManager fdm = new FileDownloadManager(dir);
        fdm.downloadSaveAndValidate(fdm.downloadById(upload.getFileId()), ".pdf");
    }

}








