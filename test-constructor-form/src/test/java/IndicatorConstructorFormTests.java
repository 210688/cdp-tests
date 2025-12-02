import api.steps.constructor_form.FormRegistry;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.DeleteObjectFromCreate;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.*;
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
import static steps.AssertionService.*;
import static steps.ConstructorFormSteps.*;
import static steps.ShablonObjectSteps.createModelDictionary;
import static steps.ShablonObjectSteps.saveModelForm;
import static utils.RandomUtils.generateRandomString;
import static utils.constructorFormUtils.AttributeUtils.BOOLEAN;
import static utils.constructorFormUtils.AttributeUtils.FILE;

@DeleteObjectFromCreate
public class IndicatorConstructorFormTests {


    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("Добавить соединение и сохранение справочника")
    @AllureId("21761")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить предельное кол-во символов в справочник")
    @Description("Проверить, что при добавлении в справочник предельного кол-во символов(4001) выдает ошибку")
    void checkAddCharacterLimitInDictionary() {
        ObjectDto dto = createObject(DICTIONARY);
        int dictionaryId = dto.getId();
        String code = dto.getCode();
        createModelDictionary(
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

        FormSetupResult mainDictionary = setupTestDictionaryWithoutCleanup(DICTIONARY);
        int mainDictionaryId = mainDictionary.getDictionaryId();
        addElementToDictionary(String.valueOf(mainDictionaryId), mainDictionary.getDictionaryModel(), 200);

        FormSetupResult linkedDictionary = setupTestDictionaryWithoutCleanup(DICTIONARY);
        int linkedDictionaryId = linkedDictionary.getDictionaryId();
        addElementToDictionary(String.valueOf(linkedDictionaryId), linkedDictionary.getDictionaryModel(), 200);

    }
}