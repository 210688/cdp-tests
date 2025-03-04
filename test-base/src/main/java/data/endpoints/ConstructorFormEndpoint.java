package data.endpoints;

import lombok.Getter;

@Getter
public enum ConstructorFormEndpoint {
    ADD_ELEMENT_DICTIONARY("app/cdpmain/dictionaries/v1/%d/values" ),
    DELETE_FOLDER_ENDPOINT("app/cdpmain/repository/api/MetaObjects/"),
    DELETE_ELEMENT_DICTIONARY("app/cdpmain/dictionaries/v1/%d/values"),
    LCS_ENDPOINT("app/cdpmain/repository/api/MetaObjects"),
    USER_INFO_ENDPOINT("app/cdpmain/ecp-subjects/api/Authorization/UserInfo");

    private final String url;

    ConstructorFormEndpoint(String url) {
        this.url = url;
    }

    public String getUrlNewValue(int newValue) {
        return String.format(url, newValue);
    }
}
