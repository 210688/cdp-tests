package models.cdp.filestore.reporter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Builder
public class FileAttrsItem {

    @JsonProperty("attrNameRu")
    private String attrNameRu;

    @JsonProperty("attrValues")
    private List<String> attrValues;

    @JsonProperty("attrName")
    private String attrName;
}