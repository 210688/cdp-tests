package models.cdp.account_verification;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MobileVerifyData {

    @JsonProperty("date")
    private Integer date;

    @JsonProperty("code")
    private String code;

    @JsonProperty("mobile")
    private String mobile;

    @JsonProperty("source")
    private String source;

    @JsonProperty("expiry")
    private Integer expiry;

    @JsonProperty("message")
    private String message;

    public Integer date() {
        return date;
    }

    public String code() {
        return code;
    }

    public String mobile() {
        return mobile;
    }

    public String source() {
        return source;
    }

    public Integer expiry() {
        return expiry;
    }

    public String message() {
        return message;
    }
}
