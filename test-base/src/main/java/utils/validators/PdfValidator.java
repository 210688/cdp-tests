package utils.validators;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import utils.SoftAssertUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static io.qameta.allure.Allure.step;
import static utils.SoftAssertUtils.softAssertions;

public class PdfValidator {

    public void checkPdfPageCount(Path filePath, int expectedPageCount) {
        step("Проверить количество страниц PDF", () -> {
            try (PDDocument document = Loader.loadPDF(filePath.toFile())) {

                softAssertions().assertThat(document.getNumberOfPages())
                        .as("Количество страниц PDF")
                        .isEqualTo(expectedPageCount);

                assertAll();

            } catch (IOException e) {
                throw new RuntimeException(
                        "Ошибка при проверке количества страниц PDF",
                        e
                );
            }
        });
    }

    public void checkPdfFileSize(Path filePath, long maxFileSizeInMB) {
        step("Проверить размер PDF файла", () -> {
            try {
                long fileSizeInBytes = Files.size(filePath);
                long maxFileSizeInBytes = maxFileSizeInMB * 1024 * 1024;

                softAssertions().assertThat(fileSizeInBytes)
                        .as("Размер PDF файла превышает допустимый")
                        .isLessThanOrEqualTo(maxFileSizeInBytes);

                assertAll();

            } catch (IOException e) {
                throw new RuntimeException(
                        "Ошибка при проверке размера PDF файла",
                        e
                );
            }
        });
    }

    public void assertAll() {
        SoftAssertUtils.assertAll();
    }
}