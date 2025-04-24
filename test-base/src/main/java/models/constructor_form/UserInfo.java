package models.constructor_form;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;


@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserInfo{

    @JsonProperty("canChangeAllObjects")
    private Boolean canChangeAllObjects;

    @JsonProperty("canChangePermissions")
    private Boolean canChangePermissions;

    @JsonProperty("access")
    private List<String> access;

    @JsonProperty("userData")
    private UserData userData;

    @JsonProperty("isAllSeeing")
    private Boolean isAllSeeing;

    @JsonProperty("isAdmin")
    private Boolean isAdmin;

    @JsonProperty("allowUseUpdates")
    private Boolean allowUseUpdates;

    @JsonProperty("allowCreateInternalUsers")
    private Boolean allowCreateInternalUsers;

    @JsonProperty("claims")
    private Object claims;

    @JsonProperty("canCreateObjects")
    private Boolean canCreateObjects;

    @JsonProperty("canManageRights")
    private Boolean canManageRights;

    @JsonProperty("allowManageRoles")
    private Boolean allowManageRoles;

    @JsonProperty("isRestricted")
    private Boolean isRestricted;
}