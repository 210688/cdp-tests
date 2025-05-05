package models.cdp.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
public class UserModelItem{

    @JsonProperty("firstName")
    private String firstName;

    @JsonProperty("lastName")
    private String lastName;

    @JsonProperty("phoneNumber")
    private Object phoneNumber;

    @JsonProperty("displayName")
    private String displayName;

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
}