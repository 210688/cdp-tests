package models.cdp.mail;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MailData(

        @JsonProperty("virtual") Boolean virtual,
        @JsonProperty("code") String code,
        @JsonProperty("rootNodeClass") String rootNodeClass,
        @JsonProperty("name") String name,
        @JsonProperty("typeClass") String typeClass,
        @JsonProperty("schemaName") String schemaName

) {
}


