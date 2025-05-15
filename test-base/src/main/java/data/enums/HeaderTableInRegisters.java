package data.enums;

import lombok.Getter;

/**
 * Перечисление, представляющее заголовки в карточках реестров.
 */
@Getter
public enum HeaderTableInRegisters {

    NUMBER_BTI("Номер БТИ"),
    OKRUG("Округ"),
    RAION("Район"),
    STREET("Улица"),
    DOM("Дом, владение, участок"),
    KORPUS("Корпус, строение, сооружение");

    /**
     * -- GETTER --
     *  Возвращает значение элемента перечисления.
     *
     */
    private final String value;

    HeaderTableInRegisters(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Заголовок должна иметь название");
        }
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}
