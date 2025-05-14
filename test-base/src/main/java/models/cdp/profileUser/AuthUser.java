package models.cdp.profileUser;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AuthUser {

    @JsonProperty("accountName")
    private String accountName;

    @JsonProperty("displayName")
    private String displayName;
}