package data.enums;

public enum FileStoreErrorMessage {
    GET_FILE_NOT_FOUND("Получить файл: ресурс не найден"),
    GET_FILE_HISTORY_NOT_FOUND("Получить историю изменения файла: ресурс не найден");

    public final String message;

    FileStoreErrorMessage(String message) {
        this.message = message;
    }
}