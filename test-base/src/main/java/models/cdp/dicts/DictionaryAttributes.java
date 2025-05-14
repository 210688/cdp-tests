package models.cdp.dicts;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record DictionaryAttributes(
        @JsonProperty("group") String group,
        @JsonProperty("deleted") Integer deleted,
        @JsonProperty("test") String test,
        @JsonProperty("children") String children,
        @JsonProperty("id") String id,
        @JsonProperty("code") String code,
        @JsonProperty("system") String system,
        @JsonProperty("parentId") String parentId,
        @JsonProperty("name") String name,
        @JsonProperty("data") String data,
        @JsonProperty("int") Integer jsonMemberInt,
        @JsonProperty("message") String message
) {
}