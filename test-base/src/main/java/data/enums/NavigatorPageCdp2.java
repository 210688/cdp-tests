package data.enums;

public enum NavigatorPageCdp2 {
    DICTIONARY_OF_GOVERNMENT_SERVICE("DICT_GU"),
    DICTIONARY_OF_GOVERNMENT_FUNCTION("DICT_GF"),
    EXT_DICTIONARY_DEFINITIONS("EXTDICT_Definitions"),
    DICTIONARY_OF_BUSINESS_PROCESS_TASKS("DICT_BP_TASKS"),
    DICTIONARY_OF_BUSINESS_PROCESS("DICT_BP"),
    DICTIONARY_OF_OPPORTUNITY_AUTORUN_TRIGGER("DICT_OPPORTUNITY_autorun_trigger"),
    DICTIONARY_PROCESS_INSTANCES("DICT_ProcessInstances"),
    DICTIONARY_USERS_HELLOMESSAGE("Dict_users_helloMessage"),
    DICTIONARY_NEW_USERS("dict_new_users"),
    FORM_ADDING_OPP("FORM_ADDIDNG_OPP"),
    FORM_ADDING_OPP_NAME("Добавление/изменение процесса"),
    DICT_GU("Реестр ГУ"),
    NEW_CREATED_GU("Госуслуга для автотестов"),
    NEW_CREATED_GF("Госфункция для автотестов"),
    EXISTED_GU("Автогосуслуга"),
    EXISTED_GF("Автогосфункция"),
    TEST_GROUP_OF_PROCESS("Тестовые"),
    DICT_GF("Реестр ГФ"),
    EXTDICT_DEFINITIONS("Definitions"),
    DICT_OPPORTUNITY_AUTORUN_TRIGGER("Справочник-триггер"),
    DICT_ProcessInstances("Статусы экземпляров возможностей"),
    DICT_BP_TASKS("Статусы задач"),
    DICT_BP("01. Реестр возможностей"),
    DICT_USERS_HELLOMESSAGE("Факт показа модального окна после авторизации"),
    DICT_NEW_USERS("Справочник пользователей"),
    NAME_OF_FOLDER("Папка для автотестов"),
    DICTIONARY_CONSTRUCTOR("Конструктор справочника"),
    REPORT_CONSTRUCTOR("Строки"),
    NAME_OF_DICT("Справочник для авто теста"),

    NEW_USER_NAME("Сорокпять"),
    HEADER_OF_SELECTED_USER_MODAL_WINDOW("Редактирование пользователя"),

    NEW_USER_ROLE("NEW_USER"),

    ADMINISTRATOR_USER_ROLE("Administrator"),

    OPERATING_ORGANIZATION_USER_ROLE("Эксплуатирующая организация (ЭО)"),
    BUSINESS_PROCESS_MANAGER_USER_ROLE("Ответственный за БП"),
    OIV_EMPLOYEE_USER_ROLE("Сотрудник ОИВ"),
    DRAGGED_ATTRIBUTE_IDENTIFIER("Справочник для авто теста.Идентификатор"),
    ATTRIBUTE_IDENTIFIER("Идентификатор"),
    DRAGGED_ATTRIBUTE_NAME("Справочник для авто теста.Наименование"),
    ATTRIBUTE_NAME("Наименование"),
    DRAGGED_ATTRIBUTE_ORDER("Справочник для авто теста.Порядок"),
    ATTRIBUTE_ORDER("Порядок"),
    DRAGGED_ATTRIBUTE_PARENT("Справочник для авто теста.Родитель"),
    ATTRIBUTE_PARENT("Родитель"),
    DRAGGED_ATTRIBUTE_TEST("Справочник для авто теста.Тест"),
    ATTRIBUTE_TEST("Тест"),
    DEFAULT_NEW_ELEMENT_NAME("Новый элемент"),
    SECOND_ELEMENT_ID("2"),
    THIRD_ELEMENT_ID("3"),
    NAME_OF_PARAMETER("Идентификатор"),
    TYPE_OF_PARAMETER("Строка"),
    ADDING_MODIFYING_REGISTRY("Добавление/изменение реестра"),
    REGISTRY_FOR_AUTOMATED_TESTS("Реестр для автотестов"),
    REGISTRIES("Реестры"),
    REMOVING_ELEMENTS("Удаление элементов"),
    DATA_SAVED("Данные сохранены"),
    NAME_OF_REPORT("Отчет для авто теста");

    private final String value;

    NavigatorPageCdp2(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}
