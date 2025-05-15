package ru.mos.smart.cdp.api;

import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import models.cdp.lcs.ObjectCreator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import pages.cdp.CdpMainPage;

import static api.steps.cdp.cdp.CdpMainSteps.*;
import static data.enums.FormCdpMain.*;
import static java.lang.String.valueOf;


@Epic("OASI")
@Feature("CDP")
@Story("CDPMAIN")
public class CdpMainTests {

    protected final CdpMainPage lcs = new CdpMainPage();
    @Test
    @AllureId("20584")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("main"), @Tag("positive"), @Tag("cdp")})
    @DisplayName("Получить данные формы FORM_MAIN_PAGE")
    @Description("Проверить, что в ответе приходит идентификатор и код формы FORM_MAIN_PAGE")
    void checkPivotForm() {
        ObjectCreator objectCreator = getIdFormMainPage();
        lcs
                .checkIdFormMainPage(objectCreator)
                .checkCodeForm(objectCreator, valueOf(FORM_MAIN_PAGE));
    }

    @Test
    @AllureId("20585")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("main"), @Tag("platform"), @Tag("cdp"), @Tag("positive")})
    @DisplayName("Получить данные формы FORM_OPPORTUNITIES")
    @Description("Проверить, что в ответе приходит идентификатор и код формы FORM_OPPORTUNITIES")
    void checkWorkFormOpportunities() {
        ObjectCreator objectCreatorFormOpportunities = getIdFormOpportunities();
        lcs
                .checkIdFormOpportunities(objectCreatorFormOpportunities)
                .checkCodeForm(objectCreatorFormOpportunities, valueOf(FORM_OPPORTUNITIES));
    }

    @Test
    @AllureId("20586")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("main"), @Tag("platform"), @Tag("positive"), @Tag("cdp")})
    @DisplayName("Получить данные формы FORM_REGISTER")
    @Description("Проверить, что в ответе приходит идентификатор и код формы FORM_REGISTER")
    void checkWorkFormRegister() {
        ObjectCreator objectCreatorFormRegister = getIdFormRegister();
        lcs
                .checkIdFormRegister(objectCreatorFormRegister)
                .checkCodeForm(objectCreatorFormRegister, valueOf(FORM_REGISTERS));
    }

    @Test
    @AllureId("20587")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("main"), @Tag("platform"), @Tag("positive"), @Tag("cdp")})
    @DisplayName("Получить данные формы FORM_NEWS_REGISTER")
    @Description("Проверить, что в ответе приходит идентификатор и код формы FORM_NEWS_REGISTER")
    void checkWorkFormNews() {
        ObjectCreator objectCreatorFormNewsRegister = getIdFormNewsRegister();
        lcs
                .checkIdFormNews(objectCreatorFormNewsRegister)
                .checkCodeForm(objectCreatorFormNewsRegister, valueOf(FORM_NEWS_REGISTER));
    }
}
