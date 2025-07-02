package data.endpoints;

import lombok.Getter;

import static java.lang.String.format;

@Getter
public enum ConstructorFormEndpoint {
    DELETE_FOLDER_ENDPOINT("app/cdpmain/repository/api/MetaObjects/"),
    DICTIONARY_ENDPOINT("app/cdpmain/dictionaries/v1/%d/values"),
    GET_DICTIONARY_ELEMENT_ID("app/cdpmain/engine/api/Pivot/GetPivotInstanceWithOptions?id=%d"),
    DOWNLOAD_FILE_ENDPOINT("app/cdpmain/filestorage/api/File"),
    GET_ELEMENT_DICTIONARY("app/cdpmain/dictionaries/v1/%d/values" ),
    LCS_ENDPOINT("app/cdpmain/repository/api/MetaObjects"),
    USER_INFO_ENDPOINT("app/cdpmain/ecp-subjects/api/Authorization/UserInfo"),
    GET_USER_ROLES_ENDPOINT("app/cdpmain/ecp-subjects/api/Subjects/GetRoles");

    private final String url;

    ConstructorFormEndpoint(String url) {
        this.url = url;
    }

    public String getUrlNewValue(int newValue) {
        return format(url, newValue);
    }
}
