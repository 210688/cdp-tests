package data.endpoints;

import lombok.Getter;

@Getter
public enum ExelEndpoint {

    EXEL_IMPORT_DOCUMENT_TYPES("app/sys/excel-import/documentTypes/"),
    EXEL_CONFIG_CONTROLLER("app/sys/excel-import/config/"),
    EXEL_CONFIG_UPDATE("app/sys/excel-import/config/update"),
    EXEL_CRUD_UPDATE("app/sys/eventmanager/crud/update/"),
    EXEL_IMPORT_CRUD_COUNT("app/sys/excel-import/crud/count/"),
    EXEL_IMPORT_CRUD_FETCH("app/sys/excel-import/crud/fetch/");

    private final String path;

    ExelEndpoint(String path) {
        this.path = path;
    }
}
