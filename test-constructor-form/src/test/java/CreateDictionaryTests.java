import api.steps.constructorForm2.FormRegistry;
import helpers.constructorForm.DataFactory;
import helpers.junit.annotations.*;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.ErrorResponseDto;
import models.constructorForm.FormSetupResult;
import models.constructorForm.SuccessObjectDto;
import models.constructorForm.TestElementData;
import models.constructorForm.attributes.ExpectedAttribute;
import models.constructorForm.update.ObjectFormResponse;
import models.dictionary.DictionaryModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.FileDownloadManager;

import java.util.List;

import static api.steps.constructorForm2.BaseSteps.deleteObjects;
import static api.steps.constructorForm2.DictionaryAsserts.*;
import static api.steps.constructorForm2.DictionaryRowsSteps.deleteRowsByPivot;
import static api.steps.constructorForm2.ObjectApi.createObject;
import static api.steps.constructorForm2.PivotInstanceSteps.getPivotInstanceId;
import static api.steps.constructorForm2.dictionary.DictionaryAssertions.checkAttributesAddedToDictionary;
import static api.steps.constructorForm2.dictionary.DictionarySteps.*;
import static helpers.constructorForm.ModelHelper.DEFAULT_ATTRIBUTES;
import static helpers.constructorForm.ModelHelperr.setupTestDictionaryWithCleanup;
import static helpers.constructorForm.ModelHelperr.setupTestDictionaryWithoutCleanup;
import static helpers.constructorForm.ObjectType.DICTIONARY;
import static helpers.filestore.FileStoreHelper.clearTempDirectory;
import static java.lang.System.getProperty;
import static java.nio.file.Paths.get;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.apache.http.HttpStatus.SC_OK;
import static steps.AssertionService.checkCutRows;
import static steps.ConstructorFormSteps.*;
import static steps.ShablonObjectSteps.createModelDictionaryFromAttribute;
import static utils.RandomUtils.generateEnglishStringMixed;


@ServiceUser
@DeleteObjectFromCreate
public class CreateDictionaryTests {
    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "filesForTemp").toString();
    private static final String result = generateEnglishStringMixed(201);

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("История изменений / Добавление атрибута")
    @AllureId("32680")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать справочник")
    @Description("Проверить, что создается справочник с тестовыми данными")
    void checkCreateDictionaryTest() {
        SuccessObjectDto createdDto = createObject(DICTIONARY, d -> d
                .setObjectType("Dictionary")
                .setCode("dictionary_autotest")
                .setName("Справочник в рамках автотеста")
                .setAuthor("autotest")
                .setParentId(2729)
        );
        int createDictionaryId = createdDto.getId();

        try {
            checkDictionaryCreated(
                    createdDto,
                    "dictionary_autotest",
                    "Справочник в рамках автотеста",
                    2729,
                    "autotest");

        } finally {
            deleteObjects(List.of(createDictionaryId));
        }
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("История изменений / Добавление атрибута")
    @AllureId("32681")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать справочник превышающий разрешенное количество символов в имени")
    @Description("Проверить, что справочник не создается, если превышен лимит символов на создание в количестве 201 символа")
    void checkLimitSymbolCreateDictionary() {
        ErrorResponseDto errorDto = createObject(DICTIONARY, d -> d
                        .setObjectType("Dictionary")
                        .setCode("dictionary_autotest")
                        .setName(result)
                        .setAuthor("autotest")
                        .setParentId(2729),
                SC_INTERNAL_SERVER_ERROR //TODO скорее всего на 400 поменять статус код
        );
        verifyDictionaryNameValidationError(errorDto, "value too long for type character varying(200)");
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("История изменений / Добавление атрибута")
    @AllureId("21759")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить строки в справочник")
    @Description("Проверить, что в справочник добавляются строки")
    void checkCreateElementsDictionaryTest(FormRegistry formRegistry) {
        FormSetupResult setup = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
        int dictionaryId = setup.getDictionaryId();
        DictionaryModel model = setup.getDictionaryModel();

        addElement(dictionaryId, model);
        DictionaryModel initialElements = getElements(dictionaryId);

        checkDictionaryContents(initialElements, List.of(
                        "Тестовый элемент для проверки заполнения 1",
                        "Тестовый элемент для проверки заполнения 2"
                ), 2
        );
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("История изменений / Добавление атрибута")
    @AllureId("32684")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить и удалить элементы тестового справочника")
    @Description("Проверить, добавления и последующее удаление элементов в тестовом справочнике")
    void checkCreateAndCheckDeleteElementDictionaryTest(FormRegistry formRegistry) {
        FormSetupResult setup = setupTestDictionaryWithoutCleanup(DICTIONARY);
        int dictionaryId = setup.getDictionaryId();
        DictionaryModel model = setup.getDictionaryModel();

        addElement(dictionaryId, model);
        String pivotInstanceGuid = getPivotInstanceId(String.valueOf(dictionaryId));
        deleteRowsByPivot(pivotInstanceGuid, new int[]{0});
        savePivotChanges(pivotInstanceGuid, 200);
        checkFirstElementDeleted(
                dictionaryId,
                SC_OK,
                "Тестовый элемент для проверки заполнения 1",
                "Тестовый элемент для проверки заполнения 2"
        );
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчета")
    @Component("Строки")
    @Action("Переместить строку")
    @Modules("Переместить строку")
    @AllureId("20783")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Вставить строку на ее порядковое место")
    @Description("Проверить вставку строки на свое порядковое место")
    void checkAddLineToPositionInDictionary(FormRegistry formRegistry) {
        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getDictionaryModel();

        addElement(dictionaryId, model, 200);
        DictionaryModel initialElements = getElements(dictionaryId, 200);
        checkDictionaryContents(initialElements, List.of("Тестовый элемент для проверки заполнения 1",
                "Тестовый элемент для проверки заполнения 2"), 2);

        String pivotInstanceGuid = getPivotInstanceId(String.valueOf(dictionaryId));
        copyDictionaryRows(pivotInstanceGuid, new int[]{0}, 200);
        pasteDictionaryRows(pivotInstanceGuid, 0, 200);
        savePivotChanges(pivotInstanceGuid, 200);

        DictionaryModel elementsAfterCopy = getElements(dictionaryId, 200);
        checkDictionaryContents(elementsAfterCopy, List.of(
                        "Тестовый элемент для проверки заполнения 1",
                        "Тестовый элемент для проверки заполнения 1",
                        "Тестовый элемент для проверки заполнения 2"),
                3);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчёта")
    @Component("Строки")
    @Modules("Вырезать / Вставить строку")
    @AllureId("20766")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Вырезать строку из справочника")
    @Description("Проверить, что вырезается строка с текстом из справочника")
    void checkCutRowsDictionaryTest(FormRegistry formRegistry) {
        List<TestElementData> customElements = List.of(
                new TestElementData(
                        1,
                        "Тестовый элемент для проверки вырезания строки",
                        1)
        );
        FormSetupResult result = setupTestDictionaryWithCleanup(
                formRegistry,
                DICTIONARY,
                customElements,
                DEFAULT_ATTRIBUTES
        );
        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getDictionaryModel();
        addElement(dictionaryId, model, 200);

        String pivotInstanceGuid = getPivotInstanceId(String.valueOf(dictionaryId));
        Response response = cutRowsInDictionary(pivotInstanceGuid, new int[]{0}, 200);
        checkCutRows(response);
    }


    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("История изменений / Добавление атрибута")
    @AllureId("21758")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить столбцы/строки в справочник")
    @Description("Проверить, что добавляются столбцы и строки в справочник, а также есть записи этих изменений")
    void checkAddAttributesInDictionaryTest(FormRegistry formRegistry) {
        SuccessObjectDto dto = createObject(DICTIONARY);
        int dictionaryId = dto.getId();
        formRegistry.register(dictionaryId);
        String code = dto.getCode();
        Response response = createModelDictionaryFromAttribute(String.valueOf(dictionaryId), code, 200);
        checkAttributesAddedToDictionary(response, dictionaryId,
                List.of(
                        new ExpectedAttribute("AUTHOR", 20, "Файл", "FileLink", "Custom")
                )
        );
        checkAttributesAddedToDictionary(
                response,
                dictionaryId,
                List.of(
                        new ExpectedAttribute("FILE", 20, "Файл", "FileLink", "Custom"),
                        new ExpectedAttribute("BOOLEAN", 21, "Логический флаг", "Boolean", "Custom")
                )
        );
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Обновление")
    @AllureId("21615")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать файл обновления")
    @Description("Проверить, что создается корректный файл обновления содержащий данные")
    void checkCreateUpdateFile(FormRegistry formRegistry) {
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH);
        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getDictionaryModel();

        addElement(dictionaryId, model, 200);
        DictionaryModel listElementDictionary = getElements(dictionaryId, 200);
        checkDictionaryContents(listElementDictionary, List.of(
                        "Тестовый элемент для проверки заполнения 1",
                        "Тестовый элемент для проверки заполнения 2"),
                2);
        ObjectFormResponse dto = DataFactory.defaultMainDto(dictionaryId)
                .name("dataUpdate")
                .description("Файл обновления с данными")
                .build();
        Response response = createUpdate(dto, 200);
        fileDownloadManager.downloadAndValidateFile(response, "dataUpdate.3vu", ".3vu");
        clearTempDirectory(TEMP_PATH);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Обновление")
    @AllureId("32350")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создание файла обновления без содержимого")
    @Description("Проверить, что файл обновления создается корректно и не содержит элементов")
    void checkCreateUpdateNotData(FormRegistry formRegistry) {
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH);
        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getDictionaryModel();

        addElement(dictionaryId, model, 200);
        DictionaryModel listElementDictionary = getElements(dictionaryId, 200);
        checkDictionaryContents(listElementDictionary, List.of(
                        "Тестовый элемент для проверки заполнения 1",
                        "Тестовый элемент для проверки заполнения 2"),
                2);
        ObjectFormResponse dto = DataFactory.defaultMainDto(dictionaryId)
                .name("updateNotData")
                .build();
        Response response = createUpdate(dto, 200);
        fileDownloadManager.downloadAndValidateFile(response, "updateNotData.3vu", ".3vu");
        clearTempDirectory(TEMP_PATH);
    }
}
