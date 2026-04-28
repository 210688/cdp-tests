package utils.constructorFormUtils.dictionary;

import models.constructorForm.attributes.ExpectedAttribute;

public final class ExpectedAttrs {

    private ExpectedAttrs() {}

    // ---------- DEFAULTS ----------

    public static ExpectedAttribute identificator() {
        return ExpectedAttribute.builder()
                .id(1).name("Идентификатор").code("ID")
                .dataType("Integer").type("Id")
                .isNullable(false).isReadOnly(true).isUnique(true)
                .build();
    }

    public static ExpectedAttribute name() {
        return ExpectedAttribute.builder()
                .id(2).name("Наименование").code("NAME")
                .dataType("String").type("Name")
                .isNullable(false).isReadOnly(false).isUnique(false)
                .build();
    }

    public static ExpectedAttribute ord() {
        return ExpectedAttribute.builder()
                .id(3).name("Порядок").code("ORD")
                .dataType("Integer").type("Ord")
                .isNullable(true).isReadOnly(false).isUnique(false)
                .build();
    }

    public static ExpectedAttribute author() {
        return ExpectedAttribute.builder()
                .id(23).name("Автор элемента").code("AUTHOR")
                .dataType("String").type("Author")
                .isNullable(true).isReadOnly(false)
                .build();
    }

    public static ExpectedAttribute changeAuthor() {
        return ExpectedAttribute.builder()
                .id(24).name("Автор последнего изменения").code("CHANGE_AUTHOR")
                .dataType("String").type("ChangeAuthor")
                .isNullable(true).isReadOnly(false)
                .build();
    }

    public static ExpectedAttribute createdDate() {
        return ExpectedAttribute.builder()
                .id(25).name("Дата создания элемента").code("CREATED_DATE")
                .dataType("DateTime").type("CreatedDate")
                .isNullable(true).isReadOnly(false)
                .build();
    }

    public static ExpectedAttribute changedData() {
        return ExpectedAttribute.builder()
                .id(26).name("Дата последнего изменения").code("CHANGED_DATA")
                .dataType("DateTime").type("ChangedDate")
                .isNullable(true).isReadOnly(false)
                .build();
    }
}