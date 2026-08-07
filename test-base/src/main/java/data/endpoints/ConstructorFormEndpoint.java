package data.endpoints;

import groovyjarjarantlr4.v4.runtime.misc.Nullable;
import helpers.EnvironmentHelper;
import helpers.EnvironmentHelper.Environment;
import lombok.Getter;

import java.util.IllegalFormatException;
import java.util.Map;
import java.util.Optional;

import static helpers.EnvironmentHelper.Environment.*;

@Getter
public enum ConstructorFormEndpoint {

    ADD_ROWS(Map.of(
            STAGE, "app/cdpmain/repository/api/MetaObjects/",
            PREPROD, "app/cdpmain/repository/api/MetaObjects/",
            PROD, "app/cdpmain/repository/api/MetaObjects/",
            PREPRODCDPV2, "engine/api/PivotInstance/AddRows?pivotInstanceGuid=%s&position=BelowRow",
            PRODCDPV2, "engine/api/PivotInstance/AddRows?pivotInstanceGuid=%s&position=BelowRow\""
    )),

    ADD_SOURCE_TO_FORM(Map.of(
            STAGE, "app/cdpmain/repository/api/MetaObjects/",
            PREPROD, "app/cdpmain/repository/api/MetaObjects/",
            PROD, "app/cdpmain/repository/api/MetaObjects/",
            PREPRODCDPV2, "cards/api/FormModel/%s",
            PRODCDPV2, "cards/api/FormModel/%s"
    )),

    ADD_ROLES_TO_USER(Map.of(
            STAGE, "app/cdpmain/repository/api/MetaObjects/",
            PREPROD, "app/cdpmain/repository/api/MetaObjects/",
            PROD, "app/cdpmain/repository/api/MetaObjects/",
            PREPRODCDPV2, "subjects/api/RoleMappings/AddRolesToUser?userId=%s",
            PRODCDPV2, "subjects/api/RoleMappings/AddRolesToUser?userId=%s"
    )),

    SEARCH_USERS_FOR_LOGIN(Map.of(
            STAGE, "app/cdpmain/repository/api/MetaObjects/",
            PREPROD, "app/cdpmain/repository/api/MetaObjects/",
            PROD, "app/cdpmain/repository/api/MetaObjects/",
            PREPRODCDPV2, "subjects/api/Users/SearchUsers?userName=%s",
            PRODCDPV2, "subjects/api/Users/SearchUsers?userName=%s"
    )),


    META_OBJECT_ENDPOINT(Map.of(
            STAGE, "app/cdpmain/repository/api/MetaObjects/",
            PREPROD, "app/cdpmain/repository/api/MetaObjects/",
            PROD, "app/cdpmain/repository/api/MetaObjects/",
            PREPRODCDPV2, "repository/api/MetaObjects/",
            PRODCDPV2, "repository/api/MetaObjects/"
    )),


    GET_OBJECT_FORM(Map.of(
            STAGE, "app/cdpmain/repository/api/MetaObjects/",
            PREPROD, "app/cdpmain/repository/api/MetaObjects/",
            PROD, "app/cdpmain/repository/api/MetaObjects/",
            PREPRODCDPV2, "repository/api/MetaObjects/%s",
            PRODCDPV2, "repository/api/MetaObjects/%s"
    )),

    SAVE_OBJECT_INDICATOR(Map.of(
            STAGE, "app/cdpmain/repository/api/MetaObjects/",
            PREPROD, "app/cdpmain/repository/api/MetaObjects/",
            PROD, "app/cdpmain/repository/api/MetaObjects/",
            PREPRODCDPV2, "engine/api/Indicator/SaveObject?indicatorId=%s",
            PRODCDPV2, "engine/api/Indicator/SaveObject?indicatorId=%s"
    )),

    DICTIONARY_ENDPOINT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "dictionaries/v1/%s/values",
            PRODCDPV2, "dictionaries/v1/%s/values"
    )),

    ADD_FILE_FOR_DICTIONARY_ENDPOINT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "filestorage/api/File/AddFileForDictionary/%s/%s",
            PRODCDPV2, "filestorage/api/File/AddFileForDictionary/%s/%s"
    )),

    SAVE_OBJECT_MODEL_DICTIONARY(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "dictionaries/api/DictionaryModel/SaveObject?dictionaryId=%s",
            PRODCDPV2, "dictionaries/api/DictionaryModel/SaveObject?dictionaryId=%s"
    )),

    SAVE_PIVOT_INSTANCE(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "engine/api/PivotInstance/SavePivotInstance?instanceId=%s&savePivotInstanceOptions=SaveData",
            PRODCDPV2, "engine/api/PivotInstance/SavePivotInstance?instanceId=%s&savePivotInstanceOptions=SaveData"
    )),

    FORM_MODEL_ENDPOINT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "cards/api/FormModel/%s",
            PRODCDPV2, "cards/api/FormModel/%s"
    )),

    GEt_OBJECT_ID_ENDPOINT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "cards/api/ClientCards/GetObject?id=%s",
            PRODCDPV2, "cards/api/ClientCards/GetObject?id=%s"
    )),

    GET_DICTIONARY_STRUCTURE(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "dictionaries/api/DictionaryInstance/GetDictionaryInstanceByRequest?dictionaryId==%d",
            PRODCDPV2, "dictionaries/api/DictionaryInstance/GetDictionaryInstanceByRequest?dictionaryId=%d"
    )),

    GET_OBJECT_DICTIONARY(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "dictionaries/api/DictionaryModel/GetObject?dictionaryId=%d",
            PRODCDPV2, "dictionaries/api/DictionaryModel/GetObject?dictionaryId==%d"
    )),

    GET_INSTANCE_ID(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "engine/api/Pivot/GetPivotInstanceWithOptions?id=%s",
            PRODCDPV2, "engine/api/Pivot/GetPivotInstanceWithOptions?id=%s"
    )),

    GET_SERVICE_INSTANCE_ID(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "engine/api/Pivot/GetPivotInstanceWithOptions?id=%s",
            PRODCDPV2, "/app/cdpmain/cards/api/FormInstance/{{formId}}"
    )),

    CLOSE_INSTANCE_ENDPOINT(Map.of(
            STAGE, "app/cdpmain/engine/api/Pivot/ClosePivotInstance?pivotInstanceGuid=%s",
            PREPROD, "app/cdpmain/engine/api/Pivot/ClosePivotInstance?pivotInstanceGuid=%s",
            PROD, "app/cdpmain/engine/api/Pivot/ClosePivotInstance?pivotInstanceGuid=%s",
            PREPRODCDPV2, "app/cdpmain/engine/api/Pivot/ClosePivotInstance?pivotInstanceGuid=%s",
            PRODCDPV2, "app/cdpmain/engine/api/Pivot/ClosePivotInstance?pivotInstanceGuid=%s"
    )),

    SAVE_OBJECT_ENDPOINT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "dictionaries/api/DictionaryModel/SaveObject?dictionaryId=%s",
            PRODCDPV2, "dictionaries/api/DictionaryModel/SaveObject?dictionaryId=%s"
    )),

    CHANGES_CELLS(Map.of(
            STAGE, "engine/api/Pivot/ChangeCells?pivotInstanceGuid=%s",
            PREPROD, "engine/api/Pivot/ChangeCells?pivotInstanceGuid=%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "engine/api/Pivot/ChangeCells?pivotInstanceGuid=%s",
            PRODCDPV2, "engine/api/Pivot/ChangeCells?pivotInstanceGuid=%s"
    )),

    DOWNLOAD_FILE_ENDPOINT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "filestorage/api/File/",
            PRODCDPV2, "filestorage/api/File/"

    ),
            "Скачивание файла из filestore"
    ),

    LOAD_FILE_IN_STORAGE_TYPE_ENDPOINT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "filestorage/api/File/AddFile/%s",
            PRODCDPV2, "filestorage/api/File/AddFile/%s"
    )),

    ADD_FILE_WITH_ID_DEFAULT_STORAGE_ENDPOINT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "filestorage/api/File/AddFileWithDefaultStorageType/%s",
            PRODCDPV2, "filestorage/api/File/AddFileWithDefaultStorageType/%s"
    )),

    ADD_FILE_WITH_ID(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "filestorage/api/File/AddFileWithId/%s/%s",
            PRODCDPV2, "filestorage/api/File/AddFileWithId/%s/%s"
    )),

    FILES_STORAGE_ENDPOINT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "filestorage/api/File/%s/",
            PRODCDPV2, "filestorage/api/File/%s/"
    )),

    GET_FILES_STORAGE_ENDPOINT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "filestorage/api/File/%s",
            PRODCDPV2, "filestorage/api/File/%s"
    )),

    GET_ELEMENT_DICTIONARY(Map.of(
            STAGE, "app/cdpmain/dictionaries/v1/%s/values",
            PREPROD, "app/cdpmain/dictionaries/v1/%s/values",
            PROD, "app/cdpmain/dictionaries/v1/%s/values",
            PREPRODCDPV2, "dictionaries/v1/%s/values",
            PRODCDPV2, "dictionaries/v1/%s/values"
    )),

    LCS_ENDPOINT(Map.of(
            STAGE, "app/cdpmain/repository/api/MetaObjects",
            PREPROD, "app/cdpmain/repository/api/MetaObjects",
            PROD, "app/cdpmain/repository/api/MetaObjects",
            PREPRODCDPV2, "dictionaries/api/DictionaryModel/SaveObject?dictionaryId=%s",
            PRODCDPV2, "dictionaries/api/DictionaryModel/SaveObject?dictionaryId=%s"
    )),

    CDP_V2_ENDPOINT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "repository/api/MetaObjects",
            PRODCDPV2, "repository/api/MetaObjects"
    )),

    USER_INFO_ENDPOINT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "subjects/api/Authorization/UserInfo",
            PRODCDPV2, "subjects/api/Authorization/UserInfo"
    )),

    GET_USER_ROLES_ENDPOINT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "subjects/api/Subjects/GetRoles",
            PRODCDPV2, "subjects/api/Subjects/GetRoles"
    )),

    GET_ROLES_FOR_USER_ENDPOINT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "subjects/api/RoleMappings/GetRolesForUser?userId=%s",
            PRODCDPV2, "subjects/api/RoleMappings/GetRolesForUser?userId=%s"
    )),

    SAVE_OBJECT_PIVOT_ENDPOINT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "engine/api/Pivot/SaveObject?pivotId=%s",
            PRODCDPV2, "engine/api/Pivot/SaveObject?pivotId=%s"
    )),

    ADD_FILTERS_ENDPOINT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "engine/api/Pivot/GetCustomPivotInstance",
            PRODCDPV2, "engine/api/Pivot/GetCustomPivotInstance"
    )),

    GET_SUBJECT_PERMISSIONS_BY_METAOBJECT_ID(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "repository/api/SubjectsPermissions/GetSubjectPermissionsByMetaObjectId?metaObjectId=%s",
            PRODCDPV2, "repository/api/SubjectsPermissions/GetSubjectPermissionsByMetaObjectId?metaObjectId=%s"
    )),

    ADD_PERMISSIONS_SUBJECT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "repository/api/SubjectsPermissions/AddSubjectsPermissions",
            PRODCDPV2, "repository/api/SubjectsPermissions/AddSubjectsPermissions"
    )),

    REVOKE_SUBJECT_PERMISSIONS(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "repository/api/SubjectsPermissions/RevokeSubjectsPermissions",
            PRODCDPV2, "repository/api/SubjectsPermissions/RevokeSubjectsPermissions"
    )),

    DELETE_ALL_PERMISSIONS_SUBJECT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "repository/api/SubjectsPermissions/ClearPermissions?metaObjectId=%s",
            PRODCDPV2, "repository/api/SubjectsPermissions/ClearPermissions?metaObjectId=%s"
    )),

    CT_ENDPOINT(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "dictionaries/api/DictionaryModel/CreateTableDictionaryModelTemplate",
            PRODCDPV2, "dictionaries/api/DictionaryModel/CreateTableDictionaryModelTemplate"
    )),

    OPEN_FROM_BUILDER_CDPMAIN(Map.of(
            STAGE, "/app/cdpmain/navigator/#/home",
            PREPROD, "/app/cdpmain/navigator/#/home",
            PROD, "/app/cdpmain/navigator/#/home",
            PREPRODCDPV2, "dictionaries/api/DictionaryModel/CreateTableDictionaryModelTemplate",
            PRODCDPV2, "dictionaries/api/DictionaryModel/CreateTableDictionaryModelTemplate"
    )),

    USER_INFO_BY_ID
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "subjects/api/Users/GetUserById?userId=%s",
                    PRODCDPV2, "subjects/api/Users/GetUserById?userId=%s"
            )),

    GET_ALL_USERS
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "subjects/api/Users/GetUsers",
                    PRODCDPV2, "subjects/api/Users/GetUsers"
            )),

    GET_USERS_FOR_ROLE
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "subjects/api/RoleMappings/GetUsersForRole?roleName=%s",
                    PRODCDPV2, "subjects/api/RoleMappings/GetUsersForRole?roleName=%s"
            )),

    DELETE_OBJECTS_ENDPOINT
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "updates/api/Updates/Delete",
                    PRODCDPV2, "updates/api/Updates/Delete"
            )),

    CUT_ROWS_IN_DICTIONARY_ENDPOINT
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "engine/api/PivotInstance/CutRows?pivotInstanceGuid=%s",
                    PRODCDPV2, "engine/api/PivotInstance/CutRows?pivotInstanceGuid=%s"
            )),

    SAVE_OBJECT_MODEL_FORM
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "cards/api/ClientCards/SaveObject?id=%s",
                    PRODCDPV2, "cards/api/ClientCards/SaveObject?id=%s"
            )),

    COPY_ROWS_FROM_DICTIONARY
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "engine/api/PivotInstance/CopyRows?pivotInstanceGuid=%s",
                    PRODCDPV2, "engine/api/PivotInstance/CopyRows?pivotInstanceGuid=%s"
            )),

    PASTE_ROWS_FROM_DICTIONARY
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "engine/api/PivotInstance/PasteRows?pivotInstanceGuid=%s&targetRow=%s&position=BelowRow",
                    PRODCDPV2, "engine/api/PivotInstance/PasteRows?pivotInstanceGuid=%s&targetRow=%s&position=BelowRow"
            )),

    VALIDATE_REQUEST
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "engine/api/Pivot/ValidatePivotRequest",
                    PRODCDPV2, "engine/api/Pivot/ValidatePivotRequest"
            )),

    SUBSCRIBE_ROWS_FROM_DICTIONARY
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "engine/api/PivotInstance/SubscribeRowsData?pivotInstanceGuid=%s",
                    PRODCDPV2, "engine/api/PivotInstance/v?pivotInstanceGuid=%s"
            )),

    CREATE_UPDATES
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "updates/api/Updates/CreateUpdate",
                    PRODCDPV2, "updates/api/Updates/CreateUpdate"
            )),

    DELETE_ROWS_IN_DICTIONARY
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "engine/api/PivotInstance/DeleteAndHideRows?pivotInstanceGuid=%s",
                    PRODCDPV2, "engine/api/PivotInstance/DeleteAndHideRows?pivotInstanceGuid=%s"
            )),

    GET_PARAMETRS
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "engine/api/Pivot/GetParameters?pivotId=%s",
                    PRODCDPV2, "engine/api/Pivot/GetParameters?pivotId=%s"
            )),

    GET_DICTIONARY_MODEL
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "dictionaries/api/DictionaryModel/GetDictionaryAttributeDetailes?dictionaryId=%s",
                    PRODCDPV2, "dictionaries/api/DictionaryModel/GetDictionaryAttributeDetailes?dictionaryId=%s"
            )),


    GET_MODEL_PARAMETRS
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "engine/api/Pivot/GetModelParameters",
                    PRODCDPV2, "engine/api/Pivot/GetModelParameters"
            )),

    CREATE_USER
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "subjects/api/Users/CreateUser",
                    PRODCDPV2, "subjects/api/Users/CreateUser"
            )),

    DELETE_USER
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "subjects/api/Users/DeleteUser?userId=%s",
                    PRODCDPV2, "subjects/api/Users/DeleteUser?userId=%s"
            )),

    GET_USER_BY_USER_NAME
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "subjects/api/Users/GetUserByUserName?userName=%s",
                    PRODCDPV2, "subjects/api/Users/GetUserByUserName?userName=%s"
            )),

    GET_USER_BY_ID
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "subjects/api/Users/GetUserById?userId=%s",
                    PRODCDPV2, "subjects/api/Users/GetUserById?userId=%s"
            )),

    DELETE_ROLES_FROM_USER
            (Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "subjects/api/RoleMappings/DeleteRolesFromUser?userId=%s",
                    PRODCDPV2, "subjects/api/RoleMappings/DeleteRolesFromUser?userId=%s"
            )),

    ADD_FILE(
            Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "filestorage/api/File/AddFile/%s/%s",
                    PRODCDPV2, "filestorage/api/File/AddFile/%s/%s"
            ),
            "Добавление файла."
    ),

    ADD_FILE_WITH_ID_NEW(
            Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "filestorage/api/File/AddFileWithId/%s/%s/%s",
                    PRODCDPV2, "filestorage/api/File/AddFileWithId/%s/%s/%s"
            ),
            "Добавление файла с заданием его идентификатора явно снаружи."
    ),

    ADD_FILE_WITH_DEFAULT_STORAGE_TYPE(
            Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "filestorage/api/File/AddFileWithDefaultStorageType/%s",
                    PRODCDPV2, "filestorage/api/File/AddFileWithDefaultStorageType/%s"
            ),
            "Добавление файла с дефолтным типом файлового хранилища."
    ),

    ADD_FILE_WITH_ID_WITH_DEFAULT_STORAGE_TYPE(
            Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "filestorage/api/File/AddFileWithIdWithDefaultStorageType/%s/%s",
                    PRODCDPV2, "filestorage/api/File/AddFileWithIdWithDefaultStorageType/%s/%s"
            ),
            "Добавление файла с заданием его идентификатора явно снаружи с дефолтным типом файлового хранилища."
    ),

    DELETE_FILE_FROM_FILESTORE(Map.of(
            STAGE, "stage/values/%s",
            PREPROD, "preprod/values/%s",
            PROD, "prod/values/%s",
            PREPRODCDPV2, "filestorage/api/File/%s",
            PRODCDPV2, "filestorage/api/File/%s"
    ),
            "Удаление файла из filestore."
    ),

    UPDATE_FILE(
            Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "filestorage/api/File/%s",
                    PRODCDPV2, "filestorage/api/File/%s"
            ),
            "Обновление файла."
    ),

    GET_FILE_AS_BASE64(
            Map.of(
            STAGE, "app/cdpmain/navigator/#/home",
            PREPROD, "app/cdpmain/navigator/#/home",
            PROD, "app/cdpmain/navigator/#/home",
            PREPRODCDPV2, "filestorage/api/File/GetFileAsBase64?fileId=%s",
            PRODCDPV2, "filestorage/api/File/GetFileAsBase64?fileId=%s"
    ),
            "Получить файла в виде base64 строки."
                    ),

    GET_FILE(
            Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "filestorage/api/File/%s",
                    PRODCDPV2, "filestorage/api/File/%s"
            ),
            "Получить файл."
    ),

    GET_DEFAULT_STORAGE_TYPE(
            Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "filestorage/api/File/GetDefaultStorageType",
                    PRODCDPV2, "filestorage/api/File/GetDefaultStorageType"
            ),
            "Получить файл из хранилища по умолчанию."
    ),

    CREATE_TUS_UPLOAD(
            Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "filestorage/tus",
                    PRODCDPV2, "filestorage/tus"
            ),
            "Создать TUS-загрузку."
    ),

    ADD_FILE_WITH_TUS_WITH_DEFAULT_STORAGE_TYPE(
            Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "filestorage/api/File/AddFileWithTusWithDefaultStorageType",
                    PRODCDPV2, "filestorage/api/File/AddFileWithTusWithDefaultStorageType"
            ),
            "Добавить TUS-файл в файловое хранилище по умолчанию."
    ),

    GET_UPLOAD_STATUS(
            Map.of(
                    STAGE, "app/cdpmain/navigator/#/home",
                    PREPROD, "app/cdpmain/navigator/#/home",
                    PROD, "app/cdpmain/navigator/#/home",
                    PREPRODCDPV2, "filestorage/api/File/GetUploadStatus?fileGuid=%s",
                    PRODCDPV2, "filestorage/api/File/GetUploadStatus?fileGuid=%s"
            ),
            "Получить статус TUS-загрузки."
    );



    private final Map<Environment, String> urlsByEnv;
    private final String description;

    ConstructorFormEndpoint(Map<Environment, String> urlsByEnv) {
        this(urlsByEnv, null);
    }

    ConstructorFormEndpoint(Map<Environment, String> urlsByEnv, String description) {
        this.urlsByEnv = urlsByEnv;
        this.description = description;
    }

    @Nullable
    public String getDescription() {
        return description;
    }

    /**
     * Возвращает URL без подстановки
     */
    public String getUrl() {
        Environment env = EnvironmentHelper.getCurrentEnvironment();
        return Optional.ofNullable(urlsByEnv.get(env))
                .orElseThrow(() ->
                        new IllegalStateException(
                                "URL не определён для окружения: " + env +
                                        " (endpoint: " + name() + ")"
                        )
                );
    }

    /**
     * Возвращает URL с подстановкой параметров
     *
     * @param params Позиционные параметры для String.format
     */
    public String getUrlWithParams(Object... params) {
        String urlTemplate = getUrl();
        if (params == null || params.length == 0) {
            return urlTemplate;
        }

        try {
            return String.format(urlTemplate, params);
        } catch (IllegalFormatException e) {
            throw new IllegalArgumentException(
                    "Ошибка форматирования URL для endpoint " + name() +
                            ". Проверьте количество параметров: " + urlTemplate,
                    e
            );
        }
    }
}
