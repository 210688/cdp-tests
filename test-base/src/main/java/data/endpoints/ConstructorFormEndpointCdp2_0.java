package data.endpoints;

import lombok.Getter;

import static java.lang.String.format;

@Getter
public enum ConstructorFormEndpointCdp2_0 {
    USER_INFO_ENDPOINT("subjects/api/Authorization/UserInfo"),
    USER_INFO_BY_ID("subjects/api/Users/GetUserById?userId=%s"),
    GEt_OBJECT_ID_ENDPOINT("cards/api/ClientCards/GetObject?id=%s"),

    DELETE_FOLDER_ENDPOINT("app/cdpmain/repository/api/MetaObjects/"),
    DICTIONARY_ENDPOINT("/dictionaries/v1/%s/values"),
    SAVE_OBJECT_MODEL_DICTIONARY("dictionaries/api/DictionaryModel/SaveObject?dictionaryId=%s"),
    SAVE_OBJECT_ENDPOINT("dictionaries/api/DictionaryModel/SaveObject?dictionaryId=%s"),
    FORM_MODEL_ENDPOINT("cards/api/FormModel/%s"),
    GET_INSTANCE_ID_ENDPOINT("engine/api/Pivot/GetPivotInstanceWithOptions?id=%s"),
    CLOSE_INSTANCE_ENDPOINT("app/cdpmain/engine/api/Pivot/ClosePivotInstance?pivotInstanceGuid=%s"),
    CHANGES_CELLS("engine/api/Pivot/ChangeCells?pivotInstanceGuid=%s"),
    DOWNLOAD_FILE_ENDPOINT("filestorage/api/File/"),
    GET_ELEMENT_DICTIONARY("app/cdpmain/dictionaries/v1/%s/values"),
    LCS_ENDPOINT("app/cdpmain/repository/api/MetaObjects"),
    CDP_V2_ENDPOINT("repository/api/MetaObjects"),
    GET_USER_ROLES_ENDPOINT("subjects/api/Subjects/GetRoles"),
    SAVE_OBJECT_PIVOT_ENDPOINT("engine/api/Pivot/SaveObject?pivotId=%s"),
    GET_SUBJECT_PERMISSIONS_BY_METAOBJECT_ID("repository/api/SubjectsPermissions/GetSubjectPermissionsByMetaObjectId?metaObjectId=%s"),
    ADD_PERMISSIONS_SUBJECT_ENDPOINT("repository/api/SubjectsPermissions/AddSubjectsPermissions"),
    DELETE_ALL_PERMISSIONS_SUBJECT_ENDPOINT("repository/api/SubjectsPermissions/ClearPermissions?metaObjectId=%s"),
    CT_ENDPOINT("dictionaries/api/DictionaryModel/CreateTableDictionaryModelTemplate"),
    OPEN_FROM_BUILDER_CDPMAIN("/app/cdpmain/navigator/#/home");

    private final String url;

    ConstructorFormEndpointCdp2_0(String url) {
        this.url = url;
    }

    public String getUrlNewValue(String newValue) {
        return format(url, newValue);
    }
}
