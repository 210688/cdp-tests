package data.enums;

public enum NamesOfFieldsInBpm {
    //  ORGANIZATION_INITIATING_THE_APPLICATION("Организация-инициатор заявки");
    BSA_LUZHNIKI("БСА Лужники"),
    VDNH_NORTH_BUS_STATION("004 Байкальская"),
    PANORAMA("Панорама"),
    SHOOTING_REQUIREMENTS("Тест"),
    SHORT("Низкий"),
    FOR_PUBLIC_ACCESS("Для общего доступа"),
    APPROACH_AN_APPLICATION_FOR_AERIAL_PHOTOGRAPHY("Согласовать заявку на аэрофотосъемку");
    private final String value;

    NamesOfFieldsInBpm(String value) {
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

