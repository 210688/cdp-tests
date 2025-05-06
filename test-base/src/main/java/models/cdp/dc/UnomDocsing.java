package models.cdp.dc;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record UnomDocsing(

        @JsonProperty("UnomDocsing")
        List<UnomDocsingItem> unomDocsing
) {
}