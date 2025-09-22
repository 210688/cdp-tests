package steps;

import io.qameta.allure.Step;
import models.dictionary.CellFileData;

import java.time.LocalDate;

import static io.qameta.allure.Allure.step;
import static java.time.format.DateTimeFormatter.ISO_DATE;
import static org.assertj.core.api.Assertions.assertThat;

public class DateValidator {

    @Step("Проверить, что файл загружен сегодня")
    public static void validateUploadDateIsTodayOrYesterday(CellFileData file) {
        String today = LocalDate.now().format(ISO_DATE);
        String yesterday = LocalDate.now().minusDays(1).format(ISO_DATE);

        assertThat(file.getUploadDate())
                .as("Файл должен быть загружен сегодня или вчера",
                        today, file.getUploadDate())
                .isIn(today, yesterday);
    }

    //@Step("Проверить, что файл загружен в правильном формате даты")
    public static void validateUploadDatePattern(CellFileData file) {
        step("Проверить, что файл загружен в правильном формате даты", () -> {
            assertThat(file.getUploadDate())
                    .as("Дата загрузки должна быть в формате YYYY-MM-DD")
                    .matches("\\d{4}-\\d{2}-\\d{2}");
        });
    }
}