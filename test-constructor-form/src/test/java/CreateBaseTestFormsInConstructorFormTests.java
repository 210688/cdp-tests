import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import models.constructorForm.SuccessObjectDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.testBase.ConstructorFormTestBase;


@Epic("SMART")
@Feature("LCS")
@Story("Создать объекты")
@Owner("Soldatov")
@ServiceUser
public class CreateBaseTestFormsInConstructorFormTests extends ConstructorFormTestBase {

    @Test
    @AllureId("20835")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("lcs")})
    @DisplayName("Создать форму справочника в папке")
    @Description("Проверить, что создается форма справочника в папке")
    public void checkCreateDictionary() {
        SuccessObjectDto dictionaryCreationData = new SuccessObjectDto()
                .setCode("New_Auto_Dictionary")
                .setName("Справочник для автотестов")
                .setObjectType("Dictionary")
                .setParentId(folderId);
        SuccessObjectDto actualDictionaryData = constructorFormSteps.createDictionary(dictionaryCreationData);
        lcs.checkCreateDictionary(actualDictionaryData, folderId);
    }

    @Test
    @AllureId("20858")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать форму календарного справочника в папке")
    @Description("Проверить, что создается форма календарного справочника в папке")
    public void checkCreateCalendarDictionary() {
        SuccessObjectDto calendarDictionaryCreationData = new SuccessObjectDto()
                .setCode("New_Auto_Calendar")
                .setName("Календарный справочник из автотеста")
                .setObjectType("Calendar")
                .setParentId(folderId);
        SuccessObjectDto actualCalendarDictionaryData = constructorFormSteps.createCalendarDictionary(calendarDictionaryCreationData);
        lcs.checkCreateCalendarDictionary(actualCalendarDictionaryData, folderId);
    }

    @Test
    @AllureId("20820")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать форму внешнего справочника в папке")
    @Description("Проверить, что создается форма внешнего справочника в папке")
    public void checkCreateExternalDictionary() {
        SuccessObjectDto externalDictionaryCreationData = new SuccessObjectDto()
                .setCode("New_Auto_ExternalDictionary")
                .setName("Внешний справочник для автотеста")
                .setObjectType("ExternalDictionary")
                .setParentId(folderId);
        SuccessObjectDto actualExternalDictionaryData = constructorFormSteps.createExternalDictionary(externalDictionaryCreationData);
        lcs.checkCreateExternalDictionary(actualExternalDictionaryData, folderId);
    }

    @Test
    @AllureId("20804")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать форму в папке")
    @Description("Проверить, что создается форма в папке")
    public void checkCreateForm() {
        SuccessObjectDto formCreationData = new SuccessObjectDto()
                .setCode("New_Auto_Form")
                .setName("Форма для автотестов")
                .setObjectType("ClientCard")
                .setParentId(folderId);
        SuccessObjectDto actualFormData = constructorFormSteps.createForm(formCreationData);
        lcs.checkCreateForm(actualFormData, folderId);
    }

    @Test
    @AllureId("20832")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать форму отчета в папке")
    @Description("Проверить, что создается форма отчёта в папке")
    public void checkCreateReport() {
        SuccessObjectDto reportCreationData = new SuccessObjectDto()
                .setCode("New_Auto_Pivot")
                .setName("Отчет из автотеста")
                .setObjectType("Pivot")
                .setParentId(folderId);
        SuccessObjectDto actualReportData = constructorFormSteps.createReport(reportCreationData);
        lcs.checkCreateReport(actualReportData, folderId);
    }

    @Test
    @AllureId("20834")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать форму показателя в папке")
    @Description("Проверить, что создается форма показателя в папке")
    public void  checkCreateIndicator() {
        SuccessObjectDto indicatorData = new SuccessObjectDto()
                .setCode("New_Auto_Indicator")
                .setName("Показатель из автотеста")
                .setObjectType("Indicator")
                .setParentId(folderId);
        SuccessObjectDto actualIndicatorData = constructorFormSteps.createIndicatorForm(indicatorData);
        lcs.checkCreateIndicatorForm(actualIndicatorData, folderId);
    }

    @Test
    @AllureId("20821")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать форму методики расчета в папке")
    @Description("Проверить, что создается форма методики расчета в папке")
    public void  checkCreateCalculationMethod() {
        SuccessObjectDto calculationMethodData = new SuccessObjectDto()
                .setCode("New_Auto_CalculationMethod")
                .setName("методика расчета для автотеста")
                .setObjectType("CalculationMethod")
                .setParentId(folderId);
        SuccessObjectDto actualCalculationMethodData = constructorFormSteps.createCalculationMethod(calculationMethodData);
        lcs.checkCreateCalculationMethodForm(actualCalculationMethodData, folderId);
    }

    @Test
    @AllureId("27785")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать форму ресурсов в папке")
    @Description("Проверить, что создается форма ресурсов в папке")
    public void  checkCreateResource() {
        SuccessObjectDto resourceData = new SuccessObjectDto()
                .setCode("New_Auto_Resource")
                .setName("Форма ресурсов для автотеста")
                .setObjectType("Resource")
                .setParentId(folderId);
        SuccessObjectDto actualResourceData = constructorFormSteps.createResourceForm(resourceData);
        lcs.checkCreateResourceForm(actualResourceData, folderId);
    }

    @Test
    @AllureId("20844")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать новое соединение с источником в папке")
    @Description("Проверить, что создается новое соединение с источником в папке")
    public void  checkCreateSourceConnection() {
        SuccessObjectDto sourceConnectionData = new SuccessObjectDto()
                .setCode("New_Auto_Connection")
                .setName("Новое соединение с источником для автотеста")
                .setObjectType("Connection")
                .setParentId(folderId);
        SuccessObjectDto actualSourceConnectionDataData = constructorFormSteps.createSourceConnectionForm(sourceConnectionData);
        lcs.checkCreateSourceConnectionForm(actualSourceConnectionDataData, folderId);
    }

    @Test
    @AllureId("27786")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать уведомления в папке")
    @Description("Проверить, что создаются уведомления в папке")
    public void  checkCreateEventflow() {
        SuccessObjectDto eventflowData = new SuccessObjectDto()
                .setCode("New_Auto_Eventflow")
                .setName("Новые уведомления для автотеста")
                .setObjectType("Eventflow")
                .setParentId(folderId);
        SuccessObjectDto actualEventflowData = constructorFormSteps.createEventflow(eventflowData);
        lcs.checkCreateEventflow(actualEventflowData, folderId);
    }

    @Test
    @AllureId("27799")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать Граф в папке")
    @Description("Проверить, что создается граф в папке")
    public void  checkCreateGraph() {
        SuccessObjectDto graphData = new SuccessObjectDto()
                .setCode("New_Auto_Graph")
                .setName("Новый граф для автотеста")
                .setObjectType("Graph")
                .setParentId(folderId);
        SuccessObjectDto actualEventflowData = constructorFormSteps.createGraph(graphData);
        lcs.checkCreateGraph(actualEventflowData, folderId);
    }
}