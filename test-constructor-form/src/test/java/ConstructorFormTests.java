import api.steps.constructorForm2.FormRegistry;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.DeleteObjectFromCreate;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.FormSetupResult;
import models.constructorForm.SuccessObjectDto;
import models.constructorForm.TestElementData;
import models.constructorForm.indicator.ColumnData;
import models.constructorForm.validateShema.ValidateSchema;
import models.dictionary.ExpectedTypedValue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import utils.TestFileCreator;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import static api.steps.constructorForm2.ObjectApi.createObject;
import static api.steps.constructorForm2.PivotInstanceSteps.getPivotInstanceId;
import static api.steps.constructorForm2.dictionary.DictionarySteps.addElement;
import static data.enums.ConstructorFormEnvironmentIds.getStringValue;
import static data.enums.loadTestFiles.DocumentValueProviderCF.getDocumentValueCF;
import static helpers.constructorForm.ModelHelper.DEFAULT_ATTRIBUTES;
import static helpers.constructorForm.ModelHelper.setupTestDictionaryWithoutCleanup;
import static helpers.constructorForm.ObjectType.DICTIONARY;
import static helpers.constructorForm.ObjectType.FORM_REPORT;
import static steps.AssertionService.*;
import static steps.ConstructorFormSteps.*;
import static utils.FileUtils.readStringFromFile;
import static utils.JsonUtils.checkFixJsonResponseFromServer;
import static utils.constructorFormUtils.AttributeUtils.*;

@ServiceUser
public class ConstructorFormTests {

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
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Получить список объектов платформы Конструктор форм")
    @Description("Проверить, что возвращается список объектов платформы Конструктор форм")
    public void checkGetListObjectPlatform() {
        Response response = getListObjectPlatform(200);
        validateResponseSchema(response, "getAllObjectPlatform.json");
    }

/*    @ParameterizedTest(name = "Заполнение факта {0}")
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
    }*/

/*    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("FileStorage")
    @Component("Скачивание файла")
    @AllureId("21847")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Скачать файл с расширение .pdf")
    @Description("Проверить, что файл с расширением .pdf скачивается")
    public void checkDownloadFileWithExtensionPdf() {
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH, "test.pdf");
        Response response = getDownloadPdf(200);
        fileDownloadManager.downloadAndValidateFile(response);
    }*/


    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @AllureId("21616")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить в ячейку справочника тестовые данные с разными типовыми значениями")
    @Description("Проверить, что в ячейку справочника добавляются заполненные тестовые данные с разными типами данных")
    //@MethodSource("dataProvider")
    @Test
    void testAddDataInIndicatorWithSave() {
        List<TestElementData> testData = List.of(
                new TestElementData(1, "Тестовый элемент", 1)
        );
        FormSetupResult result = setupTestDictionaryWithoutCleanup(DICTIONARY,
                testData,
                DEFAULT_ATTRIBUTES,
                LONG_TEXT,
                INTEGER,
                LONG,
                REAL_NUMBER,
                DATE,
                BOOLEAN,
                JSON,
                GUID);

        int dictionaryId = result.getDictionaryId();

        addElement(dictionaryId, result.getDictionaryModel(), 200);

        String instanceId = getPivotInstanceId(String.valueOf(dictionaryId));

        List<ColumnData> payload = List.of(
                columnData(3, "Тестовый длинный текст"),
                columnData(4, 1212),
                columnData(5, 1234L),
                columnData(6, 23.0),
                columnData(7, "2026-04-29T00:00:00Z"),
                columnData(8, true),
                columnData(9, Map.of("description", "test")),
                columnData(10, "b271c56e-2a0c-46a6-8a3c-68ce72026303")
        );

        Response response = addFillFact(payload, instanceId, 200);

        verifyTypedValues("Проверить все типы данных", response, List.of(
                new ExpectedTypedValue("Тестовый длинный текст", "Clob"),
                new ExpectedTypedValue(1212, "Integer"),
                new ExpectedTypedValue(1234L, "Long"),
                new ExpectedTypedValue(23.0, "Double"),
                new ExpectedTypedValue("2026-04-29T00:00:00Z", "Date"),
                new ExpectedTypedValue(true, "Boolean"),
                new ExpectedTypedValue(Map.of("description", "test"), "JSON"),
                new ExpectedTypedValue("b271c56e-2a0c-46a6-8a3c-68ce72026303", "UUID")
        ));

        savePivotChanges(instanceId, 200);
    }

    private ColumnData columnData(int column, Object value) {
        return new ColumnData()
                .setColumn(column)
                .setRowsDataIndices(List.of(0))
                .setData(List.of(value));
    }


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
        SuccessObjectDto object = createObject(FORM_REPORT);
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
    @AllureId("20751")
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчета")
    @Component("Фильтр выпадающих списков")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Базовая JSON-схема")
    @Description("Проверить, что для базовой JSON-схемы возвращается успешный результат")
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
    @DisplayName("JSON-схема отчёта")
    @Description("Проверить, что для JSON-схемы отчёта возвращается успешный результат")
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
    @DisplayName("JSON-схема запроса с составными фильтрами")
    @Description("Проверить, что для составных фильтров возвращается корректная JSON-схема")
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
    @DisplayName("JSON-схема изменённого отчёта")
    @Description("Проверить, что для изменённого отчёта возвращается корректная JSON-схема")
    void checkValidationSchemaChangeReportTest() {
        ValidateSchema validateSchema = getSchemaValidate("VALIDATE_SCHEMA_CHANGE_REPORT", 200);
        checkResponseStatusAndValidSchema(validateSchema, "Ok", true);
    }

    @Test
    void testCreateFile() throws Exception {
        File file = TestFileCreator.createFile(
                "договор",
                TestFileCreator.FileType.PDF,
                5
        );

        System.out.println("Создан файл: " + file.getAbsolutePath());
        System.out.println("Имя: " + file.getName());
        System.out.println("Размер: " + (file.length() / (1024 * 1024)) + " MB");

        file.delete();
    }

    @Test
    @AllureId("20812")
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчета")
    @Component("Составные фильтры")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Получить параметры модели формы")
    @Description("Проверить успешное получение параметров модели формы")
    void getModelParametrsTest() {
        Response response = sendCreateModel(200);
        checkTypedValueParameterRegression(response);
    }
}
