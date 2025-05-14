package models.cdp.filestore.sign.attributes;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class Attrs{

    @JsonProperty("certAttrs")
    private List<CertAttrsItem> certAttrs;

    public Attrs setCertAttrs(List<CertAttrsItem> certAttrs) {
        this.certAttrs = certAttrs;
        return this;
    }
}