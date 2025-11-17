package data.endpoints;

import lombok.Getter;

@Getter
public enum UserProfileEndpoint {

    USERPROFILE_LOG_BY_LOGIN("app/sys/userprofile/userprofile/logBylogin/"),
    USERPROFILE_ID("app/sys/userprofile/userprofile/"),
    USERPROFILE_CRUD_UPDATE_ID("app/sys/userprofile/crud/update/"),
    USERPROFILE_CRUD_FIND("app/sys/userprofile/crud/find/"),
    USERPROFILE_DOCUMENT_TYPES_ALL("app/sys/userprofile/documentTypes/all/"),
    USERPROFILE_DOCUMENT_TYPES_USERPROFILE("/app/sys/userprofile/documentTypes/USERPROFILE"),
    USERPROFILE_LOG_DOC_ID("app/sys/userprofile/log/"),
    USERPROFILE_CRUD_FETCH("app/sys/userprofile/crud/fetch/"),
    USERPROFILE_USERPROFILE_SEND_MAIL("app/sys/userprofile/userprofile/sendMail?"),
    USERPROFILE_BY_LOGIN("app/sys/userprofile/userprofile/bylogin/"),
    USERPROFILE_USERPROFILE_ID("app/sys/userprofile/userprofile/"),
    USERPROFILE_CRUD_COUNT("app/sys/userprofile/crud/count/"),
    USERPROFILE_LOG_ROW("app/sys/userprofile/log/row/"),
    GET_GROUPS_FROM_LDAP("mdm/api/v1/openldap/userGroups"),
    USERPROFILE_CRUD_PATCH_ID("app/sys/userprofile/crud/patch/");

    private final String url;

    UserProfileEndpoint(String url) {
        this.url = url;
    }
}
