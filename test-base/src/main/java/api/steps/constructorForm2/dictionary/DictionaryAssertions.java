package api.steps.constructorForm2.dictionary;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import models.constructorForm.attributes.ExpectedAttribute;
import org.assertj.core.api.SoftAssertions;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static io.qameta.allure.Allure.step;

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

    public static void checkAttributesAddedToDictionary(Response response,
                                                        int dictionaryId,
                                                        List<ExpectedAttribute> expectedAttributes) {

        step(String.format(
                "Проверить добавление %d атрибутов в справочник dictionaryId=%d",
                expectedAttributes.size(),
                dictionaryId
        ), () -> {

            JsonPath jp = response.getBody().jsonPath();
            List<Map<String, Object>> attrs = jp.getList("attributes");

            SoftAssertions softly = new SoftAssertions();

            softly.assertThat(attrs)
                    .as("Поле attributes должно присутствовать")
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

            for (ExpectedAttribute expected : expectedAttributes) {

                step("Проверка атрибута " + expected.code(), () -> {

                    Map<String, Object> actual = byCode.get(expected.code());

                    softly.assertThat(actual)
                            .as("Атрибут должен существовать")
                            .isNotNull();

                    if (actual == null) return;

                    softly.assertThat(((Number) actual.get("id")).intValue())
                            .as("id")
                            .isEqualTo(expected.id());

                    softly.assertThat(actual.get("name"))
                            .as("name")
                            .isEqualTo(expected.name());

                    softly.assertThat(actual.get("code"))
                            .as("code")
                            .isEqualTo(expected.code());

                    softly.assertThat(actual.get("dataType"))
                            .as("dataType")
                            .isEqualTo(expected.dataType());

                    softly.assertThat(actual.get("type"))
                            .as("type")
                            .isEqualTo(expected.type());
                });
            }

            softly.assertAll();
        });
    }
}
