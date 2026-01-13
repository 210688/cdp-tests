package data.endpoints;

import lombok.Getter;

@Getter
public enum SmevEndpoint {

    SMEV_ENDPOINT("smev/requestTypes/list?includeSchemas=false"),
    SMEV_REQUESTS_CREATE("smev/requests/create"),
    SMEV_BUS_MESSAGE("smev/bus/message"),
    SMEV_REQUESTS_FIND_PAGE("smev/requests/find/page"),
    SMEV_REQUESTS_TYPES("smev/requestTypes/"),
    SMEV_REQUESTS_TYPES_LIST("smev/requestTypes/"),
    SMEV_REQUESTS_ORG_PROFILES("smev/requests/orgProfiles/"),
    SMEV_REQUESTS_STATUS("smev/requests/"),
    SMEV_REQUEST_TYPES("smev/requestTypes/"),
    SMEV_MGETPMV_MESSAGE("smev/mqetpmv/message/ping?messageType="),
    SMEV_REQUESTS_FIND("smev/requests/find/"),
    SMEV_REQUESTS_TYPES_PARAMS_PARSE("smev/requestTypes/params/parse"),
    SMEV_REQUESTS_TYPES_XSD("smev/requestTypes/xsd/parseServiceProperties"),
    SMEV_REQUESTS("smev/requests/");




    private final String url;

    SmevEndpoint(String url) {
        this.url = url;
    }
}
