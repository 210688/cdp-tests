package data.endpoints;

import lombok.Getter;

@Getter
public enum OrgProfileEndpoint {

    ORGPROFILE_CRUD_FIND("app/sys/orgprofile/crud/find/"),
    ORGPROFILE_SCHEMA_SAMPLE_BY_XSD("app/sys/orgprofile/schema/sampleByXsd/"),
    ORGPROFILE_SCHEMA_JSON_REPRESENTATION("app/sys/orgprofile/schema/jsonRepresentationByDocType/"),
    ORGPROFILE_SCHEMA_JSON_REPRESENTATION_BY_XSD("app/sys/orgprofile/schema/jsonRepresentationByXsd/"),
    ORGPROFILE_SCHEMA_JSON_REPRESENTATION_BY_DOCTYPE("app/sys/orgprofile/schema/jsonRepresentationByDocType/"),
    ORGPROFILE_CRUD_UPDATE("app/sys/orgprofile/crud/update/"),
    ORGPROFILE_DOCUMENT_TYPES_ALL("app/sys/orgprofile/documentTypes/all"),
    ORGPROFILE_DOCUMENT_TYPES_ORGPROFILE("/app/sys/orgprofile/documentTypes/ORGPROFILE"),
    ORGPROFILE_GET_ORGPROFILES_BY_CODES("/app/sys/orgprofile/orgprofile/getOrgprofilesByCodes"),
    ORGPROFILE_SEND_SYNONYM_NOTIFICATION("app/sys/orgprofile/orgprofile/sendSynonymNotification?id="),
    ORGPROFILE_LOG_DOC_ID("app/sys/orgprofile/log/"),
    ORGPROFILE_LOG_DOC_ID_ALL_TYPES("app/sys/orgprofile/log/"),
    ORGPROFILE_CRUD_FETCH("app/sys/orgprofile/crud/fetch/"),
    ORGPROFILE_CRUD_CREATE("app/sys/orgprofile/crud/create/"),
    ORGPROFILE_CRUD_DELETE("app/sys/orgprofile/crud/delete/"),
    ORGPROFILE_CRUD_FETCH_ID("/app/sys/orgprofile/crud/fetch/"),
    ORGPROFILE_CRREATE("/app/sys/orgprofile/orgprofile/create"),
    ORGPROFILE_CRUD_COUNT("/app/sys/orgprofile/crud/count/"),
    ORGPROFILE_LOG_ROW("/app/sys/orgprofile/log/row/"),
    ORGPROFILE_SCHEMA_BY_XSD("app/sys/orgprofile/schema/byXsd/"),
    ORGPROFILE_CRUD_PATCH_ID("app/sys/orgprofile/crud/patch/");


    private final String url;

    OrgProfileEndpoint(String url) {
        this.url = url;
    }
}
