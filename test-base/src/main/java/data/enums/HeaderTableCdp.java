package data.enums;

import lombok.Getter;

@Getter
public enum HeaderTableCdp {
    SUBSCRIPTION_DETAILS("Сведения о подписке"),
    POSSIBILITIES("Возможности"),
    NAME("Единая система доступа"),
    ENTRANCE("Вход"),
    LOGIN_VIS_SUDIR("Вход через СУДИР"),
    FORGOT_YOUR_PASSWORD("Забыли пароль?"),
    LOGIN("Войти"),
    LOGIN_VIA_OPERATING_SYSTEM_SESSION("Вход по сеансу операционной системы"),
    INCOGNITA("инкогнито");

    private final String value;

    HeaderTableCdp(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}
