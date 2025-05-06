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
public class Position {

    @JsonProperty("anchor")
    private String anchor;

    @JsonProperty("marginX")
    private Integer marginX;

    @JsonProperty("marginY")
    private Integer marginY;
}