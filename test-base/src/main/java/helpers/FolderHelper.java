package helpers;

import io.restassured.response.Response;
import models.constructor_form.FolderDto;
import steps.AssertionService;
import steps.ConstructorFormSteps;

import static utils.testBase.ConstructorFormTestBase.folderId;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Fail.fail;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class FolderHelper {
    protected static final AssertionService lcs = new AssertionService();
    protected static final ConstructorFormSteps LCS_STEPS = new ConstructorFormSteps();

    public static int createFolderAndGetId() {
        return step("Создать папку и получить ее идентификатор", () -> {
            FolderDto expectedData = new FolderDto()
                    .setObjectType("Folder")
                    .setCode("autoFolder")
                    .setName("Папка для работы с авто-тестами")
                    .setAuthor("autotest");

            FolderDto actualFolderIdDto = new ConstructorFormSteps().createFolder(expectedData);
            lcs.checkCreateFolder(actualFolderIdDto);
            return actualFolderIdDto.getId();
        });
    }

    public static void deleteFolderWithCreatedElements() {
        if (folderId != -1) {
            Response response = LCS_STEPS.deleteFolder(folderId);
            assertEquals(response.getStatusCode(), 200, "Ошибка: Не удалось удалить папку.");
        } else {
            fail("Нет действительного folderId. Убедитесь, что папка для создания элементов формы создана");
        }
    }
}

