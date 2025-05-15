package data.enums;

public enum OpportunityList {

    CREATE_TEX_SUPPORT("Инициировать обращение в техническую поддержку"),
    FEEDBACK_FORM("Инициировать обращение в техническую поддержку"),
    OATI_TASK("Подать уведомление ОАТИ о проведении работ"),
    CREATE_A_REQUEST_FOR_AERIAL_PHOTOGRAPHY("Создать заявку на аэрофотосъемку"),
    SEND_AN_INVITATION_TO_REGISTER_IN_THE_SYSTEM("Отправить приглашение к регистрации в системе"),
    ADD_A_NEW_EVENT_SUBSCRIPTION_REGISTRY_ENTRY("Добавить новую запись реестра подписок на события");

    private final String value;

    OpportunityList(String value) {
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
