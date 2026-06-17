package pages;

import org.junit.jupiter.api.AfterEach;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

import static io.qameta.allure.Allure.addAttachment;
import static io.qameta.allure.Allure.step;

public abstract class BaseFileStorageTest {

    private static final Logger log = LoggerFactory.getLogger(BaseFileStorageTest.class);

    private final List<String> filesToDeleteAfterTest = new ArrayList<>();

    protected void registerFileForCleanup(String fileId) {
        filesToDeleteAfterTest.add(fileId);
    }

    @AfterEach
    void deleteRegisteredFiles() {
        filesToDeleteAfterTest.forEach(this::deleteFileSafely);
        filesToDeleteAfterTest.clear();
    }

    private void deleteFileSafely(String fileId) {
        try {
            step("Удалить загруженный файл c : " + fileId, () -> {
                deleteFileFromStorage(fileId);
            });

        } catch (Exception e) {
            log.warn("Failed to delete uploaded test file with id {}", fileId, e);

            addAttachment(
                    "Не удалось удалить загруженный тестовый файл",
                    "text/plain",
                    "fileId: " + fileId + "\nerror: " + e.getMessage()
            );
        }
    }

    protected abstract void deleteFileFromStorage(String fileId);
}