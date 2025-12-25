package models.constructorForm.userInfo;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserInfoDtoItem{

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
}