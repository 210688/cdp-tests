import api.steps.constructorForm2.FormRegistry;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.DeleteObjectFromCreate;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.FormSetupResult;
import models.constructorForm.ReportSetupResult;
import models.constructorForm.SourceResponse;
import models.constructorForm.SuccessObjectDto;
import models.constructorForm.objectForm.ServerModelResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import static api.steps.constructorForm2.ObjectApi.createObject;
import static helpers.constructorForm.ModelHelper.*;
import static helpers.constructorForm.ObjectType.*;
import static steps.AssertionService.*;
import static steps.ConstructorFormSteps.*;
import static steps.ShablonObjectSteps.saveModelForm;
import static utils.constructorFormUtils.AttributeUtils.BOOLEAN;
import static utils.constructorFormUtils.AttributeUtils.FILE;

@DeleteObjectFromCreate
@ServiceUser
public class DictionaryConstructorFormTests {


/*    @Test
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
        SuccessObjectDto dto = createObject(DICTIONARY);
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
        BackendErrorResponse error = addElement(dictionaryId, invalidData, 200);
        checkErrorMessage(error, "value too long for type character varying(4000)");
    }*/

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения формы")
    @Component("Добавление отчета и кнопки")
    @AllureId("21610")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить отчет и кнопку в форму")
    @Description("Проверить, что в форму добавляется кнопка сохранить и данные из тестового справочника")
    void checkAddButtonAndElementInForm(FormRegistry registry) {
        SuccessObjectDto dto = createObject(FORM);
        int formId = dto.getId();
        registry.register(formId);
        String code = dto.getCode();
        int objectVersion = dto.getObjectVersion();

        SuccessObjectDto updatedDto = saveModelForm(
                String.valueOf(formId),
                code,
                String.valueOf(objectVersion),
                200
        );
        int newObjectVersion = updatedDto.getObjectVersion();

        addButtonAndElementsToForm(
                String.valueOf(formId),
                code,
                String.valueOf(newObjectVersion),
                200
        );
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения формы")
    @AllureId("21608")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить источники")
    @Description("Проверить, что к форме добавлены новые источники данных (отчет и справочник)")
    void addSource(FormRegistry formRegistry) {
        SuccessObjectDto createdForm = createObject(FORM);
        int formId = createdForm.getId();
        formRegistry.register(formId);

        SourceResponse objectVersionIdDefault = new SourceResponse()
                .setCardSourceId(null)
                .setOptions(null)
                .setObjectVersion(0);

        SourceResponse savedObjectVersion = saveModelFormGetObjectVersionId(String.valueOf(formId), objectVersionIdDefault, 200);
        int actualVersion = savedObjectVersion.getObjectVersion();

        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
        int dictionaryId = result.getDictionaryId();
        ReportSetupResult persistentReport = setupTestReportWithCleanup(formRegistry, FORM_REPORT, dictionaryId);
        int reportId = persistentReport.getReportId();

        saveModelFormAddFromDictionaryAndReport(
                String.valueOf(formId),
                String.valueOf(dictionaryId),
                String.valueOf(reportId),
                String.valueOf(actualVersion),
                200
        );
        ServerModelResponse listResponse = getListObjectForm(String.valueOf(formId), 200);
        checkObjectsExistWithNames(listResponse,
                "Справочник для добавления на форму",
                "Отчёт для добавления на форму",
                2);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("История изменений/Добавление атрибута")
    @AllureId("31829")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить атрибуты 'FILE' и 'BOOLEAN' в тестовый справочник")
    @Description("Проверить, что атрибуты 'FILE' и 'BOOLEAN' добавлены в тестовый справочник")
    void addFileAndBulletAttributes(FormRegistry formRegistry) {
        FormSetupResult result = setupTestDictionaryWithCleanup(
                formRegistry,
                DICTIONARY,
                DEFAULT_ATTRIBUTES,
                FILE,
                BOOLEAN);
        int dictionaryId = result.getDictionaryId();
        Response response = getStructurDictionary(dictionaryId, 200);
        checkAddFileAttributeFromDictionary(response, 20, "Файл", "FILE");
        checkAddBooleanAttributeFromDictionary(response, 21, "Логический флаг", "BOOLEAN");
    }
}


