package models.constructorForm.attributes;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import models.constructorForm.attributes.Attribute;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EntitySchema {
    private Map<String, Object> dictionaryStructure;
    private Map<String, Object> cacheSettings;
    private String fileStorageConnectionId;
    private Boolean useILike;

    @JsonIgnore
    public List<Attribute> getDictionaryAttributes() {
        if (dictionaryStructure == null) {
            return new ArrayList<>();
        }
        @SuppressWarnings("unchecked")
        List<Attribute> attributes = (List<Attribute>) dictionaryStructure.get("attributes");
        return attributes != null ? attributes : new ArrayList<>();
    }

    @JsonIgnore
    public void setDictionaryAttributes(List<Attribute> attributes) {
        if (dictionaryStructure == null) {
            dictionaryStructure = new HashMap<>();
        }
        dictionaryStructure.put("attributes", attributes);
    }
}