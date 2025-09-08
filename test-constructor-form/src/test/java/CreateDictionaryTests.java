import api.steps.constructor_form.FormRegistry;
import helpers.constructorForm.ModelHelper;
import helpers.junit.annotations.DeleteObjectFromCreate;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import models.dictionary.DictionaryModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.util.List;

import static helpers.constructorForm.ModelHelper.setupTestDictionaryWithCleanup;
import static steps.AssertionService.checkDictionaryContents;
import static steps.ConstructorFormSteps.addElementToDictionary;
import static steps.ConstructorFormSteps.getDictionaryElements;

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
        checkDictionaryContents(listElementDictionary, List.of("Тестовый элемент для проверки заполнения 1", "Тестовый элемент для проверки заполнения 2"), 2);
    }
}