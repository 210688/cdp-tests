package helpers.constructorForm;

import models.constructorForm.FormDto;
import steps.AssertionService;
import steps.ConstructorFormSteps;

import static io.qameta.allure.Allure.step;

public class FormHelpers {

    protected static final AssertionService lcs = new AssertionService();
    protected static final ConstructorFormSteps constructorFormSteps = new ConstructorFormSteps();
    private static final int DEFAULT_FOLDER_ID_FROM_AUTOTEST = 2729;

    /**
     * Создаём тестовый справочник и возвращаем полные данные о нём.
     */
    public static FormDto createTestDictionary() {
        return step("Создание тестового справочника и возврат его данных", () -> {
            FormDto dictionaryData = buildTestDictionaryData();
            return constructorFormSteps.createDictionary(dictionaryData);
        });
    }

    /**
     * Формирует DTO с тестовыми данными для создания справочника.
     */
    public static FormDto buildTestDictionaryData() {
        return step("Формирование данных для тестового справочника", () -> new FormDto()
                .setObjectType("Dictionary")
                .setCode("dictionary_autotest")
                .setName("Новый справочник")
                .setParentId(DEFAULT_FOLDER_ID_FROM_AUTOTEST));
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
