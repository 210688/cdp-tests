import api.steps.constructor_form.FormRegistry;
import helpers.junit.annotations.DeleteObjectFromCreate;
import helpers.junit.annotations.Layer;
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
import steps.FilterService;
import steps.ShablonObjectSteps;

import java.util.List;

import static helpers.constructorForm.ModelHelper.*;
import static helpers.constructorForm.ObjectFactory.ObjectType.*;
import static io.qameta.allure.Allure.step;
import static java.lang.String.valueOf;
import static steps.AssertionService.*;
import static steps.ConstructorFormSteps.*;
import static steps.FilterService.createModelReportFromFilter;
import static steps.ReportSteps.addFiltersAnd;
import static steps.ShablonObjectSteps.createModelReport;
import static steps.ShablonObjectSteps.createModelReportFromFilter;
import static utils.constructorFormUtils.DictionaryHelper.getPivotInstanceIdFormCF;

@DeleteObjectFromCreate
public class ReportConstructorFormTests {

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчета")
    @AllureId("31389")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Форма отчета со справочником")
    @Description("Проверить, что создается тестовая форма отчета с добавленным справочником")
    public void checkCreateReportForm(FormRegistry formRegistry) {
        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
        int dictionaryId = result.getDictionaryId();
        ReportSetupResult persistentReport = setupTestReportWithCleanup(formRegistry, FORM_REPORT, dictionaryId);
        int reportId = persistentReport.getReportId();
        String code = persistentReport.getReportCode();
        createModelReport(valueOf(reportId), valueOf(code), dictionaryId, 200);
        String pivotInstanceGuid = getPivotInstanceIdFormCF(valueOf(reportId), 200);
        checkInstanceId(pivotInstanceGuid);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчета")
    @AllureId("31390")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить строки в справочник добавленный в отчет")
    @Description("Проверить, что в справочник добавленный к отчету добавляются строки")
    void checkAddElementReportFormTest(FormRegistry formRegistry) {
        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getDictionaryModel();
        addElementToDictionary(valueOf(dictionaryId), model, 200);
        ReportSetupResult persistentReport = setupTestReportWithCleanup(formRegistry, FORM_REPORT, dictionaryId);
        int reportId = persistentReport.getReportId();
        getPivotInstanceIdFormCF(valueOf(reportId), 200);
        DictionaryModel listElementDictionary = getDictionaryElements(valueOf(dictionaryId), 200);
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
    @Story("Изменения отчета")
    @DisplayName("Вырезать строку из отчета")
    @Description("Проверить, что вырезается строка с текстом из справочника созданного в отчете")
    void cutRowsFromDictionaryFromReport(FormRegistry formRegistry) {
        List<TestElementData> customElements = List.of(
                new TestElementData(
                        1,
                        "Тестовый элемент для проверки вырезания строки из справочника",
                        1)
        );
        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY, customElements, DEFAULT_ATTRIBUTES);
        setupDictionaryData(result);
        ReportSetupResult persistentReport = setupTestReportWithCleanup(formRegistry, FORM_REPORT, result.getDictionaryId());
        int reportId = persistentReport.getReportId();
        String pivotInstanceGuid = getPivotInstanceIdFormCF(valueOf(reportId), 200);
        Response response = cutRowsInDictionary(pivotInstanceGuid, new int[]{0}, 200);
        checkCutRows(response);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчета")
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

        FormSetupResult result = setupTestDictionaryWithoutCleanup(DICTIONARY, customElements, DEFAULT_ATTRIBUTES);
        setupDictionaryData(result);

        String pivotInstanceGuid = getPivotInstanceIdFormCF(valueOf(result.getDictionaryId()), 200);
        deleteRowsInDictionary(pivotInstanceGuid, new int[]{1}, 200);
        Response response = savePivotChanges(pivotInstanceGuid, 200);
        checkResponseIsTrue(response);
        DictionaryModel initialElements = getDictionaryElements(valueOf(result.getDictionaryId()), 200);
        checkDictionaryContents(initialElements, List.of("Тестовый элемент для проверки удаления 1",
                "Тестовый элемент для проверки удаления 3"), 2);
    }

    private void setupDictionaryData(FormSetupResult result) {
        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getDictionaryModel();
        addElementToDictionary(valueOf(dictionaryId), model, 200);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчета")
    @AllureId("20715")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавление фильтров И")
    @Description("Проверить, что в справочник добавляется фильтр 'И' ")
    public void checkAddFiltersAnd() {
        FormSetupResult dictionary = setupTestDictionaryWithoutCleanup(DICTIONARY);
        int dictId = dictionary.getDictionaryId();
        FormSetupResult saveDictionary = setupTestDictionaryWithoutCleanup(DICTIONARY);
        int saveDictionaryId = saveDictionary.getDictionaryId();
        ReportSetupResult persistentReport = setupTestReportWithoutCleanup(FORM_REPORT, dictId);
        addFiltersAnd(dictId, saveDictionaryId, 200);
    }


    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчета")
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

        FormSetupResult mainDictionary = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY, elementFromDictionary, DEFAULT_ATTRIBUTES);
        int dictionaryId = mainDictionary.getDictionaryId();
        addElementToDictionary(valueOf(dictionaryId), mainDictionary.getDictionaryModel(), 200);
        ReportSetupResult persistentReport = setupTestReportWithCleanup(formRegistry, FORM_REPORT, dictionaryId);
        int reportId = persistentReport.getReportId();
        String code = persistentReport.getReportCode();
        ShablonObjectSteps.createModelReportFromFilter(valueOf(reportId), valueOf(code), dictionaryId, 200);
        String reportIdStr = valueOf(reportId);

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
    @Story("Изменения отчета")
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
        FormSetupResult mainDictionary = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
        int dictionaryId = mainDictionary.getDictionaryId();
        ReportSetupResult persistentReport = setupTestReportWithoutCleanup(FORM_REPORT, dictionaryId);
        int reportId = persistentReport.getReportId();
        String code = persistentReport.getReportCode();
        createModelReportFromFilter(valueOf(reportId), valueOf(code), dictionaryId, 200, customParam);
        Response response = requestFilters(valueOf(reportId), 200);
        verifyAllParameterNames(response, "Наименование", "Идентификатор");
    }
}
