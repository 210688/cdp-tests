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
            " Кадастровый участок., Ошибка получения документа Кадастровый участок.," +
            " Документ не найден."),

    GETTING_DOCUMENT_RESOURCE_NOT_FOUND_ADDRESS("Получение документа: ресурс не найден, Ошибка получения документа Кадастровыq участок., Документ не найден."),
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
    DELETE_DOCUMENT_ADDRESS("Удаление документа: ресурс не найден, Ошибка удаления документа" +
            " Адрес., Ошибка получения документа Адрес., Документ не найден."),
    DELETE_DOCUMENT_ACCESS("Удаление документа заданного типа: ресурс не найден, Ошибка удаления документа" +
            " Заявка на предоставление прав доступа., Ошибка получения документа Заявка на предоставление прав доступа.," +
            " Документ не найден."),
    DELETE_DOCUMENT_SERVICE("Получение услуги: ресурс не найден, Ошибка получения документа Сервис.," +
            " Документ не найден."),
    VERIFY_DOCUMENT_ACCESS("Установить права доступа в соответствии с заявкой: ресурс не найден, Ошибка получения документа Заявка на предоставление прав доступа.," +
            " Документ не найден."),
    DOCUMENTS_TYPE_IS_NOT_SUPPORTED("Обновление данных документа заданного типа через JSON Patch (частичное): ресурс не найден, Тип документа не поддерживается."),
    DOCUMENT_NOT_FOUND("Обновление данных документа заданного типа через JSON Patch (частичное): ресурс не найден, Ошибка патча документа Заявка на предоставление прав доступа.," +
            " Документ не найден."),
    UPDATEDOCUMENT_DATA_RESOURCE_ADDRESS_NOT_FOUND("Обновление данных документа заданного типа через JSON Patch (частичное): ресурс не найден, Ошибка патча документа Адрес.," +
            " Документ не найден."),
    UNABLE_TO_DESERIALIZE_JSON_STRING("unable to deserialize Json string"),


    UPDATEDOCUMENT_DATA_RESOURCE_NOT_FOUND("Обновление данных документа: ресурс не найден, Ошибка патча документа Адрес.," +
            " Документ не найден."),
    JSON_PARSE_ERROR("org.springframework.http.converter.HttpMessageNotReadableException: JSON parse error: Cannot" +
            " deserialize instance of `java.util.ArrayList<com.github.fge.jsonpatch.JsonPatchOperation>` out of END_OBJECT" +
            " token; nested exception is com.fasterxml.jackson.databind.exc.MismatchedInputException: Cannot deserialize" +
            " instance of `java.util.ArrayList<com.github.fge.jsonpatch.JsonPatchOperation>` out of END_OBJECT token\n" +
            " at [Source: (PushbackInputStream); line: 1, column: 2]"),

    JSON_PARSE_ERROR_ADDRESS_LAND("org.springframework.http.converter.HttpMessageNotReadableException: JSON parse" +
            " error: Missing type id when trying to resolve subtype of [simple type, class com.github.fge.jsonpatch.JsonPatchOperation]:" +
            " missing type id property 'op' (for POJO property '#temporary-name'); nested exception is" +
            " com.fasterxml.jackson.databind.exc.InvalidTypeIdException: Missing type id when trying to resolve subtype" +
            " of [simple type, class com.github.fge.jsonpatch.JsonPatchOperation]: missing type id property 'op' (for POJO" +
            " property '#temporary-name')\n" +
            " at [Source: (PushbackInputStream); line: 1, column: 2] (through reference chain: java.util.ArrayList[0])"),

    UNRECOGNIZED_TOKEN("org.springframework.http.converter.HttpMessageNotReadableException: JSON parse error:" +
            " Unexpected character ('(' (code 40)): expected a valid value (JSON String, Number, Array, Object or token" +
            " 'null', 'true' or 'false'); nested exception is com.fasterxml.jackson.core.JsonParseException: Unexpected" +
            " character ('(' (code 40)): expected a valid value (JSON String, Number, Array, Object or token 'null'," +
            " 'true' or 'false')\n at [Source: (PushbackInputStream); line: 1, column: 2]"),

    JSON_PARSE_ERROR_BUILDING("org.springframework.http.converter.HttpMessageNotReadableException: JSON parse error:" +
            " Cannot deserialize instance of `ru.reinform.cdp.addresses.model.BuildingDocument` out of START_ARRAY token;" +
            " nested exception is com.fasterxml.jackson.databind.exc.MismatchedInputException: Cannot deserialize instance" +
            " of `ru.reinform.cdp.addresses.model.BuildingDocument` out of START_ARRAY token\n" +
            " at [Source: (PushbackInputStream); line: 1, column: 1]"),
    JSON_PARSE_ERROR_REQUEST("org.springframework.http.converter.HttpMessageNotReadableException: JSON parse error:" +
            " Cannot deserialize instance of `java.util.ArrayList<java.lang.Object>` out of START_OBJECT token; nested exception" +
            " is com.fasterxml.jackson.databind.exc.MismatchedInputException: Cannot deserialize instance of" +
            " `java.util.ArrayList<java.lang.Object>` out of START_OBJECT token\n" +
            " at [Source: (PushbackInputStream); line: 1, column: 1]"),

    JSON_PARSE_ERROR_LAND_ADDRESS("org.springframework.http.converter.HttpMessageNotReadableException: JSON parse error: Cannot deserialize instance of `ru.reinform.cdp.addresses.model.LandDocument` out of START_ARRAY token; nested exception is com.fasterxml.jackson.databind.exc.MismatchedInputException: Cannot deserialize instance of `ru.reinform.cdp.addresses.model.LandDocument` out of START_ARRAY token\n" +
            " at [Source: (PushbackInputStream); line: 1, column: 1]"),
    JSON_PARSE_ERROR_LAND_CHARACTERS_ADDRESS("org.springframework.http.converter.HttpMessageNotReadableException: JSON parse error: Unexpected character ('!' (code 33)): was expecting double-quote to start field name; nested exception is com.fasterxml.jackson.core.JsonParseException: Unexpected character ('!' (code 33)): was expecting double-quote to start field name\n" +
            " at [Source: (PushbackInputStream); line: 1, column: 3]"),
    ERROR_CREATE_TYPE_LAND("error on AbstractDocumentService.fetchDocument(id: create, type: LAND)"),
    PROCESS_NOT_FOUND("java.lang.IllegalArgumentException: Process 1,1 not found"),
    PROCESS_NOT_FOUND_LAND("java.lang.IllegalArgumentException: Process ! not found"),
    JSON_PARSE_ERROR_REQUEST_ADDRESS("org.springframework.http.converter.HttpMessageNotReadableException: JSON parse error: Cannot deserialize instance of `com.fasterxml.jackson.databind.node.ObjectNode` out of START_ARRAY token; nested exception is com.fasterxml.jackson.databind.exc.MismatchedInputException: Cannot deserialize instance of `com.fasterxml.jackson.databind.node.ObjectNode` out of START_ARRAY token\n at [Source: (PushbackInputStream); line: 1, column: 1]"),
    INVALID_DOCUMENT_TYPE_SHORT_CODE_ADDRESS("Обновление данных документа заданного типа через JSON Patch (частичное): ошибочный запрос, " +
            "Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: ADDRESS,ADDRESS"),
    INVALID_DOCUMENT_ADDRESS("Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: ADDRESS,ADDRESS"),
    REQUEST_METHOD_GET_NOT_SUPPORTED("org.springframework.web.HttpRequestMethodNotSupportedException: Request method 'GET' not supported"),
    TYPE_LAND_ADDRESS("error on AbstractDocumentService.fetchDocument(id: 1b55d6d2-dadb-468a-bb21-3b4791e660be, type: LAND)"),
    INVALID_DOCUMENT_TYPE_SHORT_CODE("Обновление данных документа заданного типа через JSON Patch (частичное): ошибочный запрос, " +
            "Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: REQUEST,REQUEST"),
    DOCUMENT_NOT_FOUND_BUILDING("Получение документа: ресурс не найден, " +
            "Ошибка получения документа Характеристики здания, строения, сооружения., Документ не найден."),
    ERROR_CALCULATING_SHORT_DOCUMENT_TYPE_CODES("Добавление записи лога виртуальной сущности: внутренняя ошибка сервера, " +
            "Ошибка вычисления краткого кода типа документа"),
    DOCUMENT_NOT_FOUND_MISSING_RIGHTS("Получение документа: ресурс не найден, " +
            "Ошибка получения документа Характеристики здания, строения, сооружения., Документ не найден.," +
            "\"Получение документов : отказ в доступе => Ошибка подготовки данных для получения документов\" +\n" +
            "            \"  => У текущего пользователя нет доступа к данному действию\"), "),
    SEND_NOTIFICATION_OF_THE_RESULTS_OF_THE_REVIEW("Отправить уведомление о результатах рассмотрения заявки на предоставление прав доступа:" +
            " ресурс не найден, Ошибка отправки уведомления о результатах рассмотрения заявки на предоставление прав доступа.," +
            " Ошибка получения документа Заявка на предоставление прав доступа., Документ не найден."),
    GETTING_DOCUMENT_TYPE_DESCRIPTION_INVALID_REQUEST("Получение описания типа документа: ошибочный запрос, " +
            "Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: REQUEST,REQUEST"),
    GETTING_DOCUMENT_TYPE_DESCRIPTION_INVALID_LAND("Получение описания типа документа: ошибочный запрос, " +
            "Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: LAND,LAND"),
    RESOURCE_NOT_FOUND_DOCUMENT("Получение документа заданного типа по идентификатору: ресурс не найден, " +
            "Тип документа не поддерживается."),
    INCORRECT_SYSTEM_CODE_AUTOTEST("У текущего пользователя нет доступа к данному действию, " +
            "Некорректный код системы: AUTOTEST,AUTOTEST"),
    INCORRECT_SYSTEM_CODE_CHARACTERS("У текущего пользователя нет доступа к данному действию, " +
            "Некорректный код системы: !"),
    CURRENT_USER_DOES_NOT_HAVE_ACCESS_TO_THIS_ACTION("У текущего пользователя нет доступа к данному действию"),
    GETTING_DOCUMENT_TYPE_DESCRIPTION_RESOURCE_NOT_FOUND("Получение описания типа документа: ресурс не найден, " +
            "Тип документа не поддерживается."),
    CREATING_DOCUMENT_INTERNAL_SERVER_ERROR("Создание документа: внутренняя ошибка сервера, " +
            "Ошибка создания документа Адрес."),
    DOCUMENT_CREATION_ACCESS_DENIED("Создание документа: отказ в доступе, " +
            "Ошибка создания документа Адрес., Ошибка переиндексации документов, Обновление документов: отказ в доступе =>" +
            " Ошибка подготовки данных для создания/обновления документов в Solr => У текущего пользователя нет доступа к данному действию"),
    GETTING_DOCUMENT_TYPE_DESCRIPTION_INVALID_REQUEST_SHORT_CODE("Получение описания типа документа: ошибочный запрос, " +
            "Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: !"),
    DELETING_DOCUMENT_OF_SPECIFIED_TYPE("Удаление документа заданного типа: ошибочный запрос, Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: REQUEST,REQUEST"),
    DOCUMENT_NOT_FOUND_ID("Получение документа заданного типа по идентификатору: ресурс не найден, Ошибка получения документа Заявка на предоставление прав доступа., Документ не найден."),
    DOCUMENT_TYPE_IS_NOT_SUPPORTES_DELETE("Удаление документа заданного типа: ресурс не найден, Тип документа не поддерживается."),

    INVALID_DOCUMENT_TYPE_SHORT_CODE_DELETE("Удаление документа заданного типа: ошибочный запрос, Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: !"),
    INVALID_DOCUMENT_TYPE_SHORT_CODE_RECEIVING("Получение документа заданного типа по идентификатору: ошибочный запрос, Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: !"),
    CURRENT_USER_DOES_NOT_HAVE_DELETE_ACCESS("Удаление документа заданного типа: отказ в доступе, " +
            "Ошибка удаления документа Заявка на предоставление прав доступа., " +
            "Ошибка удаления документов из индекса, " +
            "Удаление документов по идентификатору: отказ в доступе => Ошибка подготовки данных для удаления документов" +
            " заданного типа с заданными идентификаторами => У текущего пользователя нет доступа к данному действию"),
    ADDRESSES_DENIES_UPDATE("Обновление данных документа заданного типа через JSON Patch (частичное): отказ в доступе," +
            " Ошибка патча документа Адрес., Ошибка обновления документа Адрес., Ошибка переиндексации документов," +
            " Обновление документов: отказ в доступе => Ошибка подготовки данных для создания/обновления документов в Solr" +
            " => У текущего пользователя нет доступа к данному действию"),

    CURRENT_USER_DOES_NOT_HAVE_RECEIPT_ACCESS("Получение документа: отказ в доступе, " +
            "Ошибка получения документа Заявка на предоставление прав доступа., " +
            "Ошибка получения документов из индекса, " +
            "Получение документов по идентификатору: отказ в доступе => Ошибка подготовки данных для получения документов" +
            " заданного типа с заданными идентификаторами => У текущего пользователя нет доступа к данному действию"),
    DOCUMENT_TYPE_IS_NOT_DELETE_SUPPORTES("Удаление документа заданного типа: ресурс не найден, Тип документа не поддерживается."),
    ERROR_CALCULATING_SHORT_CODE("Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: !"),
    CURRENT_USER_DOES_NOT_HAVE_ACCESS("Ошибка создания документа Заявка на предоставление прав доступа., " +
            "Ошибка получения номера документа., " +
            "Ошибка получения данных, " +
            "Получение следующего значения последовательности: отказ в доступе => Ошибка генерации нового элемента" +
            " последовательности. => У текущего пользователя нет доступа к данному действию"),
    INVALID_DOCUMENT_TYPE_REQUEST("Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: REQUEST,REQUEST"),
    ERROR_CREATING_DOCUMENT("Ошибка создания документа Заявка на предоставление прав доступа."),
    DOCUMENT_TYPE_IS_NOT_SUPPORTED("Тип документа не поддерживается."),
    ERROR_CALCULATING_SHORT_CODE_REQUEST("Обновление данных документа заданного типа через JSON Patch (частичное): ошибочный запрос, " +
            "Ошибка вычисления краткого кода типа документа, " +
            "Некорректный краткий код типа документа: REQUEST,REQUEST"),
    DOCUMENT_TYPE_IS_NOT_SUPPORTED_PATCH("Обновление данных документа заданного типа через JSON Patch (частичное): ресурс не найден, " +
            "Тип документа не поддерживается."),
    DOCUMENT_PATCH_ERROR("Обновление данных документа заданного типа через JSON Patch (частичное): ресурс не найден, " +
            "Ошибка патча документа Заявка на предоставление прав доступа., " +
            "Документ не найден."),
    ERROR_CALCULATING_SHORT_DOCUMENT_TYPE_CODE("Ошибка вычисления краткого кода типа документа, " +
            "Некорректный краткий код типа документа: REQUEST,REQUEST"),
    INVALID_DOCUMENT_TYPE_SHORT_CODE_PATCH("Обновление данных документа заданного типа через JSON Patch (частичное): ошибочный запрос," +
            " Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: !"),
    INVALID_DOCUMENT_REQUEST("Получение документа заданного типа по идентификатору: ошибочный запрос, Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: REQUEST,REQUEST"),
    DOCUMENT_TYPE_IS_NOT_SUPPORTED_UPDATE("Тип документа не поддерживается."),
    INVALID_VALUE_NULL("java.lang.IllegalArgumentException: Invalid value 'NULL' for orders given! Has to be either 'desc' or 'asc' (case insensitive)."),

    INVALID_VALUE_DOC_ID_NULL("java.lang.IllegalArgumentException: Invalid value '99ad0734-1682-4772-9bfb-06feb8ec3281' for orders given! Has to be either 'desc' or 'asc' (case insensitive)."),
    INVALID_TYPE_IN_DOCUMENT_STRING("org.springframework.http.converter.HttpMessageNotReadableException: JSON parse error: Cannot construct instance of `generated.Address` (although at least one Creator exists): no String-argument constructor/factory method to deserialize from String value ('город Москва, внутригородская территория поселение Щаповское, квартал № 3, дом 159, строение 3'); nested exception is com.fasterxml.jackson.databind.exc.MismatchedInputException: Cannot construct instance of `generated.Address` (although at least one Creator exists): no String-argument constructor/factory method to deserialize from String value ('город Москва, внутригородская территория поселение Щаповское, квартал № 3, дом 159, строение 3')"),
    INVALID_DOCUMET_TYPE_SHORT_CODE("Обновление данных документа заданного типа через JSON Patch (частичное): ошибочный запрос," +
            " Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: !"),
    DELETING_DOCUMENT_RESOURCE_NOT_FOUND_BUILDING("Удаление документа: ресурс не найден, Ошибка удаления" +
            " документа Характеристики здания, строения, сооружения., Ошибка получения документа Характеристики здания," +
            " строения, сооружения., Документ не найден."),
    IDEENTIFIERS_INVALID_REQUEST("Получение документов заданного типа по массиву идентификаторов: ошибочный запрос, Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: REQUEST,REQUEST"),
    ERROR_UPDATING_DOCUMENT("Ошибка обновления документа Заявка на предоставление прав доступа."),
    ERROR_RECEIVING_DOCUMENT_ADDRESS("Получение документа: ресурс не найден, Ошибка получения документа Адрес., Документ не найден."),
    ERROR_RECEIVING_DOCUMENT_ADDRESS_DELETE("Удаление документа: ресурс не найден, Ошибка удаления документа Адрес., Ошибка получения документа Адрес., Документ не найден."),
    GETTING_NUMBER_OF_DOCUMENTS("Получение количества документов заданного типа: ошибочный запрос, Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: REQUEST,REQUEST"),
    SEARCH_FOR_DOCUMENTS_OF_GIVEN_TYPE_BY_NODES("Поиск документов заданного типа по узлам JSON: ошибочный запрос, Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: REQUEST,REQUEST"),
    SEARCH_FOR_DOCUMENTS_OF_GIVEN_TYPE_BY_NODES_ONE("Поиск документов заданного типа по узлам JSON: ошибочный запрос, Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: 1"),
    SEARCH_FOR_DOCUMENTS_OF_GIVEN_TYPE_BY_NODES_BUILDING("Поиск документов заданного типа по узлам JSON: ошибочный запрос, Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: BUILDING,BUILDING"),
    DOCUMENT_TYPE_IS_NOT_SUPPORTED_FOR_RECEIPT("Получение количества документов заданного типа: ресурс не найден, Тип документа не поддерживается."),
    ERROR_CALCULATING_DOCUMENT_TYPE("Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: 1"),
    DOCUMENT_TYPE_IS_NOT_SUPPORTED_FOR_RECEIVED("Получение документа заданного типа по идентификатору: ресурс не найден, Тип документа не поддерживается."),
    ERROR_RECEIVING_DOCUMENT_CHARACTERISTICS("Получение документа: ресурс не найден, Ошибка получения документа Характеристики здания, строения, сооружения., Документ не найден."),
    ERROR_RECEIVING_DOCUMENT_CHARACTERISTICS_ADDRESS("Получение документа заданного типа по идентификатору: ресурс не найден, Ошибка получения документа Характеристики здания, строения, сооружения., Документ не найден."),
    SEARCH_DOCUMENT_TYPE_IS_NOT_SUPPORTED_FOR_RECEIVED("Поиск документов заданного типа по узлам JSON: ресурс не найден, Тип документа не поддерживается."),
    SEARCH_FOR_DOCUMENT_IDENTIFIERS_OF_GIVEN_TYPE("Поиск идентификаторов документов заданного типа по узлам JSON: ошибочный запрос, Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: REQUEST,REQUEST"),
    SEARCH_FOR_DOCUMENT_IDENTIFIERS_OF_GIVEN_TYPE_LAND("Поиск идентификаторов документов заданного типа по узлам JSON: ошибочный запрос, Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: LAND,LAND"),
    SEARCH_FOR_DOCUMENT_IDENTIFIERS_DOCUMENT_TYPE_IS_NOT_SUPPORTED("Поиск идентификаторов документов заданного типа по узлам JSON: ресурс не найден, Тип документа не поддерживается."),
    SEARCH_FOR_DOCUMENT_IDENTIFIERS_DOCUMENT_INVALID_DOCUMENT("Поиск идентификаторов документов заданного типа по узлам JSON: ошибочный запрос, Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: !"),
    SEARCH_DOCUMENT_TYPE_IS_NOT_SUPPORTED_FOR_RECEIVED_ERRONEOUS_REQUEST("Поиск документов заданного типа по узлам JSON: ошибочный запрос, Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: !"),
    SEARCH_DOCUMENT_TYPE_IS_NOT_JSON("Поиск идентификаторов документов заданного типа по узлам JSON: ресурс не найден, Тип документа не поддерживается."),
    SEARCH_DOCUMENT_TYPE_IS_NOT_JSON_DOCUMENT_INVALID_DOCUMENT("Поиск идентификаторов документов заданного типа по узлам JSON: ошибочный запрос, Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: 1"),
    FOR_INPUT_STRING_REQUEST("org.springframework.web.method.annotation.MethodArgumentTypeMismatchException: Failed to convert value of type 'java.lang.String' to required type 'int'; nested exception is java.lang.NumberFormatException: For input string: \"REQUEST\""),
    DOCUMENT_NULL_ADDRESSES("org.springframework.http.converter.HttpMessageNotReadableException: JSON parse error: Cannot deserialize instance of `java.util.ArrayList<java.lang.Object>` out of START_OBJECT token; nested exception is com.fasterxml.jackson.databind.exc.MismatchedInputException: Cannot deserialize instance of `java.util.ArrayList<java.lang.Object>` out of START_OBJECT token"),
    FOR_INPUT_STRING_NULL("org.springframework.web.method.annotation.MethodArgumentTypeMismatchException: Failed to convert value of type 'java.lang.String' to required type 'int'; nested exception is java.lang.NumberFormatException: For input string: \"NULL\""),
    RETRIEVING_DOCUMENTS_OF_GIVEN_TYPE("Получение документов заданного типа по массиву идентификаторов: ресурс не найден, Тип документа не поддерживается."),
    PAGE_BY_PAGE_RETRIEVING_DOCUMENTS_OF_GIVEN_TYPE("Постраничное получение документов заданного типа: ресурс не найден, Тип документа не поддерживается."),
    INCCORECT_SHORT_CODE_FOR_DOCUMENT_TYPE_RECEIVED("Получение количества документов заданного типа: ошибочный запрос, Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: !"),
    PAGE_BY_PAGE_RETRIEVAL_OF_DOCUMENTS_OF_GIVEN_TYPE("Постраничное получение документов заданного типа: ошибочный запрос, Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: !"),
    GRANT_ACCESS_RIGHTS_FOR_REQUEST_RESOURCE_NOT_FOUND("Предоставить права доступа по заявке: ресурс не найден, Ошибка исполнения заявки на предоставление прав., Ошибка получения документа Заявка на предоставление прав доступа., Документ не найден."),
    CREATING_DOCUMENT_INTERNAL_SERVER_ERRORS("Создание документа: внутренняя ошибка сервера, Ошибка создания документа Характеристики здания, строения, сооружения."),
    SUBMIT_NOTIFICATION_OF_ACCESS_RIGHTS_GRANTED("Отправить уведомление о предоставлении прав доступа в соответствии с заявкой: ресурс не найден, Ошибка рассылки уведомлений о предоставлении прав доступа., Ошибка получения документа Заявка на предоставление прав доступа., Документ не найден."),
    REQUEST_METHOD_POST("org.springframework.web.HttpRequestMethodNotSupportedException: Request method 'POST' not supported"),
    ACCESS_DENIES_UPDATE("Обновление данных документа заданного типа через JSON Patch (частичное): отказ в доступе, " +
            "Ошибка патча документа Заявка на предоставление прав доступа., " +
            "Ошибка обновления документа Заявка на предоставление прав доступа., " +
            "Ошибка переиндексации документов, " +
            "Обновление документов: отказ в доступе => Ошибка подготовки данных для создания/обновления документов в Solr => У текущего пользователя нет доступа к данному действию"),
    REQUEST_METHOD_POST_NOT_SUPPORTED("org.springframework.web.HttpRequestMethodNotSupportedException: Request method 'POST' not supported"),
    TYPE_LAND_NOTES_NULL("error on AbstractDocumentService.createDocument(type: LAND, notes: null)"),
    RETRIEVING_DOCUMENTS_OF_GIVEN_TYPES("Получение документов заданного типа по массиву идентификаторов: ошибочный запрос, Ошибка вычисления краткого кода типа документа, Некорректный краткий код типа документа: !"),
    BP_NOT_FOUND_IN_THE_REGISTRY("Ошибка получения прикладного приложения (подсистемы)., БП не найден в Реестре"),
    INCORRECT_SYSTEM_CODE_APURIS("У текущего пользователя нет доступа к данному действию, Некорректный код системы: APURIS,APURIS"),
    BUSINESS_PROCESS_DOES_NOT_BELONG_TO_THE_SYSTEM("Ошибка получения прикладного приложения (подсистемы)., Бизнес-процесс не принадлежит системе."),
    DOCUMENT_TYPE_NOT_SUPPORTES_ARRAY("Получение документов заданного типа по массиву идентификаторов: ресурс не найден, Тип документа не поддерживается."),
    DOCUMENT_NOT_FOUND_BUILDINGS("Получение документа по номеру БТИ: ресурс не найден, Ошибка получения документа БТИ по номеру., Документ не найден."),
    PAGE_BY_PAGE_DOCUMENT_TYPE_NOT_SUPPORTES_ARRAY("Постраничное получение документов заданного типа: ресурс не найден, Тип документа не поддерживается."),
    ERROR_UPDATING_DOCUMENT_REQUEST("Ошибка обновления документа Заявка на предоставление прав доступа., " +
            "Ошибка переиндексации документов, " +
            "Обновление документов: отказ в доступе => Ошибка подготовки данных для создания/обновления документов в Solr => У текущего пользователя нет доступа к данному действию"),
    ERROR_RETRIEVING_LOG_ENTRY("Получение полной информации записи лога документа/виртуальной сущности (включая состояние документа до и после внесения изменений): ресурс не найден, Ошибка получения записи лога."),
    DOCUMENT_NOT_FOUND_ADDRESSES("Получение документа: ресурс не найден, Ошибка получения документа Адрес., Документ не найден."),
    IMPORTING_RECORDS_FROM_SPECIFIC_FILE("Импорт записей из конкретного файла: внутренняя ошибка сервера"),
    IMPORTING_ALL_RECORDS("Импорт всех записей: внутренняя ошибка сервера");

    public final String content;

    ErrorMessageApi(String content) {
        this.content = content;
    }
}
