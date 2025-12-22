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
    DELETE_DOCUMENT_LAND("Удаление документа: ресурс не найден, Ошибка удаления документа" +
                                          " Кадастровыq участок., Ошибка получения документа Кадастровыq участок.," +
                                          " Документ не найден."),
    DELETE_DOCUMENT_STATUS_FOR_PGU("Удаление документа заданного типа: ресурс не найден, Ошибка удаления документа" +
            " Отправка статуса на ПГУ v6.1., Ошибка получения документа Отправка статуса на ПГУ v6.1.," +
            " Документ не найден."),
    DELETE_DOCUMENT_REQUEST("Удаление документа заданного типа: ресурс не найден, Ошибка удаления документа" +
            " Заявка на предоставление прав доступа., Ошибка получения документа Заявка на предоставление прав доступа.," +
            " Документ не найден."),
    DELETE_DOCUMENT_DOWNLOAD("Удаление документа заданного типа: ресурс не найден, Ошибка удаления документа" +
            " Загрузка файлов в ЦХЭД., Ошибка получения документа Загрузка файлов в ЦХЭД., Документ не найден."),
    DELETE_DOCUMENT_SPECIFIED("Удаление документа заданного типа: ресурс не найден, Ошибка удаления документа" +
            " Решение о проверке., Ошибка получения документа Решение о проверке., Документ не найден."),
    DELETE_DOCUMENT_ADDRESS("Удаление документа: ресурс не найден, Ошибка удаления документа" +
            " Адрес., Ошибка получения документа Адрес., Документ не найден."),
    DELETE_DOCUMENT_ACCESS("Удаление документа заданного типа: ресурс не найден, Ошибка удаления документа" +
            " Заявка на предоставление прав доступа., Ошибка получения документа Заявка на предоставление прав доступа.," +
            " Документ не найден.");


    public final String content;

    ErrorMessageApi(String content) {
        this.content = content;
    }
}
