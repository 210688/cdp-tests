package models.cdp.rnip.rnipCharge;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class Charge {

    @JsonProperty("Payer")
    private Payer payer;

    @JsonProperty("supplierBillID")
    private String supplierBillID;

    @JsonProperty("ChangeStatus")
    private ChangeStatus changeStatus;

    @JsonProperty("serviceCode")
    private String serviceCode;

    @JsonProperty("purpose")
    private String purpose;

    @JsonProperty("documentStatusDate")
    private String documentStatusDate;

    @JsonProperty("billDate")
    private String billDate;

    @JsonProperty("totalAmount")
    private Integer totalAmount;

    @JsonProperty("BudgetIndex")
    private BudgetIndex budgetIndex;

    @JsonProperty("validUntil")
    private String validUntil;

    @JsonProperty("documentId")
    private String documentId;

    @JsonProperty("documentStatus")
    private String documentStatus;

    @JsonProperty("serviceId")
    private String serviceId;

    @JsonProperty("busRequest")
    private BusRequest busRequest;

    @JsonProperty("sourceCode")
    private String sourceCode;
}