package models.cdp.rnip.chargeCreate;

import com.fasterxml.jackson.annotation.JsonProperty;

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
    private int totalAmount;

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

    public Payer getPayer() {
        return payer;
    }

    public String getSupplierBillID() {
        return supplierBillID;
    }

    public ChangeStatus getChangeStatus() {
        return changeStatus;
    }

    public String getServiceCode() {
        return serviceCode;
    }

    public String getPurpose() {
        return purpose;
    }

    public String getDocumentStatusDate() {
        return documentStatusDate;
    }

    public String getBillDate() {
        return billDate;
    }

    public int getTotalAmount() {
        return totalAmount;
    }

    public BudgetIndex getBudgetIndex() {
        return budgetIndex;
    }

    public String getValidUntil() {
        return validUntil;
    }

    public String getDocumentId() {
        return documentId;
    }

    public String getDocumentStatus() {
        return documentStatus;
    }

    public String getServiceId() {
        return serviceId;
    }
}