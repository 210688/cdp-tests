package steps;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import models.constructorForm.FolderDto;
import models.constructorForm.FormDto;
import models.constructorForm.RequestBodyModel;
import models.constructorForm.UserInfo;
import models.dictionary.DictionaryModel;
import models.dictionary.dictionaryPivotInstanceId.FormElementModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static authorization.spec.AuthSpec.getAuthCookieForConstructorForm;
import static data.endpoints.ConstructorFormEndpoint.*;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;

public class ConstructorFormSteps {

    private static final RequestSpecification authCookieConstructorForm;
    private static final Logger logger = LoggerFactory.getLogger(ConstructorFormSteps.class);

    static {
        authCookieConstructorForm = getAuthCookieForConstructorForm();
    }

    private static Response postWithCheck(String url, int httpStatusCode) {
        Response response = authCookieConstructorForm
                .body(new RequestBodyModel())
                .post(url)
                .then()
                .extract()
                .response();

        checkStatusCode(response.statusCode(), httpStatusCode);
        return response;
    }


    private FormDto createFormData(String stepName, FormDto formData) {
        return step(stepName, () -> {
            Response response = authCookieConstructorForm
                    .body(formData)
                    .post(LCS_ENDPOINT.getUrl())
                    .then()
                    .log().all()
                    .extract().response();
            checkStatusCode(response.statusCode(), 200);
            return response.as(FormDto.class);
        });
    }

    public void deleteForm(String stepName, FormDto data) {
        step(stepName, () -> {
            Response response = authCookieConstructorForm
                    .post(LCS_ENDPOINT.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), 200);
        });
    }

    public static UserInfo userInfo() {
        return step("Получить данные о пользователе", () -> {
            Response response = authCookieConstructorForm
                    .get(USER_INFO_ENDPOINT.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), 200);
            return response.as(UserInfo.class);
        });
    }

    public FolderDto createFolder(FolderDto expectedData) {
        return step("Создать папку", () -> {
            Response response = authCookieConstructorForm
                    .body(expectedData)
                    .post(LCS_ENDPOINT.getUrl())
                    .then()
                    .log().body()
                    .extract().response();
            checkStatusCode(response.statusCode(), 200);
            return response.as(FolderDto.class);
        });
    }


    public Response deleteFolder(int folderId) {
        return step("Удаление папки", () ->
                authCookieConstructorForm
                        .delete(DELETE_FOLDER_ENDPOINT.getUrl() + folderId)
                        .then()
                        .extract()
                        .response()
        );
    }

    public static Response getUserRoles(int httpStatusCode) {
        return step("Получить список групп доступа у пользователя", () -> {
            Response response = authCookieConstructorForm
                    .get(GET_USER_ROLES_ENDPOINT.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getListObjectPlatform(int httpStatusCode) {
        return step("Получить список объектов платформы", () -> {
            Response response = authCookieConstructorForm
                    .get(LCS_ENDPOINT.getUrl() + "/GetAll")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDownloadImage(int httpStatusCode) {
        return step("Скачать изображение", () -> {
            Response response = authCookieConstructorForm
                    .get(DOWNLOAD_FILE_ENDPOINT.getUrl() + "/2dc91d0b-ffe3-43e5-997f-211efdd76207")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDownloadPdf(int httpStatusCode) {
        return step("Скачать 'pdf' файл ", () -> {
            Response response = authCookieConstructorForm
                    .get(DOWNLOAD_FILE_ENDPOINT.getUrl() + "/f89e872d-1ede-477a-9b65-8b5d5e816491")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void addElementInDictionaryAutotest(String dictionaryId, DictionaryModel elementsAttribute, int httpStatusCode) {
        String url = DICTIONARY_ENDPOINT.getUrlNewValue(dictionaryId);
        step("Добавить элементы в справочник", () -> {
            Response response = authCookieConstructorForm
                    .body(elementsAttribute)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(DictionaryModel.class);
        });
    }

    public static void deleteElementInDictionary(String dictionaryId, int httpStatusCode) {
        String url = DICTIONARY_ENDPOINT.getUrlNewValue(dictionaryId);
        step("Удалить элементы в тестовом справочнике", () -> {
            Response response = authCookieConstructorForm
                    .delete(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static DictionaryModel getElementDictionary(String dictionaryId, int httpStatusCode) {
        String url = DICTIONARY_ENDPOINT.getUrlNewValue(dictionaryId);
        return step("Получить данные тестового справочника", () -> {
            Response response = authCookieConstructorForm
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(DictionaryModel.class);
        });
    }

    public static String getPivotInstanceId(String formId, int httpStatusCode) {
        String url = GET_INSTANCE_ID_ENDPOINT.getUrlNewValue(formId);

        return step("Получить 'instanceId' формы созданной в Конструкторе Форм: " + formId, () -> {
            Response response = postWithCheck(url, httpStatusCode);

            FormElementModel form = response.as(FormElementModel.class);
            String pivotInstanceIdStr = form.getInstanceId();

            if (pivotInstanceIdStr == null || pivotInstanceIdStr.isBlank()) {
                throw new IllegalStateException("Поле 'instanceId' отсутствует или пустое в ответе");
            }

            try {
                return pivotInstanceIdStr;
            } catch (IllegalArgumentException e) {
                throw new IllegalStateException("Невозможно преобразовать 'instanceId' в UUID: " + pivotInstanceIdStr, e);
            }
        });
    }

    public static void closeInstance(String instanceId, int httpStatusCode) {
        String url = CLOSE_INSTANCE_ENDPOINT.getUrlNewValue(instanceId);

        step("Закрытие инстанса: " + instanceId, () -> {
            postWithCheck(url, httpStatusCode);
        });
    }

    public FormDto createExternalDictionary(FormDto externalDictionaryData) {
        return createFormData("Создать внешний справочник", externalDictionaryData);
    }

    public FormDto createDictionary(FormDto dictionaryData) {
        return createFormData("Создать справочник", dictionaryData);
    }

    public FormDto createCalendarDictionary(FormDto calendarDictionaryData) {
        return createFormData("Создать календарный справочник", calendarDictionaryData);
    }

    public FormDto createForm(FormDto formData) {
        return createFormData("Создать форму", formData);
    }

    public FormDto createReport(FormDto reportData) {
        return createFormData("Создать форму отчёта", reportData);
    }

    public FormDto createIndicatorForm(FormDto indicator) {
        return createFormData("Создать форму показателя", indicator);
    }

    public FormDto createCalculationMethod(FormDto calculationMethod) {
        return createFormData("Создать форму методики расчета", calculationMethod);
    }

    public FormDto createResourceForm(FormDto resourceMethod) {
        return createFormData("Создать форму ресурсов", resourceMethod);
    }

    public FormDto createSourceConnectionForm(FormDto sourceConnection) {
        return createFormData("Создать Новое соединение с источником", sourceConnection);
    }

    public FormDto createEventflow(FormDto eventflow) {
        return createFormData("Создать новое уведомление", eventflow);
    }

    public FormDto createGraph(FormDto graph) {
        return createFormData("Создать граф", graph);
    }
}
