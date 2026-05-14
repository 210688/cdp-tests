package steps;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.Param;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import models.cdp.roles.RoleModelItem;
import models.constructorForm.BackendErrorResponse;
import models.constructorForm.FolderDto;
import models.constructorForm.SuccessObjectDto;
import models.constructorForm.UserInfo;
import models.constructorForm.getObjectDicitonary.DictionaryItem;
import models.constructorForm.getObjectDicitonary.DictionaryStructure;
import models.constructorForm.objectForm.EntryDataSource;
import models.constructorForm.objectForm.ServerModelResponse;
import models.constructorForm.permissions.PermissionsDtoItem;
import models.constructorForm.validateShema.ValidateSchema;
import models.dictionary.ExpectedTypedValue;
import models.user.LoadTestUser;
import utils.SchemaUtils;

import java.io.File;
import java.text.MessageFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static io.qameta.allure.Allure.step;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static utils.SoftAssertUtils.assertAll;
import static utils.SoftAssertUtils.softAssertions;

public class AssertionService {
    private static final LoadTestUser LCS_AUTOTESTS = new LoadTestUser(12);
    private static final int NAME_COLUMN_INDEX = 1;

    public void checkCreateFolder(FolderDto actualFolderId) {
        step(MessageFormat.format("Проверить, что папка c ID {0} создана", actualFolderId.getId()), () -> {
            assertThat(actualFolderId.getId())
                    .overridingErrorMessage("Ошибка: Идентификатор папки отсутствует")
                    .isGreaterThan(0);
        });
    }

    public void checkCreateExternalDictionary(SuccessObjectDto externalDictionary, int expectedFolderId) {
        step(format("Проверить, что форма внешнего справочника c идентификатором %d создана в папке с ID %d",
                externalDictionary.getId(), externalDictionary.getParentId()), () -> {
            checkIdForm(externalDictionary, expectedFolderId);
        });
    }

    public void checkCreateDictionary(SuccessObjectDto actualDictionary, int expectedFolderId) {
        step(format("Проверить, что форма справочника c идентификатором %d создана в папке с ID %d",
                actualDictionary.getId(), actualDictionary.getParentId()), () -> {
            checkIdForm(actualDictionary, expectedFolderId);
        });
    }

    public void checkCreateCalendarDictionary(SuccessObjectDto actualCalendarDictionary, int expectedFolderId) {
        step(format("Проверить, что календарный справочник c идентификатором %d создан в папке с ID %d",
                actualCalendarDictionary.getId(), actualCalendarDictionary.getParentId()), () -> {
            checkIdForm(actualCalendarDictionary, expectedFolderId);
        });
    }

    public void checkCreateForm(SuccessObjectDto actualForm, int expectedFolderId) {
        step(format("Проверить, что форма c идентификатором %d создана в папке с ID %d",
                actualForm.getId(), actualForm.getParentId()), () -> {
            checkIdForm(actualForm, expectedFolderId);
        });
    }

    public void checkCreateReport(SuccessObjectDto actualReport, int expectedFolderId) {
        step(format("Проверить, что отчет c идентификатором %d создан в папке с ID %d",
                actualReport.getId(), actualReport.getParentId()), () -> {
            checkIdForm(actualReport, expectedFolderId);
        });
    }

    public void checkCreateIndicatorForm(SuccessObjectDto actualIndicator, int expectedFolderId) {
        step(format("Проверить, что форма показателя c идентификатором %d создана в папке с ID %d",
                actualIndicator.getId(), actualIndicator.getParentId()), () -> {
            checkIdForm(actualIndicator, expectedFolderId);
        });
    }

    public void checkCreateCalculationMethodForm(SuccessObjectDto actualCalculationMethod, int expectedFolderId) {
        step(format("Проверить, что форма методики расчета c идентификатором %d создана в папке с ID %d",
                actualCalculationMethod.getId(), actualCalculationMethod.getParentId()), () -> {
            checkIdForm(actualCalculationMethod, expectedFolderId);
        });
    }

    public void checkCreateResourceForm(SuccessObjectDto actualResource, int expectedFolderId) {
        step(format("Проверить, что форма ресурсов c идентификатором %d создана в папке с ID %d",
                actualResource.getId(), actualResource.getParentId()), () -> {
            checkIdForm(actualResource, expectedFolderId);
        });
    }

    public void checkCreateSourceConnectionForm(SuccessObjectDto actualSourceConnection, int expectedFolderId) {
        step(format("Проверить, что новое соединение с источником c идентификатором %d создано в папке с ID %d",
                actualSourceConnection.getId(), actualSourceConnection.getParentId()), () -> {
            checkIdForm(actualSourceConnection, expectedFolderId);
        });
    }

    public void checkCreateEventflow(SuccessObjectDto actualEventflow, int expectedFolderId) {
        step(format("Проверить, что новое уведомление c идентификатором %d создано в папке с ID %d",
                actualEventflow.getId(), actualEventflow.getParentId()), () -> {
            checkIdForm(actualEventflow, expectedFolderId);
        });
    }

    public void checkCreateGraph(SuccessObjectDto actualGraph, int expectedFolderId) {
        step(format("Проверить, что граф c идентификатором %d создан в папке с ID %d",
                actualGraph.getId(), actualGraph.getParentId()), () -> {
            checkIdForm(actualGraph, expectedFolderId);
        });
    }

    private void checkIdForm(SuccessObjectDto actualForm, int expectedFolderId) {
        assertThat(actualForm.getParentId())
                .overridingErrorMessage(format("Ошибка: ожидаемый ID папки %d, но найден %d", expectedFolderId, actualForm.getParentId()))
                .isEqualTo(expectedFolderId);
        assertThat(actualForm.getId())
                .overridingErrorMessage("Ошибка: ID формы  должен быть больше 0")
                .isGreaterThan(0);
    }

    public static void checkUserIfo(@Param(mode = HIDDEN) UserInfo actualUser) {
        step(format("Проверить, что тело ответа содержит имя, логин, email пользователя %s", LCS_AUTOTESTS.getLogin()), () -> {
            assertThat(actualUser.getUserData().getLogin())
                    .overridingErrorMessage("Ожидался логин %s, но был %s", LCS_AUTOTESTS.getLogin(),
                            actualUser.getUserData().getLogin())
                    .isEqualTo(LCS_AUTOTESTS.getLogin());
        });
    }

    public static void checkErrorMessage(BackendErrorResponse errorResponse, String expectedMessage) {
        step(String.format("Проверить, что ошибка содержит сообщение '%s'", expectedMessage), () -> {
            assertThat(errorResponse.getInnerException().getData().getMessageText())
                    .overridingErrorMessage(
                            "Ожидалось сообщение об ошибке: [%s], но получено: [%s]",
                            expectedMessage,
                            errorResponse
                    )
                    .contains(expectedMessage);
        });
    }

    public static void checkErrorDeleteFillFromDictionary(BackendErrorResponse errorResponse, String expectedMessage) {
        step(String.format("Проверить, что строка 'NAME' является обязательной к заполнению '%s'", expectedMessage), () -> {

            assertThat(errorResponse)
                    .overridingErrorMessage("Ответ об ошибке не должен быть null")
                    .isNotNull();

            String actualMessage = errorResponse.getMessage();

            assertThat(actualMessage)
                    .overridingErrorMessage(
                            "Ожидалось сообщение об ошибке: [%s], но получено: [%s]",
                            expectedMessage,
                            actualMessage != null ? actualMessage : "null"
                    )
                    .contains(expectedMessage);
        });
    }

    public static void checkContainsPermission(List<PermissionsDtoItem> items,
                                               String expectedSubjectId, String expectedPermissions) {
        step(String.format("Проверить, что ответ содержится subjectId='%s' и permissions='%s'",
                expectedSubjectId, expectedPermissions), () -> {

            boolean found = items.stream()
                    .anyMatch(item ->
                            expectedSubjectId.equals(item.getSubjectId()) &&
                                    expectedPermissions.equals(item.getPermissions())
                    );

            assertThat(found)
                    .overridingErrorMessage("Элемент с subjectId='%s' и permissions='%s' не найден в ответе",
                            expectedSubjectId, expectedPermissions)
                    .isTrue();
        });
    }

    public static void checkPermissionsEmpty(List<PermissionsDtoItem> items) {
        step("Проверить, что список прав доступа пуст", () -> {
            assertThat(items)
                    .overridingErrorMessage("Ожидался пустой список разрешений, но получен список с %d элементами", items.size())
                    .isEmpty();
        });
    }

    public static void checkMessage(Response response, String expectedMessage) {
        String actualMessage = response.jsonPath().getString("Message");
        assertThat(actualMessage)
                .as("Проверка сообщения отсутствия прав доступа у пользователя на объект")
                .isEqualTo(expectedMessage);
    }

    public static void checkResponseIsTrue(Response response) {
        step("Проверить, что ответ содержит true", () -> {
            boolean responseValue = response.getBody().jsonPath().getBoolean(".");
            assertThat(responseValue)
                    .overridingErrorMessage("Ожидалось, что ответ будет true, но получено: %s", responseValue)
                    .isTrue();
        });
    }

    public static void checkHasChangesTrue(Response response, String stepName) {
        step(stepName, () -> {
            Object value = response.jsonPath().get("hasChanges");

            assertThat(value)
                    .as("Поле 'hasChanges' должно присутствовать в ответе")
                    .isNotNull();

            boolean hasChanges = Boolean.parseBoolean(value.toString());

            assertThat(hasChanges)
                    .overridingErrorMessage(
                            "Ошибка: ожидалось hasChanges = true, но в ответе найдено %s",
                            hasChanges)
                    .isTrue();
        });
    }

    public static void verifyAreRowsColumnsNamesHidden(Response response, String stepName, boolean expectedValue) {
        step(stepName, () -> {
            Boolean actualValueView = response.jsonPath().getBoolean("view.areRowsColumnsNamesHidden");
            assertThat(actualValueView)
                    .as("Поле 'view.areRowsColumnsNamesHidden' должно присутствовать в ответе и быть " + expectedValue)
                    .isNotNull()
                    .isEqualTo(expectedValue);

            // Проверка jsonData.viewSettings.views[0].areRowsColumnsNamesHidden
            Boolean actualValueViewSettings = response.jsonPath().getBoolean("viewSettings.views[0].areRowsColumnsNamesHidden");
            assertThat(actualValueViewSettings)
                    .as("Поле 'viewSettings.views[0].areRowsColumnsNamesHidden' должно присутствовать в ответе и быть " + expectedValue)
                    .isNotNull()
                    .isEqualTo(expectedValue);
        });
    }

    public static void checkAddFileAttributeFromDictionary(Response response, int id, String name, String code) {
        String json = response.getBody().asString();
        JsonPath jsonPath = new JsonPath(json);

        step("Проверить, что атрибут 'FILE' добавлен в тестовый справочник", () -> {
            softAssertions()
                    .assertThat(jsonPath.getInt("dictionaryStructure.attributes[3].id"))
                    .as("id третьего атрибута").isEqualTo(id);

            softAssertions()
                    .assertThat(jsonPath.getString("dictionaryStructure.attributes[3].name"))
                    .as("name третьего атрибута").isEqualTo(name);

            softAssertions()
                    .assertThat(jsonPath.getString("dictionaryStructure.attributes[3].code"))
                    .as("code третьего атрибута").isEqualTo(code);
        });
        assertAll();
    }

    public static void checkAddBooleanAttributeFromDictionary(Response response, int id, String name, String code) {
        String json = response.getBody().asString();
        JsonPath jsonPath = new JsonPath(json);

        step("Проверить, что атрибут 'BOOLEAN' добавлен в тестовый справочник", () -> {
            softAssertions()
                    .assertThat(jsonPath.getInt("dictionaryStructure.attributes[4].id"))
                    .as("id четвертого атрибута").isEqualTo(id);

            softAssertions()
                    .assertThat(jsonPath.getString("dictionaryStructure.attributes[4].name"))
                    .as("name четвертого атрибута").isEqualTo(name);

            softAssertions()
                    .assertThat(jsonPath.getString("dictionaryStructure.attributes[4].code"))
                    .as("code четвертого атрибута").isEqualTo(code);
        });
        assertAll();
    }

    public static void checkUserInGroup(@Param(mode = HIDDEN) List<RoleModelItem> actualLisUserAndGroup, String expectedName,
                                        String expectedGroupName) {

        step(format("Проверить, что пользователь %s присутствует в группе %s", expectedName, expectedGroupName), () -> {
            RoleModelItem foundUSer = actualLisUserAndGroup.stream()
                    .filter(user -> user.getUsers() != null && user.getUsers().contains(expectedName))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError(format("Пользователь '%s' не найден", expectedName)));

            softAssertions()
                    .assertThat(foundUSer.getName())
                    .as("Ожидаемая группа для пользователя %s - %s, фактическая группа - %s",
                            expectedName, expectedGroupName, foundUSer.getName())
                    .isEqualTo(expectedGroupName);
            assertAll();
        });
    }

    public static void validateResponseSchema(Response response, String schemaName) {
        step(String.format("Проверить, что ответ соответствует схеме %s", schemaName), () -> {
            File schemaFile = SchemaUtils.getSchema(schemaName);
            response.then().assertThat()
                    .body(JsonSchemaValidator.matchesJsonSchema(schemaFile));
            assertThat(response.getBody().asString())
                    .as("Ответ не должен быть пустым")
                    .isNotBlank();


        });
    }

    public static void checkInstanceId(String instanceId) {
        step(String.format("Проверить, что в ответе присутствует InstanceId: %s", instanceId), () -> {
            assertThat(instanceId)
                    .isNotNull()
                    .isNotEmpty()
                    .matches("[0-9a-fA-F]+(-[0-9a-fA-F]+)+");
        });
    }

    public static void checkCutRows(Response response) {
        step("Проверить, что из справочника/отчета вырезается строка", () -> {
            response.then()
                    .body("metaData.find { it.value == 0 }", notNullValue());
        });
    }


    public static void checkResponseStatusAndValidSchema(ValidateSchema validateSchema, String expectedStatus, Boolean expectedIsValid) {
        step(String.format("Проверить, что валидация успешна в ответе приходят 'status': %s и 'isValid': %s", expectedStatus, expectedIsValid), () -> {
            String actualResponseMessage = validateSchema.getStatus();
            softAssertions()
                    .assertThat(actualResponseMessage)
                    .as("Ожидаемый статус - %s, фактический - %s", expectedStatus, actualResponseMessage)
                    .isEqualTo(expectedStatus);

            Boolean actualIsValid = validateSchema.getIsValid();
            softAssertions()
                    .assertThat(actualIsValid)
                    .as("Ожидаемый статус - %s, фактический - %s", expectedIsValid, actualIsValid)
                    .isEqualTo(expectedIsValid);
            assertAll();
        });
    }

    public static void checkObjectsExistWithNames(@Param(mode = HIDDEN) ServerModelResponse listResponse,
                                                  String expectedDictionaryName,
                                                  String expectedReportName,
                                                  int numberOfObject) {
        step("Проверить наличие объектов добавленных на форму", () -> {

            softAssertions()
                    .assertThat(listResponse)
                    .as("Ответ")
                    .isNotNull();
            softAssertions()
                    .assertThat(listResponse.getServerModel())
                    .as("ServerModel")
                    .isNotNull();
            softAssertions()
                    .assertThat(listResponse.getServerModel().getEntryDataSources())
                    .as("EntryDataSources")
                    .isNotNull();

            List<EntryDataSource> dataSources = listResponse.getServerModel().getEntryDataSources();

            softAssertions()
                    .assertThat(dataSources)
                    .as("Количество элементов в entryDataSources")
                    .hasSize(numberOfObject);


            Optional<EntryDataSource> dictionary = dataSources.stream()
                    .filter(Objects::nonNull)
                    .filter(ds -> ds.getDictionaryId() != null)
                    .findFirst();

            softAssertions()
                    .assertThat(dictionary)
                    .as("Справочник должен быть добавлен на форму")
                    .isPresent();

            dictionary.ifPresent(dict -> {
                softAssertions()
                        .assertThat(dict.getName())
                        .as("Имя справочника")
                        .isNotNull()
                        .isEqualTo(expectedDictionaryName);
            });

            Optional<EntryDataSource> report = dataSources.stream()
                    .filter(Objects::nonNull)
                    .filter(ds -> ds.getPivotId() != null)
                    .findFirst();

            softAssertions()
                    .assertThat(report)
                    .as("Отчет должен быть добавлен на форму")
                    .isPresent();

            report.ifPresent(rep -> {
                softAssertions()
                        .assertThat(rep.getName())
                        .as("Имя отчета")
                        .isNotNull()
                        .isEqualTo(expectedReportName);
            });

            assertAll();
        });
    }

    public static void checkMainExternalDictionaryFields(@Param(mode = HIDDEN) DictionaryItem externalDictionaryResponse,
                                                         String expectedName,
                                                         String expectedCode,
                                                         String expectedDictionaryType) {
        step("Проверить структуру справочника", () -> {
            softAssertions()
                    .assertThat(externalDictionaryResponse)
                    .as("Основная структура внешнего справочника")
                    .isNotNull();

            softAssertions()
                    .assertThat(externalDictionaryResponse.getId())
                    .as("ID справочника")
                    .isPositive();

            softAssertions()
                    .assertThat(externalDictionaryResponse.getName())
                    .as("Name справочника")
                    .isNotNull()
                    .isEqualTo(expectedName);

            softAssertions()
                    .assertThat(externalDictionaryResponse.getCode())
                    .as("Code справочника")
                    .isNotNull()
                    .isEqualTo(expectedCode);

            softAssertions()
                    .assertThat(externalDictionaryResponse.getDictionaryType())
                    .as("DictionaryType справочника")
                    .isNotNull()
                    .isEqualTo(expectedDictionaryType);

            assertAll();
        });
    }

    public static void verifyDataTypes(String stepName, Response response, String expectedValue, String expectedDataType) {
        step(stepName, () -> {
            assertThat(response.jsonPath().getString("columnsData[0].data[0]"))
                    .as("columnsData[0].data[0]")
                    .isEqualTo(expectedValue);

            assertThat(response.jsonPath().getString("stylesData[0].dataType"))
                    .as("stylesData[0].dataType")
                    .isEqualTo(expectedDataType);
        });
    }

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void verifyTypedValues(String stepName,
                                         Response response,
                                         List<ExpectedTypedValue> expectedValues) {
        step(stepName, () -> {
            List<Map<String, Object>> columnsData = response.jsonPath().getList("columnsData");
            List<Map<String, Object>> stylesData = response.jsonPath().getList("stylesData");

            assertThat(columnsData)
                    .as("Количество колонок")
                    .hasSize(expectedValues.size());

            assertThat(stylesData)
                    .as("Количество стилей")
                    .hasSize(expectedValues.size());

            for (int i = 0; i < expectedValues.size(); i++) {
                ExpectedTypedValue expected = expectedValues.get(i);

                Object actualValue = response.jsonPath().get("columnsData[" + i + "].data[0]");
                String actualDataType = response.jsonPath().getString("stylesData[" + i + "].dataType");

                String normalizedActualType = normalizeType(actualDataType);
                String normalizedExpectedType = normalizeType(expected.dataType());

                assertThat(normalizedActualType)
                        .as("stylesData[%s].dataType", i)
                        .isEqualTo(normalizedExpectedType);

                assertValueType(actualValue, normalizedActualType, i);
                assertValue(actualValue, expected.value(), normalizedActualType, i);
            }
        });
    }

    private static void assertValueType(Object actualValue,
                                        String normalizedDataType,
                                        int index) {
        switch (normalizedDataType) {
            case "STRING", "UUID", "DATE" ->
                    assertThat(actualValue)
                            .as("columnsData[%s].data[0] should be String", index)
                            .isInstanceOf(String.class);

            case "INTEGER" ->
                    assertThat(actualValue)
                            .as("columnsData[%s].data[0] should be Integer", index)
                            .isInstanceOf(Integer.class);

            case "LONG" ->
                    assertThat(actualValue)
                            .as("columnsData[%s].data[0] should be Long", index)
                            .isInstanceOfAny(Integer.class, Long.class);

            case "DOUBLE" ->
                    assertThat(actualValue)
                            .as("columnsData[%s].data[0] should be Double", index)
                            .isInstanceOfAny(Float.class, Double.class);

            case "BOOLEAN" ->
                    assertThat(actualValue)
                            .as("columnsData[%s].data[0] should be Boolean", index)
                            .isInstanceOf(Boolean.class);

            case "JSON" ->
                    assertThat(actualValue)
                            .as("columnsData[%s].data[0] should be JSON", index)
                            .isInstanceOfAny(Map.class, List.class, String.class);

            default ->
                    throw new IllegalArgumentException("Unsupported dataType: " + normalizedDataType);
        }
    }

    private static void assertValue(Object actualValue,
                                    Object expectedValue,
                                    String normalizedDataType,
                                    int index) {
        Object actual = normalizeValue(actualValue, normalizedDataType);
        Object expected = normalizeValue(expectedValue, normalizedDataType);

        assertThat(actual)
                .as("columnsData[%s].data[0]", index)
                .isEqualTo(expected);
    }

    private static Object normalizeValue(Object value, String normalizedDataType) {
        if (value == null) {
            return null;
        }

        return switch (normalizedDataType) {
            case "INTEGER" -> ((Number) value).intValue();
            case "LONG" -> ((Number) value).longValue();
            case "DOUBLE" -> ((Number) value).doubleValue();
            case "JSON" -> toJsonNode(value);
            default -> value;
        };
    }

    private static JsonNode toJsonNode(Object value) {
        try {
            if (value instanceof String jsonString) {
                return objectMapper.readTree(jsonString);
            }

            return objectMapper.valueToTree(value);
        } catch (JsonProcessingException e) {
            throw new AssertionError("Invalid JSON value: " + value, e);
        }
    }

    private static String normalizeType(String type) {
        return switch (type.toUpperCase()) {
            case "DATETIME", "TIMESTAMP" -> "DATE";
            case "CLOB", "TEXT" -> "STRING";
            case "GUID" -> "UUID";
            case "REAL", "FLOAT" -> "DOUBLE";
            default -> type.toUpperCase();
        };
    }










//    public static void verifyTypedValues(String stepName,
//                                         Response response,
//                                         List<ExpectedTypedValue> expectedValues) {
//        step(stepName, () -> {
//            List<Map<String, Object>> columnsData = response.jsonPath().getList("columnsData");
//            List<Map<String, Object>> stylesData = response.jsonPath().getList("stylesData");
//
//            assertThat(columnsData)
//                    .as("Количество колонок")
//                    .hasSize(expectedValues.size());
//
//            assertThat(stylesData)
//                    .as("Количество стилей")
//                    .hasSize(expectedValues.size());
//
//            for (int i = 0; i < expectedValues.size(); i++) {
//                ExpectedTypedValue expected = expectedValues.get(i);
//
//                Object actualValue = response.jsonPath().get("columnsData[" + i + "].data[0]");
//                String actualDataType = response.jsonPath().getString("stylesData[" + i + "].dataType");
//
//                assertThat(normalizeType(actualDataType))
//                        .as("stylesData[%s].dataType", i)
//                        .isEqualTo(normalizeType(expected.dataType()));
//
//                assertValueType(actualValue, actualDataType, i);
//
//                assertValue(actualValue, expected.value(), actualDataType, i);
//            }
//        });
//    }
//
//    private static void assertValueType(Object actualValue,
//                                        String expectedDataType,
//                                        int index) {
//        switch (normalizeType(expectedDataType)) {
//            case "STRING", "UUID", "DATE" ->
//                    assertThat(actualValue)
//                            .as("columnsData[%s].data[0] should be String", index)
//                            .isInstanceOf(String.class);
//
//            case "INTEGER" ->
//                    assertThat(actualValue)
//                            .as("columnsData[%s].data[0] should be Integer", index)
//                            .isInstanceOf(Integer.class);
//
//            case "LONG" ->
//                    assertThat(actualValue)
//                            .as("columnsData[%s].data[0] should be Long", index)
//                            .isInstanceOfAny(Integer.class, Long.class);
//
//            case "DOUBLE" ->
//                    assertThat(actualValue)
//                            .as("columnsData[%s].data[0] should be Double", index)
//                            .isInstanceOfAny(Float.class, Double.class);
//
//            case "BOOLEAN" ->
//                    assertThat(actualValue)
//                            .as("columnsData[%s].data[0] should be Boolean", index)
//                            .isInstanceOf(Boolean.class);
//
//            case "JSON" ->
//                    assertThat(actualValue)
//                            .as("columnsData[%s].data[0] should be JSON", index)
//                            .isInstanceOfAny(Map.class, String.class);
//
//            default ->
//                    throw new IllegalArgumentException("Unsupported dataType: " + expectedDataType);
//        }
//    }
//
//    private static String normalizeType(String type) {
//        return switch (type.toUpperCase()) {
//            case "DATETIME", "TIMESTAMP" -> "DATE";
//            case "CLOB", "TEXT" -> "STRING";
//            case "GUID" -> "UUID";
//            case "REAL", "FLOAT" -> "DOUBLE";
//            default -> type.toUpperCase();
//        };
//    }
//
//    private static void assertValue(Object actualValue,
//                                    Object expectedValue,
//                                    String dataType,
//                                    int index) {
//
//        switch (dataType.toUpperCase()) {
//
//            case "LONG" ->
//                    assertThat(((Number) actualValue).longValue())
//                            .as("columnsData[%s].data[0]", index)
//                            .isEqualTo(((Number) expectedValue).longValue());
//
//            case "INTEGER" ->
//                    assertThat(((Number) actualValue).intValue())
//                            .as("columnsData[%s].data[0]", index)
//                            .isEqualTo(((Number) expectedValue).intValue());
//
//            case "DOUBLE", "REAL", "FLOAT" ->
//                    assertThat(((Number) actualValue).doubleValue())
//                            .as("columnsData[%s].data[0]", index)
//                            .isEqualTo(((Number) expectedValue).doubleValue());
//
//            default ->
//                    assertThat(actualValue)
//                            .as("columnsData[%s].data[0]", index)
//                            .isEqualTo(expectedValue);
//        }
//    }

    public static void verifyTypedValue(String stepName, Response response, String expectedValue, String expectedDataType) {
        step(stepName, () -> {
            // Проверяем значение в массиве value
            assertThat(response.jsonPath().getString("[0].value[0]"))
                    .as("Проверит значения в массиве value")
                    .isEqualTo(expectedValue);

            // Проверяем тип данных
            assertThat(response.jsonPath().getString("[0].dataType"))
                    .as("Проверить тип данных")
                    .isEqualTo(expectedDataType);
        });
    }

    public static void verifyAllParameterNames(Response response, String... expectedParameterNames) {
        step("Проверить, что в ответе отображаются добавленные фильтры в отчете", () -> {
            List<String> actualParameterNames = response.jsonPath().getList("name");
            assertThat(actualParameterNames)
                    .as("Проверить точный список добавленных фильтров")
                    .containsExactlyInAnyOrder(expectedParameterNames);
        });
    }

    public static void verifyVirtualTableAndIndicatorDictionaries(
            Response response,
            int expectedColumnsCount,
            int expectedFirstDictMappingsCount,
            int expectedSecondDictMappingsCount
    ) {
        step(" Проверить, что в показатель добавляется информация из связанных справочников", () -> {
            List<?> columns = response.jsonPath().getList("virtualTable.columns");
            List<?> firstDictMappings = response.jsonPath().getList("indicatorDictionaries[0].mappings");
            List<?> secondDictMappings = response.jsonPath().getList("indicatorDictionaries[1].mappings");

            softAssertions().assertThat(columns)
                    .as("Количество столбцов в virtualTable")
                    .hasSize(expectedColumnsCount);

            softAssertions()
                    .assertThat(firstDictMappings)
                    .as("Количество mappings в indicatorDictionaries[0]")
                    .hasSize(expectedFirstDictMappingsCount);

            softAssertions()
                    .assertThat(secondDictMappings)
                    .as("Количество mappings в indicatorDictionaries[1]")
                    .hasSize(expectedSecondDictMappingsCount);

            assertAll();
        });
    }

    public static void checkDictionaryStructure(@Param(mode = HIDDEN) DictionaryItem externalDictionaryResponse,
                                                String expectedStructureName,
                                                String expectedStructureCode,
                                                String expectedStructureType) {

        step("Проверить структуру справочника", () -> {
            DictionaryStructure dictionaryStructure = externalDictionaryResponse.getDictionaryStructure();
            softAssertions()
                    .assertThat(dictionaryStructure)
                    .as("DictionaryStructure")
                    .isNotNull();

            softAssertions()
                    .assertThat(dictionaryStructure.getId())
                    .as("ID структуры")
                    .isPositive();

            softAssertions()
                    .assertThat(dictionaryStructure.getName())
                    .as("Name структуры")
                    .isNotNull()
                    .isEqualTo(expectedStructureName);

            softAssertions()
                    .assertThat(dictionaryStructure.getCode())
                    .as("Code структуры")
                    .isNotNull()
                    .isEqualTo(expectedStructureCode);

            softAssertions()
                    .assertThat(dictionaryStructure.getType())
                    .as("Type структуры")
                    .isNotNull()
                    .isEqualTo(expectedStructureType);

            softAssertions()
                    .assertThat(dictionaryStructure.getAttributes())
                    .as("Attributes")
                    .isNotNull()
                    .isNotEmpty();

            softAssertions()
                    .assertThat(dictionaryStructure.getIndexes())
                    .as("Indexes")
                    .isNotNull()
                    .isEmpty();

            assertAll();
        });
    }

    public static void verifyAttributesCount(Response response, String stepName, int expectedCount) {
        step(stepName, () -> {
            List<Object> attributes = response.jsonPath().getList("[0].dictionaries[0].attributes");

            assertThat(attributes)
                    .as("Список атрибутов должен присутствовать в ответе")
                    .isNotNull()
                    .hasSize(expectedCount);
        });
    }
}
