package models.cdp.reporter.pdf;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Builder
public class FontDefinition {

    @JsonProperty("color")
    private String color;

    @JsonProperty("size")
    private Integer size;

    @JsonProperty("style")
    private String style;

    @JsonProperty("family")
    private String family;
}