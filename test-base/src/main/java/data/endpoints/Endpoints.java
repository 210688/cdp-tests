package data.endpoints;

import lombok.Getter;

@Getter
public enum Endpoints {

    //MDM_ENDPOINT("mdm/api/v1/openldap/"),
    UNBLOCK_USER_ENDPOINT("mdm/api/v1/openldap/unblockAccount"),
    DICTIONARY_SETTINGS_ENDPOINT("mdm/api/v2/dictionary/dto/Settings"),
    DICTIONARY_NAVIGATOR_ENDPOINT("mdm/api/v2/dictionary/dto/checkDictionaryJson"),
    GROUP_ADD_ENDPOINT("mdm/api/v1/openldap/saveUserGroups"),
    CHECK_USER_GROUP("app/sys/mdm/api/v1/users/userGroups/"),
    AUTH_ENDPOINT("app/sys/auth/user"),
    BATCH_IMPORT_DICTIONARY("app/sys/mdm/api/v2/nsi/dict/import/batch?ignoreErrors=false"),
    IDP_REG_FIRST_LOGIN_FLOW("app/sys/idp-reg/api/v1/is-first-login-flow/"),
    IDP_REG_API_V1_ACQUIRE("app/sys/idp-reg/api/v1/acquire-profile/"),
    MQETPMV_ENDPOINT("app/sys/mqetpmv/message/send"),
    //BUS_ENDPOINT("app/sys/bus/v1/pubmessage/messageid/next"),
    SYNCBUS("app/sys/bus/v1/syncbus"),
    MSGLOG_ENDPOINT("app/sys/msglog"),
    HEALTH_CONTROLLER_LIVENESS("app/sys/bus/health/liveness/"),
    MSGLOG_EVENT_FIND_EVENTS("app/sys/msglog/event/findEvents/"),
    MSGLOG_EVENT_EVENT_ID("app/sys/msglog/event/"),
    MSGLOG_EVENT_CREATE("app/sys/msglog/event/create/"),
    METRICS_CONTROLLER_METRICS("app/sys/bus/metrics"),
    GET_LIST_OF_USERS_TO_GRANT_ACCESS_RIGHTS("app/sys/access/request/availableForTSUserList/"),

    SEARCH_DOCUMENTS_BY_BTI_NUMBER("app/sys/addresses/address/findByUnom/"),

    RECEIVING_DOCUMENT("app/sys/ched/async/"),

    RECEIVING_INCOMING_PSO_MESSAGES("app/sys/erknm/bus/message/{messageId}/{messageType}"),

    ACCEPTANCE_OF_PSU_STATUS_ACCORDING_TO_VERSION("app/sys/etp/status/upload/sys_StatusForPgu6.1/{messageId}"),

    CREATING_AN_ACCRUAL("rnip/charge/create"),

    GET_FILE_MODIFICATION_HISTORY("filestore/v2/files/allVersionHistory"),
    FILESTORE_GET_FILE("filestore/v2/files"),

    EXECUTIONG_A_REQUEST_WITHOUT_AUTHORIZATION("public/mdm/api/v1/dictionary/dto/UserRegistrationStatus"),
    FILESTORE_CREATE_COPY_OF_FILE("filestore/v2/files/duplicateFile/"),

    DOMAIN_AUTH_USER("auth/user"),
    BUS_V2_NONIFICATION_REGISTER("app/sys/bus/v2/notification/register"),

    REQUEST_AVAILLABLEFOR_TS_ROLES_LIST("app/sys/access/request/availableForTSRolesList/"),

    MAIL_CRUD_FETCH_ANY_DOCUMENT_TYPE_CODE_ID("app/sys/mail/crud/fetch/"),
    MQETPMV_MESSAGE_SEND("app/sys/mqetpmv/message/send"),
    SEARCH_V1_SOLR_COMMON("app/sys/search/v1/solr/common"),
    DSSSIGN_API_V1_ADMIN_SIGN_TRANSACTION_ID("app/sys/dsssign/api/v1/admin/sign-transaction/"),
    ORGPROFILE_CREATE_ORGPROFILE_BY_LDAP_USER_ORG("app/sys/orgprofile/orgprofile/createOrgprofileByLDAPUserOrg"),
    ERHNM_CRUD_COUNT("app/sys/erknm/crud/count/"),
    ERHNM_DOCUMENT_TYPES_ALL("app/sys/erknm/documentTypes/all/"),
    MAIL_DOCUMENT_TYPES("app/sys/mail/documentTypes/"),
    MAIL_DOCUMENT_TYPES_ALL("/app/sys/mail/documentTypes/all"),
    MAIL_CRUD_FIND_ID("/app/sys/mail/crud/fetch/"),
    MAIL_CRUD_FIND_COUNT("/app/sys/mail/crud/count/"),
    MAIL_CRUD_FETCH("app/sys/mail/crud/fetch/"),
    MAIL_CRUD_FIND("app/sys/mail/crud/find/"),
    SG_ACTUATOR_INFO("/sg/actuator/info/"),

    ERHNM_CRUD_FETCH_ID("app/sys/erknm/crud/fetch/");


    private final String url;

    Endpoints(String url) {
        this.url = url;
    }

}
