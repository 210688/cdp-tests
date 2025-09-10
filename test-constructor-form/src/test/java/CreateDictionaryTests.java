import api.steps.constructor_form.FormRegistry;
import helpers.constructorForm.ModelHelper;
import helpers.junit.annotations.*;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.ObjectDto;
import models.dictionary.DictionaryModel;
import models.dictionary.Element;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static api.steps.constructor_form.ObjectSteps.createObject;
import static helpers.constructorForm.ModelHelper.setupTestDictionaryWithCleanup;
import static helpers.constructorForm.ModelHelper.setupTestDictionaryWithoutCleanup;
import static helpers.constructorForm.ObjectFactory.ObjectType.DICTIONARY;
import static steps.AssertionService.checkDictionaryContents;
import static steps.AssertionService.checkFileAttribute;
import static steps.ConstructorFormSteps.*;
import static steps.ShablonObjectSteps.createModelDictionaryFromAttribute;
import static steps.ShablonObjectSteps.saveModelDictionary;
import static utils.constructorFormUtils.DictionaryHelper.getPivotInstanceIdFormCF;

@DeleteObjectFromCreate
public class CreateDictionaryTests {

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменение справочника")
    @AllureId("21759")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить строки в справочник")
    @Description("Проверить, что в справочник добавляются строки")
    void checkCreateAndDeleteElementDictionaryTest(FormRegistry formRegistry) {
        ModelHelper.DictionarySetupResult result = setupTestDictionaryWithCleanup(formRegistry);
        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getDictionaryModel();
        addElementToDictionary(String.valueOf(dictionaryId), model, 200);
        DictionaryModel listElementDictionary = getDictionaryElements(String.valueOf(dictionaryId), 200);
        checkDictionaryContents(listElementDictionary, List.of("Тестовый элемент для проверки заполнения 1",
                "Тестовый элемент для проверки заполнения 2"), 2);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменение справочника")
    @AllureId("28449")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить и удалить элементы тестового справочника")
    @Description("Проверить, добавления и последующее удаление элементов в тестовом справочнике")
    void checkCreateAndCheckDeleteElementDictionaryTest(FormRegistry formRegistry) {
        ModelHelper.DictionarySetupResult result = setupTestDictionaryWithCleanup(formRegistry);
        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getDictionaryModel();
        addElementToDictionary(String.valueOf(dictionaryId), model, 200);
        deleteElementInDictionary(String.valueOf(dictionaryId), 200);
        DictionaryModel listElementDictionary = getDictionaryElements(String.valueOf(dictionaryId), 200);
        checkDictionaryContents(listElementDictionary, List.of(), 0);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Action("Переместить строку")
    @Story("Изменения отчета")
    @Component("Строки")
    @Modules("Переместить строку")
    @AllureId("20783")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Вставить строку на ее порядковое место")
    @Description("Проверить вставку строки на свое порядковое место")
    void checkAddLineToPositionInDictionary(FormRegistry formRegistry) {
        ModelHelper.DictionarySetupResult result = setupTestDictionaryWithCleanup(formRegistry);
        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getDictionaryModel();

        addElementToDictionary(String.valueOf(dictionaryId), model, 200);
        DictionaryModel initialElements = getDictionaryElements(String.valueOf(dictionaryId), 200);
        checkDictionaryContents(initialElements, List.of("Тестовый элемент для проверки заполнения 1",
                "Тестовый элемент для проверки заполнения 2"), 2);
        String pivotInstanceGuid = getPivotInstanceIdFormCF(String.valueOf(dictionaryId), 200);
        copyDictionaryRows(pivotInstanceGuid, new int[]{0}, 200);
        pasteDictionaryRows(pivotInstanceGuid, 0, 200);
        savePivotChanges(pivotInstanceGuid, 200);
        DictionaryModel elementsAfterCopy = getDictionaryElements(String.valueOf(dictionaryId), 200);
        checkDictionaryContents(elementsAfterCopy, List.of(
                "Тестовый элемент для проверки заполнения 1",
                "Тестовый элемент для проверки заполнения 1",
                "Тестовый элемент для проверки заполнения 2"),
                3);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Action("Переместить строку")
    @Story("Изменение отчёта")
    @Component("Строки")
    @Modules("Переместить строку")
    @AllureId("20766")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Вырезать строку")
    @Description("Проверить, что вырезается строка")
    void checkCutRowsDictionaryTest(FormRegistry formRegistry) {
        ModelHelper.DictionarySetupResult result = setupTestDictionaryWithoutCleanup();
        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getDictionaryModel();

        addElementToDictionary(String.valueOf(dictionaryId), model, 200);
        DictionaryModel initialElements = getDictionaryElements(String.valueOf(dictionaryId), 200);
        checkDictionaryContents(initialElements, List.of("Тестовый элемент для проверки заполнения 1",
                "Тестовый элемент для проверки заполнения 2"), 2);
        String pivotInstanceGuid = getPivotInstanceIdFormCF(String.valueOf(dictionaryId), 200);
        cutRowsInDictionary(pivotInstanceGuid, new int[]{0}, 200);
        savePivotChanges(pivotInstanceGuid, 200);
        DictionaryModel elementsAfterCuts = getDictionaryElements(String.valueOf(dictionaryId), 200);
        checkDictionaryContents(elementsAfterCuts, List.of("Тестовый элемент для проверки заполнения 2"), 1);

    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменение справочника")
    @AllureId("21758")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить новый атрибуты файл в тестовый справочник")
    @Description("Проверить, что новый атрибут файл добавляется в тестовый справочник")
    void checkAddAttributesInDictionaryTest(FormRegistry formRegistry) {
        ObjectDto dto = createObject(DICTIONARY);
        int dictionaryId = dto.getId();
        formRegistry.register(dictionaryId);
        String code = dto.getCode();
        Response response = createModelDictionaryFromAttribute(String.valueOf(dictionaryId), code, 200);
        checkFileAttribute(response);
    }

}