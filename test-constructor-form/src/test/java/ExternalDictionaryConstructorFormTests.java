import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static data.enums.ConstructorFormEnvironmentIds.getId;
import static data.enums.loadTestFiles.DocumentValueProviderCF.getDocumentValueCF;
import static steps.ConstructorFormSteps.addConnectionAndSaveDictionary;
import static utils.AssertionUtils.JsonAssertions.checkJsonEquality;
import static utils.FileUtils.readStringFromFile;

public class ExternalDictionaryConstructorFormTests {

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Добавить соединение и сохранение справочника")
    @AllureId("20787")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить элементы в тестовый справочник")
    @Description("Проверить добавление соединения и сохранения справочника")
    void checkAddConnectionAndSaveExternalDictionary() throws IOException {
        Integer id = getId("CONNECTION_DICTIONARY");
        String dictionaryId = String.valueOf(id);
        String expectedResponse = readStringFromFile(getDocumentValueCF("CONNECTION_RESPONSE"));
        Response response = addConnectionAndSaveDictionary(dictionaryId, 200);
        checkJsonEquality("Проверить, что во внешний справочник добавляется соединение",
                expectedResponse,
                response);
    }
}

