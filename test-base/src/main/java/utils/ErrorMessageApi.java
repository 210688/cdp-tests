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
<<<<<<< HEAD
    DELETE_DOCUMENT_LAND("Удаление документа: ресурс не найден, Ошибка удаления документа" +
                                          " Кадастровыq участок., Ошибка получения документа Кадастровыq участок.," +
                                          " Документ не найден.");
=======
    DELETE_DOCUMENT_DOWNLOAD("Удаление документа заданного типа: ресурс не найден, Ошибка удаления документа" +
            " Загрузка файлов в ЦХЭД., Ошибка получения документа Загрузка файлов в ЦХЭД., Документ не найден."),
    DELETE_DOCUMENT_SPECIFIED("Удаление документа заданного типа: ресурс не найден, Ошибка удаления документа" +
            " Решение о проверке., Ошибка получения документа Решение о проверке., Документ не найден.");
>>>>>>> f5f052427c67a46ce66cf59cba8b7b3a4e700957


    public final String content;

    ErrorMessageApi(String content) {
        this.content = content;
    }
}
