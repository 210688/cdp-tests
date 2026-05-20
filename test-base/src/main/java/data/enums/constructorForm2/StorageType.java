package data.enums.constructorForm2;

public enum StorageType {
    S3("S3"),
    LOCAL("local"),
    DB("Db");

    private final String value;

    StorageType(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }
}