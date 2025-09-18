package steps;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import models.constructorForm.FileUploadResult;
import models.dictionary.FileUploadDto;

import static authorization.spec.AuthSpec.givenServiceUserCdpV2;
import static data.endpoints.ConstructorFormEndpoint.ADD_FILE_FOR_DICTIONARY_ENDPOINT;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static io.restassured.http.ContentType.MULTIPART;
import static org.assertj.core.api.Assertions.assertThat;

public class FileStorageValidator {

    public static FileUploadResult loadFileInDictionaryCell(String storageType, String fileName,
                                                         FileUploadDto request, int expectedHttpStatusCode ) {
        String url = ADD_FILE_FOR_DICTIONARY_ENDPOINT.getUrlTwoWithValue(storageType, fileName);

        return step("Загрузить файл в ячейку словаря", () -> {
            Response response = givenServiceUserCdpV2()
                    .contentType(MULTIPART)
                    .multiPart("ElementId", request.getElementId() )
                    .multiPart("AttributeId", request.getAttributeId() )
                    .multiPart("MetaObjectId", request.getMetaObjectId())
                    .multiPart("MetaObjectType", request.getMetaObjectType())
                    .multiPart("formFile", request.getFormFile(), "application/text/plain")
                    .post(url)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(FileUploadResult.class);
        });
    }

    public static void validateUploadResponse(FileUploadResult response) {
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
