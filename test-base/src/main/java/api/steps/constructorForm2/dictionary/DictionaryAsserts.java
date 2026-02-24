package api.steps.constructorForm2.dictionary;

import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;

import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static io.qameta.allure.Allure.step;

public class DictionaryAsserts {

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

}
