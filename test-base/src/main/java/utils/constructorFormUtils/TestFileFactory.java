package utils.constructorFormUtils;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TestFileFactory {
    private TestFileFactory() {}

    public static Path fileOfSize(Path dir, long bytes, String extension) throws IOException {
        if (extension == null || extension.isBlank()) extension = ".bin";
        if (!extension.startsWith(".")) extension = "." + extension;

        Path file = Files.createTempFile(dir, "upload_test_", extension);

        try (RandomAccessFile raf = new RandomAccessFile(file.toFile(), "rw")) {
            raf.setLength(bytes);
        }

        return file;
    }

    public static Path fileMb(Path dir, int mb, String extension) throws IOException {
        return fileOfSize(dir, (long) mb * 1024 * 1024, extension);
    }

    public static Path fileKb(Path dir, int kb, String extension) throws IOException {
        return fileOfSize(dir, (long) kb * 1024, extension);
    }
}