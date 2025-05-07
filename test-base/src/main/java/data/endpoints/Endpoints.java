package data.endpoints;

import lombok.Getter;

@Getter
public enum Endpoints {


    AUTH_ENDPOINT( "app/sys/auth/user"),
    RECEIVING_INCOMING_PSO_MESSAGES( "app/sys/erknm/bus/message/{messageId}/{messageType}"),
    GET_GROUPS_FROM_LDAP("mdm/api/v1/openldap/userGroups"),
    MQETPMV_ENDPOINT( "app/sys/mqetpmv/message/send"),
    MSGLOG_ENDPOINT( "app/sys/msglog"),
    NAVIGATOR_DIRECTORY_AVAILABILITY( "mdm/api/v2/dictionary/dto/Navigator"),
    SEARCH_CORES_TYPE_ENDPOINT( "app/sys/search/v1/solr/admin/coresAndTypes"),
    SG_ACTUATOR_INFO( "/sg/actuator/info/"),
    HEALTH_CONTROLLER_LIVENESS( "app/sys/bus/health/liveness/"),
    METRICS_CONTROLLER_METRICS( "app/sys/bus/metrics"),
    BATCH_IMPORT_DICTIONARY( "app/sys/mdm/api/v2/nsi/dict/import/batch?ignoreErrors(false"),
    IDP_REG_FIRST_LOGIN_FLOW( "app/sys/idp-reg/api/v1/is-first-login-flow/"),
    MSGLOG_EVENT_FIND_EVENTS( "app/sys/msglog/event/findEvents/");

    private final String url;

    Endpoints(String url) {
        this.url = url;
    }
}
