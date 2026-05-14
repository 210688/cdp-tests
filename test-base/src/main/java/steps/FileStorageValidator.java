package steps;

import io.restassured.response.Response;
import models.constructorForm.FileUploadResult;
import models.dictionary.FileUploadDto;

import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;
import static data.endpoints.ConstructorFormEndpoint.ADD_FILE_FOR_DICTIONARY_ENDPOINT;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static io.restassured.http.ContentType.MULTIPART;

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
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(FileUploadResult.class);
        });
    }
}
