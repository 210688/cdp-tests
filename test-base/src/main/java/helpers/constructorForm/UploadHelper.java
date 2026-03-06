package helpers.constructorForm;

import io.restassured.response.Response;

import java.nio.file.Path;

import static authorization.constructorForm2.spec.AuthorizationSpec.getConstructorForm2ServiceUser;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static io.restassured.http.ContentType.MULTIPART;
import static utils.constructorFormUtils.MimeTypeResolver.resolve;

public class UploadHelper {

    private UploadHelper() {
    }

    public static <T> T doUpload(String stepName,
                                 String url,
                                 Path fileToUpload,
                                 int httpStatusCode,
                                 Class<T> responseClass) {

        String mimeType = resolve(fileToUpload);

        return step(stepName, () -> {
            Response response = getConstructorForm2ServiceUser()
                    .contentType(MULTIPART)
                    .multiPart("formFile", fileToUpload.toFile(), mimeType)
                    .post(url)
                    .then()
                    .log().all()
                    .extract()
                    .response();

            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(responseClass);
        });
    }

    public static Response doUploadWithoutFile(String stepName, String url) {
        return step(stepName, () ->
                getConstructorForm2ServiceUser()
                        .contentType(MULTIPART)
                        .post(url)
                        .then()
                        .log().all()
                        .extract()
                        .response()
        );
    }

    public static String joinUrl(String base, String segment) {
        if (base == null) base = "";
        if (segment == null) segment = "";

        boolean baseEnds = base.endsWith("/");
        boolean segStarts = segment.startsWith("/");

        if (baseEnds && segStarts) return base + segment.substring(1);
        if (!baseEnds && !segStarts) return base + "/" + segment;
        return base + segment;
    }
}
