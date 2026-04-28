package utils.constructorFormUtils;

import java.nio.file.Path;
import java.util.Map;

public final class MimeTypeResolver {

    private static final Map<String, String> MIME_TYPES = Map.of(
            "pdf", "application/pdf",
            "png", "image/png",
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "csv", "text/csv",
            "txt", "text/plain",
            "json", "application/json",
            "xml", "application/xml",
            "bin", "application/octet-stream"
    );

    private MimeTypeResolver() {}

    public static String resolve(Path file) {
        String name = file.getFileName().toString();
        int dot = name.lastIndexOf('.');

        if (dot == -1) {
            return "application/octet-stream";
        }

        String ext = name.substring(dot + 1).toLowerCase();

        return MIME_TYPES.getOrDefault(ext, "application/octet-stream");
    }
}