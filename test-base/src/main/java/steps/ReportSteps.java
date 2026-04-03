package steps;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;

import java.io.IOException;

import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;
import static data.endpoints.ConstructorFormEndpoint.ADD_FILTERS_ENDPOINT;
import static data.enums.loadTestFiles.DocumentValueProviderCF.getDocumentValueCF;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static utils.FileUtils.readStringFromFile;

public class ReportSteps {

    public static void addFiltersAnd(int dictId, int savedAsDictId, int httpStatusCode) {
        step(("Добавить фильтр И"), () -> {
            try {
                String url = ADD_FILTERS_ENDPOINT.getUrl();
                String template = readStringFromFile(getDocumentValueCF("ADD_FILTERS_AND"));

                String filledJson = template
                        .replace("{{savedAsDictId}}", String.valueOf(savedAsDictId))
                        .replace("{{dictId}}", String.valueOf(dictId));

                new ObjectMapper().readTree(filledJson);

                Response response = givenAs()
                        .body(filledJson)
                        .log().body()
                        .post(url)
                        .then()
                        .log().all()
                        .extract()
                        .response();

                checkStatusCode(response.statusCode(), httpStatusCode);
                return response;

            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении или парсинге JSON шаблона", e);
            }
        });
    }
}
