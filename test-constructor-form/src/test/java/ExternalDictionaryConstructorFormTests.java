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

import java.util.List;

import static api.steps.constructorForm2.BaseSteps.deleteObjects;
import static api.steps.constructorForm2.DictionaryAsserts.checkDictionaryCreated;
import static api.steps.constructorForm2.ObjectApi.createObject;
import static helpers.constructorForm.ObjectType.DICTIONARY;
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
        SuccessObjectDto createdDto = createObject(EXTERNAL_DICTIONARY, d -> d
                .setAuthor("autotest")
                .setParentId(folderId)
        );

        int dictionaryId = createdDto.getId();
        formRegistry.register(dictionaryId);

        String code = createdDto.getCode();
        Response response = addConnectionAndSaveDictionary(String.valueOf(dictionaryId), code, 200);

        checkDictionaryCreated(
                createdDto,
                EXTERNAL_DICTIONARY,
                createdDto.getCode(),
                EXTERNAL_DICTIONARY.getName(),
                folderId,
                "autotest"
        );
    }
}


