package data.endpoints;

import lombok.Getter;

@Getter
public enum EtpEndpoint {

    ETP_CRUD_FIND("app/sys/etp/crud/find/"),
    ETP_CRUD_PATCH_ID_CONTROLLER("app/sys/etp/crud/patch/"),
    ETP_CRUD_UPDATE_ID("app/sys/etp/crud/update/"),
    ETP_CRUD_PATCH_ID("app/sys/etp/crud/patch/"),
    ETP_DOCUMENT_TYPES_PGU_STATUS_V60("/app/sys/etp/documentTypes/PGU-STATUS-V60"),
    ETP_LOG_DOC_ID("app/sys/etp/log/"),
    ETP_CRUD_FETCH("app/sys/etp/crud/fetch/"),
<<<<<<< HEAD
    ETP_LOG_ROW("app/sys/etp/log/row/"),
=======
    ETP_CRUD_COUNT("app/sys/etp/crud/count/"),
>>>>>>> 72f3893fd89b6df7be6f6004761430d0f2bf6c0a
    ETP_ENDPOINT( "app/sys/etp");

    private final String url;

    EtpEndpoint(String url) {
        this.url = url;
    }
}

