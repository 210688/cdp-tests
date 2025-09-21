package models.dictionary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CellFileData {
    @JsonProperty("fileName")
    String fileName;

    @JsonProperty("downloadLink")
    String downloadLink;

    @JsonProperty("fileId")
    String fileId;

    @JsonProperty("uploadDate")
    String uploadDate;

    @JsonProperty("size")
    int size;
}

