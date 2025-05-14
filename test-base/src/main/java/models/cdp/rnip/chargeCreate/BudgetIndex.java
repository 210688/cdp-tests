package models.cdp.rnip.chargeCreate;

import com.fasterxml.jackson.annotation.JsonProperty;

public class BudgetIndex {

    @JsonProperty("taxPeriod")
    private String taxPeriod;

    @JsonProperty("paytReason")
    private String paytReason;

    @JsonProperty("taxDocNumber")
    private String taxDocNumber;

    @JsonProperty("taxDocDate")
    private String taxDocDate;

    @JsonProperty("status")
    private String status;

    public String getTaxPeriod() {
        return taxPeriod;
    }

    public String getPaytReason() {
        return paytReason;
    }

    public String getTaxDocNumber() {
        return taxDocNumber;
    }

    public String getTaxDocDate() {
        return taxDocDate;
    }

    public String getStatus() {
        return status;
    }
}