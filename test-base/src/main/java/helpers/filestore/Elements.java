package helpers.filestore;


import models.cdp.filestore.FileFolderData;
import models.cdp.filestore.fileInfo.FilesInfoListResponse;
import models.cdp.filestore.fileInfo.FilesInfoWrapperResponse;


import java.util.Objects;

public class Elements {

    public static String getFileId(FilesInfoWrapperResponse filesResponse) {
        if (filesResponse.getFiles() != null && !filesResponse.getFiles().isEmpty()) {
            return filesResponse.getFiles().get(0).getId();
        } else {
            throw new RuntimeException("Список файлов пуст или отсутствует");
        }
    }

    public static String getVersionSeriesId(FilesInfoWrapperResponse filesResponse) {
        if (filesResponse.getFiles() == null || filesResponse.getFiles().isEmpty()) {
            throw new RuntimeException("Список файлов пуст или отсутствует");
        }

        return filesResponse.getFiles().stream()
                .map(FilesInfoListResponse::getVersionSeriesId)
                .filter(Objects::nonNull) // фильтруем только ненулевые значения
                .findFirst()
                .orElseThrow(() -> new RuntimeException("versionSeriesId не найден в списке файлов"));
    }

    public static String getName(FilesInfoWrapperResponse filesResponse) {
        if (filesResponse.getFiles() != null && !filesResponse.getFiles().isEmpty()) {
            return filesResponse.getFiles().get(0).getName();
        } else {
            throw new RuntimeException("Имя файла не должно быть пустым");
        }
    }

    public static String getFolderId(FilesInfoWrapperResponse filesResponse) {
        if (filesResponse.getFiles() != null && !filesResponse.getFiles().isEmpty()) {
            return filesResponse.getFiles().get(0).getName();
        } else {
            throw new RuntimeException("Имя файла не должно быть пустым");
        }
    }

    private FileFolderData createFileRequest() {
        final String SYSTEM_CODE = "AUTOTEST";
        return new FileFolderData().setSystemCode(SYSTEM_CODE);
    }

    public static String getTrimmedFileId(String fileId) {
        return fileId.split(";")[0];
    }
}

