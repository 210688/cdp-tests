package ru.mos.smart.cdp.api;

import api.steps.cdp.reporter.ReporterSteps;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.filestore.FileFolderData;
import models.cdp.filestore.fileInfo.FilesInfoWrapperResponse;
import models.cdp.filestore.reporter.ConverterData;
import models.cdp.filestore.reporter.ConverterDataSave;
import models.cdp.filestore.reporter.ConverterDataSave.FilenetDestination;
import models.cdp.reporter.MorpherRequest;
import models.cdp.reporter.ReporterModel;
import models.cdp.reporter.document.Documents;
import models.cdp.reporter.fileInfo.FileInfoResponse;
import models.cdp.reporter.pdf.*;
import models.cdp.reporter.pdf.appendPages.AppendedPdfPageResponse;
import models.cdp.reporter.word.WordText;
import org.junit.jupiter.api.*;
import pages.cdp.RequestReporter;
import utils.FileDownloadManager;
import utils.MorpherDataUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static api.steps.cdp.fileStore.FileStoreSteps.getLinkFileDownloading;
import static api.steps.cdp.reporter.ReporterSteps.*;
import static authorization.spec.AuthSpec.givenServiceUser;
import static data.enums.FilestoreDataForDifferentEnvironments.getIdValue;
import static data.enums.FilestoreDataForDifferentEnvironments.overrideIdValue;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.filestore.Elements.getFileId;
import static helpers.filestore.Elements.getTrimmedFileId;
import static helpers.filestore.FileStoreHelper.*;
import static java.lang.System.getProperty;
import static java.nio.file.Paths.get;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.apache.http.HttpStatus.SC_OK;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.ErrorMessage.REPORTER_WORD_ERROR;
import static utils.FileUtils.readStringFromFile;
import static utils.RandomUtils.*;
import static utils.filestore.FilestoreUtils.deleteAllFilesFromFolder;

@Epic("OASI")
@Feature("CDP")
@Story("REPORTER")
@TestInstance(PER_CLASS)
public class ReporterTests {

    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "filesForTemp").toString();
    private static final String FILE_NAME = "Для reporter.pdf";
    private static final String SYSTEM_CODE = "AUTOTEST";
    private static final FileFolderData defaultFolder = defaultFolderForTests("REPORT_FOLDER_ID");

    @BeforeAll
    void clearFolderOnce() {
        deleteAllFilesFromFolder(defaultFolder, 200);
    }

    private Map<String, String> createAndUploadPdfs(Map<String, String> fileNameToContent) {
        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, String> entry : fileNameToContent.entrySet()) {
            String fileName = entry.getKey();
            String content = entry.getValue();

            File pdfFile = createPdfFileWithText(TEMP_PATH, fileName, content, "pdf");
            FilesInfoWrapperResponse uploadResponse = uploadFileInFolder(defaultFolder, pdfFile);

            String fullFileId = getFileId(uploadResponse);
            String trimmedFileId = getTrimmedFileId(fullFileId);

            result.put(fileName, trimmedFileId);
        }
        return result;
    }

    private String uploadAndPrepareFile(String overrideKey, File file) {
        FilesInfoWrapperResponse response = uploadFileInFolder(defaultFolder, file);
        String fileId = getTrimmedFileId(getFileId(response));
        overrideIdValue(overrideKey, fileId);
        return fileId;
    }

    private Response getDownloadLink(String versionSeriesGuid) {
        FileFolderData data = setFileIdRequestData(versionSeriesGuid, SYSTEM_CODE);
        return getLinkFileDownloading(data, SC_OK);
    }

    private void cleanup(String fileId) {
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(fileId);
    }


    @Test
    @AllureId("20368")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("user"), @Tag("reporter"), @Tag("printforms"), @Tag("positive"), @Tag("cdp")})
    @DisplayName("Запросить документы для проверки работы reporter-modules")
    @Description("Проверить получение документа и возможность его скачивания")
    void checkPreviewWordForReporter() {
        RequestReporter requestReporter = new RequestReporter();
        try {
            byte[] downloadedBytes = downloadFile(requestReporter);
            assertNotNull(downloadedBytes, "Содержимое файла не должно быть пустым");
            assertTrue(downloadedBytes.length > 0, "Размер файла должен быть больше нуля");
            assertNotNull(requestReporter.getJson(), "JSON запроса не должен быть пустым");
        } catch (Exception e) {
            fail("Ошибка при скачивании файла: " + e.getMessage());
        }
    }

    private byte[] downloadFile(RequestReporter requestReporter) {
        Response response = givenServiceUser()
                .body(requestReporter.getJson())
                .post("app/sys/reporter/v1/wordReporter/nsi2preview");

        if (response.statusCode() != 200) {
            throw new AssertionError("Не удалось скачать файл. Код ответа: " + response.statusCode());
        }

        if (response.body().asString().isEmpty()) {
            throw new AssertionError("Получено пустое тело ответа. Скачивание файла не удалось.");
        }

        return response.asByteArray();
    }

    @Test
    @AllureId("21242")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("user"), @Tag("reporter"), @Tag("printforms"), @Tag("negative"), @Tag("cdp")})
    @DisplayName("Вставка документа Word (Html, Rtf) в исходный документ Word (Html, Rtf) и запись результата" +
            " в хранилище с пустым телом \"request\"")
    @Description("Проверить, что при отправке запроса с пустым телом \"request\" получаем 500 код с ошибкой: Вставка документа Word (Html, Rtf) " +
            "в исходный документ Word (Html, Rtf) и запись результата в хранилище: внутренняя ошибка сервера")
    void executeRequestV1WordInsertDocumentWithEmptyBodyRequest() {
        ReporterModel errorMessage = insertingAWordDocument(SC_INTERNAL_SERVER_ERROR);
        ReporterSteps.checkUserMessageError(errorMessage, REPORTER_WORD_ERROR.content);
    }


    @Test
    @Flaky
    @AllureId("20301")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("cdp"), @Tag("platform"),
            @Tag("flaky")})
    @DisplayName("Превью результата конвертации Html")
    @Description("Проверить, что создаётся файл на превью результата конвертации html")
    void previewResultConverterFromHtml() {
        File file = createTextFileWithContent(
                TEMP_PATH,
                "html_converter",
                "Проверка работы конвертации html",
                "pdf"
        );
        FilesInfoWrapperResponse filesResponse = uploadFileInFolder(defaultFolder, file);
        String fullFileId = getFileId(filesResponse);
        String trimmedFileId = getTrimmedFileId(fullFileId);
        overrideIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW", trimmedFileId);
        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "html_converter.pdf");
        ConverterData converterData = new ConverterData()
                .setDstFileFormat("pdf")
                .setDstFileName("html_converter.pdf")
                .setHtml("Проверка работы конвертации html");
        Response response = converterFromHtmlRequest(converterData, SC_OK);
        downloadManager.downloadAndValidateFile(response);
        downloadManager.checkPdfPageCount(FILE_NAME, 1);
        downloadManager.checkPdfFileContent(FILE_NAME, "Проверка работы конвертации html");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);
    }

    @Test
    @AllureId("20274")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("cdp"), @Tag("platform"), @Tag("flaky")})
    @DisplayName("Конвертация Html с сохранением результатов")
    @Description("Проверить, что создаётся конвертация Html с сохранением результатов")
    void checkCreationHtmlAndSavingResults() {
        File file = createTextFileWithContent(
                TEMP_PATH,
                "saveHtmlResult",
                "проверка сохранения результата",
                "pdf"
        );
        FilesInfoWrapperResponse filesResponse = uploadFileInFolder(defaultFolder, file);
        String fullFileId = getFileId(filesResponse);
        String trimmedFileId = getTrimmedFileId(fullFileId);
        overrideIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW", trimmedFileId);
        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "saveHtmlResult.pdf");
        FilenetDestination filenetDestination = FilenetDestination.builder()
                .fileName("saveHtmlResult.pdf")
                .fileType("string")
                .folderGuid(defaultFolder.getFolderId())
                .versionSeriesGuid(trimmedFileId)
                .build();

        ConverterDataSave converterData = ConverterDataSave.builder()
                .dstFileFormat("PDF")
                .html("<b>проверка сохранения результата</b>")
                .filenetDestination(filenetDestination)
                .build();

        FileInfoResponse fileInfoResponse = saveResultConverterHtml(converterData, SC_OK);
        String versionSeriesGuid = fileInfoResponse.getVersionSeriesGuid();
        FileFolderData fileFolderDataInfoData = setFileIdRequestData(versionSeriesGuid, SYSTEM_CODE);

        Response response = getLinkFileDownloading(fileFolderDataInfoData, SC_OK);
        downloadManager.downloadAndValidateFile(response);
        downloadManager.checkPdfPageCount(FILE_NAME, 1);
        downloadManager.checkPdfFileContent("saveHtmlResult.pdf", "проверка сохранения результата");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);
    }

    @Test
    @AllureId("20297")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform"), @Tag("flaky")})
    @DisplayName("Конвертация документа Word (Html, Rtf) с сохранением результатов")
    @Description("Проверить, что происходит конвертация документа Word (Html, Rtf) с сохранением результатов")
    void checkCreationWordAndSavingResults() {
        File file = createTextFileWithContent(
                TEMP_PATH,
                "saveWordResult",
                "Проверка конвертации doc",
                "pdf"
        );
        FilesInfoWrapperResponse filesResponse = uploadFileInFolder(defaultFolder, file);
        String fullFileId = getFileId(filesResponse);
        String trimmedFileId = getTrimmedFileId(fullFileId);
        overrideIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW", trimmedFileId);
        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "saveWordResult.pdf");
        FilenetDestination filenetDestination = FilenetDestination.builder()
                .fileName("saveWordResult.pdf")
                .fileType("string")
                .folderGuid(defaultFolder.getFolderId())
                .build();

        ConverterDataSave converterData = ConverterDataSave.builder()
                .dstFileFormat("PDF")
                .filenetDestination(filenetDestination)
                .srcVersionSeriesGuid(trimmedFileId)
                .build();

        FileInfoResponse fileInfoResponse = saveResultConverterWord(converterData, SC_OK);
        String versionSeriesGuid = fileInfoResponse.getVersionSeriesGuid();
        FileFolderData fileFolderDataInfoData = setFileIdRequestData(versionSeriesGuid, SYSTEM_CODE);
        Response response = getLinkFileDownloading(fileFolderDataInfoData, SC_OK);
        downloadManager.downloadAndValidateFile(response);
        downloadManager.checkPdfPageCount("saveWordResult.pdf", 1);
        downloadManager.checkPdfFileContent("saveWordResult.pdf", "Проверка конвертации doc");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);
    }


    @Test
    @AllureId("20290")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("cdp"), @Tag("platform"), @Tag("flaky")})
    @DisplayName("Добавить номера страниц или надписей на страницы pdf-файла и запись результата в хранилище")
    @Description("Проверить, что создаётся добавление номеров страниц или надписей на страницы pdf-файла и запись результата в хранилище")
    void checkAddPdfPageNumberOrLabel() {
        File file = createPdfFileWithText(
                TEMP_PATH,
                "addPdfPageNumber",
                "стр. 1 из 2",
                "pdf"
        );
        FilesInfoWrapperResponse filesResponse = uploadFileInFolder(defaultFolder, file);
        String fullFileId = getFileId(filesResponse);
        String trimmedFileId = getTrimmedFileId(fullFileId);
        overrideIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW", trimmedFileId);
        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "addPdfPageNumber.pdf");
        AddPdfPageNumberOrLabel addPdfPageNumberOrLabel = AddPdfPageNumberOrLabel.builder()
                .filenetDestination(AddPdfPageNumberOrLabel.FilenetDestination.builder()
                        .fileAttrs(Collections.singletonList(
                                AddPdfPageNumberOrLabel.FilenetDestination.FileAttr.builder()
                                        .attrName("string")
                                        .attrNameRu("string")
                                        .attrValues(Collections.singletonList("string"))
                                        .build()
                        ))
                        .fileName("addPdfPageNumber.pdf")
                        .fileType("default")
                        .folderGuid(defaultFolder.getFolderId())
                        .versionSeriesGuid(trimmedFileId)
                        .build()
                )
                .fontDefinition(AddPdfPageNumberOrLabel.FontDefinition.builder()
                        .color("#C0C0C0")
                        .family("times new roman")
                        .size(90)
                        .style("NORMAL")
                        .build()
                )
                .pageNumberOrLabelTemplate("стр. 1 из 2")
                .position(AddPdfPageNumberOrLabel.Position.builder()
                        .anchor("LEFT_TOP")
                        .marginX(20)
                        .marginY(30)
                        .build()
                )
                .skipFirstPages(0)
                .skipLastPages(0)
                .startFrom(0)
                .versionSeriesGuid(trimmedFileId)
                .build();

        FileInfoResponse fileInfoResponse = savePdfWithPageNumbersOrLabels(addPdfPageNumberOrLabel, SC_OK);
        String versionSeriesGuid = fileInfoResponse.getVersionSeriesGuid();
        FileFolderData fileFolderDataInfoData = setFileIdRequestData(versionSeriesGuid, SYSTEM_CODE);
        Response response = getLinkFileDownloading(fileFolderDataInfoData, SC_OK);
        downloadManager.downloadAndValidateFile(response);
        downloadManager.checkPdfPageCount("addPdfPageNumber.pdf", 1);
        downloadManager.checkPdfFileContent("addPdfPageNumber.pdf", "стр. 1 из 2");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);
    }


    @Test
    @AllureId("20273")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("positive"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Превью результата конвертации текста")
    @Description("Проверить, что создаётся файл для превью результата конвертации текста")
    void previewResultConverterFromText() {
        File file = createTextFileWithContent(
                TEMP_PATH,
                "saveWordResult",
                "Для текста",
                "docx"
        );
        FilesInfoWrapperResponse filesResponse = uploadFileInFolder(defaultFolder, file);
        String fullFileId = getFileId(filesResponse);
        String trimmedFileId = getTrimmedFileId(fullFileId);
        overrideIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW", trimmedFileId);
        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "Для текста.docx");
        ConverterData converterData = new ConverterData()
                .setDstFileFormat("docx")
                .setDstFileName("Для текста.docx")
                .setText("Проверка работы конвертации текста");
        Response response = converterFromTextRequest(converterData, SC_OK);
        downloadManager.downloadAndValidateFile(response);
        downloadManager.checkDocxFileContent("Для текста.docx", "Проверка работы конвертации текста");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);
    }

    @Test
    @AllureId("20252")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform"), @Tag("cdp")})
    @DisplayName("Превью результата конвертации Word (Html, Rtf)")
    @Description("Проверить, что создаётся файл для превью результата конвертации Word (Html, Rtf)")
    void previewResultConverterFromDoc() {
        File file = createTextFileWithContent(
                TEMP_PATH,
                "converter",
                "Проверка конвертации doc",
                "pdf"
        );
        FilesInfoWrapperResponse filesResponse = uploadFileInFolder(defaultFolder, file);
        String fullFileId = getFileId(filesResponse);
        String trimmedFileId = getTrimmedFileId(fullFileId);
        overrideIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW", trimmedFileId);
        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "Для теста.pdf");
        ConverterData converterData = new ConverterData()
                .setDstFileFormat("pdf")
                .setDstFileName("converter.pdf")
                .setSrcVersionSeriesGuid(trimmedFileId);
        Response response = converterFromWordRequest(converterData, SC_OK);
        downloadManager.downloadAndValidateFile(response);
        downloadManager.checkPdfPageCount("Для теста.pdf", 1);
        downloadManager.checkPdfFileContent("Для теста.pdf", "Проверка конвертации doc");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);
    }

    @Test
    @AllureId("20272")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform"), @Tag("flaky")})
    @DisplayName("Превью результата добавления номеров страниц или надписей на страницы pdf-файла")
    @Description("Проверить, что создаётся файл превью результата добавления номеров страниц или надписей на страницы pdf-файла")
    void checkCreateAddPdfPageNumberOrLabelFile() {
        File file = createPdfFileWithText(
                TEMP_PATH,
                "addPdfPageNumber",
                "Страница 1 из 2",
                "pdf"
        );
        FilesInfoWrapperResponse filesResponse = uploadFileInFolder(defaultFolder, file);
        String fullFileId = getFileId(filesResponse);
        String trimmedFileId = getTrimmedFileId(fullFileId);
        overrideIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW", trimmedFileId);
        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "addPdfPageNumber.pdf");
        PdfPageResponse pdfPageResponse = PdfPageResponse.builder()
                .fontDefinition(FontDefinition.builder()
                        .color("#3713e8")
                        .family("arial")
                        .size(1)
                        .style("NORMAL")
                        .build())
                .pageNumberOrLabelTemplate("Страница")
                .position(Position.builder()
                        .anchor("LEFT_TOP")
                        .marginX(5)
                        .marginY(2)
                        .build())
                .resFileName("addPdfPageNumber.pdf")
                .skipFirstPages(0)
                .skipLastPages(0)
                .startFrom(0)
                .versionSeriesGuid(trimmedFileId)
                .build();
        Response response = previewResultAddPage(pdfPageResponse, SC_OK);
        downloadManager.downloadAndValidateFile(response);
        downloadManager.checkPdfPageCount("addPdfPageNumber.pdf", 1);
        downloadManager.checkPdfFileContent("addPdfPageNumber.pdf", "Страница 1 из 2");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);
    }

    @Test
    @AllureId("20263")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform")})
    @DisplayName("Превью результата добавления страниц в pdf-файл")
    @Description("Проверить, что создаётся файл превью результата добавления страниц в pdf-файл")
    void checkResultAddPdfPageToFile() {
        Map<String, String> filesToContent = Map.of(
                "basePdfFile", "Текст для проверки добавления страницы",
                "appendPdfFile", "Текст для добавления"
        );

        Map<String, String> fileIds = createAndUploadPdfs(filesToContent);

        String basePdfId = fileIds.get("basePdfFile");
        String appendPdfId = fileIds.get("appendPdfFile");

        overrideIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW", basePdfId);
        overrideIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW", appendPdfId);

        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "combined.pdf");

        AppendedPdfPageResponse appendRequest = AppendedPdfPageResponse.builder()
                .appendedVersionSeriesGuid(basePdfId)
                .fromAppendedPdfPageNum(1)
                .resFileName(basePdfId)
                .toAppendedPdfPageNum(1)
                .versionSeriesGuid(appendPdfId)
                .build();
        Response response = previewAppendedPdfPage(appendRequest, SC_OK);
        downloadManager.downloadAndValidateFile(response);
        String fileName = "combined.pdf";
        downloadManager.checkPdfPageCount(fileName, 2);
        downloadManager.checkPdfFileContentOnPage(fileName, 1, "Текст для добавления");
        downloadManager.checkPdfFileContentOnPage(fileName, 2, "Текст для проверки добавления страницы");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(basePdfId);
        removeFileFromFolder(appendPdfId);
    }

    @Test
    @AllureId("24932")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform"), @Tag("flaky")})
    @DisplayName("Превью результата вставки Html в документ Word (Html, Rtf)")
    @Description("Проверить, что создаётся файл превью результата добавления вставки Html в документ Word (Html, Rtf)")
    void checkResultAddHtmlInWordFile() {
        File file = createTextFileWithContent(
                TEMP_PATH,
                "blank_document",
                "<b>Проверка добавления записи в документ</b>",
                "docx"
        );
        FilesInfoWrapperResponse filesResponse = uploadFileInFolder(defaultFolder, file);
        String fullFileId = getFileId(filesResponse);
        String trimmedFileId = getTrimmedFileId(fullFileId);
        overrideIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW", trimmedFileId);
        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "blank_document.docx");
        WordText insertHtmlText = WordText.builder()
                .substitution(WordText.Substitution.builder()
                        .html("<b>Проверка добавления записи в документ</b>")
                        .placeholder("{pp{html}pp}")
                        .build())
                .resFileName("blank_document.docx")
                .versionSeriesGuid(trimmedFileId)
                .build();

        Response response = previewInsertHtmlTextToWord(insertHtmlText, SC_OK);
        downloadManager.downloadAndValidateFile(response);
        downloadManager.checkDocxFileContent("blank_document.docx", "Проверка добавления записи в документ");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);
    }

    @Test
    @AllureId("26668")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform"), @Tag("flaky")})
    @DisplayName("Вставить Html в документ Word (Html, Rtf) и записать результат в хранилище")
    @Description("Проверить, что создаётся файл с добавленной записью и происходит запись результата в хранилище")
    void checkResultAddHtmlToWordFile() {
        File file = createTextFileWithContent(
                TEMP_PATH,
                "blank_document",
                "<b>Проверка добавления записи в документ</b>",
                "docx"
        );
        FilesInfoWrapperResponse filesResponse = uploadFileInFolder(defaultFolder, file);
        String fullFileId = getFileId(filesResponse);
        String trimmedFileId = getTrimmedFileId(fullFileId);
        overrideIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW", trimmedFileId);
        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "document.docx");
        Documents documents = Documents.builder()
                .filenetDestination(Documents.FilenetDestination.builder()
                        .fileAttrs(Collections.singletonList(
                                Documents.FilenetDestination.FileAttr.builder()
                                        .attrName("string")
                                        .attrNameRu("string")
                                        .attrValues(Collections.singletonList("string"))
                                        .build()
                        ))
                        .fileName("blank_document.docx")
                        .fileType("default")
                        .folderGuid(getIdValue("FOLDER_ID_REPORTER"))
                        .versionSeriesGuid(trimmedFileId)
                        .build()
                )
                .substitution(Documents.Substitution.builder()
                        .html("<b>Проверка добавления записи в документ</b>")
                        .placeholder("{pp{html}pp}")
                        .build()
                )
                .versionSeriesGuid(trimmedFileId)
                .build();

        FileInfoResponse fileInfoResponse = saveResultAddingHtmlToWordFile(documents, SC_OK);
        checkFileName(fileInfoResponse, "blank_document.docx");
        String versionSeriesGuid = fileInfoResponse.getVersionSeriesGuid();
        FileFolderData fileFolderDataInfoData = setFileIdRequestData(versionSeriesGuid, SYSTEM_CODE);
        Response response = getLinkFileDownloading(fileFolderDataInfoData, SC_OK);
        downloadManager.downloadAndValidateFile(response);
        downloadManager.checkDocxFileContent("document.docx",
                "Проверка добавления записи в документ");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);
    }

    @Test
    @AllureId("20300")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform"), @Tag("oasi")})
    @DisplayName("Добавление страниц в pdf-файл и запись результата в хранилище")
    @Description("Проверить, что создаётся добавление страниц в pdf-файл и запись результата в хранилище")
    void checkResultAppendPdfPages() {
        Map<String, String> filesToContent = Map.of(
                "basePdfFile", "Текст для проверки добавления страницы",
                "appendPdfFile", "Текст для добавления второй страницы"
        );

        Map<String, String> fileIds = createAndUploadPdfs(filesToContent);

        String basePdfId = fileIds.get("basePdfFile");
        String appendPdfId = fileIds.get("appendPdfFile");

        overrideIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW", basePdfId);
        overrideIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW", appendPdfId);

        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "appendedPagesToFile.pdf");

        Documents appendRequest = Documents.builder()
                .appendedVersionSeriesGuid(basePdfId)
                .filenetDestination(Documents.FilenetDestination.builder()
                        .fileAttrs(Collections.singletonList(
                                Documents.FilenetDestination.FileAttr.builder()
                                        .attrName("string")
                                        .attrNameRu("string")
                                        .attrValues(Collections.singletonList("string"))
                                        .build()
                        ))
                        .fileName("appendedPagesToFile.pdf")
                        .fileType("default")
                        .folderGuid(getIdValue("REPORT_FOLDER_ID"))
                        .build()
                )
                .fromAppendedPdfPageNum(1)
                .toAppendedPdfPageNum(1)
                .versionSeriesGuid(appendPdfId)
                .build();
        FileInfoResponse fileInfoResponse = saveResultAppendedPdfPage(appendRequest, SC_OK);
        String versionSeriesGuid = fileInfoResponse.getVersionSeriesGuid();
        FileFolderData fileFolderDataInfoData = setFileIdRequestData(versionSeriesGuid, SYSTEM_CODE);
        Response response = getLinkFileDownloading(fileFolderDataInfoData, SC_OK);
        downloadManager.downloadAndValidateFile(response);
        String fileName = "appendedPagesToFile.pdf";
        downloadManager.checkPdfPageCount(fileName, 2);
        downloadManager.checkPdfFileContentOnPage(fileName, 1, "Текст для добавления второй страницы");
        downloadManager.checkPdfFileContentOnPage(fileName, 2, "Текст для проверки добавления страницы");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(basePdfId);
        removeFileFromFolder(appendPdfId);
    }

    @Test
    @AllureId("20262")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform")})
    @DisplayName("Добавить страницы в pdf-файл и обновить файл в хранилище")
    @Description("Проверить, что создаётся добавление страниц в pdf-файл и обновить файл хранилища")
    void checkResultAppendPdfPagesAndUpdateFileInStorages() {
        Map<String, String> filesToContent = Map.of(
                "basePdfFile", "Текст для проверки добавления страницы",
                "appendPdfFile", "Текст для добавления"
        );

        Map<String, String> fileIds = createAndUploadPdfs(filesToContent);

        String basePdfId = fileIds.get("basePdfFile");
        String appendPdfId = fileIds.get("appendPdfFile");

        overrideIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW", basePdfId);
        overrideIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW", appendPdfId);

        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "combinedFiles.pdf");

        PdfPageRequest pdfPageResponse = PdfPageRequest.builder()
                .appendedVersionSeriesGuid(basePdfId)
                .fromAppendedPdfPageNum(1)
                .resFileName(basePdfId)
                .toAppendedPdfPageNum(1)
                .versionSeriesGuid(appendPdfId)
                .build();

        FileInfoResponse fileInfoResponse = addPagesToFileUpdateFileToStorage(pdfPageResponse, SC_OK);
        String versionSeriesGuid = fileInfoResponse.getVersionSeriesGuid();
        FileFolderData fileFolderDataInfoData = setFileIdRequestData(versionSeriesGuid, SYSTEM_CODE);
        Response response = getLinkFileDownloading(fileFolderDataInfoData, SC_OK);
        downloadManager.downloadAndValidateFile(response);
        downloadManager.checkPdfPageCount("combinedFiles.pdf", 2);
        downloadManager.checkPdfFileContentOnPage("combinedFiles.pdf", 1, "Текст для добавления");
        downloadManager.checkPdfFileContentOnPage("combinedFiles.pdf", 2, "Текст для проверки добавления страницы");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(basePdfId);
        removeFileFromFolder(appendPdfId);
    }

    @Test
    @AllureId("24878")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform"), @Tag("flaky")})
    @DisplayName("Конвертация текста с сохранением результатов")
    @Description("Проверить, что происходит конвертация текста с сохранением результатов")
    void checkCreationTextAndSavingResults() {
        File file = createPdfFileWithText(
                TEMP_PATH,
                "saveTxtResult",
                "Проверка конвертации текста",
                "pdf"
        );
        FilesInfoWrapperResponse filesResponse = uploadFileInFolder(defaultFolder, file);

        String fullFileId = getFileId(filesResponse);
        String trimmedFileId = getTrimmedFileId(fullFileId);
        overrideIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW", trimmedFileId);

        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "saveTxtResult.pdf");
        FilenetDestination filenetDestination = FilenetDestination.builder()
                .fileName("saveTxtResult.pdf")
                .fileType("default")
                .folderGuid(getIdValue("REPORT_FOLDER_ID"))
                .versionSeriesGuid(trimmedFileId)
                .build();

        ConverterDataSave converterData = ConverterDataSave.builder()
                .dstFileFormat("PDF")
                .filenetDestination(filenetDestination)
                .text("Проверка конвертации текста")
                .build();

        FileInfoResponse fileInfoResponse = saveResultConverterText(converterData, SC_OK);
        String versionSeriesGuid = fileInfoResponse.getVersionSeriesGuid();
        FileFolderData fileFolderDataInfoData = setFileIdRequestData(versionSeriesGuid, SYSTEM_CODE);
        Response response = getLinkFileDownloading(fileFolderDataInfoData, SC_OK);
        downloadManager.downloadAndValidateFile(response);
        downloadManager.checkPdfPageCount("saveTxtResult.pdf", 1);
        downloadManager.checkPdfFileContent("saveTxtResult.pdf", "Проверка конвертации текста");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);
    }

    @Test
    @AllureId("24884")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("positive"), @Tag("platform")})
    @DisplayName("ИОФ преобразовывается в ИОФ краткое")
    @Description("Проверить, что возвращает И.О. Фамилия \"Т.Т. Петренко\" из Имя Отчество Фамилия \"Тест Тестович Петренко\"")
    void morphologicalTransformationsInIofBriefly() {
        MorpherRequest morpherRequest = new MorpherRequest()
                .setPhrase("Тест Тестович Петренко");

        MorpherRequest response = morphologicalTransformationsIofInShortIof(morpherRequest, SC_OK);
        checkMorpherResponse(
                "Проверить, что возвращает И.О. Фамилия 'Т.Т. Петренко' из Имя Отчество Фамилия 'Тест Тестович Петренко' ",
                response,
                "Т.Т. Петренко"
        );
    }

    @Test
    @AllureId("24885")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("positive"), @Tag("platform")})
    @DisplayName("ФИО преобразовывается в формат ИОФ")
    @Description("Проверить, что возвращает ИОФ \"Т.Т. Петренко\" из ФИО \"Петренко Тест Тестович\"")
    void morphologicalTransformationsOfTheIofBrieflyFromTheFio() {
        MorpherRequest morpherRequest = new MorpherRequest()
                .setPhrase("Петренко Тест Тестович");

        MorpherRequest response = morphologicalNameTransformer(morpherRequest, SC_OK);
        checkMorpherResponse(
                "Проверить, что возвращает ИОФ \"Т.Т. Петренко\" из ФИО \"Петренко Тест Тестович\" ",
                response,
                "Т.Т. Петренко"
        );
    }

    @Test
    @AllureId("24881")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Определить части десятичной дроби")
    @Description("Проверить, что приходит ответ с разделёнными частями дроби")
    void determineThePartsOfDecimalFraction() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("REPORTER_V1_MATCH_PARSE_RUB_KOP_RESPONSE"));
        Response response = ReporterSteps.adetermineThePartsOfDecimalFraction("3.62", SC_OK);
        checkJsonEquality("Проверить, что приходит ответ с разделёнными частями дроби",
                expectedResponse, response);
    }

    @Test
    @AllureId("24890")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Определить мужской род")
    @Description("Проверить, что приходит ответ с мужским родом")
    void determineTheGenderOfTheNounPhrase() {
        MorpherDataUtils requestParameter = new MorpherDataUtils()
                .setPhrase(getRandomMenWord());
        MorpherRequest response = determineGenderOfTheNounPhrase(requestParameter, SC_OK);
        checkMorpherResponse(
                "Проверить, что приходит ответ с мужским родом",
                response,
                "мужской"
        );
    }

    @Test
    @AllureId("24888")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Определить род среднего словосочетания")
    @Description("Проверить, что приходит ответ с средним родом в словосочетании")
    void determineTheGrammaticalGenderOfNounPhrase() {
        MorpherDataUtils requestParameter = new MorpherDataUtils()
                .setPhrase("утверждаемое документа");

        MorpherRequest response = determineGrammaticalGenderOfNounPhrase(requestParameter, SC_OK);
        checkMorpherResponse(
                "Проверить, что приходит ответ со средним родом",
                response,
                "средний"
        );
    }

    @Test
    @AllureId("24886")
    @Owner("Kozlov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform"), @Tag("cdp"), @Tag("positive")})
    @DisplayName("Склонить словосочетания")
    @Description("Проверить, что происходит конвертация словосочетания в заданном падеже")
    void declinePhrases() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("REPORTER_V1_MORPHER_GET_DECLINATION_RESPONSE"));
        Response response = ReporterSteps.declinePhrases(SC_OK);
        checkJsonEquality("Проверить, что происходит конвертация словосочетания в заданном падеже",
                expectedResponse,
                response);
    }

    @Test
    @AllureId("24882")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform"), @Tag("cdp"), @Tag("positive")})
    @DisplayName("Определить ФИО краткое \"Иванов Иван Васильевич\"")
    @Description("Проверить, что приходит ФИО краткое \"Иванов И.В.\"")
    void fullNameTest() {
        MorpherDataUtils request = new MorpherDataUtils()
                .setPhrase("Иванов Иван Васильевич");
        MorpherRequest response = fullName(request, SC_OK);
        checkMorpherResponse(
                "Проверить, что приходит ФИО краткое \"Иванов И.В.\"",
                response,
                "Иванов И.В."
        );
    }

    @Test
    @AllureId("24891")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter")})
    @DisplayName("Возвратить числительное прописью")
    @Description("Проверить, что числовое значение возвращается прописью")
    void checkSpellNumberTest() {
        MorpherDataUtils request = new MorpherDataUtils()
                .setNumber(254)
                .setToCase("и");
        MorpherRequest responseDto = converterSpellNumber(request, SC_OK);
        checkMorpherResponse(
                "Проверить, что в ответе поле 'phrase' равно 'двести пятьдесят четыре",
                responseDto,
                "двести пятьдесят четыре"
        );
    }

    @Test
    @AllureId("24883")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter")})
    @DisplayName("Возвращение фамилии И.О. из Имя Отчество Фамилия")
    @Description("Проверить, что возвращается Фамилия И.О. 'Иванов А.И.' из Имя Отчество Фамилия 'Василий Августович Иванов' ")
    void checkFioFromIof() {
        MorpherDataUtils request = new MorpherDataUtils()
                .setPhrase("Василий Августович Иванов");
        MorpherRequest responseFio = converterFioFromIof(request, SC_OK);
        checkMorpherResponse("Проверить, что в ответе 'Фамилия И.О'", responseFio, "Иванов В.А.");
    }

    @Test
    @AllureId("24913")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter")})
    @DisplayName("Получить список семейств доступных шрифтов сервера")
    @Description("Проверить, что получаем список семейств доступных шрифтов сервера")
    void getListOfAvailableFonts() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("REPORTER_V1_PDF_REGISTERED_RESPONSE"));
        Response response = ReporterSteps.getListOfAvailableFonts(SC_OK);
        checkJsonEquality("Проверить, что получаем список семейств доступных шрифтов сервера",
                expectedResponse, response);
    }

    @Test
    @AllureId("24909")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter")})
    @DisplayName("Получить числа страниц pdf-файла из хранилища")
    @Description("Проверить, что получаем числа страниц pdf-файла из хранилища")
    void getPageCountOfPdfFileFromStorage() {
        String expectedResponse = "1";
        Response response = ReporterSteps.getPageCountOfPdfFileFromStorage("AUTOTEST", getDocumentValue("FILE_ID_FOR_ADD_PDF_PREVIEWS"), SC_OK);
        verifyThatWeAreGettingThePageCountOfThePdfFileFromTheRepository(response, expectedResponse);
    }

    @Test
    @AllureId("24893")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter")})
    @DisplayName("Возвращение числительной прописи")
    @Description("Проверить, что получаем числительную пропись")
    void theReturnOfTheNumeralSpelling() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("REPORTER_V1_MORPHER_SPELL_NUMBER_RESPONSE"));
        Response response = ReporterSteps.theReturnOfTheNumeralSpelling(SC_OK);
        checkJsonEquality("Проверить, что получаем числительную пропись",
                expectedResponse, response);
    }

    @Test
    @AllureId("24895")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform")})
    @DisplayName("Сумма в рублях и копейках прописью через морфологические преобразования")
    @Description("Проверить, что получаем сумму в рублях и копейках прописью через морфологические преобразования")
    void verifyThatWeGetTheAmountInRublesAndKopecksInWordsThrough() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("REPORTER_V1_MORPHER_SPELL_RUB_KOP_RESPONSE"));
        Response response = ReporterSteps.verifyThatWeGetTheAmountInRublesAndKopecksInWordsThrough(SC_OK);
        checkJsonEquality("Проверить, что получаем сумму в рублях и копейках прописью через морфологические преобразования",
                expectedResponse, response);
    }
}

