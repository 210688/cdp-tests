package utils;

import java.io.File;
import java.nio.file.Paths;

public class SchemaUtils {

    private SchemaUtils() {
    }

    private static final String SCHEMAS_DIR =
            Paths.get(System.getProperty("user.dir"), "test-base/src/main/resources/filesForTests/constructor_form/schemas").toString();

    public static File getSchema(String schemaName) {
        if (schemaName == null || schemaName.trim().isEmpty()) {
            throw new IllegalArgumentException("Имя схемы не может быть пустым или иметь значение NULL");
        }

        File schemaFile = Paths.get(SCHEMAS_DIR, schemaName).toFile();
        if (!schemaFile.exists()) {
            throw new RuntimeException("Схема не найдена по пути: " + schemaFile.getAbsolutePath());
        }

        return schemaFile;
    }

    public static File getAllObjectPlatform() {
        return getSchema("getAllObjectPlatform.json");
    }
}