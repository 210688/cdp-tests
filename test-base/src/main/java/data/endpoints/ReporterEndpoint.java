package data.endpoints;

import lombok.Getter;

@Getter
public enum ReporterEndpoint {
    CONVERTER_FROM_HTML_PREVIEW("app/sys/reporter/v1/converter/fromHtml/preview"),
    SAVE_CONVERTER_RESULT_HTML("app/sys/reporter/v1/converter/fromHtml"),
    SAVE_CONVERTER_RESULT_WORD("app/sys/reporter/v1/converter/"),
    SAVE_CONVERTER_RESULT_TEXT("app/sys/reporter/v1/converter/fromText"),
    CONVERTER_FROM_TEXT_PREVIEW("app/sys/reporter/v1/converter/fromText/preview"),
    CONVERTER_FROM_WORD_PREVIEW("app/sys/reporter/v1/converter/preview"),
    REPORTER_V1_WORD_INSERT_DOCUMENT("app/sys/reporter/v1/word/insertDocument"),
    LABEL_PREVIEW("app/sys/reporter/v1/pdf/addPdfPageNumberOrLabel/preview"),
    SAVE_ADD_PDF_PAGE_NUMBER_OR_LABEL("app/sys/reporter/v1/pdf/addPdfPageNumberOrLabel"),
    APPEND_PDF_PAGES_PREVIEW("app/sys/reporter/v1/pdf/appendPdfPages/preview"),
    APPEND_PDF_PAGES_UPDATE_FILE_STORAGES("app/sys/reporter/v1/pdf/appendPdfPages/update"),
    SAVE_RESULT_APPEND_PDF_PAGES_PREVIEW("app/sys/reporter/v1/pdf/appendPdfPages"),
    INSERT_HTML_TEXT_PREVIEW("app/sys/reporter/v1/word/insertHtmlText/preview"),
    SAVE_RESULT_ADDING_HTML_TO_WORD_FILE("app/sys/reporter/v1/word/insertHtmlText"),
    MORPHER_SPELLNUMBER("app/sys/reporter/v1/morpher/spellNumber"),
    V1_MORPHER_ABBR_IOF("app/sys/reporter/v1/morpher/abbrIOF"),
    REPORTER_V1_MORPHER_GET_DECLINATION ("app/sys/reporter/v1/morpher/getDeclination"),
    REPORTER_V1_MORPHER_ABBR_FIO ("app/sys/reporter/v1/morpher/abbrFIO"),
    REPORTER_V1_PDF_REGISTERED ("app/sys/reporter/v1/pdf/registeredFontFamilies"),
    REPORTER_V1_PDF_GET_NUMBER ("app/sys/reporter/v1/pdf/getNumberOfPdfPages/"),
    REPORTER_V1_MORPHER_SPELL_NUMBER ("app/sys/reporter/v1/morpher/spellNumber/"),
    REPORTER_V1_MORPHER_SPELL_RUB_KOP ("app/sys/reporter/v1/morpher/spellRubKop/"),
    V1_MORPHER_ABBR_IOF_ROM_FIO("app/sys/reporter/v1/morpher/abbrIOFFromFIO"),
    MORPHER_FIO_FROM_IOF("app/sys/reporter/v1/morpher/abbrFIOFromIOF"),
    REPORTER_V1_MATCH_PARSE_RUB_KOP("app/sys/reporter/v1/math/parseRubKop/"),
    REPORTER_V1_MORPHER_GET_GENDER("app/sys/reporter/v1/morpher/getGender/"),
    SEARCH_FILES("filestore/v2/folder/folderContent/{id}/1level?systemCode=autotest"),
    DELETE_FILES("filestore/v2/files/removeFile/{id}?systemCode=autotest"),
    REPORTER_V1_MORPHER_GET_SEX("app/sys/reporter/v1/morpher/getSex/");

    private final String url;

    ReporterEndpoint(String url) {
        this.url = url;
    }
}
