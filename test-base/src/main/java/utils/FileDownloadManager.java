package utils;

import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static data.endpoints.ConstructorFormEndpoint.DOWNLOAD_FILE_ENDPOINT;
import static io.restassured.RestAssured.given;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

public class FileDownloadManager {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "application/octet-stream",
            "image/jpeg",
            "image/png",
            "text/plain",
            "text/xml",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "text/csv",
            "application/json"
    );

    private final Path downloadDir;

    public FileDownloadManager(Path downloadDir) {
        this.downloadDir = downloadDir;
    }

    /** Скачивает по id и возвращает Response */
    public Response downloadById(String fileId) {
        return given()
                .when()
                .get(DOWNLOAD_FILE_ENDPOINT.getUrl() + fileId)
                .then()
                .extract()
                .response();
    }

    /**
     * Полный цикл: проверили хедеры →, сохранили файл →, проверили файл.
     * expectedSizeBytes можно передать null если не надо.
     */
    public Path downloadSaveAndValidate(Response response,
                                        String expectedExt,
                                        Long expectedSizeBytes) {

        SoftAssertions softly = new SoftAssertions();

        int status = response.statusCode();
        softly.assertThat(status)
                .as("HTTP status должен быть 200")
                .isEqualTo(200);

        String cd = response.header("Content-Disposition");
        softly.assertThat(cd)
                .as("Content-Disposition должен быть attachment")
                .isNotBlank()
                .contains("attachment");

        String contentType = response.header("Content-Type");
        softly.assertThat(contentType)
                .as("Content-Type не должен быть пустым")
                .isNotBlank();

        String normalizedType = normalizeContentType(contentType);
        softly.assertThat(ALLOWED_CONTENT_TYPES)
                .as("Неверный Content-Type: '%s'", normalizedType)
                .contains(normalizedType);

        String fileName = extractFilenameFromContentDisposition(cd);
        softly.assertThat(fileName)
                .as("Имя файла должно быть в Content-Disposition")
                .isNotBlank();

        if (expectedExt != null && !expectedExt.isBlank()) {
            String ext = expectedExt.startsWith(".") ? expectedExt : "." + expectedExt;
            softly.assertThat(fileName)
                    .as("Файл должен иметь расширение %s, получено %s", ext, fileName)
                    .endsWith(ext);
        }

        Path saved = saveToDir(response, fileName);

        try {
            long actualSize = Files.size(saved);
            softly.assertThat(actualSize)
                    .as("Скачанный файл не должен быть пустым")
                    .isGreaterThan(0);

            String cl = response.header("Content-Length");
            if (cl != null && cl.matches("\\d+")) {
                softly.assertThat(actualSize)
                        .as("Размер файла должен совпадать с Content-Length")
                        .isEqualTo(Long.parseLong(cl));
            }

            if (expectedSizeBytes != null) {
                softly.assertThat(actualSize)
                        .as("Размер файла должен быть %s байт", expectedSizeBytes)
                        .isEqualTo(expectedSizeBytes);
            }
        } catch (IOException e) {
            throw new RuntimeException("Не удалось проверить размер файла: " + saved, e);
        }

        softly.assertAll();
        return saved;
    }

    /** Только сохранить файл проверок нет */
    public Path saveToDir(Response response, String fileName) {
        try {
            Files.createDirectories(downloadDir);

            Path target = downloadDir.resolve(fileName);

            try (InputStream is = response.getBody().asInputStream()) {
                Files.copy(is, target, REPLACE_EXISTING);
            }
            return target;

        } catch (IOException e) {
            throw new RuntimeException("Не удалось сохранить файл: " + fileName + " в " + downloadDir, e);
        }
    }

    private static String normalizeContentType(String contentType) {
        int semicolon = contentType.indexOf(';');
        return (semicolon > 0 ? contentType.substring(0, semicolon) : contentType).trim();
    }

    private static String extractFilenameFromContentDisposition(String contentDisposition) {
        if (contentDisposition == null) return null;


        Pattern utf8 = Pattern.compile("filename\\*=[^']+''([^;\\s]+)");
        Matcher m1 = utf8.matcher(contentDisposition);
        if (m1.find()) return m1.group(1);


        Pattern plain = Pattern.compile("filename=\"?([^\";\\s]+)");
        Matcher m2 = plain.matcher(contentDisposition);
        if (m2.find()) return m2.group(1);

        return null;
    }

    public Path downloadSaveAndValidate(Response response, String expectedExt) {
        return downloadSaveAndValidate(response, expectedExt, null);
    }
}