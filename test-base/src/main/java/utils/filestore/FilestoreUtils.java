package utils.filestore;

import models.cdp.filestore.FileFolderData;
import models.cdp.filestore.folders.FileInfo;
import models.cdp.filestore.folders.FolderContentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.List;

import static api.steps.cdp.fileStore.FileStoreSteps.searchFilesInFolder;
import static api.steps.cdp.reporter.ReporterSteps.deleteFilesByIds;
import static io.qameta.allure.Allure.step;
import static java.util.Optional.ofNullable;

public class FilestoreUtils {
    private static final Logger logger = LoggerFactory.getLogger(FilestoreUtils.class);

    public static List<String> getFileIdsByNameSuffix(String folderId, String fileNameSuffix) {
        return step("Получение ID файлов с суффиксом \"" + fileNameSuffix + "\" в папке " + folderId, () -> {
            FolderContentResponse folderContent = searchFilesInFolder(folderId, 200);

            return folderContent.getFiles().stream()
                    .filter(file -> file.getName().endsWith(fileNameSuffix))
                    .map(FileInfo::getVersionSeriesId)
                    .toList();
        });
    }

    public static void deleteFilesByNameSuffix(String folderId, String fileNameSuffix) {
        step("Удаление файлов с суффиксом \"" + fileNameSuffix + "\" из папки " + folderId, () -> {
            List<String> ids = getFileIdsByNameSuffix(folderId, fileNameSuffix);

            if (!ids.isEmpty()) {
                deleteFilesByIds(ids, 204);
            }
        });
    }

    public static List<String> getVersionSeriesIds(FolderContentResponse folderContent) {
        return ofNullable(folderContent.getFiles())
                .orElse(Collections.emptyList())
                .stream()
                .map(FileInfo::getVersionSeriesId)
                .toList();
    }

    public static void deleteAllFilesFromFolder(FileFolderData folder, int expectedHttpStatusCode) {
        step("Удаление всех файлов из папки " + folder.getFolderId(), () -> {
            FolderContentResponse folderContent =
                    searchFilesInFolder(folder.getFolderId(), expectedHttpStatusCode);

            List<String> versionSeriesIds = getVersionSeriesIds(folderContent);

            if (!versionSeriesIds.isEmpty()) {
                deleteFilesByIds(versionSeriesIds, 204);
            }
        });
    }

    public static void printFolderContent(String folderId) {
        FolderContentResponse folderContent = searchFilesInFolder(folderId, 200);

        if (folderContent.getFiles().isEmpty()) {
            logger.info("Папка {} пуста", folderId);
            return;
        }

        logger.info("В папке {} осталось {} файлов:", folderId, folderContent.getFiles().size());

        folderContent.getFiles().forEach(file ->
                logger.info("{} -> {}", file.getName(), file.getVersionSeriesId()));
    }
}