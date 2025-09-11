import api.steps.constructor_form.ObjectSteps;
import io.qameta.allure.*;
import models.constructorForm.ObjectDto;
import models.constructorForm.permissions.PermissionObject;
import models.constructorForm.permissions.PermissionsDtoItem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import static helpers.constructorForm.ObjectFactory.ObjectType.FORM_REPORT;
import static steps.AssertionService.checkInstanceId;
import static steps.ShablonObjectSteps.createModelReport;
import static utils.constructorFormUtils.DictionaryHelper.getPivotInstanceIdFormCF;

public class ReportConstructorFormTests {

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменение отчета")
    //@AllureId("20792")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Форма отчета со справочником")
    @Description("Проверить, что создается тестовая форма отчета с добавленным справочником")
    public void checkCreateReportForm() {
        ObjectDto object = ObjectSteps.createObject(FORM_REPORT);
        int reportId = object.getId();
        String code = object.getCode();
        createModelReport(String.valueOf(reportId), code, 200);
        String pivotInstanceGuid = getPivotInstanceIdFormCF(String.valueOf(reportId), 200);
        checkInstanceId(pivotInstanceGuid);

    }
}
