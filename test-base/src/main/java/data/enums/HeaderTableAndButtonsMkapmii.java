package data.enums;

public enum HeaderTableAndButtonsMkapmii {
    APPLICATION_DETAILS("Сведения о заявлении"),
    DOCUMENTATION("Документы"),
    CONCLUSION("Заключение"),
    PSU_STATUSES("Cтатусы ПГУ"),
    GIS_OGD("ГИС ОГД"),
    COMMENTS("Комментарии"),
    HISTORY_OF_BP("История БП"),
    APPLICATION_NUMBER("Номер заявления"),
    DATE_OF_APPLICATION("Дата подачи"),
    PLANNED_DATE_OF_SERVICE("Планируемая дата оказания"),
    ACTUAL_DATE_OF_SERVICE("Фактическая дата оказания"),
    STATUS("Статус"),
    SOLUTION("Решение"),
    RESPONSIBLE("Ответственный"),
    APPLICANT("Заявитель"),
    ADDRESS("Адрес"),
    PGY_NUMBER("Номер ПГУ"),
    VIEW("Вид"),
    BUTTON_BACK("Назад"),
    BUTTON_TO_THE_REGISTER("В реестр"),
    BUTTON_PICK_UP("Выдать на руки");

    private final String value;

    HeaderTableAndButtonsMkapmii(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}


