package data.enums;

public enum HttpMethod {
    GET,
    POST,
    PUT,
    PATCH,
    DELETE;

    @Override
    public String toString() {
        return this.name();
    }
}
