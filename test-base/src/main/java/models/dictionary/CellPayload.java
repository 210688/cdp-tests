package models.dictionary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CellPayload {
    @JsonProperty("column")
    int column;

    @JsonProperty("rowsDataIndices")
    List<Integer> rowsDataIndices;

    @JsonProperty("data")
    List<List<CellFileData>> data;
}