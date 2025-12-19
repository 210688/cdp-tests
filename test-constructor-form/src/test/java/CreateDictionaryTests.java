//import api.steps.constructor_form.FormRegistry;
//import helpers.constructorForm.DataFactory;
//import helpers.constructorForm.FormHelper;
//import helpers.constructorForm.ObjectFactory;
//import helpers.junit.annotations.*;
//import io.qameta.allure.*;
//import io.restassured.response.Response;
//import models.builders.FormBuilder;
//import models.constructorForm.*;
//import models.constructorForm.update.ObjectFormResponse;
//import models.dictionary.DictionaryModel;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Tag;
//import org.junit.jupiter.api.Tags;
//import org.junit.jupiter.api.Test;
//import utils.FileDownloadManager;
//
//import java.util.List;
//
//import static helpers.constructorForm.FormHelper.getInstance;
//import static helpers.constructorForm.ModelHelper.*;
//import static helpers.constructorForm.ObjectFactory.ObjectType.*;
//import static helpers.constructorForm.ObjectFactory.ObjectType.DICTIONARY;
//import static helpers.filestore.FileStoreHelper.clearTempDirectory;
//import static io.qameta.allure.Allure.step;
//import static java.lang.String.valueOf;
//import static java.lang.System.getProperty;
//import static java.nio.file.Paths.get;
//import static models.builders.FormBuilder.create;
//import static steps.AssertionService.*;
//import static steps.ConstructorFormSteps.*;
//import static utils.constructorFormUtils.AttributeUtils.LINK;
//import static utils.constructorFormUtils.DictionaryHelper.getPivotInstanceIdFormCF;
//
//@DeleteObjectFromCreate
//public class CreateDictionaryTests {
//    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "filesForTemp").toString();
//
//    @Test
//    @Epic("SMART")
//    @Feature("LCS")
//    @Story("Изменения справочника")
//    @Component("История изменений / Добавление атрибута")
//    @AllureId("21759")
//    @Owner("Soldatov")
//    @Layer("api")
//    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
//    @DisplayName("Добавить строки в справочник")
//    @Description("Проверить, что в справочник добавляются строки")
//    void checkCreateAndDeleteElementDictionaryTest(FormRegistry formRegistry) {
//        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
//        int dictionaryId = result.getDictionaryId();
//        DictionaryModel model = result.getDictionaryModel();
//
//        addElementToDictionary(String.valueOf(dictionaryId), model, 200);
//        DictionaryModel listElementDictionary = getDictionaryElements(String.valueOf(dictionaryId), 200);
//
//        checkDictionaryContents(listElementDictionary, List.of("Тестовый элемент для проверки заполнения 1",
//                "Тестовый элемент для проверки заполнения 2"), 2);
//    }
//
//    @Test
//    @Epic("SMART")
//    @Feature("LCS")
//    @Story("Изменения справочника")
//    @Component("История изменений / Добавление атрибута")
//    @AllureId("21769")
//    @Owner("Soldatov")
//    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
//    @DisplayName("Удаление несуществующей строки")
//    @Description("Проверить, что нет возможности удалить строку, поле 'NAME' является обязательным к заполнению")
//    public void CreateFilterForTheReport(FormRegistry formRegistry) {
//        List<TestElementData> elementFromDictionary = List.of(
//                new TestElementData(1, null, 1)
//        );
//
//        FormSetupResult result = setupTestDictionaryWithoutCleanup(DICTIONARY, elementFromDictionary, DEFAULT_ATTRIBUTES);
//        int dictionaryId = result.getDictionaryId();
//        BackendErrorResponse errorDeleteFill = addElementToDictionary(valueOf(dictionaryId), result.getDictionaryModel(), 500);
//        checkErrorDeleteFillFromDictionary(errorDeleteFill, "Отсутствует значение для обязательного атрибута \"Наименование\" (NAME) в элементах -1.");
//    }
//
//    @Test
//    @Epic("SMART")
//    @Feature("LCS")
//    @Story("Изменения справочника")
//    @Component("История изменений / Добавление атрибута")
//    @AllureId("28449")
//    @Owner("Soldatov")
//    @Layer("api")
//    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
//    @DisplayName("Добавить и удалить элементы тестового справочника")
//    @Description("Проверить, добавления и последующее удаление элементов в тестовом справочнике")
//    void checkCreateAndCheckDeleteElementDictionaryTest(FormRegistry formRegistry) {
//        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
//        int dictionaryId = result.getDictionaryId();
//        DictionaryModel model = result.getDictionaryModel();
//
//        addElementToDictionary(String.valueOf(dictionaryId), model, 200);
//        deleteElementInDictionary(String.valueOf(dictionaryId), 200);
//
//        DictionaryModel listElementDictionary = getDictionaryElements(String.valueOf(dictionaryId), 200);
//        checkDictionaryContents(listElementDictionary, List.of(), 0);
//    }
//
//    @Test
//    @Epic("SMART")
//    @Feature("LCS")
//    @Story("Изменения отчета")
//    @Component("Строки")
//    @Action("Переместить строку")
//    @Modules("Переместить строку")
//    @AllureId("20783")
//    @Owner("Soldatov")
//    @Layer("api")
//    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
//    @DisplayName("Вставить строку на ее порядковое место")
//    @Description("Проверить вставку строки на свое порядковое место")
//    void checkAddLineToPositionInDictionary(FormRegistry formRegistry) {
//        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
//        int dictionaryId = result.getDictionaryId();
//        DictionaryModel model = result.getDictionaryModel();
//
//        addElementToDictionary(String.valueOf(dictionaryId), model, 200);
//        DictionaryModel initialElements = getDictionaryElements(String.valueOf(dictionaryId), 200);
//        checkDictionaryContents(initialElements, List.of("Тестовый элемент для проверки заполнения 1",
//                "Тестовый элемент для проверки заполнения 2"), 2);
//
//        String pivotInstanceGuid = getPivotInstanceIdFormCF(String.valueOf(dictionaryId), 200);
//        copyDictionaryRows(pivotInstanceGuid, new int[]{0}, 200);
//        pasteDictionaryRows(pivotInstanceGuid, 0, 200);
//        savePivotChanges(pivotInstanceGuid, 200);
//
//        DictionaryModel elementsAfterCopy = getDictionaryElements(String.valueOf(dictionaryId), 200);
//        checkDictionaryContents(elementsAfterCopy, List.of(
//                        "Тестовый элемент для проверки заполнения 1",
//                        "Тестовый элемент для проверки заполнения 1",
//                        "Тестовый элемент для проверки заполнения 2"),
//                3);
//    }
//
//    @Test
//    @Epic("SMART")
//    @Feature("LCS")
//    @Story("Изменения отчёта")
//    @Component("Строки")
//    @Modules("Вырезать / Вставить строку")
//    @AllureId("20766")
//    @Owner("Soldatov")
//    @Layer("api")
//    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
//    @DisplayName("Вырезать строку из справочника")
//    @Description("Проверить, что вырезается строка с текстом из справочника")
//    void checkCutRowsDictionaryTest(FormRegistry formRegistry) {
//        List<TestElementData> customElements = List.of(
//                new TestElementData(
//                        1,
//                        "Тестовый элемент для проверки вырезания строки",
//                        1)
//        );
//        FormSetupResult result = setupTestDictionaryWithCleanup(
//                formRegistry,
//                DICTIONARY,
//                customElements,
//                DEFAULT_ATTRIBUTES
//        );
//        int dictionaryId = result.getDictionaryId();
//        DictionaryModel model = result.getDictionaryModel();
//        addElementToDictionary(String.valueOf(dictionaryId), model, 200);
//
//        String pivotInstanceGuid = getPivotInstanceIdFormCF(String.valueOf(dictionaryId), 200);
//        Response response = cutRowsInDictionary(pivotInstanceGuid, new int[]{0}, 200);
//        checkCutRows(response);
//    }
//
//    @Test
//    @Epic("SMART")
//    @Feature("LCS")
//    @Story("Обновление")
//    @AllureId("21615")
//    @Owner("Soldatov")
//    @Layer("api")
//    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
//    @DisplayName("Создать файл обновления с данными")
//    @Description("Проверить, что создается корректный файл обновления содержащий данные")
//    void checkCreateUpdateFile(FormRegistry formRegistry) {
//        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH);
//        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
//        int dictionaryId = result.getDictionaryId();
//        DictionaryModel model = result.getDictionaryModel();
//
//        addElementToDictionary(String.valueOf(dictionaryId), model, 200);
//        DictionaryModel listElementDictionary = getDictionaryElements(String.valueOf(dictionaryId), 200);
//        checkDictionaryContents(listElementDictionary, List.of(
//                        "Тестовый элемент для проверки заполнения 1",
//                        "Тестовый элемент для проверки заполнения 2"),
//                2);
//        ObjectFormResponse dto = DataFactory.defaultMainDto(dictionaryId)
//                .name("dataUpdate")
//                .build();
//        Response response = createUpdate(dto, 200);
//        fileDownloadManager.downloadAndValidateFile(response, "dataUpdate.3vu", ".3vu");
//        clearTempDirectory(TEMP_PATH);
//    }
//
//    @Test
//    @Epic("SMART")
//    @Feature("LCS")
//    @Story("Обновление")
//    @AllureId("32350")
//    @Owner("Soldatov")
//    @Layer("api")
//    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
//    @DisplayName("Создать файл обновления")
//    @Description("Проверить, что создается корректный файл обновления")
//    void checkCreateUpdateNotData(FormRegistry formRegistry) {
//        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH);
//        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
//        int dictionaryId = result.getDictionaryId();
//        DictionaryModel model = result.getDictionaryModel();
//
//        addElementToDictionary(String.valueOf(dictionaryId), model, 200);
//        DictionaryModel listElementDictionary = getDictionaryElements(String.valueOf(dictionaryId), 200);
//        checkDictionaryContents(listElementDictionary, List.of(
//                        "Тестовый элемент для проверки заполнения 1",
//                        "Тестовый элемент для проверки заполнения 2"),
//                2);
//        ObjectFormResponse dto = DataFactory.defaultMainDto(dictionaryId)
//                .name("updateNotData")
//                .build();
//        Response response = createUpdate(dto, 200);
//        fileDownloadManager.downloadAndValidateFile(response, "updateNotData.3vu", ".3vu");
//        clearTempDirectory(TEMP_PATH);
//    }
//
//    @Test
//    @Epic("SMART")
//    @Feature("LCS")
//    @Story("Изменения справочника")
//    @AllureId("21538")
//    @Owner("Soldatov")
//    @Layer("api")
//    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
//    @DisplayName("Добавить связанные ячейки в связанный единичный справочник")
//    @Description("Проверить, что создается связанный единичный справочник при попытке связать ячейки в 2 справочниках")
//    void checkAddLinkedCellsToLinkedDictionary() {
//        FormSetupResult result = setupTestDictionaryWithoutCleanup(DICTIONARY);
//        int dictionaryId = result.getDictionaryId();
//        DictionaryModel model = result.getDictionaryModel();
//        addElementToDictionary(String.valueOf(dictionaryId), model, 200);
//        DictionaryModel listElementDictionary = getDictionaryElements(String.valueOf(dictionaryId), 200);
//        checkDictionaryContents(listElementDictionary, List.of(
//                        "Тестовый элемент для проверки заполнения 1",
//                        "Тестовый элемент для проверки заполнения 2"),
//                2);
//        FormSetupResult linkDictId = setupTestDictionaryWithoutCleanup(
//                DICTIONARY,
//                DEFAULT_ATTRIBUTES,
//                LINK(dictionaryId)
//        );
//        DictionaryModel modelLink = result.getDictionaryModel();
//        addElementToDictionary(String.valueOf(linkDictId), modelLink, 200);
//        DictionaryModel listElementDictionaryLink = getDictionaryElements(String.valueOf(linkDictId), 200);
//        checkDictionaryContents(listElementDictionaryLink, List.of(
//                        "Тестовый элемент для проверки заполнения 1",
//                        "Тестовый элемент для проверки заполнения 2"),
//                2);
//
//    }
//
//    @Test
//    @Epic("SMART")
//    @Feature("LCS")
//    @Story("Изменения справочника")
//    @AllureId("21768")
//    @Owner("Soldatov")
//    @Layer("api")
//    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
//    @DisplayName("Добавить связанные ячейки в связанный единичный справочник")
//    @Description("Проверить, что создается связанный единичный справочник при попытке связать ячейки в 2 справочниках")
//    void checkAddLinkedCellsToLinkedMoreDictionary(FormRegistry formRegistry) {
//        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
//        int dictionaryId = result.getDictionaryId();
//        DictionaryModel model = result.getDictionaryModel();
//        addElementToDictionary(String.valueOf(dictionaryId), model, 200);
//        DictionaryModel listElementDictionary = getDictionaryElements(String.valueOf(dictionaryId), 200);
//        checkDictionaryContents(listElementDictionary, List.of(
//                        "Тестовый элемент для проверки заполнения 1",
//                        "Тестовый элемент для проверки заполнения 2"),
//                2);
//        FormSetupResult linkDictId = setupTestDictionaryWithoutCleanup(
//                DICTIONARY,
//                DEFAULT_ATTRIBUTES,
//                LINK(dictionaryId)
//        );
//        DictionaryModel modelLink = result.getDictionaryModel();
//        addElementToDictionary(String.valueOf(linkDictId), modelLink, 200);
//        DictionaryModel listElementDictionaryLink = getDictionaryElements(String.valueOf(linkDictId), 200);
//        checkDictionaryContents(listElementDictionaryLink, List.of(
//                        "Тестовый элемент для проверки заполнения 1",
//                        "Тестовый элемент для проверки заполнения 2"),
//                2);
//
//    }
//
//    @Test
//    @Epic("SMART")
//    @Feature("LCS")
//    @Story("Изменения отчета")
//    @AllureId("20839")
//    @Owner("Soldatov")
//    @Layer("api")
//    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
//    @DisplayName("Получение модели справочника")
//    @Description("Проверить, что получаем модель созданного тестового справочника")
//    void checkGetModelDictionary(FormRegistry formRegistry) {
//        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
//        int dictionaryId = result.getDictionaryId();
//        DictionaryModel model = result.getDictionaryModel();
//        addElementToDictionary(String.valueOf(dictionaryId), model, 200);
//        DictModelItem[] itemsArray = new DictModelItem[]{
//                new DictModelItem()
//                        .setDiscriminator("OwnAttributeDefinitionDto")
//                        .setId(2)
//        };
//       Response response = getModelDictionary(String.valueOf(dictionaryId), itemsArray, 200);
//        verifyAttributesCount(response, "Проверить количество аттрибутов справочника", 3);
//
//    }
//}
