package data.endpoints;

import lombok.Getter;

@Getter
public enum ElkEndpoint {

    ELK_DOCUMENT_TYPES_ALL("app/sys/elk/documentTypes/all/"),
    ELK_DOCUMENT_TYPES("app/sys/elk/documentTypes/");

    private final String url;

    ElkEndpoint(String url) {
        this.url = url;
    }
}
