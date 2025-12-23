package data.endpoints;

import lombok.Getter;

import static java.lang.String.format;

@Getter
public enum DsssignEndpoint {

    DSSSIGN_API_V1_USER("app/sys/dsssign/api/v1/admin/user/"),
    DSSSIGN_API_V1_ADMIN("app/sys/dsssign/api/v1/admin/provider/"),
    DSSSIGN_API_V1_ADMIN_USER("app/sys/dsssign/api/v1/admin/user/"),
    DSSSIGN_API_V1_ADMIN_USER_ID("app/sys/dsssign/api/v1/admin/user/%s"),
    DSSSIGN_API_V1_ADMIN_SIGN_TRANSACTION("app/sys/dsssign/api/v1/admin/sign-transaction/"),
    DSSSIGN_API_V1_PROVIDER_STATUS("app/sys/dsssign/api/v1/provider"),
    DSSSIGN_API_V1_ADMIN_PROVIDER("app/sys/dsssign/api/v1/admin/provider"),
    DSSSIGN_API_V1_ADMIN_PROVIDER_ID("app/sys/dsssign/api/v1/admin/provider/"),
    DSSSIGN_API_V1_PROFILE("app/sys/dsssign/api/v1/profile/"),
    DSSSIGN_API_V1_ADMIN_USER_DELETE("app/sys/dsssign/api/v1/admin/user/%s"),
    DSSSIGN_ENDPOINT("app/sys/dsssign/");

    private final String url;

    DsssignEndpoint(String url) {
        this.url = url;
    }

    public String getUrlNewValue(String newValue) {
        return format(url, newValue);
    }
}
