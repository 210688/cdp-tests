package models.cdp.rnip.rnipPayment;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AccDoc {

    @JsonProperty("accDocDate")
    private String accDocDate;

    public String getAccDocDate() {
        return accDocDate;
    }
}