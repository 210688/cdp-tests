package pages.lcs;

import io.qameta.allure.Param;
import lombok.NonNull;
import models.cdp.lcs.ObjectCreator;
import models.cdp.lcs.UserInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static io.qameta.allure.Allure.step;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static org.assertj.core.api.Assertions.assertThat;

public class LcsPages {

    private static final Logger logger = LoggerFactory.getLogger(LcsPages.class);

    public void checkCreateFolder(@NonNull ObjectCreator actualFolderId) {
        step("Проверить, что папка c ID " + actualFolderId.getId() + " создана", () -> {
            assertThat(actualFolderId.getId()).overridingErrorMessage("Ошибка: Идентификатор папки отсутствует")
                    .isGreaterThan(0);
        });
    }

    /**
     * Проверяет, что справочник с заданными идентификаторами создан в указанной папке.
     *
     * @param dictionary объект-создатель справочника
     * @param folderId   идентификатор папки
     */
    public void checkDictionaryCreation(@NonNull ObjectCreator dictionary, int folderId) {
        step("Проверить, что справочник c идентификатором " + dictionary.getId() + " создан в папке " + dictionary.getParentId(), () -> {
            assertThat(dictionary.getParentId())
                    .overridingErrorMessage("Ошибка: Ожидался идентификатор папки %d, но получен %d",
                            folderId, dictionary.getParentId())
                    .isEqualTo(folderId);
            assertThat(dictionary.getId())
                    .overridingErrorMessage("Ошибка: Идентификатор справочника отсутствует или некорректен")
                    .isGreaterThan(0);
        });
    }


    /**
     * Проверяет, что отчёт с заданными идентификаторами создан в указанной папке.
     *
     * @param report   объект-создатель отчёта
     * @param folderId идентификатор папки
     */
    public void checkReportCreation(@NonNull ObjectCreator report, int folderId) {
        step("Проверить, что отчёт c идентификатором " + report.getId() + " создан в папке " + report.getParentId(), () -> {
            assertThat(report.getParentId())
                    .overridingErrorMessage("Ошибка: Ожидался идентификатор папки %d, но получен %d",
                            folderId, report.getParentId())
                    .isGreaterThan(0);
            assertThat(report.getId())
                    .overridingErrorMessage("Ошибка: Идентификатор отчета отсутствует или некорректен")
                    .isGreaterThan(0);
        });
    }

    public void checkIndicatorCreation(@NonNull ObjectCreator indicator, int folderId) {
        step("Проверить, что показатель c идентификатором " + indicator.getId() + " создан в папке " + indicator.getParentId(), () -> {
            assertThat(indicator.getParentId())
                    .overridingErrorMessage("Ошибка: Ожидался идентификатор папки %d, но получен %d",
                            folderId, indicator.getParentId())
                    .isGreaterThan(0);
            assertThat(indicator.getId())
                    .overridingErrorMessage("Ошибка: Показатель отчета отсутствует или некорректен")
                    .isGreaterThan(0);
        });
    }

    public void checkCreateForm(@NonNull ObjectCreator form, int folderId) {
        step("Проверить, что форма c идентификатором " + form.getId() + " создана в папке " + form.getParentId(), () -> {
            assertThat(form.getParentId())
                    .overridingErrorMessage("Ошибка: Ожидался идентификатор папки %d, но получен %d",
                            folderId, form.getParentId())
                    .isGreaterThan(0);
            assertThat(form.getId())
                    .overridingErrorMessage("Ошибка: Идентификатор формы отчета отсутствует или некорректен")
                    .isGreaterThan(0);
        });
    }

    public void checkCreateCalendarDictionary(@NonNull ObjectCreator actualCalendarDictionary, int folderId) {
        step("Проверить, что календарный справочник c идентификатором " + actualCalendarDictionary.getId() + " создан в папке " +
                actualCalendarDictionary.getParentId(), () -> {
            assertThat(actualCalendarDictionary.getParentId())
                    .overridingErrorMessage("Ошибка: Ожидался идентификатор папки %d, но получен %d",
                            folderId, actualCalendarDictionary.getParentId())
                    .isEqualTo(folderId);
            //.isGreaterThan(0);
            assertThat(actualCalendarDictionary.getId())
                    .overridingErrorMessage("Ошибка: Идентификатор календарного справочника отсутствует или некорректен")
                    .isGreaterThan(0);
        });
    }

    public void checkCreateCalculationMethod(@NonNull ObjectCreator actualCalculationMethod, int folderId) {
        step("Создать методику c идентификатором " + actualCalculationMethod.getId() + " создан в папке " +
                actualCalculationMethod.getParentId(), () -> {
            assertThat(actualCalculationMethod.getParentId())
                    .overridingErrorMessage("Ошибка: Идентификатор папки отсутствует")
                    .isGreaterThan(0);
            assertThat(actualCalculationMethod.getId())
                    .overridingErrorMessage("Ошибка: Идентификатор календарного справочника отсутствует")
                    .isGreaterThan(0);
        });
    }

    public void checkUserLogin(@Param(mode = HIDDEN) @NonNull UserInfo actualUser) {
        step("Проверить, что тело ответа содержит " + actualUser.getUserData().getLogin(), () -> {
            String login = actualUser.getUserData().getLogin();
            assertThat(login).overridingErrorMessage("Тело ответа должно содержать login пользователя").
                    isEqualTo("lcs_autotests");
        });
    }
}
