package helpers.constructorForm;

import io.restassured.response.Response;
import models.constructorForm.FormDto;

import static authorization.spec.AuthSpec.givenServiceUserCdpV2;
import static data.endpoints.ConstructorFormEndpoint.CDP_V2_ENDPOINT;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;

public class FormFactory {

    public enum FormType {
        DICTIONARY("Dictionary", "dictionary_autotest", "Новый справочник"),
        FORM("ClientCard", "form_autotest", "Новая форма");

        final String objectType;
        final String code;
        final String name;

        FormType(String objectType, String code, String name) {
            this.objectType = objectType;
            this.code = code;
            this.name = name;
        }
    }

    private static final int DEFAULT_FOLDER_ID_FROM_AUTOTEST = 2729;

    /**
     * Используем класс для создания формы.
     */
    public static FormDto createForm(FormType type) {
        return step("Создание " + type.name().toLowerCase(), () -> {
            FormDto formData = buildFormData(type);
            return createFormData(formData);
        });
    }

    /**
     * Сборка DTO по типу.
     */
    public static FormDto buildFormData(FormType type) {
        return step("Формирование данных для " + type.name().toLowerCase(), () -> new FormDto()
                .setObjectType(type.objectType)
                .setCode(type.code)
                .setName(type.name)
                .setParentId(DEFAULT_FOLDER_ID_FROM_AUTOTEST));
    }

    /**
     * Отправка запроса на создание формы.
     */
    public static FormDto createFormData(FormDto formData) {
        Response response = givenServiceUserCdpV2()
                .body(formData)
                .post(CDP_V2_ENDPOINT.getUrl())
                .then()
                .extract().response();
        checkStatusCode(response.statusCode(), 200);
        return response.as(FormDto.class);
    }
}


//    /**
//     * Создаём тестовый справочник и возвращаем полные данные о нём.
//     */
//    public static FormDto createTestDictionary() {
//        return step("Создание тестового справочника и возврат его данных", () -> {
//            FormDto dictionaryData = buildTestDictionaryData();
//            return constructorFormSteps.createDictionary(dictionaryData);
//        });
//    }
//
//    *//**
//     * Формирует DTO с тестовыми данными для создания справочника.
//     *//*
//    public static FormDto buildTestDictionaryData() {
//        return step("Формирование данных для тестового справочника", () -> new FormDto()
//                .setObjectType("Dictionary")
//                .setCode("dictionary_autotest")
//                .setName("Новый справочник")
//                .setParentId(DEFAULT_FOLDER_ID_FROM_AUTOTEST));
//    }
//
//    *//**
//     * Создаём тестовую форму и возвращаем полные данные о нёй.
//     *//*
//    public static FormDto createTestForm() {
//        return step("Создание тестового справочника и возврат его данных", () -> {
//            FormDto dictionaryData = buildTestFormData();
//            return constructorFormSteps.createDictionary(dictionaryData);
//        });
//    }
//
//    *//**
//     * Формирует DTO с тестовыми данными для создания справочника.
//     *//*
//    public static FormDto buildTestFormData() {
//        return step("Формирование данных для тестовой формы", () -> new FormDto()
//                .setObjectType("ClientCard")
//                .setCode("form_autotest")
//                .setName("Новая форма")
//                .setParentId(DEFAULT_FOLDER_ID_FROM_AUTOTEST));
//    }*/
//}
//
//
//
///*        public static void deleteFolderWithCreatedElements(int folderId) {
//            if (folderId != -1) {
//                Response response = lcsSteps.deleteFolder(folderId);
//                assertEquals(response.getStatusCode(), 200, "Ошибка: Не удалось удалить папку.");
//            } else {
//                fail("Нет действительного folderId. Убедитесь, что папка для создания элементов формы создана");
//            }
//        }
//    }*/
