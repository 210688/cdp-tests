package helpers.constructorForm;

import lombok.Getter;

import static io.qameta.allure.Allure.step;

@Getter
public enum ObjectType {

    DICTIONARY(
            "Dictionary",
            "dictionary_autotest",
            "Справочник в рамках автотеста",
            null,
            "словарь"
    ),

    EXTERNAL_DICTIONARY(
            "ExternalDictionary",
            "external_dictionary_autotest",
            "Внешний справочник в рамках автотеста"
    ),

    FORM_REPORT(
            "Pivot",
            "report_autotest",
            "Отчет в рамках автотеста"
    ),

    FORM(
            "ClientCard",
            "form_autotest",
            "Форма в рамках автотеста"
    ),

    FOLDER(
            "Folder",
            "autoFolder",
            "Папка для работы с авто-тестами",
            "autotest"
    ),

    INDICATOR(
            "Indicator",
            "from_auto_indicator",
            "Показатель для автотестов"
    );

    public final String objectType;
    public final String code;
    public final String name;
    public final String author;
    public final String displayName;

    ObjectType(String objectType, String code, String name) {
        this(objectType, code, name, null, objectType.toLowerCase());
    }

    ObjectType(String objectType, String code, String name, String author) {
        this(objectType, code, name, author, objectType.toLowerCase());
    }

    ObjectType(
            String objectType,
            String code,
            String name,
            String author,
            String displayName
    ) {
        this.objectType = objectType;
        this.code = code;
        this.name = name;
        this.author = author;
        this.displayName = displayName;
    }
}