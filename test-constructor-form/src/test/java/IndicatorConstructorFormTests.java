import api.steps.constructor_form.FormRegistry;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.DeleteObjectFromCreate;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.*;
import models.constructorForm.indicator.ColumnData;
import models.constructorForm.objectForm.ServerModelResponse;
import models.dictionary.DictionaryModel;
import models.dictionary.Element;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static api.steps.constructor_form.ObjectSteps.createObject;
import static helpers.constructorForm.ModelHelper.*;
import static helpers.constructorForm.ObjectFactory.ObjectType.*;
import static java.lang.String.valueOf;
import static steps.AssertionService.*;
import static steps.ConstructorFormSteps.*;
import static steps.ShablonObjectSteps.*;
import static utils.RandomUtils.generateRandomString;
import static utils.constructorFormUtils.AttributeUtils.BOOLEAN;
import static utils.constructorFormUtils.AttributeUtils.FILE;
import static utils.constructorFormUtils.DictionaryHelper.getPivotInstanceIdFormCF;

@DeleteObjectFromCreate
public class IndicatorConstructorFormTests {

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения показателя")
    @AllureId("21614")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить элементы и факты в показатель")
    @Description("Проверить, что выводит информацию о справочнике, а также сохраняет данные")
    void addElementsAndFactsInIndicator(FormRegistry formRegistry) {
        ObjectDto objectDto = createObject(INDICATOR);
        int indicatorId = objectDto.getId();

        FormSetupResult mainDictionary = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
        int mainDictionaryId = mainDictionary.getDictionaryId();
        addElementToDictionary(valueOf(mainDictionaryId), mainDictionary.getDictionaryModel(), 200);

        FormSetupResult linkedDictionary = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
        int linkedDictionaryId = linkedDictionary.getDictionaryId();
        addElementToDictionary(valueOf(linkedDictionaryId), linkedDictionary.getDictionaryModel(), 200);

        Response response = createObjectIndicator(valueOf(indicatorId), valueOf(mainDictionaryId), valueOf(linkedDictionaryId), 200);
        verifyVirtualTableAndIndicatorDictionaries(response, 7, 6, 1);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения показателя")
    @AllureId("31835")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить в ячейку показателя тестовые данные с типом строка")
    @Description("Проверить, что в ячейку показателя добавляются заполненные тестовые данные с типом строка")
    void addStringDataInCellsIndicator(FormRegistry formRegistry) {
        List<TestElementData> linkedDict = List.of(
                new TestElementData(1, "Тестовый элемент для проверки добавления строк", 1),
                new TestElementData(2, "Тестовый элемент для проверки добавления чисел", 2),
                new TestElementData(3, "Тестовый элемент для проверки добавления вещественных чисел", 3),
                new TestElementData(4, "Тестовый элемент для проверки добавления даты", 4),
                new TestElementData(5, "Тестовый элемент для проверки добавления логического флага", 5),
                new TestElementData(6, "Тестовый элемент для проверки добавления длинного текста", 6)
        );

        List<TestElementData> mainDict = List.of(
                new TestElementData(1, "Тестовый элемент", 1)
        );

        ObjectDto objectDto = createObject(INDICATOR);
        int indicatorId = objectDto.getId();

        FormSetupResult mainDictionary = setupTestDictionaryWithoutCleanup(DICTIONARY, mainDict, DEFAULT_ATTRIBUTES);
        int mainDictionaryId = mainDictionary.getDictionaryId();
        addElementToDictionary(valueOf(mainDictionaryId), mainDictionary.getDictionaryModel(), 200);

        FormSetupResult linkedDictionary = setupTestDictionaryWithoutCleanup(DICTIONARY, linkedDict, DEFAULT_ATTRIBUTES);
        int linkedDictionaryId = linkedDictionary.getDictionaryId();
        addElementToDictionary(valueOf(linkedDictionaryId), linkedDictionary.getDictionaryModel(), 200);

        createObjectIndicator(valueOf(indicatorId), valueOf(mainDictionaryId), valueOf(linkedDictionaryId), 200);
        String pivotInstanceGuid = getPivotInstanceIdFormCF(String.valueOf(indicatorId), 200);
        List<ColumnData> payload = List.of(
                new ColumnData()
                        .setColumn(1)
                        .setRowsDataIndices(List.of(0))
                        .setData(List.of("Строка")),

                new ColumnData()
                        .setColumn(2)
                        .setRowsDataIndices(List.of(0))
                        .setData(List.of(12345)),

                new ColumnData()
                        .setColumn(3)
                        .setRowsDataIndices(List.of(0))
                        .setData(List.of(43435)),

                new ColumnData()
                        .setColumn(4)
                        .setRowsDataIndices(List.of(0))
                        .setData(List.of("2025-12-02")),

                new ColumnData()
                        .setColumn(5)
                        .setRowsDataIndices(List.of(0))
                        .setData(List.of(true)),

                new ColumnData()
                        .setColumn(6)
                        .setRowsDataIndices(List.of(0))
                        .setData(List.of("Длинный текст"))
        );
        Response response = addFillFact(payload, pivotInstanceGuid, 200);
        savePivotChanges(pivotInstanceGuid, 200);
        verifyDataTypes("Проверить заполнение ячейки показателя типом данных строка", response, "Элемент", "string");
    }
}