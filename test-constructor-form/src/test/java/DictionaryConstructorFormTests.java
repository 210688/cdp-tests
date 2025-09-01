import api.steps.constructor_form.FormRegistry;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.DeleteObjectFromCreate;
import helpers.junit.annotations.Layer;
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
    @AllureId("21759")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить строки в справочник")
    @Description("Проверить, что в справочник добавляются строки")
    void checkCreateAndDeleteElementDictionaryTest(FormRegistry formRegistry) {

        ObjectDto dto = createObject(DICTIONARY);
        int dictionaryId = dto.getId();
        formRegistry.register(dictionaryId);
        String code = dto.getCode();
        saveModelDictionary(String.valueOf(dictionaryId), code, 200);

        Element element1 = new Element(Arrays.asList(1, "Тестовый элемент 1", 1));
        Element element2 = new Element(Arrays.asList(2, "Тестовый элемент 2", 2));

        DictionaryModel dictionaryElementData = new DictionaryModel(
                Arrays.asList("ID", "NAME", "ORD"),
                Arrays.asList(element1, element2)
        );
        addElementInDictionaryAutotest(String.valueOf(dictionaryId), dictionaryElementData, 200);
        DictionaryModel listElementDictionary = getElementDictionary(String.valueOf(dictionaryId), 200);
        checkDictionarySizeAndContents(listElementDictionary, List.of("Тестовый элемент 1", "Тестовый элемент 2"), 2);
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

        addElementInDictionaryAutotest(String.valueOf(dictionaryId), dictionaryElementData, 200);
        deleteElementInDictionary(String.valueOf(dictionaryId), 200);
        DictionaryModel listElementDictionary = getElementDictionary(String.valueOf(dictionaryId), 200);
        checkDictionarySizeAndContents(listElementDictionary, List.of(), 0);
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
    @Story("Изменение отчёта")
    @Component("Строки")
    @AllureId("20766")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Вырезать строку в таблице  в тестовом справочника")
    @Description("Проверить, что вырезается строка в таблице в тестовом справочнике")
    void checkCutRowsDictionaryTest(FormRegistry formRegistry) {
        ObjectDto dto = createObject(DICTIONARY);
        int dictionaryId = dto.getId();
        //formRegistry.register(dictionaryId);
        String code = dto.getCode();
        saveModelDictionary(String.valueOf(dictionaryId), code, 200);

        Element element1 = new Element(Arrays.asList(1, "Тестовый элемент 1", 1));
        Element element2 = new Element(Arrays.asList(2, "Тестовый элемент 2", 2));
        Element element3 = new Element(Arrays.asList(3, "Тестовый элемент 3", 3));
        Element element4 = new Element(Arrays.asList(4, "Тестовый элемент 4", 4));

        DictionaryModel dictionaryElementData = new DictionaryModel(
                Arrays.asList("ID", "NAME", "ORD"),
                Arrays.asList(element1, element2, element3, element4)
        );

        addElementInDictionaryAutotest(String.valueOf(dictionaryId), dictionaryElementData, 200);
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
        BackendErrorResponse error = addElementInDictionaryAutotest(String.valueOf(dictionaryId), invalidData, 500);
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
}
