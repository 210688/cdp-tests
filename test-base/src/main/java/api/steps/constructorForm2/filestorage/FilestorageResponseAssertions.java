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

/*    @Step("Проверить, что файл не найден")
    public FilestorageResponseAssertions fileNotFound() {

        softly.assertThat(response.statusCode())
                .as("Код ответа")
                .isEqualTo(404);

        softly.assertThat(response.jsonPath().getString("Message"))
                .as("Сообщение")
                .contains("не найден");

        return this;
    }*/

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

    public void assertAll() {
        softly.assertAll();
    }

    @Step("Проверить content-type: {expectedContentType}")
    public FilestorageResponseAssertions hasContentType(String expectedContentType) {
        softly.assertThat(response.contentType())
                .contains(expectedContentType);

        return this;
    }

    @Step("Проверить имя файла в content-disposition: {expectedFileName}")
    public FilestorageResponseAssertions hasContentDispositionFileName(String expectedFileName) {
        softly.assertThat(response.header("content-disposition"))
                .contains("attachment")
                .contains("filename=" + expectedFileName);

        return this;
    }

    @Step("Проверить содержимое файла")
    public FilestorageResponseAssertions hasBody(String expectedBody) {
        softly.assertThat(response.asString())
                .isEqualTo(expectedBody);

        return this;
    }

    @Step("Проверить status code: {expectedStatusCode}")
    public FilestorageResponseAssertions hasStatusCode(int expectedStatusCode) {
        softly.assertThat(response.statusCode())
                .isEqualTo(expectedStatusCode);

        return this;
    }
}