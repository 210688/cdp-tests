package data.endpoints;

import lombok.Getter;

@Getter
public enum ErknmEndpoint {

    ERKNM_DOCUMENT_TYPES_ALL("app/sys/erknm/documentTypes/all/"),
    ERKNM_CRUD_FETCH_ID("app/sys/erknm/crud/fetch/"),
    ERKNM_RINRIF_NADZOR_CRUD_CREATE("app/rinrif/nadzor/crud/create"),
    ERKNM_RINRIF_NADZOR_CRUD_DELETE("app/rinrif/nadzor/crud/delete/"),
    ERKNM_CRUD_COUNT("app/sys/erknm/crud/count/"),
    ERKNM_ENDPOINT("app/rinrif/nadzor/toErknm/");

    private final String url;

    ErknmEndpoint(String url) {
        this.url = url;
    }
}
