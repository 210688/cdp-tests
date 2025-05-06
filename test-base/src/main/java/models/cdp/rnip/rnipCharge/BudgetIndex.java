package models.cdp.rnip.rnipCharge;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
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
}