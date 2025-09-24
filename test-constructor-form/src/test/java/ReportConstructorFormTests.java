import api.steps.constructor_form.FormRegistry;
import api.steps.constructor_form.ObjectSteps;
import helpers.constructorForm.ModelHelper;
import helpers.constructorForm.ModelHelper.ReportSetupResult;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import models.constructorForm.ObjectDto;
import models.constructorForm.permissions.PermissionObject;
import models.constructorForm.permissions.PermissionsDtoItem;
import models.dictionary.DictionaryModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.util.List;

import static api.steps.constructor_form.ObjectSteps.createObject;
import static helpers.constructorForm.ModelHelper.setupTestDictionaryWithCleanup;
import static helpers.constructorForm.ModelHelper.setupTestDictionaryWithoutCleanup;
import static helpers.constructorForm.ObjectFactory.ObjectType.DICTIONARY;
import static helpers.constructorForm.ObjectFactory.ObjectType.FORM_REPORT;
import static steps.AssertionService.checkDictionaryContents;
import static steps.AssertionService.checkInstanceId;
import static steps.ConstructorFormSteps.*;
import static steps.ShablonObjectSteps.createModelReport;
import static utils.constructorFormUtils.DictionaryHelper.getPivotInstanceIdFormCF;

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
    public void checkCreateReportForm() {
        ModelHelper.FormSetupResult result = setupTestDictionaryWithoutCleanup(DICTIONARY);
        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getDictionaryModel();
        addElementToDictionary(String.valueOf(dictionaryId), model, 200);
        ReportSetupResult persistentReport = ModelHelper.setupTestReportWithoutCleanup(FORM_REPORT, dictionaryId);
        int reportId = persistentReport.getReportId();
        String code = persistentReport.getReportCode();

        createModelReport(String.valueOf(reportId), String.valueOf(code), dictionaryId,  200);
        String pivotInstanceGuid = getPivotInstanceIdFormCF(String.valueOf(reportId), 200);
        checkInstanceId(pivotInstanceGuid);

        //deleteElementInDictionary(String.valueOf(dictionaryId), 200);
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
    void checkAddElementReportFormTest() {
        ObjectDto object = createObject(FORM_REPORT);
        int reportId = object.getId();
        String code = object.getCode();
        createModelReport(String.valueOf(reportId), code, 200, 200);
        String pivotInstanceGuid = getPivotInstanceIdFormCF(String.valueOf(reportId), 200);
    }
}
