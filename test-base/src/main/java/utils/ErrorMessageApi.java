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
    DELETE_DOCUMENT_PROVIDER("Удаление провайдера: ресурс не найден, Провайдер УЦ не найден."),

    DELETE_DOCUMENT_USER_REG_REQUEST("Удаление документа заданного типа: ресурс не найден," +
            " Ошибка удаления документа Заявка на регистрацию пользователей., Ошибка получения документа Заявка на регистрацию пользователей.," +
            " Документ не найден."),
    DELETE_DOCUMENT_BUILDING("Удаление документа: ресурс не найден, Ошибка удаления документа" +
            " Характеристики здания, строения, сооружения., Ошибка получения документа Характеристики здания, строения, сооружения.," +
            " Документ не найден."),
    DELETE_DOCUMENT_BUILDING_TYPE("Удаление документа заданного типа: ресурс не найден, Ошибка удаления документа" +
            " Характеристики здания, строения, сооружения., Ошибка получения документа Характеристики здания, строения, сооружения.," +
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
    DELETE_DOCUMENT_BTI("Справочник улиц: внутренняя ошибка сервера"),
    DELETE_FOLDER_FILESTORE("Удалить папку: ресурс не найден, Папка не найдена %s"),

    DELETE_SIGN_FILE("File does not have a signature"),
    DELETE_DOCUMENT_ADDRESS("Удаление документа: ресурс не найден, Ошибка удаления документа"+
                                    " Адрес., Ошибка получения документа Адрес., Документ не найден."),
    DELETE_DOCUMENT_ACCESS("Удаление документа заданного типа: ресурс не найден, Ошибка удаления документа"+
                                   " Заявка на предоставление прав доступа., Ошибка получения документа Заявка на предоставление прав доступа.,"+
                                   " Документ не найден."),
    DELETE_DOCUMENT_SERVICE("Получение услуги: ресурс не найден, Ошибка получения документа Сервис.,"+
            " Документ не найден."),
    VERIFY_DOCUMENT_ACCESS("Установить права доступа в соответствии с заявкой: ресурс не найден, Ошибка получения документа Заявка на предоставление прав доступа.," +
            " Документ не найден."),
    DOCUMENT_TYPE_IS_NOT_SUPPORTED("Обновление данных документа заданного типа через JSON Patch (частичное): ресурс не найден, Тип документа не поддерживается."),
    DOCUMENT_NOT_FOUND("Обновление данных документа заданного типа через JSON Patch (частичное): ресурс не найден, Ошибка патча документа Заявка на предоставление прав доступа.," +
            " Документ не найден."),
    JSON_PARSE_ERROR("org.springframework.http.converter.HttpMessageNotReadableException: JSON parse error: Cannot" +
            " deserialize instance of `java.util.ArrayList<com.github.fge.jsonpatch.JsonPatchOperation>` out of END_OBJECT" +
            " token; nested exception is com.fasterxml.jackson.databind.exc.MismatchedInputException: Cannot deserialize" +
            " instance of `java.util.ArrayList<com.github.fge.jsonpatch.JsonPatchOperation>` out of END_OBJECT token\n" +
            " at [Source: (PushbackInputStream); line: 1, column: 2]"),
    INVALID_DOCUMET_TYPE_SHORT_CODE("Обновление данных документа заданного типа через JSON Patch (частичное): ошибочный запрос," +
            " Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: !"),
    REQUEST_METHOD_GET_NOT_SUPPORTED("org.springframework.web.HttpRequestMethodNotSupportedException: Request method 'GET' not supported");


    public final String content;

    ErrorMessageApi(String content) {
        this.content = content;
    }
}
