import api.steps.constructorForm2.filestorage.FileTusUploadResponseAssertions;
import api.steps.constructorForm2.filestorage.FileUploadStatusAssertions;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.Modules;
import helpers.junit.annotations.cdp_2.AsServiceUser;
import helpers.junit.annotations.cdp_2.TestDir;
import helpers.junit.annotations.cdp_2.UseTestFiles;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.FileUploadResult;
import models.constructorForm.TusFileUploadResult;
import org.junit.jupiter.api.*;
import utils.download.FileDownloadManager;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;

import static api.steps.constructorForm2.filestorage.FileDeleteDsl.deleteFile;
import static api.steps.constructorForm2.filestorage.FileGetDsl.getFile;
import static api.steps.constructorForm2.filestorage.FileStorageAssertions.assertTxtContent;
import static api.steps.constructorForm2.filestorage.FileTusUploadDsl.uploadFileWithTus;
import static api.steps.constructorForm2.filestorage.FileUploadResultAssertions.assertThat;
import static api.steps.constructorForm2.filestorage.FileUploadStatusAssertions.assertThat;
import static api.steps.constructorForm2.filestorage.FileUploadStatusDsl.getUploadStatus;
import static java.time.Duration.ofSeconds;
import static utils.TestFileFactory.txt;

@AsServiceUser
@UseTestFiles
@Epic("SMART")
@Feature("LCS")
@Story("FileStorage")
public class FileStorageTusTests {

    private String fileIdForCleanup;

    @AfterEach
    void removeUploadedFile() {
        if (fileIdForCleanup != null) {
            deleteFile()
                    .withFileId(fileIdForCleanup)
                    .expectStatus(200)
                    .execute();
        }
    }

    @Test
    @Owner("Soldatov")
    @Component("TUS")
    @Modules("Загрузка файла")
    @AllureId("34307")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("lcs"), @Tag("cdpmain")})
    @DisplayName("Загрузить файл через TUS в хранилище по умолчанию")
    @Description("Проверить успешную TUS-загрузку файла в хранилище по умолчанию")
    void shouldAddFileWithTusWithDefaultStorageType(@TestDir Path dir) throws IOException {
        Path file = txt(dir, "tus_upload", "Тест загрузки файла через TUS");

        TusFileUploadResult tusUploadResult = uploadFileWithTus()
                .withFile(file)
                .expectCreateStatus(201)
                .expectPatchStatus(204)
                .expectFinalizeStatus(200)
                .execute();

        FileUploadResult uploadResult = tusUploadResult.fileUploadResult();
        fileIdForCleanup = uploadResult.getFileId();

        assertThat(uploadResult)
                .hasValidStructure()
                .assertAll();

        Response uploadStatusResponse = getUploadStatus()
                .withFileGuid(uploadResult.getFileId())
                .expectStatus(200)
                .executeUntilStatus("Success", ofSeconds(30));

        assertThat(uploadStatusResponse)
                .isSuccess()
                .assertAll();
    }

    @Test
    @Owner("Soldatov")
    @Component("TUS")
    @Modules("Скачивание файла")
    @AllureId("34312")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("lcs"), @Tag("cdpmain")})
    @DisplayName("Скачать файл, загруженный через TUS")
    @Description("Проверить скачивание файла после успешной TUS-загрузки")
    void shouldDownloadFileUploadedWithTus(@TestDir Path dir) throws IOException {
        Path sourceFile = txt(dir, "tus_download", "Тест скачивания файла через TUS");

        TusFileUploadResult tusUploadResult = uploadFileWithTus()
                .withFile(sourceFile)
                .expectCreateStatus(201)
                .expectPatchStatus(204)
                .expectFinalizeStatus(200)
                .execute();

        FileUploadResult uploadResult = tusUploadResult.fileUploadResult();
        fileIdForCleanup = uploadResult.getFileId();

        Response uploadStatusResponse = getUploadStatus()
                .withFileGuid(uploadResult.getFileId())
                .expectStatus(200)
                .executeUntilStatus("Success", Duration.ofSeconds(30));

        FileUploadStatusAssertions.assertThat(uploadStatusResponse)
                .isSuccess()
                .assertAll();

        Response downloadResponse = getFile()
                .withFileId(uploadResult.getFileId())
                .expectStatus(200)
                .execute();

        FileDownloadManager downloadManager = new FileDownloadManager(dir.resolve("downloaded"));
        Path downloadedFile = downloadManager.downloadAndValidate(downloadResponse, ".txt");

        assertTxtContent(downloadedFile, sourceFile);
    }

    @Test
    @AllureId("34315")
    @Owner("Soldatov")
    @Component("Загрузка файлов")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("lcs"), @Tag("cdpmain")})
    @DisplayName("Загрузить файл через TUS частями")
    @Description("Проверить загрузку файла несколькими PATCH-запросами через TUS")
    void shouldAddFileWithTusInChunks(@TestDir Path dir) throws IOException {
        Path file = txt(
                dir,
                "tus_chunks",
                "Тест загрузки файла через TUS несколькими частями"
        );

        TusFileUploadResult tusUploadResult = uploadFileWithTus()
                .withFile(file)
                .withChunkSizeBytes(10)
                .expectCreateStatus(201)
                .expectPatchStatus(204)
                .expectFinalizeStatus(200)
                .execute();

        FileUploadResult uploadResult = tusUploadResult.fileUploadResult();
        fileIdForCleanup = uploadResult.getFileId();

        assertThat(uploadResult)
                .hasValidStructure()
                .assertAll();

    }

    @Test
    @AllureId("34314")
    @Owner("Soldatov")
    @Component("Загрузка файлов")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("lcs"), @Tag("cdpmain")})
    @DisplayName("Не финализировать неполную TUS-загрузку")
    @Description("Проверить ответ сервиса при финализации файла, переданного через TUS не полностью")
    void shouldNotFinalizeIncompleteTusUpload(@TestDir Path dir) throws IOException {
        Path file = txt(
                dir,
                "incomplete_tus_upload",
                "Файл для проверки неполной TUS-загрузки"
        );

        Response finalizeResponse = uploadFileWithTus()
                .withFile(file)
                .expectCreateStatus(201)
                .expectPatchStatus(204)
                .executeWithIncompleteUpload(10);

        FileTusUploadResponseAssertions.assertThat(finalizeResponse)
                .incompleteUploadError()
                .assertAll();
    }
}

