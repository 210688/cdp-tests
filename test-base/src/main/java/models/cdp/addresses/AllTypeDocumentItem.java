package models.cdp.addresses;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class AllTypeDocumentItem{

    @JsonProperty("virtual")
    private Boolean virtual;

    @JsonProperty("code")
    private String code;

    @JsonProperty("rootNodeClass")
    private String rootNodeClass;

    @JsonProperty("name")
    private String name;

    @JsonProperty("typeClass")
    private String typeClass;

    @JsonProperty("schemaName")
    private String schemaName;
}