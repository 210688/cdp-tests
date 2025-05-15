package pages.json;

import io.restassured.response.Response;

import static io.qameta.allure.Allure.step;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class JsonSchemaValidator {

    public static void assertJsonSchemaMatches(Response response, String jsonSchemaPath) {
        step("Проверить, что тело ответа содержит JSON схему", () -> {
            response
                    .then()
                    .assertThat()
                    .body(matchesJsonSchemaInClasspath(jsonSchemaPath));

        });
    }
}
