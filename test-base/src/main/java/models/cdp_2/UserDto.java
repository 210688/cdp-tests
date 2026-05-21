package models.cdp_2;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserDto {
    @JsonProperty("firstName")
    private String firstName;

    @JsonProperty("lastName")
    private String lastName;

    @JsonProperty("phoneNumber")
    private Object phoneNumber;

    @JsonProperty("displayName")
    private String displayName;

    @JsonProperty("roles")
    private List<String> roles;

    @JsonProperty("isEnabled")
    private Boolean isEnabled;

    @JsonProperty("id")
    private String id;

    @JsonProperty("userName")
    private String userName;

    @JsonProperty("locale")
    private Object locale;

    @JsonProperty("email")
    private String email;

    @JsonProperty("discriminator")
    private String discriminator;

    public UserDto setRoles(List<String> roles) {
        this.roles = roles;
        return this;
    }
}
