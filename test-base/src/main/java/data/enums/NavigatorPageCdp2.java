package data.enums;

public enum NavigatorPageCdp2 {


    DICTIONARY_OF_GOVERNMENT_SERVICE("DICT_GU"),
    DICTIONARY_OF_GOVERNMENT_FUNCTION("DICT_GF"),
    EXT_DICTIONARY_DEFINITIONS("EXTDICT_Definitions"),
    FORM_ADDING_OPP("FORM_ADDIDNG_OPP"),
    FORM_ADDING_OPP_NAME("Добавление/изменение процесса"),
    DICT_GU("Реестр ГУ"),
    DICT_GF("Реестр ГФ"),
    EXTDICT_DEFINITIONS("Definitions"),;

    private final String value;

    NavigatorPageCdp2(String value) {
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
