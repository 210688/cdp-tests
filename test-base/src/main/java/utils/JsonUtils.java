package utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.qameta.allure.Allure.step;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

public class JsonUtils {
    public static void checkingJsonResponseFromServer(String stepDescription, String expectedResponse, Response response) {
        step(stepDescription, () -> {
            if (expectedResponse == null || expectedResponse.isEmpty()) {
                throw new IllegalArgumentException("Ожидаемый JSON пустой!");
            }

            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.getBody().asString());

            assertThat(actualJson, equalTo(expectedJson));
        });
    }

    public static void checkFixJsonResponseFromServer(String stepDescription, String expectedResponse, Response response) {
        step(stepDescription, () -> {
            if (expectedResponse == null || expectedResponse.isEmpty()) {
                throw new IllegalArgumentException("Ожидаемый JSON пустой!");
            }
            try {
                ObjectMapper mapper = new ObjectMapper();

                String fixedExpectedResponse = fixJson(expectedResponse);
                String fixedActualResponse = fixJson(response.getBody().asString());

                JsonNode expectedJson = mapper.readTree(fixedExpectedResponse);
                JsonNode actualJson = mapper.readTree(fixedActualResponse);

                assertThat(actualJson, equalTo(expectedJson));
            } catch (Exception e) {
                throw new RuntimeException("Ошибка при обработке JSON: " + e.getMessage(), e);
            }

        });
    }

    private static String fixJson(String json) {
        Pattern pattern = Pattern.compile("([\\w\\d_]+)(?=\\s*:)");
        Matcher matcher = pattern.matcher(json);
        return matcher.replaceAll("\"$1\"");
    }
}
