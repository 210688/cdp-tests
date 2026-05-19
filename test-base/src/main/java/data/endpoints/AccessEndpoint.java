package data.endpoints;

public enum AccessEndpoint {

    USER_LIST("app/sys/access/request/availableForTSUserList/"),
    ROLES_LIST("app/sys/access/request/availableForTSRolesList/"),
    ACCESS_DOCUMENT_TYPES_ALL("app/sys/access/documentTypes/all"),
    ACCESS_DOCUMENT_TYPES_REQUEST("/app/sys/access/documentTypes/REQUEST"),
    ACCESS_DOCUMENT_TYPES("/app/sys/access/documentTypes/"),
    ACCESS_REQUST_SEND_NOTIFICATION_ACCESS("/app/sys/access/request/sendNotificationAccess/"),
    ACCESS_REQUEST_NOTIFY_REQUEST_AUTHOR("/app/sys/access/request/notifyRequestAuthor/"),
    ACCESS_REQUEST_AVAILABLE_FOR_TS_USER_LIST("app/sys/access/request/availableForTSUserList/"),
    ACCESS_LOG_DOC_ID("app/sys/access/log/"),
    ACCESS_LOG_ROW("app/sys/access/log/row/"),
    ACCESS_CRUD_FETCH("app/sys/access/crud/fetch/"),
    ACCESS_REQUEST_ASSIGN_AUTHORITY("app/sys/access/request/assignAuthority/"),
    ACCESS_CRUD_CREATE("app/sys/access/crud/create/"),
    ACCESS_CRUD_DELETE("app/sys/access/crud/delete/"),

    ACCESS_CRUD_FETCH_ID("app/sys/access/crud/fetch/"),
    ACCESS_CRUD_COUNT("app/sys/access/crud/count/"),
    ACCESS_CRUD_FIND("app/sys/access/crud/find/"),
    ACCESS_CRUD_FIND_IDS("app/sys/access/crud/findIds/"),

    ACCESS_CRUD_UPDATE_ID("app/sys/access/crud/update/"),

    ACCESS_CRUD_PATCH_ID("app/sys/access/crud/patch/"),

    ACCESS_ROLENAME("app/sys/access/request/availableForTSRolesList/");

    private final String url;

    AccessEndpoint(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }
}
