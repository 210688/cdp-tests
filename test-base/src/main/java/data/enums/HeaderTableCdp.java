package data.enums;

public enum HeaderTableCdp {
    SUBSCRIPTION_DETAILS("Сведения о подписке"),
    POSSIBILITIES("Возможности"),
    NAME("Единая система доступа"),
    ENTRANCE("Вход"),
    LOGIN_VIS_SUDIR("Вход через СУДИР");

    private final String value;

    HeaderTableCdp(String value) {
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
