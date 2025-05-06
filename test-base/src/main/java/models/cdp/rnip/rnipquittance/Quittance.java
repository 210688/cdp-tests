package models.cdp.rnip.rnipquittance;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Quittance {

    @JsonProperty("documentId")
    private String documentId;

    @JsonProperty("chargeId")
    private String chargeId;

    @JsonProperty("quittanceType")
    private String quittanceType;

    @JsonProperty("reconcileId")
    private String reconcileId;

    @JsonProperty("documentStatus")
    private String documentStatus;

    @JsonProperty("documentStatusDate")
    private String documentStatusDate;

    @JsonProperty("supplierBillID")
    private String supplierBillID;

    @JsonProperty("totalAmount")
    private long totalAmount; // Измените тип на long, если это целое число

    @JsonProperty("creationDate")
    private String creationDate;

    @JsonProperty("billStatus")
    private String billStatus;

    @JsonProperty("balance")
    private long balance; // Измените тип на long, если это целое число

    @JsonProperty("paymentId")
    private String paymentId;

    @JsonProperty("amountPayment")
    private long amountPayment; // Измените тип на long, если это целое число

    @JsonProperty("isRevoked")
    private boolean isRevoked;

    // Геттеры и сеттеры для всех полей

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public String getChargeId() {
        return chargeId;
    }

    public void setChargeId(String chargeId) {
        this.chargeId = chargeId;
    }

    public String getQuittanceType() {
        return quittanceType;
    }

    public void setQuittanceType(String quittanceType) {
        this.quittanceType = quittanceType;
    }

    public String getReconcileId() {
        return reconcileId;
    }

    public void setReconcileId(String reconcileId) {
        this.reconcileId = reconcileId;
    }

    public String getDocumentStatus() {
        return documentStatus;
    }

    public void setDocumentStatus(String documentStatus) {
        this.documentStatus = documentStatus;
    }

    public String getDocumentStatusDate() {
        return documentStatusDate;
    }

    public void setDocumentStatusDate(String documentStatusDate) {
        this.documentStatusDate = documentStatusDate;
    }

    public String getSupplierBillID() {
        return supplierBillID;
    }

    public void setSupplierBillID(String supplierBillID) {
        this.supplierBillID = supplierBillID;
    }

    public long getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(long totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(String creationDate) {
        this.creationDate = creationDate;
    }

    public String getBillStatus() {
        return billStatus;
    }

    public void setBillStatus(String billStatus) {
        this.billStatus = billStatus;
    }

    public long getBalance() {
        return balance;
    }

    public void setBalance(long balance) {
        this.balance = balance;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public long getAmountPayment() {
        return amountPayment;
    }

    public void setAmountPayment(long amountPayment) {
        this.amountPayment = amountPayment;
    }

    public boolean isRevoked() {
        return isRevoked;
    }

    public void setRevoked(boolean revoked) {
        isRevoked = revoked;
    }
}