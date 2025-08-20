package data.enums;

public enum NavigatorPageCdp2 {


    DICTIONARY_OF_GOVERNMENT_SERVICE("DICT_GU"),
    DICTIONARY_OF_GOVERNMENT_FUNCTION("DICT_GF"),
    EXT_DICTIONARY_DEFINITIONS("EXTDICT_Definitions"),
    NAME_OF_DEPLOY("Тестовый деплой для автотеста"),
    DEPLOYMENT_COMPLETED_SUCCESSFULLY("Деплой успешно завершен"),
    DESCRIPTION_OF_ELEMENT("Описание БП для автотеста");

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
