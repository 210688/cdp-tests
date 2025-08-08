package models.cdp.profileUser;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserPassword {
    private String login;
    private String password;

    public UserPassword setLogin(String login) {
        this.login = login;
        return this;
    }

    public UserPassword setPassword(String password) {
        this.password = password;
        return this;
    }
}
