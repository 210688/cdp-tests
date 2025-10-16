package models.constructorForm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class SourceResponse{

    @JsonProperty("objectVersion")
    private Integer objectVersion;

    @JsonProperty("options")
    private Object options;

    @JsonProperty("cardSourceId")
    private Object cardSourceId;

    public SourceResponse setObjectVersion(Integer objectVersion) {
        this.objectVersion = objectVersion;
        return this;
    }

    public SourceResponse setOptions(Object options) {
        this.options = options;
        return this;
    }

    public SourceResponse setCardSourceId(Object cardSourceId) {
        this.cardSourceId = cardSourceId;
        return this;
    }
}