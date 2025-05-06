package models.cdp.orgprofile;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrgprofileAtribut {
    @JsonProperty("orgprofile")
    private OrgprofileUpdate orgprofile;
    @JsonProperty("id")
    private String id;

    public OrgprofileAtribut setId(String id) {
        this.id = id;
        return this;
    }

    public OrgprofileAtribut setOrgprofile(OrgprofileUpdate orgprofile) {
        this.orgprofile = orgprofile;
        return this;
    }
}