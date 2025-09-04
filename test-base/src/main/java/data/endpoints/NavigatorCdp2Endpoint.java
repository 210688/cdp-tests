package data.endpoints;

import lombok.Getter;

@Getter
public enum NavigatorCdp2Endpoint {
    DICT_GU("/dictionaries/v1/163/values?attributes=NAME"),
    DICT_GF("/dictionaries/v1/164/values?attributes=NAME"),
    DICT_BP_TASKS("/dictionaries/v1/168/values?attributes=Task_description"),
    DICT_BP_TASKS_Search("/dictionaries/v1/168/values?search=FromAutotest");

    private final String url;

    NavigatorCdp2Endpoint(String url) {
        this.url = url;
    }
}
