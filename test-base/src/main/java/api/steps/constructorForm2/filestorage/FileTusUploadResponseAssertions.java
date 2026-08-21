package api.steps.constructorForm2.filestorage;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;

public class FileTusUploadResponseAssertions {

    private final Response response;
    private final SoftAssertions softly = new SoftAssertions();

    private FileTusUploadResponseAssertions(Response response) {
        this.response = response;
    }

    public static FileTusUploadResponseAssertions assertThat(Response response) {
        return new FileTusUploadResponseAssertions(response);
    }

    @Step("Проверить ошибку неполной TUS-загрузки")
    public FileTusUploadResponseAssertions incompleteUploadError() {
        softly.assertThat(response.statusCode())
                .as("Статус неполной TUS-загрузки")
                .isEqualTo(500);

        softly.assertThat(response.asString())
                .as("Сообщение об ошибке неполной TUS-загрузки")
                .contains("не загружен до конца");

        return this;
    }

    @Step("Проверить ошибку создания TUS-сессии без имени файла")
    public FileTusUploadResponseAssertions missingFileNameMetadata() {
        hasStatusAndMessage(400, "fileName metadata must be specified");
        return this;
    }

    @Step("Проверить ошибку создания TUS-сессии без идентификатора файла")
    public FileTusUploadResponseAssertions missingFileGuidMetadata() {
        hasStatusAndMessage(400, "fileGuid metadata must be specified");
        return this;
    }

    @Step("Проверить ошибку передачи TUS-части с неверным типом содержимого")
    public FileTusUploadResponseAssertions invalidPatchContentType() {
        softly.assertThat(response.statusCode())
                .as("Статус PATCH с неверным Content-Type")
                .isEqualTo(415);

        return this;
    }

    @Step("Проверить ошибку передачи TUS-части без заголовка Upload-Offset")
    public FileTusUploadResponseAssertions missingUploadOffsetHeader() {
        hasStatusAndMessage(400, "Missing Upload-Offset header");
        return this;
    }

    @Step("Проверить, что повторный запрос не создаёт второй файл")
    public FileTusUploadResponseAssertions repeatedFinalizationConflict() {
        softly.assertThat(response.statusCode())
                .as("Статус повторного запроса создания файла")
                .isEqualTo(409);

        return this;
    }

    public void assertAll() {
        softly.assertAll();
    }

    private void hasStatusAndMessage(int expectedStatus, String expectedMessage) {
        softly.assertThat(response.statusCode())
                .as("HTTP-статус ответа")
                .isEqualTo(expectedStatus);

        softly.assertThat(response.asString())
                .as("Сообщение об ошибке")
                .contains(expectedMessage);
    }
}
