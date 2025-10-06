import api.steps.constructor_form.FormRegistry;
import api.steps.constructor_form.ObjectSteps;
import helpers.constructorForm.ModelHelper;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.DeleteObjectFromCreate;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.FileUploadResult;
import models.constructorForm.FormSetupResult;
import models.constructorForm.ObjectDto;
import models.constructorForm.TestElementData;
import models.constructorForm.indicator.ColumnData;
import models.constructorForm.permissions.PermissionObject;
import models.constructorForm.permissions.PermissionsDtoItem;
import models.constructorForm.validateShema.ValidateSchema;
import models.dictionary.DictionaryModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import utils.FileDownloadManager;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static data.enums.ConstructorFormEnvironmentIds.getId;
import static data.enums.ConstructorFormEnvironmentIds.getStringValue;
import static data.enums.loadTestFiles.DocumentValueProviderCF.getDocumentValueCF;
import static helpers.constructorForm.ModelHelper.*;
import static helpers.constructorForm.ObjectFactory.ObjectType.DICTIONARY;
import static helpers.constructorForm.ObjectFactory.ObjectType.FORM_REPORT;
import static helpers.filestore.FileStoreHelper.clearTempDirectory;
import static java.lang.System.getProperty;
import static java.nio.file.Paths.get;
import static steps.AssertionService.*;
import static steps.ConstructorFormSteps.*;
import static steps.FileStorageValidator.validateUploadResponse;
import static steps.ShablonObjectSteps.createModelDictionary;
import static utils.FileUtils.readStringFromFile;
import static utils.JsonUtils.checkFixJsonResponseFromServer;
import static utils.RandomUtils.createNewRandomFile;
import static utils.RandomUtils.generateUniqueFileNameForAutotest;
import static utils.constructorFormUtils.DictionaryHelper.getPivotInstanceIdFormCF;

public class ConstructorFormTests {

    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "filesForTemp").toString();
    private final String NEW_FILE_RANDOM_NUMBER = generateUniqueFileNameForAutotest();
    private static final int EXPECTED_FILE_SIZE = 12408;
    private static final String FILE_NAME = "download_test_file.docx";


    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Запросы к ecp-subjects")
    @AllureId("20724")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Получить группы доступа пользователя")
    @Description("Проверить получение списка групп доступа пользователя")
    public void checkGetUserAccessGroupList() throws IOException {
        String userIdentificator = getStringValue("USER_IDENTIFICATOR");
        String expectedResult = readStringFromFile(getDocumentValueCF("USER_ROLES"));
        Response response = getUserRoles(userIdentificator, 200);
        checkFixJsonResponseFromServer("Проверить получение групп доступа пользователя из под которого выполняется запрос",
                expectedResult, response);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Запросы к ecp-subjects")
    @AllureId("20843")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("prodCdpV2")})
    @DisplayName("Список объектов платформы")
    @Description("Проверить получение в ответе списка объектов платформы")
    public void checkGetListObjectPlatform() {
        Response response = getListObjectPlatform(200);
        validateResponseSchema(response, "getAllObjectPlatform.json");
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("FileStorage")
    @Component("Скачивание файла")
    @AllureId("21854")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Скачать файл с расширение .jpg")
    @Description("Проверить, что файл с расширением '.jpg' скачивается")
    public void checkDownloadFileWithExtensionJpg() {
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH, "1.jpg");
        Response response = getDownloadImage(200);
        fileDownloadManager.downloadAndValidateFile(response);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("FileStorage")
    @Component("Скачивание файла")
    @AllureId("21847")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Скачать файл с расширение .pdf")
    @Description("Проверить, что файл с расширением '.pdf' скачивается")
    public void checkDownloadFileWithExtensionPdf() {
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH, "test.pdf");
        Response response = getDownloadPdf(200);
        fileDownloadManager.downloadAndValidateFile(response);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения внешнего справочника")
    @AllureId("20792")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить доступ на чтение")
    @Description("Проверить, что добавляется доступ на чтение справочника у пользователя")
    public void checkAddUserFromRead() {

        ObjectDto object = ObjectSteps.createObject(DICTIONARY);
        int dictionaryId = object.getId();
        String code = object.getCode();
        createModelDictionary(String.valueOf(dictionaryId), code, 200);

        PermissionsDtoItem item = new PermissionsDtoItem()
                .setSubjectId("ecp_autotests")
                .setPermissions("All")
                .setPermissionObject(new PermissionObject()
                        .setDiscriminator("SimplePermissionObjectDto")
                        .setMetaObjectId(dictionaryId));

        List<PermissionsDtoItem> payload = Collections.singletonList(item);
        addDictionaryReadAccess(payload, 200);
        List<PermissionsDtoItem> responseItems = getUserAccessRightToTheObject(String.valueOf(dictionaryId), 200);
        checkContainsPermission(responseItems, "ecp_autotests", "All");
        deleteAllAccessToObject(String.valueOf(dictionaryId), 200);
    }

    @ParameterizedTest(name = "Заполнение факта {0}")
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения показателя")
    @AllureId("21616")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Проверить, что данные добавляются в индикатор и сохраняются")
    @MethodSource("dataProvider")
    void testAddDataInIndicatorWithSave(String firstValue, String secondValue) {
        List<TestElementData> customElements = List.of(
                new TestElementData(
                        1,
                        "Тестовый элемент",
                        1
                )
        );
        FormSetupResult result = setupTestDictionaryWithoutCleanup(
                DICTIONARY,
                customElements,
                DEFAULT_ATTRIBUTES

        );
        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getDictionaryModel();
        addElementToDictionary(String.valueOf(dictionaryId), model, 200);
        String instanceId = getPivotInstanceIdFormCF(String.valueOf(dictionaryId), 200);
        List<ColumnData> payload = List.of(
                new ColumnData()
                        .setColumn(3)
                        .setRowsDataIndices(List.of(0))
                        .setData(List.of(firstValue))
        );
        Response response = addFillFact(payload, instanceId, 200);
        savePivotChanges(instanceId, 200);

        /*DictionaryModel model = result.getDictionaryModel();
        addElementToDictionary(String.valueOf(dictionaryId), model, 200);*/


        //checkHasChangesTrue(response, "Проверка hasChanges = true для данных: " + data);
    }

    static Stream<Arguments> dataProvider() {
        return Stream.of(
                Arguments.of("Строка", "Элемент")
                //Arguments.of("Вещественное число", 784126),
                //Arguments.of("Целое число", 5),
                //Arguments.of("Дата", "2025-07-10T00:00:00.000"),
                //Arguments.of("Логический флаг", true),
                //Arguments.of("Длинный текст", "Длинный текст")
        );
    }

/*    List<ModelHelper.TestElementData> customElements = List.of(
            new ModelHelper.TestElementData(1, "Тестовый элемент для проверки вырезания строки", 1)
    );
    ModelHelper.DictionarySetupResult result = setupTestDictionaryWithCleanup(
            formRegistry,
            false,
            customElements
    );
    int dictionaryId = result.getDictionaryId();
    DictionaryModel model = result.getDictionaryModel();
    addElementToDictionary(String.valueOf(dictionaryId), model, 200);

    String pivotInstanceGuid = getPivotInstanceIdFormCF(String.valueOf(dictionaryId), 200);*/

    @DeleteObjectFromCreate
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчета")
    @Component("Нумерация")
    @AllureId("20716")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Возврат / Скрытие нумерации")
    @Description("Проверить, что нумерация возвращается и скрывается")
    @ParameterizedTest
    @CsvSource({
            "true, true",
            "false, false",
    })
    void checkReturnNumberingDictionaryTest(String requestParam, boolean expectedValue, FormRegistry formRegistry) {
        ObjectDto object = ObjectSteps.createObject(FORM_REPORT);
        int dictionaryId = object.getId();
        formRegistry.register(dictionaryId);
        Response response = returnDictionaryNumbering(
                String.valueOf(dictionaryId),
                requestParam,
                200);
        verifyAreRowsColumnsNamesHidden(response,
                String.format("Проверить, что поле 'areRowsColumnsNamesHidden' в ответе '%s'", expectedValue),
                expectedValue);
    }

    @Test
    @AllureId("31121")
    @Epic("SMART")
    @Feature("LCS")
    @Story("FileStorage")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузка файла в хранилище 'Local' ")
    @Description("Проверить, что файл загружается в хранилище 'Local' ")
    void checkLoadFileInLocalStorageTest() {
        File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_NUMBER, EXPECTED_FILE_SIZE, "docx");
        FileUploadResult uploadResponse = loadFileInStorage("local", file, 200);
        validateUploadResponse(uploadResponse);
    }

    @Test
    @AllureId("31124")
    @Epic("SMART")
    @Feature("LCS")
    @Story("FileStorage")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузка файла в хранилище 'Db' ")
    @Description("Проверить, что файл загружается в хранилище 'Db' ")
    void checkLoadFileInDbStorageTest() {
        File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_NUMBER, EXPECTED_FILE_SIZE, "docx");
        FileUploadResult uploadResponse = loadFileInStorage("Db", file, 200);
        validateUploadResponse(uploadResponse);
    }

    @Test
    @Disabled
    @AllureId("31122")
    @Epic("SMART")
    @Feature("LCS")
    @Story("FileStorage")
    @Component("Загрузка файлов")
    @Comment("Не актуально")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавление файла в хранилище 'Nginx' ")
    @Description("Загрузка, что файл загружается в хранилище 'Nginx' ")
    void checkLoadFileInNginxStorageTest() {
        File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_NUMBER, EXPECTED_FILE_SIZE, "docx");
        FileUploadResult uploadResponse = loadFileInStorage("Nginx", file, 200);
        validateUploadResponse(uploadResponse);
    }

    @Test
    @AllureId("31123")
    @Epic("SMART")
    @Feature("LCS")
    @Story("FileStorage")
    @Component("Загрузка файлов")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузка файла в хранилище 'S3' ")
    @Description("Проверить, что файл загружается в хранилище 'S3' ")
    void checkLoadFileInS3StorageTest() {
        File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_NUMBER, EXPECTED_FILE_SIZE, "docx");
        FileUploadResult uploadResponse = loadFileInStorage("S3", file, 200);
        validateUploadResponse(uploadResponse);
    }

    @Test
    @AllureId("31125")
    @Epic("SMART")
    @Feature("LCS")
    @Story("FileStorage")
    @Component("Скачивание файла")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Скачивание файла из хранилища 'Local' ")
    @Description("Проверить, что файл скачивается из хранилище 'Local' ")
    void checkDownloadFileInLocalStorageTest() {
        File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_NUMBER, EXPECTED_FILE_SIZE, "docx");
        FileUploadResult uploadResponse = loadFileInStorage("local", file, 200);
        String fileId = uploadResponse.getFileId();
        validateUploadResponse(uploadResponse);
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH, FILE_NAME);
        Response response = getFileFromStorage(fileId, 200);
        fileDownloadManager.downloadAndValidateFile(response);
        clearTempDirectory(TEMP_PATH);
        removeFileInStorage(fileId, 200);
        getFileFromStorage(fileId, 404);
    }

    @Test
    @AllureId("20751")
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчета")
    @Component("Фильтр выпадающих списков")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Валидация")
    @Description("Проверить, что валидация успешна")
    void checkValidateSuccessTest() {
        ValidateSchema validateSchema = getSchemaValidate("VALIDATE_SCHEMA", 200);
        checkResponseStatusAndValidSchema(validateSchema, "Ok", true);
    }

    @Test
    @AllureId("20794")
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчета")
    @Component("Фильтр боковика")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Валидация")
    @Description("Проверить получение успешной валидации при отправке схемы")
    void checkValidateReportSchemaSuccessTest() {
        ValidateSchema validateSchema = getSchemaValidate("VALIDATE_SCHEMA_REPORT", 200);
        checkResponseStatusAndValidSchema(validateSchema, "Ok", true);
    }

    @Test
    @AllureId("20829")
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчета")
    @Component("Составные фильтры")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Валидация запроса с составными фильтрами")
    @Description("Проверить получение успешной валидации при отправке схемы с составным фильтром")
    void checkValidationQueryCompositeFiltersTest() {
        ValidateSchema validateSchema = getSchemaValidate("VALIDATE_SCHEMA_COMPOSITE_FILTER", 200);
        checkResponseStatusAndValidSchema(validateSchema, "Ok", true);
    }

    @Test
    @AllureId("20840")
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчета")
    @Component("Составные фильтры")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Валидация")
    @Description("Проверить получение успешной валидации при отправке схемы c изменённым отчетом")
    void checkValidationSchemaChangeReportTest() {
        ValidateSchema validateSchema = getSchemaValidate("VALIDATE_SCHEMA_CHANGE_REPORT", 200);
        checkResponseStatusAndValidSchema(validateSchema, "Ok", true);
    }
}
