package steps;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import models.constructorForm.FileUploadResponse;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

public class FileStorageValidator {

    public static void validateUploadResponse(FileUploadResponse response) {
        assertThat(response.getFileId())
                .as("Проверить, что файлу присвоен ID")
                .isNotBlank();

        assertThat(response.getFileUrl())
                .as("Проверить, что файлу присвоен URL и в ответе присутвует ID файла")
                .isNotBlank()
                .startsWith("/api/file/")
                .contains(response.getFileId());
    }

    public static void verifyErrorMessage(Response response, String expectedMessage) {
        step("Проверка Message", () -> {
            try {
                String cleanedResponse = response.getBody().asString()
                        .replace("\uFEFF", "")
                        .trim();

                assertThat(cleanedResponse)
                        .as("Ответ не является JSON")
                        .startsWith("{")
                        .endsWith("}");

                String actualMessage = JsonPath.from(cleanedResponse).getString("Message");
                assertThat(actualMessage)
                        .as("Неверное сообщение об ошибке")
                        .isEqualTo(expectedMessage);

            } catch (Exception e) {
                throw new AssertionError("Ошибка парсинга JSON. Тело ответа: " + response.getBody().asString(), e);
            }
        });
    }
}
