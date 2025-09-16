package data.enums;

public enum ModellerPageCdp2 {


    DEFAULT_NAME_OF_DIAGRAM("Тестовый БП"),
    NAME_OF_DIAGRAM("Тестовый БП для автотеста"),
    MODAL_WINDOW_FOR_ENTERING_NAME_OF_DEPLOY("Имя деплоя"),
    NAME_OF_DEPLOY("Тестовый деплой для автотеста"),
    DELETE_DEPLOY("Удаление"),
    NAME_OF_FOLDER("Папка для автотестов"),
    DELETING_MODAL_WINDOW("Удаление объекта"),
    NAME_OF_DICT("Справочник для автотеста"),
    NAME_OF_ATTRIBUTE("Тест"),
    CODE_OF_ATTRIBUTE("TEST"),
    DICTIONARY_CONSTRUCTOR("Конструктор справочника"),
    DEPLOYMENT_COMPLETED_SUCCESSFULLY("Деплой успешно завершен"),
    DIAGRAM_MANAGER("Менеджер диаграмм"),
    DESCRIPTION_OF_ELEMENT("Описание БП для автотеста");

    private final String value;

    ModellerPageCdp2(String value) {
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
