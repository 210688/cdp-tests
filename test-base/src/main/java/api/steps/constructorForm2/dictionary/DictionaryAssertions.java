package api.steps.constructorForm2.dictionary;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import models.constructorForm.attributes.ExpectedAttribute;
import org.assertj.core.api.SoftAssertions;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static io.qameta.allure.Allure.step;
import static java.lang.String.format;

public class DictionaryAssertions {

    public static void checkDefaultDictionaryStructureRegression(Response response, int expectedDictionaryId) {
        step("Проверить дефолтную структуру справочника id=" + expectedDictionaryId, () -> {
            SoftAssertions softly = new SoftAssertions();

            softly.assertThat(response.jsonPath().getInt("id"))
                    .as("root.id")
                    .isEqualTo(expectedDictionaryId);

            softly.assertThat(response.jsonPath().getInt("model.id"))
                    .as("model.id")
                    .isEqualTo(expectedDictionaryId);

            softly.assertThat(response.jsonPath().getString("type"))
                    .as("root.type")
                    .isEqualTo("TableDictionary");

            softly.assertThat(response.jsonPath().getString("model.type"))
                    .as("model.type")
                    .isEqualTo("TableDictionary");

            List<String> codes = response.jsonPath().getList("attributes.code", String.class);
            softly.assertThat(codes)
                    .as("attributes.code содержит дефолтные атрибуты")
                    .contains("ID", "NAME", "ORD", "PARENT_ID");

            softly.assertThat(new HashSet<>(codes).size())
                    .as("Нет дублей по attributes.code")
                    .isEqualTo(codes.size());

            Map<String, ?> idAttr = response.jsonPath().getMap("attributes.find { it.code == 'ID' }");
            softly.assertThat(idAttr)
                    .as("Атрибут code=ID существует")
                    .isNotNull();

            if (idAttr != null) {
                softly.assertThat(idAttr.get("dataType")).as("ID.dataType").isEqualTo("Integer");
                softly.assertThat(idAttr.get("isReadOnly")).as("ID.isReadOnly").isEqualTo(true);
                softly.assertThat(idAttr.get("isUnique")).as("ID.isUnique").isEqualTo(true);
                softly.assertThat(idAttr.get("isNullable")).as("ID.isNullable").isEqualTo(false);
            }

            Map<String, ?> nameAttr = response.jsonPath().getMap("attributes.find { it.code == 'NAME' }");
            softly.assertThat(nameAttr)
                    .as("Атрибут code=NAME существует")
                    .isNotNull();

            if (nameAttr != null) {
                softly.assertThat(nameAttr.get("isUnique"))
                        .as("NAME.isUnique")
                        .isEqualTo(false);
            }

            softly.assertAll();
        });
    }

    private static void assertIfNotNull(SoftAssertions softly,
                                        Map<String, Object> actual,
                                        String field,
                                        Object expected) {
        if (expected == null) return;

        softly.assertThat(actual.containsKey(field))
                .as("Поле " + field + " должно присутствовать (если мы его проверяем)")
                .isTrue();

        softly.assertThat(actual.get(field))
                .as(field)
                .isEqualTo(expected);
    }

    public static void checkAttributesAddedToDictionary(Response response,
                                                        int dictionaryId,
                                                        List<ExpectedAttribute> expectedAttributes) {

        step(format(
                "Проверить добавление %d атрибутов в справочник dictionaryId=%d",
                expectedAttributes.size(),
                dictionaryId
        ), () -> {

            JsonPath jp = response.getBody().jsonPath();
            SoftAssertions softly = new SoftAssertions();

            Object dictId = jp.get("dictionaryStructure.id");
            softly.assertThat(dictId)
                    .as("Поле dictionaryStructure.id должен присутствовать")
                    .isNotNull();

            softly.assertThat(dictId)
                    .as("Поле dictionaryStructure.id должно быть числом")
                    .isInstanceOf(Number.class);

            if (dictId instanceof Number) {
                softly.assertThat(((Number) dictId).intValue())
                        .as("dictionaryStructure.id")
                        .isEqualTo(dictionaryId);
            }

            List<Map<String, Object>> attrs = jp.getList("dictionaryStructure.attributes");
            softly.assertThat(attrs)
                    .as("Поле dictionaryStructure.attributes должно присутствовать")
                    .isNotNull();

            if (attrs == null) {
                softly.assertAll();
                return;
            }

            Map<String, Map<String, Object>> byCode = attrs.stream()
                    .filter(a -> a.get("code") != null)
                    .collect(Collectors.toMap(
                            a -> String.valueOf(a.get("code")),
                            Function.identity(),
                            (a, b) -> a
                    ));

            Set<String> expectedCodes = expectedAttributes.stream()
                    .map(ExpectedAttribute::getCode)
                    .collect(Collectors.toSet());

            Set<String> actualCodes = byCode.keySet();

            Set<String> missingCodes = new HashSet<>(expectedCodes);
            missingCodes.removeAll(actualCodes);

            softly.assertThat(missingCodes)
                    .as("Отсутствуют ожидаемые атрибуты (по code): " + missingCodes)
                    .isEmpty();

            for (ExpectedAttribute expected : expectedAttributes) {

                step("Проверить атрибут " + expected.getCode(), () -> {

                    Map<String, Object> actual = byCode.get(expected.getCode());

                    softly.assertThat(actual)
                            .as("Атрибут должен существовать (code=" + expected.getCode() + ")")
                            .isNotNull();

                    if (actual == null) return;

                    softly.assertThat(actual.get("id"))
                            .as("id должен быть числом (code=" + expected.getCode() + ")")
                            .isInstanceOf(Number.class);

                    if (actual.get("id") instanceof Number) {
                        softly.assertThat(((Number) actual.get("id")).intValue())
                                .as("id")
                                .isEqualTo(expected.getId());
                    }

                    softly.assertThat(actual.get("name"))
                            .as("name")
                            .isEqualTo(expected.getName());

                    softly.assertThat(actual.get("code"))
                            .as("code")
                            .isEqualTo(expected.getCode());

                    softly.assertThat(actual.get("dataType"))
                            .as("dataType")
                            .isEqualTo(expected.getDataType());

                    softly.assertThat(actual.get("type"))
                            .as("type")
                            .isEqualTo(expected.getType());

                    assertIfNotNull(softly, actual, "isNullable", expected.getIsNullable());
                    assertIfNotNull(softly, actual, "isVisible", expected.getIsVisible());
                    assertIfNotNull(softly, actual, "isReadOnly", expected.getIsReadOnly());
                    assertIfNotNull(softly, actual, "isUnique", expected.getIsUnique());
                });
            }

            softly.assertAll();
        });
    }
}
