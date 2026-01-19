package data.endpoints;

import lombok.Getter;

@Getter
public enum CatalogsEndpoint {

    CATALOG_ENDPOINT("catalogs/catalog"),
    CATALOGS_ODOPM_START_AUTO_PROCESS("catalogs/odopm/startAutoProcess/"),
    CATALOGS_ODOPM_START_BPM_PROCESS("catalogs/odopm/startBpmProcess/"),
    CATALOGS_CSV_BUILD_CATALOG("catalogs/csv/build/catalog/"),
    CATALOGS_LOAD_DICT("catalogs/load/dict/catalog/"),
    CATALOGS_LOAD_DICT_DATA("catalogs/load/ehd/dict/"),
    CATALOGS_LOAD_DICT_ONE_DATA("catalogs/load/dict/one/data/"),
    CATALOGS_LOAD_DICT_META_DATA("catalogs/load/dict/metaData/dicts/"),
    CATALOGS_LOAD_EHD_DICTS("catalogs/load/ehd/dicts/catalog/"),
    CATALOGS_LOAD_EHD_ARCHIVE("catalogs/load/ehd/archive/catalog/"),
    CATALOGS_LOAD_GEO("catalogs/load/geo/"),
    CATALOGS_LOAD_GEO_SRID("catalogs/load/geo/"),
    CATALOGS_LOAD_EHD_META_DATA_CATALOGS("catalogs/load/ehd/metaData/catalogs/"),
    CATALOGS_LOAD_EHD_META_DATA_CATALOG("catalogs/load/ehd/metaData/catalog/"),
    CATALOGS_LOAD_EHD_META_DATA_DICTS("catalogs/load/ehd/metaData/dicts"),
    CATALOGS_LOAD_EHD_METADATA("catalogs/load/ehd/metaData"),
    CATALOGS_LOAD_EHD_CATALOGS("catalogs/load/ehd/catalog/"),
    CATALOGS_CRUD_PATCH_ID("catalogs/crud/patch/"),
    CATALOGS_CRUD_PATCH_ID_PATCH("catalogs/crud/patch/"),
    CATALOGS_SCHEMA_BYXSD("catalogs/schema/byXsd/"),
    CATALOGS_SCHEMA_BY_DOCTYPE("catalogs/schema/byDocType/"),
    CATALOGS_SCHEMA_SAMPLE_BY_DOCTYPE("catalogs/schema/sampleByDocType/"),
    CATALOGS_CRUD_FIND("catalogs/crud/find/"),
    CATALOGS_CRUD_FIND_IDS("catalogs/crud/findIds/"),
    CATALOGS_DOCUMENT_TYPES_ALL("catalogs/documentTypes/all"),
    CATALOGS_DOCUMENT_TYPES_CATALOGSPEC("/catalogs/documentTypes/CATALOGSPEC"),
    CATALOGS_CRUD_UPDATE("catalogs/crud/update/"),
    CATALOGS_DICT("catalogs/dict/"),
    CATALOGS_DICT_ENTRIES("catalogs/dict/entries/"),
    CATALOGS_NOEMPTY("catalogs/catalog/noempty/"),
    CATALOGS_DICT_ENTRIES_DICT_ID("catalogs/dict/entries/"),
    CATALOGS_DICT_ALL("catalogs/dict/all/"),
    CATALOGS_SPECS("catalogs/catalog/specs/"),
    CATALOGS_ALL("/catalogs/catalog/all/"),
    CATALOGS_SCHEMA_BY_XSD("/catalogs/schema/sampleByXsd/"),
    CATALOGS_DATA_BUFF("catalogs/databuff/publishProcess/"),
    CATALOGS_LOG_DOC_ID("catalogs/log/"),
    CATALOGS_DATA_DICT("catalogs/data/dict/"),
    CATALOGS_DATA_BUFF_CATALOG("catalogs/databuff/catalog/"),
    CATALOGS_CRUD_COUNT("catalogs/crud/count/"),
    CATALOGS_DATA_BUFF_CATALOG_PUBLISH_DOC_ID("catalogs/databuff/catalog/"),
    CATALOGS_GEO_FIND("catalogs/geo/find?catalogEntryId=!"),
    CATALOGS_LOG_ROW("catalogs/log/row/"),
    CATALOGS_SOURCE_CODES("catalogs/source/codes/"),
    CATALOGS_PUBLISH("catalogs/publish/"),
    CATALOGS_CRUD_FETCH("catalogs/crud/fetch/"),
    CATALOGS_DATA_CATALOG_DATA_FIND_BY("catalogs/data/catalogData/findByGlobalIds/"),
    CATALOGS_ODOPM_PUBLISH("catalogs/odopm/publish/"),
    CATALOGS_CRUD_CREATE("catalogs/crud/create/"),
    CATALOGS_CRUD_DELETE("catalogs/crud/delete/"),
    CATALOGS_DATA_BUFF_PROCESS_MODEL("catalogs/databuff/processModel/"),
    CATALOGS_DATA_BUFF_CATALOG_COUNT("catalogs/databuff/catalogCount/"),
    CATALOGS_ODOPM_STATUS("catalogs/odopm/status/"),
    CATALOGS_ODOPM_MESSAGE("catalogs/odopm/message/"),
    CATALOGS_DATA_CATALOG_DATA("catalogs/data/catalogData/"),
    CATALOGS_DATA_CATALOG_COUNTS("catalogs/data/catalog/counts/"),
    CATALOGS_DATA_BUFF_PUBLISH("catalogs/databuff/publishProcesses/"),
    CATALOGS_SCHEMA_JSON_REPRESENTATION("/catalogs/schema/jsonRepresentationByDocType/");

    private final String url;

    CatalogsEndpoint(String url) {
        this.url = url;
    }
}
