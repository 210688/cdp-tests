package models.cdp.profileUser;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class Principal {

    @JsonProperty("user")
    private User user;

    @JsonProperty("authorities")
    private List<AuthoritiesItem> authorities;
}