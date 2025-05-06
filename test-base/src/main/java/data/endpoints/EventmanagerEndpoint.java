package data.endpoints;

import lombok.Getter;

@Getter
public enum EventmanagerEndpoint {
    DOCUMENT_SPECIFIED_BY_IDENTIFIER("app/sys/eventmanager/crud/fetch/"),
    EVENTMANAGER_CRUD_CREATE("app/sys/eventmanager/crud/create/"),
    EVENTMANAGER_CRUD_DELETE("app/sys/eventmanager/crud/delete/SUBSCRIPTION/"),
    EVENTMANAGER_ARCHIVESUBSCRIPTIONS("app/sys/eventmanager/archiveSubscriptions/"),
    EVENTMANAGER_CRUD_COUNT("app/sys/eventmanager/crud/count/"),
    EVENTMANAGER_DOCUMENT_TYPES_ALL("app/sys/eventmanager/documentTypes/all/"),
    EVENTMANAGER_DOCUMENT_TYPES_ANY_DOCUMENT_TYPE_CODE("app/sys/eventmanager/documentTypes/"),
    EVENTMANAGER_SCHEMA_DOCTYPE("app/sys/eventmanager/schema/byDocType/"),
    EVENTMANAGER_CREATE_SUBSCRIPTION("app/sys/eventmanager/createSubscription/"),
    EVENTMANAGER_ARCHIVE_SUBSCRIPTION("app/sys/eventmanager/archiveSubscriptions/"),
    EVENTMANAGER_CRUD_DELETE_SUBSCRIPTION("app/sys/eventmanager/crud/delete/");

    private final String path;

    EventmanagerEndpoint(String path) {
        this.path = path;
    }
}
