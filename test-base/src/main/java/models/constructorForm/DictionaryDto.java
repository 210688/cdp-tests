package models.constructorForm;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DictionaryDto{

    @JsonProperty("ord")
    private Integer ord;

    @JsonProperty("code")
    private String code;

    @JsonProperty("data")
    private Object data;

    @JsonProperty("author")
    private String author;

    @JsonProperty("localizedNames")
    private List<Object> localizedNames;

    @JsonProperty("description")
    private Object description;

    @JsonProperty("parentId")
    private Integer parentId;

    @JsonProperty("objectType")
    private String objectType;

    @JsonProperty("objectVersion")
    private Integer objectVersion;

    @JsonProperty("permissions")
    private String permissions;

    @JsonProperty("changeDate")
    private String changeDate;

    @JsonProperty("name")
    private String name;

    @JsonProperty("guid")
    private String guid;

    @JsonProperty("id")
    private Integer id;

    @JsonProperty("createDate")
    private String createDate;
}