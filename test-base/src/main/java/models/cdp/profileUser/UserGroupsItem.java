package models.cdp.profileUser;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UserGroupsItem {

    @JsonProperty("description")
    private Object description;

    @JsonProperty("dn")
    private String dn;

    @JsonProperty("cn")
    private String cn;

    @JsonProperty("orgDn")
    private Object orgDn;
}