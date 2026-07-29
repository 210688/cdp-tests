package api.steps.cdp.fileStore;


import models.cdp.filestore.VersionModel;
import models.cdp.filestore.fileInfo.FilesInfoListResponse;
import models.cdp.filestore.fileInfo.FilesInfoWrapperResponse;
import org.assertj.core.api.SoftAssertions;

import java.util.List;
import java.util.Optional;

import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.SoftAssertUtils.softAssertions;


public class CheckFilesAttributes {

    public static void checkAttributesFileInFolder(FilesInfoWrapperResponse response,
                                                   String expectedName,
                                                   int expectedSize) {
        List<FilesInfoListResponse> files = response.getFiles();

        step(format("Проверить документ '%s' в папке", expectedName), () -> {
            Optional<FilesInfoListResponse> optionalFile = files.stream()
                    .filter(file -> expectedName.equals(file.getName()))
                    .findFirst();

            softAssertions()
                    .assertThat(optionalFile)
                    .as("Проверить, что документ существует")
                    .isPresent();

            if (optionalFile.isEmpty()) {
                return;
            }

            FilesInfoListResponse file = optionalFile.get();

            softAssertions()
                    .assertThat(file.getId())
                    .as("Проверить, что id соответствует формату UUID;VERSION")
                    .matches("^[\\da-f]{8}-[\\da-f]{4}-[\\da-f]{4}-[\\da-f]{4}-[\\da-f]{12};\\d+(\\.\\d+)?$");

            softAssertions()
                    .assertThat(file.getName())
                    .as("Проверить имя документа")
                    .isEqualTo(expectedName);

            softAssertions()
                    .assertThat(file.getSize())
                    .as("Проверить размер документа")
                    .isEqualTo(expectedSize);
        });
    }

    public static void checkCreatedFileInFolder(FilesInfoWrapperResponse response,
                                                String expectedId,
                                                String expectedName,
                                                int expectedSize) {
        step(format("Проверить созданный документ '%s'", expectedName), () -> {
            Optional<FilesInfoListResponse> file = response.getFiles().stream()
                    .filter(item -> expectedId.equals(item.getId()))
                    .findFirst();

            softAssertions()
                    .assertThat(file)
                    .as("Проверить, что созданный документ найден по id")
                    .isPresent();

            file.ifPresent(item -> {
                softAssertions()
                        .assertThat(item.getName())
                        .as("Проверить имя документа")
                        .isEqualTo(expectedName);

                softAssertions()
                        .assertThat(item.getSize())
                        .as("Проверить размер документа")
                        .isEqualTo(expectedSize);
            });
        });
    }

    public static void checkFileNames(FilesInfoWrapperResponse fileAttributesInFolder, List<String> expectedNames) {
        List<FilesInfoListResponse> fileAttributes = fileAttributesInFolder.getFiles();
        step(format("Проверить наличие имен файла '%s' ", expectedNames), () -> {

            expectedNames.forEach(expectedName -> {
                assertThat(fileAttributes.stream()
                        .filter(file -> file.getName().equals(expectedName))
                        .findFirst())
                        .as("Файл с именем '%s' должен быть найден", expectedName)
                        .isPresent()
                        .hasValueSatisfying(file -> {
                            assertThat(file.getName())
                                    .as("Проверка имени файла '%s'", expectedName)
                                    .isEqualTo(expectedName);
                        });
            });
        });
    }

    public static void checkFileIdChanged(String sourceFileId,
                                          String copiedFileId) {

        step("Проверить, что при копировании создаётся файл с новым id", () ->
                softAssertions()
                        .assertThat(copiedFileId)
                        .as("ID скопированного файла")
                        .withFailMessage(
                                "Ожидалось, что id скопированного файла будет отличаться от исходного. Исходный id: %s, id копии: %s",
                                sourceFileId,
                                copiedFileId
                        )
                        .isNotEqualTo(sourceFileId)
        );
    }

    public static void assertVersionHistory(
            VersionModel actual,
            String expectedVersion,
            String expectedModifiedByUser) {

        step("Проверить историю изменений файла", () -> {
            SoftAssertions.assertSoftly(softly -> {

                softly.assertThat(actual).isNotNull();

                softly.assertThat(actual.versionSeriesId)
                        .as("versionSeriesId")
                        .isNotBlank();

                softly.assertThat(actual.allVersionHistory)
                        .as("История версий")
                        .isNotNull()
                        .hasSize(1);

                VersionModel.VersionHistory history = actual.allVersionHistory.get(0);

                softly.assertThat(history.version)
                        .as("Версия")
                        .isEqualTo(expectedVersion);

                softly.assertThat(history.modifiedByUser)
                        .as("Пользователь")
                        .isEqualTo(expectedModifiedByUser);

                softly.assertThat(history.modifiedAt)
                        .as("Дата изменения")
                        .isNotBlank();
            });
        });
    }
}