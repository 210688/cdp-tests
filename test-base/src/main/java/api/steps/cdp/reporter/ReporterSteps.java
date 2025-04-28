package api.steps.cdp.reporter;

import io.restassured.response.Response;
import ru.mos.smart.models.filestore.reporter.ConverterData;
import ru.mos.smart.models.filestore.reporter.ConverterDataSave;
import ru.mos.smart.models.reporter.ReporterModel;
import ru.mos.smart.models.reporter.document.Documents;
import ru.mos.smart.models.reporter.fileInfo.FileInfoResponse;
import ru.mos.smart.models.reporter.pdf.AddPdfPageNumberOrLabel;
import ru.mos.smart.models.reporter.pdf.PdfPageRequest;
import ru.mos.smart.models.reporter.pdf.PdfPageResponse;
import ru.mos.smart.models.reporter.pdf.appendPages.AppendedPdfPageResponse;
import ru.mos.smart.models.reporter.word.WordText;

import java.util.List;
import java.util.Map;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationToken;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.ReporterEndpoint.*;

public class ReporterSteps {
    public static ReporterModel insertingAWordDocument(int httpStatusCode) {
        return step("Вставить документ Word (Html, Rtf) в исходный документ Word (Html, Rtf)" +
                " и запись результата в хранилище", () -> {
            String endpoint = REPORTER_V1_WORD_INSERT_DOCUMENT.getPath();
            Response response = getAuthorizationToken()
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
            String endpoint = CONVERTER_FROM_HTML_PREVIEW.getPath();
            Response response = getAuthorizationToken()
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
            String endpoint = SAVE_CONVERTER_RESULT_HTML.getPath();
            Response response = getAuthorizationToken()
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
            String endpoint = SAVE_CONVERTER_RESULT_WORD.getPath();
            Response response = getAuthorizationToken()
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
            String endpoint = SAVE_ADD_PDF_PAGE_NUMBER_OR_LABEL.getPath();
            Response response = getAuthorizationToken()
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
            String endpoint = CONVERTER_FROM_TEXT_PREVIEW.getPath();
            Response response = getAuthorizationToken()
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
            String endpoint = CONVERTER_FROM_WORD_PREVIEW.getPath();
            Response response = getAuthorizationToken()
                    .body(fileAttr)
                    .post(endpoint)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response previewResultAddPage(PdfPageResponse pdfPageResponse, int httpStatusCode) {
        return step("Превью результата добавления номеров страниц или надписей на страницы pdf-файла", () -> {
            String endpoint = LABEL_PREVIEW.getPath();
            Response response = getAuthorizationToken()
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
            String endpoint = APPEND_PDF_PAGES_PREVIEW.getPath();
            Response response = getAuthorizationToken()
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
            String endpoint = INSERT_HTML_TEXT_PREVIEW.getPath();
            Response response = getAuthorizationToken()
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
            String endpoint = APPEND_PDF_PAGES_UPDATE_FILE_STORAGES.getPath();
            Response response = getAuthorizationToken()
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
            String endpoint = SAVE_RESULT_APPEND_PDF_PAGES_PREVIEW.getPath();

            Response response = getAuthorizationToken()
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
            String endpoint = SAVE_RESULT_ADDING_HTML_TO_WORD_FILE.getPath();

            Response response = getAuthorizationToken()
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
            String endpoint = MORPHER_SPELLNUMBER.getPath();
            Response response = getAuthorizationToken()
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
            String endpoint = MORPHER_FIO_FROM_IOF.getPath();
            Response response = getAuthorizationToken()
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
            String endpoint = SAVE_CONVERTER_RESULT_TEXT.getPath();
            Response response = getAuthorizationToken()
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
}
