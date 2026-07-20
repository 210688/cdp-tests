import api.steps.constructorForm2.FormRegistry;
import api.steps.constructorForm2.PivotInstanceSteps;
import helpers.constructorForm.ModelHelper;
import helpers.junit.annotations.Comment;
import helpers.junit.annotations.DeleteObjectFromCreate;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.FormSetupResult;
import models.constructorForm.ReportSetupResult;
import models.constructorForm.TestElementData;
import models.constructorForm.filter.ApplyFilterResponse;
import models.constructorForm.filter.ValueParametersItem;
import models.dictionary.DictionaryModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import steps.ShablonObjectSteps;

import java.util.List;

import static api.steps.constructorForm2.DictionaryAsserts.checkDictionaryContents;
import static api.steps.constructorForm2.ObjectSteps.deleteObjectAndVerify;
import static api.steps.constructorForm2.dictionary.DictionarySteps.addElement;
import static api.steps.constructorForm2.dictionary.DictionarySteps.getElements;
import static helpers.constructorForm.ModelHelper.DEFAULT_ATTRIBUTES;
import static helpers.constructorForm.ObjectType.DICTIONARY;
import static helpers.constructorForm.ObjectType.FORM_REPORT;
import static java.lang.String.valueOf;
import static steps.AssertionService.*;
import static steps.ConstructorFormSteps.*;
import static steps.FilterService.createModelReportFromFilter;
import static steps.ReportSteps.addFiltersAnd;
import static steps.ShablonObjectSteps.createModelReport;

@DeleteObjectFromCreate
@ServiceUser
public class ReportConstructorFormTests {

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчёта")
    @AllureId("31389")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Форма отчета со справочником")
    @Description("Проверить, что создается тестовая форма отчета с добавленным справочником")
    public void checkCreateReportForm(FormRegistry formRegistry) {

        FormSetupResult result = ModelHelper.dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .create();

        int dictionaryId = result.getDictionaryId();

        ReportSetupResult persistentReport = ModelHelper.report(FORM_REPORT)
                .registerForCleanup(formRegistry)
                .forDictionary(dictionaryId)
                .create();

        int reportId = persistentReport.getReportId();
        String code = persistentReport.getReportCode();
        createModelReport(valueOf(reportId), valueOf(code), dictionaryId, 200);
        String pivotInstanceGuid = PivotInstanceSteps.getPivotInstanceId(valueOf(reportId));
        checkInstanceId(pivotInstanceGuid);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчёта")
    @AllureId("31390")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить строки в справочник добавленный в отчет")
    @Description("Проверить, что в справочник добавленный к отчету добавляются строки")
    void checkAddElementReportFormTest(FormRegistry formRegistry) {
        FormSetupResult result = ModelHelper.dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .create();

        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getModel();

        addElement(dictionaryId, model, 200);

        ReportSetupResult persistentReport = ModelHelper.report(FORM_REPORT)
                .registerForCleanup(formRegistry)
                .forDictionary(dictionaryId)
                .create();
        int reportId = persistentReport.getReportId();
        PivotInstanceSteps.getPivotInstanceId(valueOf(reportId));
        DictionaryModel listElementDictionary = getElements(dictionaryId, 200);
        checkDictionaryContents(listElementDictionary, List.of("Тестовый элемент для проверки заполнения 1",
                "Тестовый элемент для проверки заполнения 2"), 2);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @AllureId("21552")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @Story("Изменения отчёта")
    @DisplayName("Вырезать строку из отчета")
    @Description("Проверить, что вырезается строка с текстом из справочника созданного в отчете")
    void cutRowsFromDictionaryFromReport(FormRegistry formRegistry) {
        List<TestElementData> customElements = List.of(
                new TestElementData(
                        1,
                        "Тестовый элемент для проверки вырезания строки из справочника",
                        1)
        );
        FormSetupResult result = ModelHelper.dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .withElements(customElements)
                .withAttributes(DEFAULT_ATTRIBUTES)
                .create();

        setupDictionaryData(result);

        ReportSetupResult persistentReport = ModelHelper.report(FORM_REPORT)
                .registerForCleanup(formRegistry)
                .forDictionary(result.getDictionaryId())
                .create();

        int reportId = persistentReport.getReportId();
        String pivotInstanceGuid = PivotInstanceSteps.getPivotInstanceId(valueOf(reportId));
        Response response = cutRowsInDictionary(pivotInstanceGuid, new int[]{0}, 200);
        checkCutRows(response);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчёта")
    @Layer("api")
    @AllureId("21541")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Удаление строки в отчете")
    @Description("Проверить, что удаляется строка из отчета и их количество уменьшается на 1 значение")
    void DeleteRowInReport() {
        List<TestElementData> customElements = List.of(
                new TestElementData(1, "Тестовый элемент для проверки удаления 1", 1),
                new TestElementData(2, "Тестовый элемент для проверки удаления 2", 2),
                new TestElementData(3, "Тестовый элемент для проверки удаления 3", 3)
        );

        FormSetupResult result = ModelHelper.dictionary(DICTIONARY)
                .withElements(customElements)
                .withAttributes(DEFAULT_ATTRIBUTES)
                .create();

        setupDictionaryData(result);

        String pivotInstanceGuid = PivotInstanceSteps.getPivotInstanceId(valueOf(result.getDictionaryId()));
        deleteRowsInDictionary(pivotInstanceGuid, new int[]{1}, 200);
        Response response = savePivotChanges(pivotInstanceGuid, 200);
        checkResponseIsTrue(response);
        DictionaryModel initialElements = getElements(result.getDictionaryId(), 200);
        checkDictionaryContents(initialElements, List.of("Тестовый элемент для проверки удаления 1",
                "Тестовый элемент для проверки удаления 3"), 2);
    }

    private void setupDictionaryData(FormSetupResult result) {
        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getModel();
        addElement(dictionaryId, model, 200);
    }

    @Test
    @Comment(description = "не понятно что за аттрибут 20 разбор теста")
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчёта")
    @AllureId("20715")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить фильтр «И» в справочник")
    @Description("Проверить, что фильтр «И» успешно добавляется в справочник")
    public void checkAddFiltersAnd(FormRegistry formRegistry) {

        FormSetupResult dictionary = ModelHelper.dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .create();

        int dictId = dictionary.getDictionaryId();

        FormSetupResult saveDictionary = ModelHelper.dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .create();

        int saveDictionaryId = saveDictionary.getDictionaryId();

        ReportSetupResult persistentReport = ModelHelper.report(FORM_REPORT)
                .registerForCleanup(formRegistry)
                .forDictionary(dictId)
                .create();

        addFiltersAnd(dictId, saveDictionaryId, 200);
    }


    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчёта")
    @AllureId("20746")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать фильтр для отчета")
    @Description("Проверить, что создается фильтр для отчета")
    public void CreateFilterForTheReport(FormRegistry formRegistry) {

        List<TestElementData> elementFromDictionary = List.of(
                new TestElementData(1, "Тестовый элемент", 1),
                new TestElementData(2, "Тестовый элемент", 2),
                new TestElementData(3, "фильтр", 3)
        );

        FormSetupResult mainDictionary = ModelHelper.dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .withElements(elementFromDictionary)
                .withAttributes(DEFAULT_ATTRIBUTES)
                .create();

        int dictionaryId = mainDictionary.getDictionaryId();

        addElement(dictionaryId, mainDictionary.getModel(), 200);

        ReportSetupResult persistentReport = ModelHelper.report(FORM_REPORT)
                .registerForCleanup(formRegistry)
                .forDictionary(dictionaryId)
                .create();

        int reportId = persistentReport.getReportId();
        String code = persistentReport.getReportCode();

        ShablonObjectSteps.createModelReportFromFilter(
                String.valueOf(reportId),
                String.valueOf(code),
                dictionaryId,
                200
        );

        String reportIdStr = String.valueOf(reportId);

        filterApplication(reportIdStr,
                new ApplyFilterResponse()
                        .setValueParameters(List.of(
                                new ValueParametersItem()
                                        .setId(1)
                                        .setDiscriminator("SimpleValueParameterDto")
                                        .setEmptyValuePossible(true)
                                        .setValue(List.of("фильтр"))
                        )),
                200);
        Response response = requestFilters(reportIdStr, 200);
        verifyTypedValue("Проверить, что в ответе содержится отфильтрованное значение", response,
                "фильтр",
                "String");

    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчёта")
    @AllureId("20815")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Запрос фильтров")
    @Description("Проверить, что в ответе содержатся добавленные фильтры")
    public void RequestFilters(FormRegistry formRegistry) {

        String customParam = """
            {
              "dataType": "Integer",
              "discriminator": "TypedValueParameterDto",
              "defaultValue": null,
              "value": null,
              "isMultiselect": false,
              "isEmptyValuePossible": true,
              "isDisableable": true,
              "isDisabled": false,
              "isHidden": false,
              "code": "null",
              "id": 2,
              "name": "Идентификатор"
            }
            """;

        Integer reportId = null;

        try {

            FormSetupResult mainDictionary = ModelHelper.dictionary(DICTIONARY)
                    .registerForCleanup(formRegistry)
                    .create();

            int dictionaryId = mainDictionary.getDictionaryId();

            ReportSetupResult persistentReport = ModelHelper.report(FORM_REPORT)
                    .forDictionary(dictionaryId)
                    .create();

            reportId = persistentReport.getReportId();

            String code = persistentReport.getReportCode();

            createModelReportFromFilter(
                    String.valueOf(reportId),
                    code,
                    dictionaryId,
                    200,
                    customParam
            );

            Response response = requestFilters(String.valueOf(reportId), 200);

            verifyAllParameterNames(response, "Наименование", "Идентификатор");

        } finally {
            if (reportId != null) {
                deleteObjectAndVerify(reportId);
            }
        }
    }
}
