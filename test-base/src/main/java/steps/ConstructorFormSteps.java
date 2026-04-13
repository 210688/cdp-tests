package steps;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import data.enums.constructorForm2.DataKey;
import helpers.junit.annotations.cdp_2.AsServiceUser;
import io.restassured.response.Response;
import models.cdp_2.UserDto;
import models.constructorForm.*;
import models.constructorForm.filter.ApplyFilterResponse;
import models.constructorForm.getObjectDicitonary.DictionaryItem;
import models.constructorForm.indicator.ColumnData;
import models.constructorForm.objectForm.ServerModelResponse;
import models.constructorForm.permissions.PermissionsDtoItem;
import models.constructorForm.update.ObjectFormResponse;
import models.constructorForm.validateShema.ValidateSchema;
import models.dictionary.FileStructura.PivotInstanceDataDto;
import org.assertj.core.api.SoftAssertions;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static authorization.constructorForm2.spec.AuthorizationSpec.givenAs;
import static data.endpoints.ConstructorFormEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProviderCF.getDocumentValueCF;
import static helpers.BaseApiSteps.checkStatusCode;
import static helpers.constructorForm.DataValueProviderConstructorForm2.json;
import static io.qameta.allure.Allure.step;
import static io.restassured.http.ContentType.MULTIPART;
import static java.lang.String.format;
import static utils.FileUtils.readStringFromFile;

@AsServiceUser
public class ConstructorFormSteps {

    private SuccessObjectDto createFormData(String stepName, SuccessObjectDto formData) {
        return step(stepName, () -> {
            Response response = givenAs()
                    .body(formData)
                    .post(META_OBJECT_ENDPOINT.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), 200);
            return response.as(SuccessObjectDto.class);
        });
    }

    public static UserDto getUserById(String userId, int expectedStatusCode) {
        return step("Получить пользователя по id", () -> {
            Response response = givenAs()
                    .get(USER_INFO_BY_ID.getUrlWithParams(userId))
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), expectedStatusCode);
            return response.as(UserDto.class);
        });
    }


    public static UserInfo getAuthorizationUserInfo() {
        return step("Получить информацию об авторизованном пользователе.", () -> {
            Response response = givenAs()
                    .get(USER_INFO_ENDPOINT.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), 200);
            return response.as(UserInfo.class);
        });
    }


    public FolderDto createFolder(FolderDto expectedData) {
        return step("Создать папку", () -> {
            Response response = givenAs()
                    .body(expectedData)
                    .post(META_OBJECT_ENDPOINT.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), 200);
            return response.as(FolderDto.class);
        });
    }

    public static void addButtonAndElementsToForm(String formId, String code, String objectVersion, int httpStatusCode) {
        step("Добавить кнопку и отчет", () -> {
            try {
                String formModelUrl = FORM_MODEL_ENDPOINT.getUrlWithParams(formId);
                String template = readStringFromFile(getDocumentValueCF("ADD_FORM_BUTTON_DOCUMENT"));
                String filledJson = template
                        .replace("{{formId}}", formId)
                        .replace("{{code}}", code)
                        .replace("{{objectVersion}}", objectVersion);

                ObjectMapper mapper = new ObjectMapper();
                JsonNode jsonNode = mapper.readTree(filledJson);

                Response response = givenAs()
                        .body(filledJson)
                        .put(formModelUrl)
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

    public static Response addConnectionAndSaveDictionary(String dictId, String code, int httpStatusCode) {
        return step("Добавить соединение и сохранить справочник", () -> {
            try {
                String url = SAVE_OBJECT_ENDPOINT.getUrlWithParams(dictId);
                String template = readStringFromFile(getDocumentValueCF("CONNECTION_RESPONSE"));
                String filledJson = template
                        .replace("{{code}}", code)
                        .replace("{{dictId}}", dictId);
                Response response = givenAs()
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

    public static void saveModelFormAddFromDictionaryAndReport(String formId, String dictId, String reportId, String objectVersion, int httpStatusCode) {
        step("Сохранить изменение модели с добавленным справочником и отчетом ", () -> {
            try {
                String url = ADD_SOURCE_TO_FORM.getUrlWithParams(formId);
                String template = readStringFromFile(getDocumentValueCF("MODEL_FORM_ADD_SOURCE"));
                String filledJson = template
                        .replace("{{dictId}}", dictId)
                        .replace("{{reportId}}", reportId)
                        .replace("{{objectVersion}}", objectVersion);

                Response response = givenAs()
                        .body(filledJson)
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

    public static Response getRolesForUser(String userId, int httpStatusCode) {
        return step("Получить список групп доступа у пользователя", () -> {
            Response response = givenAs()
                    .get(GET_ROLES_FOR_USER_ENDPOINT.getUrlWithParams(userId))
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response getListObjectPlatform(int httpStatusCode) {
        return step("Получить список объектов платформы", () -> {
            Response response = givenAs()
                    .get(CDP_V2_ENDPOINT.getUrl() + "/GetAll")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDownloadImage(int httpStatusCode) {
        return step("Скачать изображение", () -> {
            Response response = givenAs()
                    .get(DOWNLOAD_FILE_ENDPOINT.getUrl() + "ea055f97-82f2-467d-a51c-0eca09aefa39")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static List<PermissionsDtoItem> getUserAccessRightToTheObject(String formId, int httpStatusCode) {
        return step("Получить права доступа пользователя по идентификатору объекта.", () -> {
            Response response = givenAs()
                    .get(GET_SUBJECT_PERMISSIONS_BY_METAOBJECT_ID.getUrlWithParams(formId))
                    .then()
                    .extract().response();

            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.jsonPath().getList(".", PermissionsDtoItem.class);
        });
    }

    public static void addDictionaryReadAccess(List<PermissionsDtoItem> payload, int httpStatusCode) {
        step("Добавить тестового пользователя с доступом на чтение в тестовый справочник", () -> {
            Response response = givenAs()
                    .body(payload)
                    .post(ADD_PERMISSIONS_SUBJECT.getUrl())
                    .then()
                    .extract().response();

            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response revokeSubjectsPermission(List<PermissionsDtoItem> payload, int httpStatusCode) {
        return step("Отозвать права доступа на объект", () -> {
            Response response = givenAs()
                    .body(payload)
                    .post(REVOKE_SUBJECT_PERMISSIONS.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void deleteAllAccessToObject(String formId, int httpStatusCode) {
        step("Удалить все права доступа объекта репозитория.", () -> {
            Response response = givenAs()
                    .delete(DELETE_ALL_PERMISSIONS_SUBJECT.getUrlWithParams(formId))
                    .then()
                    .extract().response();

            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDownloadPdf(int httpStatusCode) {
        return step("Скачать 'pdf' файл ", () -> {
            Response response = givenAs()
                    .get(DOWNLOAD_FILE_ENDPOINT.getUrl() + "ea055f97-82f2-467d-a51c-0eca09aefa39")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDownloadFileById(String fileId, int httpStatusCode) {
        return step("Скачать 'pdf' файл", () -> {
            Response response = givenAs()
                    .get(DOWNLOAD_FILE_ENDPOINT.getUrl() + fileId)
                    .then()
                    .extract()
                    .response();

            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static DictionaryItem getStructureDictionary(int dictionaryId, int httpStatusCode) {
        return step("Получить структуру справочника", () -> {
            String url = GET_DICTIONARY_STRUCTURE.getUrlWithParams(dictionaryId);
            Response response = givenAs()
                    .get(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(DictionaryItem.class);
        });
    }

    public static Response getStructurDictionary(int dictionaryId, int httpStatusCode) {
        return step("Получить структуру справочника", () -> {
            String url = GET_DICTIONARY_STRUCTURE.getUrlWithParams(dictionaryId);
            Response response = givenAs()
                    .get(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static ServerModelResponse getListObjectForm(String formId, int httpStatusCode) {
        return step("Получить список добавленных объектов на форму", () -> {
            String url = GEt_OBJECT_ID_ENDPOINT.getUrlWithParams(formId);
            Response response = givenAs()
                    .get(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(ServerModelResponse.class);
        });
    }

    public static Response savePivotChanges(String pivotInstanceGuid, int httpStatusCode) {
        String url = SAVE_PIVOT_INSTANCE.getUrlWithParams(pivotInstanceGuid);
        return step("Сохранить изменения объекта после внесения изменений", () -> {
            Response response = givenAs()
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }


    public static Response addFillFact(List<ColumnData> payload, String indicatorId, int httpStatusCode) {
        String url = CHANGES_CELLS.getUrlWithParams(indicatorId);
        return step("Отправить запрос на заполнение ячеек", () -> {
            Response response = givenAs()
                    .body(payload)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static FileUploadResult loadFileInStorage(String storage, File fileToUpload, int httpStatusCode) {
        String url = LOAD_FILE_IN_STORAGE_TYPE_ENDPOINT.getUrlWithParams(storage) + fileToUpload.getName();

        return step("Загрузить файл в хранилище", () -> {
            Response response = givenAs()
                    .contentType(MULTIPART)
                    .multiPart("formFile", fileToUpload, "text/plain")
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(FileUploadResult.class);
        });
    }

    public static Response getFileFromStorage(String fileId, int httpStatusCode) {
        String url = FILES_STORAGE_ENDPOINT.getUrlWithParams(fileId);
        return step("Получить файл из хранилище", () -> {
            Response response = givenAs()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void removeFileInStorage(String fileId, int expectedHttpStatusCode) {
        step("Удалить созданный файл в хранилище", () -> {
            String url = FILES_STORAGE_ENDPOINT.getUrlWithParams(fileId);
            Response response = givenAs()
                    .delete(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
        });
    }

    public static void removeFileInStoragee(int expectedHttpStatusCode) {
        step("Удалить созданный файл в хранилище", () -> {
            String url = "filestorage/tus";
            Response response = givenAs()
                    .post(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
        });
    }

    public static Response returnDictionaryNumbering(String dictId, String column, int httpStatusCode) {
        return step(format("Возвращение / Скрытие нумерации в справочнике=%s", dictId), () -> {
            try {
                String url = SAVE_OBJECT_PIVOT_ENDPOINT.getUrlWithParams(dictId);
                String template = readStringFromFile(getDocumentValueCF("NUMBERING"));

                String filledJson = template
                        .replace("{{dictId}}", dictId)
                        .replace("{{column}}", column);

                new ObjectMapper().readTree(filledJson);

                Response response = givenAs()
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

    public static Response cutRowsInDictionary(String pivotInstanceId, int[] requestBody, int expectedHttpStatusCode) {
        return step("Вырезать строку из справочника", () -> {
            String url = CUT_ROWS_IN_DICTIONARY_ENDPOINT.getUrlWithParams(pivotInstanceId);
            Response response = givenAs()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static void deleteRowsInDictionary(String pivotInstanceId, int[] requestBody, int expectedHttpStatusCode) {
        step("Удалить строку из справочника", () -> {
            String url = DELETE_ROWS_IN_DICTIONARY.getUrlWithParams(pivotInstanceId);
            Response response = givenAs()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static void copyDictionaryRows(String pivotInstanceId, int[] rowsBody, int expectedHttpStatusCode) {
        step("Скопировать строку  из таблицы", () -> {
            String url = COPY_ROWS_FROM_DICTIONARY.getUrlWithParams(pivotInstanceId);
            Response response = givenAs()
                    .body(rowsBody)
                    .post(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
        });
    }

    public static void pasteDictionaryRows(String pivotInstanceId, int rowsBody, int expectedHttpStatusCode) {
        step(String.format("Вставить скопированные строки с позиции %s", (rowsBody)), () -> {
            String url = PASTE_ROWS_FROM_DICTIONARY.getUrlWithParams(pivotInstanceId, String.valueOf(rowsBody));
            Response response = givenAs()
                    .body(rowsBody)
                    .post(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
        });
    }

    public static void pasteRowsInDictionaryBuck(String pivotInstanceId, int[] rowsBody, int expectedHttpStatusCode) {
        step(String.format("Вставить скопированные строки с позиции %s", Arrays.toString(rowsBody)), () -> {
            String url = PASTE_ROWS_FROM_DICTIONARY.getUrlWithParams(pivotInstanceId, Arrays.toString(rowsBody));
            Response response = givenAs()
                    .body(rowsBody)
                    .post(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
        });
    }

    public static ValidateSchema getSchemaValidate(String fileName, int expectedHttpStatusCode) {
        return step("Отправить запрос на валидацию схемы", () -> {
            String jsonValidate = readStringFromFile(getDocumentValueCF(fileName));
            Response response = givenAs()
                    .body(jsonValidate)
                    .post(VALIDATE_REQUEST.getUrl())
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response.as(ValidateSchema.class);
        });
    }

    public static void subscribeRowsInDictionary(String pivotInstanceId, int[] rowsBody, int expectedHttpStatusCode) {
        step(String.format("Вставить скопированные строки с позиции %s", Arrays.toString(rowsBody)), () -> {
            String url = SUBSCRIBE_ROWS_FROM_DICTIONARY.getUrlWithParams(pivotInstanceId, Arrays.toString(rowsBody));

            Map<String, int[]> requestBody = new HashMap<>();
            requestBody.put("rows", rowsBody);
            requestBody.put("requestedRows", rowsBody);

            Response response = givenAs()
                    .body(requestBody)
                    .post(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
        });
    }

    public static PivotInstanceDataDto writeFileToCell(String pivotId, Object payload, int httpStatusCode) {
        String url = CHANGES_CELLS.getUrlWithParams(pivotId);
        return step("Отправить запрос на запись ссылки на файл в ячейку", () -> {
            Response response = givenAs()
                    .body(payload)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(PivotInstanceDataDto.class);
        });
    }

    public static SourceResponse saveModelFormGetObjectVersionId(String formId, SourceResponse objectVersion, int httpStatusCode) {
        return step("Сохранить модель для получения 'objectVersion'", () -> {
            String url = SAVE_OBJECT_MODEL_FORM.getUrlWithParams(formId);
            Response response = givenAs()
                    .body(objectVersion)
                    .post(url)
                    .then()
                    .extract()
                    .response();

            checkStatusCode(response.statusCode(), httpStatusCode);
            return response.as(SourceResponse.class);
        });
    }

    public static Response createUpdate(ObjectFormResponse objectFormResponse, int httpStatusCode) {
        return step("Создать файл обновления", () -> {
            String url = CREATE_UPDATES.getUrl();
            Response response = givenAs()
                    .body(objectFormResponse)
                    .post(url)
                    .then()
                    .extract()
                    .response();

            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void filterApplication(String reportId, ApplyFilterResponse applyFilterResponse, int httpStatusCode) {
        step("Применить фильтр", () -> {
            String url = GET_INSTANCE_ID.getUrlWithParams(reportId);
            Response response = givenAs()
                    .body(applyFilterResponse)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
        });
    }

    public static Response requestFilters(String reportId, int httpStatusCode) {
        return step("Запрос фильтра", () -> {
            String url = GET_PARAMETRS.getUrlWithParams(reportId);
            Response response = givenAs()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getModelDictionary(String dictionaryId, DictModelItem[] modelAttributes, int httpStatusCode) {
        return step(format("Получить модель тестовго справочника %s", dictionaryId), () -> {
            String url = GET_DICTIONARY_MODEL.getUrlWithParams(dictionaryId);
            Response response = givenAs()
                    .body(modelAttributes)
                    .post(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response sendCreateModel(int expectedHttpStatusCode) {
        String body = json(DataKey.MODEL_REQUEST);
        return step("Отправить запрос на валидацию схемы", () -> {
            Response response = givenAs()
                    .body(body)
                    .post(GET_MODEL_PARAMETRS.getUrl())
                    .then()
                    .log().all()
                    .extract().response();
            checkStatusCode(response.statusCode(), expectedHttpStatusCode);
            return response;
        });
    }

    public static void checkTypedValueParameterRegression(Response response) {
        step("Проверить параметры модели которую получили", () -> {
            SoftAssertions softly = new SoftAssertions();

            List<Map<String, ?>> params = response.jsonPath().getList("$");
            softly.assertThat(params).as("Массив параметров").isNotNull().isNotEmpty();
            softly.assertThat(params.size()).as("Ожидаем 1 параметр").isEqualTo(1);

            Map<String, ?> p = params.get(0);

            softly.assertThat(p.get("type")).as("type").isEqualTo("TypedValue");
            softly.assertThat(p.get("dataType")).as("dataType").isEqualTo("String");
            softly.assertThat(p.get("id")).as("id").isEqualTo(1);
            softly.assertThat(p.get("name")).as("name").isEqualTo("Наименование");

            softly.assertThat(p.get("isMultiselect")).as("isMultiselect").isEqualTo(false);
            softly.assertThat(p.get("isEmptyValuePossible")).as("isEmptyValuePossible").isEqualTo(true);

            softly.assertAll();
        });
    }

    public static Response getObjectsDictionary(int dictionaryId, int httpStatusCode) {
        return step("Получить структуру созданного справочника", () -> {
            String url = GET_OBJECT_DICTIONARY.getUrlWithParams(dictionaryId);
            Response response = givenAs()
                    .get(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }




    public SuccessObjectDto createExternalDictionary(SuccessObjectDto externalDictionaryData) {
        return createFormData("Создать внешний справочник", externalDictionaryData);
    }

    public SuccessObjectDto createDictionary(SuccessObjectDto dictionaryData) {
        return createFormData("Создать справочник", dictionaryData);
    }

    public SuccessObjectDto createCalendarDictionary(SuccessObjectDto calendarDictionaryData) {
        return createFormData("Создать календарный справочник", calendarDictionaryData);
    }

    public SuccessObjectDto createForm(SuccessObjectDto formData) {
        return createFormData("Создать форму", formData);
    }

    public SuccessObjectDto createReport(SuccessObjectDto reportData) {
        return createFormData("Создать форму отчёта", reportData);
    }

    public SuccessObjectDto createIndicatorForm(SuccessObjectDto indicator) {
        return createFormData("Создать форму показателя", indicator);
    }

    public SuccessObjectDto createCalculationMethod(SuccessObjectDto calculationMethod) {
        return createFormData("Создать форму методики расчета", calculationMethod);
    }

    public SuccessObjectDto createResourceForm(SuccessObjectDto resourceMethod) {
        return createFormData("Создать форму ресурсов", resourceMethod);
    }

    public SuccessObjectDto createSourceConnectionForm(SuccessObjectDto sourceConnection) {
        return createFormData("Создать Новое соединение с источником", sourceConnection);
    }

    public SuccessObjectDto createEventflow(SuccessObjectDto eventflow) {
        return createFormData("Создать новое уведомление", eventflow);
    }

    public SuccessObjectDto createGraph(SuccessObjectDto graph) {
        return createFormData("Создать граф", graph);
    }
}

