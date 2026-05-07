package api.model.request.dictionary;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DictionaryRequest {

    private int dictionaryId;
    private AttributesOptions attributesOptions;
    private int limit;

}