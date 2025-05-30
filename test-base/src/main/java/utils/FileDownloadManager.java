package utils;

import io.restassured.response.Response;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;

public class FileDownloadManager {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "application/octet-stream",
            "image/jpeg",
            "image/png",
            "text/plain",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document;charset=UTF-8",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/pdf;charset=UTF-8",
            "application/octet-stream;charset=UTF-8",
            "application/msword;charset=UTF-8",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    );

    private static final Logger logger = LoggerFactory.getLogger(FileDownloadManager.class);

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
        step("Проверить, что ответ содержит файл для скачивания", () -> {
            // Проверить статус ответа
            response.then()
                    .assertThat()
                    .statusCode(200)
                    .header("Content-Disposition", containsString("attachment;"));

            // Проверить тип содержимого (Content-Type)
            assertThat(ALLOWED_CONTENT_TYPES)
                    .as("Неверный тип контента")
                    .contains(response.header("Content-Type"));

            // Проверить наличие Content-Length
            String contentLength = response.header("Content-Length");
            if (contentLength != null) {
                assertThat(contentLength)
                        .as("Неверный размер контента")
                        .isNotEmpty();
            }
        });
    }


    private void saveFileToFolder(Response response, String fileName) {
        step("Сохранить файл в папке", () -> {
            Path currentRelativePath = Paths.get("");
            String basePath = currentRelativePath.toAbsolutePath().toString() + "/test-base/src/main/resources/filesForTests/directoryForTempFiles";
            Path directoryPath = Paths.get(basePath);
            createDirectory(directoryPath);
            File file = new File(directoryPath.toFile(), fileName);

            // Проверка на существование файла
            if (file.exists()) {
                logger.warn("Файл уже существует: " + file.getPath());
            }

            writeFile(file, response.getBody().asByteArray());
        });
    }

    // Проверить, что файл существует после загрузки.
    public static void checkFileAfterDownload(String directoryPath, String fileName) {
        step("Проверить существование загруженного файла", () -> {
            Path dirPath = Path.of(directoryPath);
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

    // Проверять содержимое PDF файла, если необходимо
    public void checkPdfFileContent(String fileName, String expectedContent) {
        step("Проверить содержимое PDF файла", () -> {
            Path filePath = Path.of(downloadPath, fileName);
            try (PDDocument document = PDDocument.load(filePath.toFile())) {
                PDFTextStripper pdfTextStripper = new PDFTextStripper();
                String contentPdfFile = pdfTextStripper.getText(document);
                // Удаляем лишние строки и пробелы
                String actualContentResult = contentPdfFile.trim().replaceAll("\\s+", " ");
                String expectedContentResult = expectedContent.trim().replaceAll("\\s+", " ");

                logger.info("Содержимое файла:\n{}", actualContentResult);
                logger.info("Ожидаемое содержимое:\n{}", expectedContentResult);

                assertThat(actualContentResult)
                        .as("Содержимое файла не соответствует ожиданиям.")
                        .contains(expectedContentResult);

            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении PDF файла: " + fileName, e);
            }
        });
    }

    // Проверять содержимое DOCX файла, если необходимо
    public void checkDocxFileContent(String fileName, String expectedContent) {
        step("Проверить содержимое DOCX файла", () -> {
            Path filePath = Path.of(downloadPath, fileName);
            try (XWPFDocument document = new XWPFDocument(Files.newInputStream(filePath))) {
                StringBuilder contentDocxFile = new StringBuilder();
                for (XWPFParagraph paragraph : document.getParagraphs()) {
                    contentDocxFile.append(paragraph.getText()).append("\n");
                }
                assertThat(contentDocxFile.toString())
                        .as("Содержимое файла не соответствует ожиданиям.")
                        .contains(expectedContent);
            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении DOCX файла: " + fileName, e);
            }
        });
    }
    // Проверять содержимое XLSX файла, если необходимо
    public void checkXlsxFileContent(String fileName, String expectedContent) {
        step("Проверить содержимое XLSX файла", () -> {
            Path filePath = Path.of(downloadPath, fileName);
            try (Workbook workbook = new XSSFWorkbook(filePath.toFile())) {
                StringBuilder actualContentBuilder = new StringBuilder();

                // Проходим по всем листам в рабочей книге
                for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                    Sheet sheet = workbook.getSheetAt(i);

                    // Проходим по всем строкам в листе
                    for (Row row : sheet) {
                        for (Cell cell : row) {
                            // Получаем текстовое содержимое ячейки
                            if (cell.getCellType() == CellType.STRING) {
                                actualContentBuilder.append(cell.getStringCellValue()).append(" ");
                            }
                        }
                    }
                }

                // Удаляем лишние строки и пробелы
                String actualContentResult = actualContentBuilder.toString().trim().replaceAll("\\s+", " ");
                String expectedContentResult = expectedContent.trim().replaceAll("\\s+", " ");

                logger.info("Содержимое файла:\n{}", actualContentResult);
                logger.info("Ожидаемое содержимое:\n{}", expectedContentResult);

                // Обновите проверку, если ожидаемое содержимое изменилось
                assertThat(actualContentResult)
                        .as("Содержимое файла не соответствует ожиданиям.")
                        .contains(expectedContentResult);

            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении XLSX файла: " + fileName, e);
            }
        });
    }


    private void createDirectory(Path directoryPath) {
        try {
            Files.createDirectories(directoryPath);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать директорию: " + directoryPath, e);
        }
    }

    private void writeFile(File file, byte[] fileData) {
        try (FileOutputStream outputStream = new FileOutputStream(file)) {
            outputStream.write(fileData);
            logger.info("Файл сохранен в: " + file.getPath());
        } catch (IOException e) {
            logger.error("Ошибка сохранения файла: " + file.getName(), e);
            throw new RuntimeException("Ошибка сохранения файла", e);
        }
    }
}