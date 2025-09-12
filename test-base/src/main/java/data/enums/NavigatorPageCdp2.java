package data.enums;

public enum NavigatorPageCdp2 {


    DICTIONARY_OF_GOVERNMENT_SERVICE("DICT_GU"),
    DICTIONARY_OF_GOVERNMENT_FUNCTION("DICT_GF"),
    EXT_DICTIONARY_DEFINITIONS("EXTDICT_Definitions"),
    DICTIONARY_OF_BUSINESS_PROCESS_TASKS("DICT_BP_TASKS"),
    DICTIONARY_OF_OPPORTUNITY_AUTORUN_TRIGGER("DICT_OPPORTUNITY_autorun_trigger"),
    DICTIONARY_PROCESS_INSTANCES("DICT_ProcessInstances"),
    FORM_ADDING_OPP("FORM_ADDIDNG_OPP"),
    FORM_ADDING_OPP_NAME("Добавление/изменение процесса"),
    DICT_GU("Реестр ГУ"),
    DICT_GF("Реестр ГФ"),
    EXTDICT_DEFINITIONS("Definitions"),
    DICT_OPPORTUNITY_AUTORUN_TRIGGER("Справочник-триггер"),
    DICT_ProcessInstances("Статусы экземпляров возможностей"),
    NAME_OF_DICT("Справочник для автотеста"),
    NAME_OF_REPORT("Отчет для автотеста"),
    DICT_BP_TASKS("Статусы задач");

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
