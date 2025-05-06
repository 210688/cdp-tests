package models.cdp.dicts.DictionarElement;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class DictionaryData {

    @JsonProperty("ValueDict")
    private ValueDict valueDict;

    public DictionaryData setValueDict(ValueDict valueDict) {
        this.valueDict = valueDict;
        return this;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    public static class ValueDict {

        @JsonProperty("NickDict")
        private String nickDict;

        @JsonProperty("Element")
        private Element element;

        public ValueDict setNickDict(String nickDict) {
            this.nickDict = nickDict;
            return this;
        }

        public ValueDict setElement(Element element) {
            this.element = element;
            return this;
        }

        @JsonInclude(JsonInclude.Include.NON_NULL)
        @JsonIgnoreProperties(ignoreUnknown = true)
        @Getter
        public static class Element {

            @JsonProperty("Values")
            private List<DictEntry> values;

            @JsonProperty("Deleted")
            private Integer deleted;

            @JsonProperty("ElementId")
            private String elementId;

            public Element setValues(List<DictEntry> values) {
                this.values = values;
                return this;
            }

            public Element setDeleted(Integer deleted) {
                this.deleted = deleted;
                return this;
            }

            public Element setElementId(String elementId) {
                this.elementId = elementId;
                return this;
            }
        }

        @JsonInclude(JsonInclude.Include.NON_NULL)
        @JsonIgnoreProperties(ignoreUnknown = true)
        @Getter
        public static class DictEntry {

            @JsonProperty("NickAttr")
            private String nickAttr;

            @JsonProperty("Value")
            private String value;

            @JsonProperty("Deleted")
            private Integer deleted;

            public DictEntry setNickAttr(String nickAttr) {
                this.nickAttr = nickAttr;
                return this;
            }

            public DictEntry setValue(String value) {
                this.value = value;
                return this;
            }

            public DictEntry setDeleted(Integer deleted) {
                this.deleted = deleted;
                return this;
            }
        }
    }
}