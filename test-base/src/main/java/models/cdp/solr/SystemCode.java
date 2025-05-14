package models.cdp.solr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class SystemCode{

    @JsonProperty("deleted")
    private Integer deleted;

    @JsonProperty("code")
    private String code;

    @JsonProperty("name")
    private String name;

    @JsonProperty("bpmUrl")
    private String bpmUrl;

    @JsonProperty("developer")
    private String developer;

    @JsonProperty("id")
    private String id;

    @JsonProperty("url")
    private String url;
}