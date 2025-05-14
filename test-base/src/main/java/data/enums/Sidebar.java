package data.enums;

/**
 * Перечисление, представляющее боковое меню.
 */
public enum Sidebar {

    MAIN_PAGE("Главная"),
    SERVICES_AND_FUNCTION("Госуслуги и функции"),
    OPPORTUNITIES("Возможности"),
    TASK("Задачи");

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
