package data.enums;

public enum HeaderTableAndButtonsMkasdprv {
    APPLICATION_INFORMATION("Сведения о заявлении"),
    DOCUMENTATION("Документы"),
    CONCLUSION("Заключение"),
    BACK("Назад"),
    TO_THE_REGISTER("В реестр"),
    PICK_UP("Выдать на руки");
    private final String value;

    HeaderTableAndButtonsMkasdprv(String value) {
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

