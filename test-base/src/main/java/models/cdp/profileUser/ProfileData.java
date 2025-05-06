package models.cdp.profileUser;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class ProfileData {

    String dn;
    String uid;
    String displayName;
    String cn;
    String sn;
    String givenName;
    String orgDn;
    String title;
    String snils;
    String mail;
    String login;
    String fio;
    String telephoneNumber;
    Boolean lock;
    String organization;

    public ProfileData setLogin(String login) {
        this.login = login;
        return this;
    }

    public ProfileData setFio(String fio) {
        this.fio = fio;
        return this;
    }

    public ProfileData setSnils(String snils) {
        this.snils = snils;
        return this;
    }

    public ProfileData setTitle(String title) {
        this.title = title;
        return this;
    }

    public ProfileData setMail(String mail) {
        this.mail = mail;
        return this;
    }

    public ProfileData setTelephoneNumber(String telephoneNumber) {
        this.telephoneNumber = telephoneNumber;
        return this;
    }

    public ProfileData setDn(String dn) {
        this.dn = dn;
        return this;
    }

    public ProfileData setDisplayName(String displayName) {
        this.displayName = displayName;
        return this;
    }

    public ProfileData setCn(String cn) {
        this.cn = cn;
        return this;
    }

    public ProfileData setSn(String sn) {
        this.sn = sn;
        return this;
    }

    public ProfileData setGivenName(String givenName) {
        this.givenName = givenName;
        return this;
    }


    public ProfileData setUid(String uid) {
        this.uid = uid;
        return this;
    }

    public ProfileData setLock(Boolean lock) {
        this.lock = lock;
        return this;
    }

    public ProfileData setOrgDn(String orgDn) {
        this.orgDn = orgDn;
        return this;
    }
}
