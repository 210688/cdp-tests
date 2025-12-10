package models.constructorForm.filter;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class ApplyFilterResponse{

    @JsonProperty("valueParameters")
    private List<ValueParametersItem> valueParameters;

    public ApplyFilterResponse setValueParameters(List<ValueParametersItem> valueParameters) {
        this.valueParameters = valueParameters;
        return this;
    }
}