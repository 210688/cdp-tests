package models.cdp.rnip.chargeCreate;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Payer {

    @JsonProperty("payerIdentifier")
    private String payerIdentifier;

    @JsonProperty("payerName")
    private String payerName;

    public String getPayerIdentifier() {
        return payerIdentifier;
    }

    public String getPayerName() {
        return payerName;
    }
}