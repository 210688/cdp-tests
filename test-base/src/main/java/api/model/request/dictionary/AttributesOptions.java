package api.model.request.dictionary;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AttributesOptions {

    private boolean loadAllAttributes;

}