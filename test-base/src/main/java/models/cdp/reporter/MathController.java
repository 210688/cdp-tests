package models.cdp.reporter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class MathController {

    @JsonProperty("negative")
    private Boolean negative;

    @JsonProperty("integralPart")
    private String integralPart;

    @JsonProperty("fractionalPart")
    private String fractionalPart;
}