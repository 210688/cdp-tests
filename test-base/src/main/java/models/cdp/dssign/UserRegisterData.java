package models.cdp.dssign;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserRegisterData {

    @JsonProperty("dssProviderId")
    private Integer dssProviderId;

    @JsonProperty("dssUsername")
    private String dssUsername;

    @JsonProperty("username")
    private String username;

    public UserRegisterData setDssProviderId(Integer dssProviderId) {
        this.dssProviderId = dssProviderId;
        return this;
    }

    public UserRegisterData setDssUsername(String dssUsername) {
        this.dssUsername = dssUsername;
        return this;
    }

    public UserRegisterData setUsername(String username) {
        this.username = username;
        return this;
    }
}