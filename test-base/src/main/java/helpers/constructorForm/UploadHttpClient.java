package helpers.constructorForm;

import io.restassured.response.Response;

import java.nio.file.Path;

import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static io.restassured.http.ContentType.MULTIPART;
import static utils.constructorFormUtils.MimeTypeResolver.resolve;

public class UploadHttpClient {

    private UploadHttpClient() {
    }

    public static <T> T upload(
            String url,
            Path file,
            int expectedStatusCode,
            Class<T> responseClass
    ) {

        String mimeType = resolve(file);

        Response response = givenAs()
                .contentType(MULTIPART)
                .multiPart("formFile", file.toFile(), mimeType)
                .post(url)
                .then()
                .extract()
                .response();

        checkStatusCode(response.statusCode(), expectedStatusCode);

        return response.as(responseClass);
    }

    public static Response uploadWithoutFile(
            String url,
            int expectedStatusCode
    ) {

        Response response = givenAs()
                .contentType(MULTIPART)
                .post(url)
                .then()
                .extract()
                .response();

        checkStatusCode(response.statusCode(), expectedStatusCode);

        return response;
    }

    public static Response upload(
            String url,
            Path file,
            int expectedStatusCode
    ) {

        String mimeType = resolve(file);

        Response response = givenAs()
                .contentType(MULTIPART)
                .multiPart("formFile", file.toFile(), mimeType)
                .post(url)
                .then()
                .extract()
                .response();

        checkStatusCode(response.statusCode(), expectedStatusCode);

        return response;
    }
}
