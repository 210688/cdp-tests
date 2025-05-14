package models.cdp.rnip.rnipquittance;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ResponseQuittance {

    @JsonProperty("id")
    private String id;

    @JsonProperty("quittance")
    private Quittance quittance;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Quittance getQuittance() {
        return quittance;
    }

    public void setQuittance(Quittance quittance) {
        this.quittance = quittance;
    }
}