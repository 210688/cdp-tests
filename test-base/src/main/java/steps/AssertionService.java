package steps;

import io.qameta.allure.Param;
import models.cdp.roles.RoleModelItem;
import models.cdp.user.UserModelItem;
import models.constructorForm.BackendErrorResponse;
import models.constructorForm.FolderDto;
import models.constructorForm.FormDto;
import models.constructorForm.UserInfo;
import models.dictionary.DictionaryModel;
import models.user.LoadTestUser;

import java.text.MessageFormat;
import java.util.List;

import static io.qameta.allure.Allure.step;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.SoftAssertUtils.assertAll;
import static utils.SoftAssertUtils.softAssertions;

public class AssertionService {
    private static final LoadTestUser LCS_AUTOTESTS = new LoadTestUser(12);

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

    public static void checkUserIfo(@Param(mode = HIDDEN) UserInfo actualUser) {
        step(format("Проверить, что тело ответа содержит имя, логин, email пользователя %s", LCS_AUTOTESTS.getLogin()), () -> {
            assertThat(actualUser.getUserData().getLogin())
                    .overridingErrorMessage("Ожидался логин %s, но был %s", LCS_AUTOTESTS.getLogin(),
                            actualUser.getUserData().getLogin())
                    .isEqualTo(LCS_AUTOTESTS.getLogin());
        });
    }

    public static void checkErrorMessage(BackendErrorResponse errorResponse, String expectedMessage) {
        step(String.format("Проверить, что ошибка содержит сообщение '%s'", expectedMessage), () -> {
            //PostgresErrorDetails errorDetails = errorResponse.getInnerException().getData();
            //PostgresErrorDetails errorDetails = errorResponse.getMessage();
            assertThat(errorResponse.getInnerException().getData().getMessageText())
                    .overridingErrorMessage(
                            "Ожидалось сообщение об ошибке: [%s], но получено: [%s]",
                            expectedMessage,
                            errorResponse
                    )
                    .contains(expectedMessage);
        });
    }

    public static void checkDictionarySizeAndContents(@Param(mode = HIDDEN) DictionaryModel actualElementDictionary,
                                                      List<String> expectedNames, int expectedCount) {

        step(format("Проверить, что в тестовый справочник добавлено %d записи и он содержит: %s",
                expectedCount, expectedNames), () -> {

            softAssertions()
                    .assertThat(actualElementDictionary.getElements())
                    .hasSize(expectedCount);
            softAssertions()
                    .assertThat(actualElementDictionary.getElements())
                    .extracting(element -> element.getValues().get(1))
                    .containsExactlyInAnyOrderElementsOf(expectedNames);
            assertAll();
        });
    }

    public static void checkUserData(@Param(mode = HIDDEN) List<UserModelItem> actualUserInfo, String expectedUserName, String expectedEmail,
                                     String expectedDisplayName, String expectedFirstName, String expectedLastName) {

        step(format("Проверить данные пользователя %s и убедится, что пользователь есть в списке группы 'Эксплуатирующая организация'", expectedUserName), () -> {
            UserModelItem foundUSer = actualUserInfo.stream()
                    .filter(user -> user.getUserName().equals(expectedUserName))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError(format("Пользователь с userName '%s' не найден", expectedUserName)));

            softAssertions()
                    .assertThat(foundUSer.getEmail())
                    .as("Ожидаемая почта для пользователя %s - %s, фактическая почта - %s",
                            expectedUserName, expectedEmail, foundUSer.getEmail())
                    .isEqualTo(expectedEmail);

            softAssertions()
                    .assertThat(foundUSer.getDisplayName())
                    .as("Ожидаемое отображаемое имя - %s, фактическое отображаемое имя - %s",
                            expectedDisplayName, foundUSer.getDisplayName())
                    .isEqualTo(expectedDisplayName);

            softAssertions()
                    .assertThat(foundUSer.getFirstName())
                    .as("Ожидаемое имя пользователя - %s, фактическое имя пользователя - %s",
                            expectedFirstName, foundUSer.getFirstName())
                    .isEqualTo(expectedFirstName);

            softAssertions()
                    .assertThat(foundUSer.getLastName())
                    .as("Ожидаемая фамилия пользователя - %s, фактическая фамилия пользователя - %s",
                            expectedLastName, foundUSer.getLastName())
                    .isEqualTo(expectedLastName);

            softAssertions()
                    .assertThat(foundUSer.getIsEnabled())
                    .as("Пользователь %s должен быть активным, фактическое значение - %s",
                            expectedUserName, foundUSer.getIsEnabled())
                    .isTrue();
            assertAll();
        });
    }

    public static void checkUserInGroup(@Param(mode = HIDDEN) List<RoleModelItem> actualLisUserAndGroup, String expectedName,
                                        String expectedGroupName) {

        step(format("Проверить, что пользователь %s присутствует в группе %s", expectedName, expectedGroupName), () -> {
            RoleModelItem foundUSer = actualLisUserAndGroup.stream()
                    .filter(user -> user.getUsers() != null && user.getUsers().contains(expectedName))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError(format("Пользователь '%s' не найден", expectedName)));

            softAssertions()
                    .assertThat(foundUSer.getName())
                    .as("Ожидаемая группа для пользователя %s - %s, фактическая группа - %s",
                            expectedName, expectedGroupName, foundUSer.getName())
                    .isEqualTo(expectedGroupName);
            assertAll();
        });
    }
}
