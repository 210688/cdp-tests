package models.constructorForm.update;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"$type", "conditionType", "value", "attribute"})
public class Filter{

    private String conditionType;

    @JsonProperty("attribute")
    private Attribute attribute;

    private Object value;

    @JsonProperty("$type")
    private String type;
}

