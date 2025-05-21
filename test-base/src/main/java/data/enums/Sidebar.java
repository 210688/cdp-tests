package data.enums;

/**
 * Перечисление, представляющее боковое меню.
 */
public enum Sidebar {

    SERVICES_AND_FUNCTION("Госуслуги и функции"),
    TASK("Задачи"),
    OPPORTUNITIES("Возможности"),

    INFORMATION("Информация"),
    MAP("Карта"),
    MAPS3D("Цифровой двойник"),

    REGISTERS("Реестры"),
    SETTINGS("Настройки"),
    REFERENCE_BOOKS("Справочники"),
    USER("Пользователи"),
    REFERENCE_DICTIONARY("Системные справочники"),
    SEARCH_MANAGEMENT(" Управление поиском"),
    SD("СД"),
    EOO("ЭОО"),
    FCD("Фасады"),
    PMT("ПМТ"),
    SB("Самострой"),
    ITMKA("Управление ИТ МКА"),
    SZZ("СЗЗ"),
    PKL("ПКЛ"),
    HEARINGS("Публичные слушания"),
    ELMA("Соответствие СП (МГГТ)"),
    SPRIT("СПРИТ"),
    VIOLATION("Нарушения ОГД"),
    VRI("ВРИ"),
    MY_RAYON("Мой район"),
    REGISTERS_OBJECTS("Реестр объектов"),
    SHOWCASE_DESIGNER("Конструктор витрин"),
    APGR("АПГР"),
    PAT("ПАТ"),
    BUSINESS_PROCESS_CONFIGURATION("Конфигурации бизнес-процессов"),
    REGISTRY_OF_INFORMATION_OBJECTS("Реестр информационных объектов");

    private final String value;

    Sidebar(String value) {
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
