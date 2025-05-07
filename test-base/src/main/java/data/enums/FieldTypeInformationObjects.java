package data.enums;

import lombok.Getter;

@Getter
public enum FieldTypeInformationObjects {
    IO_MODEL_CODE(0, "Код модели ИО"),
    IO_MODEL_NAME(1, "Наименование модели ИО"),
    IO_TYPE(2, "Тип ИО"),
    SYSTEM(3, "Система"),
    SUBSYSTEM(4, "Подсистема"),
    DOCUMENT_TYPE(5, "Типы документов"),
    GIT_PATH(6, "Путь к репозиторию в GIT"),
    FILE_PATH(7, "Путь к файлу"),
    GLOBAL_PATH(8, "Глобальный путь");

    private final int index;
    private final String description;

    FieldTypeInformationObjects(int index, String description) {
        this.index = index;
        this.description = description;
    }

}



