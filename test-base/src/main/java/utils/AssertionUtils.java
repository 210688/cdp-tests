package utils;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import io.restassured.response.Response;
import org.assertj.core.api.Assertions;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class AssertionUtils {

    public static class JsonAssertions {

        private static final ObjectMapper mapper = new ObjectMapper();

        public static <T> void checkJsonEquality(String stepDescription, T expected, T actual) {
            step(stepDescription, () -> {
                JsonNode expectedJson = convertToJsonNode(expected);
                JsonNode actualJson = convertToJsonNode(actual);
                assertThat(actualJson.toString()).isEqualToIgnoringWhitespace(expectedJson.toString());
            });
        }

        public static <T> void checkJsonBlockEqualityArray(
                String stepDescription, T expectedBlock, T actualResponse, String filterKey, String filterValue) {
            step(stepDescription, () -> {
                JsonNode expectedJsonBlock = convertToJsonNode(expectedBlock);
                JsonNode actualJsonNode = convertToJsonNode(actualResponse);

                // Извлекаем массив "content" из ответа
                JsonNode actualContentArray = actualJsonNode.get("content");
                if (actualContentArray == null || !actualContentArray.isArray()) {
                    throw new IllegalArgumentException("В ответе отсутствует массив 'content'");
                }

                // Ищем объект по ключу в массиве content
                JsonNode filteredBlock = findJsonObjectByKey(actualContentArray, filterKey, filterValue);

                // Сравниваем найденный объект с ожидаемым
                assertThat(filteredBlock.toString())
                        .isEqualToIgnoringWhitespace(expectedJsonBlock.toString());
            });
        }

        public static <T> void checkXmlEquality(String stepDescription, String expectedResponse, Response response) {
            step(stepDescription, () -> {
                XmlMapper xmlMapper = new XmlMapper();
                JsonNode expectedJson = xmlMapper.readTree(expectedResponse);
                JsonNode actualJson = xmlMapper.readTree(response.getBody().asString());
                assertEquals(expectedJson, actualJson);
            });
        }

        public static void checkZipEquality(String stepDescription, String expectedZip, String actualZip) {
            step(stepDescription, () -> {
                // Распарсить expected ZIP
                Map<String, String> expectedJsons = new HashMap<>();
                try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(expectedZip.getBytes(StandardCharsets.ISO_8859_1)))) {
                    ZipEntry entry;
                    while ((entry = zis.getNextEntry()) != null) {
                        if (!entry.isDirectory() && entry.getName().endsWith(".json")) {
                            String content = new String(zis.readAllBytes());
                            expectedJsons.put(entry.getName(), content);
                        }
                    }
                } catch (IOException e) {
                    throw new RuntimeException("Ошибка извлечения expected ZIP", e);
                }

                // Распарсить actual ZIP
                Map<String, String> actualJsons = new HashMap<>();
                try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(actualZip.getBytes(StandardCharsets.ISO_8859_1)))) {
                    ZipEntry entry;
                    while ((entry = zis.getNextEntry()) != null) {
                        if (!entry.isDirectory() && entry.getName().endsWith(".json")) {
                            String content = new String(zis.readAllBytes());
                            actualJsons.put(entry.getName(), content);
                        }
                    }
                } catch (IOException e) {
                    throw new RuntimeException("Ошибка извлечения actual ZIP", e);
                }

                // Сравнить JSON (по аналогии с checkJsonEquality)
                ObjectMapper mapper = new ObjectMapper();
                for (String fileName : expectedJsons.keySet()) {
                    Assertions.assertThat(actualJsons)
                            .as("ZIP должен содержать файл " + fileName)
                            .containsKey(fileName);

                    try {
                        JsonNode expectedJson = mapper.readTree(expectedJsons.get(fileName));
                        JsonNode actualJson = mapper.readTree(actualJsons.get(fileName));
                        Assertions.assertThat(actualJson.toString())
                                .as("Содержимое файла " + fileName + " должно совпадать")
                                .isEqualToIgnoringWhitespace(expectedJson.toString());
                    } catch (IOException e) {
                        throw new RuntimeException("Ошибка парсинга JSON для " + fileName, e);
                    }
                }
            });
        }

        public static <T> void checkJsonPartialEquality(String stepDescription, T expected, T actual, String jsonPath) {
            step(stepDescription, () -> {
                JsonNode expectedJson = extractJsonPart(convertToJsonNode(expected), jsonPath);
                JsonNode actualJson = extractJsonPart(convertToJsonNode(actual), jsonPath);
                assertThat(actualJson.toString()).isEqualToIgnoringWhitespace(expectedJson.toString());
            });
        }

        public static <T> void checkJsonBlockEqualityExcludingField(
                String stepDescription, T expectedBlock, T actualArray, String filterKey, String filterValue, String excludeField) {
            step(stepDescription, () -> {
                JsonNode expectedJsonBlock = removeField(convertToJsonNode(expectedBlock), excludeField);
                JsonNode actualJsonArray = convertToJsonNode(actualArray);
                JsonNode filteredBlock = findJsonObjectByKey(actualJsonArray, filterKey, filterValue);
                JsonNode filteredActualBlock = removeField(filteredBlock, excludeField);

                assertThat(filteredActualBlock.toString())
                        .isEqualToIgnoringWhitespace(expectedJsonBlock.toString());
            });
        }

        public static <T> void checkJsonBlockEqualityExcludingFields(
                String stepDescription, T expectedBlock, T actualArray, String... excludeFields) {
            step(stepDescription, () -> {
                JsonNode expectedJsonBlock = removeFields(convertToJsonNode(expectedBlock), excludeFields);
                JsonNode actualJsonArray = convertToJsonNode(actualArray);
                JsonNode filteredActualBlock = removeFields(actualJsonArray, excludeFields);

                assertThat(filteredActualBlock.toString())
                        .isEqualToIgnoringWhitespace(expectedJsonBlock.toString());
            });
        }

        private static JsonNode removeFields(JsonNode jsonNode, String... fields) {
            if (jsonNode.isObject()) {
                ObjectNode objectNode = (ObjectNode) jsonNode;
                for (String field : fields) {
                    objectNode.remove(field);
                }
            }
            jsonNode.forEach(node -> removeFields(node, fields));
            return jsonNode;
        }


        public static <T> void checkJsonBlockEquality(
                String stepDescription, T expectedBlock, T actualArray, String filterKey, String filterValue) {
            step(stepDescription, () -> {
                JsonNode expectedJsonBlock = convertToJsonNode(expectedBlock);
                JsonNode actualJsonArray = convertToJsonNode(actualArray);
                JsonNode filteredBlock = findJsonObjectByKey(actualJsonArray, filterKey, filterValue);
                assertThat(filteredBlock.toString())
                        .isEqualToIgnoringWhitespace(expectedJsonBlock.toString());
            });
        }


        public static <T> void checkJsonBlockEqualityAttributes(

                String stepDescription, T expectedBlock, T actualArray, String filterKey, String filterValue) {
            step(stepDescription, () -> {
                JsonNode expectedJsonBlock = convertToJsonNode(expectedBlock);
                JsonNode actualJsonArray = convertToJsonNode(actualArray);


                // Проверяем, что actualJsonArray - это массив и не пустой
                if (!actualJsonArray.isArray() || actualJsonArray.size() == 0) {
                    throw new IllegalArgumentException("Входной actualArray должен быть непустым массивом");
                }

                // Извлекаем первый объект из массива
                JsonNode firstObject = actualJsonArray.get(0);
                if (!firstObject.isObject()) {
                    throw new IllegalArgumentException("Первый элемент массива actualArray должен быть объектом");
                }

                // Извлекаем массив "attributes" из первого объекта
                JsonNode actualAttributesArray = firstObject.get("attributes");
                if (actualAttributesArray == null || !actualAttributesArray.isArray()) {
                    throw new IllegalArgumentException("В первом объекте массива отсутствует массив 'attributes'");
                }

                // Сравниваем найденный объект с ожидаемым

                JsonNode filteredBlock;
                if (expectedJsonBlock.has("catalogEntryId")) {

                    String catalogEntryId = expectedJsonBlock.get("catalogEntryId").asText();
                    JsonNode catalogEntry = findJsonObjectByKey(actualJsonArray, "id", catalogEntryId);
                    if (catalogEntry == null || !catalogEntry.has("attributes")) {
                        throw new IllegalArgumentException("Catalog entry not found or has no attributes for catalogEntryId: " + catalogEntryId);
                    }
                    JsonNode attributes = catalogEntry.get("attributes");
                    String attributeId = expectedJsonBlock.get("id").asText();
                    filteredBlock = findJsonObjectByKey(attributes, "id", attributeId);
                    if (filteredBlock == null) {
                        throw new IllegalArgumentException("Attribute not found for id: " + attributeId + " in catalogEntryId: " + catalogEntryId);
                    }
                } else {
                    filteredBlock = findJsonObjectByKey(actualJsonArray, filterKey, filterValue);               }


                assertThat(filteredBlock.toString())
                        .isEqualToIgnoringWhitespace(expectedJsonBlock.toString());
            });
        }

        private static <T> JsonNode convertToJsonNode(T object) throws JsonProcessingException {
            if (object instanceof String) {
                return mapper.readTree((String) object);
            } else if (object instanceof Response) {
                return mapper.readTree(((Response) object).asString());
            } else {
                return mapper.valueToTree(object);
            }
        }

        private static JsonNode extractJsonPart(JsonNode jsonNode, String jsonPath) {
            String[] pathParts = jsonPath.split("\\.");
            JsonNode currentNode = jsonNode;
            for (String part : pathParts) {
                currentNode = currentNode.path(part);
                if (currentNode.isMissingNode()) {
                    throw new IllegalArgumentException("Invalid JSON path: " + jsonPath);
                }
            }
            return currentNode;
        }

    }

    private static JsonNode removeField(JsonNode jsonNode, String fieldName) {
        if (jsonNode.isObject()) {
            ((ObjectNode) jsonNode).remove(fieldName);
        }
        return jsonNode;
    }

    private static JsonNode findJsonObjectByKey(JsonNode arrayNode, String key, String value) {
        if (!arrayNode.isArray()) {
            throw new IllegalArgumentException("JSON не является массивом");
        }
        for (JsonNode node : arrayNode) {
            JsonNode keyNode = node.path(key); //Получить значение по ключу
            if (keyNode.isTextual() && keyNode.asText().equals(value)) {
                return node;
            }
        }
        throw new IllegalArgumentException("Не найден соответствующий объект: " + key + " и значение: " + value);
    }
}