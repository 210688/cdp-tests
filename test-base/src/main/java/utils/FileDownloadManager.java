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

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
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
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static utils.SoftAssertUtils.softAssertions;

/**
ЭТО В МЕРДЖ В МАСТЕР
 */
public class FileDownloadManager {

    private static final Logger logger = LoggerFactory.getLogger(FileDownloadManager.class);

    private static final long MAX_PDF_SIZE_BYTES = 5 * 1024 * 1024;
    private static final long MAX_DOCX_SIZE_BYTES = 5 * 1024 * 1024;
    private static final long MAX_XLSX_SIZE_BYTES = 10 * 1024 * 1024;
    private static final int MAX_DOCX_CHARS_TO_READ = 1_000_000;
    private static final long MIN_ZIP_SIZE_BYTES = 100;
    private static final long MIN_IMAGE_SIZE_BYTES = 100;

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "application/octet-stream",
            "image/jpeg",
            "image/png",
            "text/plain",
            "text/xml",
            "text/csv",
            "application/xml",
            "application/zip",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    );

    private static final Pattern UTF8_FILENAME_PATTERN =
            Pattern.compile("filename\\*=([^']*)''([^;]+)");
    private static final Pattern FILENAME_PATTERN =
            Pattern.compile("filename=\"?([^\";]+)\"?");

    private final Path downloadDir;
    private final String defaultFileName;

    public FileDownloadManager(Path downloadDir, String defaultFileName) {
        this.downloadDir = downloadDir;
        this.defaultFileName = isBlank(defaultFileName) ? null : defaultFileName;
    }

    public FileDownloadManager(Path downloadDir) {
        this(downloadDir, null);
    }

    public FileDownloadManager(String downloadPath, String defaultFileName) {
        this(Paths.get(downloadPath), defaultFileName);
    }

    public FileDownloadManager(String downloadPath) {
        this(Paths.get(downloadPath), null);
    }

    public FileDownloadManager() {
        this(Paths.get("downloads"), null);
    }

    public void downloadAndValidateFile(Response response) {
        String fileNameToSave = resolveFileName(response, null);
        downloadAndValidate(response, fileNameToSave, null, null);
    }

    public void downloadAndValidateFile(Response response, String fileName) {
        String fileNameToSave = resolveFileName(response, fileName);
        downloadAndValidate(response, fileNameToSave, null, null);
    }

    public void downloadAndValidateFile(Response response, String expectedFileName, String expectedExtension) {
        String fileNameToSave = resolveFileName(response, expectedFileName);
        downloadAndValidate(response, fileNameToSave, expectedFileName, expectedExtension);
    }

    public void downloadAndValidateFileWithExtension(Response response, String expectedExtension) {
        String fileNameToSave = resolveFileName(response, null);
        downloadAndValidate(response, fileNameToSave, null, expectedExtension);
    }

    private void downloadAndValidate(
            Response response,
            String fileNameToSave,
            String expectedFileName,
            String expectedExtension
    ) {
        step("Скачать и проверить файл: " + fileNameToSave, () -> {
            validateDownloadResponse(response, expectedFileName, expectedExtension);
            saveFileToFolder(response, fileNameToSave);
            checkFileAfterDownload(fileNameToSave);
            assertAll();
        });
    }

    public void validateDownloadResponse(Response response) {
        validateDownloadResponse(response, null, null);
    }

    public void validateDownloadResponse(Response response, String expectedFilename) {
        validateDownloadResponse(response, expectedFilename, null);
    }

    public void validateDownloadResponse(Response response, String expectedFilename, String expectedExtension) {
        step("Проверить ответ с файлом для скачивания", () -> {
            response.then()
                    .assertThat()
                    .statusCode(200)
                    .header("Content-Disposition", containsString("attachment"));

            String rawContentType = response.header("Content-Type");
            String normalizedContentType = normalizeContentType(rawContentType);

            softAssertions().assertThat(rawContentType)
                    .as("Content-Type не должен быть пустым")
                    .isNotBlank();

            softAssertions().assertThat(normalizedContentType)
                    .as("Неверный тип контента '%s'. Разрешенные типы: %s",
                            rawContentType, ALLOWED_CONTENT_TYPES)
                    .isIn(ALLOWED_CONTENT_TYPES);

            validateContentLength(response.header("Content-Length"));

            if (expectedFilename != null || expectedExtension != null) {
                String actualFilename = resolveFileName(response, null);

                softAssertions().assertThat(actualFilename)
                        .as("Имя файла не должно быть пустым")
                        .isNotBlank();

                if (expectedFilename != null) {
                    softAssertions().assertThat(actualFilename)
                            .as("Ожидалось имя файла: '%s', получено: '%s'",
                                    expectedFilename, actualFilename)
                            .isEqualTo(expectedFilename);
                }

                if (expectedExtension != null) {
                    softAssertions().assertThat(actualFilename)
                            .as("Файл должен иметь расширение: '%s', получено: '%s'",
                                    expectedExtension, actualFilename)
                            .endsWith(expectedExtension);
                }
            }
        });
    }

    private void validateContentLength(String contentLength) {
        if (contentLength == null) {
            return;
        }

        softAssertions().assertThat(contentLength)
                .as("Неверный Content-Length")
                .isNotBlank()
                .matches("\\d+");

        long size = Long.parseLong(contentLength);

        softAssertions().assertThat(size)
                .as("Размер файла должен быть больше 0")
                .isGreaterThan(0);
    }

    private void saveFileToFolder(Response response, String fileName) {
        step("Сохранить файл: " + fileName, () -> {
            createDirectoryIfMissing(downloadDir);

            Path filePath = downloadDir.resolve(fileName);
            String contentType = normalizeContentType(response.contentType());

            try {
                if (isTextContentType(contentType)) {
                    Files.writeString(
                            filePath,
                            response.getBody().asString(),
                            StandardCharsets.UTF_8
                    );
                } else {
                    try (InputStream inputStream = response.getBody().asInputStream()) {
                        Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException("Не удалось сохранить файл: " + fileName, e);
            }

            assertFileExistsAndReadable(filePath);
        });
    }

    public void saveFileFromDictionaryToFolder(Response response, String fileName) {
        step("Сохранить файл: " + fileName, () -> {
            createDirectoryIfMissing(downloadDir);

            Path filePath = downloadDir.resolve(fileName);
            try (InputStream is = response.getBody().asInputStream()) {
                Files.copy(is, filePath, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                throw new RuntimeException("Не удалось сохранить файл: " + fileName, e);
            }

            assertFileExistsAndReadable(filePath);
        });
    }

    public void checkFileAfterDownload(String fileName) {
        checkFileAfterDownload(downloadDir, fileName);
    }

    public void checkFileAfterDownload(Path folderPath, String fileName) {
        step("Проверить скачанный файл: " + fileName, () -> {
            Path filePath = folderPath.resolve(fileName);

            assertFileExistsAndReadable(filePath);

            softAssertions().assertThat(fileName)
                    .as("Имя файла должно содержать расширение")
                    .contains(".");

            try {
                softAssertions().assertThat(Files.size(filePath))
                        .as("Файл не должен быть пустым")
                        .isGreaterThan(0);
            } catch (IOException e) {
                throw new RuntimeException("Ошибка при получении размера файла: " + fileName, e);
            }

            checkFileByType(filePath);
        });
    }

    public void checkFileAfterDownload(String folderPath, String fileName) {
        checkFileAfterDownload(Paths.get(folderPath), fileName);
    }

    private void checkFileByType(Path filePath) {
        String lowerCaseName = filePath.getFileName().toString().toLowerCase();

        if (lowerCaseName.endsWith(".pdf")) {
            checkPdfFile(filePath);
        } else if (lowerCaseName.endsWith(".csv")) {
            checkCsvFile(filePath);
        } else if (lowerCaseName.endsWith(".zip")) {
            checkZipFile(filePath);
        } else if (lowerCaseName.endsWith(".jpg")
                || lowerCaseName.endsWith(".jpeg")
                || lowerCaseName.endsWith(".png")) {
            checkImageFile(filePath);
        } else if (lowerCaseName.endsWith(".txt")) {
            checkTextFile(filePath);
        }
    }

    private void checkPdfFile(Path filePath) {
        try (InputStream is = Files.newInputStream(filePath)) {
            byte[] header = is.readNBytes(4);

            softAssertions().assertThat(new String(header, StandardCharsets.US_ASCII))
                    .as("Файл не является валидным PDF")
                    .isEqualTo("%PDF");
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при проверке PDF файла: " + filePath.getFileName(), e);
        }
    }

    private void checkCsvFile(Path filePath) {
        try {
            List<String> lines = Files.readAllLines(filePath);

            softAssertions().assertThat(lines)
                    .as("CSV файл не должен быть пустым")
                    .isNotEmpty();

            softAssertions().assertThat(lines.get(0))
                    .as("CSV файл должен содержать данные")
                    .isNotBlank();
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при проверке CSV файла: " + filePath.getFileName(), e);
        }
    }

    private void checkZipFile(Path filePath) {
        assertMinSize(filePath, MIN_ZIP_SIZE_BYTES, "ZIP файл слишком мал, чтобы быть валидным");
    }

    private void checkImageFile(Path filePath) {
        assertMinSize(filePath, MIN_IMAGE_SIZE_BYTES, "Изображение слишком мало");
    }

    private void checkTextFile(Path filePath) {
        try {
            String content = Files.readString(filePath);

            softAssertions().assertThat(content)
                    .as("Текстовый файл не должен быть пустым")
                    .isNotBlank();
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при проверке текстового файла: " + filePath.getFileName(), e);
        }
    }

    private void assertMinSize(Path filePath, long minSize, String message) {
        try {
            softAssertions().assertThat(Files.size(filePath))
                    .as(message)
                    .isGreaterThan(minSize);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при получении размера файла: " + filePath.getFileName(), e);
        }
    }

    public void assertAll() {
        step("Выполнить все проверки", SoftAssertUtils::assertAll);
    }

    public SoftAssertions getSoftAssertions() {
        return softAssertions();
    }

    public String extractFilenameFromResponse(Response response) {
        return parseContentDisposition(response.header("Content-Disposition"));
    }

    private String parseContentDisposition(String contentDisposition) {
        if (isBlank(contentDisposition)) {
            throw new IllegalArgumentException("Content-Disposition header is missing");
        }

        Matcher utf8Matcher = UTF8_FILENAME_PATTERN.matcher(contentDisposition);
        if (utf8Matcher.find()) {
            String charset = utf8Matcher.group(1);
            String encodedFileName = utf8Matcher.group(2);

            try {
                return URLDecoder.decode(
                        encodedFileName,
                        isBlank(charset) ? StandardCharsets.UTF_8 : java.nio.charset.Charset.forName(charset)
                );
            } catch (Exception e) {
                logger.warn("Не удалось декодировать filename*: {}", encodedFileName, e);
                return encodedFileName;
            }
        }

        Matcher matcher = FILENAME_PATTERN.matcher(contentDisposition);
        if (matcher.find()) {
            return matcher.group(1);
        }

        throw new IllegalArgumentException(
                "Не удалось извлечь имя файла из Content-Disposition: " + contentDisposition
        );
    }

    private String resolveFileName(Response response, String overrideFileName) {
        if (!isBlank(overrideFileName)) {
            return overrideFileName;
        }
        if (!isBlank(defaultFileName)) {
            return defaultFileName;
        }
        return extractFilenameFromResponse(response);
    }

    private void checkPdfContentInPageRange(String fileName, int startPage, int endPage, String expectedContent) {
        step(String.format(
                "Проверить содержимое PDF файла '%s' с %d по %d страницу",
                fileName, startPage, endPage
        ), () -> {
            Path filePath = downloadDir.resolve(fileName);
            assertFileSizeNotExceeded(filePath, MAX_PDF_SIZE_BYTES, "PDF");

            try (PDDocument document = PDDocument.load(filePath.toFile())) {
                int totalPages = document.getNumberOfPages();

                if (startPage < 1 || endPage > totalPages || startPage > endPage) {
                    throw new IllegalArgumentException("Неверный диапазон страниц: " + startPage + "-" + endPage);
                }

                PDFTextStripper stripper = new PDFTextStripper();
                stripper.setStartPage(startPage);
                stripper.setEndPage(endPage);

                String actualContentResult = normalizeWhitespace(stripper.getText(document));
                String expectedContentResult = normalizeWhitespace(expectedContent);

                logMismatchIfNeeded(actualContentResult, expectedContentResult, 1000, "PDF");

                assertThat(actualContentResult)
                        .as("Содержимое файла не соответствует ожиданиям в диапазоне страниц " + startPage + "-" + endPage)
                        .contains(expectedContentResult);

            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении PDF файла: " + fileName, e);
            }
        });
    }


    // Проверить что размер PDF файла не превышает 30 МВ
    private void checkPdfFileSizeCompliance(String fileName, long maxFileSizeInMB) {
        step(String.format("Проверить что размер PDF файла '%s' не превышает %d МВ", fileName, maxFileSizeInMB), () -> {
            Path filePath = downloadDir.resolve(fileName);
            try {
                long maxFileSizeInBytes = maxFileSizeInMB * 1024 * 1024;
                long actualSize = Files.size(filePath);
                if (actualSize > maxFileSizeInBytes) {
                    throw new IllegalStateException("PDF-файл слишком большой: " + actualSize + " байт (> "+ maxFileSizeInMB +"MB)");
                }
            } catch (IOException e) {
                throw new RuntimeException("Ошибка при получении размера файла: " + fileName, e);
            }
        });
    }

    // Метод для проверки всей книги (всех страниц)
    public void checkPdfFileContent(String fileName, String expectedContent) {
        Path filePath = downloadDir.resolve(fileName);

        try (PDDocument document = PDDocument.load(filePath.toFile())) {
            int totalPages = document.getNumberOfPages();
            checkPdfContentInPageRange(fileName, 1, totalPages, expectedContent);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при чтении PDF файла: " + fileName, e);
        }
    }

    public void checkPdfFileContentOnPage(String fileName, int pageNumber, String expectedContent) {
        checkPdfContentInPageRange(fileName, pageNumber, pageNumber, expectedContent);
    }
    // Метод для проверки конкретной страницы без проверки на размер файла
    public void checkPdfFileSize(String fileName, long maxFileSizeInMB) {
        checkPdfFileSizeCompliance(fileName, maxFileSizeInMB);
    }

    public void checkPdfPageCount(String fileName, int expectedPageCount) {
        step("Проверить количество страниц в PDF файле " + fileName, () -> {
            Path filePath = downloadDir.resolve(fileName);

            try (PDDocument document = PDDocument.load(filePath.toFile())) {
                int actualPageCount = document.getNumberOfPages();

                assertThat(actualPageCount)
                        .as("Количество страниц в PDF файле")
                        .isEqualTo(expectedPageCount);
            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении PDF файла: " + fileName, e);
            }
        });
    }

    public void checkDocxFileContent(String fileName, String expectedContent) {
        step("Проверить содержимое DOCX файла", () -> {
            Path filePath = downloadDir.resolve(fileName);
            assertFileSizeNotExceeded(filePath, MAX_DOCX_SIZE_BYTES, "DOCX");

            try (InputStream inputStream = Files.newInputStream(filePath);
                 XWPFDocument document = new XWPFDocument(inputStream)) {

                StringBuilder contentDocxFile = new StringBuilder();

                for (XWPFParagraph paragraph : document.getParagraphs()) {
                    String text = paragraph.getText();

                    if (isBlank(text)) {
                        continue;
                    }

                    if (contentDocxFile.length() + text.length() > MAX_DOCX_CHARS_TO_READ) {
                        logger.warn("Ограничено чтение файла — достигнут лимит текста ({} символов)", MAX_DOCX_CHARS_TO_READ);
                        break;
                    }

                    contentDocxFile.append(text).append(' ');
                }

                String actualContentResult = normalizeWhitespace(contentDocxFile.toString());
                String expectedContentResult = normalizeWhitespace(expectedContent);

                logMismatchIfNeeded(actualContentResult, expectedContentResult, 300, "DOCX");

                assertThat(actualContentResult)
                        .as("Содержимое DOCX файла не соответствует ожиданиям")
                        .contains(expectedContentResult);

            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении DOCX файла: " + fileName, e);
            }
        });
    }

    public void checkXlsxFileContent(String fileName, String expectedContent) {
        step("Проверить содержимое XLSX файла '" + fileName + "'", () -> {
            Path filePath = downloadDir.resolve(fileName);

            assertFileExists(filePath);
            assertFileSizeNotExceeded(filePath, MAX_XLSX_SIZE_BYTES, "XLSX");

            try (InputStream is = Files.newInputStream(filePath);
                 Workbook workbook = WorkbookFactory.create(is)) {

                String actualContent = normalizeWhitespace(readStringCells(workbook));
                String expectedContentNormalized = normalizeWhitespace(expectedContent);

                assertThat(actualContent)
                        .as("Проверка содержимого XLSX\nОжидалось: '%s'\nПолучено: '%s'",
                                expectedContentNormalized, actualContent)
                        .contains(expectedContentNormalized);

            } catch (IOException e) {
                throw new UncheckedIOException("Ошибка чтения файла: " + fileName, e);
            } catch (Exception e) {
                throw new RuntimeException("Ошибка при обработке XLSX файла: " + fileName, e);
            }
        });
    }

    private String readStringCells(Workbook workbook) {
        StringBuilder content = new StringBuilder();

        for (Sheet sheet : workbook) {
            for (Row row : sheet) {
                for (Cell cell : row) {
                    if (cell.getCellType() == CellType.STRING) {
                        content.append(cell.getStringCellValue()).append(' ');
                    }
                }
            }
        }

        return content.toString();
    }

    private void createDirectoryIfMissing(Path directoryPath) {
        try {
            Files.createDirectories(directoryPath);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать директорию: " + directoryPath, e);
        }
    }

    private void assertFileExistsAndReadable(Path filePath) {
        softAssertions().assertThat(Files.exists(filePath))
                .as("Файл не найден: " + filePath.toAbsolutePath())
                .isTrue();

        softAssertions().assertThat(Files.isRegularFile(filePath))
                .as("Путь не является файлом: " + filePath.toAbsolutePath())
                .isTrue();

        softAssertions().assertThat(Files.isReadable(filePath))
                .as("Файл недоступен для чтения: " + filePath.toAbsolutePath())
                .isTrue();
    }

    private void assertFileExists(Path filePath) {
        if (!Files.exists(filePath)) {
            throw new RuntimeException("Файл не найден: " + filePath);
        }
    }

    private void assertFileSizeNotExceeded(Path filePath, long maxSizeBytes, String fileType) {
        try {
            long actualSize = Files.size(filePath);
            if (actualSize > maxSizeBytes) {
                throw new IllegalStateException(
                        fileType + "-файл слишком большой для анализа: " + actualSize + " байт (>" + maxSizeBytes + ")"
                );
            }
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при получении размера файла: " + filePath.getFileName(), e);
        }
    }

    private void logMismatchIfNeeded(String actual, String expected, int maxLogLength, String fileType) {
        if (actual.contains(expected)) {
            return;
        }

        String shortContent = actual.length() > maxLogLength
                ? actual.substring(0, maxLogLength) + "..."
                : actual;

        logger.error("Содержимое {}-файла (обрезано до {} символов):\n{}", fileType, shortContent.length(), shortContent);
        logger.error("Ожидаемое содержимое:\n{}", expected);
    }

    private String normalizeWhitespace(String text) {
        return text == null ? "" : text.trim().replaceAll("\\s+", " ");
    }

    private String normalizeContentType(String contentType) {
        if (contentType == null) {
            return null;
        }

        int semicolonIndex = contentType.indexOf(';');
        return semicolonIndex >= 0
                ? contentType.substring(0, semicolonIndex).trim()
                : contentType.trim();
    }

    private boolean isTextContentType(String contentType) {
        if (contentType == null) {
            return false;
        }

        return contentType.startsWith("text/")
                || contentType.contains("xml")
                || contentType.contains("json")
                || contentType.contains("csv");
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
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
}