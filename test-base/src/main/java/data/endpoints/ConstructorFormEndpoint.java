package data.endpoints;

import helpers.EnvironmentHelper;
import lombok.Getter;

import java.util.Map;

@Getter
public enum ConstructorFormEndpoint {

    META_OBJECT_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "app/cdpmain/repository/api/MetaObjects/",
            EnvironmentHelper.Environment.PREPROD, "app/cdpmain/repository/api/MetaObjects/",
            EnvironmentHelper.Environment.PROD, "app/cdpmain/repository/api/MetaObjects/",
            EnvironmentHelper.Environment.PREPRODCDPV2, "repository/api/MetaObjects/",
            EnvironmentHelper.Environment.PRODCDPV2, "repository/api/MetaObjects/"
    )),

    DICTIONARY_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "dictionaries/v1/%s/values",
            EnvironmentHelper.Environment.PRODCDPV2, "dictionaries/v1/%s/values"
    )),

    SAVE_OBJECT_MODEL_DICTIONARY(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "dictionaries/api/DictionaryModel/SaveObject?dictionaryId=%s",
            EnvironmentHelper.Environment.PRODCDPV2, "dictionaries/api/DictionaryModel/SaveObject?dictionaryId=%s"
    )),

    SAVE_PIVOT_INSTANCE(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "engine/api/PivotInstance/SavePivotInstance?instanceId=%s&savePivotInstanceOptions=SaveData",
            EnvironmentHelper.Environment.PRODCDPV2, "engine/api/PivotInstance/SavePivotInstance?instanceId=%s&savePivotInstanceOptions=SaveData"
    )),

    FORM_MODEL_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "cards/api/FormModel/%s",
            EnvironmentHelper.Environment.PRODCDPV2, "cards/api/FormModel/%s"
    )),

    GEt_OBJECT_ID_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "cards/api/ClientCards/GetObject?id=%s",
            EnvironmentHelper.Environment.PRODCDPV2, "cards/api/ClientCards/GetObject?id=%s"
    )),

    GET_INSTANCE_ID_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "engine/api/Pivot/GetPivotInstanceWithOptions?id=%s",
            EnvironmentHelper.Environment.PRODCDPV2, "engine/api/Pivot/GetPivotInstanceWithOptions?id=%s"
    )),

    CLOSE_INSTANCE_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "app/cdpmain/engine/api/Pivot/ClosePivotInstance?pivotInstanceGuid=%s",
            EnvironmentHelper.Environment.PREPROD, "app/cdpmain/engine/api/Pivot/ClosePivotInstance?pivotInstanceGuid=%s",
            EnvironmentHelper.Environment.PROD, "app/cdpmain/engine/api/Pivot/ClosePivotInstance?pivotInstanceGuid=%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "app/cdpmain/engine/api/Pivot/ClosePivotInstance?pivotInstanceGuid=%s",
            EnvironmentHelper.Environment.PRODCDPV2, "dictionaries/v1/%s/values"
    )),

    SAVE_OBJECT_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "dictionaries/api/DictionaryModel/SaveObject?dictionaryId=%s",
            EnvironmentHelper.Environment.PRODCDPV2, "dictionaries/api/DictionaryModel/SaveObject?dictionaryId=%s"
    )),

    CHANGES_CELLS(Map.of(
            EnvironmentHelper.Environment.STAGE, "engine/api/Pivot/ChangeCells?pivotInstanceGuid=%s",
            EnvironmentHelper.Environment.PREPROD, "engine/api/Pivot/ChangeCells?pivotInstanceGuid=%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "dictionaries/api/DictionaryModel/SaveObject?dictionaryId=%s",
            EnvironmentHelper.Environment.PRODCDPV2, "dictionaries/api/DictionaryModel/SaveObject?dictionaryId=%s"
    )),

    DOWNLOAD_FILE_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "filestorage/api/File/",
            EnvironmentHelper.Environment.PRODCDPV2, "filestorage/api/File/"
    )),

    LOAD_FILE_IN_STORAGE_TYPE_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "filestorage/api/File/AddFile/%s/",
            EnvironmentHelper.Environment.PRODCDPV2, "filestorage/api/File/AddFile/%s/"
    )),

    FILES_STORAGE_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "filestorage/api/File/%s/",
            EnvironmentHelper.Environment.PRODCDPV2, "filestorage/api/File/%s/"
    )),

    GET_ELEMENT_DICTIONARY(Map.of(
            EnvironmentHelper.Environment.STAGE, "app/cdpmain/dictionaries/v1/%s/values",
            EnvironmentHelper.Environment.PREPROD, "app/cdpmain/dictionaries/v1/%s/values",
            EnvironmentHelper.Environment.PROD, "app/cdpmain/dictionaries/v1/%s/values",
            EnvironmentHelper.Environment.PREPRODCDPV2, "dictionaries/v1/%s/values",
            EnvironmentHelper.Environment.PRODCDPV2, "dictionaries/v1/%s/values"
    )),

    LCS_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "app/cdpmain/repository/api/MetaObjects",
            EnvironmentHelper.Environment.PREPROD, "app/cdpmain/repository/api/MetaObjects",
            EnvironmentHelper.Environment.PROD, "app/cdpmain/repository/api/MetaObjects",
            EnvironmentHelper.Environment.PREPRODCDPV2, "dictionaries/api/DictionaryModel/SaveObject?dictionaryId=%s",
            EnvironmentHelper.Environment.PRODCDPV2, "dictionaries/api/DictionaryModel/SaveObject?dictionaryId=%s"
    )),

    CDP_V2_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "repository/api/MetaObjects",
            EnvironmentHelper.Environment.PRODCDPV2, "repository/api/MetaObjects"
    )),

    USER_INFO_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "subjects/api/Authorization/UserInfo",
            EnvironmentHelper.Environment.PRODCDPV2, "subjects/api/Authorization/UserInfo"
    )),

    GET_USER_ROLES_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "subjects/api/Subjects/GetRoles",
            EnvironmentHelper.Environment.PRODCDPV2, "subjects/api/Subjects/GetRoles"
    )),

    GET_ROLES_FOR_USER_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "subjects/api/RoleMappings/GetRolesForUser?userId=%s",
            EnvironmentHelper.Environment.PRODCDPV2, "subjects/api/RoleMappings/GetRolesForUser?userId=%s"
    )),

    SAVE_OBJECT_PIVOT_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "engine/api/Pivot/SaveObject?pivotId=%s",
            EnvironmentHelper.Environment.PRODCDPV2, "engine/api/Pivot/SaveObject?pivotId=%s"
    )),

    GET_SUBJECT_PERMISSIONS_BY_METAOBJECT_ID(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "repository/api/SubjectsPermissions/GetSubjectPermissionsByMetaObjectId?metaObjectId=%s",
            EnvironmentHelper.Environment.PRODCDPV2, "repository/api/SubjectsPermissions/GetSubjectPermissionsByMetaObjectId?metaObjectId=%s"
    )),

    ADD_PERMISSIONS_SUBJECT_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "repository/api/SubjectsPermissions/AddSubjectsPermissions",
            EnvironmentHelper.Environment.PRODCDPV2, "repository/api/SubjectsPermissions/AddSubjectsPermissions"
    )),

    DELETE_ALL_PERMISSIONS_SUBJECT_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "repository/api/SubjectsPermissions/ClearPermissions?metaObjectId=%s",
            EnvironmentHelper.Environment.PRODCDPV2, "repository/api/SubjectsPermissions/ClearPermissions?metaObjectId=%s"
    )),

    CT_ENDPOINT(Map.of(
            EnvironmentHelper.Environment.STAGE, "stage/values/%s",
            EnvironmentHelper.Environment.PREPROD, "preprod/values/%s",
            EnvironmentHelper.Environment.PROD, "prod/values/%s",
            EnvironmentHelper.Environment.PREPRODCDPV2, "dictionaries/api/DictionaryModel/CreateTableDictionaryModelTemplate",
            EnvironmentHelper.Environment.PRODCDPV2, "dictionaries/api/DictionaryModel/CreateTableDictionaryModelTemplate"
    )),

    OPEN_FROM_BUILDER_CDPMAIN(Map.of(
            EnvironmentHelper.Environment.STAGE, "/app/cdpmain/navigator/#/home",
            EnvironmentHelper.Environment.PREPROD, "/app/cdpmain/navigator/#/home",
            EnvironmentHelper.Environment.PROD, "/app/cdpmain/navigator/#/home",
            EnvironmentHelper.Environment.PREPRODCDPV2, "dictionaries/api/DictionaryModel/CreateTableDictionaryModelTemplate",
            EnvironmentHelper.Environment.PRODCDPV2, "dictionaries/api/DictionaryModel/CreateTableDictionaryModelTemplate"
    )),

    USER_INFO_BY_ID
            (Map.of(
                    EnvironmentHelper.Environment.STAGE, "app/cdpmain/navigator/#/home",
                    EnvironmentHelper.Environment.PREPROD, "app/cdpmain/navigator/#/home",
                    EnvironmentHelper.Environment.PROD, "app/cdpmain/navigator/#/home",
                    EnvironmentHelper.Environment.PREPRODCDPV2, "subjects/api/Users/GetUserById?userId=%s",
                    EnvironmentHelper.Environment.PRODCDPV2, "subjects/api/Users/GetUserById?userId=%s"
            )),

    DELETE_OBJECTS_ENDPOINT
            (Map.of(
                    EnvironmentHelper.Environment.STAGE, "app/cdpmain/navigator/#/home",
                    EnvironmentHelper.Environment.PREPROD, "app/cdpmain/navigator/#/home",
                    EnvironmentHelper.Environment.PROD, "app/cdpmain/navigator/#/home",
                    EnvironmentHelper.Environment.PREPRODCDPV2, "updates/api/Updates/Delete",
                    EnvironmentHelper.Environment.PRODCDPV2, "updates/api/Updates/Delete"
            )),

    CUT_ROWS_IN_DICTIONARY_ENDPOINT
            (Map.of(
                    EnvironmentHelper.Environment.STAGE, "app/cdpmain/navigator/#/home",
                    EnvironmentHelper.Environment.PREPROD, "app/cdpmain/navigator/#/home",
                    EnvironmentHelper.Environment.PROD, "app/cdpmain/navigator/#/home",
                    EnvironmentHelper.Environment.PREPRODCDPV2, "engine/api/PivotInstance/CutRows?pivotInstanceGuid=%s",
                    EnvironmentHelper.Environment.PRODCDPV2, "engine/api/PivotInstance/CutRows?pivotInstanceGuid=%s"
            )),

    SAVE_OBJECT_MODEL_FORM
            (Map.of(
                    EnvironmentHelper.Environment.STAGE, "app/cdpmain/navigator/#/home",
                    EnvironmentHelper.Environment.PREPROD, "app/cdpmain/navigator/#/home",
                    EnvironmentHelper.Environment.PROD, "app/cdpmain/navigator/#/home",
                    EnvironmentHelper.Environment.PREPRODCDPV2, "cards/api/ClientCards/SaveObject?id=%s",
                    EnvironmentHelper.Environment.PRODCDPV2, "cards/api/ClientCards/SaveObject?id=%s"
            ));

    private final Map<EnvironmentHelper.Environment, String> urlsByEnv;

    ConstructorFormEndpoint(Map<EnvironmentHelper.Environment, String> urlsByEnv) {
        this.urlsByEnv = urlsByEnv;
    }

    /**
     * Возвращает URL без подстановки
     */
    public String getUrl() {
        EnvironmentHelper.Environment env = EnvironmentHelper.getCurrentEnvironment();
        String url = urlsByEnv.get(env);
        if (url == null) {
            throw new IllegalStateException("URL не определён для окружения: " + env);
        }
        return url;
    }

    /**
     * Возвращает URL с подстановкой параметра
     */
    public String getUrlWithValue(String value) {
        return String.format(getUrl(), value);
    }
}



