package models.cdp.profileUser;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class User {

    @JsonProperty("userGroups")
    private List<String> userGroups;
}