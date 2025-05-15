package data.enums;

import lombok.Getter;

/**
 * Перечисление, представляющее формы конструктора форм.
 */
@Getter
public enum FormCdpMain {

    FORM_MAIN_PAGE("FORM_MAIN_PAGE"),
    FORM_OPPORTUNITIES("FORM_OPPORTUNITIES"),
    FORM_REGISTERS("FORM_REGISTERS"),
    FORM_NEWS_REGISTER("FORM_NEWS_REGISTER");

    /**
     * -- GETTER --
     *  Возвращает значение элемента перечисления.
     *
     */
    private final String value;

    FormCdpMain(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Форма должна иметь название");
        }
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}
