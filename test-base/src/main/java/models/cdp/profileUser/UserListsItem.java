package models.cdp.profileUser;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserListsItem(

        @JsonProperty("mail") String mail,
        @JsonProperty("organization") String organization,
        @JsonProperty("login") String login,
        @JsonProperty("fio") String fio

) {
}