package models.cdp.rnip.rnipPayment;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Payment {

    @JsonProperty("ChangeStatus")
    private ChangeStatus changeStatus;

    @JsonProperty("sourceCode")
    private String sourceCode;

    @JsonProperty("amount")
    private String amount;

    @JsonProperty("chargeId")
    private String chargeId;

    @JsonProperty("paymentId")
    private String paymentId;

    @JsonProperty("chargeUIN")
    private String chargeUIN;

    @JsonProperty("documentId")
    private String documentId;

    @JsonProperty("PaymentOrg")
    private PaymentOrg paymentOrg;

    @JsonProperty("AccDoc")
    private AccDoc accDoc;

    @JsonProperty("paymentDate")
    private String paymentDate;

    @JsonProperty("timestamp")
    private String timestamp;

    public ChangeStatus getChangeStatus() {
        return changeStatus;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public String getAmount() {
        return amount;
    }

    public String getChargeId() {
        return chargeId;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getChargeUIN() {
        return chargeUIN;
    }

    public String getDocumentId() {
        return documentId;
    }

    public PaymentOrg getPaymentOrg() {
        return paymentOrg;
    }

    public AccDoc getAccDoc() {
        return accDoc;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public String getTimestamp() {
        return timestamp;
    }
}