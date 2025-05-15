package data.enums;

public enum TasksList {

    VVOD_DATA_AFS("Согласовать заявку на аэрофотосъемку");

    private final String value;

    TasksList(String value) {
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

