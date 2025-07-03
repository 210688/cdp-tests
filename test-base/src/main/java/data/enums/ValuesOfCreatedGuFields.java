package data.enums;

public enum ValuesOfCreatedGuFields {
    NAME_GU ("Госуслуга для автотестов"),
    BASIS_OF_GU_FIELD ("Правовое основание для тестовой госуслуги"),
    RESULT_PROVISION ("Тестовый результат"),
    CIRCLE_OF_APPLICANTS ("Тестовый круг"),
    REQUEST_PROVISION_APPLICANT ("Тестовое требование"),
    LIST_OF_GROUNDS ("Тестовый перечень для отказа"),
    LIST_OF_GROUNDS_FOR_SUSPENSION ("Тестовый перечень для приостановления или отказа"),
    AMOUNT_OF_FEECHARGED ("Тестовый размер платы 500"),
    OTHER_REQUIREMENTS ("Иные тестовые требования"),
    SERVICE_PROVISION_PERIOD ("2"),
    REQUIRED_LIST_OF_DOCUMENTS ("Тестовый перечень");


    private final String value;

    ValuesOfCreatedGuFields(String value) {
        this.value = value;
    }

    public String getName() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}
