package models.cdp.rnip.rnipPayment;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PaymentOrg {

    @JsonProperty("UFK")
    private String uFK;

    public String getUFK() {
        return uFK;
    }
}