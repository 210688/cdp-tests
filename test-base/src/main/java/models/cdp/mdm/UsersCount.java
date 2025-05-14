package models.cdp.mdm;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record UsersCount(

        @JsonProperty("UsersCount")
        List<UsersCountItem> usersCount
) {
}