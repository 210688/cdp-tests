package data.endpoints;

import lombok.Getter;

@Getter
public enum SmevEndpoint {

    SMEV_ENDPOINT("smev/requestTypes/list?includeSchemas=false"),
    SMEV_REQUESTS_CREATE("smev/requests/create"),
    SMEV_BUS_MESSAGE("smev/bus/message"),
    SMEV_REQUESTS_FIND_PAGE("smev/requests/find/page"),
    SMEV_REQUESTS_TYPES("smev/requestTypes/"),
    SMEV_REQUESTS("smev/requests/"),

    SMEV_REQUESTS_ORG_PROFILES("smev/requests/orgProfiles/");



    private final String url;

    SmevEndpoint(String url) {
        this.url = url;
    }
}
