package models.cdp.etp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class EtpData {

    @JsonProperty("userMessages")
    private List<String> userMessages;
    @JsonProperty("systemCode")
    private String systemCode;
    @JsonProperty("message")
    private String message;
    @JsonProperty("etpProfile")
    private String etpProfile;

    public EtpData setSystemCode(String systemCode) {
        this.systemCode = systemCode;
        return this;
    }

    public EtpData setMessage(String message) {
        this.message = message;
        return this;
    }

    public EtpData setEtpProfile(String etpProfile) {
        this.etpProfile = etpProfile;
        return this;
    }
}