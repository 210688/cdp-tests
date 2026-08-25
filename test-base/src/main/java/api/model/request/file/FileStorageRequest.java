package api.model.request.file;

/** Параметры выбора endpoint для multipart-загрузки файла. */
public record FileStorageRequest(
        String storageType,
        String fileId,
        String fileName
) {
}
