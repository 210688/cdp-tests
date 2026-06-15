package api.steps.constructorForm2.filestorage;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;

public class FilestorageResponseAssertions {

    private final Response response;
    private final SoftAssertions softly = new SoftAssertions();

    private FilestorageResponseAssertions(Response response) {
        this.response = response;
    }

    public static FilestorageResponseAssertions assertThat(Response response) {
        return new FilestorageResponseAssertions(response);
    }

    @Step("Проверить, что файл найден")
    public FilestorageResponseAssertions fileExists(String fileId) {

        softly.assertThat(response.statusCode())
                .as("Код ответа")
                .isEqualTo(200);

        softly.assertThat(response.jsonPath().getString("fileId"))
                .as("fileId")
                .isEqualTo(fileId);

        return this;
    }

    @Step("Проверить, что файл не найден")
    public FilestorageResponseAssertions fileNotFound() {

        softly.assertThat(response.statusCode())
                .as("Код ответа")
                .isEqualTo(404);

        softly.assertThat(response.getBody().asString())
                .as("Сообщение")
                .contains("не найден");

        return this;
    }

    @Step("Проверить успешное удаление файла")
    public FilestorageResponseAssertions deleted() {

        softly.assertThat(response.statusCode())
                .as("Код ответа удаления")
                .isEqualTo(200);

        return this;
    }

    @Step("Проверить скачанный файл")
    public FilestorageResponseAssertions downloadedFile(
            String expectedContentType,
            String expectedFileName,
            String expectedBody
    ) {
        hasStatusCode(200);
        hasContentType(expectedContentType);
        hasContentDispositionFileName(expectedFileName);
        hasBody(expectedBody);

        return this;
    }

    public FilestorageResponseAssertions hasContentType(String expectedContentType) {

        softly.assertThat(response.contentType())
                .as("content-type")
                .contains(expectedContentType);

        return this;
    }

    public FilestorageResponseAssertions hasContentDispositionFileName(String expectedFileName) {

        softly.assertThat(response.header("content-disposition"))
                .as("content-disposition")
                .contains("attachment")
                .contains("filename=" + expectedFileName);

        return this;
    }

    public FilestorageResponseAssertions hasBody(String expectedBody) {

        softly.assertThat(response.asString())
                .as("body")
                .isEqualTo(expectedBody);

        return this;
    }

    public FilestorageResponseAssertions hasStatusCode(int expectedStatusCode) {

        softly.assertThat(response.statusCode())
                .as("status code")
                .isEqualTo(expectedStatusCode);

        return this;
    }

    public void assertAll() {
        softly.assertAll();
    }
}