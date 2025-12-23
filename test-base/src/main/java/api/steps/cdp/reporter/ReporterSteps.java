package api.steps.cdp.reporter;

import io.restassured.response.Response;
import models.cdp.filestore.reporter.ConverterData;
import models.cdp.filestore.reporter.ConverterDataSave;
import models.cdp.reporter.MorpherRequest;
import models.cdp.reporter.ReporterModel;
import models.cdp.reporter.document.Documents;
import models.cdp.reporter.fileInfo.FileInfoResponse;
import models.cdp.reporter.pdf.AddPdfPageNumberOrLabel;
import models.cdp.reporter.pdf.PdfPageRequest;
import models.cdp.reporter.pdf.PdfPageResponse;
import models.cdp.reporter.pdf.appendPages.AppendedPdfPageResponse;
import models.cdp.reporter.word.WordText;
import utils.MorpherDataUtils;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static authorization.spec.AuthSpec.givenAuthUser;
import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.ManagementEndpoint.MANAGEMENT_LOG_ROW;
import static data.endpoints.MdmEndpoint.MDM_API_V1_NSI_DICT;
import static data.endpoints.ReporterEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.FileUtils.readStringFromFile;
import static utils.SoftAssertUtils.assertAll;
import static utils.SoftAssertUtils.softAssertions;


public class ReporterSteps {
    public static ReporterModel insertingAWordDocument(int httpStatusCode) {
        return step("Вставить документ Word (Html, Rtf) в исходный документ Word (Html, Rtf)" +
                " и запись результата в хранилище", () -> {
            String endpoint = REPORTER_V1_WORD_INSERT_DOCUMENT.getUrl();
            Response response = givenServiceUser()
                    .body("{}")
                    .put(endpoint)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ReporterModel.class);
        });
    }

    public static Response converterFromHtmlRequest(ConverterData fileAttr, int httpStatusCode) {
        return step("Превью результата конвертации Html", () -> {
            String endpoint = CONVERTER_FROM_HTML_PREVIEW.getUrl();
            Response response = givenServiceUser()
                    .body(fileAttr)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static FileInfoResponse saveResultConverterHtml(ConverterDataSave converterData, int httpStatusCode) {
        return step("Конвертация Html с сохранением результатов", () -> {
            String endpoint = SAVE_CONVERTER_RESULT_HTML.getUrl();
            Response response = givenServiceUser()
                    .body(converterData)
                    .put(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FileInfoResponse.class);
        });
    }

    public static FileInfoResponse saveResultConverterWord(ConverterDataSave converterData, int httpStatusCode) {
        return step("Конвертация Word с сохранением результатов", () -> {
            String endpoint = SAVE_CONVERTER_RESULT_WORD.getUrl();
            Response response = givenServiceUser()
                    .body(converterData)
                    .put(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FileInfoResponse.class);
        });
    }

    public static FileInfoResponse savePdfWithPageNumbersOrLabels(AddPdfPageNumberOrLabel PdfPageAppendRequest, int httpStatusCode) {
        return step("Добавление номеров страниц или надписей на страницы pdf-файла и запись результата в хранилище", () -> {
            String endpoint = SAVE_ADD_PDF_PAGE_NUMBER_OR_LABEL.getUrl();
            Response response = givenServiceUser()
                    .body(PdfPageAppendRequest)
                    .put(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FileInfoResponse.class);
        });
    }

    public static Response converterFromTextRequest(ConverterData fileAttr, int httpStatusCode) {
        return step("Превью результата конвертации текста", () -> {
            String endpoint = CONVERTER_FROM_TEXT_PREVIEW.getUrl();
            Response response = givenServiceUser()
                    .body(fileAttr)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response converterFromWordRequest(ConverterData fileAttr, int httpStatusCode) {
        return step("Превью результата конвертации Word (Html, Rtf)", () -> {
            String endpoint = CONVERTER_FROM_WORD_PREVIEW.getUrl();
            Response response = givenServiceUser()
                    .body(fileAttr)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getFolderContentResponse(String folderId, int httpStatusCode) {
        return step("Поиск файлов в папке " + folderId, () -> {
            String urlWithId = SEARCH_FILES.getUrl().replace("{id}", folderId);
            Response response = givenServiceUser()
                    .get(urlWithId)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static List<String> extractVersionSeriesIds(Response folderResponse) {
        return Optional.ofNullable(folderResponse.jsonPath().getList("files.versionSeriesId", String.class))
                .orElse(Collections.emptyList());
    }

    public static void deleteFilesByIds(List<String> ids, int httpStatusCode) {
        String baseUrlTemplate = DELETE_FILES.getUrl();

        for (String id : ids) {
            String url = baseUrlTemplate.replace("{id}", id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        }
    }

    public static Response previewResultAddPage(PdfPageResponse pdfPageResponse, int httpStatusCode) {
        return step("Превью результата добавления номеров страниц или надписей на страницы pdf-файла", () -> {
            String endpoint = LABEL_PREVIEW.getUrl();
            Response response = givenServiceUser()
                    .body(pdfPageResponse)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response previewAppendedPdfPage(AppendedPdfPageResponse appendedPdfPageResponse, int httpStatusCode) {
        return step("Превью результата добавления страниц в pdf-файл", () -> {
            String endpoint = APPEND_PDF_PAGES_PREVIEW.getUrl();
            Response response = givenServiceUser()
                    .body(appendedPdfPageResponse)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response previewInsertHtmlTextToWord(WordText wordResponse, int httpStatusCode) {
        return step("Превью результата вставки Html в документ Word (Html, Rtf)", () -> {
            String endpoint = INSERT_HTML_TEXT_PREVIEW.getUrl();
            Response response = givenServiceUser()
                    .body(wordResponse)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static FileInfoResponse addPagesToFileUpdateFileToStorage(PdfPageRequest appendedPdfPageResponse, int httpStatusCode) {
        return step("Добавить страницы в pdf-файл и обновить файл хранилища", () -> {
            String endpoint = APPEND_PDF_PAGES_UPDATE_FILE_STORAGES.getUrl();
            Response response = givenServiceUser()
                    .body(appendedPdfPageResponse)
                    .put(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FileInfoResponse.class);
        });
    }

    public static FileInfoResponse saveResultAppendedPdfPage(Documents appendedPdfPageResponse, int httpStatusCode) {
        return step("Добавление страниц в pdf-файл и запись результата в хранилище", () -> {
            String endpoint = SAVE_RESULT_APPEND_PDF_PAGES_PREVIEW.getUrl();
            Response response = givenServiceUser()
                    .body(appendedPdfPageResponse)
                    .put(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FileInfoResponse.class);
        });
    }

    public static FileInfoResponse saveResultAddingHtmlToWordFile(Documents documents, int httpStatusCode) {
        return step("Вставить Html в документ Word (Html, Rtf) и записать результат в хранилище", () -> {
            String endpoint = SAVE_RESULT_ADDING_HTML_TO_WORD_FILE.getUrl();
            Response response = givenServiceUser()
                    .body(documents)
                    .put(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FileInfoResponse.class);
        });
    }

    public static MorpherRequest converterSpellNumber(MorpherDataUtils request, int httpStatusCode) {
        return step("Возвратить числительное прописью", () -> {
            String endpoint = MORPHER_SPELLNUMBER.getUrl();
            Response response = givenServiceUser()
                    .body(request)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(MorpherRequest.class);
        });
    }

    public static MorpherRequest converterFioFromIof(MorpherDataUtils requestFio, int httpStatusCode) {
        return step("Возвратить Фамилию И.О. из Имя Отчество Фамилия", () -> {
            String endpoint = MORPHER_FIO_FROM_IOF.getUrl();
            Response response = givenServiceUser()
                    .body(requestFio)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(MorpherRequest.class);
        });
    }

    public static FileInfoResponse saveResultConverterText(ConverterDataSave converterData, int httpStatusCode) {
        return step("Конвертация текста с сохранением результатов", () -> {
            String endpoint = SAVE_CONVERTER_RESULT_TEXT.getUrl();
            Response response = givenServiceUser()
                    .body(converterData)
                    .put(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FileInfoResponse.class);
        });
    }

    public static void checkUserMessageError(ReporterModel errorMessage, String expectedErrorUserMessage) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorUserMessage, () -> {
            List<String> actualErrorUserMessageList = errorMessage.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorUserMessageList).trim();
            String expectedErrorMessage = expectedErrorUserMessage.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }

    public static void checkFileName(FileInfoResponse responseFileName, String expectedResponseFileName) {
        step("Проверить, что в ответе приходит имя файла " + expectedResponseFileName, () -> {
            String actualResponseMessage = responseFileName.getFileName();
            assertThat(actualResponseMessage)
                    .as("Ожидаемое имя файла - %s, фактическое - %s", expectedResponseFileName, actualResponseMessage)
                    .isEqualTo(expectedResponseFileName);
        });
    }

    public static void checkMorpherResponse(String stepDescription, MorpherRequest request, String expectedPhrase) {
        step(stepDescription, () -> {

            softAssertions()
                    .assertThat(request.getPhrase())
                    .as("Ожидали фразу '%s', но получили '%s'", expectedPhrase, request.getPhrase())
                    .isEqualTo(expectedPhrase);

            softAssertions()
                    .assertThat(request.isParsed())
                    .as("Ожидали parsed=true, но получили '%s'", request.isParsed())
                    .isTrue();

            assertAll();
        });
    }

    public static MorpherRequest morphologicalTransformationsIofInShortIof(MorpherRequest morpherRequest, int httpStatusCode) {
        return step("ИОФ преобразовывается в ИОФ краткое", () -> {
            String endpoint = V1_MORPHER_ABBR_IOF.getUrl();
            Response response = givenServiceUser()
                    .body(morpherRequest)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(MorpherRequest.class);
        });
    }

    public static MorpherRequest morphologicalNameTransformer(MorpherRequest morpherRequest, int httpStatusCode) {
        return step("ФИО преобразовывается в формат ИОФ", () -> {
            String endpoint = V1_MORPHER_ABBR_IOF_ROM_FIO.getUrl();
            Response response = givenServiceUser()
                    .body(morpherRequest)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(MorpherRequest.class);
        });
    }

    public static Response adetermineThePartsOfDecimalFraction(String amount, int httpStatusCode) {
        return step("Определить части десятичной дроби", () -> {
            String endpoint = REPORTER_V1_MATCH_PARSE_RUB_KOP.getUrl() + amount;
            Response response = givenServiceUser()
                    .get(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static MorpherRequest determineGenderOfTheNounPhrase(MorpherDataUtils requestParameter, int httpStatusCode) {
        return step("Определить падеж в словосочетании", () -> {
            String endpoint = REPORTER_V1_MORPHER_GET_SEX.getUrl();
            Response response = givenServiceUser()
                    .body(requestParameter)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(MorpherRequest.class);
        });
    }

    public static MorpherRequest determineGrammaticalGenderOfNounPhrase(MorpherDataUtils requestParameter, int httpStatusCode) {
        return step("Определить род среднего словосочетания", () -> {
            Response response = givenServiceUser()
                    .body(requestParameter)
                    .post(REPORTER_V1_MORPHER_GET_GENDER.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(MorpherRequest.class);
        });
    }

    public static Response declinePhrases(int httpStatusCode) {
        return step("Склонить словосочетания", () -> {
            String filePath = readStringFromFile(getDocumentValue("REPORTER_V1_MORPHER_GET_DECLINATION_REQUEST"));
            Response response = givenServiceUser()
                    .body(filePath)
                    .post(REPORTER_V1_MORPHER_GET_DECLINATION.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static MorpherRequest fullName(MorpherDataUtils requestParameter, int httpStatusCode) {
        return step("Определить ФИО краткое \"Тестов Тест Тестович\"", () -> {
            Response response = givenServiceUser()
                    .body(requestParameter)
                    .post(REPORTER_V1_MORPHER_ABBR_FIO.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(MorpherRequest.class);
        });
    }

    public static Response getListOfAvailableFonts(int httpStatusCode) {
        return step("Получить список семейств доступных шрифтов сервера", () -> {
            String url = String.format("%s/", REPORTER_V1_PDF_REGISTERED.getUrl());
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getPageCountOfPdfFileFromStorage(String systemCode, String versionSeriesGuid, int httpStatusCode) {
        return step("Получить числа страниц pdf-файла из хранилища", () -> {
            String url = String.format("%s/%s?systemCode=%s", REPORTER_V1_PDF_GET_NUMBER.getUrl(), versionSeriesGuid, systemCode);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void verifyThatWeAreGettingThePageCountOfThePdfFileFromTheRepository(Response response, String expectedValue) {
        step("Проверить, что получаем числа страниц pdf-файла из хранилища", () -> {
            String actualValue = response.getBody().asString().trim();
            assertThat(actualValue)
                    .as("В ответе должно приходить числовое значение")
                    .isEqualTo(expectedValue);
        });
    }

    public static Response theReturnOfTheNumeralSpelling(int httpStatusCode) {
        return step("Возвращение числительной прописи", () -> {
            String url = String.format("%s/", REPORTER_V1_MORPHER_SPELL_NUMBER.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("REPORTER_V1_MORPHER_SPELL_NUMBER_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response verifyThatWeGetTheAmountInRublesAndKopecksInWordsThrough(int httpStatusCode) {
        return step("Сумма в рублях и копейках прописью через морфологические преобразования", () -> {
            String url = String.format("%s/", REPORTER_V1_MORPHER_SPELL_RUB_KOP.getUrl());
            String requestBody = readStringFromFile(getDocumentValue("REPORTER_V1_MORPHER_SPELL_RUB_KOP_REQUEST"));
            Response response = givenAuthUser()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}
