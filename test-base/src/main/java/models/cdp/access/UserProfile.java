package models.cdp.access;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserProfile(

        @JsonProperty("UserProfile")
        List<UserProfileItem> userProfile
) {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UserProfileItem(
            @JsonProperty("login")
            String login,
            @JsonProperty("mail")
            String mail,
            @JsonProperty("organization")
            String organization,
            @JsonProperty("fio") String fio
    ) {
    }
}