package utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class ClasspathResources {

    private ClasspathResources() {}

    public static String readAsString(String resourcePath) {
        if (resourcePath == null || resourcePath.trim().isEmpty()) {
            throw new IllegalArgumentException("resourcePath null/пустой");
        }

        String path = normalize(resourcePath.trim());

        try (InputStream is = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(path)) {

            if (is == null) {
                throw new IllegalArgumentException("Ресурс не найден в classpath: " + path);
            }

            return new String(is.readAllBytes(), StandardCharsets.UTF_8);

        } catch (IOException e) {
            throw new RuntimeException("Не удалось прочитать файл: " + path, e);
        }
    }

    public static boolean exists(String resourcePath) {
        if (resourcePath == null || resourcePath.trim().isEmpty()) {
            return false;
        }

        String path = normalize(resourcePath.trim());

        return Thread.currentThread()
                .getContextClassLoader()
                .getResource(path) != null;
    }

    private static String normalize(String resourcePath) {
        return resourcePath.startsWith("/")
                ? resourcePath.substring(1)
                : resourcePath;
    }
}