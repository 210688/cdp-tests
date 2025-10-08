import api.steps.constructor_form.FormRegistry;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.DeleteObjectFromCreate;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.ExternalDictionarySetupResult;
import models.constructorForm.FormSetupResult;
import models.constructorForm.ObjectDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static api.steps.constructor_form.ObjectSteps.createObject;
import static data.enums.loadTestFiles.DocumentValueProviderCF.getDocumentValueCF;
import static helpers.constructorForm.ModelHelper.setupTestDictionaryWithCleanup;
import static helpers.constructorForm.ModelHelper.setupTestExternalDictionaryWithoutCleanup;
import static helpers.constructorForm.ObjectFactory.ObjectType.DICTIONARY;
import static helpers.constructorForm.ObjectFactory.ObjectType.EXTERNAL_DICTIONARY;
import static io.qameta.allure.Allure.step;
import static steps.ConstructorFormSteps.addConnectionAndSaveDictionary;
import static utils.FileUtils.readStringFromFile;

@DeleteObjectFromCreate()
public class ExternalDictionaryConstructorFormTests {

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("Добавить соединение и сохранение справочника")
    @AllureId("20787")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить элементы в тестовый справочник")
    @Description("Проверить добавление соединения и сохранения справочника")
    void checkAddConnectionAndSaveExternalDictionary(FormRegistry formRegistry) throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValueCF("CONNECTION_RESPONSE"));
        ObjectDto dto = createObject(EXTERNAL_DICTIONARY);
        int dictionaryId = dto.getId();
        formRegistry.register(dictionaryId);
        String code = dto.getCode();
        Response response = addConnectionAndSaveDictionary(String.valueOf(dictionaryId), code, 200);
    }

    @Test
    void checkCreateExternalDictionaryId(FormRegistry formRegistry) {
        ExternalDictionarySetupResult result = setupTestExternalDictionaryWithoutCleanup(EXTERNAL_DICTIONARY);
        int externalDictionaryId = result.getExternalDictionaryId();
        System.out.println(externalDictionaryId);
    }



    //createExternalDictionary
}

    //FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
    //int dictionaryId = result.getDictionaryId();