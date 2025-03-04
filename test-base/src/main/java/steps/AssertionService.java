package steps;

import io.qameta.allure.Param;
import models.User;
import models.cdp.UserModelItem;
import models.constructor_form.FolderDto;
import models.constructor_form.FormDto;
import models.constructor_form.UserInfo;
import models.dictionary.DictionaryModel;

import java.text.MessageFormat;
import java.util.List;

import static io.qameta.allure.Allure.step;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.SoftAssertUtils.assertAll;
import static utils.SoftAssertUtils.softAssertions;

public class AssertionService {
    public void checkCreateFolder(FolderDto actualFolderId) {
        step(MessageFormat.format("Проверить, что папка c ID {0} создана", actualFolderId.getId()), () -> {
            assertThat(actualFolderId.getId())
                    .overridingErrorMessage("Ошибка: Идентификатор папки отсутствует")
                    .isGreaterThan(0);
        });
    }

    public void checkCreateExternalDictionary(FormDto externalDictionary, int expectedFolderId) {
        step(format("Проверить, что форма внешнего справочника c идентификатором %d создана в папке с ID %d",
                externalDictionary.getId(), externalDictionary.getParentId()), () -> {
            checkIdForm(externalDictionary, expectedFolderId);
        });
    }

    public void checkCreateDictionary(FormDto actualDictionary, int expectedFolderId) {
        step(format("Проверить, что форма справочника c идентификатором %d создана в папке с ID %d",
                actualDictionary.getId(), actualDictionary.getParentId()), () -> {
            checkIdForm(actualDictionary, expectedFolderId);
        });
    }

    public void checkCreateCalendarDictionary(FormDto actualCalendarDictionary, int expectedFolderId) {
        step(format("Проверить, что календарный справочник c идентификатором %d создан в папке с ID %d",
                actualCalendarDictionary.getId(), actualCalendarDictionary.getParentId()), () -> {
            checkIdForm(actualCalendarDictionary, expectedFolderId);
        });
    }

    public void checkCreateForm(FormDto actualForm, int expectedFolderId) {
        step(format("Проверить, что форма c идентификатором %d создана в папке с ID %d",
                actualForm.getId(), actualForm.getParentId()), () -> {
            checkIdForm(actualForm, expectedFolderId);
        });
    }

    public void checkCreateReport(FormDto actualReport, int expectedFolderId) {
        step(format("Проверить, что отчет c идентификатором %d создан в папке с ID %d",
                actualReport.getId(), actualReport.getParentId()), () -> {
            checkIdForm(actualReport, expectedFolderId);
        });
    }

    public void checkCreateIndicatorForm(FormDto actualIndicator, int expectedFolderId) {
        step(format("Проверить, что форма показателя c идентификатором %d создана в папке с ID %d",
                actualIndicator.getId(), actualIndicator.getParentId()), () -> {
            checkIdForm(actualIndicator, expectedFolderId);
        });
    }

    public void checkCreateCalculationMethodForm(FormDto actualCalculationMethod, int expectedFolderId) {
        step(format("Проверить, что форма методики расчета c идентификатором %d создана в папке с ID %d",
                actualCalculationMethod.getId(), actualCalculationMethod.getParentId()), () -> {
            checkIdForm(actualCalculationMethod, expectedFolderId);
        });
    }

    public void checkCreateResourceForm(FormDto actualResource, int expectedFolderId) {
        step(format("Проверить, что форма ресурсов c идентификатором %d создана в папке с ID %d",
                actualResource.getId(), actualResource.getParentId()), () -> {
            checkIdForm(actualResource, expectedFolderId);
        });
    }

    public void checkCreateSourceConnectionForm(FormDto actualSourceConnection, int expectedFolderId) {
        step(format("Проверить, что новое соединение с источником c идентификатором %d создано в папке с ID %d",
                actualSourceConnection.getId(), actualSourceConnection.getParentId()), () -> {
            checkIdForm(actualSourceConnection, expectedFolderId);
        });
    }

    public void checkCreateEventflow(FormDto actualEventflow, int expectedFolderId) {
        step(format("Проверить, что новое уведомление c идентификатором %d создано в папке с ID %d",
                actualEventflow.getId(), actualEventflow.getParentId()), () -> {
            checkIdForm(actualEventflow, expectedFolderId);
        });
    }

    public void checkCreateGraph(FormDto actualGraph, int expectedFolderId) {
        step(format("Проверить, что граф c идентификатором %d создан в папке с ID %d",
                actualGraph.getId(), actualGraph.getParentId()), () -> {
            checkIdForm(actualGraph, expectedFolderId);
        });
    }

    private void checkIdForm(FormDto actualForm, int expectedFolderId) {
        assertThat(actualForm.getParentId())
                .overridingErrorMessage(format("Ошибка: ожидаемый ID папки %d, но найден %d", expectedFolderId, actualForm.getParentId()))
                .isEqualTo(expectedFolderId);
        assertThat(actualForm.getId())
                .overridingErrorMessage("Ошибка: ID формы  должен быть больше 0")
                .isGreaterThan(0);
    }

    public static void checkUserLogin(@Param(mode = HIDDEN) UserInfo actualUser) {
        User user = new User(12);
        step(format("Проверить, что тело ответа содержит логин %s", actualUser.getUserData().getLogin()), () -> {
            assertThat(actualUser.getUserData().getLogin())
                    .overridingErrorMessage("Логин в теле ответа не соответствует ожидаемому")
                    .isEqualTo(user.getLogin());
        });
    }

    public static void checkUserInfo(
            @Param(mode = HIDDEN) List<UserModelItem> actualUserInfo,
            @Param(mode = HIDDEN) String expectedUserInfo) {
        step(format("Проверить, что в ответе содержится информация о пользователе %s ", actualUserInfo.get(1).getUserName()));
        String actualUserInfoValue = actualUserInfo.get(1).getUserName();
        assertThat(actualUserInfoValue)
                .as("Ожидаемый логин - %s, фактический логин - %s", expectedUserInfo, actualUserInfoValue)
                .isEqualTo(expectedUserInfo);
    }

    public static void checkDictionarySizeAndElements(@Param(mode = HIDDEN) DictionaryModel actualElementDictionary, List<String> expectedNames,
                                                      int expectedCount) {
        step("Проверить, что в тестовый справочник добавлено две записи ", () -> {
            softAssertions()
                    .assertThat(actualElementDictionary.getElements())
                    .hasSize(expectedCount);
        });
        step("Проверить, что словарь содержит добавленные тестовые записи", () -> {
            softAssertions()
                    .assertThat(actualElementDictionary.getElements())
                    .extracting(element -> element.getValues().get(1))
                    .containsExactlyInAnyOrderElementsOf(expectedNames);

        });
        assertAll();
    }

}
