package utils.download;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.assertj.core.api.SoftAssertions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Актуальная версия
 */
public class FileDownloadManager {

    private static final Logger logger = LoggerFactory.getLogger(FileDownloadManager.class);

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
            "application/json",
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

    public FileDownloadManager(Path downloadDir) {
        this(downloadDir, null);
    }

    public FileDownloadManager(Path downloadDir, String defaultFileName) {
        this.downloadDir = downloadDir;
        this.defaultFileName = isBlank(defaultFileName) ? null : defaultFileName;
    }

    public FileDownloadManager(String downloadPath) {
        this(Paths.get(downloadPath), null);
    }

    public FileDownloadManager() {
        this(Paths.get("downloads"), null);
    }

    @Step("Скачать и проверить файл")
    public Path downloadAndValidate(Response response, String expectedExtension) {
        SoftAssertions softly = new SoftAssertions();

        validateDownloadResponse(response, expectedExtension, softly);

        String fileName = resolveFileName(response);
        Path downloadedFile = saveFile(response, fileName);

        validateDownloadedFile(downloadedFile, expectedExtension, softly);

        softly.assertAll();

        return downloadedFile;
    }

    @Step("Скачать и проверить файл")
    public Path downloadAndValidate(Response response) {
        return downloadAndValidate(response, null);
    }

    @Step("Проверить HTTP-ответ скачивания файла")
    private void validateDownloadResponse(
            Response response,
            String expectedExtension,
            SoftAssertions softly
    ) {
        response.then()
                .statusCode(200)
                .header("Content-Disposition", containsString("attachment"));

        String rawContentType = response.header("Content-Type");
        String normalizedContentType = normalizeContentType(rawContentType);

        softly.assertThat(rawContentType)
                .as("Content-Type не должен быть пустым")
                .isNotBlank();

        softly.assertThat(normalizedContentType)
                .as("Неверный Content-Type '%s'. Разрешенные типы: %s",
                        rawContentType, ALLOWED_CONTENT_TYPES)
                .isIn(ALLOWED_CONTENT_TYPES);

        validateContentLength(response.header("Content-Length"), softly);

        String fileName = resolveFileName(response);

        softly.assertThat(fileName)
                .as("Имя файла должно быть получено из Content-Disposition или defaultFileName")
                .isNotBlank();

        if (!isBlank(expectedExtension)) {
            softly.assertThat(fileName)
                    .as("Файл должен иметь расширение '%s', получено имя файла '%s'",
                            expectedExtension, fileName)
                    .endsWith(expectedExtension);
        }
    }

    private void validateContentLength(String contentLength, SoftAssertions softly) {
        if (isBlank(contentLength)) {
            return;
        }

        softly.assertThat(contentLength)
                .as("Content-Length должен быть числом")
                .matches("\\d+");

        long size = Long.parseLong(contentLength);

        softly.assertThat(size)
                .as("Content-Length должен быть больше 0")
                .isGreaterThan(0);
    }

    @Step("Сохранить файл")
    private Path saveFile(Response response, String fileName) {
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

        return filePath;
    }

    @Step("Проверить сохранённый файл")
    private void validateDownloadedFile(
            Path filePath,
            String expectedExtension,
            SoftAssertions softly
    ) {
        assertFileExistsAndReadable(filePath, softly);

        if (!isBlank(expectedExtension)) {
            softly.assertThat(filePath.getFileName().toString())
                    .as("Файл должен иметь расширение '%s'", expectedExtension)
                    .endsWith(expectedExtension);
        }

        softly.assertThat(getFileSize(filePath))
                .as("Файл не должен быть пустым")
                .isGreaterThan(0);

        checkFileByType(filePath, softly);
    }

    private void checkFileByType(Path filePath, SoftAssertions softly) {
        String fileName = filePath.getFileName().toString().toLowerCase();

        if (fileName.endsWith(".pdf")) {
            checkPdfFile(filePath, softly);
        } else if (fileName.endsWith(".csv")) {
            checkCsvFile(filePath, softly);
        } else if (fileName.endsWith(".zip")) {
            checkZipFile(filePath, softly);
        } else if (fileName.endsWith(".jpg")
                || fileName.endsWith(".jpeg")
                || fileName.endsWith(".png")) {
            checkImageFile(filePath, softly);
        } else if (fileName.endsWith(".txt")) {
            checkTextFile(filePath, softly);
        }
    }

    @Step("Проверить количество страниц PDF")
    public void checkPdfPageCount(String fileName, int expectedPageCount) {
        Path filePath = downloadDir.resolve(fileName);

        try (PDDocument document = Loader.loadPDF(filePath.toFile())) {

            assertThat(document.getNumberOfPages())
                    .as("Количество страниц PDF '%s'", fileName)
                    .isEqualTo(expectedPageCount);

        } catch (IOException e) {
            throw new RuntimeException(
                    "Ошибка при чтении PDF: " + fileName,
                    e
            );
        }
    }

    @Step("Проверить содержимое PDF")
    public void checkPdfFileContent(String fileName, String expectedText) {
        Path filePath = downloadDir.resolve(fileName);

        try (PDDocument document = Loader.loadPDF(filePath.toFile())) {

            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);

            assertThat(text)
                    .as("PDF '%s' не содержит ожидаемый текст", fileName)
                    .contains(expectedText);

        } catch (IOException e) {
            throw new RuntimeException(
                    "Ошибка при чтении PDF: " + fileName,
                    e
            );
        }
    }

    @Step("Проверить содержимое XLSX файла")
    public void checkXlsxFileContent(String fileName, String expectedText) {
        Path filePath = downloadDir.resolve(fileName);

        try (InputStream inputStream = Files.newInputStream(filePath);
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            DataFormatter formatter = new DataFormatter();
            StringBuilder content = new StringBuilder();

            for (Sheet sheet : workbook) {
                for (Row row : sheet) {
                    for (Cell cell : row) {
                        content.append(formatter.formatCellValue(cell))
                                .append(' ');
                    }
                    content.append(System.lineSeparator());
                }
            }

            assertThat(content.toString())
                    .as("XLSX файл '%s' не содержит ожидаемый текст", fileName)
                    .contains(expectedText);

        } catch (IOException e) {
            throw new RuntimeException(
                    "Ошибка при чтении XLSX файла: " + fileName,
                    e
            );
        }
    }

    @Step("Проверить содержимое страницы PDF")
    public void checkPdfFileContentOnPage(String fileName, int pageNumber, String expectedText) {
        Path filePath = downloadDir.resolve(fileName);

        try (PDDocument document = Loader.loadPDF(filePath.toFile())) {

            assertThat(pageNumber)
                    .as("Номер страницы")
                    .isBetween(1, document.getNumberOfPages());

            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setStartPage(pageNumber);
            stripper.setEndPage(pageNumber);

            String pageText = stripper.getText(document);

            assertThat(pageText)
                    .as("Страница %d PDF-файла '%s' не содержит ожидаемый текст",
                            pageNumber, fileName)
                    .contains(expectedText);

        } catch (IOException e) {
            throw new RuntimeException(
                    "Ошибка при чтении страницы " + pageNumber +
                            " PDF-файла: " + fileName,
                    e
            );
        }
    }

    @Step("Проверить содержимое DOCX файла")
    public void checkDocxFileContent(String fileName, String expectedText) {
        Path filePath = downloadDir.resolve(fileName);

        assertThat(filePath)
                .as("DOCX файл должен существовать: %s", filePath.toAbsolutePath())
                .exists()
                .isRegularFile()
                .isReadable();

        validateDocxZipStructure(filePath);

        try (InputStream inputStream = Files.newInputStream(filePath);
             XWPFDocument document = new XWPFDocument(inputStream)) {

            StringBuilder content = new StringBuilder();

            document.getParagraphs().forEach(paragraph ->
                    content.append(paragraph.getText())
                            .append(System.lineSeparator())
            );

            document.getTables().forEach(table ->
                    table.getRows().forEach(row ->
                            row.getTableCells().forEach(cell ->
                                    content.append(cell.getText()).append(' ')
                            )
                    )
            );

            assertThat(content.toString())
                    .as("DOCX файл '%s' не содержит ожидаемый текст", fileName)
                    .contains(expectedText);

        } catch (IOException | RuntimeException e) {
            throw new RuntimeException(
                    String.format(
                            "Ошибка при чтении DOCX файла '%s'. Путь: %s, размер: %d байт. Причина: %s",
                            fileName,
                            filePath.toAbsolutePath(),
                            getFileSize(filePath),
                            e.getMessage()
                    ),
                    e
            );
        }
    }

    private void validateDocxZipStructure(Path filePath) {
        try (InputStream inputStream = Files.newInputStream(filePath);
             ZipInputStream zipInputStream = new ZipInputStream(inputStream)) {

            boolean hasContentTypes = false;
            ZipEntry entry;

            while ((entry = zipInputStream.getNextEntry()) != null) {
                String entryName = entry.getName();

                assertThat(entryName)
                        .as("DOCX содержит ZIP-запись с пустым именем: %s", filePath.getFileName())
                        .isNotBlank();

                if ("[Content_Types].xml".equals(entryName)) {
                    hasContentTypes = true;
                }
            }

            assertThat(hasContentTypes)
                    .as("Файл '%s' не является корректным DOCX: отсутствует [Content_Types].xml",
                            filePath.getFileName())
                    .isTrue();

        } catch (IOException e) {
            throw new RuntimeException(
                    "Ошибка проверки структуры DOCX: " + filePath.getFileName(),
                    e
            );
        }
    }

    private void checkPdfFile(Path filePath, SoftAssertions softly) {
        try (InputStream inputStream = Files.newInputStream(filePath)) {
            byte[] header = inputStream.readNBytes(4);

            softly.assertThat(new String(header, StandardCharsets.US_ASCII))
                    .as("Файл не является валидным PDF")
                    .isEqualTo("%PDF");
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при проверке PDF файла: " + filePath.getFileName(), e);
        }
    }

    private void checkCsvFile(Path filePath, SoftAssertions softly) {
        try {
            List<String> lines = Files.readAllLines(filePath);

            softly.assertThat(lines)
                    .as("CSV файл не должен быть пустым")
                    .isNotEmpty();

            softly.assertThat(lines.get(0))
                    .as("CSV файл должен содержать данные")
                    .isNotBlank();
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при проверке CSV файла: " + filePath.getFileName(), e);
        }
    }

    private void checkZipFile(Path filePath, SoftAssertions softly) {
        assertMinSize(filePath, MIN_ZIP_SIZE_BYTES, "ZIP файл слишком мал, чтобы быть валидным", softly);
    }

    private void checkImageFile(Path filePath, SoftAssertions softly) {
        assertMinSize(filePath, MIN_IMAGE_SIZE_BYTES, "Изображение слишком маленькое", softly);
    }

    private void checkTextFile(Path filePath, SoftAssertions softly) {
        try {
            String content = Files.readString(filePath);

            softly.assertThat(content)
                    .as("Текстовый файл не должен быть пустым")
                    .isNotBlank();
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при проверке текстового файла: " + filePath.getFileName(), e);
        }
    }

    private void assertMinSize(
            Path filePath,
            long minSize,
            String message,
            SoftAssertions softly
    ) {
        softly.assertThat(getFileSize(filePath))
                .as(message)
                .isGreaterThan(minSize);
    }

    private String resolveFileName(Response response) {
        if (!isBlank(defaultFileName)) {
            return defaultFileName;
        }

        return extractFilenameFromResponse(response);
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
                        isBlank(charset)
                                ? StandardCharsets.UTF_8
                                : Charset.forName(charset)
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

    private void createDirectoryIfMissing(Path directoryPath) {
        try {
            Files.createDirectories(directoryPath);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать директорию: " + directoryPath, e);
        }
    }

    private void assertFileExistsAndReadable(Path filePath, SoftAssertions softly) {
        softly.assertThat(Files.exists(filePath))
                .as("Файл не найден: " + filePath.toAbsolutePath())
                .isTrue();

        softly.assertThat(Files.isRegularFile(filePath))
                .as("Путь не является файлом: " + filePath.toAbsolutePath())
                .isTrue();

        softly.assertThat(Files.isReadable(filePath))
                .as("Файл недоступен для чтения: " + filePath.toAbsolutePath())
                .isTrue();
    }

    private long getFileSize(Path filePath) {
        try {
            return Files.size(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при получении размера файла: " + filePath.getFileName(), e);
        }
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

    private static final Set<String> TEXT_CONTENT_TYPES = Set.of(
            "text/plain",
            "text/xml",
            "text/csv",
            "application/xml",
            "application/json"
    );

    private boolean isTextContentType(String contentType) {
        if (contentType == null) {
            return false;
        }

        return TEXT_CONTENT_TYPES.contains(
                normalizeContentType(contentType)
        );
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}