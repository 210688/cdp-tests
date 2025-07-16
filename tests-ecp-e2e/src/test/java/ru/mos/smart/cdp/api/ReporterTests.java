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
import models.cdp.reporter.pdf.AddPdfPageNumberOrLabel;
import models.cdp.reporter.pdf.PdfPageRequest;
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
import static utils.RandomUtils.createTextFileWithContent;
import static utils.RandomUtils.getRandomMenWord;

@Epic("OASI")
@Feature("CDP")
@Story("REPORTER")
public class ReporterTests {

    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "filesForTemp").toString();
    private static final String FILE_NAME = "Для reporter.pdf";
    private static final String SYSTEM_CODE = "AUTOTEST";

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
    @AllureId("20301")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter")})
    @DisplayName("Превью результата конвертации Html")
    @Description("Проверить, что создаётся файл на превью результата конвертации html")
    void previewResultConverterFromHtml() {
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH, FILE_NAME);
        ConverterData converterData = new ConverterData()
                .setDstFileFormat("pdf")
                .setDstFileName("Для reporter.pdf")
                .setHtml("Проверка работы конвертации html");
        Response response = converterFromHtmlRequest(converterData, SC_OK);
        fileDownloadManager.downloadAndValidateFile(response);
        fileDownloadManager.checkPdfFileContent(FILE_NAME, "Проверка работы конвертации html");
        clearTempDirectory(TEMP_PATH);
    }

    @Test
    @AllureId("20274")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter")})
    @DisplayName("Конвертация Html с сохранением результатов")
    @Description("Проверить, что создаётся конвертация Html с сохранением результатов")
    void checkCreationHtmlAndSavingResults() {
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH, "saveHtmlResult.pdf");
        FilenetDestination filenetDestination = FilenetDestination.builder()
                .fileName("saveHtmlResult.pdf")
                .fileType("string")
                .folderGuid(getIdValue("FOLDER_ID_REPORTER"))
                .versionSeriesGuid(getIdValue("FILE_ID_HTML_SAVE"))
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
        fileDownloadManager.checkPdfFileContent("saveHtmlResult.pdf", "проверка сохранения результата\n");
        clearTempDirectory(TEMP_PATH);
    }

    // @Test
    @Flaky
    @AllureId("20297")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform"), @Tag("flakyTest")})
    @DisplayName("Конвертация документа Word (Html, Rtf) с сохранением результатов")
    @Description("Проверить, что происходит конвертация документа Word (Html, Rtf) с сохранением результатов")
    void checkCreationWordAndSavingResults() {
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH, "saveWordResult.pdf");
        FilenetDestination filenetDestination = FilenetDestination.builder()
                .fileName("saveWordResult.pdf")
                .fileType("string")
                .folderGuid(getIdValue("FOLDER_ID_REPORTER"))
                .build();

        ConverterDataSave converterData = ConverterDataSave.builder()
                .dstFileFormat("PDF")
                .filenetDestination(filenetDestination)
                .srcVersionSeriesGuid(getIdValue("FILE_ID_CONVERTER"))
                .build();

        FileInfoResponse fileInfoResponse = saveResultConverterWord(converterData, SC_OK);
        String versionSeriesGuid = fileInfoResponse.getVersionSeriesGuid();
        FileFolderData fileFolderDataInfoData = setFileIdRequestData(versionSeriesGuid, SYSTEM_CODE);
        Response response = getLinkFileDownloading(fileFolderDataInfoData, SC_OK);
        fileDownloadManager.downloadAndValidateFile(response);
        fileDownloadManager.checkPdfFileContent("saveWordResult.pdf", "Проверка конвертации doc\n");
        clearTempDirectory(TEMP_PATH);
    }


    // @Test
    @Flaky
    @AllureId("20290")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("cdp"), @Tag("flakyTest")})
    @DisplayName("Добавить номера страниц или надписей на страницы pdf-файла и запись результата в хранилище")
    @Description("Проверить, что создаётся добавление номеров страниц или надписей на страницы pdf-файла и запись результата в хранилище")
    void checkAddPdfPageNumberOrLabel() {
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
                        .folderGuid(getIdValue("FOLDER_ID_REPORTER"))
                        .versionSeriesGuid(getIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW"))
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
                .versionSeriesGuid(getIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW"))
                .build();

        FileInfoResponse fileInfoResponse = savePdfWithPageNumbersOrLabels(addPdfPageNumberOrLabel, SC_OK);
        String versionSeriesGuid = fileInfoResponse.getVersionSeriesGuid();
        FileFolderData fileFolderDataInfoData = setFileIdRequestData(versionSeriesGuid, SYSTEM_CODE);
        Response response = getLinkFileDownloading(fileFolderDataInfoData, SC_OK);
        fileDownloadManager.downloadAndValidateFile(response);
        fileDownloadManager.checkPdfFileContent("addPdfPageNumber.pdf", " стр. 1 из 2");
        clearTempDirectory(TEMP_PATH);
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

    //@Test
    @Flaky
    @AllureId("20252")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform"), @Tag("cdp"), @Tag("flakyTest")})
    @DisplayName("Превью результата конвертации Word (Html, Rtf)")
    @Description("Проверить, что создаётся файл для превью результата конвертации Word (Html, Rtf)")
    void previewResultConverterFromDoc() {
        //String expectedResponse = readStringFromFile(getDocumentValue("FILE_ID_CONVERTER"));
        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "Для теста.pdf");
        ConverterData converterData = new ConverterData()
                .setDstFileFormat("pdf")
                .setDstFileName("Для теста.pdf")
                .setSrcVersionSeriesGuid(getIdValue("FILE_ID_CONVERTER"));
        Response response = converterFromWordRequest(converterData, SC_OK);
        downloadManager.downloadAndValidateFile(response);
        downloadManager.checkPdfFileContent("Для теста.pdf", "Проверка конвертации doc");
        clearTempDirectory(TEMP_PATH);
    }


    /*    @Test
        void searchFiless() {
            List<String> ids = List.of(
                    "7189d633-454e-42ff-b18a-2c0461edc8b4",
                    "be50a397-2511-4ffa-8168-85f837a62b66",
                    "69132ae9-dc31-4f9b-a974-3dbba256c8ed",
                    "fe7e201a-5e64-4021-bed0-d60a125c07cd",
                    "e9edf093-1719-49e6-b1cf-4e7a4ba258f1",
                    "c8f14488-7315-4149-8ac7-751a15766d4a",
                    "76d449fe-4159-4d2f-8812-a1d4a01a6fed",
                    "b0726751-4d8a-4437-afac-030804a32c53",
                    "409543b1-ccd1-4dca-90f7-fb5f906b770a",
                    "2d6ca48f-1622-409b-a31b-98acc7c330cd",
                    "8181f922-fb22-4896-bc18-b9c517e33b7a",
                    "fafdc198-c181-45aa-8b6c-f43b39a1e930",
                    "72451cda-a737-4f3b-bccf-9e49f5a33f59",
                    "b5f23a2c-1c18-4785-a244-bd10a6a2fb7a",
                    "f2edc8f7-4fba-4986-9311-1345ad37a36e",
                    "e31124c2-a2bf-49cb-bf5f-e983238e2072",
                    "090dd365-137a-4abc-a657-9debc71e7d56",
                    "46e35fad-e374-481a-b403-b40f8aafc0e3",
                    "b1cdb4a5-bb3b-48a5-b1b3-e79b222a1fe4",
                    "15c9dd97-b77d-4ef7-91b1-563123d386ba",
                    "fff10939-fabf-4fe3-a6f4-b8a0ceb83a71",
                    "0f1c8484-7edd-4437-b74f-7a50c88b2663",
                    "b3843e51-fbe1-450b-9cc4-4f088f04c539",
                    "4de812cd-d251-4f04-abee-9a23aa856db8",
                    "e1602a60-b0ff-4583-bd5d-a7b6a3c82e54",
                    "797ebbd4-79de-4ade-a88b-e3a4d768986e",
                    "636bc9fc-7e6a-43f5-8d01-04fd16b91207",
                    "6d6672c9-2f53-4214-8966-2e0f4d2b5ee6",
                    "8d494d84-bb7e-413e-aff8-ee56ea75e074",
                    "dc165715-1cae-4684-b7cb-35a71b24c2ae",
                    "46ed5175-868b-4c60-8bb0-fd0571c39eb2",
                    "040d88ed-05a8-4ca2-ba4b-aca06ab8d092",
                    "e944f115-ade8-4f15-95a4-0655cb36833a",
                    "67fd92b9-fe7f-4987-811f-8999e39cad9a",
                    "2b5b485d-bdd9-4478-b748-8603e342408b",
                    "0c9eb710-29d1-42d9-88d9-25d13f7a1f46",
                    "47551cd0-1384-4e5f-bea6-4dad997c6e2a",
                    "863f1af6-8fdc-4a53-acb3-55191ae3fcf8",
                    "4a57c862-3bc1-4179-94fe-8a62e838c454",
                    "5c02c45a-71b9-47f5-9f59-ec0d0afb9ae4",
                    "5084a798-bd47-4980-92e3-d57ac3c24ee0",
                    "dff3af58-76e3-4c9c-a3bd-33a7e7b55441",
                    "c31184fe-86c4-4b40-9ba9-9caefcd1297e",
                    "b3ce84f8-b041-43ad-a43f-d0732bde15d6",
                    "d0726c96-6342-4437-ae3f-2be2b9b3b8a8",
                    "23271098-2266-4211-8838-29d6142fb72e",
                    "243d4423-2451-4f99-9839-889feaf58946",
                    "c6ce3080-02bc-4b2c-a6d1-fc48b199efc0",
                    "ebe5765c-0db9-4a8f-ac1a-426dd4aff672",
                    "a07c1b85-6033-45af-b034-0b2d9f436565",
                    "47c89614-5033-4eb4-816c-06bbb4509f8c",
                    "c235918b-56c8-4a35-beb1-4b609c8a91d3",
                    "9559df4b-b34b-4109-b87c-97cf0389aefa",
                    "1d9a6736-75ff-4716-8729-7401a796070b" ,
                    "28aaca44-6d27-4791-850e-d90aa8fc72d2" ,
                    "35ec9c69-2003-4119-925d-904a212c18ab" ,
                    "42053021-d11c-4557-a7f0-26e24ed98d54" ,
                    "b7e65557-8a1a-4495-a88f-64f2d289e2c2" ,
                    "29dc43bc-9fc4-4fec-a48d-38b9e0f51b6f" ,
                    "c9eae2d1-1230-49c4-93c0-84f45df9d502" ,
                    "fd292925-894a-46d9-936f-cfc66276a549" ,
                    "75c24a53-300e-415e-a6e3-644d0fb6f6bf" ,
                    "f3885ba9-9af3-4826-967f-5695f7ccac28" ,
                    "ec0d9b18-3b71-491b-abac-d020cf759f76" ,
                    "c423f0c9-982a-4a1f-a993-03ef6e723582" ,
                    "4c71edf4-bb7a-4150-bef9-609a923aa7b5" ,
                    "3cace47d-88de-490c-a763-e6db11e5ce3a" ,
                    "665b1d21-cb1d-40a2-93a3-22c3023c1247" ,
                    "b6a59db6-0ddf-4004-9bb1-ef4b714d6d78" ,
                    "035409bc-0a83-41b5-8301-a6ba804a76cd" ,
                    "e4b999d2-b59a-4713-a532-5205e6c2455f" ,
                    "1845703f-7b6a-4a42-8e9e-11fb1545c2d9" ,
                    "7fdfe20a-dade-4059-9ac5-7e10347a921c" ,
                    "91576bec-6bba-462c-9112-0d975a774bdb" ,
                    "ce2c0077-ab0c-4c47-98f0-bad92de3bc1e" ,
                    "8e14b96a-0526-49ff-9f84-c238107c7903" ,
                    "abea27e2-df4e-4d5d-ae92-a094b7088ad0" ,
                    "2a008e08-20b2-49ae-a670-276fd5a8ddae" ,
                    "b44b6d98-47af-4f88-ba06-d53c9d5ca7df" ,
                    "b57b808c-ed8c-4a65-bc02-45b077aa32f3" ,
                    "5a1be5d2-cc3f-468e-bc0a-54621e9f7c07" ,
                    "0bf32379-aff1-4027-bf2a-8eb973b00278" ,
                    "adedcdd8-69a9-4f98-88f2-a84f21b8f17c" ,
                    "874953fe-a608-4c6f-aa71-4fb80ba26111" ,
                    "776854e0-c895-4a50-9737-4fb5d4daa993" ,
                    "241b3ae3-c034-4358-9f37-e6a42e718ff2" ,
                    "901f78b5-bed3-4b82-8a61-eabd853476df" ,
                    "8c609f26-bc52-4fe3-8197-63f737f5f7b3" ,
                    "8549e5eb-94f1-421f-aa46-2a12fe11ee88" ,
                    "b8d0a92a-4ca9-4cf1-a951-118510469b79" ,
                    "479348ef-e185-4d35-9273-750445fbbec8" ,
                    "9296effb-2736-42df-987a-cfd8ba450909" ,
                    "b3687e1f-e553-4351-8f02-8d5c90c21391" ,
                    "70749f3a-9e21-4739-986d-a0c76ded3049" ,
                    "7dc5d257-39d4-4193-8c3c-569aec194d1d" ,
                    "23d43931-ceed-4cbb-ac48-63a309f97a0e" ,
                    "bbfa4bb4-7022-4e75-8a93-34c9905cbbb5" ,
                    "cd87204e-748f-48c1-80b1-ad070afdf66a" ,
                    "ed399430-da5e-4e2f-ad32-93fd0c5507bc" ,
                    "48508e79-00e3-4f73-97c4-8191d6dee34b" ,
                    "36aa646c-517d-4748-afe8-a5bdfcdf060c",
                    "daee3f84-6113-4075-bd84-ce33ffb91ea3",
                    "1eab2532-a26f-48aa-a94f-bc511db4f872",
                    "b70d176f-3145-4188-9233-10553c513fa1",
                    "cf52c4dc-c01a-4f9f-9844-8f9ebb501d66",
                    "98438f03-2268-4adb-9d4d-4515bde4d81c",
                    "97d6b9a6-a4ad-447d-849e-dee84f3c9425",
                    "24063603-72b2-4a91-9118-93ea1f0ef5cc",
                    "4a786aee-030a-4523-90d6-1fe0d7f8bf2f",
                    "6572be22-e56d-43cd-8178-2eab0cdfa96a",
                    "cddbebf3-3675-4c2f-b42f-cd1034465f21",
                    "a1c5b0c5-9d2d-4516-8f0e-1f80111e6a03",
                    "06e23f46-aebd-4df3-80ef-e95e54de1931",
                    "55f19d4a-781e-46f6-a7e9-9d5bfb9e7be1",
                    "2bc33525-b553-4dd4-8710-f9dadf1bac3d",
                    "6239a58f-e2af-4baf-99db-4516e7cd8979",
                    "ea07cb2f-74f3-4a33-9d51-252ef6b6cac3");

            Response response = searchFiles(200);
            printAllFiles(response);
    *//*        List<Response> responses = deleteFilesByIds(ids, 204);

        for (Response r : responses) {
            System.out.println("Удаление id = " + r.statusCode());
        }*/

    @Test
    @AllureId("20272")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("flakyTest"), @Tag("platform")})
    @DisplayName("Превью результата добавления номеров страниц или надписей на страницы pdf-файла")
    @Description("Проверить, что создаётся файл превью результата добавления номеров страниц или надписей на страницы pdf-файла")
    void checkCreateAddPdfPageNumberOrLabelFile() {
        FileFolderData defaultFolder = defaultFolderForTests("FOLDER_ID");
        File file = createTextFileWithContent(
                TEMP_PATH,
                "addPdfPageNumber",
                "test text preview",
                "pdf"
        );
        FilesInfoWrapperResponse filesResponse = uploadFileInFolder(defaultFolder, file);
        String fullFileId = getFileId(filesResponse);
        String trimmedFileId = getTrimmedFileId(fullFileId);
        System.out.println(trimmedFileId);

/*        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "addPdfPageNumber.pdf");
        PdfPageResponse pdfPageResponse = PdfPageResponse.builder()
                .fontDefinition(builder()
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
                .versionSeriesGuid(getIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW"))
                .build();

        Response response = previewResultAddPage(pdfPageResponse, SC_OK);
        downloadManager.downloadAndValidateFile(response);*/



/*        FileDownloadManager downloadManager = new FileDownloadManager(TEMP_PATH, "addPdfPageNumber.pdf");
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
                .versionSeriesGuid(getIdValue("FILE_ID_FOR_ADD_PDF_PREVIEW"))
                .build();

        Response response = previewResultAddPage(pdfPageResponse, SC_OK);
        downloadManager.downloadAndValidateFile(response);
        //downloadManager.checkPdfFileContent("addPdfPageNumber.pdf", "Страница 1 из 2");
        //clearTempDirectory(TEMP_PATH);*/
    }

/*    @Test
    @AllureId("20280")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp")})
    @DisplayName("Создать новый файл в папке")
    @Description("Проверить, что при отправке запроса в ответ приходят аттрибуты файла, 'id', 'имя' и 'размер'")
    void createFileInFolder() {
        final String NEW_FILE_RANDOM_NUMBER = generateUniqueFileNameForAutotest();
        final int EXPECTED_FILE_SIZE = 12408;
        FileFolderData defaultFolder = defaultFolderForTests();

        FilesInfoWrapperResponse filesResponse = uploadFileInFolder(defaultFolder, file);
        String fullFileId = getFileId(filesResponse);
        String trimmedFileId = getTrimmedFileId(fullFileId);
        FilesInfoWrapperResponse fileAttributes = findFileForParameters(defaultFolder);
        checkAttributesFileInFolder(fileAttributes,
                fullFileId,
                NEW_FILE_RANDOM_NUMBER + ".docx",
                EXPECTED_FILE_SIZE);
        removeFileFromFolder(trimmedFileId);
        clearTempDirectory(TEMP_PATH);
    }*/

    //@Test
    @Flaky
    @AllureId("20263")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("flakyTest"), @Tag("platform")})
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


    //@Test
    @Flaky
    @AllureId("20300")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform"), @Tag("flakyTest"), @Tag("oasi")})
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

    //@Test
    @Flaky
    @AllureId("20262")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("reporter"), @Tag("platform"), @Tag("flakyTest")})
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
    @DisplayName("ФИО кратко")
    @Description("Проверить, что приходит ФИО кратко")
    void fullName() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("REPORTER_V1_MORPHER_ABBR_FIO_RESPONSE"));
        Response response = ReporterSteps.fullName(SC_OK);
        checkJsonEquality("Проверить, что приходит ФИО кратко",
                expectedResponse,
                response);
    }
}
