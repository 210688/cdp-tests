package models.cdp.rnip.chargeCreate;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ChangeStatus {

    @JsonProperty("meaning")
    private String meaning;

    public String getMeaning() {
        return meaning;
    }
}