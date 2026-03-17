import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

@ServiceUser
public class FilterTests {

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения отчета")
    @AllureId("20815")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Запрос фильтров")
    @Description("Проверить, что в поиске отображаются отфильтрованные данные")
    void checkRequestFilters() {

    }
}
