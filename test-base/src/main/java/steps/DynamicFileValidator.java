/*
package steps;

import io.qameta.allure.Step;
import models.dictionary.FileStructura.PivotInstanceDataDto;
import models.dictionary.FileStructura.PivotInstanceDataDto.FileLinkDto;

import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

public class DynamicFileValidator {

    @Step("Проверить структуру ответа после загрузки файла")
    public static void validateFileUploadResponse(PivotInstanceDataDto response, String expectedFileNamePattern) {

        assertThat(response.getHasChanges())
                .as("Поле 'hasChanges' должно быть true после загрузки файла")
                .isTrue();

        assertThat(response.getPivotInstanceGuid())
                .as("pivotInstanceGuid должен быть валидным UUID")
                .isNotNull();

        FileLinkDto uploadedFile = response.getColumnsData().get(0).getData().get(0).getValues().get(0);

        assertThat(uploadedFile.getFileName())
                .as("Имя файла должно соответствовать шаблону")
                .matches(Pattern.compile(expectedFileNamePattern));

        assertThat(uploadedFile.getFileId())
                .as("fileId должен быть валидным UUID")
                .matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");

        assertThat(uploadedFile.getSize())
                .as("Размер файла должен быть положительным")
                .isGreaterThan(0);

        assertThat(uploadedFile.getDownloadLink())
                .as("downloadLink должен начинаться с /api/file/")
                .startsWith("/api/file/")
                .as("downloadLink должен содержать UUID")
                .contains(uploadedFile.getFileId());
    }
}*/
//TODO DELETE 20/05/26!!!