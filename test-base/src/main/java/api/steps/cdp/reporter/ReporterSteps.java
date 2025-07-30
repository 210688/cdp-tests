package api.steps.cdp.reporter;

import io.restassured.response.Response;
import models.cdp.filestore.reporter.ConverterData;
import models.cdp.filestore.reporter.ConverterDataSave;
import models.cdp.reporter.MorpherRequest;
import models.cdp.reporter.ReporterModel;
import models.cdp.reporter.RequestParameter;
import models.cdp.reporter.document.Documents;
import models.cdp.reporter.fileInfo.FileInfoResponse;
import models.cdp.reporter.gender.GenderModel;
import models.cdp.reporter.pdf.AddPdfPageNumberOrLabel;
import models.cdp.reporter.pdf.PdfPageRequest;
import models.cdp.reporter.pdf.PdfPageResponse;
import models.cdp.reporter.pdf.appendPages.AppendedPdfPageResponse;
import models.cdp.reporter.word.WordText;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.ReporterEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.FileUtils.readStringFromFile;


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
                    .log().all()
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
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response searchFiles(String folderId, int httpStatusCode) {
        return step("Поиск файлов в папке " + folderId, () -> {
            String urlWithId = SEARCH_FILES.getUrl().replace("{id}", folderId);
            Response response = givenServiceUser()
                    .get(urlWithId)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static List<Response> deleteFilesByIds(List<String> ids, int httpStatusCode) {
        List<Response> responses = new ArrayList<>();
        String baseUrlTemplate = DELETE_FILES.getUrl();

        for (String id : ids) {
            String url = baseUrlTemplate.replace("{id}", id);
            Response response = givenServiceUser()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            responses.add(response);
        }
        return responses;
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

    public static Response converterSpellNumber(Map<String, Object> spellNumber, int httpStatusCode) {
        return step("Возвратить числительное прописью", () -> {
            String endpoint = MORPHER_SPELLNUMBER.getUrl();
            Response response = givenServiceUser()
                    .body(spellNumber)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response converterFioFromIof(Map<String, Object> fio, int httpStatusCode) {
        return step("Возвратить Фамилию И.О. из Имя Отчество Фамилия", () -> {
            String endpoint = MORPHER_FIO_FROM_IOF.getUrl();
            Response response = givenServiceUser()
                    .body(fio)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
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

    public static void checkPhrase(Response response, String expectedPhrase) {
        step("Проверить, что в ответе поле 'phrase' равно 'двести пятьдесят четыре'", () -> {
            String actualPhrase = response.jsonPath().getString("phrase");
            assertThat(actualPhrase)
                    .as("Ожидаемое значение '%s', фактическое '%s' ", expectedPhrase, actualPhrase)
                    .isEqualTo(expectedPhrase);
        });
    }

    public static void checkParsed(Response response) {
        step("Проверить, что в ответе поле 'parsed' равно true", () -> {
            boolean actualParsed = response.jsonPath().getBoolean("parsed");
            assertThat(actualParsed)
                    .as("Ожидали значение 'true', но получили '%s'", actualParsed)
                    .isTrue();
        });
    }

    public static Response morphologicalTransformationsInIofBriefly(MorpherRequest morpherRequest, int httpStatusCode) {
        return step("ИОФ преобразовывается в ИОФ краткое", () -> {
            String endpoint = V1_MORPHER_ABBR_IOF.getUrl();
            Response response = givenServiceUser()
                    .body(morpherRequest)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response morphologicalTransformationsOfTheIofBrieflyFromTheFio(MorpherRequest morpherRequest, int httpStatusCode) {
        return step("ФИО преобразовывается в формат ИОФ", () -> {
            String endpoint = V1_MORPHER_ABBR_IOF_ROM_FIO.getUrl();
            Response response = givenServiceUser()
                    .body(morpherRequest)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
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

    public static GenderModel determineTheGenderOfTheNounPhrase(RequestParameter requestParameter, int httpStatusCode) {
        return step("Определить падеж в словосочетании", () -> {
            String endpoint = REPORTER_V1_MORPHER_GET_SEX.getUrl();
            Response response = givenServiceUser()
                    .body(requestParameter)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(GenderModel.class);
        });
    }

    public static Response determineTheGrammaticalGenderOfNounPhrase(RequestParameter requestParameter, int httpStatusCode) {
        return step("Определить род среднего словосочетания", () -> {
            Response response = givenServiceUser()
                    .body(requestParameter)
                    .post(REPORTER_V1_MORPHER_GET_GENDER.getUrl())
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkGenderMasculine(String actualGenderValue, GenderModel expectedGenderModel) {
        step("Проверить" + expectedGenderModel.getPhrase(), () -> {
            String expectedGenderValue = expectedGenderModel.getPhrase();
            assertThat(actualGenderValue)
                    .as("Ожидаемая phrase - [%s], фактическая - [%s]", expectedGenderValue, actualGenderValue)
                    .isEqualTo(expectedGenderValue);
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

    public static Response fullName(int httpStatusCode) {
        return step("Определить ФИО краткое \"Тестов Тест Тестович\"", () -> {
            String filePath = readStringFromFile(getDocumentValue("REPORTER_V1_MORPHER_ABBR_FIO_REQUEST"));
            Response response = givenServiceUser()
                    .body(filePath)
                    .post(REPORTER_V1_MORPHER_ABBR_FIO.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}
