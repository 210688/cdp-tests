package api.steps.constructorForm2;

import helpers.constructorForm.ObjectType;
import io.qameta.allure.Param;
import models.constructorForm.SuccessObjectDto;
import models.dictionary.DictionaryModel;
import models.dictionary.Element;
import org.assertj.core.api.SoftAssertions;
import utils.constructorFormUtils.DictionaryDebugView;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static api.steps.constructorForm2.dictionary.DictionarySteps.getElements;
import static io.qameta.allure.Allure.step;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.SoftAssertUtils.assertAll;
import static utils.SoftAssertUtils.softAssertions;

public class DictionaryAsserts {

    public static void checkDictionaryContents(
            @Param(mode = HIDDEN) DictionaryModel actual,
            List<String> expectedNames,
            int expectedCount) {

        step(format(
                "Проверить, что в тестовый справочник добавлено %d записи и он содержит: %s",
                expectedCount, expectedNames
        ), () -> {

            var elements = actual.getElements();

            softAssertions()
                    .assertThat(elements)
                    .as("Количество элементов. %s" .formatted(DictionaryDebugView.view(actual)))
                    .hasSize(expectedCount);

            int nameIndex = nameIndex(actual);

            var actualNames = elements.stream()
                    .map(e -> nameValue(e, nameIndex))
                    .toList();

            softAssertions()
                    .assertThat(actualNames)
                    .as("Значения колонки NAME. Ожидалось=%s, Фактически=%s"
                            .formatted(expectedNames, actualNames))
                    .containsExactlyInAnyOrderElementsOf(expectedNames);

            assertAll();
        });
    }

    /**
     * Находим индекс колонки "NAME" в attributes (порядок колонок может меняться).
     */
    private static int nameIndex(DictionaryModel model) {
        var attributes = model.getAttributes();
        if (attributes == null || attributes.isEmpty()) {
            throw new AssertionError("attributes пуст/null — невозможно найти колонку NAME");
        }

        int idx = attributes.indexOf("NAME");
        if (idx < 0) {
            throw new AssertionError("В attributes нет колонки NAME. attributes=" + attributes);
        }
        return idx;
    }

    /**
     * Берём значение из values по индексу колонки NAME.
     */
    private static String nameValue(Element element, int nameIndex) {
        var values = element.getValues();
        if (values == null || values.size() <= nameIndex) {
            throw new AssertionError("У элемента недостаточно values для NAME-индекса=" + nameIndex
                    + ". values=" + values);
        }
        return String.valueOf(values.get(nameIndex));
    }

    public static void checkDictionaryCreated(
            @Param(mode = HIDDEN) SuccessObjectDto actual,
            @Param(mode = HIDDEN) ObjectType expectedType,
            @Param(mode = HIDDEN) String expectedCode,
            @Param(mode = HIDDEN) String expectedName,
            @Param(mode = HIDDEN) Integer expectedParentId,
            @Param(mode = HIDDEN) String expectedAuthor
    ) {

        step(String.format("Проверить, что справочник '%s' создан корректно", expectedName), () -> {

            SoftAssertions softly = new SoftAssertions();

            softly.assertThat(actual)
                    .as("Ответ SuccessObjectDto не должен быть null")
                    .isNotNull();

            if (actual == null) {
                softly.assertAll();
                return;
            }

            softly.assertThat(actual.getGuid())
                    .as("guid должен быть заполнен")
                    .isNotNull()
                    .isNotBlank();

            softly.assertThatCode(() -> {
                        UUID uuid = UUID.fromString(actual.getGuid());
                        uuid.toString();
                    })
                    .as("guid должен быть валидным UUID, фактический: %s", actual.getGuid())
                    .doesNotThrowAnyException();

            softly.assertThat(actual.getId())
                    .as("id должен быть заполнен и > 0, фактический: %s", actual.getId())
                    .isNotNull()
                    .isGreaterThan(0);

            softly.assertThat(actual.getObjectType())
                    .as("objectType должен быть '%s', фактический: %s",
                            expectedType.getObjectType(),
                            actual.getObjectType())
                    .isEqualTo(expectedType.getObjectType());

            softly.assertThat(actual.getObjectVersion())
                    .as("objectVersion должен быть 0, фактический: %s", actual.getObjectVersion())
                    .isEqualTo(0);

            softly.assertThat(actual.getPermissions())
                    .as("permissions должен быть 'All', фактический: %s", actual.getPermissions())
                    .isEqualTo("All");

            softly.assertThat(actual.getCode())
                    .as("Ожидаемый code: %s, фактический: %s", expectedCode, actual.getCode())
                    .isEqualTo(expectedCode);

            softly.assertThat(actual.getName())
                    .as("Ожидаемый name: %s, фактический: %s", expectedName, actual.getName())
                    .isEqualTo(expectedName);

            softly.assertThat(actual.getParentId())
                    .as("Ожидаемый parentId: %s, фактический: %s", expectedParentId, actual.getParentId())
                    .isEqualTo(expectedParentId);

            softly.assertThat(actual.getAuthor())
                    .as("Ожидаемый author: %s, фактический: %s", expectedAuthor, actual.getAuthor())
                    .isEqualTo(expectedAuthor);

            softly.assertThat(actual.getCreateDate())
                    .as("createDate должен быть заполнен")
                    .isNotNull()
                    .isNotBlank();

            softly.assertThat(actual.getChangeDate())
                    .as("changeDate должен быть заполнен")
                    .isNotNull()
                    .isNotBlank();

            softly.assertAll();
        });
    }


    public static void checkFirstElementDeleted(
            int dictionaryId,
            int version,
            String deletedValue,
            String expectedRemainingValue
    ) {

        DictionaryModel dictionary = getElements(dictionaryId, version);

        List<String> actualValues = dictionary.getElements()
                .stream()
                .map(Element::getValues)
                .map(values -> values.size() > 1 ? values.get(1) : null)
                .filter(Objects::nonNull)
                .map(String::valueOf)
                .toList();
        assertThat(actualValues)
                .as("Проверка, что элемент '%s' удалён из справочника", deletedValue)
                .doesNotContain(deletedValue)
                .containsExactly(expectedRemainingValue);
    }
}
