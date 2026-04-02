package utils;

import io.restassured.response.Response;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.assertj.core.api.SoftAssertions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static data.endpoints.ConstructorFormEndpoint.DOWNLOAD_FILE_ENDPOINT;
import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static utils.SoftAssertUtils.assertAll;
import static utils.SoftAssertUtils.softAssertions;

public class FileDownloadManager {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "application/octet-stream",
            "image/jpeg",
            "image/png",
            "text/plain",
            "text/xml",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document;charset=UTF-8",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/pdf;charset=UTF-8",
            "application/octet-stream;charset=UTF-8",
            "application/msword;charset=UTF-8",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    );

    private static final Logger logger = LoggerFactory.getLogger(FileDownloadManager.class);

    private final String downloadPath;
    private final String fileName;

// ========== КОНСТРУКТОРЫ ==========

    /**
     * Конструктор с путем загрузки и именем файла
     */
    public FileDownloadManager(String downloadPath, String fileName) {
        this.downloadPath = downloadPath;
        this.fileName = fileName;
    }

    /**
     * Конструктор только с путем загрузки (имя файла будет извлекаться из response)
     */
    public FileDownloadManager(String downloadPath) {
        this.downloadPath = downloadPath;
        this.fileName = null;
    }

    /**
     * Конструктор по умолчанию
     */
    public FileDownloadManager() {
        this.downloadPath = "downloads";
        this.fileName = null;
    }

    // ========== ОСНОВНЫЕ МЕТОДЫ ДЛЯ ПОЛНОГО ЦИКЛА СКАЧИВАНИЯ ==========

    /**
     * Цикл: проверка ответа → сохранение файла → проверка файла
     * Использует имя файла из конструктора или извлекает из response
     */
    public void downloadAndValidateFile(Response response) {
        String actualFileName = this.fileName != null ? this.fileName : extractFilenameFromResponse(response);
        step("Скачать и проверить файл: " + actualFileName, () -> {
            validateDownloadResponse(response);
            saveFileToFolder(response, actualFileName);
            checkFileAfterDownload(actualFileName);
            assertAll();
        });
    }

    /**
     * Цикл с указанием имени файла (переопределяет имя из конструктора)
     */
    public void downloadAndValidateFile(Response response, String fileName) {
        step("Скачать и проверить файл: " + fileName, () -> {
            validateDownloadResponse(response);
            saveFileToFolder(response, fileName);
            checkFileAfterDownload(fileName);
            assertAll();
        });
    }

    /**
     * Ццикл с проверкой ожидаемого имени и расширения
     */
    public void downloadAndValidateFile(Response response, String expectedFileName, String expectedExtension) {
        String actualFileName = this.fileName != null ? this.fileName : extractFilenameFromResponse(response);
        step("Скачать и проверить файл: " + actualFileName, () -> {
            validateDownloadResponse(response, expectedFileName, expectedExtension);
            saveFileToFolder(response, actualFileName);
            checkFileAfterDownload(actualFileName);
            assertAll();
        });
    }

    /**
     * Цикл только с проверкой расширения
     */
    public void downloadAndValidateFileWithExtension(Response response, String expectedExtension) {
        downloadAndValidateFile(response, null, expectedExtension);
    }

    // ========== МЕТОДЫ ПРОВЕРКИ HTTP-ОТВЕТА ==========

    /**
     * Метод без проверки имени файла
     */
    public void validateDownloadResponse(Response response) {
        validateDownloadResponse(response, null, null);
    }

    /**
     * Метод с проверкой точного имени файла
     */
    public void validateDownloadResponse(Response response, String expectedFilename) {
        validateDownloadResponse(response, expectedFilename, null);
    }

    /**
     * Основной метод проверки ответа с файлом
     */
    public void validateDownloadResponse(Response response, String expectedFilename, String expectedExtension) {
        step("Проверить ответ с файлом для скачивания", () -> {
            // Базовая проверка статуса и заголовков
            response.then()
                    .assertThat()
                    .statusCode(200)
                    .header("Content-Disposition", containsString("attachment"));

            // Проверка типа контента
            String contentType = response.header("Content-Type");
            softAssertions()
                    .assertThat(contentType)
                    .as("Content-Type не должен быть пустым")
                    .isNotEmpty();
            softAssertions()
                    .assertThat(ALLOWED_CONTENT_TYPES)
                    .as("Неверный тип контента '%s'. Разрешенные типы: %s",
                            contentType, ALLOWED_CONTENT_TYPES)
                    .contains(contentType);

            // Проверка размера контента
            String contentLength = response.header("Content-Length");
            if (contentLength != null) {
                softAssertions()
                        .assertThat(contentLength)
                        .as("Неверный размер контента: Content-Length пустой или null")
                        .isNotEmpty()
                        .matches("\\d+");

                long size = Long.parseLong(contentLength);
                softAssertions()
                        .assertThat(size)
                        .as("Размер файла должен быть больше 0")
                        .isGreaterThan(0);
            }

            // Проверка имени файла если переданы параметры
            if (expectedFilename != null || expectedExtension != null) {
                String actualFilename = this.fileName != null ? this.fileName : extractFilenameFromResponse(response);
                softAssertions()
                        .assertThat(actualFilename)
                        .as("Имя файла не должно быть пустым")
                        .isNotEmpty();

                if (expectedFilename != null) {
                    softAssertions()
                            .assertThat(actualFilename)
                            .as("Ожидалось имя файла: '%s', получено: '%s'",
                                    expectedFilename, actualFilename)
                            .isEqualTo(expectedFilename);
                }

                if (expectedExtension != null) {
                    softAssertions()
                            .assertThat(actualFilename)
                            .as("Файл должен иметь расширение: '%s', получено: '%s'",
                                    expectedExtension, actualFilename)
                            .endsWith(expectedExtension);
                }
            }
        });
    }

    // ========== МЕТОДЫ ДЛЯ СОХРАНЕНИЯ ФАЙЛА ==========

    /**
     * Сохраняет файл из response в указанную папку
     */
    private void saveFileToFolder(Response response, String fileName) {
        step("Сохранить файл: " + fileName, () -> {
            // Создаем папку если не существует
            Path downloadDir = Paths.get(downloadPath);
            if (!Files.exists(downloadDir)) {
                Files.createDirectories(downloadDir);
            }

            // Сохраняем файл
            File file = new File(downloadDir.toFile(), fileName);

            // методы сохранения в зависимости от типа контента
            if (response.contentType().contains("text")) {
                // Для текстовых файлов
                String content = response.getBody().asString();
                Files.write(file.toPath(), content.getBytes());
            } else {
                // Для бинарных файлов
                InputStream inputStream = response.getBody().asInputStream();
                Files.copy(inputStream, file.toPath());
            }
            softAssertions()
                    .assertThat(file)
                    .as("Файл не был сохранен: " + file.getAbsolutePath())
                    .exists()
                    .isFile()
                    .canRead();
        });
    }

    // ========== МЕТОДЫ ДЛЯ ПРОВЕРКИ СКАЧАННОГО ФАЙЛА ==========

    /**
     * Проверяет файл после скачивания (использует путь из конструктора)
     */
    public void checkFileAfterDownload(String fileName) {
        checkFileAfterDownload(this.downloadPath, fileName);
    }

    /**
     * Проверяет файл после скачивания с указанием пути
     */
    public void checkFileAfterDownload(String folderPath, String fileName) {
        step("Проверить скачанный файл: " + fileName, () -> {
            Path filePath = Paths.get(folderPath, fileName);
            File file = filePath.toFile();

            // Проверка существования и типа
            softAssertions()
                    .assertThat(file)
                    .as("Файл не найден: " + filePath.toAbsolutePath())
                    .exists()
                    .isFile()
                    .canRead();

            // Проверка размера
            long fileSize = file.length();
            softAssertions()
                    .assertThat(fileSize)
                    .as("Файл не должен быть пустым")
                    .isGreaterThan(0);

            // Проверка расширения
            softAssertions()
                    .assertThat(fileName)
                    .as("Имя файла должно содержать расширение")
                    .contains(".");

            // Дополнительные проверки в зависимости от типа файла
            checkFileByType(file, fileName);
        });
    }

    /**
     * Дополнительные проверки в зависимости от типа файла
     */
    private void checkFileByType(File file, String fileName) {
        String lowerCaseName = fileName.toLowerCase();

        if (lowerCaseName.endsWith(".pdf")) {
            checkPdfFile(file);
        } else if (lowerCaseName.endsWith(".csv")) {
            checkCsvFile(file);
        } else if (lowerCaseName.endsWith(".zip")) {
            checkZipFile(file);
        } else if (lowerCaseName.endsWith(".jpg") || lowerCaseName.endsWith(".jpeg")) {
            checkImageFile(file);
        } else if (lowerCaseName.endsWith(".png")) {
            checkImageFile(file);
        } else if (lowerCaseName.endsWith(".txt")) {
            checkTextFile(file);
        }
    }

    private void checkPdfFile(File file) {
        try {
            byte[] header = Files.readAllBytes(file.toPath());
            if (header.length >= 4) {
                String headerStr = new String(header, 0, 4);
                softAssertions()
                        .assertThat(headerStr)
                        .as("Файл не является валидным PDF")
                        .isEqualTo("%PDF");
            }
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при проверке PDF файла", e);
        }
    }

    private void checkCsvFile(File file) {
        try {
            List<String> lines = Files.readAllLines(file.toPath());
            softAssertions()
                    .assertThat(lines)
                    .as("CSV файл не должен быть пустым")
                    .isNotEmpty();

            // Проверяем что есть хотя бы одна строка с данными
            softAssertions()
                    .assertThat(lines.get(0))
                    .as("CSV файл должен содержать данные")
                    .isNotEmpty();
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при проверке CSV файла", e);
        }
    }

    private void checkZipFile(File file) {
        softAssertions()
                .assertThat(file.length())
                .as("ZIP файл слишком мал для быть валидным")
                .isGreaterThan(100);
    }

    private void checkImageFile(File file) {
        softAssertions()
                .assertThat(file.length())
                .as("Изображение слишком мало")
                .isGreaterThan(100);
    }

    private void checkTextFile(File file) {
        try {
            String content = Files.readString(file.toPath());
            softAssertions()
                    .assertThat(content)
                    .as("Текстовый файл не должен быть пустым")
                    .isNotEmpty();
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при проверке текстового файла", e);
        }
    }

    // ========== SOFT ASSERTIONS МЕТОДЫ ==========

    /**
     * Выполняет все soft assertions
     */
    public void assertAll() {
        step("Выполнить все проверки", SoftAssertUtils::assertAll);
    }

    /**
     * Возвращает экземпляр SoftAssertions для кастомных проверок
     */
    public SoftAssertions getSoftAssertions() {
        return softAssertions();
    }

    // ========== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ДЛЯ ИЗВЛЕЧЕНИЯ ИМЕНИ ФАЙЛА ==========

    /**
     * Извлекает имя файла из response
     */
    public String extractFilenameFromResponse(Response response) {
        String contentDisposition = response.header("Content-Disposition");
        return parseContentDisposition(contentDisposition);
    }

    /**
     * Метод для извлечения имени файла из Content-Disposition
     */
    private String parseContentDisposition(String contentDisposition) {
        if (contentDisposition == null) {
            throw new IllegalArgumentException("Content-Disposition header is missing");
        }

        // Приоритет для filename* (UTF-8 версия) - RFC 5987
        if (contentDisposition.contains("filename*=")) {
            Pattern utf8Pattern = Pattern.compile("filename\\*=[^']+''([^;]+)");
            Matcher utf8Matcher = utf8Pattern.matcher(contentDisposition);
            if (utf8Matcher.find()) {
                return utf8Matcher.group(1);
            }
        }

        Pattern pattern = Pattern.compile("filename=\"?([^\";]+)");
        Matcher matcher = pattern.matcher(contentDisposition);
        if (matcher.find()) {
            return matcher.group(1);
        }

        throw new IllegalArgumentException("Не удалось извлечь имя файла из Content-Disposition: " + contentDisposition);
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


    // Проверить содержимое PDF файла, если необходимо без проверки размера файла
    private void checkPdfContentInPageRangeAndSizeDoesNotMatter(String fileName, int startPage, int endPage, String expectedContent) {
        step(String.format("Проверить содержимое PDF файла '%s' с %d по %d страницу", fileName, startPage, endPage), () -> {
            Path filePath = Path.of(downloadPath, fileName);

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

                System.out.println("||||||||||||||||||||||");
                System.out.println(contentPdfFile);
                System.out.println("||||||||||||||||||||||");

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
    // Метод для проверки конкретной страницы без проверки на размер файла
    public void checkPdfFileContentOnPageAndSizeDoesNotMatter(String fileName, int startPageNumber, int endPageNumber, String expectedContent) {
        checkPdfContentInPageRangeAndSizeDoesNotMatter(fileName, startPageNumber, endPageNumber, expectedContent);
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

    public Response downloadFileById(String fileId) {
        return given()
                .when()
                .get(DOWNLOAD_FILE_ENDPOINT.getUrl() + fileId)
                .then()
                .statusCode(200)
                .extract()
                .response();
    }

    public void saveFileFromDictionaryToFolder(Response response, String fileName) {
        step("Сохранить файл: " + fileName, () -> {
            Path downloadDir = Paths.get(downloadPath);
            if (!Files.exists(downloadDir)) {
                Files.createDirectories(downloadDir);
            }
            File file = new File(downloadDir.toFile(), fileName);
            try (InputStream is = response.getBody().asInputStream()) {
                Files.copy(is, file.toPath(), REPLACE_EXISTING);
            } catch (IOException e) {
                throw new RuntimeException("Не удалось сохранить файл: " + fileName, e);
            }
            softAssertions()
                    .assertThat(file)
                    .as("Файл не был сохранен: " + file.getAbsolutePath())
                    .exists()
                    .isFile()
                    .canRead();
        });
    }
}