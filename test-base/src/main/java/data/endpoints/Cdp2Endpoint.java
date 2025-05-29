package data.endpoints;

import lombok.Getter;

@Getter
public enum Cdp2Endpoint {
    GET_USER_LIST("subjects/api/RoleMappings/GetUsersForRole?roleName(%s"),
    GET_ALL_ROLES("subjects/api/Roles/GetRoles"),
    ADD_ELEMENT_DICTIONARY("app/cdpmain/dictionaries/v1/%d/values" ),
    FORM_ADDING_GU("/app/#/forms/FORM_ADDIDNG_GU");



    private final String url;

    Cdp2Endpoint(String url) {
        this.url = url;
    }

    public String getUrlNewValue(String newValue) {
        return String.format(url, newValue);
    }
}
