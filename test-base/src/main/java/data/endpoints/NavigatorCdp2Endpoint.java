package data.endpoints;

import lombok.Getter;

@Getter
public enum NavigatorCdp2Endpoint {
    DICT_GU("/dictionaries/v1/163/values?attributes=NAME"),
    DICT_GF("/dictionaries/v1/164/values?attributes=NAME"),
    NEW_USER_LOGIN("/dictionaries/v1/164/values?attributes=NAME"),
    DICT_REG_USERS_STATES("/dictionaries/v1/463/values?attributes=NAME"),
    DICT_USERS_HELLOMESSAGE("/dictionaries/v1/7773/values?attributes=NAME"),
    DICT_NEW_USERS("/dictionaries/v1/7786/values?attributes=LOGIN");

    private final String url;

    NavigatorCdp2Endpoint(String url) {
        this.url = url;
    }
}
