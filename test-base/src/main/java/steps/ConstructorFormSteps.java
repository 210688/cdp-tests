package steps;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import models.dictionary.DictionaryModel;
import models.constructorForm.FolderDto;
import models.constructorForm.FormDto;
import models.constructorForm.UserInfo;

import static authorization.spec.AuthSpec.*;
import static data.endpoints.ConstructorFormEndpoint.*;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;

public class ConstructorFormSteps{

//  private static final RequestSpecification authCookieConstructorForm;
//
//    static {
//        authCookieConstructorForm = getAuthCookieForConstructorForm();
//    }
//
//    private FormDto createFormData(String stepName, FormDto formData) {
//        return step(stepName, () -> {
//            Response response = authCookieConstructorForm
//                    .body(formData)
//                    .post(LCS_ENDPOINT.getUrl())
//                    .then()
//                    .log().all()
//                    .extract().response();
//            checkStatusCode(response.statusCode(), 200);
//            return response.as(FormDto.class);
//        });
//    }
//
//    public void deleteForm(String stepName, FormDto data) {
//        step(stepName, () -> {
//            Response response = authCookieConstructorForm
//                    .post(LCS_ENDPOINT.getUrl())
//                    .then()
//                    .extract().response();
//            checkStatusCode(response.statusCode(), 200);
//        });
//    }
//
//    public static UserInfo userInfo() {
//        return step("Получить данные о пользователе", () -> {
//            Response response = authCookieConstructorForm
//                    .get(USER_INFO_ENDPOINT.getUrl())
//                    .then()
//                    .extract().response();
//            checkStatusCode(response.statusCode(), 200);
//            return response.as(UserInfo.class);
//        });
//    }
//
//    public FolderDto createFolder(FolderDto expectedData) {
//        return step("Создать папку", () -> {
//            Response response = authCookieConstructorForm
//                    .body(expectedData)
//                    .post(LCS_ENDPOINT.getUrl())
//                    .then()
//                    .log().body()
//                    .extract().response();
//            checkStatusCode(response.statusCode(), 200);
//            return response.as(FolderDto.class);
//        });
//    }
//
//
//    public Response deleteFolder(int folderId) {
//        return step("Удаление папки", () ->
//                authCookieConstructorForm
//                        .delete(DELETE_FOLDER_ENDPOINT.getUrl() + folderId)
//                        .then()
//                        .extract()
//                        .response()
//        );
//    }
//
//    public static Response getUserRoles(int httpStatusCode) {
//        return step("Получить список групп доступа у пользователя", () -> {
//            Response response = authCookieConstructorForm
//                    .get(GET_USER_ROLES_ENDPOINT.getUrl())
//                    .then()
//                    .extract().response();
//            checkStatusCode(response.statusCode(), httpStatusCode);
//            return response;
//        });
//    }
//
//    public static Response getListObjectPlatform(int httpStatusCode) {
//        return step("Получить список объектов платформы", () -> {
//            Response response = authCookieConstructorForm
//                    .get(LCS_ENDPOINT.getUrl() + "/GetAll")
//                    .then()
//                    .extract().response();
//            checkStatusCode(response.statusCode(), httpStatusCode);
//            return response;
//        });
//    }
//
//    public static Response getDownloadImage(int httpStatusCode) {
//        return step("Скачать изображение", () -> {
//            Response response = authCookieConstructorForm
//                    .get(DOWNLOAD_FILE_ENDPOINT.getUrl() + "/2dc91d0b-ffe3-43e5-997f-211efdd76207")
//                    .then()
//                    .extract().response();
//            checkStatusCode(response.statusCode(), httpStatusCode);
//            return response;
//        });
//    }
//
//    public static Response getDownloadPdf(int httpStatusCode) {
//        return step("Скачать 'pdf' файл ", () -> {
//            Response response = authCookieConstructorForm
//                    .get(DOWNLOAD_FILE_ENDPOINT.getUrl() + "/f89e872d-1ede-477a-9b65-8b5d5e816491")
//                    .then()
//                    .extract().response();
//            checkStatusCode(response.statusCode(), httpStatusCode);
//            return response;
//        });
//    }

    public static void addElementInDictionaryAutotest(DictionaryModel elementsAttribute, int httpStatusCode) {
        int value = 5266;
        String url = DICTIONARY_ENDPOINT.getUrlNewValue(value);
        step("Добавить элементы в справочник", () -> {
            Response response = getAuthCookieForConstructorForm()
                    .body(elementsAttribute)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(DictionaryModel.class);
        });
    }

    public static void deleteElementInDictionary(int httpStatusCode) {
        int value = 5266;
        String url = DICTIONARY_ENDPOINT.getUrlNewValue(value);
        step("Удалить элементы в тестовом справочнике", () -> {
            Response response = getAuthCookieForConstructorForm()
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

//    public static DictionaryModel getElementDictionary(int httpStatusCode) {
//        String url = DICTIONARY_ENDPOINT.getUrlNewValue(5241);
//        return step("Получить данные тестового справочника", () -> {
//            Response response = authCookieConstructorForm
//                    .get(url)
//                    .then()
//                    .extract()
//                    .response();
//            checkStatusCode(response.statusCode(), httpStatusCode);
//            return response.as(DictionaryModel.class);
//        });
//
//    }
//
//    public FormDto createExternalDictionary(FormDto externalDictionaryData) {
//        return createFormData("Создать внешний справочник", externalDictionaryData);
//    }
//
//    public FormDto createDictionary(FormDto dictionaryData) {
//        return createFormData("Создать справочник", dictionaryData);
//    }
//
//    public FormDto createCalendarDictionary(FormDto calendarDictionaryData) {
//        return createFormData("Создать календарный справочник", calendarDictionaryData);
//    }
//
//    public FormDto createForm(FormDto formData) {
//        return createFormData("Создать форму", formData);
//    }
//
//    public FormDto createReport(FormDto reportData) {
//        return createFormData("Создать форму отчёта", reportData);
//    }
//
//    public FormDto createIndicatorForm(FormDto indicator) {
//        return createFormData("Создать форму показателя", indicator);
//    }
//
//    public FormDto createCalculationMethod(FormDto calculationMethod) {
//        return createFormData("Создать форму методики расчета", calculationMethod);
//    }
//
//    public FormDto createResourceForm(FormDto resourceMethod) {
//        return createFormData("Создать форму ресурсов", resourceMethod);
//    }
//
//    public FormDto createSourceConnectionForm(FormDto sourceConnection) {
//        return createFormData("Создать Новое соединение с источником", sourceConnection);
//    }
//
//    public FormDto createEventflow(FormDto eventflow) {
//        return createFormData("Создать новое уведомление", eventflow);
//    }
//
//    public FormDto createGraph(FormDto graph) {
//        return createFormData("Создать граф", graph);
//    }
}
