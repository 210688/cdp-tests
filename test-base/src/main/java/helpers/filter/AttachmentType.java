package helpers.filter;

public enum AttachmentType {
    TEXT_PLAIN("text/plain"),
    TEXT_JSON("text/json"),
    TEXT_XML("text/xml"),
    TEXT_CSV("text/csv");

    private final String value;

    AttachmentType(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }
}
