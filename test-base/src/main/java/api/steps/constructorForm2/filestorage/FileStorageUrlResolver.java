package api.steps.constructorForm2.filestorage;

import static data.endpoints.ConstructorFormEndpoint.*;

public class FileStorageUrlResolver {

    public static String resolve(FileStorageRequest request) {
        validate(request);

        boolean hasStorageType = request.storageType() != null;
        boolean hasFileId = request.fileId() != null;

        // Добавление файла с заданным типом хранилища и явным идентификатором файла
        if (hasStorageType && hasFileId) {
            return ADD_FILE_WITH_ID_NEW.getUrlWithParams(
                    request.storageType(),
                    request.fileId(),
                    request.fileName()
            );
        }

        // Добавление файла с заданным типом хранилища
        if (hasStorageType) {
            return ADD_FILE.getUrlWithParams(
                    request.storageType(),
                    request.fileName()
            );
        }

        // Добавление файла с дефолтным типом хранилища и явным идентификатором файла
        if (hasFileId) {
            return ADD_FILE_WITH_ID_WITH_DEFAULT_STORAGE_TYPE.getUrlWithParams(
                    request.fileId(),
                    request.fileName()
            );
        }

        // Добавление файла с дефолтным типом хранилища
        return ADD_FILE_WITH_DEFAULT_STORAGE_TYPE.getUrlWithParams(
                request.fileName()
        );
    }

    public static String resolveUpdate(FileStorageRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Запрос на обновление файла не задан.");
        }

        if (request.fileId() == null) {
            throw new IllegalArgumentException("fileId обязателен для обновления файла.");
        }

        return UPDATE_FILE.getUrlWithParams(
                request.fileId()
        );
    }

    public static String resolveGetFileAsBase64(String fileId) {
        if (fileId == null || fileId.isBlank()) {
            throw new IllegalArgumentException("fileId обязателен для получения файла в base64.");
        }

        return GET_FILE_AS_BASE64.getUrlWithParams(fileId);
    }

    public static String resolveGetFile(String fileId) {
        if (fileId == null || fileId.isBlank()) {
            throw new IllegalArgumentException("fileId обязателен для получения файла.");
        }

        return GET_FILE.getUrlWithParams(fileId);
    }

    private static void validate(FileStorageRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Запрос на загрузку файла не задан.");
        }


        if (request.fileName() == null || request.fileName().isBlank()) {
            throw new IllegalArgumentException("Имя файла обязательно для загрузки.");
        }
    }
}