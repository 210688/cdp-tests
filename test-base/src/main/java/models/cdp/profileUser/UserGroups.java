package models.cdp.profileUser;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserGroups {

    @JsonProperty("cn")
    private String cn;
    @JsonProperty("description")
    private Object description;
    @JsonProperty("dn")
    private String dn;

    public UserGroups setCn(String cn) {
        this.cn = cn;
        return this;
    }

    public UserGroups setDescription(Object description) {
        this.description = description;
        return this;
    }

    public UserGroups setDn(String dn) {
        this.dn = dn;
        return this;
    }
}