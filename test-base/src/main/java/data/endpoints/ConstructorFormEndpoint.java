package data.endpoints;

import lombok.Getter;

@Getter
public enum ConstructorFormEndpoint {
    LCS_ENDPOINT("app/cdpmain/repository/api/MetaObjects"),
    DELETE_FOLDER_ENDPOINT("app/cdpmain/repository/api/MetaObjects/"),
    USER_INFO_ENDPOINT("app/cdpmain/ecp-subjects/api/Authorization/UserInfo"),
    ADD_ELEMENT_DICTIONARY("app/cdpmain/dictionaries/v1/%d/values" );


    private final String url;

    ConstructorFormEndpoint(String url) {
        this.url = url;
    }

    public String getUrlNewValue(int newValue) {
        return String.format(url, newValue);
    }
}
