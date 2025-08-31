package data.enums;

public enum MainPageCdp2 {

    SPS_UP("https://my.online-sps.ru/"),
    MAYORS_PORTAL("https://www.mos.ru/"),
    IAS_UGD("https://ugd.mos.ru/"),
    DIGITAL_TWIN("https://dtw.mos.ru/"),
    MOS_EDO("https://mosedo.mos.ru/"),
    GRADCOMPLEX("https://stroi.mos.ru/gradostroitelnaya-politika"),
    NEWS("Новости"),
    MORE_NEWS("Больше новостей"),
    TASKS("Задачи"),
    REGISTER_OF_RUNNING_ACTIONS("Реестр запущенных возможностей"),
    ACTIONS("Возможности"),
    PUBLICATE_NEWS("Опубликовать новость"),
    FILTER_VALUE("изменить"),
    CHANGE_NEWS("Изменить новость"),
    REGISTERS("Реестры"),
    ALL_NEWS("Все новости");

    private final String value;

    MainPageCdp2(String value) {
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
