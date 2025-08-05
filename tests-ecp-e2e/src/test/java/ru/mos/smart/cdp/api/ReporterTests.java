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
import models.cdp.reporter.RequestParameter;
import models.cdp.reporter.document.Documents;
import models.cdp.reporter.fileInfo.FileInfoResponse;
import models.cdp.reporter.gender.GenderModel;
import models.cdp.reporter.pdf.*;
import models.cdp.reporter.pdf.appendPages.AppendedPdfPageResponse;
import models.cdp.reporter.word.WordText;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import pages.cdp.RequestReporter;
import utils.FileDownloadManager;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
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
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.ErrorMessage.REPORTER_WORD_ERROR;
import static utils.FileUtils.readStringFromFile;
import static utils.MorpherDataUtils.createFioFromIofData;
import static utils.MorpherDataUtils.createSpellNumberData;
import static utils.RandomUtils.*;

@Epic("OASI")
@Feature("CDP")
@Story("REPORTER")
public class ReporterTests {

    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "filesForTemp").toString();
    private static final String FILE_NAME = "Для reporter.pdf";
    private static final String SYSTEM_CODE = "AUTOTEST";
    private static final FileFolderData defaultFolder = defaultFolderForTests("REPORT_FOLDER_ID");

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
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH, "html_converter.pdf");
        ConverterData converterData = new ConverterData()
                .setDstFileFormat("pdf")
                .setDstFileName("html_converter.pdf")
                .setHtml("Проверка работы конвертации html");
        Response response = converterFromHtmlRequest(converterData, SC_OK);
        fileDownloadManager.downloadAndValidateFile(response);
        fileDownloadManager.checkPdfFileContent(FILE_NAME, "Проверка работы конвертации html");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);
    }

    @Test
    @Flaky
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
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH, "saveHtmlResult.pdf");
        FilenetDestination filenetDestination = FilenetDestination.builder()
                .fileName("saveHtmlResult.pdf")
                .fileType("string")
                .folderGuid(String.valueOf(defaultFolder))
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
        fileDownloadManager.downloadAndValidateFile(response);
        fileDownloadManager.checkPdfFileContent("saveHtmlResult.pdf", "проверка сохранения результата");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);
    }

    @Flaky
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
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH, "saveWordResult.pdf");
        FilenetDestination filenetDestination = FilenetDestination.builder()
                .fileName("saveWordResult.pdf")
                .fileType("string")
                .folderGuid(String.valueOf(defaultFolder))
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
        fileDownloadManager.downloadAndValidateFile(response);
        fileDownloadManager.checkPdfFileContent("saveWordResult.pdf", "Проверка конвертации doc");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);
    }

    @Test
    @AllureId("20290")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("cdp"), @Tag("flaky")})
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
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH, "addPdfPageNumber.pdf");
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
                        .folderGuid(String.valueOf(defaultFolder))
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
        fileDownloadManager.downloadAndValidateFile(response);
        fileDownloadManager.checkPdfFileContent("addPdfPageNumber.pdf", " стр. 1 из 2");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);
    }


    @Test
    @AllureId("20273")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter")})
    @DisplayName("Превью результата конвертации текста")
    @Description("Проверить, что создаётся файл для превью результата конвертации текста")
    void previewResultConverterFromText() {
        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "Для текста.docx");
        ConverterData converterData = new ConverterData()
                .setDstFileFormat("docx")
                .setDstFileName("Для текста.docx")
                .setText("Проверка работы конвертации текста");
        Response response = converterFromTextRequest(converterData, SC_OK);
        downloadManager.downloadAndValidateFile(response);
        downloadManager.checkDocxFileContent("Для текста.docx", "Проверка работы конвертации текста");
        clearTempDirectory(TEMP_PATH);
    }

    @Test
    @AllureId("20252")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform"), @Tag("cdp"), @Tag("flaky")})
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
        downloadManager.checkPdfFileContent("Для теста.pdf", "Проверка конвертации doc");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);
    }

    @Test
    @AllureId("20272")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("flaky"), @Tag("platform")})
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
        downloadManager.checkPdfFileContent("addPdfPageNumber.pdf", "Страница 1 из 2");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);
    }

    @Test
    @AllureId("20263")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("flaky"), @Tag("platform")})
    @DisplayName("Превью результата добавления страниц в pdf-файл")
    @Description("Проверить, что создаётся файл превью результата добавления страниц в pdf-файл")
    void checkResultAddPdfPageToFile() {
        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "appendedPageToFile.pdf");
        AppendedPdfPageResponse appendedPdfPageResponse = AppendedPdfPageResponse.builder()
                .appendedVersionSeriesGuid(getIdValue("APPEND_PDF_PAGES_FILE_ID_1"))
                .fromAppendedPdfPageNum(1)
                .resFileName("appendedPageToFile.pdf")
                .toAppendedPdfPageNum(1)
                .versionSeriesGuid(getIdValue("APPEND_PDF_PAGES_FILE_ID_2"))
                .build();
        Response response = previewAppendedPdfPage(appendedPdfPageResponse, SC_OK);
        downloadManager.downloadAndValidateFile(response);
        //downloadManager.checkPdfFileContent("appendedPageToFile.pdf",
        //"Добавление страницы \n" + "Добавление страницы проверка что добавилась");
        //clearTempDirectory(TEMP_PATH);
    }

    @Test
    @AllureId("24932")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter")})
    @DisplayName("Превью результата вставки Html в документ Word (Html, Rtf)")
    @Description("Проверить, что создаётся файл превью результата добавления вставки Html в документ Word (Html, Rtf)")
    void checkResultAddHtmlInWordFile() {
        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "blank_document.docx");
        WordText insertHtmlText = WordText.builder()
                .substitution(WordText.Substitution.builder()
                        .html("<b>Проверка добавления записи в документ</b>")
                        .placeholder("{pp{html}pp}")
                        .build())
                .resFileName("blank_document.docx")
                .versionSeriesGuid(getIdValue("FILE_ID_BLANK_DOCUMENT"))
                .build();

        Response response = previewInsertHtmlTextToWord(insertHtmlText, SC_OK);
        downloadManager.downloadAndValidateFile(response);
        downloadManager.checkDocxFileContent("blank_document.docx", "Проверка добавления записи в документ");
        clearTempDirectory(TEMP_PATH);
    }

    @Test
    @AllureId("26668")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter")})
    @DisplayName("Вставить Html в документ Word (Html, Rtf) и записать результат в хранилище")
    @Description("Проверить, что создаётся файл с добавленной записью и происходит запись результата в хранилище")
    void checkResultAddHtmlToWordFile() {
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH, "document.docx");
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
                        .versionSeriesGuid(getIdValue("FILE_ID_BLANK_DOCUMENT"))
                        .build()
                )
                .substitution(Documents.Substitution.builder()
                        .html("<b>Проверка добавления записи в документ</b>")
                        .placeholder("{pp{html}pp}")
                        .build()
                )
                .versionSeriesGuid(getIdValue("FILE_ID_BLANK_DOCUMENT"))
                .build();

        FileInfoResponse fileInfoResponse = saveResultAddingHtmlToWordFile(documents, SC_OK);
        checkFileName(fileInfoResponse, "blank_document.docx");
        String versionSeriesGuid = fileInfoResponse.getVersionSeriesGuid();
        FileFolderData fileFolderDataInfoData = setFileIdRequestData(versionSeriesGuid, SYSTEM_CODE);
        Response response = getLinkFileDownloading(fileFolderDataInfoData, SC_OK);
        fileDownloadManager.downloadAndValidateFile(response);
        fileDownloadManager.checkDocxFileContent("document.docx",
                "Проверка добавления записи в документ");
        clearTempDirectory(TEMP_PATH);
    }

    @Test
    @AllureId("20300")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform"), @Tag("flaky"), @Tag("oasi")})
    @DisplayName("Добавление страниц в pdf-файл и запись результата в хранилище")
    @Description("Проверить, что создаётся добавление страниц в pdf-файл и запись результата в хранилище")
    void checkResultAppendPdfPages() {
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH, "appendedPagesToFile.pdf");
        Documents appendedPdfPages = Documents.builder()
                .appendedVersionSeriesGuid(getIdValue("APPEND_PDF_PAGES_FILE_ID_1"))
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
                        .folderGuid(getIdValue("FOLDER_ID_REPORTER"))
                        .build()
                )
                .fromAppendedPdfPageNum(1)
                .toAppendedPdfPageNum(1)
                .versionSeriesGuid(getIdValue("APPEND_PDF_PAGES_FILE_ID_2"))
                .build();
        FileInfoResponse fileInfoResponse = saveResultAppendedPdfPage(appendedPdfPages, SC_OK);
        String versionSeriesGuid = fileInfoResponse.getVersionSeriesGuid();
        FileFolderData fileFolderDataInfoData = setFileIdRequestData(versionSeriesGuid, SYSTEM_CODE);
        Response response = getLinkFileDownloading(fileFolderDataInfoData, SC_OK);
        fileDownloadManager.downloadAndValidateFile(response);
        fileDownloadManager.checkPdfFileContent("appendedPagesToFile.pdf",
                "Добавление страницы Добавление страницы проверка что добавилась");
        clearTempDirectory(TEMP_PATH);
    }

    @Test
    @AllureId("20262")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform"), @Tag("flaky")})
    @DisplayName("Добавить страницы в pdf-файл и обновить файл в хранилище")
    @Description("Проверить, что создаётся добавление страниц в pdf-файл и обновить файл хранилища")
    void checkResultAppendPdfPagesAndUpdateFileInStorages() {
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH, "appendedPageToFile2.pdf");
        PdfPageRequest pdfPageResponse = PdfPageRequest.builder()
                .appendedVersionSeriesGuid(getIdValue("APPEND_PDF_PAGES_FILE_ID_1"))
                .fromAppendedPdfPageNum(1)
                .resFileName("appendedPageToFile2.pdf")
                .toAppendedPdfPageNum(1)
                .versionSeriesGuid(getIdValue("APPEND_PDF_PAGES_FILE_ID_2"))
                .build();

        FileInfoResponse fileInfoResponse = addPagesToFileUpdateFileToStorage(pdfPageResponse, SC_OK);
        checkFileName(fileInfoResponse, "appendedPageToFile2.pdf");
        String versionSeriesGuid = fileInfoResponse.getVersionSeriesGuid();
        FileFolderData fileFolderDataInfoData = setFileIdRequestData(versionSeriesGuid, SYSTEM_CODE);
        Response response = getLinkFileDownloading(fileFolderDataInfoData, SC_OK);
        fileDownloadManager.downloadAndValidateFile(response);
        //fileDownloadManager.checkPdfFileContent("appendedPageToFile2.pdf",
        //"Добавление страницы Добавление страницы проверка что добавилась");
        //clearTempDirectory(TEMP_PATH);
    }

    @Test
    @AllureId("24891")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter")})
    @DisplayName("Возвратить числительное прописью")
    @Description("Проверить, что числовое значение возвращается прописью")
    void checkSpellNumberTest() {
        Map<String, Object> spellNumberData = createSpellNumberData(254, "и");

        Response response = converterSpellNumber(spellNumberData, SC_OK);
        checkPhrase(response, "двести пятьдесят четыре");
        checkParsed(response);
    }

    @Test
    @AllureId("24883")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter")})
    @DisplayName("Возвращение фамилии И.О. из Имя Отчество Фамилия")
    @Description("Проверить, что возвращается фамилия И.О.")
    void checkFioFromIof() {
        Map<String, Object> fioData = createFioFromIofData("Василий Иванович Иванов");

        Response response = converterFioFromIof(fioData, SC_OK);
        checkPhrase(response, "Иванов В.И.");
        checkParsed(response);
    }

    @Test
    @AllureId("24878")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter")})
    @DisplayName("Конвертация текста с сохранением результатов")
    @Description("Проверить, что происходит конвертация текста с сохранением результатов")
    void checkCreationTextAndSavingResults() {
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH, "saveTxtResult.pdf");
        FilenetDestination filenetDestination = FilenetDestination.builder()
                .fileName("saveTxtResult.pdf")
                .fileType("default")
                .folderGuid(getIdValue("FOLDER_ID_REPORTER"))
                .versionSeriesGuid(getIdValue("FILE_ID_PDF_SAVE"))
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
        fileDownloadManager.downloadAndValidateFile(response);
        fileDownloadManager.checkPdfFileContent("saveTxtResult.pdf", "Проверка конвертации текста");
        clearTempDirectory(TEMP_PATH);
    }

    @Test
    @AllureId("24884")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("positive"), @Tag("platform")})
    @DisplayName("ИОФ преобразовывается в ИОФ краткое")
    @Description("Проверить, что возвращает И.О. Фамилия \"Т.Т. Петренко\" из Имя Отчество Фамилия \"Тест Тестович Петренко\"")
    void morphologicalTransformationsInIofBriefly() throws IOException {
        MorpherRequest morpherRequest = new MorpherRequest()
                .setPhrase("Тест Тестович Петренко");
        String expectedResponse = readStringFromFile(getDocumentValue("REPORTER_V1_MORPHER_ABBR_IOF_RESPONSE"));
        Response response = ReporterSteps.morphologicalTransformationsInIofBriefly(morpherRequest, SC_OK);
        checkJsonEquality("Проверить, что возвращает И.О. Фамилия \"Т.Т. Петренко\" из Имя Отчество Фамилия \"Тест Тестович Петренко\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24885")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("positive"), @Tag("platform")})
    @DisplayName("ФИО преобразовывается в формат ИОФ")
    @Description("Проверить, что возвращает ИОФ \"Т.Т. Петренко\" из ФИО \"Петренко Тест Тестович\"")
    void morphologicalTransformationsOfTheIofBrieflyFromTheFio() throws IOException {
        MorpherRequest morpherRequest = new MorpherRequest()
                .setPhrase("Петренко Тест Тестович");
        String expectedResponse = readStringFromFile(getDocumentValue("REPORTER_V1_MORPHER_ABBR_IOF_ROM_FIO_RESPONSE"));
        Response response = ReporterSteps.morphologicalTransformationsOfTheIofBrieflyFromTheFio(morpherRequest, SC_OK);
        checkJsonEquality("Проверить, что возвращает И.О. Фамилия \"Т.Т. Петренко\" из Имя Отчество Фамилия \"Тест Тестович Петренко\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24881")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Определить части десятичной дроби")
    @Description("Проверить, что приходит ответ с разделёнными частями дроби")
    void determineThePartsOfDecimalFraction() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("REPORTER_V1_MATCH_PARSE_RUB_KOP"));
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
        RequestParameter requestParameter = new RequestParameter()
                .setPhrase(getRandomMenWord());
        GenderModel genderModel = ReporterSteps.determineTheGenderOfTheNounPhrase(requestParameter, SC_OK);
        checkGenderMasculine("мужской", genderModel);
    }

    @Test
    @AllureId("24888")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("positive"), @Tag("platform")})
    @DisplayName("Определить род среднего словосочетания")
    @Description("Проверить, что приходит ответ с средним родом в словосочетании")
    void determineTheGrammaticalGenderOfNounPhrase() throws IOException {
        RequestParameter requestParameter = new RequestParameter()
                .setPhrase("утверждаемое документа");
        String expectedResponse = readStringFromFile(getDocumentValue("REPORTER_V1_MORPHER_GET_GENDER_RESPONSE"));
        Response response = ReporterSteps.determineTheGrammaticalGenderOfNounPhrase(requestParameter, SC_OK);
        checkJsonEquality("Проверить, что приходит ответ с мужским родом",
                expectedResponse, response);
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
    @DisplayName("Определить ФИО краткое \"Тестов Тест Тестович\"")
    @Description("Проверить, что приходит ФИО краткое \"Тестов Т.Т.\"")
    void fullName() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("REPORTER_V1_MORPHER_ABBR_FIO_RESPONSE"));
        Response response = ReporterSteps.fullName(SC_OK);
        checkJsonEquality("Проверить, что приходит ФИО краткое \"Тестов Т.Т.\"",
                expectedResponse,
                response);
    }
}
