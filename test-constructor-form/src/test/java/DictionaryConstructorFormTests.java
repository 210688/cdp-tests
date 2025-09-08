import api.steps.constructor_form.FormRegistry;
import helpers.constructorForm.ModelHelper;
import helpers.junit.annotations.*;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.BackendErrorResponse;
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
import static helpers.constructorForm.ObjectFactory.ObjectType.DICTIONARY;
import static helpers.constructorForm.ObjectFactory.ObjectType.FORM;
import static steps.AssertionService.*;
import static steps.ConstructorFormSteps.*;
import static steps.ShablonObjectSteps.*;
import static utils.RandomUtils.generateRandomString;
import static utils.constructorFormUtils.DictionaryHelper.getPivotInstanceIdFormCF;

@DeleteObjectFromCreate()
public class DictionaryConstructorFormTests {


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
        ObjectDto dto = createObject(DICTIONARY);
        int dictionaryId = dto.getId();
        formRegistry.register(dictionaryId);
        String code = dto.getCode();
        saveModelDictionary(String.valueOf(dictionaryId), code, 200);

        Element element1 = new Element(Arrays.asList(1, "Тестовый элемент для проверки заполнения 1", 1));
        Element element2 = new Element(Arrays.asList(2, "Тестовый элемент для проверки заполнения 2", 2));

        DictionaryModel dictionaryElementData = new DictionaryModel(
                Arrays.asList("ID", "NAME", "ORD"),
                Arrays.asList(element1, element2)
        );

        addElementToDictionary(String.valueOf(dictionaryId), dictionaryElementData, 200);
        deleteElementInDictionary(String.valueOf(dictionaryId), 200);
        DictionaryModel listElementDictionary = getDictionaryElements(String.valueOf(dictionaryId), 200);
        checkDictionaryContents(listElementDictionary, List.of(), 0);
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
        ObjectDto dto = createObject(DICTIONARY);
        int dictionaryId = dto.getId();
        //formRegistry.register(dictionaryId);
        String code = dto.getCode();
        saveModelDictionary(String.valueOf(dictionaryId), code, 200);

        Element testElement1 = new Element(Arrays.asList(1, "Тестовый элемент 1", 1));
        Element testElement2 = new Element(Arrays.asList(2, "Тестовый элемент 2", 2));

        DictionaryModel dictionaryElementData = new DictionaryModel(
                Arrays.asList("ID", "NAME", "ORD"),
                Arrays.asList(testElement1, testElement2)
        );

        addElementToDictionary(String.valueOf(dictionaryId), dictionaryElementData, 200);
        DictionaryModel listElementDictionary = getDictionaryElements(String.valueOf(dictionaryId), 200);
        checkDictionaryContents(listElementDictionary, List.of("Тестовый элемент 1", "Тестовый элемент 2"), 2);
        String pivotInstanceGuid = getPivotInstanceIdFormCF(String.valueOf(dictionaryId), 200);
        cutRowsInDictionary(pivotInstanceGuid, new int[]{2}, 200);
        //savePivotAfterChanges(pivotInstanceGuid, 200);
        //DictionaryModel listElementDictionary = getElementDictionary(String.valueOf(dictionaryId), 200);

    }


    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменение справочника")
    @AllureId("21761")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить предельное кол-во символов в справочник")
    @Description("Проверить, что при добавлении в справочник предельного кол-во символов(4001) выдает ошибку")
    void checkAddCharacterLimitInDictionary(FormRegistry formRegistry) {
        ObjectDto dto = createObject(DICTIONARY);
        int dictionaryId = dto.getId();
        formRegistry.register(dictionaryId);
        String code = dto.getCode();
        saveModelDictionary(
                String.valueOf(dictionaryId),
                code,
                200
        );

        Element element1 = new Element(Arrays.asList(1, generateRandomString(4001), 1));
        DictionaryModel invalidData = new DictionaryModel(
                Arrays.asList("ID", "NAME", "ORD"),
                List.of(element1)
        );
        BackendErrorResponse error = addElementToDictionary(String.valueOf(dictionaryId), invalidData, 500);
        checkErrorMessage(error, "value too long for type character varying(4000)");
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменение формы")
    @AllureId("21610")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить отчет и кнопку")
    @Description("Проверить, что в форму добавляется кнопка сохранить и данные из тестового справочника")
    void checkAddButtonAndElementInForm(FormRegistry formRegistry) {
        ObjectDto dto = createObject(FORM);
        int formId = dto.getId();
        //formRegistry.register(formId);
        String code = dto.getCode();
        int objectVersion = dto.getObjectVersion();
        saveModelForm(
                String.valueOf(formId),
                code,
                String.valueOf(objectVersion),
                200
        );
        System.out.println(objectVersion);
        addButtonAndElementsToForm(
                String.valueOf(formId),
                code,
                String.valueOf(objectVersion),
                200
        );
        System.out.println(objectVersion);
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
        ObjectDto dictionary = createObject(DICTIONARY);
        int dictionaryId = dictionary.getId();
        formRegistry.register(dictionaryId);
        String dictionaryCode = dictionary.getCode();

        saveModelDictionary(String.valueOf(dictionaryId), dictionaryCode, 200);

        Element testElement = new Element(Arrays.asList(1, "Тестовый элемент для копирования", 1));
        DictionaryModel dictionaryData = new DictionaryModel(
                Arrays.asList("ID", "NAME", "ORD"),
                List.of(testElement)
        );

        addElementToDictionary(String.valueOf(dictionaryId), dictionaryData, 200);
        DictionaryModel initialElements = getDictionaryElements(String.valueOf(dictionaryId), 200);
        checkDictionaryContents(initialElements, List.of("Тестовый элемент для копирования"), 1);

        String pivotInstanceGuid = getPivotInstanceIdFormCF(String.valueOf(dictionaryId), 200);
        copyDictionaryRows(pivotInstanceGuid, new int[]{0}, 200);
        pasteDictionaryRows(pivotInstanceGuid, 0, 200);
        savePivotChanges(pivotInstanceGuid, 200);

        DictionaryModel elementsAfterCopy = getDictionaryElements(String.valueOf(dictionaryId), 200);
        checkDictionaryContents(elementsAfterCopy,
                List.of("Тестовый элемент для копирования", "Тестовый элемент для копирования"), 2);
    }
}