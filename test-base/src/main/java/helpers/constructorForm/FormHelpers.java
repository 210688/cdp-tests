package helpers.constructorForm;

import models.constructorForm.FormDto;
import steps.AssertionService;
import steps.ConstructorFormSteps;

import static data.enums.CFGetFormIdFromEnv.getIdValueCf;
import static io.qameta.allure.Allure.step;

public class FormHelpers {
    protected static final AssertionService lcs = new AssertionService();
    protected static final ConstructorFormSteps constructorFormSteps = new ConstructorFormSteps();

    public static int createDictionaryAndGetId() {
        return step("Создать справочник и получить его идентификатор", () -> {
            FormDto dictionaryCreationData = new FormDto()
                    .setObjectType("Dictionary")
                    .setCode("Dictionary_From_Autotest")
                    .setName("Справочник для работы в рамках авто-тестов")
                    .setAuthor("lcs_autotest")
                    //.setPermissions("Edit")
                    .setParentId(Integer.valueOf(getIdValueCf("FOLDER_TO_AUTOTEST")));

            FormDto actualDictionaryData = constructorFormSteps.createDictionary(dictionaryCreationData);
            return actualDictionaryData.getId();
        });
    }
}



/*        public static void deleteFolderWithCreatedElements(int folderId) {
            if (folderId != -1) {
                Response response = lcsSteps.deleteFolder(folderId);
                assertEquals(response.getStatusCode(), 200, "Ошибка: Не удалось удалить папку.");
            } else {
                fail("Нет действительного folderId. Убедитесь, что папка для создания элементов формы создана");
            }
        }
    }*/
