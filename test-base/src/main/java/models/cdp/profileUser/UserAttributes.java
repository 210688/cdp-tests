package models.cdp.profileUser;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class UserAttributes {

    @JsonProperty("dn")
    private String dn;
    @JsonProperty("uid")
    private String uid;
    @JsonProperty("displayName")
    private String displayName;
    @JsonProperty("accountName")
    private String accountName;
    @JsonProperty("name")
    private String name;
    @JsonProperty("departmentFullName")
    private String departmentFullName;
    @JsonProperty("cn")
    private String cn;
    @JsonProperty("sn")
    private String sn;
    @JsonProperty("givenName")
    private String givenName;
    @JsonProperty("orgDn")
    private String orgDn;
    @JsonProperty("title")
    private String title;
    @JsonProperty("snils")
    private String snils;
    @JsonProperty("mail")
    private String mail;
    @JsonProperty("login")
    private String login;
    @JsonProperty("fio")
    private String fio;
    @JsonProperty("telephoneNumber")
    private String telephoneNumber;
    @JsonProperty("organization")
    private String organization;
    @JsonProperty("lock")
    private boolean lock;
    @JsonProperty("lockDescription")
    private String lockDescription;
    @JsonProperty("lockCode")
    private String lockCode;
    @JsonProperty("departmentCode")
    private String departmentCode;
    @JsonProperty("groups")
    private String[] groups;
    @JsonProperty("deleted")
    private boolean  deleted;
    @JsonProperty("fullDn")
    private String fullDn;
    @JsonProperty("lockString")
    private String lockString;


    public UserAttributes setLogin(String login) {
        this.login = login;
        return this;
    }

    public UserAttributes setFio(String fio) {
        this.fio = fio;
        return this;
    }

    public UserAttributes setSnils(String snils) {
        this.snils = snils;
        return this;
    }

    public UserAttributes setTitle(String title) {
        this.title = title;
        return this;
    }

    public UserAttributes setMail(String mail) {
        this.mail = mail;
        return this;
    }

    public UserAttributes setTelephoneNumber(String telephoneNumber) {
        this.telephoneNumber = telephoneNumber;
        return this;
    }

    public UserAttributes setDn(String dn) {
        this.dn = dn;
        return this;
    }
    public UserAttributes setGroups(String[] groups) {
        this.groups = groups;
        return this;
    }

    public UserAttributes setDisplayName(String displayName) {
        this.displayName = displayName;
        return this;
    }

    public UserAttributes setCn(String cn) {
        this.cn = cn;
        return this;
    }

    public UserAttributes setSn(String sn) {
        this.sn = sn;
        return this;
    }

    public UserAttributes setGivenName(String givenName) {
        this.givenName = givenName;
        return this;
    }


    public UserAttributes setUid(String uid) {
        this.uid = uid;
        return this;
    }

    public UserAttributes setLockCode(String lockCode) {
        this.lockCode = lockCode;
        return this;
    }

    public UserAttributes setLock(Boolean lock) {
        this.lock = lock;
        return this;
    }

    public UserAttributes setOrgDn(String orgDn) {
        this.orgDn = orgDn;
        return this;
    }
}
