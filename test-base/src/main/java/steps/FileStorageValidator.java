package steps;

import io.qameta.allure.Step;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import models.constructorForm.FileUploadResult;
import models.dictionary.FileUploadDto;
import org.assertj.core.api.SoftAssertions;

import java.util.UUID;

import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;
import static data.endpoints.ConstructorFormEndpoint.ADD_FILE_FOR_DICTIONARY_ENDPOINT;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static io.restassured.http.ContentType.MULTIPART;
import static org.assertj.core.api.Assertions.assertThat;

public class FileStorageValidator {

    public static FileUploadResult loadFileInDictionaryCell(String storageType, String fileName,
                                                            FileUploadDto request, int expectedHttpStatusCode) {
        String url = ADD_FILE_FOR_DICTIONARY_ENDPOINT.getUrlWithParams(storageType, fileName);

        return step("Загрузить файл в ячейку словаря", () -> {
            Response response = givenAs()
                    .contentType(MULTIPART)
                    .multiPart("ElementId", request.getElementId())
                    .multiPart("AttributeId", request.getAttributeId())
                    .multiPart("MetaObjectId", request.getMetaObjectId())
                    .multiPart("MetaObjectType", request.getMetaObjectType())
                    .multiPart("formFile", request.getFormFile(), "application/text/plain")
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(FileUploadResult.class);
        });
    }

    @Step("Проверить, что файл успешно загружен присутствует 'ID' файла, файл начинается с '/api/file/', длина файла 37 символов")
    public static void validateUploadResponse(FileUploadResult response) {

        SoftAssertions softly = new SoftAssertions();

        String fileId = response.getFileId();
        String fileUrl = response.getFileUrl();

        softly.assertThat(fileId)
                .as("Проверить, что файлу присвоен ID")
                .isNotBlank();

        if (fileId != null && !fileId.isBlank()) {
            softly.assertThat(UUID.fromString(fileId))
                    .as("fileId должен быть валидным UUID")
                    .isNotNull();
        }

        softly.assertThat(fileUrl)
                .as("Проверить, что длина fileId должна быть 37 символов")
                .isEqualTo(36);

        softly.assertThat(fileUrl)
                .as("Проверить, что файлу присвоен URL, присутствует ID файла")
                .isNotBlank()
                .startsWith("/api/file/")
                .contains(fileId);

        softly.assertAll();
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
