package models.cdp.filestore.sign.infoForSign;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class SignInfosItem{

    @JsonProperty("serialNumber")
    private String serialNumber;

    @JsonProperty("signId")
    private String signId;

    @JsonProperty("version")
    private Integer version;

    @JsonProperty("issuer")
    private Issuer issuer;
}