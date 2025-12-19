///*
//package models.builders.configs;
//
//import java.util.List;
//
//import helpers.constructorForm.FormHelper;
//import lombok.Getter;
//import models.builders.FormBuilder;
//import models.constructorForm.TestElementData;
//import models.constructorForm.attributes.Attribute;
//
//
//import java.util.List;
//
//public class DictionaryConfig {
//
//    private List<TestElementData> elements;
//    private List<String> attributes;
//    private Attribute[] additionalAttributes = new Attribute[0];
//    private String customName;
//    private String code;
//
//    // ================= Getters =================
//    public List<TestElementData> getElements() {
//        return elements;
//    }
//
//    public List<String> getAttributes() {
//        return attributes;
//    }
//
//    public Attribute[] getAdditionalAttributes() {
//        return additionalAttributes;
//    }
//
//    public String getName() {
//        return customName;
//    }
//
//    public String getCode() {
//        return code;
//    }
//
//    // ================= Builder =================
//    public static class Builder {
//
//        private final FormBuilder parent;
//        private final DictionaryConfig cfg;
//
//        public Builder(FormBuilder parent, DictionaryConfig cfg) {
//            this.parent = parent;
//            this.cfg = cfg;
//        }
//
//        public Builder defaultElements() {
//            cfg.elements = List.of(FormHelper.DEFAULT_ELEMENT_1, FormHelper.DEFAULT_ELEMENT_2);
//            return this;
//        }
//
//        public Builder elements(List<TestElementData> elements) {
//            cfg.elements = elements;
//            return this;
//        }
//
//        public Builder defaultAttributes() {
//            cfg.attributes = FormHelper.DEFAULT_ATTRIBUTES;
//            return this;
//        }
//
//        public Builder attributes(List<String> attrs) {
//            cfg.attributes = attrs;
//            return this;
//        }
//
//        public Builder additionalAttributes(Attribute... attrs) {
//            cfg.additionalAttributes = attrs;
//            return this;
//        }
//
//        public Builder name(String name) {
//            cfg.customName = name;
//            return this;
//        }
//
//        public Builder code(String code) {
//            cfg.code = code;
//            return this;
//        }
//
//        public FormBuilder done() {
//            parent.setDictionaryConfig(cfg);
//            return parent;
//        }
//    }
//}
//
//*/
