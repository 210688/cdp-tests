package data.enums;

/**
 * Перечисление, представляющее заголовки в реестрах и карточках РинРиф.
 */
public enum HeaderTableRinRif {

    GENERAL_INFORMATION_HEADER("Общая информация"),
    AKT("Акт"),
    NUMBER_AKT("Номер акта"),
    NUMBER("Номер"),
    DATE("Дата"),
    DATE_AKT("Дата акта"),
    INSPECTION_LOCATION("Место проведения проверки"),
    PROJECT_OKS("Проект строительства и ОКС"),
    TYPE_CHANGES("Вид изменений"),
    DOCUMENTS("Документы"),
    RESULT("Результат"),
    RESULT_CHECK("Результат проверки"),
    EXTERNAL_SYSTEMS("Внешние системы"),
    PROCESS_HEADER("Процессы"),
    PROCESS("Процесс"),
    GENERAL_DATA("Общие сведения"),
    OBJECT_ZU("Сведения о ЗУ и объектах"),
    TEP("ТЭП"),
    INFORMATION_ZU_AND_OBJECTS("Сведения о ЗУ и объекте"),
    FINANCING_SOURCE("Источник финансирования"),
    DELO("Дело"),
    INN("ИНН"),
    OGRN_SNILS_PASSPORT("ОГРН /СНИЛС / Паспорт"),
    UR_FACT_ADDRESS("Юр. адрес / Факт. адрес"),
    CADASTRAL_NUMBER_ZU("Кадастровый номер ЗУ"),
    CADASTRAL_NUMBER_BUILDINGS("Кадастровый номер здания"),
    NAME_ORGANIZATION_MANAGER("Полное наименование организации / Руководитель"),
    EXPERT_UN("Ответственный специалист УН"),
    EXPERT("Ответственный"),
    SPECIALIST_UN("Специалист УН"),
    SPECIALIST_UN_FIO("Специалист УН. ФИО"),
    DATA_PROVERKI_CEIIS("Дата проверки ЦЭИИС"),
    SROK_TZ("Срок исполнения ТЗ"),
    UN("УН"),
    SIGNED("Подписал"),
    OPLACHENO_RUB("Оплачено (руб.)"),
    SOSTAV_RABOT("Состав работ"),
    SOSTAV_RABOT_GBU("Состав работ утвержден ГБУ"),
    DOLG_OPLATA("Долг по оплате (руб.)"),
    DATA_PROTOCOL("Дата протокола"),
    MESTO_NARUSHENIYA("Место совершения нарушения"),
    KOAP_RF("Статья КОАП РФ"),
    NUMBER_NARUSHENIYA("Номер нарушения"),
    DATA_NARUSHENIYA("Дата нарушения"),
    DESCRIPTION_WORK("Наименование работ"),
    POSTANOVLENI("Постановление"),
    NARUSHUTEL("Нарушитель"),
    SHTRAF("Штраф"),
    PLANNED_DATE("Плановая дата"),
    SROK_OPLATI("Срок оплаты"),
    PLANNED_DATE_EXECUTIONS("Плановая дата исполнения"),
    NUMBER_TASK("Номер задания"),
    DATA_TASK("Дата задания"),
    JSON(""),
    HISTORY_PROCESS(""),
    EXPERTIZA_APPROVED("Экспертиза утверждена"),
    NOTICES("Извещение"),
    OBJECT("Объект"),
    APPLICANT("Заявитель"),
    PGU_DATA("Данные ПГУ"),
    RESPONSE_DOCUMENT("Ответный документ"),
    STATUS("Статус"),
    ERKNM("ЕРКНМ"),
    CASE_NUMBER("Номер дела"),
    STATEMENT("Заявление"),
    REG_DATA("Рег. дата"),
    STATE("Состояние"),
    CONSTRUCTION_NADZOR("Строительный надзор"),
    BUILDER_HEADER("Застройщик"),
    POSTAL_ADDRESS("Почтовый адрес"),
    DATA_START_BUILDING("Дата начала строительства"),
    DATA_FINISH_BUILDING("Дата окончания строительства"),
    DATA_STATEMENT("Дата заявления"),
    NUMBER_STATEMENT("Номер заявления"),
    NUMBER_NOTICES("Номер уведомления"),
    DATA_NOTICES("Дата уведомления"),
    DATA_DECISION("Дата решения"),
    START_INSPECTION("Начало приостановки"),
    FINISH_INSPECTION("Окончание приостановки"),
    DECISION_ACCEPTED("Решение принял"),
    DIVISION("Подразделение"),
    NADZOR_CASE("Надзорное дело"),
    ISPOLNITEL("Исполнитель"),
    NUMBER_DECISION("Номер решения"),
    LIST_REQUIREMENTS_VIOLATED("Перечень требований, которые могут быть нарушены"),
    DATE_RECEIPTS_EXECUTION("Дата поступления уведомления об исполнении"),
    DATE_RECEIPTS_OBJECTIONS("Дата поступления возражений"),
    DATE_ANSWER_OBJECTIONS("Дата ответа на возражения"),
    RESULT_CONSIDERATION_OBJECTION("Результат рассмотрения возражения"),
    REG_CASE_DATA("Рег. данные обращения"),
    PREPARED_DECISION("Подготовил решение"),
    DECISION_ON_PM("Решение о проведении ПМ"),
    PERSON_UNDER("Контролируемое лицо"),
    SENT_WARNING("Направил предостережение"),
    CAUTIONS("Предостережение"),
    TYPE_INSPECTION("Вид проверки"),
    PERIOD_PROVEDENIYA("Период проведения"),
    OSNOVANIYA_INSPECTION("Основание для проверки"),
    AUDITED_ORGANIZATION("Проверяемая организация");


    private final String value;

    HeaderTableRinRif(String value) {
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
