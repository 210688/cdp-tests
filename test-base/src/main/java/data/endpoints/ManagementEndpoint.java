package data.endpoints;

import lombok.Getter;

@Getter
public enum ManagementEndpoint {

    MANAGEMENT_CRUD_PATCH_ID("app/sys/management/crud/patch/"),
    MANAGEMENT_CRUD_UPDATE("app/sys/management/crud/update"),
    MANAGEMENT_LOG("app/sys/management/log/"),
    MANAGEMENT_LOG_ROW("app/sys/management/log/row/"),
    MANAGEMENT_API_ACCESS_CREATE_FOLDER("app/sys/management/api/access/createFolder"),
    MANAGEMENT_API_ACCESS_SEND_NOT("app/sys/management/api/access/sendNotAccessMail/"),
    MANAGEMENT_CRUD_CREATE("app/sys/management/crud/create/"),
    MANAGEMENT_CRUD_DELETE("app/sys/management/crud/delete/"),
    MANAGEMENT_API_DOCUMENT_ACCESS_CREATE("app/sys/management/api/document/access/create"),
    MANAGEMENT_API_ACCESS_SET("app/sys/management/api/access/set/");

    private final String url;

    ManagementEndpoint(String url) {
        this.url = url;
    }
}
