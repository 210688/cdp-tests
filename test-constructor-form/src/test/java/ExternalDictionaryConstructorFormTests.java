import api.steps.constructorForm2.FormRegistry;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.DeleteObjectFromCreate;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.SuccessObjectDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.testBase.ConstructorFormTestBase;

import static api.steps.constructorForm2.ObjectApi.createObject;
import static helpers.constructorForm.ObjectType.EXTERNAL_DICTIONARY;
import static steps.ConstructorFormSteps.addConnectionAndSaveDictionary;

@DeleteObjectFromCreate()
@ServiceUser
public class ExternalDictionaryConstructorFormTests extends ConstructorFormTestBase {

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("Добавить соединение и сохранение справочника")
    @AllureId("20787")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить элементы в тестовый справочник")
    @Description("Проверить успешное добавление связей и сохранение справочника")
    void checkAddConnectionAndSaveExternalDictionary(FormRegistry formRegistry) {
        SuccessObjectDto dto = createObject(EXTERNAL_DICTIONARY);
        int dictionaryId = dto.getId();
        formRegistry.register(dictionaryId);
        String code = dto.getCode();
        Response response = addConnectionAndSaveDictionary(String.valueOf(dictionaryId), code, 200);
    }
}


