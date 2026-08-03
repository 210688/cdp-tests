package data.endpoints;

import lombok.Getter;

@Getter
public enum AddressesEndpoint {

    ADDRESSES_CRUD_FIND("app/sys/addresses/crud/find/"),
    ADDRESSES_CRUD_FIND_IDS("app/sys/addresses/crud/findIds/"),
    ADDRESSES_FIND_BY_UNOM("app/sys/addresses/address/findByUnom/"),
    ADDRESSES_CRUD_UPDATE("app/sys/addresses/crud/update/"),
    ADDRESSES_UPDATE_ID("app/sys/addresses/address/"),

    ADDRESSES_BUILDING_ID("app/sys/addresses/building/"),
    ADDRESSES_CRUD_PATCH_ID("app/sys/addresses/crud/patch/"),

    ADDRESS_ID("app/sys/addresses/address/"),
    ADDRESS_DOCUMENT_TYPES_ALL("app/sys/addresses/documentTypes/all"),
    ADDRESS_END_IMPORT("app/sys/addresses/ehd/import/"),
    ADDRESSES_ENDPOINT("app/sys/addresses/"),
    ADDRESSES_DOCUMENT_TYPES("/app/sys/addresses/documentTypes/"),
    ADDRESSES_LOG_APPEND("app/sys/addresses/log/append/"),
    ADDRESSES_DOCUMENT_TYPES_BUILDING("/app/sys/addresses/documentTypes/BUILDING"),
    ADDRESSES_FIND_BY_GLOBAL_IDS("app/sys/addresses/address/findByGlobalIds"),
    ADDRESSES_BUILDING_FIND_BY_UNOM("app/sys/addresses/building/findByUnoms"),
    ADDRESSES_ADDRESS_FIND_BY_UNOMS("app/sys/addresses/address/findByUnoms"),
    ADDRESSES_BUILDING_FIND_BY_USES("app/sys/addresses/building/findByUses"),
    ADDRESSES_CRUD_FETCH("app/sys/addresses/crud/fetch/"),
    ADDRESS_END_IMPORT_ALL("app/sys/addresses/ehd/importall"),
    ADDRESSES_LAND_CREATE("app/sys/addresses/land/create/"),
    ADDRESSES_PROCESS_INFO("app/sys/addresses/process/info/"),
    ADDRESSES_LAND("app/sys/addresses/land"),
    ADDRESSES_BUILDING_CREATE("app/sys/addresses/building/create/"),
    ADDRESSES_CRUD_CREATE("app/sys/addresses/crud/create/"),
    ADDRESSES_BUILDING("app/sys/addresses/building/"),
    ADDRESSES_CRUD_DELETE("app/sys/addresses/crud/delete/"),
    ADDRESSES_ADDRESS_CREATE("app/sys/addresses/address/create/"),
    ADDRESSES_ADDRESS("app/sys/addresses/address/"),
    ADDRESSES_LOG("app/sys/addresses/log/"),
    ADDRESSES_CRUD_FETCH_ID("app/sys/addresses/crud/fetch/"),

    ADDRESSES_LAND_ID("app/sys/addresses/land/"),
    ADDRESSES_LOG_ROW("app/sys/addresses/log/row/"),
    ADDRESSES_CRUD_COUNT("app/sys/addresses/crud/count/"),
    ADDRESSES_BUILDING_FETCH_BY_UNOM("app/sys/addresses/building/fetchByUnom/"),
    ADDRESSES_IMPORTER_ADDRESS("app/sys/addresses/importer/address/fromCsvResource/");

    private final String url;

    AddressesEndpoint(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }
}
