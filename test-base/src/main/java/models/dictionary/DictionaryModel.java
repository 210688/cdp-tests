package models.dictionary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
public class DictionaryModel {
    private List<String> attributes;
    private List<Element> elements;

    public DictionaryModel() {
    }

    public DictionaryModel(List<String> attributes, List<Element> elements) {
        this.attributes = attributes;
        this.elements = elements;
    }
}