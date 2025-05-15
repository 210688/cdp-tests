package data.enums;

public enum QuickLinksBlock {
    NAME("Наименование"),
    LINKS("https://smart-stage.mos.ru/"),
    NAME1("2"),
    LINKS1("mos.ru/");

    private final String value;

    QuickLinksBlock(String value) {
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



