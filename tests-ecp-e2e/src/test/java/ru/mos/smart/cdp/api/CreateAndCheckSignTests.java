package ru.mos.smart.cdp.api;

import api.steps.cdp.fileStore.FileStoreSteps;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.filestore.Documents;
import models.cdp.filestore.FileFolderData;
import models.cdp.filestore.sign.ExpectedCertData;
import models.cdp.filestore.sign.attributes.SignAttrResponseItem;
import models.cdp.filestore.sign.infoForSign.SignAttrResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.slf4j.Logger;
import utils.download.FileDownloadManager;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import static api.steps.cdp.fileStore.CheckSignFilesAttributes.*;
import static api.steps.cdp.fileStore.FileStoreSteps.*;
import static data.enums.FilestoreDataForDifferentEnvironments.getIdValue;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.filestore.FileStoreHelper.*;
import static java.lang.System.getProperty;
import static java.nio.file.Paths.get;
import static org.apache.http.HttpStatus.SC_NO_CONTENT;
import static org.apache.http.HttpStatus.SC_OK;
import static org.slf4j.LoggerFactory.getLogger;
import static utils.FileUtils.readStringFromFile;
import static utils.SoftAssertUtils.assertAll;

@Epic("OASI")
@Feature("CDP")
@Story("FILESTORE")
public class CreateAndCheckSignTests {
    final Logger log = getLogger(CreateAndCheckSignTests.class);
    final String SYSTEM_CODE = "AUTOTEST";
    final String DOC_TYPE_ID = "default";
    final String DOCUMENT_NAME = "test_create_sign.pdf";
    final String FILE_NAME = "download.sig";
    final String SIGN_PATH = "src/test/resources/filesForTest/filestore/sign/test_krlb.sig";
    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "filesForTemp").toString();
    final String PDF_PATH = "src/test/resources/filesForTest/filestore/sign/test_create_sign.pdf";

    @Test
    @AllureId("20271")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("cdp"), @Tag("filestore"), @Tag("platform"), @Tag("stage"), @Tag("preprod"), @Tag("prod")})
    @DisplayName("Сохранить ЭП")
    @Description("Проверить, что сохраняется ЭП")
    void checkSaveSign() throws IOException {
        File signatureFile = new File(SIGN_PATH);

        FileFolderData fileData = setFileIdRequestData(
                getIdValue("SAVE_SIGN"),
                SYSTEM_CODE
        );

        ExpectedCertData expectedCertData = readExpectedCertDataFromResources(
                readStringFromFile(getDocumentValue("SAVE_SIGN"))
        );

        SignAttrResponseItem actualResponse = saveSignature(
                fileData,
                signatureFile,
                SC_OK
        );

        assertSignatureCertificateInResponse(actualResponse, expectedCertData);

        assertAll();

        SignAttrResponseItem deleteResponse = deleteAllSignFile(fileData, SC_OK);

        checkSignatureList(deleteResponse);
    }

    @Test
    @AllureId("20260")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("cdp"), @Tag("filestore"), @Tag("platform"), @Tag("stage"), @Tag("preprod"), @Tag("prod")})
    @DisplayName("Создать подпись")
    @Description("Проверить, что создаётся подпись")
    void checkCreateSignFile() throws IOException {
        File signature = new File(SIGN_PATH);

        FileFolderData fileData = setFileIdRequestData(
                getIdValue("CREATE_SIGN_FILE"),
                SYSTEM_CODE
        );

        SignAttrResponseItem actualResponse = createSign(fileData, signature, SC_OK);

        String expectedJsonFilePath = readStringFromFile(
                getDocumentValue("CREATE_SIGN_ATTRIBUTES")
        );

        ExpectedCertData expectedCertData =
                readExpectedCertDataFromResources(expectedJsonFilePath);

        assertSignatureCertificateInResponse(actualResponse, expectedCertData);

        assertAll();

        SignAttrResponseItem deleteResponse = deleteAllSignFile(fileData, SC_OK);

        checkSignatureList(deleteResponse);
    }


    @Test
    @AllureId("20254")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("cdp"), @Tag("filestore"), @Tag("platform"), @Tag("stage"), @Tag("preprod"), @Tag("prod")})
    @DisplayName("Удалить все ЭП файла")
    @Description("Проверить, что в ответе отображается описание файла без ЭП")
    void checkTheFileIsNotSign() {
        File signature = new File(SIGN_PATH);

        FileFolderData fileData = setFileIdRequestData(
                getIdValue("CREATE_SIGN_FILE"),
                SYSTEM_CODE
        );

        createSign(fileData, signature, SC_OK);

        SignAttrResponseItem deleteResponse = deleteAllSignFile(fileData, SC_OK);

        checkSignatureList(deleteResponse);
    }

    @Test
    @AllureId("20269")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("cdp"), @Tag("filestore"), @Tag("platform"), @Tag("stage"), @Tag("preprod"), @Tag("prod")})
    @DisplayName("Проверить список ЭП файла")
    @Description("Проверить, что получаем список ЭП файла")
    void checkListSignFile() throws IOException {
        FileFolderData fileData = setFileIdRequestData(
                getIdValue("LIST_SIGN_FILE"),
                SYSTEM_CODE
        );

        String expectedJsonFilePath = readStringFromFile(
                getDocumentValue("LIST_SIGN_ATTRIBUTES")
        );

        Response actualResponse = getListSignFiles(fileData, SC_OK);

        checkFileSignatureResponse(actualResponse, expectedJsonFilePath);
    }

    @Test
    @AllureId("20261")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("cdp"), @Tag("filestore"), @Tag("platform"), @Tag("stage"), @Tag("preprod"), @Tag("prod")})
    @DisplayName("Проверить все ЭП файла")
    @Description("Проверить, что получаем все ЭП файла")
    void checkAllSignFiles() {
        FileFolderData fileSignInfo = setFileIdRequestData(getIdValue("FILES_ID_SIGN_ALL"), SYSTEM_CODE);
        SignAttrResponse infoAllForCertificate = getAllSignFiles(fileSignInfo, SC_OK);
        String expectedCommonName = "Тестовый УЦ 2.0 АО «Электронная Москва»";
        String expectedOrganization = "АО \"Электронная Москва\"";
        checkInfoForSign(infoAllForCertificate, expectedCommonName, expectedOrganization);
    }

    @Test
    @AllureId("20299")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("cdp"), @Tag("filestore"), @Tag("platform"), @Tag("stage"), @Tag("preprod"), @Tag("prod")})
    @DisplayName("Сохранить файл с ЭП")
    @Description("Проверить, что происходит создание файла с ЭП у файла присутствует поле подписи")
    void checkCreateFileForSign() {
        Documents filesAttributes = processFileAndSignature(PDF_PATH, SIGN_PATH, DOC_TYPE_ID, getIdValue("SIGN_FOLDER_ID"), SYSTEM_CODE);
        String fileId = filesAttributes.getId();
        String trimmedFileId = fileId.split(";")[0];
        String refToSignature = filesAttributes.getAttrs().getRefToSignature();
        checkTheAttributesOfTheReceivedFileSignature(filesAttributes, fileId, DOCUMENT_NAME, refToSignature);
        assertAll();
        FileFolderData deleteFolderInfo = setFileIdRequestData(trimmedFileId, SYSTEM_CODE);
        removeFileInFolder(deleteFolderInfo, SC_NO_CONTENT);
    }

    @Test
    @AllureId("25536")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("cdp"), @Tag("filestore"), @Tag("platform"), @Tag("stage"), @Tag("preprod"), @Tag("prod")})
    @DisplayName("Получить ссылку на скачивание ЭП файла")
    @Description("Проверить, что приходит ЭП файла и подпись скачивается")
    void getLinkToDownloadSignPresentFolder() {
        final Path downloadPath = Path.of(TEMP_PATH);

        FileDownloadManager fileDownloadManager =
                new FileDownloadManager(downloadPath, FILE_NAME);

        FileFolderData fileFolderDataInfoData = createFileRequest();

        Response response =
                getLinkSignDownloading(fileFolderDataInfoData, SC_OK);

        fileDownloadManager.downloadAndValidate(response);

        clearTempDirectory(TEMP_PATH);
    }

    private FileFolderData createFileRequest() {
        return new FileFolderData()
                .setFileId(getIdValue("SIGN_DOWNLOAD"))
                .setSignId(getIdValue("SIGN_ID_DOWNLOAD"))
                .setSystemCode(SYSTEM_CODE);
    }

    @Test
    @AllureId("24318")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Скачать ЭП файла")
    @Description("Проверить, что ЭП файла скачивается")
    void getFilesEp() {
        FileDownloadManager fileDownloadManager =
                new FileDownloadManager(Path.of(TEMP_PATH), FILE_NAME);

        Response response = FileStoreSteps.getFilesEp(
                getDocumentValue("ONE_SIGN_IN_FILE"),
                getDocumentValue("ONE_ID_SIGN_IN_FILE"),
                SYSTEM_CODE,
                SC_OK
        );

        fileDownloadManager.downloadAndValidate(response);

        clearTempDirectory(TEMP_PATH);
    }

    @Test
    @AllureId("20286")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("cdp"), @Tag("filestore"), @Tag("platform"), @Tag("stage"), @Tag("preprod"), @Tag("prod")})
    @DisplayName("Сформировать технологическую подпись (без сохранения в ХД)")
    @Description("Проверить, что сформировывается технологическая подпись (без сохранения в ХД)")
    void checkCreateTechSignWithoutSaving() {
        FileFolderData fileSignInfo = setFileIdRequestData(getIdValue("FILE_LIST_SIGN"), "OASI");
        Response response = getTechSign(fileSignInfo, SC_OK);
        checkViewTechSignNotDownload(response);
    }

    @Test
    @AllureId("20251")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("cdp"), @Tag("filestore"), @Tag("platform"), @Tag("stage"), @Tag("preprod"), @Tag("prod")})
    @DisplayName("Усовершенствовать ЭП")
    @Description("Проверить, что при создании усовершенствуется ЭП")
    void checkEnhanceSign() {
        FileFolderData fileFolderData = setFileIdRequestData(getIdValue("ENHANCE_SIGN"), SYSTEM_CODE);
        SignAttrResponse infoForCertificate = enhanceSign(fileFolderData, SC_OK);
        String expectedCommonName = "Тестовый УЦ 2.0 АО «Электронная Москва»";
        String expectedOrganization = "АО \"Электронная Москва\"";
        checkInfoForSign(infoForCertificate, expectedCommonName, expectedOrganization);
    }

    @ParameterizedTest
    @CsvSource({
            "MD5, 07E79A36D4E5158D648C31961AEAB98C",
            "GOST3411, E5D4FD9DDC67AC454CD94B282C9FC511A3DD152A9541BE443150C26DD53928B5",
            "GOST3411_2012_256, D4E68846E69BA92B2E611383311012DAE66750DCF4EB51412F11B00BC56A72F3",
            "GOST3411_2012_512, 23572D40B7E77F666A4D993C6E44866431E28F19A74B369846A97A0A9F57781F9E6C74841ECB47386E1B12D8B196D2AB25AB3B0608D50BA14BCD6F2563193EF3"
    })

    @AllureId("20253")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("cdp"), @Tag("filestore"), @Tag("platform"), @Tag("stage"), @Tag("preprod"), @Tag("prod")})
    @DisplayName("Получить хэш файла по заданным алгоритмам")
    @Description("Проверить, что получаем заданные хэши файла")
    void getHashHexFile(String algorithm, String expectedHash) {
        FileFolderData fileFolderData = setFileIdRequestData(
                getIdValue("FILES_ID_INFO"),
                SYSTEM_CODE
        );

        fileFolderData.setDigestAlg(algorithm);

        String actualHashFile = HashHexFile(fileFolderData, SC_OK);

        checkHashFile(actualHashFile, expectedHash);
    }

    @Test
    @AllureId("20289")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Скачать ЭП файла в одном контейнере")
    @Description("Проверить, что скачиваются ЭП файла в одном контейнере")
    void getAllEpOfFileInOneContainer() {
        final String FILE_NAME = "9F80BE82BEBABEBBD1D1D0D0D1D0D0D0D0D0D1D0D0D0D02082B58182B880BEB2B0BDB8.pdf.sig";

        FileDownloadManager fileDownloadManager =
                new FileDownloadManager(Path.of(TEMP_PATH), FILE_NAME);

        Response response = FileStoreSteps.getAllEpOfFileInOneContainer(
                getDocumentValue("ONE_SIGN_IN_FILE"),
                "AUTOTEST",
                SC_OK
        );

        fileDownloadManager.downloadAndValidate(response);

        clearTempDirectory(TEMP_PATH);
    }

}

