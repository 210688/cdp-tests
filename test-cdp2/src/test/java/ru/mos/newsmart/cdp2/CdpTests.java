package ru.mos.newsmart.cdp2;

import com.codeborne.selenide.SelenideElement;
import helpers.junit.annotations.*;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import models.user.LoadTestUser;
import org.junit.jupiter.api.*;
import utils.PdfComparison;
import utils.testBase.Cdp2TestBase;

import java.io.IOException;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.*;
import static data.enums.MainPageCdp2.TRAINING_FILE_NAME;
import static data.enums.MainPageCdp2.TRAINING_PDF_FILE_ID;
import static data.enums.NavigatorPageCdp2.*;
import static data.enums.Sidebar.OPPORTUNITIES;
import static data.enums.Sidebar.SERVICES_AND_FUNCTION;
import static org.apache.http.HttpStatus.SC_OK;

@ServiceUser
public class CdpTests extends Cdp2TestBase {
    LoadTestUser user = new LoadTestUser(3);
    LoadTestUser newUser = new LoadTestUser(6);
    LoadTestUser newUser333 = new LoadTestUser(8);
    LoadTestUser newUser347 = new LoadTestUser(9);
    LoadTestUser newUser350 = new LoadTestUser(10);
    LoadTestUser newUser359 = new LoadTestUser(11);
    LoadTestUser newUser460 = new LoadTestUser(12);
    LoadTestUser newUser461 = new LoadTestUser(13);


    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Авторизация")
    @AllureId("31642")
    @Owner("Soldatov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить авторизацию")
    @Description("Проверить успешную авторизацию в систему 'ЕЦП2.0' ")
    void successfulLoginTest() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Авторизация")
    @AllureId("33665")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить наличие ссылки на порядок регистрации")
    @Description("Проверить наличие ссылки ведущей к порядку регистрации на странице авторизации в систему 'ЕЦП2.0' ")
    void checkForLinkToTheRegistrationProcedure() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .checkRegistrationProcedureLink();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Авторизация")
    @AllureId("33666")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить наличие ссылки 'Техподдержка'")
    @Description("Проверить наличие ссылки 'Техподдержка' на странице авторизации в систему 'ЕЦП2.0' ")
    void checkForTheTechnicalSupportLink() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .checkTechSupportButton();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Главная страница")
    @AllureId("29385")
    @Owner("Soldatov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить элементы Главной страницы")
    @Description("Проверить отображение элементов Главной страницы")
    void checkElementMainPageTest() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleSidebar();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Возможности")
    @AllureId("29386")
    @Owner("Soldatov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization"),})
    @DisplayName("Проверить отображение формы Возможности")
    @Description("Проверить отображение и базовый функционал формы Возможности")
    void checkVisibleTest() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleSidebar();
        sidebarPage
                .shouldSeeMenuItem(SERVICES_AND_FUNCTION)
                .clickSidebarMenu(SERVICES_AND_FUNCTION)
                .goToSubMenu(SERVICES_AND_FUNCTION, OPPORTUNITIES)
                .shouldVisibleActions()
                .shouldVisibleButtonFilter()
                .shouldVisibleButtonFavourites();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Госуслуги и госфункции")
    @AllureId("28845")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Создать и редактировать госуслугу")
    @Description("Проверить успешное создание госуслуги и возможность ее редактирования")
    void checkCreateAndEditGovernmentService() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        navigatorPage
                .preCheckAndDeleteDictGuInForCreatedGu();
        formAddingGuPage
                .openFormAddingGuPage()
                .shouldVisibleFormAddingGu()
                .createTestGu()
                .checkOfCreateGu()
                .getListOfNameGuInDictionary(SC_OK, String.valueOf(NEW_CREATED_GU));
        formGuRegisterPage
                .openFormGuRegisterPage()
                .shouldVisibleFormGuRegister()
                .shouldExistCreatedGu(String.valueOf(NEW_CREATED_GU))
                .openCreatedGu(String.valueOf(NEW_CREATED_GU))
                .shouldVisibleTitleOfCreatedGu()
                .checkOfCreatedGuFields();
        formAddingGuPage
                .openFormAddingGuPage()
                .shouldVisibleFormAddingGu()
                .chooseOfCreatedGu(String.valueOf(NEW_CREATED_GU))
                .checkSelectionOfCreateGu(String.valueOf(NEW_CREATED_GU))
                .changeOfCreatedGuFields(String.valueOf(NEW_CREATED_GU));
        formGuRegisterPage
                .openFormGuRegisterPage()
                .shouldVisibleFormGuRegister()
                .shouldExistCreatedGu(String.valueOf(NEW_CREATED_GU))
                .openCreatedGu(String.valueOf(NEW_CREATED_GU))
                .checkTitleOfGuCard(String.valueOf(NEW_CREATED_GU))
                .checkOfCreatedGuFields();
        navigatorCdp2Steps
                .getListOfNameGuInDictionary(SC_OK, String.valueOf(NEW_CREATED_GU));
        navigatorPage
                .openNavigatorPageCdp2()
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_GOVERNMENT_SERVICE))
                .openDictInSearchResult(String.valueOf(DICT_GU))
                .checkAndDeleteDictGuInForCreatedGu();
        navigatorCdp2Steps
                .checkGuIsAbsentInDictionary(SC_OK, String.valueOf(NEW_CREATED_GU));
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Госуслуги и госфункции")
    @AllureId("33348")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Редактировать госуслугу")
    @Description("Проверить возможность редактирования госуслуги")
    void checkThatGovernmentServiceEditable() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        formAddingGuPage
                .getListOfNameGuInDictionary(SC_OK, String.valueOf(EXISTED_GU))
                .openFormAddingGuPage()
                .shouldVisibleFormAddingGu()
                .chooseOfCreatedGu(String.valueOf(EXISTED_GU))
                .checkSelectionOfCreateGu(String.valueOf(EXISTED_GU))
                .changeOfCreatedGuFields(String.valueOf(EXISTED_GU));
        formGuRegisterPage
                .openFormGuRegisterPage()
                .shouldVisibleFormGuRegister()
                .shouldExistCreatedGu(String.valueOf(EXISTED_GU))
                .openCreatedGu(String.valueOf(EXISTED_GU))
                .checkTitleOfGuCard(String.valueOf(EXISTED_GU))
                .checkChangesToTheFieldsAfterEditingGuFields();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Госуслуги и госфункции")
    @AllureId("33349")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Найти госуслугу")
    @Description("Проверить возможность поиска госуслуги в реестре государственных услуг")
    void checkSearchingOfGovernmentService() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        formAddingGuPage
                .getListOfNameGuInDictionary(SC_OK, String.valueOf(EXISTED_GU));
        formGuRegisterPage
                .openFormGuRegisterPage()
                .shouldVisibleFormGuRegister()
                .shouldExistCreatedGu(String.valueOf(EXISTED_GU));
    }


    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Госуслуги и госфункции")
    @AllureId("33350")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Открыть карточку госуслуги")
    @Description("Проверить возможность открытия карточки госуслуги в реестре")
    void checkThatGovernmentServiceCardPossibleToOpenInRegister() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        formAddingGuPage
                .getListOfNameGuInDictionary(SC_OK, String.valueOf(EXISTED_GU));
        formGuRegisterPage
                .openFormGuRegisterPage()
                .shouldVisibleFormGuRegister()
                .shouldExistCreatedGu(String.valueOf(EXISTED_GU))
                .openCreatedGu(String.valueOf(EXISTED_GU))
                .checkTitleOfGuCard(String.valueOf(EXISTED_GU));
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Госуслуги и госфункции")
    @AllureId("28834")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Создать и редактировать госфункцию")
    @Description("Проверить успешное создание госфункции и возможность ее редактирования")
    void checkCreateAndEditGovernmentFunction() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        navigatorPage
                .preCheckAndDeleteDictGfInForCreatedGf();
        formAddingGfPage
                .openFormAddingGfPage()
                .shouldVisibleFormAddingGf()
                .createTestGf()
                .checkOfCreateGf()
                .getListOfNameGfInDictionary(SC_OK, String.valueOf(NEW_CREATED_GF));
        formGfRegisterPage
                .openFormGfRegisterPage()
                .shouldVisibleFormGfRegister()
                .shouldExistCreatedGf(String.valueOf(NEW_CREATED_GF))
                .openCreatedGf(String.valueOf(NEW_CREATED_GF))
                .shouldVisibleTitleOfCreatedGf()
                .checkOfCreatedGfFields();
        formAddingGfPage
                .openFormAddingGfPage()
                .shouldVisibleFormAddingGf()
                .chooseOfCreatedGf(String.valueOf(NEW_CREATED_GF))
                .checkSelectionOfCreateGf(String.valueOf(NEW_CREATED_GF))
                .changeOfCreatedGfFields(String.valueOf(NEW_CREATED_GF));
        formGfRegisterPage
                .openFormGfRegisterPage()
                .shouldVisibleFormGfRegister()
                .shouldExistCreatedGf(String.valueOf(NEW_CREATED_GF))
                .openCreatedGf(String.valueOf(NEW_CREATED_GF))
                .checkTitleOfGfCard(String.valueOf(NEW_CREATED_GF))
                .checkOfCreatedGfFields();
        navigatorCdp2Steps
                .getListOfNameGfInDictionary(SC_OK, String.valueOf(NEW_CREATED_GF));
        navigatorPage
                .openNavigatorPageCdp2()
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_GOVERNMENT_FUNCTION))
                .openDictInSearchResult(String.valueOf(DICT_GF))
                .checkAndDeleteDictGfInForCreatedGf();
        navigatorCdp2Steps
                .checkGfIsAbsentInDictionary(SC_OK, String.valueOf(NEW_CREATED_GF));
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Госуслуги и госфункции")
    @AllureId("33362")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Редактировать госфункцию")
    @Description("Проверить возможность редактирования госфункции")
    void checkThatGovernmentFunctionEditable() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        formAddingGfPage
                .getListOfNameGfInDictionary(SC_OK, String.valueOf(EXISTED_GF))
                .openFormAddingGfPage()
                .shouldVisibleFormAddingGf()
                .chooseOfCreatedGf(String.valueOf(EXISTED_GF))
                .checkSelectionOfCreateGf(String.valueOf(EXISTED_GF))
                .changeOfCreatedGfFields(String.valueOf(EXISTED_GF));
        formGfRegisterPage
                .openFormGfRegisterPage()
                .shouldVisibleFormGfRegister()
                .shouldExistCreatedGf(String.valueOf(EXISTED_GF))
                .openCreatedGf(String.valueOf(EXISTED_GF))
                .checkTitleOfGfCard(String.valueOf(EXISTED_GF))
                .checkChangesToTheFieldsAfterEditingGfFields();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Госуслуги и госфункции")
    @AllureId("33360")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Найти госфункцию")
    @Description("Проверить возможность поиска госфункции в реестре государственных услуг")
    void checkSearchingOfGovernmentFunction() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        formAddingGfPage
                .getListOfNameGfInDictionary(SC_OK, String.valueOf(EXISTED_GF));
        formGfRegisterPage
                .openFormGfRegisterPage()
                .shouldVisibleFormGfRegister()
                .shouldExistCreatedGf(String.valueOf(EXISTED_GF));
    }


    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Госуслуги и госфункции")
    @AllureId("33361")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Открыть карточку госфункции")
    @Description("Проверить возможность открытия карточки госфункции в реестре")
    void checkThatGovernmentFunctionCardPossibleToOpenInRegister() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        formAddingGfPage
                .getListOfNameGfInDictionary(SC_OK, String.valueOf(EXISTED_GF));
        formGfRegisterPage
                .openFormGfRegisterPage()
                .shouldVisibleFormGfRegister()
                .shouldExistCreatedGf(String.valueOf(EXISTED_GF))
                .openCreatedGf(String.valueOf(EXISTED_GF))
                .checkTitleOfGfCard(String.valueOf(EXISTED_GF));
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Главная страница")
    @AllureId("28225")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @Comment(description = "В данный момент отсутствует проверка актуального количества задач в блоке 'Задачи', реализовать на данном этапе почти невозможно")
    @DisplayName("Проверить работоспособность Главной страницы")
    @Description("Проверка функциональности Главной страницы")
    void checkingTheFunctionalityOfTheMainPage() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .checkActualDateOfMainPage()
                .checkSystemLinkBlockOfMainPage()
                .checkTasksBlockExist()
                .checkNewsBlock()
                .backToMainPage()
                .compareActualCounterOfFavouriteRegisterBlock()
                .backToMainPage()
                .compareActualCounterOfFavouriteActionsBlock();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Возможности")
    @AllureId("35186")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Открыть реестр возможностей")
    @Description("Проверка открытия реестра возможностей после нажатия на кнопку бокового сайдбара 'Возможности'")
    void openRegistryOfActions() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        formActionsPage
                .openFormActionsPage();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Возможности")
    @AllureId("35185")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить наличие элементов на странице возможностей")
    @Description("Проверка наличия функциональных элементов интерфейса на странице 'Возможности'")
    void checkForElementsOnActionsPage() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        formActionsPage
                .openFormActionsPage()
                .checkExistElements();
    }


    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Возможности")
    @AllureId("35187")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить фильтрацию в разделе Возможности")
    @Description("Проверка функционала фильтрации в реестре на странице 'Возможности'")
    void checkFiltrationOfActionSection() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        formActionsPage
                .openFormActionsPage()
                .checkFiltrationByActionNameField();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Возможности")
    @AllureId("35184")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Открыть карточку возможности")
    @Description("Проверка перехода в карточку возможности при нажатии на наименование возможности из реестра на странице 'Возможности'")
    void openActionCard() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        formActionsPage
                .openFormActionsPage()
                .checkTheRedirectOfActionHyperlink();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Возможности")
    @AllureId("35183")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить добавление возможности в избранное")
    @Description("Проверка добавления возможности из реестра в раздел 'Избранное 'на странице 'Возможности'")
    void checkAddingActionInFavorites() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        formActionsPage
                .checkAddingActionInFavourites();
        mainPage
                .backToMainPage()
                .compareActualCounterOfFavouriteActionsBlock()
                .backToMainPage()
                .removeFavouriteActionFromBlock();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Возможности")
    @AllureId("35189")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить загрузку диаграммы возможности в моделлер")
    @Description("Проверка загрузки диаграммы возможности в моделлере диаграмм")
    void checkLoadingOfActionDiagramIntoTheModeller() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        modellerPage
                .openModellerPage()
                .uploadDiagramInModeller()
                .checkUploadingDiagrammInModeller();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Возможности")
    @AllureId("35188")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить деплой диаграммы возможности в моделлер")
    @Description("Проверка загрузки и деплоя диаграммы возможности в моделлере")
    void checkDeploymentOfActionDiagramIntoTheModeller() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        modellerPage
                .openModellerPage()
                .uploadDiagramInModeller()
                .checkUploadingDiagrammInModeller()
                .fillingRequiredFieldElementDescriptionForProcess()
                .changeRequiredFieldNameForProcess()
                .clickDeployDiagramButton()
                .enterDeployName()
                .clickDeployButton()
                .getDeployId()
                .closeNotificationWindowAboutSuccessDeploy()
                .checkAndDeleteOfUploadedDeploy();
    }


    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Возможности")
    @AllureId("35190")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить наличие id диаграммы возможности в справочнике 'EXTDICT_DEFINITIONS'")
    @Description("Проверка появления id диаграммы возможности после успешного деплоя в справочнике 'EXTDICT_DEFINITIONS'")
    void checkForPresenceOfActionDiagramIdInExtDictDefinitionsDirectory() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        modellerPage
                .openModellerPage()
                .uploadDiagramInModeller()
                .checkUploadingDiagrammInModeller()
                .fillingRequiredFieldElementDescriptionForProcess()
                .changeRequiredFieldNameForProcess()
                .clickDeployDiagramButton()
                .enterDeployName()
                .clickDeployButton()
                .getDeployId();
        navigatorPage
                .openNavigatorPageCdp2()
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .searchInNavigatorTree(String.valueOf(EXT_DICTIONARY_DEFINITIONS))
                .openDictInSearchResult(String.valueOf(EXTDICT_DEFINITIONS))
                .checkExistCreatedDeployById();
        modellerPage
                .openModellerPage()
                .checkAndDeleteOfUploadedDeploy();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Возможности")
    @AllureId("28747")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить создание возможности")
    @Description("Проверка создания бизнес процесса возможности через форму добавления процесса")
    void checkTheCreationOfAction() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        navigatorPage
                .openNavigatorPageCdp2()
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_BUSINESS_PROCESS))
                .openDictInSearchResult(String.valueOf(DICT_BP))
                .openDictBP()
                .checkAndDeleteAddedProcessInTableOfDictBusinessProcess()
                .closeCurrentDictTabInNavigator()
                .searchInNavigatorTree(String.valueOf(FORM_ADDING_OPP))
                .openDictInSearchResult(String.valueOf(FORM_ADDING_OPP_NAME))
                .shouldVisibleFormAddingOpp()
                .createTestProcess()
                .checkOfCreateAction()
                .createFirstTask()
                .checkOfCreateFirstTask()
                .createSecondTask()
                .checkOfCreateSecondTask()
                .checkExistButtonOfCompleteThePublicationProcess()
                .clickOpenAppButton();
        mainPage
                .checkVisibleMessageForTestUser();
        formActionsPage
                .findCreatedActionInActionsPage()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_BUSINESS_PROCESS))
                .openDictInSearchResult(String.valueOf(DICT_BP))
                .openDictBP()
                .checkAndDeleteAddedProcessInTableOfDictBusinessProcess();
    }


    //@Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Возможности")
    @Disabled
    @Defect({"https://itpm.mos.ru/browse/CDP-2015"})
    @Comment(description = "Есть платформенные проблемы с удалением тестовых данных. Будет решаться через СТП разработчика платформы")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить функциональность раздела Возможности")
    @Description("Проверка отображения элементов интерфейса, работоспособности раздела, создание, запуск и редактирование возможности")
    void checkTheFunctionalityOfActionSection() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        navigatorPage
                .openNavigatorPageCdp2()
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_BUSINESS_PROCESS_TASKS))
                .openDictInSearchResult(String.valueOf(DICT_BP_TASKS))
                .checkAndDeleteAddedTaskRecordsInTableOfDictBPTasks()
                .closeCurrentDictTabInNavigator()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_PROCESS_INSTANCES))
                .openDictInSearchResult(String.valueOf(DICT_ProcessInstances))
                .checkAndDeleteAddedRecordsInTableOfDictProcessInstances()
                .closeCurrentDictTabInNavigator()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_OPPORTUNITY_AUTORUN_TRIGGER))
                .openDictInSearchResult(String.valueOf(DICT_OPPORTUNITY_AUTORUN_TRIGGER))
                .checkAndDeleteAddedElementsInTableOfDictOpportunityAutorunTrigger()
                .closeCurrentDictTabInNavigator()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_BUSINESS_PROCESS))
                .openDictInSearchResult(String.valueOf(DICT_BP))
                .checkAndDeleteAddedProcessInTableOfDictBusinessProcess()
                .closeCurrentDictTabInNavigator();
        /*modellerPage
                .openModellerPage()
                .uploadDiagramInModeller()
                .checkUploadingDiagrammInModeller()
                .fillingRequiredFieldElementDescriptionForProcess()
                .changeRequiredFieldNameForProcess()
                .clickDeployDiagramButton()
                .enterDeployName()
                .clickDeployButton()
                .getDeployId();*/
        /*navigatorPage
                .openNavigatorPageCdp2()
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_GOVERNMENT_FUNCTION))
                .openDictInSearchResult(String.valueOf(DICT_GF))
                .checkAndDeleteDictGfInForCreatedGf()
                .closeCurrentDictTabInNavigator();
        formAddingGfPage
                .openFormAddingGfPage()
                .shouldVisibleFormAddingGf()
                .createTestGf()
                .checkOfCreateGf()
                .getListOfNameGfInDictionary(SC_OK, String.valueOf(NEW_CREATED_GF));
        formGfRegisterPage
                .openFormGfRegisterPage()
                .shouldVisibleFormGfRegister()
                .shouldExistCreatedGf(String.valueOf(NEW_CREATED_GF))
                .openCreatedGf(String.valueOf(NEW_CREATED_GF))
                .shouldVisibleTitleOfCreatedGf()
                .checkOfCreatedGfFields();*/
        navigatorPage
                .openNavigatorPageCdp2()
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                /*.searchInNavigatorTree(String.valueOf(EXT_DICTIONARY_DEFINITIONS))
                .openDictInSearchResult(String.valueOf(EXTDICT_DEFINITIONS))
                .checkExistCreatedDeployById()
                .backOnNavigatorSearchPage()*/
                .searchInNavigatorTree(String.valueOf(FORM_ADDING_OPP))
                .openDictInSearchResult(String.valueOf(FORM_ADDING_OPP_NAME))
                .shouldVisibleFormAddingOpp()
                .createTestProcess()
                .checkOfCreateAction()
                .createFirstTask()
                .checkOfCreateFirstTask()
                .createSecondTask()
                .checkOfCreateSecondTask()
                .checkExistButtonOfCompleteThePublicationProcess()
                .clickOpenAppButton();
        mainPage
                .checkVisibleMessageForTestUser();
        formActionsPage
                .findCreatedActionInActionsPage()
                .shouldVisibleTitleOfCreatedAction()
                .checkOfCreatedActionFields();
                /*.clickLaunchButton()
                .openCreatedActionInActionsPage()
                .clickLaunchHistoryButton()
                .clickRegistryOfRunningActionsButton()
                .checkTableHasRecordOfRunningAction()
                .clickEditAppButton();*/
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_BUSINESS_PROCESS_TASKS))
                .openDictInSearchResult(String.valueOf(DICT_BP_TASKS))
                .checkExistCreatedTasks()
                .closeCurrentDictTabInNavigator()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_OPPORTUNITY_AUTORUN_TRIGGER))
                .openDictInSearchResult(String.valueOf(DICT_OPPORTUNITY_AUTORUN_TRIGGER))
                .checkTheBindingOfTaskInstanceCode()
                .closeCurrentDictTabInNavigator()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_PROCESS_INSTANCES))
                .openDictInSearchResult(String.valueOf(DICT_ProcessInstances))
                .checkExistTwoAddedRecordsInTableOfDictProcessInstances()
                .closeCurrentDictTabInNavigator()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_BUSINESS_PROCESS_TASKS))
                .openDictInSearchResult(String.valueOf(DICT_BP_TASKS))
                .checkExistAddedTaskRecordsInTableOfDictBPTasks()
                .closeCurrentDictTabInNavigator()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_GOVERNMENT_FUNCTION))
                .openDictInSearchResult(String.valueOf(DICT_GF))
                .checkAndDeleteDictGfInForCreatedGf()
                .closeCurrentDictTabInNavigator()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_BUSINESS_PROCESS_TASKS))
                .openDictInSearchResult(String.valueOf(DICT_BP_TASKS))
                .checkAndDeleteAddedTaskRecordsInTableOfDictBPTasks() //1
                .closeCurrentDictTabInNavigator()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_PROCESS_INSTANCES))
                .openDictInSearchResult(String.valueOf(DICT_ProcessInstances))
                .checkAndDeleteAddedRecordsInTableOfDictProcessInstances() //2
                .closeCurrentDictTabInNavigator()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_OPPORTUNITY_AUTORUN_TRIGGER))
                .openDictInSearchResult(String.valueOf(DICT_OPPORTUNITY_AUTORUN_TRIGGER))
                .checkAndDeleteAddedElementsInTableOfDictOpportunityAutorunTrigger()//4
                .closeCurrentDictTabInNavigator()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_BUSINESS_PROCESS))
                .openDictInSearchResult(String.valueOf(DICT_BP))
                .checkAndDeleteAddedProcessInTableOfDictBusinessProcess(); //5
        modellerPage
                .openModellerPage()
                .checkAndDeleteOfUploadedDeploy();// 3
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Задачи")
    @AllureId("35258")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Открыть раздел 'Задачи'")
    @Description("Проверка перехода в раздел задач после нажатия на кнопку бокового сайдбара 'Задачи'")
    void checkTheTasksSection() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        formTasksPage
                .openFormTasksPage();

    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Задачи")
    @AllureId("35261")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить наличие элементов на вкладке 'Новые задачи'")
    @Description("Проверка наличия функциональных элементов интерфейса на вкладке 'Новые задачи' страницы 'Задачи'")
    void checkForElementsOnNewTasksTab() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        formTasksPage
                .openFormTasksPage()
                .checkExistElementsOnNewTasksTab();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Задачи")
    @AllureId("35260")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить наличие элементов на вкладке 'Задачи в работе'")
    @Description("Проверка наличия функциональных элементов интерфейса на вкладке 'Новые задачи' страницы 'Задачи'")
    void checkForElementsOnTasksInProgressTab() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        formTasksPage
                .openFormTasksPage()
                .checkExistElementsOnTasksInProgressTab();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Задачи")
    @AllureId("35259")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить счетчик задач в разделе 'Задачи'")
    @Description("Проверка функционала счетчиков задач на странице 'Задачи'")
    void checkForTaskCounterOnTasksSection() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        formTasksPage
                .openFormTasksPage()
                .checkTaskCounterSumOnOnTasksPage();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка общей работоспособности платформы (Системный навигатор)")
    @Modules("UI")
    @AllureId("28983")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить работоспособность справочника")
    @Description("Проверить успешное создание справочника, возможность его поиска и редактирования")
    void checkingTheFunctionalityOfTheDictionary() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .checkAndDeleteCreatedTestDictAndFolder()
                .checkUserRole()
                .closeRoleAndUsersTabInNavigator()
                .createTestFolderInRootDirectory()
                .createDictInTestFolder()
                .openCreatedDict()
                .clickOnConstructorButtonInCreatedDict()
                .clickOnAddButtonThreeTimesForAddThreeElements()
                .clickOnSaveButton()
                .selectCellOfAddedElementAndClickOnDeleteButton()
                .saveTheDictionary()
                .closeCurrentDictTabInNavigator()
                .searchInNavigatorTree(String.valueOf(NAME_OF_DICT))
                .openDictInSearchResult(String.valueOf(NAME_OF_DICT))
                .checkNameOfCreatedDict()
                .closeCurrentDictTabInNavigator()
                .checkAndDeleteCreatedTestDictAndFolder();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка общей работоспособности платформы (Системный навигатор)")
    @Modules("UI")
    @AllureId("28980")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить работоспособность отчета")
    @Description("Проверить успешное создание отчета, возможность его поиска и редактирования")
    void checkingTheFunctionalityOfTheReport() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .checkAndDeleteCreatedTestDictAndFolder()
                .checkUserRole()
                .closeRoleAndUsersTabInNavigator()
                .createTestFolderInRootDirectory()
                .createDictInTestFolder()
                .openCreatedDict()
                .clickOnConstructorButtonInCreatedDict()
                .clickOnAddButtonThreeTimesForAddThreeElements()
                .clickOnSaveButton()
                .selectCellOfAddedElementAndClickOnDeleteButton()
                .saveTheDictionary()
                .closeCurrentDictTabInNavigator()
                .searchInNavigatorTree(String.valueOf(NAME_OF_DICT))
                .openDictInSearchResult(String.valueOf(NAME_OF_DICT))
                .checkNameOfCreatedDict()
                .closeCurrentDictTabInNavigator()
                .createReportInTestFolder()
                .openCreatedReport()
                .clickOnConstructorButtonInCreatedReport()
                .dragTheCreatedTestDictIntoAreaField()
                .dragRowAttributesToAreaFieldOnColumnsTab()
                .clickOnDoneButtonToCloseReportConstructorWindow()
                .checkTheReportDisplaysElementsAndAttributesOfTestDict()
                .clickOnConstructorButtonInCreatedReport()
                .openConstructorReportOnParamsTab()
                .addNewParameter()
                .openFilterSettingsMenuOnLinesTab()
                .setUpFilterOnLinesTab()
                .enableSkippingEmptyValuesOnConfiguredFilter()
                .clickOnDoneButtonToCloseReportConstructorWindow()
                .saveReport()
                .checkDisplayOfIdentifierFilterAndElementsOfDict()
                .enterInIdentifierParameterFilterAnExistingIdentifier()
                .checkThatOnlyTheElementWithTheSpecifiedIDRemainsInTheReport()
                .closeCurrentDictTabInNavigator()
                .searchInNavigatorTree(String.valueOf(NAME_OF_REPORT))
                .openDictInSearchResult(String.valueOf(NAME_OF_REPORT))
                .checkNameOfCreatedReport()
                .closeCurrentDictTabInNavigator()
                .checkAndDeleteCreatedTestDictAndFolder();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("32706")
    @Owner("Kozlov")
    @Layer("UI")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить первичную регистрацию пользователя")
    @Description("Проверить возможность регистрации нового пользователя как госслужащего на платформе ЕЦП2 с помощью учетной записи Судир")
    void checkingUserRegistration() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAppearanceOfModalWindowWithDataFromSudir()
                .checkAutofillFieldsInUserRegistrationTask()
                .chooseOrganizationFromList()
                .clickOnConfirmButton()
                .checkThatModalWindowWithDataFromSudirIsNotDisplayed()
                .checkWelcomeMessageOnMainPage();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("32707")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить регистрацию пользователя c повторным открытием окна обучения")
    @Description("Проверить возможность регистрации пользователя c закрытием модального окна обучения и последующим его повторным открытием.")
    void checkingUserRegistrationByReopeningTheTrainingWindow() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .checkAppearanceOfTheSystemNotificationForm()
                .clickOnReturnToTrainingButton()
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAppearanceOfModalWindowWithDataFromSudir();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    //@Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("32708")
    @Disabled
    @Comment(description = "Реестр уведомлений не загружается удаленно")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить регистрацию пользователя c отметкой всех уведомлений как прочитанных")
    @Description("Проверить возможность регистрации нового пользователя, переход в раздел 'Новости и уведомления' и отметкой всех уведомлений как прочитанных")
    void checkingUserRegistrationWithMarkingAllNotificationsAsRead() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAppearanceOfModalWindowWithDataFromSudir()
                .checkAutofillFieldsInUserRegistrationTask()
                .chooseOrganizationFromList()
                .clickOnConfirmButton()
                .checkThatModalWindowWithDataFromSudirIsNotDisplayed()
                .checkWelcomeMessageOnMainPage()
                .markAllNotification();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    //@Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("32709")
    @Disabled
    @Comment(description = "Реестр уведомлений не загружается удаленно")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить появление уведомления об успешной регистрации нового пользователя")
    @Description("Проверить появление уведомления об успешной регистрации после успешной регистрации нового пользователя и закрытия всех модальных окон")
    void checkingNotificationAppearOfNewUserRegistration() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAppearanceOfModalWindowWithDataFromSudir()
                .checkAutofillFieldsInUserRegistrationTask()
                .chooseOrganizationFromList()
                .clickOnConfirmButton()
                .checkThatModalWindowWithDataFromSudirIsNotDisplayed()
                .checkWelcomeMessageOnMainPage()
                .checkAppearsNotificationOfSuccessfulRegistration();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    //@Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("32710")
    @Disabled
    @Comment(description = "Реестр уведомлений не загружается удаленно")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить открытие карточки уведомления об успешной регистрации")
    @Description("Проверить открытие карточки уведомления, с помощью нажатия на уведомление об успешной регистрации после успешной регистрации нового пользователя и закрытия всех модальных окон")
    void checkingNotificationCardOfSuccessfulRegistrationIsOpen() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAppearanceOfModalWindowWithDataFromSudir()
                .checkAutofillFieldsInUserRegistrationTask()
                .chooseOrganizationFromList()
                .clickOnConfirmButton()
                .checkThatModalWindowWithDataFromSudirIsNotDisplayed()
                .checkWelcomeMessageOnMainPage()
                .openNotificationOfSuccessfulRegistration();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    //@Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("32711")
    @Disabled
    @Comment(description = "Реестр уведомлений не загружается удаленно")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить заполнение карточки уведомления об успешной регистрации")
    @Description("Проверить заполнение карточки уведомления об успешной регистрации файлом обучения и описанием")
    void checkingTheCompletionOfNotificationCardOfSuccessfulRegistration() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAppearanceOfModalWindowWithDataFromSudir()
                .checkAutofillFieldsInUserRegistrationTask()
                .chooseOrganizationFromList()
                .clickOnConfirmButton()
                .checkThatModalWindowWithDataFromSudirIsNotDisplayed()
                .checkWelcomeMessageOnMainPage()
                .checkTheCompletionOfNotificationCard();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("32712")
    @Defect("https://itpm.mos.ru/browse/CDP-2829")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить маппинг атрибутов в справочник 'Пользователи'")
    @Description("Проверить заполнение атрибутов зарегистрированного пользователя в справочник 'Пользователи' после успешной регистрации")
    void checkingAttributeMappingInTheUsersDirectory() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAppearanceOfModalWindowWithDataFromSudir()
                .checkAutofillFieldsInUserRegistrationTask()
                .chooseOrganizationFromList()
                .clickOnConfirmButton()
                .checkThatModalWindowWithDataFromSudirIsNotDisplayed()
                .checkWelcomeMessageOnMainPage();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .checkAndDeleteDictNewUsersForExistedNewUserAndHavingAttributes(newUser.getLogin())
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("32713")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить первичную регистрацию пользователя под уже зарегистрированной уз")
    @Description("Проверить отсутствие возможности пройти первичную регистрацию пользователя под учетной записью, которая ранее использовалась для регистрации")
    void checkingUserRegistrationOfUserWhoAlreadyHaveRegisteredAccount() {
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkThatHelloMessageNotExistedForAlreadyRegisteredUser();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("32714")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить появление модального окна с приветственным сообщением для нового пользователя")
    @Description("Проверить появление на главной странице модального окна с приветственным сообщением для нового пользователя")
    void checkExistingModalWindowWithHelloMessageForNewUser() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("33900")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить наличие обучающих материалов в модальном окне с приветственным сообщением для нового пользователя")
    @Description("Проверить на главной странице наличие обучающих материалов в модальном окне с приветственным сообщением для нового пользователя")
    void checkExistingTrainingMaterialsInModalWindowWithHelloMessageForNewUser() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    //@Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("33898")
    @Comment(description = "требуется доработка метода сравнения скриншотов, тк дженкинс не работает с некоторыми библиотеками для сравнения скринов")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить предпросмотр обучающих материалов в формате pdf-презентации")
    @Description("Проверить функцию предпросмотра обучающих материалов в формате pdf-презентации для нового пользователя")
    void checkPreviewOfTrainingMaterialsInPDFPresentationFormat() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile();
        //.openPreviewOfTrainingFile(); //дженкинс не может увидеть библиотеку ru.yandex.qatools.ashot
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("33897")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить скачивание файла с обучающими материалами в формате pdf-презентации")
    @Description("Проверить функцию скачивания файла с материалами в формате pdf-презентации для нового пользователя")
    void checkDownloadFileWithTrainingMaterialsInPDFPresentationFormat() {
        mainPage
                .downloadTheTrainingPDFFile(TRAINING_FILE_NAME.toString(), String.valueOf(TRAINING_PDF_FILE_ID), 30, 30);
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("33663")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить отображение системного оповещения для нового пользователя")
    @Description("Проверить отображение экранной формы системного оповещения о процессе регистрации для нового пользователя")
    void checkOfTheSystemNotificationIsDisplayedForNewUser() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .checkTheDisplayNotificationScreenAboutRegistryProcess();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("33664")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить наличие кнопок 'Обновить' и 'Вернуться к обучению' на форме системного оповещения для нового пользователя")
    @Description("Проверить наличие кнопок 'Обновить' и 'Вернуться к обучению' на экранной форме системного оповещения о процессе регистрации для нового пользователя")
    void checkPresenceOfButtonsOnTheSystemNotificationForNewUser() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .checkAppearanceOfTheSystemNotificationForm()
                .checkPresenceOfRefreshAndReturnToTrainingButtonsOnTheSystemNotificationForm();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("33667")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить наличие формы системного оповещения после обновления не дожидаясь истечения 1 минуты")
    @Description("Проверить наличие экранной формы системного оповещения после нажатия на кнопку 'Обновить' не дожидаясь истечения 1 минуты")
    void checkPresenceTheSystemNotificationBeforeOneMinutePassed() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonBeforeOneMinutePassed()
                .checkTheDisplayNotificationScreenAboutRegistryProcess();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("33669")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить отсутствие формы системного оповещения после ожидания 1 минуты и последующего обновления")
    @Description("Проверить отсутствие экранной формы системного оповещения после ожидания 1 минуты и последующего нажатия на кнопку 'Обновить'")
    void checkDisappearingTheSystemNotificationAfterOneMinutePassedAndRefresh() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAbsenceNotificationScreenAboutRegistryProcess();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("33668")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить появление модального окна с данными из судир")
    @Description("Проверить появление на главной странице модального окна с данными из судир для нового пользователя")
    void checkExistingModalWindowWithSudirData() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAppearanceOfModalWindowWithDataFromSudir();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("33670")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить соответствие данных в окне с данными пользователя из судир")
    @Description("Проверить соответствие данных в модальном окне с данными нового пользователя из судир")
    void checkThatDataInModalWindowMatchesWithUserDataFromSudir() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAppearanceOfModalWindowWithDataFromSudir()
                .checkAutofillFieldsInUserRegistrationTask();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("33671")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить выбор организации в окне с данными пользователя из судир")
    @Description("Проверить выбор организации из выпадающего списка в модальном окне с данными нового пользователя из судир")
    void checkTheOrganizationSelectionInUserDataWindowFromSudir() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAppearanceOfModalWindowWithDataFromSudir()
                .checkAutofillFieldsInUserRegistrationTask()
                .chooseOrganizationFromList();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("33672")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить закрытие модального окна с данными из судир")
    @Description("Проверить закрытие модального окна с данными из судир для нового пользователя")
    void checkClosingOfModalWindowWithSudirData() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAppearanceOfModalWindowWithDataFromSudir()
                .checkAutofillFieldsInUserRegistrationTask()
                .chooseOrganizationFromList()
                .clickOnConfirmButton()
                .checkThatModalWindowWithDataFromSudirIsNotDisplayed()
                .checkWelcomeMessageOnMainPage();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("33899")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить закрытие модального окна с данными из судир без выбора организации")
    @Description("Проверить невозможность закрытия модального окна с данными из судир без выбора организации для нового пользователя")
    void checkClosingOfModalWindowWithSudirDataWithoutSelectingAnOrganization() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAppearanceOfModalWindowWithDataFromSudir()
                .clickOnConfirmButton()
                .checkThatNotificationAboutNeedToFillOrganizationField();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("33673")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить появление уведомления об успешной регистрации")
    @Description("Проверить появление уведомления об успешной регистрации для нового пользователя после закрытия модального окна с данными из судир")
    void checkForNotificationAboutSuccessfulRegistration() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAppearanceOfModalWindowWithDataFromSudir()
                .checkAutofillFieldsInUserRegistrationTask()
                .chooseOrganizationFromList()
                .clickOnConfirmButton()
                .checkWelcomeMessageOnMainPage()
                .waitingAppearPopUpNotificationOfSuccessfulRegistration();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("33674")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить появление нового пользователя в разделе 'Роли и пользователи'")
    @Description("Проверить появление нового пользователя в разделе 'Роли и пользователи' после успешной регистрации")
    void checkNewUserAppearsInRolesAndUsersSection() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAppearanceOfModalWindowWithDataFromSudir()
                .checkAutofillFieldsInUserRegistrationTask()
                .chooseOrganizationFromList()
                .clickOnConfirmButton()
                .checkWelcomeMessageOnMainPage();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .checkIfUserListedInRolesAndUsersSection(newUser.getLogin())
                .closeRoleAndUsersTabInNavigator()
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("33675")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить назначение роли 'Сотрудник ОИВ' у нового пользователя")
    @Description("Проверить назначение роли 'Сотрудник ОИВ' у нового пользователя в разделе 'Роли и пользователи' после успешной регистрации")
    void checkTheAssignmentTheOIVEmployeeRoleToTheNewUser() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAppearanceOfModalWindowWithDataFromSudir()
                .checkAutofillFieldsInUserRegistrationTask()
                .chooseOrganizationFromList()
                .clickOnConfirmButton()
                .checkWelcomeMessageOnMainPage();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .checkTheAssignmentToNewUserOIVEmployeeRole(newUser.getLogin())
                .closeRoleAndUsersTabInNavigator()
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("33676")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить соответствие значений атрибутов в карточке нового пользователя")
    @Description("Проверить соответствие значений атрибутов полученных на этапе первичной регистрации на вкладке 'Пользовательские атрибуты' в карточке нового пользователя")
    void checkMatchingAttributeValuesInNewUserCard() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAppearanceOfModalWindowWithDataFromSudir()
                .checkAutofillFieldsInUserRegistrationTask()
                .chooseOrganizationFromList()
                .clickOnConfirmButton()
                .checkWelcomeMessageOnMainPage()
                .waitingAppearPopUpNotificationOfSuccessfulRegistration();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .checkMatchingAttributeValuesInNewUserCard(newUser.getLogin())
                .closeRoleAndUsersTabInNavigator()
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("33677")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить добавление нового пользователя в справочнике 'dict_new_users'")
    @Description("Проверить добавление строки с логином нового пользователя в справочнике 'dict_new_users' после успешной регистрации")
    void checkAdditionOfNewUserInNewUsersDict() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAppearanceOfModalWindowWithDataFromSudir()
                .checkAutofillFieldsInUserRegistrationTask()
                .chooseOrganizationFromList()
                .clickOnConfirmButton()
                .checkWelcomeMessageOnMainPage();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .checkingDictNewUsersForRowContainingLoginOfNewUser(newUser.getLogin())
                .deleteNewUserAccount(newUser.getLogin());
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("БП первичной регистрации")
    @AllureId("33678")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить отсутствие модального окна после успешной регистрации у нового пользователя")
    @Description("Проверить что приветственное модальное окно при входе не отображается после успешной регистрации у нового пользователя")
    void checkAppearsOfModalWindowAfterSuccessfulRegistrationForNewUser() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser(newUser.getLogin())
                .checkAndDeleteDictNewUsersForExistedNewUser(newUser.getLogin())
                .checkAndDeleteTestUserFromRolesAndUsersList(newUser.getLogin());
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkForPresenceTrainingFile()
                .closeModalWindow()
                .clickRefreshButtonAfterOneMinuteWaiting()
                .clickRefreshButtonIfModalWindowNotPresent()
                .checkAppearanceOfModalWindowWithDataFromSudir()
                .checkAutofillFieldsInUserRegistrationTask()
                .chooseOrganizationFromList()
                .clickOnConfirmButton()
                .checkWelcomeMessageOnMainPage();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkThatHelloMessageNotExistedForAlreadyRegisteredUser();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount(newUser.getLogin());
    }

    //@Test
    @Owner("Soldatov")
    @Tag("screenshot")
    @DisplayName("Обучение ЕЦП 2.0")
    @Description("Проверить, что файл обучения скачивается и скриншоты сравниваются")
    public void checkNews() throws IOException {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        open("https://newsmart-stage.mos.ru/app/#/forms/Form_Hello_Message");
        sleep(10000);
        SelenideElement pdfArea = $(".bs-html");

        pdfArea.shouldBe(visible);

        PdfComparison.pdfComparee(
                pdfArea,
                "news_expected"
        );
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Реестры")
    @AllureId("35084")
    @Owner("Gordienko")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверить видимость столбцов реестра КСГ")
    @Description("Проверить, что отображаются столбцы реестра КСГ")
    void checkingTheVisibilityOfTheKsgRegistryColumns() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .checkVisibleSidebar();
        sidebarPage
                .shouldSeeMenuItem(SERVICES_AND_FUNCTION);
        formRegistersPage
                .openFormRegistersPage()
                .clickOnTheFilterButton()
                .enterTheRegistryNameRegisterOfCalendar()
                .clickTheApplyButton()
                .checkThatTheRegistryRegisterOfCalendarAndNetworkSchedulesIsDisplayed()
                .clickOnTheRegistryRegisterOfCalendarAndNetworkSchedules()
                .checkThatTheRegistryRegisterOfCalendarAndNetworkSchedulesIsOpen()
                .clickOnTheColumnVisibilityButton()
                .checkThatTheColumnVisibilityPopUpHasOpened()
                .clickOnTheSelectAllButton()
                .clickOnTheCheckboxNumber()
                .clickOnTheCheckboxName()
                .clickOnTheCheckboxKsgSerialNumber()
                .clickOnTheCheckboxReady()
                .checkTheVisibilityOfTheRegisterOfCalendarAndNetworkSchedulesColumns()
                .clickOnTheColumnVisibilityButton()
                .checkThatTheColumnVisibilityPopUpHasOpened()
                .clickOnTheSelectAllButton()
                .clickOnTheCheckboxReady()
                .checkTheVisibilityOfAllColumnsInTheRegistryRegistryOfCalendarAndNetworkSchedules();
    }

    @Test
    @Comment(description = "Запускается только на пп, происходит создание реестра")
    @OnPreprodAndStageAndLcsOnly
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Реестры")
    @AllureId("35090")
    @Owner("Gordienko")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization"), @Tag("onPreprodAndStageAndLcsOnly")})
    @DisplayName("Создать новый рееестр в разделе \"Реестры\"")
    @Description("Проверить, что реестр создаётся и удаляется")
    void checkingTheFunctionalityOfTheRegistrySection() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .searchInNavigatorTree(String.valueOf(ADDING_MODIFYING_REGISTRY))
                .checkingTheDisplayOfTheFormAddingRegisterDirectory()
                .clickOnTheAddModifyRegistryDirectory()
                .makeSureThatTheAddModifyRegistryDirectoryIsOpen()
                .enterTheRegistryNameRegistryForAutotestsInTheEnterRegistryNameField()
                .enterTheIdentifierNameInTheEnterIdentifierField()
                .clickOnTheDropDownListSelectTheOwnerOfTheInformation()
                .selectFromTheDropDownListGlavarchivOfMoscow()
                .clickOnTheDropDownListSelectResponsiblePerson()
                .selectAdminFromTheDropDownList()
                .clickOnTheDropDownListSelectStatus()
                .selectActiveFromTheDropDownList()
                .clickOnTheSelectIconDropDownList()
                .selectDronePeachBackgroundFromTheDropDownList()
                .clickTheCheckboxTheRegistryIsSystem()
                .clickOnTheAddEditButton()
                .checkTheDisplayOfTheAddRemoveAccessButton()
                .clickOnTheNavigatorButton()
                .enterTheNameOfTheDirectoryDictRegistersInTheFindObjectsField()
                .openTheDictRegistersDirectory()
                .checkThatTheRegistersDirectoryIsOpen()
                .clickTheMenuInTheNameField()
                .enterTheRegistryNameAutotestRegistryInTheFindField()
                .clickOnTheApplyFoundButton()
                .clickOnTheRegistryRegistryForAutotests()
                .clickOnTheDeleteItemButton()
                .makeSureTheDeleteElementsPopUpOpens()
                .clickOnTheYesDeleteButton()
                .clickOnTheYesSaveButton()
                .checkTheNotificationDataSaved();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Реестры")
    @AllureId("35155")
    @Owner("Gordienko")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization"), @Tag("prodCdpV2")})
    @DisplayName("Проверить работу фильтра раздела \"Реестры\"")
    @Description("Проверить, что фильтр работает в разделе \"Реестры\"")
    void checkTheOperationOfTheFilterInTheRegistrySection() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .checkVisibleSidebar();
        sidebarPage
                .shouldSeeMenuItem(SERVICES_AND_FUNCTION);
        formRegistersPage
                .openFormRegistersPage()
                .clickOnTheFilterButton()
                .enterTheRegistryNameRegistryForAutotestsInTheRegisterOfPublicServices()
                .clickTheApplyButton()
                .verifyThatTheRegistryIsDisplayedInTheRegisterOfPublicServicesBlock()
                .clickOnTheFavoritesButton()
                .verifyThatTheNotRegistryIsDisplayedInTheRegisterOfPublicServicesBlock()
                .clickOnTheAllRegistriesButton()
                .clickOnTheStarButtonFavorites()
                .clickOnTheFavoritesButton()
                .verifyThatTheNotRegistryIsDisplayedInTheRegisterOfPublicServicesBlock()
                .clickTheSecondTimeOnTheStarButtonFavorites()
                .verifyThatTheNotRegistryIsDisplayedInTheRegisterOfPublicServicesBlock()
                .clickOnTheResetButton()
                .clickOnTheAllRegistriesButton()
                .clickOnTheRegistryRegisterOfPublicServices()
                .checkThatTheRegisterOfStateServicesRegistryHasOpened()
                .clickOnTheRegistryButtonInTheBreadcrumbsMenu()
                .checkIfTheRegistryPageIsDisplayed()
                .clickOnTheFilterButton()
                .enterTheNameOfTheRegisterApplicationsInTheRegisterNameField()
                .clickTheApplyButton()
                .verifyThatTheApplicationsRegistryIsDisplayed()
                .enterTheRegistryNameAbgdInTheRegistryNameField()
                .clickTheApplyButton()
                .checkThatTheRegistryNamedAbgdIsNotDisplayed()
                .clickOnTheResetButton()
                .checkThatAllRegistriesAreDisplayed()
                .clickOnTheFieldSelectTheOwnerOfTheInformation()
                .inTheSelectTheInformationOwnerFieldSelectTheNameCommitteeForArchitectureAndUrbanDevelopmentOfTheCityOfMoscow()
                .clickOnTheCheckboxSelectFound()
                .clickTheApplyButton()
                .checkWhatIsDisplayedByTheNameCommitteeForArchitectureAndUrbanPlanningOfTheCityOfMoscow()
                .clickOnTheResetButton()
                .checkThatAllRegistriesAreDisplayed()
                .clickOnTheFieldSelectTheResponsibleDit()
                .selectTheNameAdminInTheSelectTheResponsibleDitField()
                .clickOnTheAdminCheckbox()
                .clickTheApplyButton()
                .checkWhatIsDisplayedUnderTheNameAdmin()
                .clickOnTheResetButton()
                .checkThatAllRegistriesAreDisplayed();
    }

    @Test
    @Comment(description = "Запускается только на пп, происходит создание, редактирование и удаление реестра")
    @OnPreprodAndStageAndLcsOnly
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Реестры")
    @AllureId("35156")
    @Owner("Gordienko")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization"), @Tag("onPreprodAndStageAndLcsOnly")})
    @DisplayName("Проверить редактирование раздела \"Реестры\"")
    @Description("Проверить, что реестр создаётся, редактируется и удаляется")
    void checkEditingOfTheRegistrySection() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .searchInNavigatorTree(String.valueOf(ADDING_MODIFYING_REGISTRY))
                .checkingTheDisplayOfTheFormAddingRegisterDirectory()
                .clickOnTheAddModifyRegistryDirectory()
                .makeSureThatTheAddModifyRegistryDirectoryIsOpen()
                .enterTheRegistryNameRegistryForAutotestsInTheEnterRegistryNameField()
                .enterTheIdentifierNameInTheEnterIdentifierField()
                .clickOnTheDropDownListSelectTheOwnerOfTheInformation()
                .selectFromTheDropDownListGlavarchivOfMoscow()
                .clickOnTheDropDownListSelectResponsiblePerson()
                .selectAdminFromTheDropDownList()
                .clickOnTheDropDownListSelectStatus()
                .selectActiveFromTheDropDownList()
                .clickOnTheSelectIconDropDownList()
                .selectDronePeachBackgroundFromTheDropDownList()
                .clickTheCheckboxTheRegistryIsSystem()
                .clickOnTheAddEditButton()
                .checkTheDisplayOfTheAddRemoveAccessButton()
                .clickOnTheUpdateButton()
                .clickOnTheNotSelectedButton()
                .enterTheNameRegistryForAutotestsInTheFindField()
                .inTheSearchClickOnTheRegistryRegistryForAutotests()
                .checkThatTheRegistryForAutotestsDirectoryIsOpen()
                .clearTheEnterIdField()
                .enterTheIdentifierNameInTheEnterIdentifierField888()
                .clickSecondTimeOnTheDropDownListInformationOwner()
                .selectTheNameMoscowResidentialDevelopmentRenovationFund()
                .clickOnTheAddEditButton()
                .checkTheDisplayOfTheAddRemoveAccessButton()
                .clickOnTheNavigatorButton()
                .enterTheNameOfTheDirectoryDictRegistersInTheFindObjectsField()
                .openTheDictRegistersDirectory()
                .checkThatTheRegistersDirectoryIsOpen()
                .clickTheMenuInTheNameField()
                .enterTheRegistryNameAutotestRegistryInTheFindField()
                .clickOnTheApplyFoundButton()
                .checkTheRegistryDisplayWithId888()
                .clickOnTheRegistryRegistryForAutotests()
                .clickOnTheDeleteItemButton()
                .makeSureTheDeleteElementsPopUpOpens()
                .clickOnTheYesDeleteButton()
                .clickOnTheYesSaveButton()
                .checkTheNotificationDataSaved()
                .checkTheRegistryDisplayWithId777()
                .clickTheUpdateButtonAgain()
                .clickTheMenuInTheNameField()
                .enterTheRegistryNameAutotestRegistryInTheFindField()
                .clickOnTheApplyFoundButton()
                .clickOnTheRegistryRegistryForAutotests()
                .clickOnTheDeleteItemButton()
                .makeSureTheDeleteElementsPopUpOpens()
                .clickOnTheYesDeleteButton()
                .clickOnTheYesSaveButton()
                .checkTheNotificationDataSaved()
                .verifyThatTheRegistryAutotestRegistryHasBeenCompletelyDeleted();
    }
}
