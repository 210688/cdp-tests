package steps;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import data.enums.CFGetFormIdFromEnv;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import models.constructorForm.*;
import models.constructorForm.permissions.PermissionsDtoItem;
import models.dictionary.DictionaryModel;
import models.dictionary.dictionaryPivotInstanceId.FormElementModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

import static authorization.spec.AuthSpec.getAuthCookieForConstructorForm;
import static data.endpoints.ConstructorFormEndpoint.*;
import static data.enums.CFGetFormIdFromEnv.getIdValueCf;
import static data.enums.loadTestFiles.DocumentValueProviderCF.getDocumentValueCF;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static utils.FileUtils.readStringFromFile;

public class ConstructorFormSteps {

    private static final RequestSpecification authCookieConstructorForm;
    private static final Logger logger = LoggerFactory.getLogger(ConstructorFormSteps.class);
    private static int objectVersion;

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

    public static void getObjectVersionFormModel(String formId) {
        step("Получить версию objectVersion", () -> {
            Response response = authCookieConstructorForm
                    .get(FORM_MODEL_ENDPOINT.getUrlNewValue(formId))
                    .then()
                    .extract().response();

            checkStatusCode(response.statusCode(), 200);
            objectVersion = response.jsonPath().getInt("objectVersion");
        });
    }

    public static void addButtonAndElementsToForm(String formId, int httpStatusCode) {
        step("Добавить кнопку и отчет", () -> {
            try {
                String url = FORM_MODEL_ENDPOINT.getUrlNewValue(formId);
                String template = readStringFromFile(getDocumentValueCF("ADD_FORM_BUTTON_DOCUMENT"));
                String filledJson = template.replace("${VERSION}", String.valueOf(objectVersion));

                ObjectMapper mapper = new ObjectMapper();
                JsonNode jsonNode = mapper.readTree(filledJson);

                Response response = authCookieConstructorForm
                        .body(filledJson)
                        .log().body()
                        .put(url)
                        .then()
                        .extract()
                        .response();

                checkStatusCode(response.statusCode(), httpStatusCode);

                return response;

            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении или парсинге JSON шаблона", e);
            }
        });
    }

    public static Response addConnectionAndSaveDictionary(String formId, int httpStatusCode) {
        return step("Добавить соединение и сохранить справочник", () -> {
            try {
                String url = SAVE_OBJECT_ENDPOINT.getUrlNewValue(formId);
                String template = readStringFromFile(getDocumentValueCF("ADD_CONNECTION_IN_EXTERNAL_DICTIONARY"));
                String filledJson = template.replace("\"id\": \"__EXTERNAL_DICTIONARY__\"", "\"id\": " + formId);

                ObjectMapper mapper = new ObjectMapper();
                JsonNode jsonNode = mapper.readTree(filledJson);

                Response response = authCookieConstructorForm
                        .body(filledJson)
                        .post(url)
                        .then()
                        .extract()
                        .response();

                checkStatusCode(response.statusCode(), httpStatusCode);
                return response;

            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении или парсинге JSON шаблона", e);
            }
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
                    .get(DOWNLOAD_FILE_ENDPOINT.getUrl() + getIdValueCf("IMAGE"))
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static List<PermissionsDtoItem> getUserAccessRightToTheObject(String formId, int httpStatusCode) {
        return step("Получить права доступа пользователя по идентификатору объекта.", () -> {
            Response response = authCookieConstructorForm
                    .get(GET_SUBJECT_PERMISSIONS_BY_METAOBJECT_ID.getUrlNewValue(formId))
                    .then()
                    .extract().response();

            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.jsonPath().getList(".", PermissionsDtoItem.class);
        });
    }

    public static void addDictionaryReadAccess(List<PermissionsDtoItem> payload, int httpStatusCode) {
        step("Добавить тестового пользователя с доступом на чтение в тестовый справочник", () -> {
            Response response = authCookieConstructorForm
                    .body(payload)
                    .post(ADD_PERMISSIONS_SUBJECT_ENDPOINT.getUrl())
                    .then()
                    .extract().response();

            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void deleteAllAccessToObject(String formId, int httpStatusCode) {
        step("Удалить все права доступа объекта репозитория.", () -> {
            Response response = authCookieConstructorForm
                    .delete(DELETE_ALL_PERMISSIONS_SUBJECT_ENDPOINT.getUrlNewValue(formId))
                    .then()
                    .extract().response();

            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDownloadPdf(int httpStatusCode) {
        return step("Скачать 'pdf' файл ", () -> {
            Response response = authCookieConstructorForm
                    .get(DOWNLOAD_FILE_ENDPOINT.getUrl() + CFGetFormIdFromEnv.getIdValueCf("DOCUMENT"))
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static BackendErrorResponse addElementInDictionaryAutotest(String dictionaryId, DictionaryModel elementsAttribute, int httpStatusCode) {
        return step(format("Добавить элемент в справочник %s", dictionaryId), () -> {

            String url = DICTIONARY_ENDPOINT.getUrlNewValue(dictionaryId);

            Response response = authCookieConstructorForm
                    .body(elementsAttribute)
                    .post(url)
                    .then()
                    .log().all()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(BackendErrorResponse.class);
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
