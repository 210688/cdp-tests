//package models.builders;
//
//import api.steps.constructor_form.FormRegistry;
//import helpers.constructorForm.FormHelper;
//import helpers.constructorForm.ObjectFactory;
//import lombok.Getter;
//import models.builders.configs.DictionaryConfig;
//import models.builders.configs.ExternalDictionaryConfig;
//import models.builders.configs.ReportConfig;
//import models.constructorForm.FormResult;
//
//@Getter
//public class FormBuilder {
//
//    private final ObjectFactory.ObjectType objectType;
//
//    private FormRegistry registry;
//    private boolean cleanup = false;
//
//    private DictionaryConfig dictionaryConfig;
//    private ExternalDictionaryConfig externalDictionaryConfig;
//    private ReportConfig reportConfig;
//
//    private FormBuilder(ObjectFactory.ObjectType type) {
//        this.objectType = type;
//    }
//
//    public static FormBuilder create(ObjectFactory.ObjectType type) {
//        return new FormBuilder(type);
//    }
//
//    // ================= Cleanup options =================
//    public FormBuilder withCleanup(FormRegistry registry) {
//        this.cleanup = true;
//        this.registry = registry;
//        return this;
//    }
//
//    public FormBuilder withoutCleanup() {
//        this.cleanup = false;
//        return this;
//    }
//
//    // ================= Config creation =================
//    public DictionaryConfig.Builder dictionary() {
//        DictionaryConfig cfg = new DictionaryConfig();
//        return new DictionaryConfig.Builder(this, cfg);
//    }
//
//    public ExternalDictionaryConfig.Builder externalDictionary() {
//        ExternalDictionaryConfig cfg = new ExternalDictionaryConfig();
//        return new ExternalDictionaryConfig.Builder(this, cfg);
//    }
//
//    public ReportConfig.Builder report() {
//        ReportConfig cfg = new ReportConfig();
//        return new ReportConfig.Builder(this, cfg);
//    }
//
//    // ================= Setters for Builders =================
//    public void setDictionaryConfig(DictionaryConfig config) { this.dictionaryConfig = config; }
//    public void setExternalDictionaryConfig(ExternalDictionaryConfig config) { this.externalDictionaryConfig = config; }
//    public void setReportConfig(ReportConfig config) { this.reportConfig = config; }
//
//    // ================= Final build =================
//    public FormResult build() {
//        return FormHelper.getInstance().build(this);
//    }
//}
