package api.steps.cdp.fileStore;



import models.cdp.filestore.fileInfo.FilesInfoListResponse;
import models.cdp.filestore.fileInfo.FilesInfoWrapperResponse;

import java.util.List;
import java.util.regex.Pattern;

import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.SoftAssertUtils.assertAll;
import static utils.SoftAssertUtils.softAssertions;


public class CheckFilesAttributes {

    public static void checkAttributesFileInFolder(FilesInfoWrapperResponse fileAttributesInFolder,
                                                   String expectedId,
                                                   String expectedName,
                                                   int expectedSize) {


        checkFileAttributes(fileAttributesInFolder, expectedId, expectedName, expectedSize);
        assertAll();
    }

    private static void checkFileAttributes(FilesInfoWrapperResponse fileAttributesInFolder,
                                            String expectedId,
                                            String expectedName,
                                            int expectedSize) {
        List<FilesInfoListResponse> fileAttributes = fileAttributesInFolder.getFiles();

        step(format("Проверить наличие документа с id '%s', именем файла '%s', размером файла '%s': ", expectedId, expectedName, expectedSize), () -> {
            String idRegex = "^[\\da-f]{8}-[\\da-f]{4}-[\\da-f]{4}-[\\da-f]{4}-[\\da-f]{12};\\d+(\\.\\d+)?$";
            Pattern pattern = Pattern.compile(idRegex);

            var optionalFile = fileAttributes.stream()
                    .filter(file -> file.getId().equals(expectedId))
                    .findFirst();

            boolean idFound = optionalFile.isPresent();
            softAssertions()
                    .assertThat(idFound)
                    .as(format("Проверить, что id '%s' существует", expectedId))
                    .withFailMessage(format("Документ с id '%s' не найден в папке.", expectedId))
                    .isTrue();

            optionalFile.ifPresent(file -> {
                boolean matches = pattern.matcher(file.getId()).matches();
                softAssertions()
                        .assertThat(matches)
                        .as(format("Проверить, что id '%s' соответствует формату UUID;VERSION", file.getId()))
                        .withFailMessage(format("id '%s' не соответствует формату UUID;VERSION.", file.getId()))
                        .isTrue();

                softAssertions()
                        .assertThat(file.getName())
                        .as("Проверить имя документа")
                        .withFailMessage("Ожидаемое имя документа - %s, фактическое - %s", expectedName, file.getName())
                        .isEqualTo(expectedName);

                softAssertions()
                        .assertThat(file.getSize())
                        .as("Проверить размер документа")
                        .withFailMessage("Ожидаемый размер документа - %d, фактический - %d", expectedSize, file.getSize())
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
}