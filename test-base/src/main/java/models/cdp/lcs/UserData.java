package models.cdp.lcs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserData {

    private String name;
    private String login;
    private String givenName;
    private String familyName;
    private String email;
    private String initials;
    private Object picture;
    private Object locale;
    private UserData data;

    public String getName() {
        return name;
    }

    public UserData setName(String name) {
        this.name = name;
        return this;
    }

    public String getLogin() {
        return login;
    }

    public UserData setLogin(String login) {
        this.login = login;
        return this;
    }

    public String getGivenName() {
        return givenName;
    }

    public UserData setGivenName(String givenName) {
        this.givenName = givenName;
        return this;
    }

    public String getFamilyName() {
        return familyName;
    }

    public UserData setFamilyName(String familyName) {
        this.familyName = familyName;
        return this;
    }

    public String getEmail() {
        return email;
    }

    public UserData setEmail(String email) {
        this.email = email;
        return this;
    }

    public String getInitials() {
        return initials;
    }

    public UserData setInitials(String initials) {
        this.initials = initials;
        return this;
    }

    public Object getPicture() {
        return picture;
    }

    public UserData setPicture(Object picture) {
        this.picture = picture;
        return this;
    }

    public Object getLocale() {
        return locale;
    }

    public UserData setLocale(Object locale) {
        this.locale = locale;
        return this;
    }

    public UserData getUserData() {
        return data;
    }
}
