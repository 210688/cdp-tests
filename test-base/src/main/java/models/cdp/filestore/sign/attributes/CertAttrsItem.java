package models.cdp.filestore.sign.attributes;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class CertAttrsItem{

    @JsonProperty("certSerialNumber")
    private String certSerialNumber;

    @JsonProperty("certThumbprint")
    private String certThumbprint;

    @JsonProperty("certSignatureAlgorithm")
    private String certSignatureAlgorithm;

    @JsonProperty("certValidTo")
    private String certValidTo;

    @JsonProperty("certSubject")
    private String certSubject;

    @JsonProperty("certIssuer")
    private String certIssuer;

    @JsonProperty("signDate")
    private String signDate;

    @JsonProperty("signTimestampDate")
    private String signTimestampDate;

    public CertAttrsItem setCertSerialNumber(String certSerialNumber) {
        this.certSerialNumber = certSerialNumber;
        return this;
    }

    public CertAttrsItem setCertThumbprint(String certThumbprint) {
        this.certThumbprint = certThumbprint;
        return this;
    }

    public CertAttrsItem setCertSignatureAlgorithm(String certSignatureAlgorithm) {
        this.certSignatureAlgorithm = certSignatureAlgorithm;
        return this;
    }

    public CertAttrsItem setCertValidTo(String certValidTo) {
        this.certValidTo = certValidTo;
        return this;
    }

    public CertAttrsItem setCertSubject(String certSubject) {
        this.certSubject = certSubject;
        return this;
    }

    public CertAttrsItem setCertIssuer(String certIssuer) {
        this.certIssuer = certIssuer;
        return this;
    }

    public CertAttrsItem setSignDate(String signDate) {
        this.signDate = signDate;
        return this;
    }

    public CertAttrsItem setSignTimestampDate(String signTimestampDate) {
        this.signTimestampDate = signTimestampDate;
        return this;
    }
}