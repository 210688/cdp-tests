package data.enums;

public enum RegistriesCdp2 {
    REGISTER_OF_CALENDAR_AND_NETWORK_SCHEDULES("Реестр календарно-сетевых графиков"),
    COLUMN_VISIBILITY("Видимость столбцов"),
    NUMBER("№"),

    NAME("Наименование"),
    KSG_SERIAL_NUMBER("Порядковый номер КСГ"),
    HEADQUARTERS("Штабы"),
    REGISTER_OF_PUBLIC_SERVICES("Реестр государственных услуг"),
    STATEMENTS("Заявления"),

    ADMIN("Захарова Полина Андреевна"),
    COMMITTEE_FOR_ARCHITECTURE_AND_URBAN_DEVELOPMENT_OF_THE_CITY_OF_MOSCOW("Комитет по архитектуре и градостроительству города Москвы"),
    APPLICATIONS_FOR_THE_ISSUANCE_OF_URBAN_DEVELOPMENT_PLANS_FOR_LAND_PLOTS("Заявления на выдачу Градостроительных планов земельных участков");

    private final String value;

    RegistriesCdp2(String value) {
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
