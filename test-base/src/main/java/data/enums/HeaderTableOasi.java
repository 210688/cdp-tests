package data.enums;

/**
 * Перечисление, представляющее заголовки в реестрах и карточках Oasi.
 */

public enum HeaderTableOasi {

    PPT_NUMBER("Номер ППТ "),
    NAME_OF_PPT("Наименование ППТ "),
    PPT_TYPE_CODE("Код вида ППТ"),
    PPT_REGISTRATION_DATE("Дата регистрации ППТ "),
    PPT_REGISTRATION_NUMBER("Регистрационный номер ППТ"),
    PPT_STATUS_CODE("Код статуса ППТ"),
    DATS_VERSION("Версия данных"),
    XSD_SCHEMA_VERSION("Версия XSD схемы"),
    LIST_OF_SUBZONES("Список подзон"),
    INFORMATION_AT_THE_CLICK_POINT("Информация то точке клика"),
    SEARCHING_FOR_LAND("Поиск земельного участка по номеру Росреетр/ГПЗУ"),
    HUGE_DISPLAY("Объёмное отображение объктов"),
    USER_GUIDE("Руководство пользователя"),
    DOCUMENT_NUMBER("Номер документа"),
    ARCHIVE_DOCUMENT_NUMBER("Архивный номер документа"),
    DOCUMENT_DATE("Дата документа "),
    DOCUMENT_TYPE("Вид документа"),
    CUSTOMER_DEVELOPER("Заказчик/Застройщик"),
    ADDRESS_OF_THE_OBJECT("Адрес объекта"),
    EXECUTOR("Исполнитель"),
    CARD("Карточка"),
    ADDITIONAL_ATTRIBUTES("Дополнительные атрибуты"),
    HISTORY_OF_CHANGES_TO_THE_DOCUMENT("История изменений документа"),
    JSON("json");

    private final String value;

    HeaderTableOasi(String value) {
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
