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
    DESCRIPTION_OF_USER_REGISTRATION_TASK("В рамках задачи необходимо внести данные для прохождения регистрации и получения доступов к объектам системы"),
    REGISTER_OF_RUNNING_ACTIONS("Реестр запущенных возможностей"),
    WELCOME_MESSAGE("Добро пожаловать на Единую цифровую платформу градостроительной деятельности"),
    DESCRIPTION_WELCOME_MESSAGE("ЕЦП ГД - это новый шаг в цифровизации градостроительной сферы города Москвы, инструмент для автоматизации бизнес-процессов, связанных с предоставлением государственных услуг и функций"),
    TRAINING_FILE_NAME("Обучение ЕЦП ГД.pdf"),
    TRAINING_FILE_HEADER("Обучение по работе на платформе"),
    TRAINING_PDF_FILE_ID("52b0b4e1-3d3d-4819-928b-e39decb472da"),
    ACTIONS("Возможности"),
    PUBLICATE_NEWS("Опубликовать новость"),
    FILTER_VALUE("изменить"),
    CHANGE_NEWS("Изменить новость"),
    REGISTERS("Реестры"),
    NEWS_AND_NOTIFICATIONS("Новости и уведомления"),
    SUCCESSFULLY("  Вы успешно "),
    REGISTERED(" зарегистрировались "),
    THE_NOTIFICATION_INCLUDES(" В уведомлении приложены "),
    TRAINING_MATERIALS(" обучающие материалы "),
    HEADER_OF_SUCCESSFUL_REGISTRATION_CARD(" Вы успешно прошли регистрацию на платформе  "),
    DESCRIPTION_OF_SUCCESSFUL_REGISTRATION_CARD("Ниже приложен файл, если вы захотите вернуться к обучению по работе с платформой"),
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
