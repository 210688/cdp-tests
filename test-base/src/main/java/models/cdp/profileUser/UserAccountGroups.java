
package models.cdp.profileUser;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserAccountGroups {

    @JsonProperty("lockDescription")
    private String lockDescription;
    @JsonProperty("dn")
    private String dn;
    @JsonProperty("cn")
    private String cn;
    @JsonProperty("lockCode")
    private String lockCode;
    @JsonProperty("displayName")
    private String displayName;
    @JsonProperty("uid")
    private String uid;
    @JsonProperty("lock")
    private Boolean lock;
    @JsonProperty("groups")
    private UserGroups[] groups;

    public UserAccountGroups setCn(String cn) {
        this.cn = cn;
        return this;
    }

    public UserAccountGroups setLockDescription(String lockDescription) {
        this.lockDescription = lockDescription;
        return this;
    }

    public UserAccountGroups setDn(String dn) {
        this.dn = dn;
        return this;
    }

    public UserAccountGroups setLockCode(String lockCode) {
        this.lockCode = lockCode;
        return this;
    }

    public UserAccountGroups setDisplayName(String displayName) {
        this.displayName = displayName;
        return this;
    }

    public UserAccountGroups setUid(String uid) {
        this.uid = uid;
        return this;
    }

    public UserAccountGroups setLock(Boolean lock) {
        this.lock = lock;
        return this;
    }

    public UserAccountGroups setGroups(UserGroups[] groups) {
        this.groups = groups;
        return this;
    }
}
