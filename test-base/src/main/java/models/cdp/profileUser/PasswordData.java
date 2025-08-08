package models.cdp.profileUser;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PasswordData {

    @JsonProperty("changeAutorId")
    private Object changeAutorId;

    @JsonProperty("password")
    private String password;

    @JsonProperty("dn")
    private String dn;

    public PasswordData setChangeAutorId(Object changeAutorId) {
        this.changeAutorId = changeAutorId;
        return this;
    }

    public PasswordData setPassword(String password) {
        this.password = password;
        return this;
    }

    public PasswordData setDn(String dn) {
        this.dn = dn;
        return this;
    }
}