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
import static steps.ShablonObjectSteps.*;
import static utils.RandomUtils.generateRandomString;
import static utils.constructorFormUtils.AttributeUtils.BOOLEAN;
import static utils.constructorFormUtils.AttributeUtils.FILE;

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

        FormSetupResult mainDictionary = setupTestDictionaryWithoutCleanup(DICTIONARY);
        int mainDictionaryId = mainDictionary.getDictionaryId();
        addElementToDictionary(String.valueOf(mainDictionaryId), mainDictionary.getDictionaryModel(), 200);

        FormSetupResult linkedDictionary = setupTestDictionaryWithoutCleanup(DICTIONARY);
        int linkedDictionaryId = linkedDictionary.getDictionaryId();
        addElementToDictionary(String.valueOf(linkedDictionaryId), linkedDictionary.getDictionaryModel(), 200);
        createObjectIndicator(String.valueOf(indicatorId), String.valueOf(mainDictionaryId), String.valueOf(linkedDictionaryId), 200);

    }
}