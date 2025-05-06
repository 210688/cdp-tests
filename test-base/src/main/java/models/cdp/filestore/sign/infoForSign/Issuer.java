package models.cdp.filestore.sign.infoForSign;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class Issuer{

    @JsonProperty("commonName")
    private String commonName;

    @JsonProperty("originDn")
    private String originDn;

    @JsonProperty("validDate")
    private Boolean validDate;

    @JsonProperty("organization")
    private String organization;

    @JsonProperty("fio")
    private String fio;

    @JsonProperty("email")
    private String email;
}