package utils;

public enum ErrorMessageApi {

    CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_FIELD("Не заполнены обязательные поля"),
    CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_UID("Не указан идентификатор пользователя"),
    CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_FIO("Не указано ФИО пользователя"),
    CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_SNILS("Не указан СНИЛС пользователя"),
    CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_TITLE("Не указана должность пользователя"),
    CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_EMAIL("Не указан адрес электронной почты пользователя"),
    CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_PHONE("Не указан номер телефона пользователя"),
    PUBMESSAGE_NOT_FOUND("PubMessageType not found. SystemId=null, DocumentType=null"),
    AUTHENTICATION_REQUIRED("Full authentication is required to access this resource"),
    DELETE_DOCUMENT_BUILDING("Удаление документа: ресурс не найден, Ошибка удаления документа" +
            " Характеристики здания, строения, сооружения., Ошибка получения документа Характеристики здания, строения, сооружения.," +
            " Документ не найден."),
    DELETE_DOCUMENT_BUILDING_TYPE("Удаление документа заданного типа: ресурс не найден, Ошибка удаления документа" +
            " Характеристики здания, строения, сооружения., Ошибка получения документа Характеристики здания, строения, сооружения.," +
            " Документ не найден."),
    DELETE_DOCUMENT_DOWNLOAD("Удаление документа заданного типа: ресурс не найден, Ошибка удаления документа" +
            " Загрузка файлов в ЦХЭД., Ошибка получения документа Загрузка файлов в ЦХЭД., Документ не найден."),
    DELETE_DOCUMENT_SPECIFIED("Удаление документа заданного типа: ресурс не найден, Ошибка удаления документа" +
            " Решение о проверке., Ошибка получения документа Решение о проверке., Документ не найден."),
    DELETE_DOCUMENT_BTI("Справочник улиц: внутренняя ошибка сервера"),
    DELETE_FOLDER_FILESTORE("Удалить папку: ресурс не найден, Папка не найдена %s"),
    DELETE_SIGN_FILE("File does not have given signature");


    public final String content;

    ErrorMessageApi(String content) {
        this.content = content;
    }
}
