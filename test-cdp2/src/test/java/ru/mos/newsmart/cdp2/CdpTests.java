package ru.mos.newsmart.cdp2;

import helpers.junit.annotations.*;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import models.user.LoadTestUser;
import org.junit.jupiter.api.*;
import utils.testBase.Cdp2TestBase;

import static data.enums.NavigatorPageCdp2.*;
import static data.enums.Sidebar.OPPORTUNITIES;
import static data.enums.Sidebar.SERVICES_AND_FUNCTION;
import static org.apache.http.HttpStatus.SC_OK;

@ServiceUser
public class CdpTests extends Cdp2TestBase {
    LoadTestUser user = new LoadTestUser(3);
    LoadTestUser newUser = new LoadTestUser(6);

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
    @DisplayName("Авторизация")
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
    @Modules("Главная страница")
    @AllureId("29385")
    @Owner("Soldatov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Главная страница")
    @Description("Проверить отображения элементов Главной страницы")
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
    @DisplayName("Отображение формы Возможности")
    @Description("Проверить отображения формы Возможности")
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
    @DisplayName("Создание и редактирование госуслуги")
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
    @DisplayName("Редактирование госуслуги")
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
    @DisplayName("Поиск госуслуги")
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
    @DisplayName("Открытие карточки госуслуги")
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
    @DisplayName("Создание и редактирование госфункции")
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
    @DisplayName("Редактирование госфункции")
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
    @DisplayName("Поиск госфункции")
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
    @DisplayName("Открытие карточки госфункции")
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
    @DisplayName("Проверка работоспособности Главной страницы")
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
    @AllureId("28747")
    @Disabled
    @Defect({"https://itpm.mos.ru/browse/CDP-2015"})
    @Comment(description = "Есть платформенные проблемы с удалением тестовых данных. Будет решаться через СТП разработчика платформы")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверка функциональности раздела Возможности")
    @Description("Проверка отображения элементов интерфейса, работоспособности раздела, создание, запуск и редактирование возможности")
    void checkTheFunctionalityOfActionSection() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        formActionsPage
                .openFormActionsPage()
                .checkExistElements()
                .checkTheRedirectOfActionHyperlink()
                .checkFiltrationByActionNameField()
                .checkAddingActionInFavourites();
        mainPage
                .backToMainPage()
                .compareActualCounterOfFavouriteActionsBlock()
                .backToMainPage()
                .removeFavouriteActionFromBlock();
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
                .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_GOVERNMENT_FUNCTION))
                .openDictInSearchResult(String.valueOf(DICT_GF))
                .checkAndDeleteDictGfInForCreatedGf()
                .closeCurrentDictTabInNavigator();
        formAddingGfPage
                .openFormAddingGfPage()
                .shouldVisibleFormAddingGf()
                .createTestGf()
                .checkOfCreateGf()
                .getListOfNameGfInDictionary(SC_OK,String.valueOf(NEW_CREATED_GF));
        formGfRegisterPage
                .openFormGfRegisterPage()
                .shouldVisibleFormGfRegister()
                .shouldExistCreatedGf(String.valueOf(NEW_CREATED_GF))
                .openCreatedGf(String.valueOf(NEW_CREATED_GF))
                .shouldVisibleTitleOfCreatedGf()
                .checkOfCreatedGfFields();
        navigatorPage
                .openNavigatorPageCdp2()
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .searchInNavigatorTree(String.valueOf(EXT_DICTIONARY_DEFINITIONS))
                .openDictInSearchResult(String.valueOf(EXTDICT_DEFINITIONS))
                .checkExistCreatedDeployById()
                .backOnNavigatorSearchPage()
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
                .openCreatedActionInActionsPage()
                .shouldVisibleTitleOfCreatedAction()
                .checkOfCreatedActionFields()
                .clickLaunchButton()
                .openCreatedActionInActionsPage()
                .clickLaunchHistoryButton()
                .clickRegistryOfRunningActionsButton()
                .checkTableHasRecordOfRunningAction()
                .clickEditAppButton();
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
    @Component("Проверка общей работоспособности платформы (Системный навигатор)")
    @Modules("UI")
    @AllureId("28983")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверка работоспособности справочника")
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
    @DisplayName("Проверка работоспособности отчета")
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
    @Component("Функциональная проверка релиза и контента")
    @Modules("БП первичной регистрации")
    @AllureId("32706")
    @Owner("Kozlov")
    @Layer("UI")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Первичная регистрация пользователя")
    @Description("Проверить возможность регистрации нового пользователя как госслужащего на платформе ЕЦП2 с помощью учетной записи Судир")
    void checkingUserRegistration() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser()
                .checkAndDeleteDictNewUsersForExistedNewUser()
                .checkAndDeleteTestUserFromRolesAndUsersList();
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
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Функциональная проверка релиза и контента")
    @Modules("БП первичной регистрации")
    @AllureId("32707")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверка регистрации пользователя c повторным открытием окна обучения")
    @Description("Проверить возможность регистрации пользователя c закрытием модального окна обучения и последующим его повторным открытием.")
    void checkingUserRegistrationByReopeningTheTrainingWindow() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser()
                .checkAndDeleteDictNewUsersForExistedNewUser()
                .checkAndDeleteTestUserFromRolesAndUsersList();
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
                .checkAppearanceOfModalWindowWithDataFromSudir()
                .checkAutofillFieldsInUserRegistrationTask()
                .chooseOrganizationFromList()
                .clickOnConfirmButton()
                .checkWelcomeMessageOnMainPage();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Функциональная проверка релиза и контента")
    @Modules("БП первичной регистрации")
    @AllureId("32708")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверка регистрации пользователя c отметкой всех уведомлений как прочитанных")
    @Description("Проверить возможность регистрации нового пользователя, переход в раздел 'Новости и уведомления' и отметкой всех уведомлений как прочитанных")
    void checkingUserRegistrationWithMarkingAllNotificationsAsRead() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser()
                .checkAndDeleteDictNewUsersForExistedNewUser()
                .checkAndDeleteTestUserFromRolesAndUsersList();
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
                .markAllNotification();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Функциональная проверка релиза и контента")
    @Modules("БП первичной регистрации")
    @AllureId("32709")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверка появления уведомления об успешной регистрации нового пользователя")
    @Description("Проверить появление уведомления об успешной регистрации после успешной регистрации нового пользователя и закрытия всех модальных окон")
    void checkingNotificationAppearOfNewUserRegistration() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser()
                .checkAndDeleteDictNewUsersForExistedNewUser()
                .checkAndDeleteTestUserFromRolesAndUsersList();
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
                .checkAppearsNotificationOfSuccessfulRegistration();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Функциональная проверка релиза и контента")
    @Modules("БП первичной регистрации")
    @AllureId("32710")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверка открытия карточки уведомления об успешной регистрации")
    @Description("Проверить открытие карточки уведомления, с помощью нажатия на уведомление об успешной регистрации после успешной регистрации нового пользователя и закрытия всех модальных окон")
    void checkingNotificationCardOfSuccessfulRegistrationIsOpen() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser()
                .checkAndDeleteDictNewUsersForExistedNewUser()
                .checkAndDeleteTestUserFromRolesAndUsersList();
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
                .openNotificationOfSuccessfulRegistration();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Функциональная проверка релиза и контента")
    @Modules("БП первичной регистрации")
    @AllureId("32711")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверка заполнения карточки уведомления об успешной регистрации")
    @Description("Проверить заполнение карточки уведомления об успешной регистрации файлом обучения и описанием")
    void checkingTheCompletionOfNotificationCardOfSuccessfulRegistration() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser()
                .checkAndDeleteDictNewUsersForExistedNewUser()
                .checkAndDeleteTestUserFromRolesAndUsersList();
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
                .checkTheCompletionOfNotificationCard();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .deleteNewUserAccount();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Функциональная проверка релиза и контента")
    @Modules("БП первичной регистрации")
    @AllureId("32712")
    @Defect({"https://itpm.mos.ru/browse/CDP-2390"})
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверка маппинга атрибутов в справочник 'Пользователи'")
    @Description("Проверить заполнение атрибутов зарегистрированного пользователя в справочник 'Пользователи' после успешной регистрации")
    void checkingAttributeMappingInTheUsersDirectory() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearchOnSidebar()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser()
                .checkAndDeleteDictNewUsersForExistedNewUser()
                .checkAndDeleteTestUserFromRolesAndUsersList();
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
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .checkFilledAttributesAndDeleteNewUserAccountFromDictNewUsers()
                .deleteNewUserAccount();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Функциональная проверка релиза и контента")
    @Modules("БП первичной регистрации")
    @AllureId("32713")
    @Disabled
    @Comment(description = "Необходим рефакторинг в связи с изменением бизнес процесса")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверка отправки заявки на регистрацию пользователя без сведений о сотруднике")
    @Description("Проверить невозможность отправки заявки на регистрацию нового пользователя при удалении информации в полях раздела 'Сведения о сотруднике' и заполненной информацией в разделе 'Сведения об организации'")
    void checkingUserRegistrationWithoutEmployeeInformation() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkWelcomeMessageOnMainPage();
        formTasksPage
                .openFormTasksPage()
                .checkExistRegistrationTaskInTasksRegister()
                .checkExistRegistrationTaskInTasksRegister()
                .openRegistrationTask()
                .checkExistingModalWindowUserRegistrationTask()
                .takeTaskToWork()
                .checkAutofillFieldsInUserRegistrationTask()
                .fillRequiredFieldsInUserRegistrationTask()
                .chooseOrganizationFromList()
                .deleteRequiredFieldInUserRegistrationTask()
                .clickSendButton()
                .checkAppearNeedToFillRequiredFieldError();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .deleteNewUserAccount();
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Функциональная проверка релиза и контента")
    @Modules("БП первичной регистрации")
    @AllureId("32714")
    @Disabled
    @Comment(description = "Необходим рефакторинг в связи с изменением бизнес процесса")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверка регистрации пользователя c отправкой заявки на доработку и удалении сведений о сотруднике")
    @Description("Проверить создание заявки о регистрации нового пользователя, поступление задачи на проверку регистрации нового пользователя, отправка задачи на доработку, удаление информации в полях раздела 'Сведения о сотруднике' и попытка отправки заявки")
    void checkingUserRegistrationWithRevisionRequestAndDeleteEmployeeInformation() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .checkAndDeleteDictUsersHelloMessageForExistedNewUser();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkWelcomeMessageOnMainPage();
        formTasksPage
                .openFormTasksPage()
                .checkExistRegistrationTaskInTasksRegister()
                .checkExistRegistrationTaskInTasksRegister()
                .openRegistrationTask()
                .checkExistingModalWindowUserRegistrationTask()
                .takeTaskToWork()
                .checkAutofillFieldsInUserRegistrationTask()
                .fillRequiredFieldsInUserRegistrationTask()
                .chooseOrganizationFromList()
                .clickSendButton();
        mainPage
                .checkVisibleMessageForNewTestUser();
        formTasksPage
                .openFormTasksPage()
                .checkNotExistRegistrationTaskInNewTasksTab()
                .openCompletedTasksTab()
                .checkExistRegistrationTaskInCompletedTasksTab();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        formTasksPage
                .openFormTasksPage()
                .checkExistCheckingRegistrationTaskInTasksRegister()
                .openCheckingRegistrationTask()
                .checkExistingModalWindowCheckingRegistrationTask()
                .checkFilledFieldsInCheckingRegistrationTask()
                .takeTaskToWork()
                .checkFilledFieldsInCheckingRegistrationTask()
                .clickReturnForRevisionButton()
                .fillCommentField()
                .clickConfirmButton()
                .shouldVisibleTitleOfTasksSection();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser();
        formTasksPage
                .openFormTasksPage()
                .checkExistRegistrationTaskInTasksRegister()
                .openRegistrationTask()
                .checkExistingModalWindowUserRegistrationTask()
                .takeTaskToWork()
                .checkExistCommentInUserRegistrationTask()
                .checkFilledFieldsInUserRegistrationTask()
                .deleteRequiredFieldInUserRegistrationTask()
                .clickSendButton()
                .checkAppearNeedToFillRequiredFieldError();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .deleteNewUserAccount();
    }
}
