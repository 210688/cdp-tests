package steps;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;

import java.io.IOException;

import static authorization.spec.AuthSpec.givenServiceUserCdpV2;
import static data.endpoints.ConstructorFormEndpoint.ADD_FILTERS_ENDPOINT;
import static data.endpoints.ConstructorFormEndpoint.SAVE_OBJECT_PIVOT_ENDPOINT;
import static data.enums.loadTestFiles.DocumentValueProviderCF.getDocumentValueCF;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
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

                Response response = givenServiceUserCdpV2()
                        .body(filledJson)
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
