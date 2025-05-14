package models.cdp.filestore.sign.infoForSign;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class SignAttrResponse{

    @JsonProperty("signInfos")
    private List<SignInfosItem> signInfos;

    @JsonProperty("fileVerifyInfos")
    private List<FileVerifyInfosItem> fileVerifyInfos;

    @JsonProperty("success")
    private Boolean success;

    @JsonProperty("errorMessage")
    private String errorMessage;
}