package utils;

import data.enums.loadTestFiles.DocumentValueProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.nio.charset.StandardCharsets.UTF_8;

public class FileUtils {

/*    public static byte[] readBytesFromFile(String filePath) {
        File file = new File(filePath);
        try {
            return Files.readAllBytes(Paths.get(file.getAbsolutePath()));
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new byte[]{};
    }*/

/*    public static String readStringFromFile(String filePath) {
        return new String(readBytesFromFile(filePath), UTF_8);
    }*/

    public static String readStringFromResource(String resourcePath) {
        try (InputStream inputStream =
                     Thread.currentThread().getContextClassLoader().getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IOException("Ресурс не найден: " + resourcePath);
            }
            return new String(inputStream.readAllBytes(), UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось прочитать ресурс: " + resourcePath, e);
        }
    }

    public static String readStringFromFile(String resourcePath) {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        try (InputStream inputStream = classLoader.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new RuntimeException("Файл не найден в resources: " + resourcePath);
            }
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения файла: " + resourcePath, e);
        }
    }

    public static class DocumentResourceValidator {
        private static final Logger logger = LoggerFactory.getLogger(DocumentResourceValidator.class);

        public static void validateAllDocumentValues() {
            Map<String, Map<String, String>> allValues = getAllDocumentValuesMap();

            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            List<String> missingFiles = new ArrayList<>();

            for (Map.Entry<String, Map<String, String>> envEntry : allValues.entrySet()) {
                String env = envEntry.getKey();
                Map<String, String> entries = envEntry.getValue();

                for (Map.Entry<String, String> entry : entries.entrySet()) {
                    String key = entry.getKey();
                    String resourcePath = entry.getValue();

                    if (classLoader.getResource(resourcePath) == null) {
                        missingFiles.add(String.format("Окружение: %s, ключ: %s, путь: %s", env, key, resourcePath));
                    }
                }
            }

            if (!missingFiles.isEmpty()) {
                String errorMessage = "❌ Не найдены файлы в ресурсах:\n" + String.join("\n", missingFiles);
                logger.error(errorMessage);
                throw new RuntimeException(errorMessage);
            }

            logger.info("✅ Все пути к ресурсам валидны.");
        }

        @SuppressWarnings("unchecked")
        private static Map<String, Map<String, String>> getAllDocumentValuesMap() {
            try {
                Field field = DocumentValueProvider.class.getDeclaredField("documentValuesMap");
                field.setAccessible(true);
                return (Map<String, Map<String, String>>) field.get(null);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException("Не удалось получить карту documentValuesMap из DocumentValueProvider", e);
            }
        }
    }

    public static String readFileToString(String filePath) throws IOException {
        return Files.readString(Paths.get(filePath));
    }
}
