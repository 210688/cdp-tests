package utils.constructorFormUtils.dictionary;

import models.constructorForm.attributes.ExpectedAttribute;

import java.util.List;

import static utils.constructorFormUtils.dictionary.ExpectedAttrs.*;

public final class ExpectedSets {

    private ExpectedSets() {}

    //DEFAULTS всегда
    public static List<ExpectedAttribute> defaults() {
        return List.of(
                identificator(),
                name(),
                ord()
        );
    }

    //AUTHORS
    public static List<ExpectedAttribute> attributesAuthors() {
        return List.of(
                author(),
                changeAuthor()
        );
    }

    //DATES
    public static List<ExpectedAttribute> attributesDates() {
        return List.of(
                createdDate(),
                changedData()
        );
    }

    public static List<ExpectedAttribute> combine(List<List<ExpectedAttribute>> groups) {
        return groups.stream()
                .flatMap(List::stream)
                .toList();
    }

    //Для одного
    public static List<ExpectedAttribute> withDefaults(ExpectedAttribute added) {
        return combine(List.of(
                defaults(),
                List.of(added)
        ));
    }
    //Для нескольких добавленных атрибутов
    public static List<ExpectedAttribute> withDefaults(List<ExpectedAttribute> added) {
        return combine(List.of(
                defaults(),
                added
        ));
    }
}