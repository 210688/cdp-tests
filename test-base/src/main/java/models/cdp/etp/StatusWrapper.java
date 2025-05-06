package models.cdp.etp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class StatusWrapper {

    @JsonProperty("STATUS_FOR_PGU")
    private STATUSFORPGU  statusForPGU;

    public StatusWrapper(STATUSFORPGU statusForPGU) {
        this.statusForPGU = statusForPGU;
    }

    public void setStatusForPGU(STATUSFORPGU statusForPGU) {
        this.statusForPGU = statusForPGU;
    }

}
