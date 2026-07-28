import api.steps.constructorForm2.FormRegistry;
import api.steps.constructorForm2.PivotInstanceSteps;
import helpers.constructorForm.ModelHelper;
import helpers.junit.annotations.DeleteObjectFromCreate;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.FormSetupResult;
import models.constructorForm.SuccessObjectDto;
import models.constructorForm.TestElementData;
import models.constructorForm.indicator.ColumnData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.util.List;

import static api.steps.constructorForm2.ObjectApi.createObject;
import static api.steps.constructorForm2.ObjectSteps.deleteObjectAndVerify;
import static api.steps.constructorForm2.dictionary.DictionarySteps.addElement;
import static helpers.constructorForm.ModelHelper.DEFAULT_ATTRIBUTES;
import static helpers.constructorForm.ObjectType.DICTIONARY;
import static helpers.constructorForm.ObjectType.INDICATOR;
import static java.lang.String.valueOf;
import static steps.AssertionService.verifyDataTypes;
import static steps.AssertionService.verifyVirtualTableAndIndicatorDictionaries;
import static steps.ConstructorFormSteps.addFillFact;
import static steps.ConstructorFormSteps.savePivotChanges;
import static steps.ShablonObjectSteps.createObjectIndicator;

@DeleteObjectFromCreate
@ServiceUser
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

        SuccessObjectDto successObjectDto = createObject(INDICATOR);
        int indicatorId = successObjectDto.getId();

        try {

            FormSetupResult mainDictionary = ModelHelper.dictionary(DICTIONARY)
                    .registerForCleanup(formRegistry)
                    .create();

            int mainDictionaryId = mainDictionary.getDictionaryId();

            addElement(mainDictionaryId, mainDictionary.getModel(), 200);

            FormSetupResult linkedDictionary = ModelHelper.dictionary(DICTIONARY)
                    .registerForCleanup(formRegistry)
                    .create();

            int linkedDictionaryId = linkedDictionary.getDictionaryId();

            addElement(linkedDictionaryId, linkedDictionary.getModel(), 200);

            Response response = createObjectIndicator(
                    valueOf(indicatorId),
                    valueOf(mainDictionaryId),
                    valueOf(linkedDictionaryId),
                    200
            );
            verifyVirtualTableAndIndicatorDictionaries(response, 7, 6, 1);
        } finally {
            deleteObjectAndVerify(indicatorId);
        }
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения показателя")
    @AllureId("31835")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить в ячейку показателя тестовые данные с разными типовыми значениями")
    @Description("Проверить, что в ячейку показателя добавляются заполненные тестовые данные с разными типами данных")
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

        SuccessObjectDto successObjectDto = createObject(INDICATOR);
        int indicatorId = successObjectDto.getId();

        FormSetupResult mainDictionary = ModelHelper.dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .withElements(mainDict)
                .withAttributes(DEFAULT_ATTRIBUTES)
                .create();

        int mainDictionaryId = mainDictionary.getDictionaryId();

        addElement(mainDictionaryId, mainDictionary.getModel(), 200);

        FormSetupResult linkedDictionary = ModelHelper.dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .withElements(linkedDict)
                .withAttributes(DEFAULT_ATTRIBUTES)
                .create();

        int linkedDictionaryId = linkedDictionary.getDictionaryId();

        addElement(linkedDictionaryId, linkedDictionary.getModel(), 200);

        createObjectIndicator(valueOf(indicatorId), valueOf(mainDictionaryId), valueOf(linkedDictionaryId), 200);
        String pivotInstanceGuid = PivotInstanceSteps.getPivotInstanceId(String.valueOf(indicatorId));
        List<ColumnData> payload = List.of(
                new ColumnData()
                        .setColumn(1)
                        .setRowsDataIndices(List.of(0))
                        .setData(List.of("Элемент")),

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
        verifyDataTypes("Проверить заполнение ячейки показателя типом данных строка", response, "Элемент", "String");
    }
}