import helpers.junit.annotations.Layer;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import static api.steps.constructorForm2.PivotInstanceSteps.getPivotInstanceId;
import static api.steps.constructorForm2.PivotInstanceSteps.verifyInstanceIdIsValidUuid;
import static java.lang.String.valueOf;

@ServiceUser
public class CalendarFromConstructorFormTests {

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Обновление")
    @AllureId("21635")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Изменить календарный справочник")
    @Description("Проверить, что доступно изменение календарного справочника")
    void CalendarFormShouldBeEditable() {
        String pivotInstanceGuid = getPivotInstanceId(valueOf(7932));
        verifyInstanceIdIsValidUuid(pivotInstanceGuid);

        System.out.println(pivotInstanceGuid);

    }

}
