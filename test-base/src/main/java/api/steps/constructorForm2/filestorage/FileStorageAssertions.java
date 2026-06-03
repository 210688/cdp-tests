package api.steps.constructorForm2.filestorage;

import data.enums.constructorForm2.StorageType;
import io.qameta.allure.Step;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

public class FileStorageAssertions {

    private FileStorageAssertions() {
    }

    @Step("Проверить содержимое txt файла")
    public static void assertTxtContent(Path actualFile, Path expectedFile)
            throws IOException {

        String actualContent = Files.readString(actualFile);
        String expectedContent = Files.readString(expectedFile);

        assertThat(actualContent)
                .isEqualTo(expectedContent);
    }

    @Step("Проверить содержимое base64 файла")
    public static void assertBase64Content(String actualBase64, Path expectedFile)
            throws IOException {

        byte[] decodedBytes = Base64.getDecoder().decode(actualBase64);

        String actualContent = new String(decodedBytes, StandardCharsets.UTF_8);
        String expectedContent = Files.readString(expectedFile);

        assertThat(actualContent)
                .isEqualTo(expectedContent);
    }

    @Step("Проверить, что base64 строка не пустая")
    public static void assertBase64NotBlank(String actualBase64) {

        assertThat(actualBase64)
                .isNotBlank();
    }

    @Step("Проверить storage type")
    public static void assertStorageType(String actualStorageType, StorageType expectedStorageType) {
        assertThat(actualStorageType)
                .as("Некорректный storage type")
                .isEqualTo(expectedStorageType.value());
    }
}
