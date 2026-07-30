package helpers.filestore;

import models.cdp.filestore.Documents;
import models.cdp.filestore.FileByNameRequest;
import models.cdp.filestore.FileFolderData;
import models.cdp.filestore.fileInfo.FilesInfoWrapperResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

import static api.steps.cdp.fileStore.FileStoreSteps.*;
import static data.enums.FilestoreDataForDifferentEnvironments.getIdValue;
import static java.nio.file.Files.deleteIfExists;
import static java.nio.file.Files.isDirectory;
import static org.apache.http.HttpStatus.SC_NO_CONTENT;
import static org.apache.http.HttpStatus.SC_OK;


public class FileStoreHelper {

    private static final Logger logger = LoggerFactory.getLogger(FileStoreHelper.class);

    private static final String DOC_TYPE_ID = "default";
    private static final String DEFAULT_SYSTEM_CODE = "AUTOTEST";

    public static FileFolderData defaultFolderForTests(String folderId) {
        return buildFileRequestWithFolderDetails(DOC_TYPE_ID, getIdValue(folderId), DEFAULT_SYSTEM_CODE);
    }

    public static FileFolderData defaultFileForTests() {
        return setFileIdRequestData(getIdValue("FILES_ID"), DEFAULT_SYSTEM_CODE);
    }

    public static FilesInfoWrapperResponse uploadFileInFolder(FileFolderData fileAttrInfo, File file) {
        return createFile(fileAttrInfo, file, SC_OK);
    }

    public static FilesInfoWrapperResponse findFileForParameters(FileFolderData fileAttrInfo) {
        return getFindFileForParameters(fileAttrInfo, SC_OK);
    }

    public static void removeFileFromFolder(String fileId) {
        FileFolderData fileInfoDelete = setFileIdRequestData(fileId, DEFAULT_SYSTEM_CODE);
        removeFileInFolder(fileInfoDelete, SC_NO_CONTENT);
    }

    public static void cleanupFileFromFolder(String fileId) {
        FileFolderData fileInfoDelete = setFileIdRequestData(fileId, DEFAULT_SYSTEM_CODE);

        try {
            removeFileInFolder(fileInfoDelete, SC_NO_CONTENT);
        } catch (AssertionError ignored) {
        }
    }

    public static FileFolderData setFileIdRequestData(String fileId, String systemCode) {
        return new FileFolderData()
                .setFileId(fileId)
                .setSystemCode(systemCode);
    }

    public static FileFolderData setFileIdAndFolderId(String fileId, String folderId, String systemCode) {
        return new FileFolderData()
                .setFileId(fileId)
                .setFolderId(folderId)
                .setSystemCode(systemCode);
    }

    public static FileFolderData buildFileRequestWithFolderDetails(String docTypeId, String folderId, String systemCode) {
        return new FileFolderData()
                .setDocTypeID(docTypeId)
                .setFolderId(folderId)
                .setSystemCode(systemCode);
    }

    public static FileByNameRequest setParentFolderId(String fileName, String parentFolderId) {
        return new FileByNameRequest()
                .setFileName(fileName)
                .setParentFolderId(parentFolderId);
    }

    public static FileFolderData setFolderById(String folderId, String systemCode) {
        return new FileFolderData()
                .setFolderId(folderId)
                .setSystemCode(systemCode);
    }

    public static Documents processFileAndSignature(String pdfPath, String signPath, String docTypeId, String folderId, String systemCode) {
        File file = new File(pdfPath);
        File signature = new File(signPath);
        FileFolderData fileAttributesInfo = buildFileRequestWithFolderDetails(docTypeId, folderId, systemCode);
        return saveFileSign(fileAttributesInfo, file, signature, SC_OK);
    }

    public static void clearTempDirectory(String tempDirectoryPath) {
        Path directory = Paths.get(tempDirectoryPath);

        logger.info("Проверяем директорию: {}", tempDirectoryPath);

        if (!Files.exists(directory)) {
            logger.warn("Директория не существует: " + tempDirectoryPath);
            return;
        }

        if (!isDirectory(directory)) {
            logger.warn("Путь не является директорией: " + tempDirectoryPath);
            return;
        }

        try (Stream<Path> files = Files.list(directory)) {
            files.forEach(filePath -> {
                try {
                    if (isDirectory(filePath)) {
                        clearTempDirectory(filePath.toString());
                        deleteIfExists(filePath);
                        logger.info("Удалена директория: " + filePath.toAbsolutePath());
                    } else {
                        deleteIfExists(filePath);
                        logger.info("Удалён файл: " + filePath.toAbsolutePath());
                    }
                } catch (IOException e) {
                    logger.error("Ошибка при удалении файла: " + filePath.toAbsolutePath(), e);
                }
            });
            logger.info("Все файлы в директории успешно удалены: " + tempDirectoryPath);
        } catch (IOException e) {
            logger.error("Ошибка при очистке директории: " + tempDirectoryPath, e);
        }
    }
}