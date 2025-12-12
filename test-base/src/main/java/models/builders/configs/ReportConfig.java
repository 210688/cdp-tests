//package models.builders.configs;
//
//import lombok.Getter;
//import models.builders.FormBuilder;
//
//@Getter
//public class ReportConfig {
//
//    private int dictionaryId;
//    private int httpStatus = 200;
//
//    // ================= Builder =================
//    public static class Builder {
//
//        private final FormBuilder parent;
//        private final ReportConfig cfg;
//
//        public Builder(FormBuilder parent, ReportConfig cfg) {
//            this.parent = parent;
//            this.cfg = cfg;
//        }
//
//        public Builder dictionaryId(int id) {
//            cfg.dictionaryId = id;
//            return this;
//        }
//
//        public Builder httpStatus(int status) {
//            cfg.httpStatus = status;
//            return this;
//        }
//
//        public FormBuilder done() {
//            parent.setReportConfig(cfg);
//            return parent;
//        }
//    }
//}
