import api.steps.constructor_form.FormRegistry;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.DeleteObjectFromCreate;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.ExternalDictionarySetupResult;
import models.constructorForm.FormSetupResult;
import models.constructorForm.ObjectDto;
import models.constructorForm.ObjectExternalDicitonary.ExternalDictionaryDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static api.steps.constructor_form.ObjectSteps.createObject;
import static data.enums.loadTestFiles.DocumentValueProviderCF.getDocumentValueCF;
import static helpers.constructorForm.ModelHelper.*;
import static helpers.constructorForm.ObjectFactory.ObjectType.DICTIONARY;
import static helpers.constructorForm.ObjectFactory.ObjectType.EXTERNAL_DICTIONARY;
import static io.qameta.allure.Allure.step;
import static steps.AssertionService.checkDictionaryStructure;
import static steps.AssertionService.checkMainExternalDictionaryFields;
import static steps.ConstructorFormSteps.addConnectionAndSaveDictionary;
import static steps.ConstructorFormSteps.getInfoExternalDictionary;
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
    @Epic("SMART")
    @Feature("LCS")
    @Story("Права и доступы")
    @Component("Проверка доступа к справочнику")
    @AllureId("20874")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Запросить параметры внешнего справочника")
    @Description("Проверить, что запрос выводит информацию о внешнем справочнике")
    void checkCreateExternalDictionaryId(FormRegistry formRegistry) {
        ExternalDictionarySetupResult result = setupTestExternalDictionaryWithCleanup(formRegistry, EXTERNAL_DICTIONARY);
        int externalDictionaryId = result.externalDictionaryId();
        ExternalDictionaryDTO listResponse = getInfoExternalDictionary(externalDictionaryId, 200);
        checkMainExternalDictionaryFields(listResponse,
                "внешний справочник созданный в рамках автотестов",
                "ExternalDictionaryFromAutotest",
                "ExternalDictionary");
        checkDictionaryStructure(listResponse,
                "внешний справочник созданный в рамках автотестов",
                "ExternalDictionaryFromAutotest",
                "ExternalDictionary");
    }
}


