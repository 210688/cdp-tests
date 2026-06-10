import api.steps.constructorForm2.FormRegistry;
import helpers.constructorForm.DataFactory;
import helpers.constructorForm.ModelHelper;
import helpers.junit.annotations.*;
import helpers.junit.annotations.cdp_2.ServiceUser;
import helpers.junit.annotations.cdp_2.UseTestFiles;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.ErrorResponseDto;
import models.constructorForm.FormSetupResult;
import models.constructorForm.SuccessObjectDto;
import models.constructorForm.TestElementData;
import models.constructorForm.update.ObjectFormResponse;
import models.dictionary.DictionaryModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.download.FileDownloadManager;
import utils.testBase.ConstructorFormTestBase;

import java.util.List;

import static api.steps.constructorForm2.BaseSteps.deleteObjects;
import static api.steps.constructorForm2.DictionaryAsserts.*;
import static api.steps.constructorForm2.DictionaryRowsSteps.deleteRowsByPivot;
import static api.steps.constructorForm2.ObjectApi.createObject;
import static api.steps.constructorForm2.ObjectDeletionSteps.deleteOneAndVerify;
import static api.steps.constructorForm2.PivotInstanceSteps.getPivotInstanceId;
import static api.steps.constructorForm2.dictionary.DictionarySteps.*;
import static helpers.constructorForm.ModelHelper.DEFAULT_ATTRIBUTES;
import static helpers.constructorForm.ObjectType.DICTIONARY;
import static helpers.filestore.FileStoreHelper.clearTempDirectory;
import static java.lang.System.getProperty;
import static java.nio.file.Paths.get;
import static org.apache.http.HttpStatus.SC_OK;
import static steps.AssertionService.*;
import static steps.ConstructorFormSteps.*;
import static steps.ShablonObjectSteps.createModelDictionaryFromAttribute;
import static utils.RandomUtils.generateEnglishStringMixed;


@DeleteObjectFromCreate
@ServiceUser
@UseTestFiles
@Epic("SMART")
@Feature("LCS")
public class CreateDictionaryTests extends ConstructorFormTestBase {
    private static final String nameDictionary = generateEnglishStringMixed(201);
    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "filesForTemp").toString();

    @Test
    @Story("Изменения справочника")
    @Component("История изменений/Добавление атрибута")
    @AllureId("32680")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать справочник")
    @Description("Проверить, что справочник успешно создается")
    void checkCreateDictionaryTest() {
        SuccessObjectDto createdDto = createObject(DICTIONARY, d -> d
                .setAuthor("autotest")
                .setParentId(folderId)
        );

        int createDictionaryId = createdDto.getId();

        try {
            checkDictionaryCreated(
                    createdDto,
                    DICTIONARY,
                    createdDto.getCode(),
                    DICTIONARY.getName(),
                    folderId,
                    "autotest"
            );
        } finally {
            deleteObjects(List.of(createDictionaryId));
        }
    }

    @Test
    @Story("Изменения справочника")
    @Component("История изменений/Добавление атрибута")
    @AllureId("34162")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Удалить ранее созданный справочник")
    @Description("Проверить, что справочник успешно удаляется")
    void checkDeleteDictionaryTest() {

        SuccessObjectDto createdDto = createObject(DICTIONARY, d -> d
                .setObjectType("Dictionary")
                .setCode("dictionary_delete_autotest")
                .setName("Справочник для удаления")
                .setAuthor("autotest")
                .setParentId(folderId)
        );

        deleteOneAndVerify(createdDto.getId());
    }

    @Test
    @Comment(description = "[PROD] При создании справочника с name > 200 символов API возвращает HTML 500 вместо JSON ошибки",
            issue = "https://itpm.mos.ru/browse/CDP-2685")
    @Story("Изменения справочника")
    @Component("История изменений/Добавление атрибута")
    @AllureId("32681")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать справочник превышающий 200 символов в имени")
    @Description("Проверить, что справочник не создан, если превышен лимит символов в имени в количестве 201 символа")
    void checkLimitSymbolCreateDictionary() {
        ErrorResponseDto errorDto = createObject(DICTIONARY, d -> d
                        .setObjectType("Dictionary")
                        .setCode("dictionary_autotest")
                        .setName(nameDictionary)
                        .setAuthor("autotest")
                        .setParentId(folderId),
                500
        );
        verifyDictionaryNameValidationError(errorDto, "value too long for type character varying(200)");
    }

    @Test
    @Story("Изменения справочника")
    @Component("История изменений/Добавление атрибута")
    @AllureId("21759")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить строки в справочник")
    @Description("Проверить, что в справочник добавляются строки")
    void checkCreateElementsDictionaryTest(FormRegistry formRegistry) {
        FormSetupResult setup = ModelHelper.dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .create();
        int dictionaryId = setup.getDictionaryId();
        DictionaryModel model = setup.getModel();

        addElement(dictionaryId, model);
        DictionaryModel initialElements = getElements(dictionaryId);

        checkDictionaryContents(initialElements, List.of(
                        "Тестовый элемент для проверки заполнения 1",
                        "Тестовый элемент для проверки заполнения 2"
                ), 2
        );
    }

    @Test
    @Story("Изменения справочника")
    @Component("История изменений/Добавление атрибута")
    @AllureId("32684")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить и удалить элементы тестового справочника")
    @Description("Проверить, добавления и последующее удаление элементов в тестовом справочнике")
    void checkCreateAndCheckDeleteElementDictionaryTest(FormRegistry formRegistry) {
        FormSetupResult setup = ModelHelper.dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .create();

        int dictionaryId = setup.getDictionaryId();
        DictionaryModel model = setup.getModel();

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
    @Story("Изменения отчёта")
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
        FormSetupResult setup = ModelHelper.dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .create();

        int dictionaryId = setup.getDictionaryId();
        DictionaryModel model = setup.getModel();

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

        FormSetupResult result = ModelHelper.dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .withElements(customElements)
                .withAttributes(DEFAULT_ATTRIBUTES)
                .create();

        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getModel();

        addElement(dictionaryId, model, 200);

        String pivotInstanceGuid = getPivotInstanceId(String.valueOf(dictionaryId));
        Response response = cutRowsInDictionary(pivotInstanceGuid, new int[]{0}, 200);
        checkCutRows(response);
    }

    @Test
    @Story("Изменения справочника")
    @Component("История изменений/Добавление атрибута")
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
        checkAddFileAttributeFromDictionary(response, 20, "Файл", "FILE");
        checkAddBooleanAttributeFromDictionary(response, 21, "Булев тип", "BOOLEAN");
    }

    @Test
    @Story("Обновление")
    @AllureId("21615")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать файл обновления с данными формы")
    @Description("Проверить создание файла обновления со справочником")
    void checkCreateUpdateFile(FormRegistry formRegistry) {
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH);
        FormSetupResult result = ModelHelper.dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .create();

        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getModel();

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

        fileDownloadManager.downloadAndValidate(response, ".3vu");

        clearTempDirectory(TEMP_PATH);
    }

    @Test
    @Story("Обновление")
    @AllureId("32350")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать пустой файл обновления")
    @Description("Проверить, что создается пустой файл обновления без элементов")
    void checkCreateUpdateNotData(FormRegistry formRegistry) {
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH);
        FormSetupResult result = ModelHelper.dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .create();

        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getModel();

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
        fileDownloadManager.downloadAndValidate(response, ".3vu");
        clearTempDirectory(TEMP_PATH);
    }
}
