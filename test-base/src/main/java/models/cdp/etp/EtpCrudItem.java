package models.cdp.etp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.qameta.allure.internal.shadowed.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class EtpCrudItem {

    @JsonProperty("etpCrud")
    private List<EtpCrudItem> etpCrud;
    @JsonProperty("op")
    private String op;

    @JsonProperty("path")
    private String path;
    @JsonProperty("value")
    private String value;


    public EtpCrudItem setOp(String op) {
        this.op = op;
        return this;
    }

    public EtpCrudItem setPath(String path) {
        this.path = path;
        return this;
    }

    public EtpCrudItem setValue(String value) {
        this.value = value;
        return this;
    }
}
