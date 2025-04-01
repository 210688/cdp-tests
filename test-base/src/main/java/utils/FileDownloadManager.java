package utils;

import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.zip.ZipInputStream;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

public class FileDownloadManager {
    private static final Logger logger = LoggerFactory.getLogger(FileDownloadManager.class);
    private static final String RESOURCE_DIR = "test-base/src/main/resources/filesForTests/directoryForTempFiles";

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "application/pdf"
    );

    private final String downloadPath;
    private final String fileName;

    public FileDownloadManager(String downloadPath, String fileName) {
        this.downloadPath = downloadPath;
        this.fileName = fileName;
    }

    public void downloadAndValidateFile(Response response) {
        validateDownloadResponse(response);
        saveFileToFolder(response, fileName);
        checkFileAfterDownload(downloadPath, fileName);
    }

    private void validateDownloadResponse(Response response) {
        step("Проверить, что файл скачивается, имеет ненулевой размер, размер больше 0, проверка контекста файла", () -> {
            response.then()
                    .assertThat()
                    .statusCode(200);

            response.then()
                    .assertThat()
                    .header("Content-Disposition", containsString("attachment;"));

            assertThat(ALLOWED_CONTENT_TYPES)
                    .as("Неверный тип контента")
                    .contains(response.header("Content-Type"));

            response.then()
                    .assertThat()
                    .header("Content-Length", not(emptyOrNullString()));

            byte[] fileBytes = response.getBody().asByteArray();
            assertThat(fileBytes)
                    .as("Файл не должен быть пустым")
                    .isNotEmpty();

            assertThat(fileBytes.length)
                    .as("Размер файла должен быть больше 0")
                    .isGreaterThan(0);

            validateFileContent(fileBytes, response.header("Content-Type"));
        });
    }

    private void validateFileContent(byte[] fileBytes, String contentType) {
        try {
            if (contentType.equals("application/zip")) {
                try (ZipInputStream zipStream = new ZipInputStream(new ByteArrayInputStream(fileBytes))) {
                    assertThat(zipStream.getNextEntry())
                            .as("ZIP-архив пустой или поврежден")
                            .isNotNull();
                }
            } else if (contentType.startsWith("image/")) {
                BufferedImage image = ImageIO.read(new ByteArrayInputStream(fileBytes));
                assertThat(image)
                        .as("Файл не является изображением")
                        .isNotNull();
            }
        } catch (IOException e) {
            throw new AssertionError("Ошибка при валидации содержимого файла: " + e.getMessage(), e);
        }
    }

    private void saveFileToFolder(Response response, String fileName) {
        step("Сохранить файл в папке", () -> {
            Path directoryPath = Paths.get(RESOURCE_DIR);
            createDirectory(directoryPath);
            Path filePath = directoryPath.resolve(fileName);
            writeFile(filePath, response.getBody().asByteArray());
        });
    }

    public static void checkFileAfterDownload(String directoryPath, String fileName) {
        step("Проверить существование загруженного файла", () -> {
            Path dirPath = Paths.get(directoryPath);
            Path filePath = dirPath.resolve(fileName);

            assertThat(Files.exists(dirPath))
                    .as("Директория не существует: " + directoryPath)
                    .isTrue();

            assertThat(Files.isDirectory(dirPath))
                    .as("Указанный путь не является директорией: " + directoryPath)
                    .isTrue();

            assertThat(Files.exists(filePath))
                    .as("Файл не найден: " + fileName + " в директории: " + directoryPath)
                    .isTrue();
        });
    }

    private void createDirectory(Path directoryPath) {
        try {
            Files.createDirectories(directoryPath);
            logger.info("Директория создана: {}", directoryPath.toAbsolutePath());
        } catch (IOException e) {
            logger.error("Ошибка создания директории: {}", directoryPath, e);
            throw new RuntimeException("Не удалось создать директорию: " + directoryPath, e);
        }
    }

    private void writeFile(Path filePath, byte[] fileData) {
        try {
            Files.write(filePath, fileData);
            logger.info("Файл сохранен в: {}", filePath.toAbsolutePath());
        } catch (IOException e) {
            logger.error("Ошибка сохранения файла: {}", filePath.getFileName(), e);
            throw new RuntimeException("Ошибка сохранения файла: " + filePath, e);
        }
    }
}






