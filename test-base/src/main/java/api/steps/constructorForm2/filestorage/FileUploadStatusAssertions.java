package api.steps.constructorForm2.filestorage;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;

public class FileUploadStatusAssertions {

    private final Response response;
    private final SoftAssertions softly = new SoftAssertions();

    private FileUploadStatusAssertions(Response response) {
        this.response = response;
    }

    public static FileUploadStatusAssertions assertThat(Response response) {
        return new FileUploadStatusAssertions(response);
    }

    @Step("Проверить успешный статус TUS-загрузки")
    public FileUploadStatusAssertions isSuccess() {
        softly.assertThat(response.jsonPath().getString("status"))
                .as("Статус TUS-загрузки")
                .isEqualTo("Success");

        return this;
    }

    public void assertAll() {
        softly.assertAll();
    }
}