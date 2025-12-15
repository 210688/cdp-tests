package utils;

public enum ErrorMessage {
    BAD_CREDENTIALS("Ваш аккаунт заблокирован"),
    WRONG_NAME_OR_PASSWORD("Неправильное имя пользователя или пароль."),
    ENTER_PASSWORD("Введите пароль"),
    ENTER_WRONG_LOGIN_OR_PASSWORD("""
            Введен некорректный логин или пароль.
            Телефон может быть введен в любом формате, например, +79991234567.
            СНИЛС должен быть указан в виде последовательности цифр через дефисы или без разделителей.
            Электронная почта должна содержать символ @.
            Логин школьника в Электронном дневнике может содержать цифры, латинские буквы.

            Если вы не помните пароль, то воспользуйтесь функцией «Восстановить пароль»"""),
    USER_IS_NOT_FOUND("Пользователь не найден"),
    WRONG_NAME_OR_PASSWORD_SUDIR("""
            Введен некорректный логин или пароль или ваша учетная запись заблокирована.
            Убедитесь, что вводите корректные данные, или нажмите «Сменить пользователя» и введите логин и пароль еще раз.
            Используйте тот же пароль, что и для почтового аккаунта Единой почтовой системы Правительства Москвы или пароль для входа на компьютер в домене *.corp.mos.ru.
            Если вы забыли пароль, воспользуйтесь инструкцией"""),
    CAN_NOT_CREATE_USER_WITHOUT_FIO("Некорректное ФИО!"),
    CAN_NOT_CREATE_USER_WITHOUT_SNILS("Невалидное значение поля СНИЛС!"),
    CAN_NOT_CREATE_USER_WITHOUT_EMAIL("Некорректная электронная почта!"),
    CAN_NOT_CREATE_USER_WITHOUT_ORGANIZATION("Невозможно сохранить пользователя без привязки к организации"),
    CAN_NOT_CREATE_USER_WITHOUT_REQUIRED_FIELD("Не заполнены обязательные поля"),
    CAN_NOT_CREATE_DICTIONARY_REQUIRED_FIELD("Не заполнены обязательные поля."),
    REQUIRED_FIELDS_NOT_FIELD("Не заполнены обязательные поля."),
    REQUIRED_FIELDS_NOT_FIELDS("Не заполнены обязательные поля!"),
    CAN_NOT_CREATE_DICTIONARY_EXISTING_NAME("Словарь с таким nick уже существует."),
    CAN_NOT_CREATE_DICTIONARY_NICK_NUMBER("Невозможно создать ник атрибута справочника, начинающегося с символа 4."),
    MESSAGE_BLOCK_USER("Неподтвержденная учетная запись"),
    FILE_NOT_FOUND("Получить файл: ресурс не найден, Файл не найден allVersionHistoryfdfafdd0-1a25-41e6-a529-33e58e3eabd9OASI"),
    PUBMESSAGE_NOT_FOUND("PubMessageType not found. SystemId=null, DocumentType=null"),
    REQUIRED_REQUEST_BODY_IS_EMPTY("Required request body is missing"),
    CHED_ERROR_USER_MESSAGE("Получение документа: ресурс не найден, Ошибка получения документа Загрузка файлов в ЦХЭД., Документ не найден."),
    CHED_ERROR_MESSAGE("error on AbstractDocumentService.fetchDocument(id: 1, type: DOWNLOAD)"),
    ERKNM_ERROR("Ошибка обработки XML объекта.javax.xml.bind.UnmarshalException"),
    OPERATION_NOT_FOUND_ERROR("operation not found: id=0"),
    DSSIGN_ERROR_USER_MESSAGE("Получить операцию подписания: ресурс не найден, Операция не найдена."),
    ERKNM_ERROR_ID("error on ErknmService.inspectionDecisionCreateRequest(inspectionDecisionId: 0d7bde2c-0262-440e-b415-1b173f7ff1)"),
    ERKNM_PSO_ERROR("Прием входящих сообщений ПСО: внутренняя ошибка сервера"),
    ERKNM_ERROR_RECEIVING_DOCUMENT("Первичная передача паспорта проверки: ресурс не найден, Ошибка получения документа Решение о проверке., " +
            "Документ не найден."),
    POST_NOT_SUPPORTED("Request method 'POST' not supported"),
    REPORTER_WORD_ERROR("Вставка документа Word (Html, Rtf) в исходный документ Word (Html, Rtf) " +
            "и запись результата в хранилище: внутренняя ошибка сервера"),
    UNSUPPORTED_BUS_MESSAGE_TYPE("java.lang.UnsupportedOperationException: Unsupported bus message type: 1"),
    CREATE_DATE_FORM_REQUIRED("Required String parameter 'createDateFrom' is not present"),
    DELETE_DOCUMENT_DOWNLOAD("Удаление документа заданного типа: ресурс не найден, Ошибка удаления документа" +
            " Загрузка файлов в ЦХЭД., Ошибка получения документа Загрузка файлов в ЦХЭД., Документ не найден."),

    DELETE_DOCUMENT_ADDRESS("Удаление документа: ресурс не найден, Ошибка удаления документа" +
                                     " Адрес., Ошибка получения документа Адрес., Документ не найден."),

    DELETE_DOCUMENT_ACCESS("Удаление документа заданного типа: ресурс не найден, Ошибка удаления документа" +
            " Заявка на предоставление прав доступа., Ошибка получения документа Заявка на предоставление прав доступа.," +
            " Документ не найден."),

    DELETE_DOCUMENT_USER_REG_REQUEST("Удаление документа заданного типа: ресурс не найден," +
            " Ошибка удаления документа Заявка на регистрацию пользователей., Ошибка получения документа Заявка на регистрацию пользователей.," +
            " Документ не найден.");


    public final String content;

    ErrorMessage(String content) {
        this.content = content;
    }
}
