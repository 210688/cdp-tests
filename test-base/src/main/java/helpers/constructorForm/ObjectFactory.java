package helpers.constructorForm;

import data.enums.ConstructorFormEnvironmentIds;
import helpers.EnvironmentHelper;
import models.constructorForm.ObjectDto;

import static io.qameta.allure.Allure.step;

public class ObjectFactory {

    public enum ObjectType {
        DICTIONARY("Dictionary", "dictionary_autotest", "Справочник в рамках автотеста"),
        EXTERNAL_DICTIONARY("ExternalDictionary", "external_dictionary_autotest", "Внешний справочник в рамках автотеста"),
        FORM_REPORT("Pivot", "report_autotest", "Отчет в рамках автотеста"),
        FORM("ClientCard", "form_autotest", "Форма в рамках автотеста"),
        FOLDER("Folder", "autoFolder", "Папка для работы с авто-тестами", "autotest"),
        INDICATOR("Indicator", "from_auto_indicator", "Показатель для автотестов");

        final String objectType;
        final String code;
        final String name;
        final String author;

        ObjectType(String objectType, String code, String name) {
            this.objectType = objectType;
            this.code = code;
            this.name = name;
            this.author = null;
        }

        //Конструктор для FOLDER с автором
        ObjectType(String objectType, String code, String name, String author) {
            this.objectType = objectType;
            this.code = code;
            this.name = name;
            this.author = author;
        }
    }

    private static final int DEFAULT_FOLDER_ID_FROM_AUTOTEST = ConstructorFormEnvironmentIds.getId("DEFAULT_FOLDER_AUTOTEST");

    /**
     * Сборка DTO по типу.
     */
    public static ObjectDto buildFormData(ObjectType type) {
        return step("Формирование данных для " + type.name().toLowerCase(), () -> new ObjectDto()
                .setObjectType(type.objectType)
                .setCode(type.code)
                .setName(type.name)
                .setParentId(DEFAULT_FOLDER_ID_FROM_AUTOTEST));
    }
}

