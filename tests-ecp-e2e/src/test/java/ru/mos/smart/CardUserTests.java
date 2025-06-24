package ru.mos.smart;//package ru.mos.smart.tests.platform;
//
//import io.qameta.allure.*;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Tag;
//import org.junit.jupiter.api.Test;
//import ru.mos.smart.models.User;
//import ru.mos.smart.tests.TestBase;
//
//import static ru.mos.smart.config.ConfigHelper.getWebSecureUrl;
//import static ru.mos.smart.data.enums.Sidebar.SETTINGS;
//import static ru.mos.smart.data.enums.Sidebar.USER;
//import static ru.mos.smart.pages.AuthorizationPage.openUrlWithAuthorizationAPI;
//import static ru.mos.smart.pages.AuthorizationPage.openUrlWithAuthorizationUI;
//
//@Epic("Регрессионные тесты платформы (функционал)")
//@Feature("Работа с карточкой пользователя: назначение и снятие прав, блокировка")
//@Tag("regressing")
//public class CardUserTests extends TestBase {
//    User user = new User(1);
//
//    @Test()
//    @AllureId("17999")
//    @Owner("Soldatov")
//    @DisplayName("Блокировка пользователя")
//    @Description("Проверить блокировку пользователя и сообщение Ваш аккаунт заблокирован при авторизации на платформу" +
//            " за заблокированного пользователя")
//    void checkBlockUser() {
//        openUrlWithAuthorizationAPI(user.getLogin(), user.getPassword());
//        sidebarPage.clickSidebarMenu(SETTINGS);
//        sidebarPage.clickSubMenuList(SETTINGS, USER);
//        userPage.searchUser("Тестовая учетная запись");
//        userPage.userList();
//        userPage.goToUserCard();
//        userPage.checkBlockUser();
//        userPage.checkMessageBlockUser();
//        User userBlock = new User(2);
//        openUrlWithAuthorizationUI(getWebSecureUrl(), userBlock.getLogin(), userBlock.getPassword());
//        generalPage.checkMessageBlockAccount();
//    }
//
//    @Test()
//    @AllureId("18000")
//    @Owner("Soldatov")
//    @DisplayName("Разблокировка пользователя")
//    @Description("Проверить разблокировку пользователя и доступность главной страницы после авторизации")
//    void checkUnblockUser() {
//        openUrlWithAuthorizationAPI(user.getLogin(), user.getPassword());
//        sidebarPage.clickSidebarMenu(SETTINGS);
//        sidebarPage.clickSubMenuList(SETTINGS, USER);
//        userPage.searchUser("Тестовая учетная запись");
//        userPage.userList();
//        userPage.goToUserCard();
//        userPage.unlockUser();
//        userPage.checkMessageUnlockUser();
//        User userBlock = new User(2);
//        openUrlWithAuthorizationUI(getWebSecureUrl(), userBlock.getLogin(), userBlock.getPassword());
//        generalPage.checkFormMainPage();
//    }
//
//    @Test()
//    @AllureId("17972")
//    @Owner("Soldatov")
//    @DisplayName("Назначение прав доступа пользователю")
//    @Description("Проверить назначение прав доступа пользователю")
//    void checkAccessRights() {
//        openUrlWithAuthorizationAPI(user.getLogin(), user.getPassword());
//        sidebarPage.clickSidebarMenu(SETTINGS);
//        sidebarPage.clickSubMenuList(SETTINGS, USER);
//        userPage.searchUser("Тестовая учетная запись");
//        userPage.userList();
//        userPage.goToUserCard();
//        userPage.userGroup();
//        userPage.saveUserGroup();
//        userPage.checkAssignGroup();
//    }
//}
//
//
