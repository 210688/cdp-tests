package ru.mos.smart.cdp.api;

import api.steps.cdp.fileStore.FileStoreSteps;
import com.fasterxml.jackson.databind.JsonNode;
import helpers.junit.annotations.Defect;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.erknm.ErknmData;
import models.cdp.filestore.*;
import models.cdp.filestore.fileAttrs.FileAttrsResponse;
import models.cdp.filestore.fileInfo.FilesInfoListResponse;
import models.cdp.filestore.fileInfo.FilesInfoWrapperResponse;
import models.cdp.filestore.sign.attributes.SignAttrResponseItem;
import models.cdp.zip.ZipRequest;
import models.cdp.zip.ZipRequest.ZipDestination;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.download.FileDownloadManager;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static api.steps.cdp.fileStore.CheckFilesAttributes.checkAttributesFileInFolder;
import static api.steps.cdp.fileStore.CheckFilesAttributes.checkFileNames;
import static api.steps.cdp.fileStore.FileStoreSteps.*;
import static data.enums.FilestoreDataForDifferentEnvironments.getIdValue;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.filestore.Elements.getFileId;
import static helpers.filestore.Elements.getTrimmedFileId;
import static helpers.filestore.FileStoreHelper.*;
import static helpers.filestore.FilestoreCreateFolderHelper.createFolderBasedOnEnvironment;
import static java.lang.System.getProperty;
import static java.nio.file.Paths.get;
import static java.util.Collections.singletonList;
import static org.apache.http.HttpStatus.*;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.ErrorMessageApi.DELETE_FOLDER_FILESTORE;
import static utils.FileUtils.readStringFromFile;
import static utils.RandomUtils.*;
import static utils.SoftAssertUtils.assertAll;


@Epic("OASI")
@Feature("CDP")
@Story("FILESTORE")
public class FileStoreTest {
    final String SIGN_PATH = "src/test/resources/filesForTest/filestore/sign/12.sig";
    private static final Logger logger = LoggerFactory.getLogger(FileStoreTest.class);
    private static final String SYSTEM_CODE = "AUTOTEST";
    private static final int LENGTH = 5;
    private final String NEW_FILE_RANDOM_NUMBER = generateUniqueFileNameForAutotest();
    private static final int EXPECTED_FILE_SIZE = 12408;
    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "filesForTemp").toString();
    private static final String FILE_NAME = "download_test_file.docx";
    private static final int RANDOM_WORDS_COUNT = 5;

    private FileFolderData createFileRequest() {
        return new FileFolderData()
                .setSystemCode(SYSTEM_CODE);
    }

    @Test
    @AllureId("21160")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить историю изменения файла c несуществующим id")
    @Description("Проверить, что при получении ответа на запрос с несуществующим ID получаем сообщение об ошибке " +
            "\"Получить файл: ресурс не найден, Файл не найден\"")
    void executeRequestGetFileModificationHistory() {
        //FilestoreData errorMessage = getFileModificationHistory("fdfafdd0-1a25-41e6-a529-33e58e3eabd9", SC_NOT_FOUND);
        //checkErrorMessageFileNotFound(errorMessage, FILE_NOT_FOUND.content);
    }

    @Test
    @AllureId("21205")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("negative"), @Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Создать копию файла в той же папке с другим именем и изменить ее атрибуты с несуществующим данными")
    @Description("Проверить, что при отправке запроса с несуществующими данными, приходит  код 400 c ошибкой:" +
            " [Некорректный код системы: 1]")
    void executeDuplicateFileMethodWithIncorrectData() {
        FilestoreData userMessage = createACopyOfAFileInTheSameFolderWithADifferentName("1", "1", SC_BAD_REQUEST);
        checkFile(userMessage, "[Некорректный код системы: 1]");
    }

    @Test
    @AllureId("20280")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform"), @Tag("flaky")})
    @DisplayName("Создать новый файл в папке")
    @Description("Проверить, что при отправке запроса в ответ приходят аттрибуты файла, 'id', 'имя' и 'размер'")
    void createFileInFolder() {
        FileFolderData defaultFolder = defaultFolderForTests("FOLDER_ID");
        File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_NUMBER, EXPECTED_FILE_SIZE, "docx");
        FilesInfoWrapperResponse filesResponse = uploadFileInFolder(defaultFolder, file);
        String fullFileId = getFileId(filesResponse);
        System.out.println("Полученный полный ID файла: " + fullFileId);
        String trimmedFileId = getTrimmedFileId(fullFileId);
        System.out.println("Обрезанный ID файла: " + trimmedFileId);
        FilesInfoWrapperResponse fileAttributes = findFileForParameters(defaultFolder);
        System.out.println("Ответ findFiles: " + filesResponse);
        System.out.println("Найденные файлы: " + fileAttributes);
        System.out.println("Файлы в ответе findFiles: " + fileAttributes.getFiles());
        for (FilesInfoListResponse file1 : fileAttributes.getFiles()) {
            System.out.println("Найденный ID: " + file1.getId() + ", Имя: " + file1.getName() + ", Размер: " + file1.getSize());
        }
        checkAttributesFileInFolder(fileAttributes,
                fullFileId,
                NEW_FILE_RANDOM_NUMBER + ".docx",
                EXPECTED_FILE_SIZE);
        removeFileFromFolder(trimmedFileId);
        clearTempDirectory(TEMP_PATH);

    }

    @Test
    @AllureId("20268")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Переместить файл в папку")
    @Description("Проверить, что создаётся перемещение файла в папку")
    void updateNameFileInFolder() {
        FileFolderData defaultFolder = defaultFolderForTests("FOLDER_ID");
        File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_NUMBER, EXPECTED_FILE_SIZE, "docx");
        FilesInfoWrapperResponse filesResponse = uploadFileInFolder(defaultFolder, file);
        String fullFileId = getFileId(filesResponse);
        String trimmedFileId = getTrimmedFileId(fullFileId);
        FileFolderData fileFolderDataInfoData = setFileIdAndFolderId(trimmedFileId, getIdValue("FOLDER_FOR_COPY_FILE"), SYSTEM_CODE);
        FilesInfoWrapperResponse idFileMove = moveFile(fileFolderDataInfoData, SC_OK);
        checkAttributesFileInFolder(idFileMove, fullFileId, NEW_FILE_RANDOM_NUMBER + ".docx", 12408);
        assertAll();
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);
    }

    @Test
    @AllureId("20276")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Переименовать файл и изменить его атрибуты")
    @Description("Проверить, что при создании переименовывается файл и изменяются его атрибуты")
    void renameFileInFolder() {
        FileFolderData defaultFolder = defaultFolderForTests("FOLDER_ID");
        File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_NUMBER, EXPECTED_FILE_SIZE, "docx");
        FilesInfoWrapperResponse filesResponse = uploadFileInFolder(defaultFolder, file);
        String fullFileId = getFileId(filesResponse);
        String trimmedFileId = getTrimmedFileId(fullFileId);
        FileFolderData fileFolderData = setFileIdRequestData(trimmedFileId, SYSTEM_CODE);
        FileAttrsResponse newRandomFileName = new FileAttrsResponse()
                .setNewFileName(getRandomStringText(5));

        FilesInfoWrapperResponse fileAttributes = renameAttributesFileInFolder(fileFolderData, newRandomFileName, SC_OK);
        checkAttributesFileInFolder(fileAttributes,
                fullFileId,
                newRandomFileName.getNewFileName(),
                EXPECTED_FILE_SIZE);
        assertAll();
        removeFileFromFolder(trimmedFileId);
        clearTempDirectory(TEMP_PATH);
    }

    /*@Test
    @AllureId("25941")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("prod")})
    @DisplayName("Удаление файлов в папке по маске")
    @Description("Проверить, что удаляются файлы в папке по маске")
    void removeFilesInFolderByMask() {
        try {
            String folderId = System.getenv("FOLDER_ID");
            FileFolderData defaultFolder = setFolderById(folderId, SYSTEM_CODE);
            String jsonResponse = getFileInFolderByMask(defaultFolder, SC_OK);

            JsonNode filesArray = new ObjectMapper().readTree(jsonResponse).path("files");

            if (!filesArray.isArray() || filesArray.isEmpty()) {
                logger.info("Файлы не найдены.");
                return;
            }

            Pattern filePattern = Pattern.compile(".*_autotest.*");

            List<String> fileIdsToRemove = StreamSupport.stream(filesArray.spliterator(), false)
                    .filter(file -> filePattern.matcher(file.path("name").asText()).matches())
                    .peek(this::logFileDetails)
                    .map(file -> file.path("id").asText().split(";")[0])
                    .toList();

            for (String fileId : fileIdsToRemove) {
                //removeFile(fileId);
            }
        } catch (Exception e) {
            logger.error("Ошибка при удалении файлов: ", e);
        }
    }*/

    private void logFileDetails(JsonNode file) {
        String fileName = file.path("name").asText();
        String fileId = file.path("id").asText().split(";")[0];
        logger.info("Найден файл для удаления: имя = {}, ID = {}", fileName, fileId);
    }

    private void removeFile(String fileId) {
        removeFileFromFolder(fileId);
    }

    @Test
    @AllureId("20256")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp")})
    @DisplayName("Получить описание файла")
    @Description("Проверить, что приходит описание файла")
    void getFileInfoForId() {
        FileFolderData fileFolderDataInfoData = setFileIdRequestData(getIdValue("FILES_ID_INFO"), SYSTEM_CODE);
        FilesInfoWrapperResponse fileInfoData = getFileInfo(fileFolderDataInfoData, SC_OK);
        String fullFileId = getFileId(fileInfoData);
        checkAttributesFileInFolder(fileInfoData,
                fullFileId,
                "converter.doc",
                22528);
        assertAll();
    }

    @Test
    @AllureId("20287")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить файл на просмотр (без скачивания)")
    @Description("Проверить получение содержимого файла в ответе")
    void getFileForViewWithoutDownloading() {
        FileFolderData fileFolderDataInfoData = setFileIdRequestData(getIdValue("FILES_ID_INFO"), SYSTEM_CODE);
        Response response = getFileWithoutDownloading(fileFolderDataInfoData, SC_OK);
        checkViewFileNotDownload(response);
    }

    @Test
    @AllureId("20303")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить ссылку на скачивание файла если файл присутствует в папке")
    @Description("Проверить, что файл доступен и скачивается")
    void getLinkToDownloadFileIfFilePresentFolder() {
        final Path downloadPath = Path.of(TEMP_PATH);

        FileFolderData fileFolderDataInfoData =
                setFileIdRequestData(getIdValue("FILES_ID_INFO"), SYSTEM_CODE);

        FileDownloadManager fileDownloadManager =
                new FileDownloadManager(downloadPath, FILE_NAME);

        Response response =
                getLinkFileDownloading(fileFolderDataInfoData, SC_OK);

        fileDownloadManager.downloadAndValidate(response);

        clearTempDirectory(TEMP_PATH);
    }

    @Test
    @AllureId("20279")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp")})
    @DisplayName("Получить файл в папке по имени")
    @Description("Проверить, что получаем файл в папке по имени")
    void getFileInFolderByName() {
        FileFolderData fileFolderDataInfoData = createFileRequest();
        FileByNameRequest attrFileInfo = setParentFolderId("converter.doc", getIdValue("FOLDER_ID_REPORTER"));
        FilesInfoWrapperResponse fileAttributes = getFileByName(attrFileInfo, fileFolderDataInfoData, SC_OK);
        String fullFileId = getFileId(fileAttributes);
        checkAttributesFileInFolder(fileAttributes,
                fullFileId,
                "converter.doc",
                22528);
        assertAll();
    }

    @Test
    @AllureId("20288")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Обновить файл в папке с аналогичным именем")
    @Description("Проверить, что при обновлении существующего файла с одинаковым именем в папке файлу присваивается версия файла")
    void updateFileInFolder() {
        String folderId = getIdValue("FOLDER_ID");
        String fileId = getIdValue("CREATE_SIGN_FILE");
        File file = new File("src/test/resources/filesForTest/filestore/documents/PDF-TEST.pdf");
        FileFolderData fileFolderData = new FileFolderData()
                .setDocTypeID("default")
                .setFolderId(folderId)
                .setSystemCode(SYSTEM_CODE);
        Documents filesAtrr = updateFile(fileFolderData, file, SC_OK);
        checkNameUpdateFile(filesAtrr, "PDF-TEST.pdf");
        FileFolderData fileHistoryInfo = new FileFolderData()
                .setFileId(fileId)
                .setSystemCode(SYSTEM_CODE);
        VersionModel versionModel = getHistoryFile(fileHistoryInfo, SC_OK);
        checkVersionFile(versionModel, "1.0");
    }

    @Test
    @AllureId("20294")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp")})
    @DisplayName("Копировать файл в папку")
    @Description("Проверить, что создаётся файл с новым ID при копировании в папку")
    void checkCopyFileInFolder() {
        FileFolderData defaultFolder = defaultFolderForTests("FOLDER_ID");
        File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_NUMBER, EXPECTED_FILE_SIZE, "docx");

        FilesInfoWrapperResponse fileAttributes = uploadFileInFolder(defaultFolder, file);
        String fullFileId = getFileId(fileAttributes);
        String trimmedFileId = getTrimmedFileId(fullFileId);
        FileFolderData fileFolderDataInfoData = setFileIdAndFolderId(trimmedFileId, getIdValue("FOLDER_FOR_COPY_FILE"), SYSTEM_CODE);
        FilesInfoWrapperResponse copyFile = copyFileInFolder(fileFolderDataInfoData, SC_OK);
        String idCopyFile = getFileId(copyFile);
        String trimmedCopyFileId = getTrimmedFileId(idCopyFile);
        checkAttributesFileInFolder(copyFile, idCopyFile, NEW_FILE_RANDOM_NUMBER + ".docx", 12408);
        assertAll();
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);
        removeFileFromFolder(trimmedCopyFileId);
    }

    @Test
    @AllureId("23478")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Создание дочерней папки")
    @Description("Проверить, что создаётся дочерняя папка")
    void createFolder() {
        String description = "Папка для проверки перемещения папки";
        String folderName = generateUniqueFileNameForAutotest();
        FolderData folderData = createFolderBasedOnEnvironment(description, folderName);

        FileFolderData fileFolderDataInfoData = createFileRequest(null);
        FileStoreSteps.createFolder(folderData, fileFolderDataInfoData, SC_OK);
        String folderId = folderData.getId();
        FileFolderData fileFolderData = createFileRequest(folderId);
        deleteFolder(fileFolderData, SC_NO_CONTENT);
    }

    private FileFolderData createFileRequest(String folderId) {
        FileFolderData fileFolderData = new FileFolderData()
                .setSystemCode(FileStoreTest.SYSTEM_CODE);
        if (folderId != null) {
            fileFolderData.setFolderId(folderId);
        }
        return fileFolderData;
    }

    @Test
    @AllureId("20283")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp")})
    @DisplayName("Поиск файлов по идентификаторам")
    @Description("Проверить, что осуществляется поиск файлов по идентификаторам")
    void checkSearchFilesForIdentification() {
        FileFolderData fileId = new FileFolderData()
                .setSystemCode(SYSTEM_CODE);
        FilesInfoWrapperResponse fileAttributes = getFileForIdentificator(fileId, SC_OK);
        String fullFileId = getFileId(fileAttributes);
        checkAttributesFileInFolder(fileAttributes,
                fullFileId,
                "converter.doc",
                22528);
        assertAll();
    }

    @Test
    @AllureId("20293")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Создать копию файла в той же папке с другим именем и изменить ее атрибуты")
    @Description("Проверить, что создаётся копия файла в той же папке с другим именем")
    void checkCreateCopyFileInFolder() {
        FileFolderData fileData = setFileIdRequestData(getIdValue("DOUBLE_FILE_ID"), SYSTEM_CODE);
        DocumentData doubleFileAttributes = new DocumentData()
                .setNewFileName(NEW_FILE_RANDOM_NUMBER);
        FilesInfoWrapperResponse fileAttributes = createDuplicateFileInFolder(doubleFileAttributes, fileData, SC_OK);
        String fileId = fileAttributes.getFiles().get(0).getId();
        String trimmedFileId = fileId.split(";")[0];
        FileFolderData fileDataInfo = setFileIdRequestData(trimmedFileId, SYSTEM_CODE);
        getFileModificationHistory(fileDataInfo, SC_OK);
        removeFileInFolder(fileDataInfo, SC_NO_CONTENT);
    }

    @Test
    @AllureId("20267")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Удалить файл из папки")
    @Description("Проверить, что файл удаляется из папки")
    void deleteFileInFolder() {
        FileFolderData fileAttrInfo = defaultFolderForTests("FOLDER_ID");
        File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_NUMBER, EXPECTED_FILE_SIZE, "docx");
        FilesInfoWrapperResponse fileAttributes = uploadFileInFolder(fileAttrInfo, file);
        String fullFileId = getFileId(fileAttributes);
        String trimmedFileId = getTrimmedFileId(fullFileId);
        removeFileFromFolder(trimmedFileId);
    }

    @Test
    @AllureId("20302")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp")})
    @DisplayName("Поиск файлов в папке по типу файлов")
    @Description("Проверить, что осуществляется поиск файлов в папке по типу файлов 'pdf' ")
    void checkSearchFilesForPdf() {
        FileFolderData fileFolderData = setFolderById(getIdValue("FOLDER_ID_TO_FILE_IN_MASK"), SYSTEM_CODE);
        fileFolderData
                .setDocTypeID("pdf");
        FilesInfoWrapperResponse listFilesInFolder = searchFileInFolderForIdentificator(fileFolderData, SC_OK);
        checkFileInFolder(listFilesInFolder);
        List<String> expectedNames = List.of("сonverter.pdf", "Проверка списка ЭП.pdf");
        checkFileNames(listFilesInFolder, expectedNames);
    }

    @Test
    @AllureId("20257")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Изменить атрибуты файла")
    @Description("Проверить, что изменяются атрибуты файла")
    void changeFileAttributes() {
        FileFolderData defaultFolder = defaultFolderForTests("FOLDER_ID");
        File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_NUMBER, EXPECTED_FILE_SIZE, "docx");
        FilesInfoWrapperResponse filesResponse = uploadFileInFolder(defaultFolder, file);
       /* String fullFileId = getFileId(filesResponse);
        String trimmedFileId = getTrimmedFileId(fullFileId);
        FileFolderData fileFolderData = setFileIdRequestData(trimmedFileId, SYSTEM_CODE);

        DeltaFileAttrs newFileRequestData = new DeltaFileAttrs()
                .setDescription("Изменение аттрибута");
        FilesInfoWrapperResponse attr = changeFileAttr(fileFolderData, newFileRequestData, SC_OK);
        checkDescriptionFile(attr, "Изменение аттрибута");

        VersionHistoryResponse historyFile = allVersionHistory(fileFolderData, SC_OK);
        checkHistoryModificationFile(historyFile, "admin");
        clearTempDirectory(TEMP_PATH);
        removeFileFromFolder(trimmedFileId);*/
    }

    @Test
    @AllureId("24286")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Изменить атрибуты папки folderTypeID, folderEntityID, folderSourceReference, description, folderIsHidden")
    @Description("Проверить, что изменяются атрибуты папки folderTypeID, folderEntityID, folderSourceReference, description, folderIsHidden")
    void changeFolderAttributes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("FILESTORE_V2_FOLDER_RESPONSE"));
        Response response = FileStoreSteps.changeFolderAttributes(getDocumentValue("FILESTORE_V2_FOLDER_ID"), "OASI", SC_OK);
        checkJsonEquality("Проверить, что изменяются атрибуты папки folderTypeID, folderEntityID," +
                " folderSourceReference, description, folderIsHidden", expectedResponse, response);
    }

    @Test
    @AllureId("24315")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Определить код системы \"AUTOTEST\", которой принадлежит папка")
    @Description("Проверить, что определяется код системы \"AUTOTEST\", которой принадлежит папка")
    void determineTheSystemCodeThatTheFolderBelongsTo() {
        String expectedResponse = "AUTOTEST";
        Response response = FileStoreSteps.determineTheSystemCodeThatTheFolderBelongsTo(getDocumentValue("FILESTORE_V2_FOLDER_SYSTEM_CODE_ID"), SC_OK);
        checkThatTheSystemCodeToWhichTheFolderBelongsIsDetermined(response, expectedResponse);
    }

    @Test
    @AllureId("24285")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Определить код системы \"AUTOTEST\", которой принадлежит файл")
    @Description("Проверить, что определяется код системы \"AUTOTEST\", которой принадлежит файл")
    void determineTheCodeOfTheSystemToWhichTheFileBelongs() {
        String expectedResponse = "AUTOTEST";
        Response response = FileStoreSteps.determineTheCodeOfTheSystemToWhichTheFileBelongs(getDocumentValue("FILESTORE_V2_FILES_SYSTEM_CODE_ID"), SC_OK);
        checkThatTheSystemCodeToWhichTheFolderBelongsIsDetermined(response, expectedResponse);
    }

    @Test
    @AllureId("24329")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Запустить процесс архивирования файлов по системе \"OASI\"")
    @Description("Проверить, что запускается процесс архивирования файлов по системе \"OASI\"")
    void startTheProcessOfArchivingFilesUsingTheOasiSystem() {
        ZipRequest zipRequest = new ZipRequest();
        zipRequest.setFileIds(singletonList("test"));
        ZipDestination destination = new ZipDestination()
                .setSplitArchive(true)
                .setZipFileDocEntityID("test")
                .setZipFileDocTypeID("test")
                .setZipFileFolderId("test")
                .setZipFileNameWithoutExt("test");
        zipRequest.setZipDestination(destination);
        Response response = FileStoreSteps.startTheProcessOfArchivingFilesUsingTheOasiSystem("OASI", zipRequest, SC_OK);
        checkThatTheProcessOfArchivingFilesUsingTheOasiSystemIsLaunched(response);
    }

    @Test
    @AllureId("24314")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Переименовать папку и изменить ее атрибуты в сервисе FILESTORE")
    @Description("Проверить, что переименовываются атрибуты newFolderName, folderTypeID, folderSourceReference, folderIsHidden, description в сервисе Переименовать папку и изменить ее атрибуты в сервисе FILESTORE")
    void renameFolderAndChangeItsAttributes() throws IOException {
        renameAndCheckFolderAttributes(
                "string",
                "string",
                true,
                "string",
                "string",
                "string!!!",
                "FILESTORE_V2_FOLDER_RENAME_FOLDER_RESPONSE",
                "FILESTORE_V2_FOLDER_RENAME_FOLDER_ID",
                "AUTOTEST",
                SC_OK
        );

        renameAndCheckFolderAttributes(
                "dbc69d5d-a042-4107-b13d-214114d0a3fb",
                "dbc69d5d-a042-4107-b13d-214114d0a3fb",
                false,
                "dbc69d5d-a042-4107-b13d-214114d0a3fb",
                "dbc69d5d-a042-4107-b13d-214114d0a3fb",
                "string???",
                "FILESTORE_V2_FOLDER_RENAME_FOLDER_RESPONSE_RENAME",
                "FILESTORE_V2_FOLDER_RENAME_FOLDER_ID",
                "AUTOTEST",
                SC_OK
        );
    }

    private void renameAndCheckFolderAttributes(
            String description,
            String folderEntityID,
            boolean isHidden,
            String sourceReference,
            String typeID,
            String newFolderName,
            String responseFileKey,
            String folderIdKey,
            String testName,
            int expectedStatusCode
    ) throws IOException {

        var deltaAttrs = buildDeltaFolderAttrs(description, folderEntityID, isHidden, sourceReference, typeID);
        var request = buildFolderRequest(deltaAttrs, newFolderName);
        var expectedResponse = readStringFromFile(getDocumentValue(responseFileKey));
        var response = FileStoreSteps.renameFolderAndChangeItsAttributes(
                request,
                getDocumentValue(folderIdKey),
                testName,
                expectedStatusCode
        );

        checkJsonEquality(
                "Проверить, что переименовываются атрибуты: newFolderName, folderTypeID, folderSourceReference, folderIsHidden, description",
                expectedResponse,
                response
        );
    }

    private FolderRequest buildFolderRequest(FolderRequest.DeltaFolderAttrs deltaAttrs, String newFolderName) {
        return new FolderRequest()
                .setDeltaFolderAttrs(deltaAttrs)
                .setNewFolderName(newFolderName);
    }

    private FolderRequest.DeltaFolderAttrs buildDeltaFolderAttrs(
            String description,
            String folderEntityID,
            boolean isHidden,
            String sourceReference,
            String typeID
    ) {
        return new FolderRequest.DeltaFolderAttrs()
                .setDescription(description)
                .setFolderEntityID(folderEntityID)
                .setFolderIsHidden(isHidden)
                .setFolderSourceReference(sourceReference)
                .setFolderTypeID(typeID);
    }


    @Test
    @AllureId("24313")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Переместить существующую папку в новую папку")
    @Description("Проверить, что происходит перемещение из папки \"ok\" в папку \"ok1\"")
    void moveFolderToAnotherFolder() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("FILESTORE_V2_FOLDER_MOVE_RESPONSE"));
        Response response = FileStoreSteps.moveFolderToAnotherFolder(
                getDocumentValue("FILESTORE_V2_FOLDER_MOVE_FOLDER_ID"), "AUTOTEST",
                getDocumentValue("FILESTORE_V2_FOLDER_MOVE_TARGET_FOLDER_ID"), SC_OK);
        checkJsonEquality("Проверить, что происходит перемещение из папки \"ok\" в папку \"ok1\"",
                expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("FILESTORE_V2_FOLDER_MOVE_RESPONSE_NOT"));
        Response responses = FileStoreSteps.moveFolderToAnotherFolder(
                getDocumentValue("FILESTORE_V2_FOLDER_MOVE_TARGET_FOLDER_ID"), "AUTOTEST",
                getDocumentValue("FILESTORE_V2_FOLDER_MOVE_FOLDER_ID"), SC_INTERNAL_SERVER_ERROR);
        checkJsonEquality("Проверить, что не происходит перемещение из папки \"ok1\" в папку \"ok\"",
                expectedResponses, responses);
    }

    @Test
    @AllureId("20292")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить родительскую папку")
    @Description("Проверить, что в ответе получаем родительскую папку")
    void getParentFolder() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("FILESTORE_V2_FILES_PARENT_FOLDER_RESPONSE"));
        Response response = FileStoreSteps.getParentFolder(getDocumentValue("FILESTORE_V2_FILES_PARENT_FOLDER_ID"), "AUTOTEST", SC_OK);
        checkJsonEquality("Проверить, что в ответе получаем родительскую папку",
                expectedResponse, response);
    }

    @Test
    @AllureId("20289")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить все ЭП файла в одном контейнере")
    @Description("Проверить, что в ответе получаем все ЭП файла в одном контейнере")
    void getAllEpOfFileInOneContainer() {
        final String fileName =
                "9F80BE82BEBABEBBD1D1D0D0D1D0D0D0D0D0D1D0D0D0D02082B58182B880BEB2B0BDB8.pdf.sig";
        final Path downloadPath = Path.of(TEMP_PATH);

        FileDownloadManager fileDownloadManager =
                new FileDownloadManager(downloadPath, fileName);

        Response response = FileStoreSteps.getAllEpOfFileInOneContainer(
                getDocumentValue("FILESTORE_V2_SIGN_ALL_ID"),
                "AUTOTEST",
                SC_OK
        );

        fileDownloadManager.downloadAndValidate(response, ".sig");

        clearTempDirectory(TEMP_PATH);
    }

    @Test
    @AllureId("24308")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить папку по имени \"AUTOTEST\"")
    @Description("Проверить, что получаем папку по имени \"AUTOTEST\"")
    void getFolderByName() throws IOException {
        FolderName folderName = new FolderName()
                .setFolderName("ok")
                .setParentFolderId(getDocumentValue("FILESTORE_V2_FOLDER_FOLDER_BY_ID"));
        String expectedResponse = readStringFromFile(getDocumentValue("FILESTORE_V2_FOLDER_FOLDER_BY_RESPONSE"));
        Response response = FileStoreSteps.getFolderByName(folderName, "AUTOTEST", SC_OK);
        checkJsonEquality("Проверить, что получаем папку по имени \"AUTOTEST\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24323")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform"), @Tag("flaky")})
    @DisplayName("Получить информацию o процессе архивирования")
    @Description("Проверить, что в получаем информацию о процессе архивирования")
    void getInformationAboutTheArchivingProcess() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("FILESTORE_V1_ZIP_ZIP_PROCESS_RESPONSE"));
        Response response = FileStoreSteps.getInformationAboutTheArchivingProcess(getDocumentValue
                ("FILESTORE_V1_ZIP_ZIP_PROCESS"), "AUTOTEST", SC_OK);
        checkJsonEquality("Проверить, что в получаем информацию о процессе архивирования",
                expectedResponse, response);
    }

    @Test
    @AllureId("24310")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить содержимое папки \"AUTOTEST\" (файлы и папки на верхнем уровне)")
    @Description("Проверить, что в получаем содержимое папки \"AUTOTEST\"(файлы и папки на верхнем уровне)")
    void getTheContentsOfFolder() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("FILESTORE_V2_FOLDER_MOVE_FOLDER_ID_RESPONSE"));
        Response response = FileStoreSteps.getTheContentsOfFolder(getDocumentValue("FILESTORE_V2_FOLDER_MOVE_FOLDER_ID"), "AUTOTEST", SC_OK);
        checkJsonEquality("Проверить, что в получаем содержимое папки \"AUTOTEST\"(файлы и папки на верхнем уровне)",
                expectedResponse, response);
    }

    @Test
    @AllureId("24309")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить содержимое папки \"AUTOTEST\"(файлы и папки, рекурсивно на заданную глубину дерева подпапок)")
    @Description("Проверить, что в получаем содержимое папки \"AUTOTEST\"(файлы и папки, рекурсивно на заданную глубину дерева подпапок)")
    void getTheContentsOfFolderFilesAndFolders() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("FILESTORE_V2_FOLDER_MOVE_FOLDER_ID_RESPONSE"));
        Response response = FileStoreSteps.getTheContentsOfFolderFilesAndFolders("16",
                (getDocumentValue("FILESTORE_V2_FOLDER_MOVE_FOLDER_ID")), "AUTOTEST", SC_OK);
        checkJsonEquality("Проверить, что в получаем содержимое папки \"AUTOTEST\"(файлы и папки," +
                " рекурсивно на заданную глубину дерева подпапок)", expectedResponse, response);

    }

    @Test
    @AllureId("24312")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить описание папки \"AUTOTEST\"")
    @Description("Проверить, что в получаем описание папки \"AUTOTEST\"")
    void getFolderDescription() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("FILESTORE_V2_FOLDER_FOLDER_INFO_RESPONSE"));
        Response response = FileStoreSteps.getFolderDescription(getDocumentValue("FILESTORE_V2_FOLDER_MOVE_FOLDER_ID"),
                "AUTOTEST", SC_OK);
        checkJsonEquality("Проверить, что в получаем описание папки \"AUTOTEST\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24068")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить файл")
    @Description("Проверить, что получаем файл")
    void getFile() {
        final Path downloadPath = Path.of(TEMP_PATH);

        FileDownloadManager fileDownloadManager =
                new FileDownloadManager(downloadPath, FILE_NAME);

        Response response = FileStoreSteps.getFile(
                getDocumentValue("FILESTORE_V2_FILES_SYSTEM_CODE_ID"),
                "AUTOTEST",
                SC_OK
        );

        fileDownloadManager.downloadAndValidate(response);

        clearTempDirectory(TEMP_PATH);
    }

    @Test
    @AllureId("24318")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Получить ЭП файла")
    @Description("Проверить, что получаем ЭП файла")
    void getFilesEp() {
        final Path downloadPath = Path.of(TEMP_PATH);

        FileDownloadManager fileDownloadManager =
                new FileDownloadManager(downloadPath, FILE_NAME);

        Response response = FileStoreSteps.getFilesEp(
                getDocumentValue("FILESTORE_V2_FILES_SYSTEM_CODE_ID"),
                getDocumentValue("FILESTORE_V2_SIGN_ID"),
                "AUTOTEST",
                SC_OK
        );

        fileDownloadManager.downloadAndValidate(response, ".sig");

        clearTempDirectory(TEMP_PATH);
    }

    @Test
    @AllureId("24321")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Проверить одну ЭП файла")
    @Description("Проверить, что в получаем только одну ЭП файла")
    void checkOneFilesEp() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("FILESTORE_V2_SIGN_VERIFY_RESPONSE"));
        Response response = FileStoreSteps.checkOneFilesEp(getDocumentValue("FILESTORE_V2_FILES_SYSTEM_CODE_ID"),
                getDocumentValue("FILESTORE_V2_SIGN_ID"), "AUTOTEST", SC_OK);
        checkJsonEquality("Проверить, что в получаем только одну ЭП файла",
                expectedResponse, response);
    }

    @Test
    @AllureId("24311")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Проверить существование папки")
    @Description("Проверить, что существующая папка есть")
    void checkIfFolderExists() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("FILESTORE_V2_FOLDER_FOLDER_EXISTS_RESPONSE"));
        Response response = FileStoreSteps.checkIfFolderExists(getDocumentValue("FILESTORE_V2_FOLDER_MOVE_FOLDER_ID"), "AUTOTEST", SC_OK);
        checkJsonEquality("Проверить, что существующая папка есть", expectedResponse, response);
    }

    @Test
    @AllureId("24277")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Проверить существование файла")
    @Description("Проверить, что существует файл")
    void checkFileExistence() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("FILESTORE_V2_FOLDER_FOLDER_EXISTS_RESPONSE"));
        Response response = FileStoreSteps.checkIfTheFileExists(getDocumentValue("FILESTORE_V2_FILES_SYSTEM_CODE_ID"), "AUTOTEST", SC_OK);
        checkJsonEquality("Проверить, что существует файл", expectedResponse, response);
    }

    @Test
    @AllureId("24327")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Создать архив = файл + ЭП с разбивкой по томам")
    @Description("Проверить, что создается архив = файл + ЭП с разбивкой по томам")
    void createAnArchiveFileEpWithDivisionIntoVolumes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("FILESTORE_V1_ZIP_ZIP_SIGNED_RESPONSE"));
        Response response = FileStoreSteps.createAnArchiveFileEpWithDivisionIntoVolumes("AUTOTEST", SC_OK);
        checkJsonEquality("Проверить, что создается архив = файл + ЭП с разбивкой по томам", expectedResponse, response);
    }

    @Test
    @AllureId("24326")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Создать архив = файл + ЭП")
    @Description("Проверить, что создается архив = файл + ЭП")
    void createArchiveFileEp() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("FILESTORE_V1_ZIP_ZIP_SIGNED_FILE_RESPONSE"));
        Response response = FileStoreSteps.createArchiveFileEp("AUTOTEST", SC_OK);
        checkJsonEquality("Проверить, что создается архив = файл + ЭП", expectedResponse, response);
    }

    @Test
    @AllureId("24287")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Создать папку в filestore")
    @Description("Проверить, что создаётся папка в filestore")
    void createFolderInTheFilestore() {
        FolderResponse actualDocumentSend = FileStoreSteps.createFolderInTheFilestore("AUTOTEST", SC_OK);
        FileStoreSteps.verifyThatFolderIsCreatedInTheFilestore(actualDocumentSend,
                getDocumentValue("FILESTORE_PATH"), "поменять на название папки английское название",
                "Описание папки");
        String eventId = actualDocumentSend.getId();
        FileStoreSteps.deleteFolderInTheFilestore(eventId, "AUTOTEST", SC_NO_CONTENT);
        ErknmData errorMessage = FileStoreSteps.deleteAgainFolderInTheFilestore(eventId, "AUTOTEST", SC_NOT_FOUND);
        FileStoreSteps.verifyThatTheFolderIsActuallyBeingDeleted(errorMessage, DELETE_FOLDER_FILESTORE.content, eventId);
    }

    @Test
    @AllureId("24320")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Создать подпись в filestore")
    @Description("Проверить, что создаётся подпись в filestore")
    void createSignatureInTheFilestore() {
        File signature = new File(SIGN_PATH);
        FileFolderData fileSignInfo = setFileIdRequestData(getIdValue("CREATE_SIGN_FILE"), SYSTEM_CODE);
        SignAttrResponseItem actualResponse = createSign(fileSignInfo, signature, SC_OK);
        String eventId = actualResponse.getVersionSeriesId();
        FileStoreSteps.deleteOneFilesEp(eventId, getIdValue("CREATE_SIGN_FILE"), "AUTOTEST", SC_OK);
        ErknmData errorMessage = FileStoreSteps.checkOneFilesEps(eventId, getIdValue("CREATE_SIGN_FILE"), "AUTOTEST", SC_NOT_FOUND);
        FileStoreSteps.checkThatTheFileDoesNotHaveTheSpecifiedSignature(errorMessage, getDocumentValue("DELETE_SIGN_FILE"));
    }

    @Test
    @AllureId("24332")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Запустить процесс архивирования файлов папки")
    @Description("Проверить, что запустился процесс архивирования файлов папки")
    void startTheProcessOfArchivingFolderFiles() {
        Response response = FileStoreSteps.startTheProcessOfArchivingFolderFiles("AUTOTEST", SC_OK);
        FileStoreSteps.checkThatTheProcessOfArchivingTheFolderFilesHasStarted(response);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2282")
    @AllureId("24071")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("filestore"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить информацию о запущенном процессе архивирования")
    @Description("Проверить, что получаем информацию о запущенном процессе архивирования")
    void getInformationAboutTheRunningArchivingProcess() {
        FileStoreSteps.getInformationAboutTheRunningArchivingProcess("OASI", "1", SC_NOT_FOUND);
    }
}





