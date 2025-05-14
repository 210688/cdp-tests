package models.cdp.rnip.rnipCharge;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class Payer {

    @JsonProperty("payerIdentifier")
    private String payerIdentifier;

    @JsonProperty("payerName")
    private String payerName;
}