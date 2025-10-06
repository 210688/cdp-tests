import api.steps.constructor_form.FormRegistry;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.DeleteObjectFromCreate;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import models.constructorForm.*;
import models.dictionary.DictionaryModel;
import models.dictionary.Element;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static api.steps.constructor_form.ObjectSteps.createObject;
import static helpers.constructorForm.ModelHelper.setupTestDictionaryWithoutCleanup;
import static helpers.constructorForm.ModelHelper.setupTestReportWithoutCleanup;
import static helpers.constructorForm.ObjectFactory.ObjectType.*;
import static steps.AssertionService.checkErrorMessage;
import static steps.ConstructorFormSteps.*;
import static steps.ShablonObjectSteps.createModelDictionary;
import static steps.ShablonObjectSteps.saveModelForm;
import static utils.RandomUtils.generateRandomString;

@DeleteObjectFromCreate
public class DictionaryConstructorFormTests {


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
    @Story("Изменения формы")
    @Component("Добавление отчета и кнопки")
    @AllureId("21610")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить отчет и кнопку")
    @Description("Проверить, что в форму добавляется кнопка сохранить и данные из тестового справочника")
    void checkAddButtonAndElementInForm() {
        ObjectDto dto = createObject(FORM);
        int formId = dto.getId();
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
        ObjectDto createdForm = createObject(FORM);
        int formId = createdForm.getId();

        SourceResponse objectVersionIdDefault = new SourceResponse()
                .setCardSourceId(null)
                .setOptions(null)
                .setObjectVersion(0);

        SourceResponse savedObjectVersion = saveModelFormGetObjectVersionId(String.valueOf(formId), objectVersionIdDefault, 200);
        int actualVersion = savedObjectVersion.getObjectVersion();
        System.out.println(actualVersion);

        FormSetupResult result = setupTestDictionaryWithoutCleanup(DICTIONARY);
        int dictionaryId = result.getDictionaryId();
        ReportSetupResult persistentReport = setupTestReportWithoutCleanup(FORM_REPORT, dictionaryId);
        int reportId = persistentReport.getReportId();

        saveModelFormAddFromDictionaryAndReport(
                String.valueOf(formId),
                String.valueOf(dictionaryId),
                String.valueOf(reportId),
                String.valueOf(actualVersion),
                200
        );
    }
}

/*    public static void saveModelFormAddFromDictionaryAndReport(String formId, String dictId, String reportId, String objectVersion, int httpStatusCode) {
        step("Сохранить изменение модели с добавленным справочником и отчетом ", () -> {
            try {
                String url = ADD_SOURCE_TO_FORM.getUrlWithValue(formId);
                String template = readStringFromFile(getDocumentValueCF("MODEL_FORM_ADD_SOURCE"));
                String filledJson = template
                        .replace("{{dictId}}", dictId)
                        .replace("{{reportId}}", reportId)
                        .replace("{{objectVersion}}", objectVersion);*/
