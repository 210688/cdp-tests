package helpers;

import io.restassured.response.Response;
import models.constructorForm.FolderDto;
import steps.AssertionService;
import steps.ConstructorFormSteps;

import static api.steps.constructor_form.ObjectSteps.checkAllStatusesAreSuccessAfterDeletingObjects;
import static api.steps.constructor_form.ObjectSteps.deleteObject;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Fail.fail;

public class FolderHelper {
    protected static final AssertionService lcs = new AssertionService();
    protected static final ConstructorFormSteps lcsSteps = new ConstructorFormSteps();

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

    public static void deleteFolderWithCreatedElements(int folderId) {
        if (folderId != -1) {
            Response response = deleteObject(folderId);
            checkAllStatusesAreSuccessAfterDeletingObjects(response);
        } else {
            fail("Нет действительного folderId. Убедитесь, что папка для создания элементов формы создана");
        }
    }
}

