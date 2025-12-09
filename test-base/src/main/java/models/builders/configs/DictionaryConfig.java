package models.builders.configs;

import java.util.List;

import helpers.constructorForm.FormHelper;
import lombok.Getter;
import models.builders.FormBuilder;
import models.constructorForm.TestElementData;
import models.constructorForm.attributes.Attribute;

@Getter
public class DictionaryConfig {

    private List<TestElementData> elements;
    private List<String> attributes;
    private Attribute[] additionalAttributes = new Attribute[0];
    private String customName;

    // ================= Builder =================
    public static class Builder {

        private final FormBuilder parent;
        private final DictionaryConfig cfg;

        public Builder(FormBuilder parent, DictionaryConfig cfg) {
            this.parent = parent;
            this.cfg = cfg;
        }

        public Builder defaultElements() {
            cfg.elements = List.of(FormHelper.DEFAULT_ELEMENT_1, FormHelper.DEFAULT_ELEMENT_2);
            return this;
        }

        public Builder elements(List<TestElementData> elements) {
            cfg.elements = elements;
            return this;
        }

        public Builder defaultAttributes() {
            cfg.attributes = FormHelper.DEFAULT_ATTRIBUTES;
            return this;
        }

        public Builder attributes(List<String> attrs) {
            cfg.attributes = attrs;
            return this;
        }

        public Builder additionalAttributes(Attribute... attrs) {
            cfg.additionalAttributes = attrs;
            return this;
        }

        public Builder name(String name) {
            cfg.customName = name;
            return this;
        }

        public FormBuilder done() {
            parent.setDictionaryConfig(cfg);
            return parent;
        }
    }
}
