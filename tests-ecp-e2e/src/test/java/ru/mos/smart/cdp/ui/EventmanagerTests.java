package ru.mos.smart.cdp.ui;

import data.enums.HeaderTableCdp;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.UserParameter;
import helpers.junit.annotations.UserParameterFromVault;
import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.testBase.CdpTestBase;

import static data.enums.HeaderTableCdp.POSSIBILITIES;
import static data.enums.HeaderTableCdp.SUBSCRIPTION_DETAILS;
import static data.enums.RegistersList.SUBSCRIPTIONS_TO_EVENT_NOTIFICATIONS;
import static data.enums.Sidebar.INFORMATION;
import static data.enums.Sidebar.REGISTERS;


@Epic("OASI")
@Feature("CDP")
@Story("EVENTMANAGER")

public class EventmanagerTests extends CdpTestBase {
    @Test
    @AllureId("21203")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameterFromVault(1)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("eventmanager"), @Tag("negative"), @Tag("cdp"),
            @Tag("platform"), @Tag("miss")})
    @DisplayName("По латинице не находит документ в реестре")
    @Description("Проверить, что в поле поиск нет фильтрации по латинским буквам в реестре")
    void noFilteringByLatinLettersInTheRegistry() {
        sidebarPage
                .clickSidebarMenu(INFORMATION)
                .goToSubMenu(INFORMATION, REGISTERS);
        registersPage
                .goToRegistry(SUBSCRIPTIONS_TO_EVENT_NOTIFICATIONS);
        eventmanagerPage
                .enterTheLatinAlphabetInTheSearchField()
                .checkThatZeroIsFoundInTheValueTable();

    }

    @Test
    @AllureId("21137")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(1)
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("eventmanager"), @Tag("positive"), @Tag("cdp"),
            @Tag("platform"), @Tag("miss")})
    @DisplayName("Отображение заголовков и заполнение данных в карточке \"Подписка на уведомления о событиях\"")
    @Description("Проверить, что открывается реестр и доступность карточек реестра \"Подписки на уведомления о событиях\"")
    void displayingHeadlinesAndFillingDataInTheCardSubscribingToEventNotifications() {
        HeaderTableCdp[] columnNames = {
                SUBSCRIPTION_DETAILS, POSSIBILITIES
        };
        sidebarPage
                .clickSidebarMenu(INFORMATION)
                .goToSubMenu(INFORMATION, REGISTERS);
        registersPage
                .goToRegistry(SUBSCRIPTIONS_TO_EVENT_NOTIFICATIONS);
        eventmanagerPage
                .checkThatTheEventNotificationSubscriptionsRegistryIsOpen()
                .openARandomCardInTheRegistry()
                .checkingTheDisplayOfTabsInTheCard(columnNames);
    }
}
