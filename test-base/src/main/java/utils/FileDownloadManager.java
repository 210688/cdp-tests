package utils;

import io.restassured.response.Response;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

    // Метод автоматически извлекает имя файла из response
    public void downloadAndValidateFile(Response response) {
        String fileName = extractFilenameFromResponse(response); // <- добавил извлечение имени
        downloadAndValidateFile(response, fileName);
    }











    public void downloadAndValidateFile(Response response) {
        validateDownloadResponse(response);
        saveFileToFolder(response, fileName);
        checkFileAfterDownload(downloadPath, fileName);
    }

   /* private void validateDownloadResponse(Response response, String expectedFilename) {
        step("Проверить, что ответ содержит файл для скачивания и имя файла" + expectedFilename, () -> {
            // Проверка статуса и заголовков
            response.then()
                    .assertThat()
                    .statusCode(200)
                    .header("Content-Disposition", containsString("attachment;"));

            // Проверка наличия filename
            String contentDisposition = response.header("Content-Disposition");
            assertThat(contentDisposition)
                    .as("Content-Disposition должен содержать filename")
                    .contains("filename=");

            // Проверка Content-Type
            String contentType = response.header("Content-Type");
            assertThat(ALLOWED_CONTENT_TYPES)
                    .as("Неверный тип контента. Ожидается один из: %s, получен: %s",
                            ALLOWED_CONTENT_TYPES, contentType)
                    .contains(contentType);

            // Проверка размера контента
            String contentLength = response.header("Content-Length");
            if (contentLength != null) {
                assertThat(contentLength)
                        .as("Неверный размер контента: Content-Length пустой или null")
                        .isNotEmpty()
                        .matches("\\d+");
            }

            // Проверка имени файла (если передано)
            if (expectedFilename != null) {
                String contentDisposition = response.header("Content-Disposition");
                String actualFilename = extractFilename(contentDisposition);
                assertThat(actualFilename)
                        .as("Ожидалось имя файла: '%s', получено: '%s'",
                                expectedFilename, actualFilename)
                        .isEqualTo(expectedFilename);
            }

        });
    }*/

    /**
     * Базовый метод без проверки имени файла
     */
    private void validateDownloadResponse(Response response) {
        validateDownloadResponse(response, null, null);
    }

    /**
     * Метод с проверкой точного имени файла
     */
    private void validateDownloadResponse(Response response, String expectedFilename) {
        validateDownloadResponse(response, expectedFilename, null);
    }

    /**
     * Метод с проверкой расширения файла
     */
    private void validateDownloadResponse(Response response, String expectedFilename, String expectedExtension) {
        step("Проверить, что ответ содержит файл для скачивания", () -> {
            // Базовая проверка статуса и заголовков
            response.then()
                    .assertThat()
                    .statusCode(200)
                    .header("Content-Disposition", containsString("attachment"));

            // Проверка типа контента
            String contentType = response.header("Content-Type");
            assertThat(ALLOWED_CONTENT_TYPES)
                    .as("Неверный тип контента. Ожидается один из: %s, получен: %s",
                            ALLOWED_CONTENT_TYPES, contentType)
                    .contains(contentType);

            // Проверка размера контента
            String contentLength = response.header("Content-Length");
            if (contentLength != null) {
                assertThat(contentLength)
                        .as("Неверный размер контента: Content-Length пустой или null")
                        .isNotEmpty()
                        .matches("\\d+");
            }

            // Проверка имени файла если переданы параметры
            if (expectedFilename != null || expectedExtension != null) {
                String contentDisposition = response.header("Content-Disposition");
                String actualFilename = extractFilename(contentDisposition);

                assertThat(actualFilename)
                        .as("Имя файла не должно быть пустым")
                        .isNotEmpty();

                if (expectedFilename != null) {
                    assertThat(actualFilename)
                            .as("Ожидалось имя файла: '%s', получено: '%s'",
                                    expectedFilename, actualFilename)
                            .isEqualTo(expectedFilename);
                }

                if (expectedExtension != null) {
                    assertThat(actualFilename)
                            .as("Файл должен иметь расширение: '%s', получено: '%s'",
                                    expectedExtension, actualFilename)
                            .endsWith(expectedExtension);
                }
            }
        });
    }


    private void saveFileToFolder(Response response, String fileName) {
        step("Сохранить файл в папке", () -> {
            Path directoryPath = Paths.get(downloadPath);
            createDirectory(directoryPath);
            File file = new File(directoryPath.toFile(), fileName);
            writeFile(file, response.getBody().asByteArray());
        });
    }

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

    // Проверить содержимое PDF файла, если необходимо
    private void checkPdfContentInPageRange(String fileName, int startPage, int endPage, String expectedContent) {
        step(String.format("Проверить содержимое PDF файла '%s' с %d по %d страницу", fileName, startPage, endPage), () -> {
            Path filePath = Path.of(downloadPath, fileName);
            try {
                long maxFileSizeInBytes = 5 * 1024 * 1024;
                long actualSize = Files.size(filePath);
                if (actualSize > maxFileSizeInBytes) {
                    throw new IllegalStateException("PDF-файл слишком большой для анализа: " + actualSize + " байт (> 5MB)");
                }
            } catch (IOException e) {
                throw new RuntimeException("Ошибка при получении размера файла: " + fileName, e);
            }

            try (PDDocument document = PDDocument.load(filePath.toFile())) {
                int totalPages = document.getNumberOfPages();
                if (startPage < 1 || endPage > totalPages || startPage > endPage) {
                    throw new IllegalArgumentException("Неверный диапазон страниц: " + startPage + "-" + endPage);
                }

                PDFTextStripper pdfTextStripper = new PDFTextStripper();
                pdfTextStripper.setStartPage(startPage);
                pdfTextStripper.setEndPage(endPage);

                String contentPdfFile = pdfTextStripper.getText(document);
                String actualContentResult = contentPdfFile.trim().replaceAll("\\s+", " ");
                String expectedContentResult = expectedContent.trim().replaceAll("\\s+", " ");

                if (!actualContentResult.contains(expectedContentResult)) {
                    int maxLogLength = 1000;
                    String shortContent = actualContentResult.length() > maxLogLength
                            ? actualContentResult.substring(0, maxLogLength) + "..."
                            : actualContentResult;

                    logger.error("ОШИБКА: содержимое файла (обрезано до {} символов):\n{}", shortContent.length(), shortContent);
                    logger.error("Ожидаемое содержимое:\n{}", expectedContentResult);
                }

                assertThat(actualContentResult)
                        .as("Содержимое файла не соответствует ожиданиям в диапазоне страниц " + startPage + "-" + endPage)
                        .contains(expectedContentResult);

            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении PDF файла: " + fileName, e);
            }
        });
    }

    // Метод для проверки всей книги (всех страниц)
    public void checkPdfFileContent(String fileName, String expectedContent) {
        try (PDDocument document = PDDocument.load(Path.of(downloadPath, fileName).toFile())) {
            int totalPages = document.getNumberOfPages();
            checkPdfContentInPageRange(fileName, 1, totalPages, expectedContent);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при чтении PDF файла: " + fileName, e);
        }
    }

    // Метод для проверки конкретной страницы
    public void checkPdfFileContentOnPage(String fileName, int pageNumber, String expectedContent) {
        checkPdfContentInPageRange(fileName, pageNumber, pageNumber, expectedContent);
    }

    public void checkPdfPageCount(String fileName, int expectedPageCount) {
        step("Проверить количество страниц в PDF файле " + fileName, () -> {
            Path filePath = Path.of(downloadPath, fileName);

            try (PDDocument document = PDDocument.load(filePath.toFile())) {
                int actualPageCount = document.getNumberOfPages();
                if (actualPageCount != expectedPageCount) {
                    throw new AssertionError(
                            "Ожидалось страниц: " + expectedPageCount + ", но найдено: " + actualPageCount);
                }
            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении PDF файла: " + fileName, e);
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

    public void checkDocxFileContent(String fileName, String expectedContent) {
        step("Проверить содержимое DOCX файла (безопасно для Jenkins)", () -> {
            Path filePath = Path.of(downloadPath, fileName);

            try {
                long fileSizeBytes = Files.size(filePath);
                logger.info("Размер DOCX-файла '{}': {} байт", fileName, fileSizeBytes);

                // Ограничение размера — 5 МБ
                long maxFileSizeInBytes = 5 * 1024 * 1024;
                if (fileSizeBytes > maxFileSizeInBytes) {
                    throw new IllegalStateException("DOCX-файл слишком большой для анализа: " +
                            fileSizeBytes + " байт (> 5MB)");
                }
            } catch (IOException e) {
                throw new RuntimeException("Ошибка при получении размера файла: " + fileName, e);
            }

            try (InputStream inputStream = Files.newInputStream(filePath);
                 XWPFDocument document = new XWPFDocument(inputStream)) {

                StringBuilder contentDocxFile = new StringBuilder();
                int maxCharsToRead = 1_000_000;
                for (XWPFParagraph paragraph : document.getParagraphs()) {
                    String text = paragraph.getText();
                    if (text != null && !text.isBlank()) {
                        if (contentDocxFile.length() + text.length() > maxCharsToRead) {
                            logger.warn("Ограничено чтение файла — достигнут лимит текста ({} символов)", maxCharsToRead);
                            break;
                        }
                        contentDocxFile.append(text).append(" ");
                    }
                }

                String actualContentResult = contentDocxFile.toString().trim().replaceAll("\\s+", " ");
                String expectedContentResult = expectedContent.trim().replaceAll("\\s+", " ");

                if (!actualContentResult.contains(expectedContentResult)) {
                    int maxLogLength = 300;
                    String shortContent = actualContentResult.length() > maxLogLength
                            ? actualContentResult.substring(0, maxLogLength) + "..."
                            : actualContentResult;

                    logger.error("Содержимое DOCX-файла (обрезано до {} символов):\n{}", shortContent.length(), shortContent);
                    logger.error("Ожидаемое содержимое:\n{}", expectedContentResult);
                }

                assertThat(actualContentResult)
                        .as("Содержимое DOCX файла не соответствует ожиданиям.")
                        .contains(expectedContentResult);

            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении DOCX файла: " + fileName, e);
            }
        });
    }

    public void checkXlsxFileContent(String fileName, String expectedContent) {
        step(String.format("Проверить содержимое XLSX файла '%s'", fileName), () -> {
            Path filePath = Path.of(downloadPath, fileName);

            if (!Files.exists(filePath)) {
                throw new RuntimeException("Файл не найден: " + filePath);
            }

            long maxSize = 10 * 1024 * 1024; // 10MB лимит
            if (Files.size(filePath) > maxSize) {
                throw new RuntimeException("Файл слишком большой: " + filePath);
            }

            try (InputStream is = Files.newInputStream(filePath);
                 Workbook workbook = WorkbookFactory.create(is)) {

                String actualContent = readStringCells(workbook);
                String normalizedActual = normalizeContent(actualContent);
                String normalizedExpected = normalizeContent(expectedContent);

                assertThat(normalizedActual)
                        .as("Проверка содержимого XLSX\nОжидалось: '%s'\nПолучено: '%s'",
                                normalizedExpected, normalizedActual)
                        .contains(normalizedExpected);

            } catch (IOException e) {
                throw new UncheckedIOException("Ошибка чтения файла", e);
            } catch (Exception e) { // Общий обработчик для других исключений
                throw new RuntimeException("Ошибка при обработке XLSX файла", e);
            }
        });
    }

    private String readStringCells(Workbook workbook) {
        StringBuilder content = new StringBuilder();
        for (Sheet sheet : workbook) {
            for (Row row : sheet) {
                for (Cell cell : row) {
                    if (cell.getCellType() == CellType.STRING) {
                        content.append(cell.getStringCellValue()).append(" ");
                    }
                }
            }
        }
        return content.toString();
    }

    private String normalizeContent(String text) {
        return text.trim()
                .replaceAll("\\s+", " ");
    }

    /**
     * Метод для извлечения имени файла из Content-Disposition
     */
    private String extractFilename(String contentDisposition) {
        if (contentDisposition == null) {
            return null;
        }

        // filename* (UTF-8 версия)
        if (contentDisposition.contains("filename*=")) {
            Pattern utf8Pattern = Pattern.compile("filename\\*=[^']+''([^;]+)");
            Matcher utf8Matcher = utf8Pattern.matcher(contentDisposition);
            if (utf8Matcher.find()) {
                return utf8Matcher.group(1);
            }
        }

        // Обычный filename
        Pattern pattern = Pattern.compile("filename=\"?([^\";]+)");
        Matcher matcher = pattern.matcher(contentDisposition);
        if (matcher.find()) {
            return matcher.group(1);
        }

        return null;
    }
}