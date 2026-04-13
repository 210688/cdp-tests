package helpers.junit.extension.cdp_2;

import helpers.junit.annotations.cdp_2.TestDir;
import org.junit.jupiter.api.extension.*;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;

public class TestFilesExtension implements BeforeEachCallback, AfterEachCallback, ParameterResolver {
    private static final boolean KEEP_FILES = false;

    private static final ExtensionContext.Namespace NS =
            ExtensionContext.Namespace.create(TestFilesExtension.class);

    private static final String KEY_DIR = "testDir";

    private static final Path ROOT =
            Paths.get(System.getProperty("user.dir"), "test-base", "filesForTemp");

    @Override
    public void beforeEach(ExtensionContext context) throws Exception {
        Files.createDirectories(ROOT);

        String safeName = safeName(context.getDisplayName());
        Path dir = Files.createTempDirectory(ROOT, safeName + "_");

        context.getStore(NS).put(KEY_DIR, dir);
    }

    @Override
    public void afterEach(ExtensionContext context) throws Exception {
        Path dir = context.getStore(NS).remove(KEY_DIR, Path.class);
        if (dir != null && !KEEP_FILES) {
            deleteRecursively(dir);
        }
    }

    public static Path testDir(ExtensionContext context) {
        Path dir = context.getStore(NS).get(KEY_DIR, Path.class);
        if (dir == null) {
            throw new IllegalStateException("testDir не объявлена. Забыли объявить TestFilesExtension?");
        }
        return dir;
    }

    @Override
    public boolean supportsParameter(ParameterContext pc, ExtensionContext ec) {
        return pc.getParameter().getType().equals(Path.class)
                && pc.isAnnotated(TestDir.class);
    }

    @Override
    public Object resolveParameter(ParameterContext pc, ExtensionContext ec) {
        return ec.getStore(NS).get(KEY_DIR, Path.class);
    }

    private static String safeName(String name) {
        if (name == null || name.isBlank()) return "test";
        return name.replaceAll("[^a-zA-Z0-9._-]+", "_");
    }

    private static void deleteRecursively(Path root) throws IOException {
        if (!Files.exists(root)) return;

        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Files.deleteIfExists(file);
                return FileVisitResult.CONTINUE;
            }

            @Override public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                Files.deleteIfExists(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}