package models.cdp.rnip.rnipPayment;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PaymentResponse {

    @JsonProperty("payment")
    private Payment payment;

    @JsonProperty("id")
    private String id;

    public Payment getPayment() {
        return payment;
    }

    public String getId() {
        return id;
    }
}