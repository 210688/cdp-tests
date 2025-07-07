package data.endpoints;

import lombok.Getter;

import static java.lang.String.format;

@Getter
public enum ConstructorFormEndpoint {
    DELETE_FOLDER_ENDPOINT("app/cdpmain/repository/api/MetaObjects/"),
    DICTIONARY_ENDPOINT("app/cdpmain/dictionaries/v1/%d/values"),
    DOWNLOAD_FILE_ENDPOINT("app/cdpmain/filestorage/api/File"),
    GET_ELEMENT_DICTIONARY("app/cdpmain/dictionaries/v1/%d/values" ),
    LCS_ENDPOINT("app/cdpmain/repository/api/MetaObjects"),
    USER_INFO_ENDPOINT("app/cdpmain/ecp-subjects/api/Authorization/UserInfo"),
    GET_USER_ROLES_ENDPOINT("app/cdpmain/ecp-subjects/api/Subjects/GetRoles"),
    OPEN_FROM_BUILDER_CDPMAIN("/app/cdpmain/navigator/#/home");

    private final String url;

    ConstructorFormEndpoint(String url) {
        this.url = url;
    }

    public String getUrlNewValue(int newValue) {
        return format(url, newValue);
    }
}
