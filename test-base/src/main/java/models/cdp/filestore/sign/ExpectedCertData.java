package models.cdp.filestore.sign;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class ExpectedCertData {
    private String certSerialNumber;
    private String certThumbprint;
    private String certSignatureAlgorithm;
    private String certValidTo;
    private String certSubject;
    private String certIssuer;

    public ExpectedCertData setCertSerialNumber(String certSerialNumber) {
        this.certSerialNumber = certSerialNumber;
        return this;
    }

    public ExpectedCertData setCertThumbprint(String certThumbprint) {
        this.certThumbprint = certThumbprint;
        return this;
    }

    public ExpectedCertData setCertSignatureAlgorithm(String certSignatureAlgorithm) {
        this.certSignatureAlgorithm = certSignatureAlgorithm;
        return this;
    }

    public ExpectedCertData setCertValidTo(String certValidTo) {
        this.certValidTo = certValidTo;
        return this;
    }

    public ExpectedCertData setCertSubject(String certSubject) {
        this.certSubject = certSubject;
        return this;
    }

    public ExpectedCertData setCertIssuer(String certIssuer) {
        this.certIssuer = certIssuer;
        return this;
    }
}
