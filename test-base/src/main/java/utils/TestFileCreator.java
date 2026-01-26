package utils;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

public class TestFileCreator {

    private static final Random random = new Random();

    public enum FileType {
        PDF(".pdf", "application/pdf"),
        JPG(".jpg", "image/jpeg"),
        JPEG(".jpeg", "image/jpeg"),
        DOC(".doc", "application/msword"),
        DOCX(".docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");

        private final String extension;
        private final String mimeType;

        FileType(String extension, String mimeType) {
            this.extension = extension;
            this.mimeType = mimeType;
        }

        public String getExtension() {
            return extension;
        }

        public String getMimeType() {
            return mimeType;
        }
    }

    /**
     * Создаем файл с указанным именем, типом и размером
     */
    public static File createFile(String filename, FileType type, int sizeMb) throws IOException {
        Path tempDir = Files.createTempDirectory("test_files_");
        Path filePath = tempDir.resolve(filename);
        File file = filePath.toFile();
        try (FileOutputStream fos = new FileOutputStream(file)) {
            byte[] data = new byte[sizeMb * 1024 * 1024];
            random.nextBytes(data);
            fos.write(data);
        }

        return file;
    }
    public static boolean deleteFile(File file) {
        if (file == null || !file.exists()) {
            return true;
        }

        boolean deleted = file.delete();
        if (!deleted) {
            System.err.println("Не удалось удалить файл: " + file.getAbsolutePath());
            file.deleteOnExit();
        }
        return deleted;
    }

}