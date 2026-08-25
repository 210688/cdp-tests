package api.steps.constructorForm2.filestorage;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.constructorForm.ErrorResponseDto;
import org.assertj.core.api.SoftAssertions;

public class FileStorageResponseAssertions {

    private final Response response;
    private final SoftAssertions softly = new SoftAssertions();

    private FileStorageResponseAssertions(Response response) {
        this.response = response;
    }

    public static FileStorageResponseAssertions assertThat(Response response) {
        return new FileStorageResponseAssertions(response);
    }

    @Step("Проверить, что файл найден")
    public FileStorageResponseAssertions fileExists(String fileId) {

        softly.assertThat(response.statusCode())
                .as("Код ответа")
                .isEqualTo(200);

        softly.assertThat(response.jsonPath().getString("fileId"))
                .as("fileId")
                .isEqualTo(fileId);

        return this;
    }

    @Step("Проверить, что файл {fileId} не найден")
    public FileStorageResponseAssertions fileNotFound(String fileId) {

        softly.assertThat(response.statusCode())
                .as("Код ответа")
                .isEqualTo(404);

        ErrorResponseDto error = response.as(ErrorResponseDto.class);

        softly.assertThat(error.getClassName())
                .as("Класс исключения")
                .isEqualTo("Trivium.Common.Exceptions.NotFoundException");

        softly.assertThat(error.getMessage())
                .as("Сообщение об ошибке")
                .contains(fileId)
                .contains("не найден");

        return this;
    }

    @Step("Проверить успешное удаление файла")
    public FileStorageResponseAssertions deleted() {

        softly.assertThat(response.statusCode())
                .as("Код ответа удаления")
                .isEqualTo(200);

        return this;
    }

    @Step("Проверить скачанный файл")
    public FileStorageResponseAssertions downloadedFile(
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

    public FileStorageResponseAssertions hasContentType(String expectedContentType) {

        softly.assertThat(response.contentType())
                .as("content-type")
                .contains(expectedContentType);

        return this;
    }

    public FileStorageResponseAssertions hasContentDispositionFileName(String expectedFileName) {

        softly.assertThat(response.header("content-disposition"))
                .as("content-disposition")
                .contains("attachment")
                .contains("filename=" + expectedFileName);

        return this;
    }

    public FileStorageResponseAssertions hasBody(String expectedBody) {

        softly.assertThat(response.asString())
                .as("body")
                .isEqualTo(expectedBody);

        return this;
    }

    public FileStorageResponseAssertions hasStatusCode(int expectedStatusCode) {

        softly.assertThat(response.statusCode())
                .as("status code")
                .isEqualTo(expectedStatusCode);

        return this;
    }

    public void assertAll() {
        softly.assertAll();
    }
}