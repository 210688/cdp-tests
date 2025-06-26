package utils;

import data.enums.loadTestFiles.DocumentValueProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.lang.Thread.currentThread;

public class FileUtils {
        /**
         * Читает содержимое файла из ресурсов как строку UTF-8
         * @param resourcePath относительный путь к ресурсу (напр. "data/file.json")
         * @return содержимое файла в виде строки
         * @throws IllegalArgumentException если путь некорректен
         * @throws FileNotFoundException если ресурс не найден
         * @throws IOException при ошибках чтения
         */
        public static String readStringFromFile(String resourcePath) throws IOException {
            if (resourcePath == null) {
                throw new IllegalArgumentException("Путь к ресурсу не может быть null");
            }

            String trimmedPath = resourcePath.trim();
            if (trimmedPath.isEmpty()) {
                throw new IllegalArgumentException("Путь к ресурсу не может быть пустой строкой");
            }

            String normalPath = trimmedPath.startsWith("/") ? trimmedPath.substring(1) : trimmedPath;

            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            try (InputStream inputStream = classLoader.getResourceAsStream(normalPath)) {
                if (inputStream == null) {
                    throw new FileNotFoundException(String.format(
                            "Ресурс '%s' не найден. Возможные причины:%n"
                                    + "1) Файл отсутствует в src/main/resources/%s%n"
                                    + "2) Папка resources не добавлена в classpath%n"
                                    + "3) Опечатка в пути к файлу",
                            normalPath, normalPath));
                }

                byte[] bytes = inputStream.readAllBytes();
                if (bytes.length == 0) {
                    throw new IOException("Файл ресурса пуст: " + normalPath);
                }

                return new String(bytes, StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new IOException(String.format(
                        "Ошибка при чтении ресурса '%s': %s",
                        normalPath, e.getMessage()), e);
            }
        }

    public static class DocumentResourceValidator {
        private static final Logger logger = LoggerFactory.getLogger(DocumentResourceValidator.class);

        public static void validateAllDocumentValues() {
            Map<String, Map<String, String>> allValues = getAllDocumentValuesMap();

            ClassLoader classLoader = currentThread().getContextClassLoader();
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
