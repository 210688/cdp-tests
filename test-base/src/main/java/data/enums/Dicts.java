package data.enums;

public enum Dicts {
    ROLES_USER("Роли пользователей"),
    DELETE_DICTIONARY("Тестовый справочник для удаления"),
    DELETE_DICTIONARY_CODE("delete_dictionary"),
    DICTIONARY_REFERENCE_FOR_EDITING_NAME("Инструкции"),
    DICTIONARY_NAME("Тестовый справочник для редактирования"),
    DICTIONARY_REFERENCE_FOR_EDITING_CODE("autotest_dictionary_editing"),
    TO_CREATE_A_DIRECTORY_VIA_AUTOTEST("Для создания справочника через автотест"),

    TEST_DIRECTORY_WITHOUT_REQUIRED_FIELDS("auto_test_directory_without_required_fields");






    private final String value;

    Dicts(String value) {
        this.value = value;
    }

    public String getName() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}
