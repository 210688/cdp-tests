package utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.qameta.allure.Allure.step;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;


public class JsonUtils {

    private static final ObjectMapper mapper = new ObjectMapper();
    private static final Logger logger = LoggerFactory.getLogger(JsonUtils.class);

    public static <T> T jsonStringToObject(String jsonString, Class<T> tClass) throws JsonDeserializationException {
        if (jsonString == null || jsonString.isEmpty()) {
            logger.warn("Пустая или null JSON строка передана для десериализации в объект типа: {}", tClass.getName());
            throw new JsonDeserializationException("Пустая или null JSON строка не может быть десериализована");
        }

        T entity;
        try {
            logger.info("Попытка десериализовать JSON строку в объект типа: {}", tClass.getName());
            entity = new ObjectMapper().readValue(jsonString, tClass);
            logger.info("Успешно десериализована JSON строка в объект типа: {}", tClass.getName());
        } catch (JsonProcessingException e) {
            logger.error("Не удалось десериализовать JSON строку в объект типа: {}", tClass.getName(), e);
            throw new RuntimeException("Ошибка десериализации JSON строки", e);
        }
        return entity;
    }

    public static class JsonDeserializationException extends Exception {
        public JsonDeserializationException(String message) {
            super(message);
        }
    }

    public static <T> List<T> jsonStringToListObjects(String jsonString, Class<T> tClass) {
        try {
            logger.info("Парсинг JSON: {}", jsonString);
            return mapper.readValue(jsonString, mapper.getTypeFactory().constructCollectionType(List.class, tClass));
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Ошибка при парсинге JSON строки", e);
        }
    }

    public static <T> T jsonFileToObject(String filePath, Class<T> tClass) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            logger.info("Попытка десериализовать JSON файл в объект типа: {}", tClass.getName());
            String jsonContent = Files.readString(Path.of(filePath));
            return objectMapper.readValue(jsonContent, tClass);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка десериализации JSON файла", e);
        }
    }

    public static <T> String jsonObjectToString(T jsonData) {
        String jsonAsString;
        try {
            jsonAsString = new ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(jsonData);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return jsonAsString;
    }

    public static void checkJsonModel(String expectedJsonString, Response response) {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode expectedJson;
        JsonNode actualJson;
        try {
            expectedJson = mapper.readTree(expectedJsonString);
            actualJson = mapper.readTree(response.getBody().asString());
        } catch (IOException e) {
            throw new IllegalArgumentException("Ошибка парсинга JSON", e);
        }
        assertEqualsJson(expectedJson, actualJson);
    }

    private static void assertEqualsJson(JsonNode expectedJson, JsonNode actualJson) {
        StringBuilder differences = new StringBuilder();
        differenceFindJson(expectedJson, actualJson, differences, "");
        if (!differences.isEmpty()) {
            throw new AssertionError("В ожидаемом и актуальном JSON есть различия:\n" + differences.toString());
        }
    }

    private static void differenceFindJson(JsonNode expectedJson, JsonNode actualJson, StringBuilder differences, String path) {
        if (!expectedJson.equals(actualJson)) {
            if (expectedJson.isObject() && actualJson.isObject()) {
                Iterator<Map.Entry<String, JsonNode>> expectedFields = expectedJson.fields();
                while (expectedFields.hasNext()) {
                    Map.Entry<String, JsonNode> expectedField = expectedFields.next();
                    String fieldName = expectedField.getKey();
                    JsonNode expectedValue = expectedField.getValue();
                    JsonNode actualValue = actualJson.get(fieldName);

                    differenceFindJson(expectedValue, actualValue, differences, path + "/" + fieldName);
                }
            } else if (expectedJson.isArray() && actualJson.isArray()) {
                int size = expectedJson.size();
                for (int i = 0; i < size; i++) {
                    differenceFindJson(expectedJson.get(i), actualJson.get(i), differences, path + "[" + i + "]");
                }
            } else {
                if (!expectedJson.equals(actualJson)) {
                    differences.append("Разница в строке ").append(path)
                            .append(": ожидается ")
                            .append(expectedJson)
                            .append(" актуальная ")
                            .append(actualJson)
                            .append("\n");
                }
            }
        }
    }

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