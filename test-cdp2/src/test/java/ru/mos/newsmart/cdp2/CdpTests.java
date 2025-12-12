package ru.mos.newsmart.cdp2;

import helpers.junit.annotations.*;
import io.qameta.allure.*;
import models.user.LoadTestUser;
import org.junit.jupiter.api.*;
import utils.testBase.Cdp2TestBase;

import static data.enums.NavigatorPageCdp2.*;
import static data.enums.NavigatorPageCdp2.DICTIONARY_REGISTRATION_USER_STATES;
import static data.enums.NavigatorPageCdp2.DICT_REG_USER_STATES;
import static data.enums.Sidebar.OPPORTUNITIES;
import static data.enums.Sidebar.SERVICES_AND_FUNCTION;
import static org.apache.http.HttpStatus.SC_OK;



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
                .getListOfNameGuInDictionary(SC_OK);
        formGuRegisterPage
                .openFormGuRegisterPage()
                .shouldVisibleFormGuRegister()
                .shouldExistCreatedGu()
                .openCreatedGu()
                .shouldVisibleTitleOfCreatedGu()
                .checkOfCreatedGuFields();
        formAddingGuPage
                .openFormAddingGuPage()
                .shouldVisibleFormAddingGu()
                .chooseOfCreatedGu()
                .checkOfCreateGu()
                .changeOfCreatedGuFields();
        formGuRegisterPage
                .openFormGuRegisterPage()
                .shouldVisibleFormGuRegister()
                .shouldExistCreatedGu()
                .openCreatedGu()
                .shouldVisibleTitleOfCreatedGu()
                .checkOfCreatedGuFields();
        navigatorCdp2Steps
                .getListOfNameGuInDictionary(SC_OK);
        navigatorPage
                .openNavigatorPageCdp2()
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_GOVERNMENT_SERVICE))
                .openDictInSearchResult(String.valueOf(DICT_GU))
                .checkAndDeleteDictGuInForCreatedGu();
        navigatorCdp2Steps
                .checkGuIsAbsentInDictionary(SC_OK);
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
                .getListOfNameGfInDictionary(SC_OK);
        formGfRegisterPage
                .openFormGfRegisterPage()
                .shouldVisibleFormGfRegister()
                .shouldExistCreatedGf()
                .openCreatedGf()
                .shouldVisibleTitleOfCreatedGf()
                .checkOfCreatedGfFields();
        formAddingGfPage
                .openFormAddingGfPage()
                .shouldVisibleFormAddingGf()
                .chooseOfCreatedGf()
                .checkOfCreateGf()
                .changeOfCreatedGfFields();
        formGfRegisterPage
                .openFormGfRegisterPage()
                .shouldVisibleFormGfRegister()
                .shouldExistCreatedGf()
                .openCreatedGf()
                .shouldVisibleTitleOfCreatedGf()
                .checkOfCreatedGfFields();
        navigatorCdp2Steps
                .getListOfNameGfInDictionary(SC_OK);
        navigatorPage
                .openNavigatorPageCdp2()
                .checkVisibleMessageOnNavigatorHomePage()
                .openNavigatorSearch()
                .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_GOVERNMENT_FUNCTION))
                .openDictInSearchResult(String.valueOf(DICT_GF))
                .checkAndDeleteDictGfInForCreatedGf();
        navigatorCdp2Steps
                .checkGfIsAbsentInDictionary(SC_OK);
    }

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Проверка проектной разработки на платформе")
    @Modules("Главная страница")
    @Defect({"https://itpm.mos.ru/browse/CDP-1932"})
    @AllureId("28225")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @Comment("В данный момент отсутствует проверка актуального количества задач в блоке 'Задачи', реализовать на данном этапе почти невозможно")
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
    @Comment("Есть платформенные проблемы с удалением тестовых данных. Будет решаться через СТП разработчика платформы")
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
                .getListOfNameGfInDictionary(SC_OK);
        formGfRegisterPage
                .openFormGfRegisterPage()
                .shouldVisibleFormGfRegister()
                .shouldExistCreatedGf()
                .openCreatedGf()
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
        /*modellerPage
                .openModellerPage()
                .checkAndDeleteOfUploadedDeploy();*/// 3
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
/*    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Функциональная проверка релиза и контента")
    @Modules("БП первичной регистрации")
    @AllureId("27346")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Заполнить заявку о регистрации нового пользователя")
    @Description("Проверить появление задачи на регистрацию нового пользователя, заполнение заявки на регистрацию")
    void checkingTheFunctionalityOfTheRegistrySection() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .checkAndDeleteDictRegUsersStatesForExistedNewUser();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateForNewTestUser()
                .checkNotificationAfterRefreshButton();
        formTasksPage
                .openFormTasksPage()
                .checkExistRegistrationTaskInTasksRegister()
                .openRegistrationTask()
                .checkExistingModalWindowUserRegistrationTask()
                .takeTaskToWork()
                .checkAutofillFieldsInUserRegistrationTask()
                .fillRequiredFieldsInUserRegistrationTask()
                .clickSendButton();
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkAlertMessage();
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
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .deleteNewUserAccount();
    }*/

    @Test
    @Epic("ОАСИ")
    @Feature("CDP2")
    @Story("Платформа")
    @Component("Функциональная проверка релиза и контента")
    @Modules("БП первичной регистрации")
    //@AllureId("27347")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверка регистрации пользователя")
    @Description("Проверить создание заявки о регистрации нового пользователя, поступление задачи на проверку регистрации нового пользователя, утверждение заявки, проверка утверждения заявки.")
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
                .checkAndDeleteDictRegUsersStatesForExistedNewUser();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateForNewTestUser()
                .checkNotificationAfterRefreshButton()
                .checkPresenceOfInformationPlateWithNeedToSubmitApplicationMessage();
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
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateWithMessageOfSuccessfulSending();
                //.checkAlertMessage();//уведомления сломаны?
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
                .clickApproveButton()
                .shouldVisibleTitleOfTasksSection();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateWithSuccessfulCompleteOfRegistration();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        mainPage
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .checkDictRegUsersStatesForExistedNewUserAndRoleAssignment();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkActualDateOfMainPage()
                .checkSystemLinkBlockOfMainPage()
                .checkTasksBlockExist()
                .checkNewsBlockExist();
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
    //@AllureId("27347")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверка регистрации пользователя c отправкой заявки на доработку")
    @Description("Проверить создание заявки о регистрации нового пользователя, поступление задачи на проверку регистрации нового пользователя, отправка задачи на доработку, редактирование и утверждение заявки, проверка утверждения заявки.")
    void checkingUserRegistrationWithRevisionRequest() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .checkAndDeleteDictRegUsersStatesForExistedNewUser();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateForNewTestUser()
                .checkNotificationAfterRefreshButton()
                .checkPresenceOfInformationPlateWithNeedToSubmitApplicationMessage();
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
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateWithMessageOfSuccessfulSending();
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
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateWithNeedToReviseMessage();
        formTasksPage
                .openFormTasksPage()
                .checkExistRegistrationTaskInTasksRegister()
                .openRegistrationTask()
                .checkExistingModalWindowUserRegistrationTask()
                .takeTaskToWork()
                .checkExistCommentInUserRegistrationTask()
                .checkFilledFieldsInUserRegistrationTask()
                .makeChangesToEmployeeInformationInRegistrationTask()
                .clickSendButton();
//Должно ли быть сообщение после отправки заявки после доработки?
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
                .clickApproveButton()
                .shouldVisibleTitleOfTasksSection();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateWithSuccessfulCompleteOfRegistration();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser();
        mainPage
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .checkDictRegUsersStatesForExistedNewUserAndRoleAssignment();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkActualDateOfMainPage()
                .checkSystemLinkBlockOfMainPage()
                .checkTasksBlockExist()
                .checkNewsBlockExist();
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
    //@AllureId("27347")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверка регистрации пользователя c отправкой заявки на доработку без заполнения комментария")
    @Description("Проверить создание заявки о регистрации нового пользователя, поступление задачи на проверку регистрации нового пользователя, отправка задачи на доработку без заполнения комментария")
    void checkingUserRegistrationWithRevisionRequestWithoutFillCommentField() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .checkAndDeleteDictRegUsersStatesForExistedNewUser();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateForNewTestUser()
                .checkNotificationAfterRefreshButton()
                .checkPresenceOfInformationPlateWithNeedToSubmitApplicationMessage();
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
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateWithMessageOfSuccessfulSending();
        //.checkAlertMessage();//уведомления сломаны?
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
                .clickConfirmButtonWithoutFillCommentField();
        mainPage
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
    //@AllureId("27348")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверка регистрации пользователя c отклонением заявки на регистрацию")
    @Description("Проверить создание заявки о регистрации нового пользователя, поступление задачи на проверку регистрации нового пользователя, отклонение заявки на регистрацию")
    void checkingUserRegistrationWithRejectRequestOfRegistration() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .checkAndDeleteDictRegUsersStatesForExistedNewUser();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateForNewTestUser()
                .checkNotificationAfterRefreshButton()
                .checkPresenceOfInformationPlateWithNeedToSubmitApplicationMessage();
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
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateWithMessageOfSuccessfulSending();;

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
                .clickRejectButton()
                .fillCommentField()
                .clickConfirmRejectButton()
                .shouldVisibleTitleOfTasksSection();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateWithRejectionOfRegistration();
        loginPage
                .closeBrowser();
        mainPage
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
    //@AllureId("27348")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверка регистрации пользователя c отклонением заявки на регистрацию без заполнения комментария")
    @Description("Проверить создание заявки о регистрации нового пользователя, поступление задачи на проверку регистрации нового пользователя, отклонение заявки на регистрацию без заполнения комментария")
    void checkingUserRegistrationWithRejectRequestOfRegistrationWithoutFillCommentField() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .checkAndDeleteDictRegUsersStatesForExistedNewUser();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateForNewTestUser()
                .checkNotificationAfterRefreshButton()
                .checkPresenceOfInformationPlateWithNeedToSubmitApplicationMessage();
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
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateWithMessageOfSuccessfulSending();;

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
                .clickRejectButton()
                .clickConfirmRejectButtonWithoutFillCommentField();
        mainPage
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
    //@AllureId("27349")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверка отправки заявки на регистрацию пользователя без выбора организации")
    @Description("Проверить невозможность отправки заявки на регистрацию нового пользователя без заполнения сведений об организации")
    void checkingUserRegistrationWithoutSelectingOrganization() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .checkAndDeleteDictRegUsersStatesForExistedNewUser();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateForNewTestUser()
                .checkNotificationAfterRefreshButton()
                .checkPresenceOfInformationPlateWithNeedToSubmitApplicationMessage();
        formTasksPage
                .openFormTasksPage()
                .checkExistRegistrationTaskInTasksRegister()
                .checkExistRegistrationTaskInTasksRegister()
                .openRegistrationTask()
                .checkExistingModalWindowUserRegistrationTask()
                .takeTaskToWork()
                .checkAutofillFieldsInUserRegistrationTask()
                .fillRequiredFieldsInUserRegistrationTask()
                .clickSendButton()
                .checkAppearNeedToFillRequiredFieldError();
        mainPage
                .checkThatNoVisibleMessageOnMainPage();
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
    //@AllureId("27349")
    @Owner("Kozlov")
    @Layer("UI")
    @Tags({@Tag("preprodCdpV2"), @Tag("cdp_2"), @Tag("autorization")})
    @DisplayName("Проверка отправки заявки на регистрацию пользователя без сведений о сотруднике и организации")
    @Description("Проверить невозможность отправки заявки на регистрацию нового пользователя при удалении информации в полях раздела 'Сведения о сотруднике' и не заполненной информацией в разделе 'Сведения об организации'")
    void checkingUserRegistrationWithoutEmployeeAndOrganizationInformation() {
        loginPage
                .openAutorizationPageWithGosSudirCdp2()
                .checkBasicButtonsAndLinksOnLoginPage()
                .authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        mainPage
                .checkVisibleMessageForTestUser()
                .clickEditAppButton();
        navigatorPage
                .checkVisibleMessageOnNavigatorHomePage()
                .checkAndDeleteDictRegUsersStatesForExistedNewUser();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateForNewTestUser()
                .checkNotificationAfterRefreshButton()
                .checkPresenceOfInformationPlateWithNeedToSubmitApplicationMessage();
        formTasksPage
                .openFormTasksPage()
                .checkExistRegistrationTaskInTasksRegister()
                .checkExistRegistrationTaskInTasksRegister()
                .openRegistrationTask()
                .checkExistingModalWindowUserRegistrationTask()
                .takeTaskToWork()
                .checkAutofillFieldsInUserRegistrationTask()
                .fillRequiredFieldsInUserRegistrationTask()
                .deleteRequiredFieldInUserRegistrationTask()
                .clickSendButton()
                .checkAppearNeedToFillRequiredFieldError();
        mainPage
                .checkThatNoVisibleMessageOnMainPage();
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
    //@AllureId("27349")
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
                .checkAndDeleteDictRegUsersStatesForExistedNewUser();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateForNewTestUser()
                .checkNotificationAfterRefreshButton()
                .checkPresenceOfInformationPlateWithNeedToSubmitApplicationMessage();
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
        mainPage
                .checkThatNoVisibleMessageOnMainPage();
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
    //@AllureId("27347")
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
                .checkAndDeleteDictRegUsersStatesForExistedNewUser();
        loginPage
                .closeBrowser()
                .openAutorizationPageWithGosSudirCdp2()
                .authorizationInGovernmentEmployee(newUser.getLogin(), newUser.getPassword());
        mainPage
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateForNewTestUser()
                .checkNotificationAfterRefreshButton()
                .checkPresenceOfInformationPlateWithNeedToSubmitApplicationMessage();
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
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateWithMessageOfSuccessfulSending();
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
                .checkVisibleMessageForNewTestUser()
                .checkPresenceOfInformationPlateWithNeedToReviseMessage();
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
        mainPage
                .checkThatNoVisibleMessageOnMainPage();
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
