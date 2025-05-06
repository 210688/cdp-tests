package models.cdp.filestore.sign;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class Issuer {

    private String originDn;
    private String commonName;
    private String organization;
    private String email;
    private Boolean validDate;
    private String fio;
}
