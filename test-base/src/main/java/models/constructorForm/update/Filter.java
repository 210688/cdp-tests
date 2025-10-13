package models.constructorForm.update;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Filter{

    private Map<String, Object> conditionType;

    @JsonProperty("attribute")
    private Attribute attribute;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Object value;

    @JsonProperty("$type")
    private String type;
}