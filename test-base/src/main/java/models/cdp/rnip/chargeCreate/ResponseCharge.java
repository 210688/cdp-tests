package models.cdp.rnip.chargeCreate;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ResponseCharge {

    @JsonProperty("charge")
    private Charge charge;

    @JsonProperty("id")
    private String id;

    public Charge getCharge() {
        return charge;
    }

    public String getId() {
        return id;
    }
}