package models.constructorForm.filter;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import models.cdp.addresses.AddressesModel;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class ValueParametersItem{

    @JsonProperty("isEmptyValuePossible")
    private Boolean isEmptyValuePossible;

    @JsonProperty("id")
    private Integer id;

    @JsonProperty("value")
    private List<String> value;

    @JsonProperty("discriminator")
    private String discriminator;

    public Boolean getEmptyValuePossible() {
        return isEmptyValuePossible;
    }

    public ValueParametersItem setEmptyValuePossible(Boolean emptyValuePossible) {
        this.isEmptyValuePossible = emptyValuePossible;
        return this;
    }

    public ValueParametersItem setId(Integer id) {
        this.id = id;
        return this;
    }

    public ValueParametersItem setValue(List<String> value) {
        this.value = value;
        return this;
    }

    public ValueParametersItem setDiscriminator(String discriminator) {
        this.discriminator = discriminator;
        return this;
    }
}
