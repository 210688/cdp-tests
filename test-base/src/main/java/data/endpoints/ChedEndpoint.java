package data.endpoints;

import lombok.Getter;

@Getter
public enum ChedEndpoint {
    CHED_ASYNC_ID_UPLOAD("app/sys/ched/async/"),
    CHED_ASYNC_ID_DOWNLOAD("app/sys/ched/async/"),

    CHED_ENDPOINT("app/sys/ched"),
    CHED_ASYNC_STATUS_ID_DOWNLOAD("app/sys/ched/async/status/"),
    CHED_ASYNC_STATUS_ID_UPLOAD("app/sys/ched/async/status/"),
    CHED_LOG_ROW_LOGID("app/sys/ched/log/row/"),
    CHED_CRUD_PATCH("app/sys/ched/crud/patch/"),
    CHED_CRUD_CREATE("app/sys/ched/crud/create"),
    CHED_CRUD_DELETE("app/sys/ched/crud/delete/"),
    CHED_CRUD_UPDATE("app/sys/ched/crud/update/");

    private final String url;

    ChedEndpoint(String url) {
        this.url = url;
    }
}
