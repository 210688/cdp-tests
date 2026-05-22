package utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import io.qameta.allure.Allure;
import io.restassured.response.Response;
import org.assertj.core.api.Assertions;
import utils.allure.AllureJsonAttachments;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Fail.fail;
import static org.junit.jupiter.api.Assertions.assertEquals;

public final class AssertionUtils {

    private AssertionUtils() {
    }

    /**
     * Набор JSON/XML/ZIP-ассертов для автотестов.
     *
     * <p>Поддерживает сравнение:
     * - полного JSON
     * - части JSON по jsonPath
     * - элемента массива по ключу
     * - элемента внутри attributes (вложенные структуры)
     * - XML (через преобразование в JsonNode)
     * - ZIP с json-файлами внутри
     */
    public static final class JsonAssertions {

        private JsonAssertions() {
        }

        private static final ObjectMapper mapper = new ObjectMapper();

        /**
         * Проверяет полное структурное равенство двух JSON (порядок полей не важен).
         *
         * @param stepDescription описание шага для Allure
         * @param expected        ожидаемый JSON (String/Response/JsonNode/POJO)
         * @param actual          фактический JSON (String/Response/JsonNode/POJO)
         */
        public static <T> void checkJsonEquality(String stepDescription, T expected, T actual) {
            step(stepDescription, () -> {
                JsonNode expectedJson = convertToJsonNode(expected);
                JsonNode actualJson = convertToJsonNode(actual);
                assertThat(actualJson).isEqualTo(expectedJson);
            });
        }

        /**
         * Проверяет равенство части JSON по-заданному jsonPath (пример: data.items.1.values).
         *
         * @param stepDescription описание шага для Allure
         * @param expected        ожидаемый JSON (String/Response/JsonNode/POJO)
         * @param actual          фактический JSON (String/Response/JsonNode/POJO)
         * @param jsonPath        путь до сравниваемой части JSON
         */
        public static <T> void checkJsonPartialEquality(String stepDescription, T expected, T actual, String jsonPath) {
            step(stepDescription, () -> {
                JsonNode expectedJson = extractJsonPart(convertToJsonNode(expected), jsonPath);
                JsonNode actualJson = extractJsonPart(convertToJsonNode(actual), jsonPath);
                assertThat(actualJson).isEqualTo(expectedJson);
            });
        }




        /**
         * Ищет объект в JSON-массиве по filterKey/filterValue и сравнивает его с expectedBlock.
         *
         * @param stepDescription описание шага для Allure
         * @param expectedBlock   ожидаемый JSON-блок
         * @param actualArray     JSON-массив
         * @param filterKey       ключ поиска
         * @param filterValue     значение поиска
         */
        public static <T> void checkJsonBlockEquality(
                String stepDescription, T expectedBlock, T actualArray, String filterKey, String filterValue
        ) {
            step(stepDescription, () -> {
                JsonNode expectedJsonBlock = convertToJsonNode(expectedBlock);
                JsonNode actualJsonArray = convertToJsonNode(actualArray);

                JsonNode filteredBlock = findInArrayOrFail(actualJsonArray, filterKey, filterValue);

                assertThat(filteredBlock).isEqualTo(expectedJsonBlock);
            });
        }

        /**
         * Ищет объект в массиве "content" ответа и сравнивает его с expectedBlock.
         * Применяется для ответов вида {"content":[...]}.
         *
         * @param stepDescription описание шага для Allure
         * @param expectedBlock   ожидаемый JSON-блок
         * @param actualResponse  полный JSON-ответ
         * @param filterKey       ключ поиска в content
         * @param filterValue     значение поиска в content
         */
        public static <T> void checkJsonBlockEqualityArray(
                String stepDescription, T expectedBlock, T actualResponse, String filterKey, String filterValue
        ) {
            step(stepDescription, () -> {
                JsonNode expectedJsonBlock = convertToJsonNode(expectedBlock);
                JsonNode actualJsonNode = convertToJsonNode(actualResponse);

                JsonNode content = actualJsonNode == null ? null : actualJsonNode.get("content");
                if (content == null || !content.isArray()) {
                    fail("В ответе отсутствует массив 'content'");
                }

                JsonNode filteredBlock = findInArrayOrFail(content, filterKey, filterValue);

                assertThat(filteredBlock).isEqualTo(expectedJsonBlock);
            });
        }

        /**
         * Сравнивает JSON-блоки, игнорируя одно поле (например, id/items).
         *
         * @param stepDescription описание шага для Allure
         * @param expectedBlock   ожидаемый блок
         * @param actualArray     фактический массив
         * @param filterKey       ключ поиска
         * @param filterValue     значение поиска
         * @param excludeField    поле, которое нужно исключить перед сравнением
         */
        public static <T> void checkJsonBlockEqualityExcludingField(
                String stepDescription,
                T expectedBlock,
                T actualArray,
                String filterKey,
                String filterValue,
                String excludeField
        ) {
            step(stepDescription, () -> {
                JsonNode expectedJsonBlock = removeFields(convertToJsonNode(expectedBlock), excludeField);
                JsonNode actualJsonArray = convertToJsonNode(actualArray);

                JsonNode filteredBlock = findInArrayOrFail(actualJsonArray, filterKey, filterValue);
                JsonNode filteredActualBlock = removeFields(filteredBlock, excludeField);

                assertThat(filteredActualBlock).isEqualTo(expectedJsonBlock);
            });
        }

        /**
         * Сравнивает два JSON, игнорируя набор полей (рекурсивно удаляем их во всех объектах).
         *
         * @param stepDescription описание шага для Allure
         * @param expectedBlock   ожидаемый JSON
         * @param actual          фактический JSON
         * @param excludeFields   поля, которые нужно исключить перед сравнением
         */
        public static <T> void checkJsonBlockEqualityExcludingFields(
                String stepDescription, T expectedBlock, T actual, String... excludeFields
        ) {
            step(stepDescription, () -> {
                JsonNode expectedJson = removeFields(convertToJsonNode(expectedBlock), excludeFields);
                JsonNode actualJson = removeFields(convertToJsonNode(actual), excludeFields);
                assertThat(actualJson).isEqualTo(expectedJson);
            });
        }

        /**
         * Проверяет равенство XML (преобразование в JsonNode с XmlMapper).
         *
         * @param stepDescription  описание шага для Allure
         * @param expectedResponse ожидаемый XML
         * @param response         фактический Response
         */
        public static void checkXmlEquality(
                String stepDescription,
                String expectedResponse,
                Response response
        ) {
            step(stepDescription, () -> {
                XmlMapper xmlMapper = new XmlMapper();
                JsonNode expectedJson = xmlMapper.readTree(expectedResponse);
                JsonNode actualJson = xmlMapper.readTree(response.getBody().asString());
                assertEquals(expectedJson, actualJson);
            });
        }

        /**
         * Сравнивает два ZIP (строки), ожидая внутри json-файлы. Для каждого json-файла сравнивает содержимое.
         *
         * @param stepDescription описание шага для Allure
         * @param expectedZip     expected ZIP как строка
         * @param actualZip       actual ZIP как строка
         */
        public static void checkZipEquality(String stepDescription, String expectedZip, String actualZip) {
            step(stepDescription, () -> {
                Map<String, String> expectedJsons = unzipJsonFiles(expectedZip, "expected");
                Map<String, String> actualJsons = unzipJsonFiles(actualZip, "actual");

                ObjectMapper localMapper = new ObjectMapper();
                for (String fileName : expectedJsons.keySet()) {
                    Assertions.assertThat(actualJsons)
                            .as("ZIP должен содержать файл " + fileName)
                            .containsKey(fileName);

                    try {
                        JsonNode expectedJson = localMapper.readTree(expectedJsons.get(fileName));
                        JsonNode actualJson = localMapper.readTree(actualJsons.get(fileName));
                        Assertions.assertThat(actualJson).as("Содержимое файла " + fileName + " должно совпадать")
                                .isEqualTo(expectedJson);
                    } catch (IOException e) {
                        throw new RuntimeException("Ошибка парсинга JSON для " + fileName, e);
                    }
                }
            });
        }

        /**
         * Универсальная проверка JSON-блока:
         * <ul>
         *   <li>Если expected содержит catalogEntryId — ищет атрибут внутри конкретной записи каталога</li>
         *   <li>Иначе — ищет объект по ключу либо на верхнем уровне массива, либо внутри attributes у всех элементов</li>
         * </ul>
         *
         * <p>При падении прикладывает Allure attachments: expected.json, actual.json, found.json (если найден),
         * и context.txt (с параметрами поиска и диагностикой).
         *
         * @param stepDescription описание шага для Allure
         * @param expectedBlock   ожидаемый JSON-блок
         * @param actualArray     JSON-массив ответа
         * @param filterKey       ключ поиска
         * @param filterValue     значение поиска
         */
        public static <T> void checkJsonBlockEqualityAttributes(
                String stepDescription,
                T expectedBlock,
                T actualArray,
                String filterKey,
                String filterValue
        ) {
            step(stepDescription, () -> {
                JsonNode expectedRaw = convertToJsonNode(expectedBlock);
                JsonNode actualRaw = convertToJsonNode(actualArray);

                JsonNode found = null;

                Allure.parameter("filterKey", filterKey);
                Allure.parameter("filterValue", filterValue);

                try {
                    // Гарантируем non-null (это понимают IDE/Sonar)
                    JsonNode expected = java.util.Objects.requireNonNull(
                            expectedRaw,
                            "expectedBlock не удалось преобразовать в JSON (null)"
                    );

                    JsonNode actual = java.util.Objects.requireNonNull(
                            actualRaw,
                            "actualArray не удалось преобразовать в JSON (null)"
                    );

                    if (!actual.isArray() || actual.isEmpty()) {
                        fail("actualArray должен быть непустым JSON-массивом");
                    }

                    if (expected.hasNonNull("catalogEntryId")) {
                        Allure.parameter("catalogEntryId", expected.path("catalogEntryId").asText());
                        Allure.parameter("attributeId", expected.path("id").asText());
                    }

                    found = expected.hasNonNull("catalogEntryId")
                            ? findAttributeInSpecificEntry(actual, expected)
                            : findOnTopLevelOrInAnyAttributes(actual, filterKey, filterValue);

                    assertThat(found).isEqualTo(expected);

                } catch (AssertionError | RuntimeException e) {
                    AllureJsonAttachments.attachOnMismatch(
                            filterKey, filterValue, expectedRaw, actualRaw, found
                    );
                    throw e;
                }
            });
        }

        /**
         * Преобразует объект в JsonNode. Поддерживает String, Response, JsonNode и POJO.
         * При ошибке падает AssertionError.
         */
        private static JsonNode convertToJsonNode(Object object) {
            try {
                if (object == null) {
                    return null;
                }
                if (object instanceof JsonNode) {
                    return (JsonNode) object;
                }
                if (object instanceof String) {
                    return mapper.readTree((String) object);
                }
                if (object instanceof Response) {
                    return mapper.readTree(((Response) object).asString());
                }
                return mapper.valueToTree(object);
            } catch (Exception e) {
                throw new AssertionError("Не удалось преобразовать объект в JsonNode: " + object, e);
            }
        }

        /**
         * Извлекает часть JsonNode
         */
        private static JsonNode extractJsonPart(JsonNode jsonNode, String jsonPath) {
            JsonNode currentNode = Objects.requireNonNull(
                    jsonNode,
                    "Нельзя извлечь jsonPath из null JsonNode: " + jsonPath
            );

            String[] pathParts = jsonPath.split("\\.");
            for (String part : pathParts) {
                currentNode = currentNode.path(part);
                if (currentNode.isMissingNode()) {
                    fail("Invalid JSON path: " + jsonPath);
                }
            }
            return currentNode;
        }


        /**
         * Рекурсивно удаляет указанные поля из всех объектов в дереве JsonNode.
         * ВАЖНО: модифицирует переданный JsonNode на месте.
         */
        private static JsonNode removeFields(JsonNode jsonNode, String... fields) {
            if (jsonNode == null) return null;

            if (jsonNode.isObject()) {
                ObjectNode objectNode = (ObjectNode) jsonNode;
                for (String field : fields) {
                    objectNode.remove(field);
                }
            }
            jsonNode.forEach(node -> removeFields(node, fields));
            return jsonNode;
        }

        /**
         * Мягкий поиск объекта в JSON-массиве по key/value (сравнение через asText()).
         * Возвращает null, если не найдено.
         */
        private static JsonNode findInArray(JsonNode arrayNode, String key, String value) {
            if (arrayNode == null || !arrayNode.isArray()) return null;

            for (JsonNode node : arrayNode) {
                if (node == null || !node.isObject()) continue;

                JsonNode keyNode = node.get(key);
                if (keyNode != null && !keyNode.isNull() && value.equals(keyNode.asText())) {
                    return node;
                }
            }
            return null;
        }

        /**
         * Строгий поиск объекта в JSON-массиве по key/value. Если массив не является таковым или объект не найден — падает.
         */
        private static JsonNode findInArrayOrFail(JsonNode arrayNode, String key, String value) {
            if (arrayNode == null || !arrayNode.isArray()) {
                fail("JSON не является массивом (ожидался массив для поиска " + key + "=" + value + ")");
            }
            JsonNode found = findInArray(arrayNode, key, value);
            if (found == null) {
                fail("Не найден соответствующий объект: " + key + "=" + value);
            }
            return found;
        }

        /**
         * Ищет совпадение key/value внутри массива attributes у каждого элемента верхнего массива.
         * Возвращает найденный атрибут или null.
         */
        private static JsonNode findInAllAttributes(JsonNode actualArray, String key, String value) {
            if (actualArray == null || !actualArray.isArray()) return null;

            for (JsonNode entry : actualArray) {
                if (entry == null || !entry.isObject()) continue;

                JsonNode attrs = entry.get("attributes");
                JsonNode found = findInArray(attrs, key, value);
                if (found != null) return found;
            }
            return null;
        }

        /**
         * Ищет атрибут (expected.id) внутри конкретной записи каталога (expected.catalogEntryId).
         */
        private static JsonNode findAttributeInSpecificEntry(JsonNode actualArray, JsonNode expected) {
            Objects.requireNonNull(expected, "expected is null");

            JsonNode catalogEntryIdNode = expected.get("catalogEntryId");
            assertThat(catalogEntryIdNode)
                    .as("expected должен содержать поле catalogEntryId")
                    .isNotNull();

            String catalogEntryId = catalogEntryIdNode.asText();

            JsonNode catalogEntry = findInArray(actualArray, "id", catalogEntryId);
            assertThat(catalogEntry)
                    .as("Запись каталога не найдена: catalogEntryId=%s", catalogEntryId)
                    .isNotNull();

            JsonNode attributes = catalogEntry.get("attributes");
            assertThat(attributes)
                    .as("У записи каталога нет массива attributes: catalogEntryId=%s", catalogEntryId)
                    .isNotNull();
            assertThat(attributes.isArray())
                    .as("attributes должен быть массивом: catalogEntryId=%s", catalogEntryId)
                    .isTrue();

            String attributeId = expected.path("id").asText(null);
            assertThat(attributeId)
                    .as("expected содержит catalogEntryId, но не содержит id атрибута")
                    .isNotBlank();

            JsonNode attribute = findInArray(attributes, "id", attributeId);
            assertThat(attribute)
                    .as("Атрибут не найден: id=%s в catalogEntryId=%s", attributeId, catalogEntryId)
                    .isNotNull();

            return attribute;
        }

        /**
         * Универсальный поиск по key/value:
         * 1) на верхнем уровне массива
         * 2) если не найдено — внутри attributes у всех элементов
         */
        private static JsonNode findOnTopLevelOrInAnyAttributes(JsonNode actualArray, String key, String value) {
            JsonNode found = findInArray(actualArray, key, value);
            if (found != null) return found;

            found = findInAllAttributes(actualArray, key, value);
            if (found != null) return found;

            fail("Не найден объект ни на верхнем уровне, ни в attributes: " + key + "=" + value);
            return null;
        }

        private static Map<String, String> unzipJsonFiles(String zip, String label) {
            Map<String, String> json = new HashMap<>();
            try (ZipInputStream zis = new ZipInputStream(
                    new ByteArrayInputStream(zip.getBytes(StandardCharsets.ISO_8859_1)))) {
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    if (!entry.isDirectory() && entry.getName().endsWith(".json")) {
                        String content = new String(zis.readAllBytes());
                        json.put(entry.getName(), content);
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException("Ошибка извлечения " + label + " ZIP", e);
            }
            return json;
        }
    }
}
