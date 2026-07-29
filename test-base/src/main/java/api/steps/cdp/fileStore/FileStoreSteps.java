package api.steps.cdp.fileStore;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import models.cdp.erknm.ErknmData;
import models.cdp.filestore.*;
import models.cdp.filestore.fileAttrs.DeltaFileAttrs;
import models.cdp.filestore.fileAttrs.FileAttrsResponse;
import models.cdp.filestore.fileInfo.FilesInfoListResponse;
import models.cdp.filestore.fileInfo.FilesInfoWrapperResponse;
import models.cdp.filestore.folders.FolderContentResponse;
import models.cdp.filestore.historyChangeFile.VersionHistoryResponse;
import models.cdp.filestore.sign.attributes.CertAttrsItem;
import models.cdp.filestore.sign.attributes.SignAttrResponseItem;
import models.cdp.filestore.sign.folderAttributes.FolderAttrResponse;
import models.cdp.filestore.sign.infoForSign.SignAttrResponse;
import models.cdp.zip.ZipRequest;
import org.assertj.core.api.SoftAssertions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import static authorization.spec.AuthSpec.givenServiceUser;
import static authorization.spec.AuthSpec.givenServiceUserMultipart;
import static data.endpoints.FilestoreEndpoint.*;
import static data.endpoints.ReporterEndpoint.SEARCH_FILES;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static helpers.filestore.FilestoreEndpoints.Endpoints.*;
import static helpers.filestore.FilestoreEndpoints.UrlGenerator.generateFullUrl;
import static helpers.filestore.FilestoreEndpoints.UrlType.*;
import static helpers.filestore.FilestoreGenerateEndpoints.*;
import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static java.lang.String.join;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static utils.FileUtils.readStringFromFile;
import static utils.SoftAssertUtils.softAssertions;

public class FileStoreSteps {
    private static final Logger logger = LoggerFactory.getLogger(FileStoreSteps.class);


    public static <T> T getFileModificationHistory(FileFolderData fileAttributes,
                                                   int httpStatusCode,
                                                   Class<T> responseClass) {
        return step("Получить историю изменения файла", () -> {
            String endpoint = generateFullUrl(FILES, HISTORY_FILE, fileAttributes);

            Response response = givenServiceUser()
                    .get(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .log().all()
                    .extract()
                    .response();

            checkStatusCode(response.statusCode(), httpStatusCode);

            return response.as(responseClass);
        });
    }

    public static FilesInfoWrapperResponse moveFile(FileFolderData fileAttributes, int httpStatusCode) {
        return step("Переместить файл в папку", () -> {
            String endpoint = generateFullUrl(FILES, MOVE_FILE, fileAttributes);
            Response response = givenServiceUser()
                    .post(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FilesInfoWrapperResponse.class);
        });
    }

    public static FilestoreData createACopyOfAFileInTheSameFolderWithADifferentName(String fileId, String systemCode, int httpStatusCode) {
        return step("Получить историю изменения файла", () -> {
            Response response = givenServiceUser()
                    .body("src/test/resources/filesForTest/filestore")
                    .post(FILESTORE_ENDPOINT.getUrl() + "/v2/files/duplicateFile/" + fileId + "?systemCode=" + systemCode)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FilestoreData.class);
        });
    }

    public static Documents saveFileSign(FileFolderData fileAttributes, File file, File signature, int httpStatusCode) {
        return step("Сохранить файл с ЭП", () -> {
            String endpoint = SIGN.getPath() + SAVE_FILE_SIGN.getPath();
            HashMap<String, String> params = new HashMap<>();
            params.put("docTypeID", fileAttributes.getDocTypeID());
            params.put("enhance", "true");
            params.put("folderId", fileAttributes.getFolderId());
            params.put("systemCode", fileAttributes.getSystemCode());

            RequestSpecification requestSpec = givenServiceUserMultipart();
            Response response = requestSpec
                    .multiPart("file", file)
                    .multiPart("signature", signature)
                    .multiPart("metadata", fileAttributes, "application/json")
                    .queryParams(params)
                    .post(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()

                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(Documents.class);
        });
    }

    public static SignAttrResponseItem createSign(FileFolderData fileAttributes, File signature, int expectedStatusCode) {
        return step("Создать подпись", () -> {
            String createSign = generateFullUrl(SIGN, CREATE_SIGN, fileAttributes);
            RequestSpecification requestSpec = givenServiceUserMultipart();
            Response response = requestSpec
                    .multiPart("signature", signature)
                    .post(FILESTORE_ENDPOINT.getUrl() + createSign)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedStatusCode);
            return response.as(SignAttrResponseItem.class);
        });
    }

    public static SignAttrResponseItem saveSignature(FileFolderData fileAttributes, File signature, int httpStatusCode) {
        return step("Сохранить ЭП", () -> {
            String saveSignUrl = generateFullUrl(SIGN, SAVE_SIGN, fileAttributes);
            RequestSpecification requestSpec = givenServiceUserMultipart();
            Response response = requestSpec
                    .multiPart("signature", signature)
                    .post(FILESTORE_ENDPOINT.getUrl() + saveSignUrl)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(SignAttrResponseItem.class);
        });
    }

    public static void removeFileInFolder(FileFolderData fileAttributes, int expectedHttpStatusCode) {
        step("Удалить созданный файл в папке", () -> {
            String removeFile = generateFullUrl(FILES, DELETE_FILE, fileAttributes);
            Response response = givenServiceUser()
                    .delete(FILESTORE_ENDPOINT.getUrl() + removeFile)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
        });
    }

    public static FilesInfoWrapperResponse findFilesInFolder(FileFolderData fileAttributes, int expectedHttpStatusCode) {
        return step("Поиск файлов в папке по типу файлов", () -> {
            String removeFile = generateFullUrl(FILES, DELETE_FILE, fileAttributes);
            Response response = givenServiceUser()
                    .delete(FILESTORE_ENDPOINT.getUrl() + removeFile)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(FilesInfoWrapperResponse.class);
        });
    }

    public static FilesInfoWrapperResponse createFile(FileFolderData fileAttributes, File file, int httpStatusCode) {
        return step("Создать новый файл в папке", () -> {

            String createFileEndpoint = FILES.getPath() + CREATE_FILE.getPath();
            HashMap<String, String> params = new LinkedHashMap<>();
            params.put("docTypeID", fileAttributes.getDocTypeID());
            params.put("folderId", fileAttributes.getFolderId());
            params.put("systemCode", fileAttributes.getSystemCode());

            RequestSpecification requestSpec = givenServiceUserMultipart();
            Response response = requestSpec
                    .multiPart("file", file)
                    .multiPart("metadata", fileAttributes, "application/json")
                    .queryParams(params)
                    .post("filestore" + createFileEndpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FilesInfoWrapperResponse.class);
        });
    }

    public static FilesInfoWrapperResponse getFindFileForParameters(FileFolderData fileAttributes, int httpStatusCode) {
        return step("Поиск файлов в папке по типу файлов", () -> {
            String findFiles = generateFullUrl(FILES, FIND_FILES_IN_FOLDER_BY_FILE_TYPE, fileAttributes);
            RequestSpecification requestSpec = givenServiceUserMultipart();
            Response response = requestSpec
                    .multiPart("metadata", fileAttributes, "application/json")
                    .get(FILESTORE_ENDPOINT.getUrl() + findFiles)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FilesInfoWrapperResponse.class);
        });
    }

    public static Response getFileWithoutDownloading(FileFolderData fileAttributes, int httpStatusCode) {
        return step("Получить файл на просмотр (без скачивания)", () -> {
            String getFileNotDownloadEndpoint = generateFullUrl(FILES, VIEW_FILE, fileAttributes);
            Response response = givenServiceUser()
                    .get(FILESTORE_ENDPOINT.getUrl() + getFileNotDownloadEndpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getLinkFileDownloading(FileFolderData fileAttributes, int httpStatusCode) {
        return step("Получить ссылку на скачивание файла", () -> {
            String endpoint = generateFullUrl(FILES, SAVE_FILE, fileAttributes);
            Response response = givenServiceUser()
                    .get(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getLinkSignDownloading(FileFolderData fileAttributes, int httpStatusCode) {
        return step("Получить ссылку на скачивание ЭП", () -> {
            String getSignEndpoint = generateFullUrl(SIGN, GET_SIGN, fileAttributes);
            Response response = givenServiceUser()
                    .get(FILESTORE_ENDPOINT.getUrl() + getSignEndpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static FilesInfoWrapperResponse copyFileInFolder(FileFolderData fileAttributes, int expectedHttpStatusCode) {
        return step("Скопировать файл в папку", () -> {
            String endpoint = generateUrlCopyFileInFolder(fileAttributes);
            Response response = givenServiceUser()
                    .post(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(FilesInfoWrapperResponse.class);
        });
    }

    public static void createFolder(FolderData folderId, FileFolderData fileAttributes, int expectedStatusCode) {
        step("Создать дочернюю папку", () -> {
            String endpoint = generateUrlCreateFolder(fileAttributes);
            Response response = givenServiceUser()
                    .body(folderId)
                    .post(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedStatusCode);
            String createdFolderId = response.jsonPath().getString("id");
            folderId.setId(createdFolderId);
        });
    }

    public static void deleteFolder(FileFolderData fileAttributes, int httpStatusCode) {
        step("Удалить папку", () -> {
            String endpoint = generateUrlDeleteFolder(fileAttributes);
            Response response = givenServiceUser()
                    .delete(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static FilesInfoWrapperResponse getFileByName(FileByNameRequest fileByNameRequest, FileFolderData fileAttributes, int httpStatusCode) {
        return step("Получить файл в папке по имени", () -> {
            String endpoint = generateFullUrl(FILES, GET_FILE_BY_NAME, fileAttributes);
            Response response = givenServiceUser()
                    .body(fileByNameRequest)
                    .post(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FilesInfoWrapperResponse.class);
        });
    }

    public static Documents updateFile(FileFolderData fileAttributes, File file, int expectedStatusCode) {
        return step("Обновить файл в папке с существующем именем", () -> {
            String endpoint = generateUrlUpdateFile(fileAttributes);
            RequestSpecification requestSpec = givenServiceUserMultipart();
            Response response = requestSpec
                    .multiPart("file", file)
                    .post(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedStatusCode);
            return response.as(Documents.class);
        });
    }

    public static VersionModel getHistoryFile(FileFolderData fileAttributes, int expectedHttpStatusCode) {
        return step("Получить историю файла", () -> {
            String endpoint = generateUrlAllHistoryFile(fileAttributes);
            Response response = givenServiceUser()
                    .get(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .log().all()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(VersionModel.class);
        });
    }

    public static FilesInfoWrapperResponse getFileForIdentificator(
            FileFolderData fileAttributes,
            List<String> ids,
            int expectedHttpStatusCode) {

        return step("Получить файл по идентификатору", () -> {
            String endpoint = generateFullUrl(FILES, FIND_FILES_BY_IDENTIFICATION, fileAttributes);

            Response response = givenServiceUser()
                    .body(ids)
                    .post(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .extract()
                    .response();

            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(FilesInfoWrapperResponse.class);
        });
    }

    public static FilesInfoWrapperResponse searchFileInFolderForIdentificator(FileFolderData fileAttributes, int expectedHttpStatusCode) {

        return step("Поиск файлов в папке по типу файлов", () -> {
            String endpoint = generateFullUrl(FILES, FIND_FILES_BY_IDENTIFICATOR_FOR_DOC_TYPE_ID, fileAttributes);
            Response response = givenServiceUser()
                    .get(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return (response.as(FilesInfoWrapperResponse.class));
        });
    }


    public static FilesInfoWrapperResponse createDuplicateFileInFolder(DocumentData documentAttributes, FileFolderData fileAttributes,
                                                                       int expectedHttpStatusCode) {
        return step("Создать дубликат файла в папке", () -> {
            String duplicateFileEndpoint = generateFullUrl(FILES, DUPLICATE_FILE, fileAttributes);
            Response response = givenServiceUser()
                    .body(documentAttributes)
                    .post(FILESTORE_ENDPOINT.getUrl() + duplicateFileEndpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(FilesInfoWrapperResponse.class);
        });
    }

    public static FilesInfoWrapperResponse renameAttributesFileInFolder(FileFolderData fileFolderData, FileAttrsResponse fileAttrs,
                                                                        int expectedHttpStatusCode) {
        return step("Переименовать файл и изменить его атрибуты", () -> {
            String renameAttrsFileEndpoint = generateFullUrl(FILES, RENAME_ATTRIBUTES, fileFolderData);
            Response response = givenServiceUser()
                    .body(fileAttrs)
                    .post(FILESTORE_ENDPOINT.getUrl() + renameAttrsFileEndpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(FilesInfoWrapperResponse.class);
        });
    }

    public static FilesInfoWrapperResponse getFileInfo(FileFolderData fileAttributes, int httpStatusCode) {
        return step("Получить описание файла", () -> {
            String fileInfo = generateFullUrl(FILES, FILE_INFO, fileAttributes);
            Response response = givenServiceUser()
                    .get(FILESTORE_ENDPOINT.getUrl() + fileInfo)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FilesInfoWrapperResponse.class);
        });
    }

    public static String getFileInFolderByMask(FileFolderData fileAttributes, int httpStatusCode) {
        return step("Получить файлы в папке по маске", () -> {
            String endpoint = generateFullUrl(FOLDER, SEARCH_FILE_FOR_MASK, fileAttributes);
            Response response = givenServiceUser()
                    .get(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.asString();
        });
    }

    public static Response getTechSign(FileFolderData fileAttributes, int httpStatusCode) {
        return step("Сформировать технологическую подпись (без сохранения в ХД)", () -> {
            String endpoint = generateUrlSignTech(fileAttributes);
            Response response = givenServiceUser()
                    .get(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static SignAttrResponse getAllSignFiles(FileFolderData fileAttributes, int httpStatusCode) {
        return step("Получить все ЭП файла)", () -> {
            String endpoint = generateFullUrl(SIGN, VERIFY_SIGN_ALL, fileAttributes);
            Response response = givenServiceUser()
                    .get(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(SignAttrResponse.class);
        });
    }

    public static Response getListSignFiles(FileFolderData fileAttributes, int httpStatusCode) {
        return step("Получить список ЭП файла)", () -> {
            String endpoint = generateFullUrl(SIGN, GET_LIST_SIGN_FILE, fileAttributes);
            Response listSignFilesResponse = givenServiceUser()
                    .get(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(listSignFilesResponse.statusCode(), httpStatusCode);
            return listSignFilesResponse;
        });
    }

    public static SignAttrResponse enhanceSign(FileFolderData fileAttributes, int httpStatusCode) {
        return step("Усовершенствовать ЭП)", () -> {
            String endpoint = generateFullUrl(SIGN, ENHANCE_SIGN, fileAttributes);
            Response response = givenServiceUser()
                    .post(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(SignAttrResponse.class);
        });
    }

    public static String HashHexFile(FileFolderData fileAttributes, int httpStatusCode) {
        return step("Получить MD5 хэш файла)", () -> {
            String endpoint = generateFullUrl(SIGN, HASH_HEX_FILE_FOR_ALGORITHM, fileAttributes);
            Response response = givenServiceUser()
                    .get(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.getBody().asString();
        });
    }

    public static SignAttrResponseItem deleteAllSignFile(FileFolderData fileAttributes, int httpStatusCode) {
        return step("Удалить все ЭП файла)", () -> {
            String endpoint = generateUrlDeleteAllSignatureFile(fileAttributes);
            Response response = givenServiceUser()
                    .delete(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(SignAttrResponseItem.class);
        });
    }

    public static VersionHistoryResponse allVersionHistory(FileFolderData fileAttributes, int httpStatusCode) {
        return step("Получить историю изменения файла", () -> {
            String endpoint = generateFullUrl(FILES, HISTORY_FILE, fileAttributes);
            Response response = givenServiceUser()
                    .get(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(VersionHistoryResponse.class);
        });
    }

    public static FilesInfoWrapperResponse changeFileAttr(FileFolderData fileAttributes, DeltaFileAttrs fileAttr, int httpStatusCode) {
        return step("Изменить атрибуты файла", () -> {
            String endpoint = generateFullUrl(FILES, CHANGE_FILE_ATTRIBUTES, fileAttributes);
            Response response = givenServiceUser()
                    .body(fileAttr)
                    .post(FILESTORE_ENDPOINT.getUrl() + endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FilesInfoWrapperResponse.class);
        });
    }

    public static Response changeFolderAttributes(String folderid, String systemCode, int httpStatusCode) {
        return step("Изменить атрибуты папки folderTypeID, folderEntityID, folderSourceReference, description, folderIsHidden", () -> {
            String requestMessage = readStringFromFile(getDocumentValue("FILESTORE_V2_FOLDER_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestMessage)
                    .post(FILESTORE_V2_FOLDER.getUrl() + folderid + "?systemCode=" + systemCode)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkCreateFolder() {
        FolderAttrResponse folderId = new FolderAttrResponse();
        step("Проверить, что создается папка", () -> {
            assertThat(folderId.getId())
                    .as("Папка должна содержать ID после создания")
                    .isNotNull()
                    .isNotEmpty();
        });
    }

    public static void checkNameFolder() {
        FolderAttrResponse folderAttr = new FolderAttrResponse();
        step("Проверить, что тело ответа содержит непустое имя папки", () -> {
            String actualNameFolder = folderAttr.getName();
            assertThat(actualNameFolder)
                    .as("Имя папки должно быть непустым и не null")
                    .isNotNull()
                    .isNotEmpty();
        });
    }

/*    public static void checkSignModelJson(SignAttrResponseItem actualCertificateModel, String expectedCertificateModelJson) {
        step("Проверить, что тело ответа содержит ожидаемую модель каталога EHD " + expectedCertificateModelJson, () -> {
            SignAttrResponseItem expectedSertificateModel = jsonStringToObject(expectedCertificateModelJson, SignAttrResponseItem.class);
            assertThat(actualCertificateModel)
                    .as("Ожидаемая модель - %s, фактическая  - %s", expectedSertificateModel, actualCertificateModel)
                    .isEqualTo(expectedSertificateModel);
        });
    }*/

    public static void checkDescriptionFile(FilesInfoWrapperResponse filesInfoWrapperResponse, String expectedDescription) {
        step(format("Проверить, что файл содержит 'описание' '%s' ", expectedDescription), () -> {
            String actualVersionFile = filesInfoWrapperResponse.getFiles().get(0).getAttrs().getDescription();
            assertThat(actualVersionFile)
                    .as("Проверить описание обновленного файла")
                    .withFailMessage("Ожидаемое описание файла - %s, фактическое - %s", expectedDescription, actualVersionFile)
                    .isEqualTo(expectedDescription);
        });
    }

    public static void checkHistoryModificationFile(VersionHistoryResponse fileHistory, String expectedHistory) {
        step(format("Проверить, что файл содержит логин пользователя который изменял файл '%s' ", expectedHistory), () -> {
            String actualModifiedByUser = fileHistory.getAllVersionHistory().get(0).getModifiedByUser();
            assertThat(actualModifiedByUser)
                    .as("Проверить логин пользователя")
                    .withFailMessage("Ожидаемый логин пользователя - %s, фактический - %s", expectedHistory, actualModifiedByUser)
                    .isEqualTo(expectedHistory);
        });
    }

    public static void checkIdFile(FilesInfoWrapperResponse wrapperResponse, String expectedId) {
        step(format("Проверить, что существует документ с 'id' '%s' ", expectedId), () -> {
            List<FilesInfoListResponse> fileAttributes = wrapperResponse.getFiles();

            var optionalFile = fileAttributes.stream()
                    .filter(attr -> attr.getId().equals(expectedId))
                    .findFirst();

            boolean idFound = optionalFile.isPresent();
            softAssertions()
                    .assertThat(idFound)
                    .as(format("Проверить, что документ с 'id' '%s' существует", expectedId))
                    .withFailMessage(format("Документ с 'id' '%s' не найден в ответе.", expectedId))
                    .isTrue();

            optionalFile.ifPresent(file -> {
                String actualId = file.getId();
                softAssertions()
                        .assertThat(actualId)
                        .as("ID документа")
                        .withFailMessage("Ожидаемый id документа - %s, фактический - %s", expectedId, actualId)
                        .isEqualTo(expectedId);
            });
        });
    }

    public static void checkMessageFromServer(FilestoreData errorMessage, String expectedErrorMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessage, () -> {
            String actualErrorMessage = errorMessage.getMessage();
            assertThat(actualErrorMessage).contains(expectedErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - %s, фактическое сообщение - %s", expectedErrorMessage, actualErrorMessage);
        });
    }

    public static void checkFile(FilestoreData actualUserMessage, String expectedUserMessage) {
        step("Проверить, что тело содержит ожидаемый \"Некорректный код системы:\"" + expectedUserMessage, () -> {
            String actualUserMessagesValue = actualUserMessage.getUserMessages().toString();
            assertThat(actualUserMessagesValue)
                    .as("Ожидаемый код каталога - %s, фактический - %s", expectedUserMessage, actualUserMessagesValue)
                    .isEqualTo(expectedUserMessage);
        });
    }

    public static void checkNameFile1(Documents[] actualNameFile, String expectedNameFile) {
        step("Проверить, что тело ответа содержит ожидаемое имя папки " + expectedNameFile, () -> {
            boolean file = false;
            for (Documents item : actualNameFile) {
                if (item.getName().equals(expectedNameFile) || item.getName().endsWith(expectedNameFile)) {
                    file = true;
                    break;
                }
            }
            assertThat(file)
                    .as("Проверить, что имя файла присутвует в массиве")
                    .withFailMessage("Ожидаемое имя файла - %s не найдено", expectedNameFile)
                    .isTrue();
        });
    }

    public static void checkFileNotFoundError(FilestoreData errorResponse,
                                              String expectedUserMessage,
                                              String fileId) {
        step("Проверить сообщение об ошибке, что файл не найден", () -> {
            SoftAssertions softly = new SoftAssertions();

            softly.assertThat(errorResponse.getUserMessages())
                    .as("Проверить пользовательские сообщения ошибки")
                    .contains(
                            expectedUserMessage,
                            "Файл не найден " + fileId
                    );

            softly.assertThat(errorResponse.getMessage())
                    .as("Проверить техническое сообщение ошибки")
                    .contains("File not found. FileId=" + fileId);

            softly.assertAll();
        });
    }

    public static void checkErrorMessageFileNotFound(FilestoreData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" , () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkFileContent(Response response) {
        step("Проверить, что в ответе приходит содержимое файла", () -> {
            byte[] content = response.asByteArray();

            softAssertions()
                    .assertThat(content)
                    .as("Содержимое файла не должно быть пустым")
                    .isNotNull()
                    .isNotEmpty();
        });
    }

    public static void checkSignatureList(SignAttrResponseItem response) {
        step("Проверить отсутствие сертификатов после удаления подписи", () -> {

            List<CertAttrsItem> certAttrs = response.getAttrs().getCertAttrs();

            assertThat(certAttrs)
                    .as("Список сертификатов должен отсутствовать после удаления подписи")
                    .isNullOrEmpty();
        });
    }

    public static void checkNameUpdateFile(Documents filesAttr, String expectedNameUpdateFile) {
        step(format("Проверить, что обновленный файл содержит 'имя' '%s' ", expectedNameUpdateFile), () -> {
            String actualNameUpdateFile = filesAttr.getName();
            assertThat(actualNameUpdateFile)
                    .as("Проверить имя обновленного файла файла")
                    .withFailMessage("Ожидаемое имя файла - %s, фактическое - %s", expectedNameUpdateFile, actualNameUpdateFile)
                    .isEqualTo(expectedNameUpdateFile);
        });
    }

    public static void checkVersionFile(VersionModel versionFile, String expectedVersionFile) {
        step(format("Проверить, что обновленный файл содержит 'имя' '%s' ", expectedVersionFile), () -> {
            String actualVersionFile = versionFile.getAllVersionHistory().get(0).getVersion();
            assertThat(actualVersionFile)
                    .as("Проверить имя обновленного файла файла")
                    .withFailMessage("Ожидаемое имя файла - %s, фактическое - %s", expectedVersionFile, actualVersionFile)
                    .isEqualTo(expectedVersionFile);
        });
    }

    public static void checkAttributesReceivedFileInFolder(FilesInfoWrapperResponse fileAttributesInFolder, String expectedIdInFolder,
                                                           String expectedNameInFolder, int expectedSizeInFolder) {
        step("Проверить аттрибуты полученного файла", () -> {
            checkIdFileInFolder(fileAttributesInFolder, expectedIdInFolder);
            checkNameFileInFolder(fileAttributesInFolder, expectedNameInFolder);
            //checkSizeFileInFolder(fileAttributesInFolder, expectedSizeInFolder);
        });
    }


    public static void checkIdFileInFolder(FilesInfoWrapperResponse fileAttributesInFolder, String expectedIdInFolder) {
        List<FilesInfoListResponse> fileAttributes = fileAttributesInFolder.getFiles();

        step(format("Проверить id документа '%s'", expectedIdInFolder), () -> {
            var optionalFile = fileAttributes.stream()
                    .filter(file -> file.getId().equals(expectedIdInFolder))
                    .findFirst();

            boolean idFound = optionalFile.isPresent();
            softAssertions()
                    .assertThat(idFound)
                    .as(format("Проверить, что документ с 'id' '%s' существует", expectedIdInFolder))
                    .withFailMessage(format("Документ с 'id' '%s' не найден в папке.", expectedIdInFolder))
                    .isTrue();

            optionalFile.ifPresent(file -> {
                String actualId = file.getId(); // Получаем ID найденного файла
                softAssertions()
                        .assertThat(actualId)
                        .as("ID документа")
                        .withFailMessage("Ожидаемый id документа - %s, фактический - %s", expectedIdInFolder, actualId)
                        .isEqualTo(expectedIdInFolder);
            });
        });
    }

    public static void checkNameFileInFolder(FilesInfoWrapperResponse fileAttributesInFolder, String expectedNameInFolder) {
        step(format("Проверить имя файла '%s'", expectedNameInFolder), () -> {
            List<FilesInfoListResponse> fileAttributes = fileAttributesInFolder.getFiles();
            var optionalFile = fileAttributes.stream()
                    .filter(file -> file.getName().equals(expectedNameInFolder))
                    .findFirst();

            boolean nameFound = optionalFile.isPresent();
            softAssertions()
                    .assertThat(nameFound)
                    .as(format("Проверить, что файл с именем '%s' существует", expectedNameInFolder))
                    .withFailMessage(format("Файл с именем '%s' не найден в папке.", expectedNameInFolder))
                    .isTrue();

            optionalFile.ifPresent(file -> {
                String actualName = file.getName();
                softAssertions()
                        .assertThat(actualName)
                        .as("Имя файла")
                        .withFailMessage("Ожидаемое имя файла - %s, фактическое - %s", expectedNameInFolder, actualName)
                        .isEqualTo(expectedNameInFolder);
            });
        });
    }


    public static void checkSizeFileInFolder(Documents fileAttributesInFolder, int expectedSizeInFolder) {
        step(format("Проверить размер документа '%s'", expectedSizeInFolder), () -> {
            int actualSize = fileAttributesInFolder.getSize();
            softAssertions()
                    .assertThat(actualSize)
                    .as("Размер документа")
                    .withFailMessage("Ожидаемый размер документа - %s, фактический - %s", expectedSizeInFolder, actualSize)
                    .isEqualTo(expectedSizeInFolder);
        });
    }

    public static void checkTheAttributesOfTheReceivedFileSignature(Documents fileAttributesSignature, String expectedSignatureFileId,
                                                                    String expectedSignatureFileName, String expectedRefToSignature) {
        step("Проверить аттрибуты полученного файла", () -> {
            checkSignedFileId(fileAttributesSignature, expectedSignatureFileId);
            checkSignedFileName(fileAttributesSignature, expectedSignatureFileName);
            checkRefToSignature(fileAttributesSignature, expectedRefToSignature);
        });
    }

    public static void checkSignedFileId(Documents fileAttributesInFolder, String expectedSignatureFileId) {
        step(format("Проверить идентификатор документа подписи '%s'", expectedSignatureFileId), () -> {
            String actualSignedFileId = fileAttributesInFolder.getId();
            softAssertions()
                    .assertThat(actualSignedFileId)
                    .as("Проверить идентификатор документа")
                    .withFailMessage("Ожидаемый идентификатор документа подписи - %s, фактический - %s", expectedSignatureFileId,
                            actualSignedFileId)
                    .isEqualTo(expectedSignatureFileId);
        });
    }

    public static void checkSignedFileName(Documents fileAttributesInFolder, String expectedSignatureFileName) {
        step(format("Проверить имя документа для подписи '%s'", expectedSignatureFileName), () -> {
            String actualSignatureFileName = fileAttributesInFolder.getName();
            softAssertions()
                    .assertThat(actualSignatureFileName)
                    .as("документ для подписи")
                    .withFailMessage("Ожидаемое имя документа для подписи - %s, фактическое - %s", expectedSignatureFileName,
                            actualSignatureFileName)
                    .isEqualTo(expectedSignatureFileName);
        });
    }

    public static void checkRefToSignature(Documents fileAttributesInFolder, String expectedRefToSignature) {
        step(format("Проверить ссылку на подпись '%s'", expectedRefToSignature), () -> {
            String actualRefToSignature = fileAttributesInFolder.getAttrs().getRefToSignature();
            softAssertions()
                    .assertThat(actualRefToSignature)
                    .as("Ссылка на подпись")
                    .withFailMessage("Ожидаемая ссылка на подпись документа - %s, фактический - %s", expectedRefToSignature,
                            actualRefToSignature)
                    .isEqualTo(expectedRefToSignature);
        });
    }

    public static void checkViewTechSignNotDownload(Response response) {
        step("Проверить, что в ответе приходит технологическая подпись", () -> {
            String base64Document = response.asString();
            assertThat("Ответ не соответствует формату Base64", base64Document, matchesPattern("^[A-Za-z0-9+/=]+$"));
            byte[] document = Base64.getDecoder().decode(base64Document);
            Byte[] objectDocument = toObjectArray(document);
            assertThat("Содержимое документа не должно быть пустым", objectDocument, not(emptyArray()));

        });
    }

    private static Byte[] toObjectArray(byte[] bytes) {
        Byte[] objectArray = new Byte[bytes.length];
        for (int i = 0; i < bytes.length; i++) {
            objectArray[i] = bytes[i];
        }
        return objectArray;
    }

    public static void checkHashFile(String actualHashFile, String expectedHashFile) {
        assertThat(actualHashFile)
                .as("Хэш файла должен совпадать с ожидаемым")
                .isEqualTo(expectedHashFile);
    }

    public static void checkFileInFolder(FilesInfoWrapperResponse listFile) {
        step("Проверить, что количество файлов в папке c расширение '.pdf' равно '2' ", () -> {
            List<FilesInfoListResponse> files = listFile.getFiles();

            List<FilesInfoListResponse> pdfFiles = files.stream()
                    .filter(file -> file.getName().toLowerCase().endsWith(".pdf"))
                    .toList();

            assertThat(pdfFiles)
                    .as("Список файлов с расширением .pdf")
                    .withFailMessage("Ожидаемое количество PDF файлов - 2, фактическое - %s", pdfFiles.size())
                    .hasSize(2);
        });
    }

    public static Response determineTheSystemCodeThatTheFolderBelongsTo(String folderid, int httpStatusCode) {
        return step("Определить код системы \"AUTOTEST\", которой принадлежит папка", () -> {
            Response response = givenServiceUser()
                    .accept("text/plain")
                    .get(FILESTORE_V2_FOLDER_SYSTEM_CODE.getUrl() + folderid + "?systemCode=AUTOTEST")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheSystemCodeToWhichTheFolderBelongsIsDetermined(Response response, String expectedValue) {
        step("Проверить, что определяется код системы \"AUTOTEST\", которой принадлежит папка", () -> {
            String actualValue = response.getBody().asString().trim();
            assertThat(actualValue)
                    .as("В ответе должен приходить код системы")
                    .isEqualTo(expectedValue);
        });
    }

    public static Response determineTheCodeOfTheSystemToWhichTheFileBelongs(String fileId,  int httpStatusCode) {
        return step("Определить код системы \"AUTOTEST\", которой принадлежит файл", () -> {
            Response response = givenServiceUser()
                    .accept("text/plain")
                    .get(FILESTORE_V2_FILES_SYSTEM_CODE.getUrl() + fileId + "?systemCode=AUTOTEST")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response startTheProcessOfArchivingFilesUsingTheOasiSystem(
            String systemCode, ZipRequest archiveAttributes, int httpStatusCode) {
        return step("Запустить процесс архивирования файлов по системе \"OASI\"", () -> {
            Response response = givenServiceUser()
                    .body(archiveAttributes)
                    .post(FILESTORE_V2_ZIP_ZIP_FILES.getUrl() + "async?systemCode=" + systemCode)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkThatTheProcessOfArchivingFilesUsingTheOasiSystemIsLaunched(Response response) {
        step("Проверить, что запускается процесс файлов по системе \"OASI\"", () -> {
            assertThat(response)
                    .as("В ответе должен приходить id")
                    .isNotNull();
        });
    }

    public static Response renameFolderAndChangeItsAttributes(FolderRequest attributesFilestore, String folderId, String systemCode, int httpStatusCode) {
        return step("Переименовать папку и изменить ее атрибуты в сервисе файлстор", () -> {
            String url = format("%s/%s?systemCode=%s", FILESTORE_V2_FOLDER_RENAME_FOLDER.getUrl(), folderId, systemCode);
            Response response = givenServiceUser()
                    .body(attributesFilestore)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response moveFolderToAnotherFolder(String folderId, String systemCode, String targetFolderId, int httpStatusCode) {
        return step("Переместить существующую папку в новую папку", () -> {
            String url = format("%s/%s/%s?systemCode=%s", FILESTORE_V2_FOLDER_MOVE_FOLDER.getUrl(), folderId, targetFolderId, systemCode);
            Response response = givenServiceUser()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response createFolderApi(FolderAttributes attributesFilestore, String systemCode, int httpStatusCode) {
        return step("Создать папку folder", () -> {
            String url = format("%s/?systemCode=%s", FILESTORE_V2_FOLDER_CREATE_FOLDER, systemCode);
            Response response = givenServiceUser()
                    .body(attributesFilestore)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response deleteApiFolder(String folderId, String systemCode, int httpStatusCode) {
        return step("Удалить папку api", () -> {
            String url = format("%s/%s?errorIfNotEmpty=true&systemCode=%s", FILESTORE_V2_FOLDER_REMOVE, folderId, systemCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getParentFolder(String fileId, String systemCode, int httpStatusCode) {
        return step("Получить родительскую папку", () -> {
            String url = format("%s/%s?systemCode=%s", FILESTORE_V2_FILES_PARENT_FOLDER.getUrl(), fileId, systemCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getAllEpOfFileInOneContainer(String fileId, String systemCode, int httpStatusCode) {
        return step("Получить все ЭП файла в одном контейнере", () -> {
            String url = format("%s/%s/all?systemCode=%s", FILESTORE_V2_SIGN_ALL.getUrl(), fileId, systemCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkErrorServerMessage(ServerErrorMessage errorUserMessages, String expectedMessage) {
        step(format("Проверить  что в ответе сервера сообщение об ошибке содержит текст: '%s'", expectedMessage), () -> {
            List<String> actualMessages = errorUserMessages.getUserMessages();
            assertThat(actualMessages)
                    .as("Проверка наличия сообщений об ошибках")
                    .isNotEmpty();
            assertThat(actualMessages)
                    .as("Проверить содержание ожидаемого текста ошибки")
                    .withFailMessage(() ->
                            format("Не найдено сообщение, содержащее текст '%s'.%nПолученные сообщения:%n%s",
                                    expectedMessage,
                                    join("%n", actualMessages)))
                    .anyMatch(message -> message.equals(expectedMessage));
        });
    }

    public static Response getFolderByName(FolderName attributesFilestore, String systemCode, int httpStatusCode) {
        return step("Получить папку по имени \"AUTOTEST\"", () -> {
            String url = format("%s?systemCode=%s", FILESTORE_V2_FOLDER_FOLDER_BY.getUrl(), systemCode);
            Response response = givenServiceUser()
                    .body(attributesFilestore)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response getInformationAboutTheArchivingProcess(String name, String systemCode, int httpStatusCode) {
        return step("Получить информацию о процессе архивирования", () -> {
            String url = format("%s/%s?systemCode=%s", FILESTORE_V1_ZIP_ZIP_PROCESS.getUrl(), name, systemCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getTheContentsOfFolder(String folderId, String systemCode, int httpStatusCode) {
        return step("Получить содержимое папки \"AUTOTEST\"(файлы и папки на верхнем уровне)", () -> {
            String url = format("%s/%s?systemCode=%s", FILESTORE_V2_FOLDER_FOLDER_CONTENT.getUrl(), folderId, systemCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getTheContentsOfFolderFilesAndFolders(String depth, String folderId, String systemCode, int httpStatusCode) {
        return step("Получить содержимое папки \"AUTOTEST\"(файлы и папки, рекурсивно на заданную глубину дерева подпапок)", () -> {
            String url = format("%s/%s/?depth=%s&onlyVisible=true&systemCode=%s", FILESTORE_V2_FOLDER_FOLDER_CONTENT.getUrl(),
                    folderId, depth, systemCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getFolderDescription(String folderId, String systemCode, int httpStatusCode) {
        return step("Получить описание папки \"AUTOTEST\"", () -> {
            String url = format("%s/%s?systemCode=%s", FILESTORE_V2_FOLDER_FOLDER_INFO.getUrl(), folderId, systemCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getFileById(String fileId,
                                       String systemCode,
                                       int httpStatusCode) {
        return step("Получить файл по ID", () -> {
            String url = format(
                    "%s/%s?systemCode=%s",
                    FILESTORE_V2_FILES.getUrl(),
                    fileId,
                    systemCode
            );

            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();

            checkStatusCode(response.statusCode(), httpStatusCode);

            return response;
        });
    }


    public static Response getFilesEp(String fileId, String signId, String systemCode, int httpStatusCode) {
        return step("Получить ЭП файла", () -> {
            String url = format("%s/%s/%s?systemCode=%s", FILESTORE_V2_SIGN.getUrl(), fileId, signId, systemCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static Response checkIfFolderExists(String folderId, String systemCode, int httpStatusCode) {
        return step("Проверить существование папки", () -> {
            String url = format("%s/%s?systemCode=%s", FILESTORE_V2_FOLDER_FOLDER_EXISTS.getUrl(), folderId, systemCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response checkOneFilesEp(String fileId, String signId, String systemCode, int httpStatusCode) {
        return step("Проверить одну ЭП файла", () -> {
            String url = format("%s/%s/%s?systemCode=%s", FILESTORE_V2_SIGN_VERIFY.getUrl(), fileId, signId, systemCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static ErknmData checkOneFilesEps(String fileId, String signId, String systemCode, int httpStatusCode) {
        return step("Проверить одну ЭП файла", () -> {
            String url = format("%s/%s/%s?systemCode=%s", FILESTORE_V2_SIGN_VERIFY.getUrl(), signId, fileId, systemCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }
    public static Response checkIfTheFileExists(String fileId, String systemCode, int httpStatusCode) {
        return step("Проверить, что существует файл", () -> {
            String url = format("%s/%s?systemCode=%s", FILESTORE_V2_FILES_FILE_EXISTS.getUrl(), fileId, systemCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response createAnArchiveFileEpWithDivisionIntoVolumes(String systemCode, int httpStatusCode) {
        return step("Создать архив = файл + ЭП с разбивкой по томам", () -> {
            String url = format("%s?systemCode=%s", FILESTORE_V1_ZIP_ZIP_SIGNED.getUrl(), systemCode);
            String requestBody = readStringFromFile(getDocumentValue("FILESTORE_V1_ZIP_ZIP_SIGNED_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response createArchiveFileEp(String systemCode, int httpStatusCode) {
        return step("Создать архив = файл + ЭП", () -> {
            String url = format("%s?systemCode=%s", FILESTORE_V1_ZIP_ZIP_SIGNED_FILE.getUrl(), systemCode);
            String requestBody = readStringFromFile(getDocumentValue("FILESTORE_V1_ZIP_ZIP_SIGNED_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static FolderResponse createFolderInTheFilestore(String systemCode, int httpStatusCode) {
        return step("Создать папку в filestore", () -> {
            String url = format("%s?systemCode=%s", FILESTORE_V2_FOLDER_CREATE.getUrl(), systemCode);
            String requestBody = readStringFromFile(getDocumentValue("FILESTORE_V2_FOLDER_CREATE_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FolderResponse.class);
        });
    }

    public static void checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedName(FolderResponse actualDocumentSend, String
            expectedSubscriptionNameTypeCodeSend) {
        step("Проверить, что создаётся parentId документа заданного типа" + expectedSubscriptionNameTypeCodeSend, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getName();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionNameTypeCodeSend, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionNameTypeCodeSend);
        });
    }

    public static void checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedPath(FolderResponse actualDocumentSend, String
            expectedSubscriptionPathTypeCodeSend) {
        step("Проверить, что создаётся path документа заданного типа" + expectedSubscriptionPathTypeCodeSend, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getPath();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionPathTypeCodeSend, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionPathTypeCodeSend);
        });
    }

    public static void checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedDescription(FolderResponse actualDocumentSend, String
            expectedSubscriptionDescriptionTypeCodeSend) {
        step("Проверить, что создаётся path документа заданного типа" + expectedSubscriptionDescriptionTypeCodeSend, () -> {
            String actualSendSubscriptionTypeCodeValue = actualDocumentSend.getAttrs().getDescription();
            assertThat(actualSendSubscriptionTypeCodeValue)
                    .as("Ожидаемое код отправки - [%s], фактический код отправки - [%s]",
                            expectedSubscriptionDescriptionTypeCodeSend, actualSendSubscriptionTypeCodeValue)
                    .isEqualTo(expectedSubscriptionDescriptionTypeCodeSend);
        });
    }

    public static void verifyThatFolderIsCreatedInTheFilestore(FolderResponse actualDocumentSend, String
            expectedSubscriptionPathTypeCodeSend, String expectedSubscriptionNameTypeCodeSend, String expectedSubscriptionDescriptionTypeCodeSend) {
        step("Проверить, что создаётся папка в filestore", () -> {
            checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedPath(actualDocumentSend, expectedSubscriptionPathTypeCodeSend);
            checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedName(actualDocumentSend, expectedSubscriptionNameTypeCodeSend);
            checkThatASubscriptionTypeCodeOfTheSpecifiedTypeIsCreatedDescription(actualDocumentSend, expectedSubscriptionDescriptionTypeCodeSend);
        });
    }

    public static Response deleteFolderInTheFilestore(String id, String systemCode, int httpStatusCode) {
        return step("Удалить папку в filestore", () -> {
            String url = format("%s/%s?errorIfNotEmpty=true&systemCode=%s", FILESTORE_V2_FOLDER_REMOVE_FOLDER.getUrl(), id,  systemCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static ErknmData deleteAgainFolderInTheFilestore(String id, String systemCode, int httpStatusCode) {
        return step("Удалить повторно папку в filestore", () -> {
            String url = format("%s/%s?errorIfNotEmpty=true&systemCode=%s", FILESTORE_V2_FOLDER_REMOVE_FOLDER.getUrl(), id,  systemCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ErknmData.class);
        });
    }

    public static void verifyThatTheFolderIsActuallyBeingDeleted(ErknmData errorMessage, String expectedErrorUserMessage,
                                                                 String eventId) {
        step("Проверить, что действительно удаляется папка" + expectedErrorUserMessage, () -> {
            List<String> actualErrorMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = String.format(expectedErrorUserMessage, eventId).trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static SignAttrResponseItem deleteOneFilesEp(String fileId, String signId, String systemCode, int httpStatusCode) {
        return step("Удалить одну ЭП файла", () -> {
            String url = format("%s/%s/%s?systemCode=%s", FILESTORE_V2_SIGN_DELETE.getUrl(), signId, fileId, systemCode);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(SignAttrResponseItem.class);
        });
    }
    public static void checkThatTheFileDoesNotHaveTheSpecifiedSignature(ErknmData errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что файл не имеет указанной подписи" , () -> {
           String actualErrorMessage = errorMessage.getMessage().trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое - [%s]",
                            expectedErrorMessage,
                            actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static Response startTheProcessOfArchivingFolderFiles(String systemCode, int expectedStatusCode) {
        return step("Запустить процесс архивирования файлов папки", () -> {
            String url = format("%s?systemCode=%s", FILESTORE_V2_ZIP_ZIP_FOLDER_ASYNC.getUrl(), systemCode);
            String requestBody = readStringFromFile(getDocumentValue("FILESTORE_V2_ZIP_ZIP_FOLDER_ASYNC_REQUEST"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedStatusCode);
            return response;
        });
    }

    public static void checkThatTheProcessOfArchivingTheFolderFilesHasStarted(Response response) {
        step("Проверить, что запустился процесс архивирования файлов папки", () -> {
            assertThat(response)
                    .as("В ответе должно приходить id")
                    .isNotNull();
        });
    }

    public static void getInformationAboutTheRunningArchivingProcess(
            String systemCode,
            String threadId,
            int expectedStatusCode) {

        step("Получить информацию о запущенном процессе архивирования", () -> {
            String url = format("%s/%s?systemCode=%s",
                    FILESTORE_V2_ZIP_ZIP_PROCESS_INFO.getUrl(),
                    threadId,
                    systemCode);

            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();

            checkStatusCode(response.statusCode(), expectedStatusCode);
        });
    }

    public static FolderContentResponse searchFilesInFolder(String folderId, int httpStatusCode) {
        return step("Поиск файлов в папке " + folderId, () -> givenServiceUser()
                .when()
                .get(SEARCH_FILES.getUrl().replace("{id}", folderId))
                .then()
                .statusCode(httpStatusCode)
                .extract()
                .as(FolderContentResponse.class));
    }
}

