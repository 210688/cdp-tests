package models.cdp.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ManagementDocument {

    @JsonProperty("documentId")
    private String documentId;

    @JsonProperty("documentNumber")
    private Integer documentNumber;

    public ManagementDocument setDocumentId(String documentId) {
        this.documentId = documentId;
        return this;
    }

    public ManagementDocument setDocumentNumber(Integer documentNumber) {
        this.documentNumber = documentNumber;
        return this;
    }
}
