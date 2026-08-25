package pages.cdp2;

import com.codeborne.selenide.*;
import data.enums.ModellerPageCdp2;
import data.enums.NavigatorPageCdp2;
import io.qameta.allure.Step;
import org.openqa.selenium.Keys;
import utils.testBase.Cdp2TestBaseForPages;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;

import static com.codeborne.selenide.ClickOptions.usingDefaultMethod;
import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selectors.byTitle;
import static com.codeborne.selenide.Selenide.*;
import static config.ConfigHelper.getWebUrlNavigatorCdp2;
import static data.enums.ModellerPageCdp2.*;
import static data.enums.NavigatorPageCdp2.*;
import static java.time.Duration.ofSeconds;
import static org.apache.http.HttpStatus.SC_OK;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static pages.cdp2.ModellerPage.deployId;
import static utils.TimeoutProviderForDifferentEnvironments.*;


public class NavigatorPage extends Cdp2TestBaseForPages {
    private static final SelenideElement
            enterToNavigatorSearch = $(".home__main__item__icon.home__icon__navigator"),
            enterToNavigatorSearchSidebar = $("div.sidebar__controls__item button[tab-controls='navigator']"),
            searchField = $("input[placeholder='Найти объекты']"),
            rolesAndUsersRegisterButton = $("button.sidebar__roles"),
            titleAllRoles = $("label[title='roleManagement.allUsers']"),
            createDropDownButton = $("button.ui-add__trigger"),
            createFolderButton = $("button.ui-add__dropdown__item div.md-objecttype-folder"),
            createDictionaryButton = $("button.ui-add__dropdown__item div.md-objecttype-dictionary"),
            createReportButton = $("button.ui-add__dropdown__item div.md-objecttype-report"),
            createdNewItem = $("button.-focused"),
            createdNewDictionary = $("button.-focused div.ui-object__name"),
            nameFieldOfCreatedNewItem = $("input.rowControlName"),
            operatingOrganisationRole = $(byText("Эксплуатирующая организация (ЭО)")),
            constructorButton = $(byText("Конструктор")),
            doneButton = $("div.custom-dialog__footer button.btn-primary"),
            doneButtonInReportConstructorWindow = $("div.window-footer button.btn-primary"),
            headerOfReportTable = $("div.ag-header-container"),
            reportTable = $("div.ag-center-cols-clipper"),
            addedAttributeInColumn = $x("//span[text()='Тест']"),
            constructorModalWindow = $("ngb-modal-window div.modal-content"),
            constructorModalWindowInReport = $("div.modal-content"),
            addNewAttributeString = $("div.dictionary-constructor__add"),
            nameOfAttribute = $("input[title='Новый атрибут 4']"),
            codeOfAttribute = $("input[title='CODE_4']"),
            searchInUsersListField = $("div.edit__top__right input.ui-input"),
            tableOfUsers = $("div.users-table cdk-virtual-scroll-viewport"),
            resultSearchDict = $(".navigator__search_results__item__name"),
            dictBpInNavigatorSearch = $("a[title='01. Реестр возможностей']"),
            nameOfCreatedGuInDict = $("div[title='Госуслуга для автотестов']"),
            nameOfCreatedGfInDict = $("div[title='Госфункция для автотестов']"),
            buttonDeleteElement = $("button[title='Удалить элемент']"),
            deleteElementFromRootFolderButton = $("div.navigator__main__toolbar button[title='Удалить']"),
            buttonConfirmDeleteElement = $(".btn-red"),
            modalWindowOfDeleteElement = $("h4.modal-title"),
            buttonSaveChangeOfDict = $(".trvi-save"),
            refreshOfDictButton = $("div.edit__top span.trvi-refresh"),
            refreshOfRootFolderButton = $("button.trvi-refresh"),
            refreshOfRolesAndUsersSectionButton = $("div.left-panel span.trvi-refresh"),
            headerHoverOfIDColumn = $("span[title='2']"),
            headerHoverOf2Column = $$("bsc-ui-header-group-cell.ag-header-cell-sortable").findBy(text("2")),
            headerHoverOf4Column = $$("bsc-ui-header-group-cell.ag-header-cell-sortable").findBy(text("4")),
            headerHoverOf5Column = $$("bsc-ui-header-group-cell.ag-header-cell-sortable").findBy(text("5")),
            headerHoverOf7Column = $$("bsc-ui-header-group-cell.ag-header-cell-sortable").findBy(text("7")),
            headerHoverOf9Column = $$("bsc-ui-header-group-cell.ag-header-cell-sortable").findBy(text("9")),
            sortByRealIdButton = headerHoverOf2Column.$("span.ag-icon-menu"),
            sortByLoginButton = headerHoverOf2Column.$("span.ag-icon-menu"),
            sortByTaskButton = headerHoverOf9Column.$("span.ag-icon-menu"),
            sortByProcButton = headerHoverOf2Column.$("span.ag-icon-menu"),
            sortByIdentifierButton = headerHoverOfIDColumn.parent().$("span.ag-icon-menu"),
            sortByIdBusinessProcessButton = headerHoverOf5Column.$("span.ag-icon-menu"),
            sortByTaskDescriptionButton = headerHoverOf5Column.$("span.ag-icon-menu"),
            sortByNameOfBusinessProcessButton = headerHoverOf4Column.$("span.ag-icon-menu"),
            searchFieldInColumn = $("input[placeholder='Найти']"),
            fieldOfAllElementsInFiltrationWindowOfColumn = $("bsc-ui-treeview.treeview_distinct"),
            thirdElementInFiltrationWindowOfColumn = $("bsc-ui-treeview.treeview_distinct div[itemid='3']"),
            secondElementInFiltrationWindowOfColumn = $("bsc-ui-treeview.treeview_distinct div[itemid='2']"),
            backToNavigationPageButton = $("button.sidebar__navigate"),
            applyFoundButtonInSearchMenu = $("bsc-ui-column-context-menu.columnContextMenu button.btn-primary"),
            emptySpaceOnLines = $("div.ag-header-viewport"),
            applyButtonInSearchMenu = $(byText("Применить")),
            chooseFoundedElementsInSearchMenu = $(byText("Выбрать найденные")),
            formAddingOppText = $(".bs-text-ex__h3"),
            nameOfProcessField = $x("//p[contains(text(), 'Наименование процесса*')]" +
                    "/ancestor::div[contains(@class, 'justify-content-between')]//input[@placeholder='Введите значение']"),
            nameOfTaskField = $x("//p[contains(text(), 'Наименование задачи*')]" +
                    "/ancestor::div[contains(@class, 'justify-content-start')]//input[@placeholder='Введите значение']"),
            numberOfPerformanceField = $x("//p[contains(text(), 'Количество исполнителей*')]" +
                    "/ancestor::div[contains(@class, 'justify-content-start')]//input[@placeholder='Введите значение']"),
            descriptionOfProcessField = $x("//p[contains(text(), 'Описание процесса*')]" +
                    "/ancestor::div[contains(@class, 'justify-content-between')]//textarea[@placeholder='Введите значение']"),
            descriptionOfTaskField = $x("//p[contains(text(), 'Описание задачи')]" +
                    "/ancestor::div[contains(@class, 'justify-content-start')]//textarea[@placeholder='Введите значение']"),
            plannedDurationField = $x("//p[contains(text(), 'Планируемая длительность*')]" +
                    "/ancestor::div[contains(@class, 'justify-content-start')]//input[@placeholder='Введите значение']"),
            taskIdInProcessDiagramField = $x("//p[contains(text(), 'ID задачи на схеме процесса (из Camunda)*')]" +
                    "/ancestor::div[contains(@class, 'justify-content-start')]//input[@placeholder='Введите значение']"),
            taskFormCodeField = $x("//p[contains(text(), 'Код формы задачи*')]" +
                    "/ancestor::div[contains(@class, 'justify-content-start')]//input[@placeholder='Введите значение']"),
            descriptionOfResultField = $x("//p[contains(text(), 'Описание результата*')]" +
                    "/ancestor::div[contains(@class, 'justify-content-between')]//textarea[@placeholder='Введите значение']"),
            listOfRegulatoryLegalActsField = $x("//p[contains(text(), 'Перечень нормативных правовых актов, регулирующих исполнение процесса')]" +
                    "/ancestor::div[contains(@class, 'justify-content-between')]//textarea[@placeholder='Введите значение']"),
            processExecutionTimeField = $x("//p[contains(text(), 'Cроки исполнения процесса')]" +
                    "/ancestor::div[contains(@class, 'justify-content-between')]//input[@placeholder='Введите значение']"),
            idVersionOfProcessField = $x("//p[contains(text(), 'Идентификатор версии процесса (схемы из Camunda)')]" +
                    "/ancestor::div[contains(@class, 'justify-content-between')]//input[@placeholder='Введите значение']"),
            associatedGuGfField = $$("div").filterBy(Condition.text("Связанная ГУ/ГФ"))
                    .first()
                    .$$("a")
                    .findBy(Condition.text("Выберите значение")),
            chooseAssociatedGuGf = $(byText("Госфункция")),
            associatedGfField = $$("div").filterBy(Condition.text("Связанная госфункция*"))
                    .first()
                    .$$("a")
                    .findBy(Condition.text("Выберите значение")),
            chooseCreatedGf = $("div.cdk-overlay-pane").$(byText("Автогосфункция")),
            searchFieldOfExistedGf = $("div.cdk-overlay-pane input[placeholder = 'Найти']"),
            responsibleOrganizationsField = $$("div").filterBy(Condition.text("Ответственные организации*"))
                    .first()
                    .$$("a")
                    .findBy(Condition.text("Выберите значение")),
            chooseResponsibleOrganization = $(byText("Главархив Москвы")),
            chooseLaunchOrganization = $("div[title = 'Правительство Москвы']"),
            processOwnerField = $$("div").filterBy(Condition.text("Владелец процесса*"))
                    .first()
                    .$$("a")
                    .findBy(Condition.text("Выберите значение")),
            searchFieldInOwnerList = $("input[placeholder='Найти']"),
            launchOrganizationField = $$("div").filterBy(Condition.text("Организации запуска"))
            .first()
            .$$("a")
            .findBy(Condition.text("Выберите значение")),
            chooseOperatingOrganizationRoleOwner = $(byTitle("Сороквосемь Сороквосемь Отчество")),
            chooseEmployeeOfExecutiveAuthorityRoleOwner = $(byTitle("Сороксемь Сороксемь ")),
            informationSystemField = $$("div").filterBy(Condition.text("Информационная система"))
                    .first()
                    .$$("a")
                    .findBy(Condition.text("Выберите значение")),
            chooseInformationSystem = $(byText("ОАСИ Москомархитектуры")),
            objectGroupField = $$("div").filterBy(Condition.text("Группа объектов*"))
                    .first()
                    .$$("a")
                    .findBy(Condition.text("Выберите значение")),
            objectGroupSearchField = $("div.cdk-overlay-pane input[placeholder = 'Найти']"),
            chooseAccessType = $(byText("Доступен всем пользователям платформы")),
            chooseObjectGroup = $("div.cdk-overlay-pane").$(byText("Тестовые БП")),
            accessTypeField = $$("div").filterBy(Condition.text("Тип доступа*"))
                    .first()
                    .$$("a")
                    .findBy(Condition.text("Выберите значение")),
            iconField = $$("div").filterBy(Condition.text("Иконка*"))
                    .first()
                    .$$("a")
                    .findBy(Condition.text("Выберите значение")),
            chooseIcon = $(byText("Автомобиль, салатовый фон")),
            statusOfProcessField = $$("div").filterBy(Condition.text("Статус процесса*"))
                    .first()
                    .$$("a")
                    .findBy(Condition.text("Выберите значение")),
            chooseStatusOfProcess = $(byText("Активен")),
            typeOfAssignOfPerformerField = $$("div").filterBy(Condition.text("Тип назначения исполнителя*"))
                    .first()
                    .$$("a")
                    .findBy(Condition.text("Выберите значение")),
            selectFromListTypeOfAssignOfPerformer = $(byText("Выбор из списка")),
            launchInitiatorTypeOfAssignOfPerformer = $(byText("Инициатор запуска")),
            manualLaunchOfActionCheckbox = $$("input.formly-checkbox__control").last(),
            useGeneralRuleForCalculatingDeadlinesCheckbox = $(byText("Используется общее правило расчета дедлайнов")),
            stepIsAFormOfOpportunityLaunchCheckbox = $(byText("Шаг является формой запуска возможности")),
            addOrChangeProcessButton = $("button.btn-type-main"),
            addOrChangeFirstTaskButton = $("button.btn-type-basic",1),
            addOrChangeSecondTaskButton = $("button.btn-type-basic",0),
            selectorOfActions = $("a.selector-parameters-item__value.selector-parameters-combo__value"),
            versionOfProcess = $("label.bs-text-ex__descr"),
            creatingDateOfProcess = $("label.bs-text-ex__descr", 1),
            informationAboutTasksOfProcessBlock = $("h4.expander__title"),
            nameOfFirstCreatedTaskInListOfTasks = $("div[title='Задача для автотестов №1']"),
            nameOfSecondCreatedTaskInListOfTasks = $("div[title='Задача для автотестов №2']"),
            modalWindowOfSelectedUser = $("div.modal-content"),
            roleOfSelectedUser = $("div.role"),
            usersAttributesTab = $(byText("Пользовательские атрибуты")),
            closeButtonOfModalWindowOfSelectedUser = modalWindowOfSelectedUser.$(byText("Закрыть")),
            usersAttributesList = $("div.ag-center-cols-container"),
            cellOfDescriptionOfCreatedTasksInDict = $("div.ag-cell-not-inline-editing[unselectable='on'][col-id='column_4']"),
            cellOfNameOfCreatedBPInDict = $("div.ag-cell-not-inline-editing[unselectable='on'][col-id='column_3']"),
            cellOfProcOfCreatedProcessInDict = $("div.ag-cell-not-inline-editing[unselectable='on'][col-id='column_1']"),
            closeRoleAndUsersTabButton = $("button[tab-controls='roleManagement'] + button.tabs__item__cross"),
            completeThePublicationProcessButton = $(byText("Завершить публикацию процесса")),
            columnsTab = $(byText("Столбцы")),
            paramsTab = $(byText("Параметры")),
            linesTab = $x("//a[text()='Строки']"),
            paramsCenterPanel = $("div#params div.constructor-center-panel label.title-label"),
            addButtonInParamsCenterPanel = $("div#params div.constructor-center-panel span.trvi-add"),
            newAddedParameter = $("div[title='Новое значение']"),
            selectedNewAddedParameter = $("div[title='Новое значение'] div.checked"),
            nameOfNewAddedParameter = $("div.name input.ui-input"),
            selectorOfTypeAddedParameter = $("div.combo a.selector-parameters-item__value"),
            canHaveEmptyValueCheckBoxAddedParameter = $("bsc-ui-checkbox[title='Может иметь пустые значения']"),
            enableCheckBoxOfCanHaveEmptyValueCheckBoxAddedParameter = $("bsc-ui-checkbox[title='Может иметь пустые значения'] div.checked"),
            selectStringOfTypeAddedParameter = $("div[itemid='String']"),
            backToRootFolderButton = $("em.trvi-home"),
            openMainPageAppButton = $("button[title='Открыть приложение']"),
            addElementButton = $("button[title='Добавить элемент']"),
            createdFolderInRootFolder = $("button[title='Папка для автотестов']"),
            titleOfCreatedDictionary = $("label[title='Справочник для авто теста']"),
            titleOfCreatedReport = $("label[title='Отчет для авто теста']"),
            createdDictInTreeOfDicts = $("div#rows div[title='Справочник для авто теста']"),
            rowAttributeIdentifier = $("div[title='Идентификатор']"),
            rowAttributeName = $("div[title='Наименование']"),
            rowAttributeOrder = $("div[title='Порядок']"),
            rowAttributeParent = $("div[title='Родитель']"),
            rowAttributeTest = $("div[title='Тест']"),
            areaFieldToDropInRows = $("div#rows div.pivot-treeview"),
            addedDictInAreasOfLinesTab = $("div#rows div.pivot-treeview div[title='Справочник для авто теста']"),
            selectedAddedDictInAreasOfLinesTab = $("div#rows div.pivot-treeview div.cell-check"),
            selectorOfFilterAttributeOfLinesTab = $("div.flex-grow-2 a[title='Не выбран']"),
            configuredSelectorOfFilterAttributeOfLinesTab = $("div.flex-grow-2 a[title='Идентификатор']"),
            setOfFilterAttributeOfLinesTab = $("div.selector-parameters__body div[title='Идентификатор']"),
            selectorOfFilterConditionOfLinesTab = $("a[title='Равно']"),
            setOfFilterConditionOfLinesTab = $("div[title='В коллекции']"),
            configuredSelectorOfFilterConditionOfLinesTab = $("a[title='В коллекции']"),
            selectorOfFilterTypeOfLinesTab = $("div[title='Значение']"),
            setOfFilterTypeOfLinesTab = $("div[title='Параметр']"),
            configuredSelectorOfFilterTypeOfLinesTab = $("div.selector-parameters-item div[title='Параметр']"),
            selectorOfParameterTypeOfLinesTab = $("div.filter__td__control a[title='Не выбран']"),
            setOfParameterTypeOfLinesTab = $("div.selector-parameters-attribute div[title='Идентификатор']"),
            configuredParameterTypeOfLinesTab = $("div.filter__td__control a[title='Идентификатор']"),
            threeDotsButtonFilterOfLinesTab = $("button.filter__icon"),
            setOfParameterSkipEmptyValuesFilterOfLinesTab = $x("//span[text()='Пропускать пустые значения']"),
            groupingBlockOfParameterSkipEmptyValuesFilterOfLinesTab = $("div.grouping-block__line"),
            identifierFilterOfReport = $("div.panel-parameters label.parameter__label"),
            identifierFilterInputFieldOfReport = $("div.panel-parameters input.ng-pristine"),
            emptySpace = $("div.formula__input"),
            filterButtonInAddedDict = $("div.buttons button.buttons__right"),
            deleteButtonInSelectedUserModalWindow = $x("//button[text()='Удалить']"),
            enabledFilterButtonInAddedDict = $("div.buttons button.buttons__right"),
            addFilterButtonInAddedDict = $("bsc-ui-elements-panel#elements div.ui-toolbar span.trvi-add"),
            filterPanelInAddedDict = $("div.filter-panel"),
            areaFieldToDropInColumns = $("div#columns div.pivot-treeview"),
            processInSearchField = $("div.selector-parameters-item__item[title='Процесс для автотестов']"),
            procFieldInAddedElement = $("div.ag-cell-range-selected[unselectable='on'][col-id='column_1']"),
            loginCellOfDictNewUsers = $("div.ag-cell-not-inline-editing[unselectable='on'][col-id='column_1']"),
            surnameCellOfDictNewUsers = $("div.ag-cell-not-inline-editing[unselectable='on'][col-id='column_2']"),
            nameCellOfDictNewUsers = $("div.ag-cell-not-inline-editing[unselectable='on'][col-id='column_3']"),
            patronymicCellOfDictNewUsers = $("div.ag-cell-not-inline-editing[unselectable='on'][col-id='column_4']"),
            organizationCellOfDictNewUsers = $("div.ag-cell-not-inline-editing[unselectable='on'][col-id='column_6']"),
            roleCellOfDictNewUsers = $("div.ag-cell-not-inline-editing[unselectable='on'][col-id='column_9']"),
            filtrationModalWindow = $("bsc-ui-column-context-menu.columnContextMenu"),
            loadingIndicator = $("div.edit__main div.loading-indicator"),
            loadingIndicatorInLinesTab = $("div.dictElementsContainer div.loading-indicator"),
            loadingIndicatorInRootFolder = $("div.navigator__main__content div.loading-indicator"),
            cancelButton = $x("//button[contains(text(), 'Отмена')]"),
            welcomeMessage = $("h1.home__title"),
            enterTheDirectoryNameFormAddingRegisterInTheFindObjectsField = $("input[placeholder='Найти объекты']"),
            checkingTheDisplayOfTheFormAddingRegisterDirectory = $("span.navigator__search_results__item__name"),
            clickOnTheAddModifyRegistryDirectory = $(byText("Добавление/изменение реестра")),
            makeSureThatTheAddModifyRegistryDirectoryIsOpen = $(".bs-text-ex__h3.ng-star-inserted"),
            enterTheRegistryNameRegistryForAutotestsInTheEnterRegistryNameField = $("input[placeholder='Введите наименование реестра']"),
            enterTheIdentifierNameInTheEnterIdentifierField = $("input[placeholder='Введите идентификатор']"),
            clickOnTheDropDownListSelectTheOwnerOfTheInformation = $(byText("Выберите обладателя информации")),
            selectFromTheDropDownListGlavarchivOfMoscow = $(byText("Главархив Москвы")),
            clickOnTheDropDownListSelectResponsiblePerson = $(byText("Выберите ответственного")),
            selectAdminFromTheDropDownList = $(byText("admin admin")),
            clickOnTheDropDownListSelectStatus = $(byText("Выберите статус")),
            selectActiveFromTheDropDownList = $(byText("Активен")),
            clickOnTheSelectIconDropDownList = $(byText("Выберите иконку")),
            selectDronePeachBackgroundFromTheDropDownList = $(byText("Дрон, персиковый фон")),
            clickTheCheckboxTheRegistryIsSystem = $(".no-height.ng-valid"),
            clickOnTheAddEditButton = $(".btn.btn-type-main"),
            enterTheNameOfTheDirectoryDictRegistersInTheFindObjectsField = $("input[placeholder='Найти объекты']"),
            openTheDictRegistersDirectory = $(byText("DICT_REGISTERS")),
            checkThatTheRegistersDirectoryIsOpen = $("div.editable label[title='Реестры']"),
            enterTheRegistryNameAutotestRegistryInTheFindField = $(".autofilter_search.ng-pristine"),
            clickOnTheApplyFoundButton = $(byText("Применить найденные")),
            clickOnTheRegistryRegistryForAutotests = $("div[title='Реестр для автотестов']"),
            clickOnTheDeleteItemButton = $("button.ui-iconbutton[title='Удалить элемент']"),
            makeSureTheDeleteElementsPopUpOpens = $(byText("Удаление элементов")),
            clickOnTheYesDeleteButton = $(byText("Да, удалить")),
            clickOnTheYesSaveButton = $("button[title='Сохранить']"),
            clickOnTheNavigatorButton = $(".tab-link.sidebar__button.sidebar__navigate"),
            enterTheNameRegistryForAutotestsInTheFindField = $(".selector-parameters__search.ng-valid"),
            inTheSearchClickOnTheRegistryRegistryForAutotests = $(byText("Реестр для автотестов")),
            checkThatTheRegistryForAutotestsDirectoryIsOpen = $(byText("Реестр для автотестов")),
            clearTheEnterIdField = $("input[placeholder='Введите идентификатор']"),
            checkTheRegistryDisplayWithId888 = $(byText("888")),
            checkTheRegistryDisplayWithId777 = $(byText("777")),
            verifyThatTheRegistryAutotestRegistryHasBeenCompletelyDeleted = $(byText("Реестр для автотестов")),
            selectTheNameMoscowResidentialDevelopmentRenovationFund = $(byText("Московский фонд реновации жилой застройки")),
            checkTheNotificationDataSaved =

                    $(byText("Данные сохранены"));

    private static final ElementsCollection
            stackOfCreatedProcess = $$("div[title='Процесс для автотестов']"),
            clickTheUpdateButtonAgain = $$(".ui-iconbutton__icon.trvi-refresh"),
            clickOnTheNotSelectedButton = $$("a.selector-parameters-item__value"),
            addedGUIDInstanceOfActionInColumn = $$("div.ag-cell-not-inline-editing[unselectable='on'][col-id='column_3']"),
            usersWhoEndedTaskInColumn = $$("div.ag-cell-not-inline-editing[unselectable='on'][col-id='column_6']"),
            tasksGUIDInstanceOfActionInColumn = $$("div.ag-cell-not-inline-editing[unselectable='on'][col-id='column_9']"),
            descriptionsOfCreatedTasksInDict = $$x("//div[contains(text(), 'FromAutotest')]"),
            clickOnTheUpdateButton = $$(".ui-iconbutton__icon.trvi-refresh"),
            nameOfCreatedProcessInDict = $$x("//div[contains(text(), 'Процесс для автотестов')]"),
            typeOfDataAttribute = $$("a[title='Строка']"),
            stackOfAddedElements = $$("div[title='Новый элемент']"),
            closeTabButton = $$("button.tabs__item__cross"),
            checkTheDisplayOfTheAddRemoveAccessButton = $$(".btn.btn-type-main.medium.no-width.no-height"),
            clickSecondTimeOnTheDropDownListInformationOwner = $$(".selector-parameters-item__value.selector-parameters-combo__value.ng-star-inserted"),
            clickTheMenuInTheNameField = $$(".ag-header-icon.ag-header-cell-menu-button[ref='eMenu']");


    static String valueOfDescriptionOfProcess;
    static String valueOfDescriptionOfTask;
    static String valueOfDescriptionOfResult;
    static String valueOfListOfRegulatoryLegalActs;


    @Step("Открыть страницу навигатора на портале ЕЦП 2.0")
    public NavigatorPage openNavigatorPageCdp2() {
        open(getWebUrlNavigatorCdp2());
        return this;
    }

    @Step("Проверить приветственное сообщение после успешного входа в навигатор авторизованным пользователем")
    public NavigatorPage checkVisibleMessageOnNavigatorHomePage() {
        welcomeMessage.shouldHave(text("Добро пожаловать"), uiTimeout());
        return this;
    }

    @Step("Открыть Менеджер объектов платформы")
    public NavigatorPage openNavigatorSearch() {
        enterToNavigatorSearch.click();
        searchField.should(exist);
        return this;
    }

    @Step("Открыть Менеджер объектов платформы на боковой панели")
    public NavigatorPage openNavigatorSearchOnSidebar() {
        enterToNavigatorSearchSidebar.click();
        searchField.should(exist);
        return this;
    }

    @Step("Проверка роли пользователя (ЭО)")
    public NavigatorPage checkUserRole() {
        rolesAndUsersRegisterButton.click();
        operatingOrganisationRole.shouldBe(visible).click();
        searchInUsersListField.setValue(valuesOfProcess.getOperatingOrganizationRoleOwnerLogin());
        tableOfUsers.shouldHave(text(valuesOfProcess.getOperatingOrganizationRoleOwnerLogin()));
        return this;
    }

    @Step("Проверка наличия нового пользователя в разделе 'Роли и пользователи' и его удаление")
    public NavigatorPage checkAndDeleteTestUserFromRolesAndUsersList(String login) {
        rolesAndUsersRegisterButton.click();
        titleAllRoles.shouldBe(visible);
        searchInUsersListField.setValue(login);
        sleep(3000);
        boolean isNewUserPresent = tableOfUsers.has(text(login));
        if (isNewUserPresent) {
            tableOfUsers.shouldHave(text(login));
            $("div[title='" + login.toLowerCase() + "']").shouldBe(visible).doubleClick();
            modalWindowOfSelectedUser.shouldHave(text(String.valueOf(NavigatorPageCdp2.HEADER_OF_SELECTED_USER_MODAL_WINDOW)));
            deleteButtonInSelectedUserModalWindow.click();
            buttonConfirmDeleteElement.click();
            modalWindowOfSelectedUser.shouldNotBe(visible);
            waitAfterDeleteUser();
        }
        return this;
    }

    @Step("Создать папку для тестирования в корневой директории")
    public NavigatorPage createTestFolderInRootDirectory() {
        createDropDownButton.click();
        createFolderButton.shouldBe(visible).click();
        createdNewItem.shouldBe(visible).click();
        nameFieldOfCreatedNewItem.shouldBe(visible).setValue(String.valueOf(NAME_OF_FOLDER)).pressEnter();
        createdFolderInRootFolder.shouldBe(visible);
        searchInNavigatorTree(String.valueOf(NAME_OF_FOLDER));
        openDictInSearchResult(String.valueOf(NAME_OF_FOLDER));
        return this;
    }

    @Step("Создать справочник в тестовой папке")
    public NavigatorPage createDictInTestFolder() {
        createDropDownButton.click();
        createDictionaryButton.shouldBe(visible).click();
        createdNewItem.shouldBe(visible).click();
        nameFieldOfCreatedNewItem.shouldBe(visible).setValue(String.valueOf(NAME_OF_DICT)).pressEnter();
        return this;
    }

    @Step("Создать отчет в тестовой папке")
    public NavigatorPage createReportInTestFolder() {
        createDropDownButton.click();
        createReportButton.shouldBe(visible).click();
        createdNewItem.shouldBe(visible).click();
        nameFieldOfCreatedNewItem.shouldBe(visible).setValue(String.valueOf(NAME_OF_REPORT)).pressEnter();
        return this;
    }

    @Step("Открыть созданный справочник")
    public NavigatorPage openCreatedDict() {
        createdNewDictionary.doubleClick();
        checkNameOfCreatedDict();
        return this;
    }

    @Step("Открыть созданный отчет")
    public NavigatorPage openCreatedReport() {
        createdNewDictionary.doubleClick();
        checkNameOfCreatedReport();
        return this;
    }

    @Step("Нажать на кнопку 'Конструктор' в созданном справочнике")
    public NavigatorPage clickOnConstructorButtonInCreatedDict() {
        constructorButton.shouldBe(visible).click();
        constructorModalWindow.shouldBe(visible).shouldHave(text(String.valueOf(DICTIONARY_CONSTRUCTOR)));
        clickOnAddNewAttributeString();
        fillingFields();
        clickOnDoneButton();
        return this;
    }

    @Step("Нажать на кнопку 'Конструктор' в созданном отчете")
    public NavigatorPage clickOnConstructorButtonInCreatedReport() {
        constructorButton.shouldBe(visible).click();
        constructorModalWindowInReport.shouldBe(visible).shouldHave(text(String.valueOf(REPORT_CONSTRUCTOR)));
        return this;
    }

    @Step("Нажать на строку 'Добавить новый атрибут'")
    public NavigatorPage clickOnAddNewAttributeString() {
        addNewAttributeString.click();
        constructorModalWindow.shouldBe(visible).shouldHave(text(String.valueOf(DICTIONARY_CONSTRUCTOR)));
        return this;
    }

    @Step("Перетащить созданный тестовый справочник 'Справочник для авто теста' в поле 'Области'")
    public NavigatorPage dragTheCreatedTestDictIntoAreaField() {
        createdDictInTreeOfDicts.shouldBe(visible).doubleClick();
        areaFieldToDropInRows.shouldHave(text(String.valueOf(NAME_OF_DICT)));
        return this;
    }

    @Step("Перетащить атрибуты строк из вкладки 'Столбцы' в поле 'Области'")
    public NavigatorPage dragRowAttributesToAreaFieldOnColumnsTab() {
        clickOnColumnsTab();
        sleep(2000);
        dragAttributeToAreaField(rowAttributeIdentifier, String.valueOf(DRAGGED_ATTRIBUTE_IDENTIFIER));
        dragAttributeToAreaField(rowAttributeName, String.valueOf(DRAGGED_ATTRIBUTE_NAME));
        dragAttributeToAreaField(rowAttributeOrder, String.valueOf(DRAGGED_ATTRIBUTE_ORDER));
        dragAttributeToAreaField(rowAttributeParent, String.valueOf(DRAGGED_ATTRIBUTE_PARENT));
        dragAttributeToAreaField(rowAttributeTest, String.valueOf(DRAGGED_ATTRIBUTE_TEST));
        return this;
    }

    @Step("Нажать на вкладку 'Столбцы'")
    public NavigatorPage clickOnColumnsTab() {
        columnsTab.click();
        return this;
    }

    @Step("Нажать на вкладку 'Параметры'")
    public NavigatorPage clickOnParamsTab() {
        paramsTab.click();
        return this;
    }

    @Step("Нажать на вкладку 'Строки'")
    public NavigatorPage clickOnLinesTab() {
        linesTab.click();
        return this;
    }

    @Step("Открыть Конструктор отчета на вкладке 'Параметры'")
    public NavigatorPage openConstructorReportOnParamsTab() {
        clickOnParamsTab();
        paramsCenterPanel.shouldHave(text("Параметры"));
        return this;
    }

    @Step("Открыть меню настройки фильтров на вкладке 'Строки'")
    public NavigatorPage openFilterSettingsMenuOnLinesTab() {
        clickOnLinesTab();
        addedDictInAreasOfLinesTab.shouldBe(visible).click();
        loadingIndicatorInLinesTab.shouldNotBe(visible, uiTimeout());
        checkDictIsSelected();
        return this;
    }

    public NavigatorPage checkDictIsSelected() {
        boolean isSelected;
        try {
            selectedAddedDictInAreasOfLinesTab.shouldHave(cssClass("checked"), ofSeconds(3));
            isSelected = true;
        } catch (AssertionError e) {
            isSelected = false;
        }
        if (isSelected) {
            filterButtonInAddedDict.shouldBe(visible, ofSeconds(3)).click();
            checkFilterButtonIsEnabled();
            return this;
        } else {
            addedDictInAreasOfLinesTab.click();
            checkDictIsSelected();
            return this;
        }
    }

    public NavigatorPage checkFilterButtonIsEnabled() {
        try {
            enabledFilterButtonInAddedDict.shouldHave(cssClass("active"), ofSeconds(5));
            addFilterButtonInAddedDict.shouldBe(visible, ofSeconds(3)).click();
            filterPanelInAddedDict.shouldHave(text("Атрибут"));
        } catch (AssertionError e) {
            filterButtonInAddedDict.shouldBe(visible, ofSeconds(3)).click();
            return checkFilterButtonIsEnabled();
        }
        return this;
    }

    @Step("Настроить фильтр на вкладке 'Строки'")
    public NavigatorPage setUpFilterOnLinesTab() {
        selectorOfFilterAttributeOfLinesTab.shouldBe(visible).click();
        setOfFilterAttributeOfLinesTab.shouldBe(visible).click();
        configuredSelectorOfFilterAttributeOfLinesTab.shouldHave(text(String.valueOf(NavigatorPageCdp2.NAME_OF_PARAMETER)));
        selectorOfFilterConditionOfLinesTab.shouldBe(visible).click();
        setOfFilterConditionOfLinesTab.shouldBe(visible).click();
        configuredSelectorOfFilterConditionOfLinesTab.shouldBe(visible);
        selectorOfFilterTypeOfLinesTab.shouldBe(visible).click();
        setOfFilterTypeOfLinesTab.shouldBe(visible).click();
        configuredSelectorOfFilterTypeOfLinesTab.shouldBe(visible);
        selectorOfParameterTypeOfLinesTab.shouldBe(visible).click();
        setOfParameterTypeOfLinesTab.shouldBe(visible).click();
        configuredParameterTypeOfLinesTab.shouldBe(visible);
        return this;
    }

    @Step("Включить пропуск пустых значений на настроенном фильтре")
    public NavigatorPage enableSkippingEmptyValuesOnConfiguredFilter() {
        threeDotsButtonFilterOfLinesTab.click();
        setOfParameterSkipEmptyValuesFilterOfLinesTab.shouldBe(visible).click();
        groupingBlockOfParameterSkipEmptyValuesFilterOfLinesTab.shouldBe(visible);
        return this;
    }

    @Step("Проверить отображение фильтра 'Идентификатор' и элементов справочника")
    public NavigatorPage checkDisplayOfIdentifierFilterAndElementsOfDict() {
        loadingIndicator.shouldNotBe(visible, uiTimeout());
        identifierFilterOfReport.shouldBe(visible).shouldHave(text(String.valueOf(NavigatorPageCdp2.NAME_OF_PARAMETER)));
        checkTheReportDisplaysElementsAndAttributesOfTestDict();
        return this;
    }

    @Step("В параметре 'Идентификатор' ввести существующий идентификатор")
    public NavigatorPage enterInIdentifierParameterFilterAnExistingIdentifier() {
        identifierFilterInputFieldOfReport.setValue(String.valueOf(NavigatorPageCdp2.THIRD_ELEMENT_ID));
        emptySpace.click();
        loadingIndicator.shouldNotBe(visible, ofSeconds(5));
        sleep(2);
        return this;
    }

    @Step("Проверить что в отчете остался только элемент с указанным идентификатором")
    public NavigatorPage checkThatOnlyTheElementWithTheSpecifiedIDRemainsInTheReport() {
        headerHoverOfIDColumn.shouldBe(visible).hover().click();
        sortByIdentifierButton.click();
        fieldOfAllElementsInFiltrationWindowOfColumn.shouldBe(visible);
        thirdElementInFiltrationWindowOfColumn.shouldBe(visible, uiTimeout());
        secondElementInFiltrationWindowOfColumn.shouldNotBe(visible);
        emptySpace.click();
        return this;
    }

    @Step("Добавление нового параметра")
    public NavigatorPage addNewParameter() {
        addButtonInParamsCenterPanel.shouldBe(visible).click();
        newAddedParameter.shouldBe(visible);
        checkParameterIsSelected();
        nameOfNewAddedParameter.shouldBe(visible).setValue(String.valueOf(NAME_OF_PARAMETER));
        selectorOfTypeAddedParameter.shouldBe(visible).click();
        selectStringOfTypeAddedParameter.shouldBe(visible).click();
        selectorOfTypeAddedParameter.shouldBe(visible).shouldHave(text(String.valueOf(TYPE_OF_PARAMETER)));
        canHaveEmptyValueCheckBoxAddedParameter.shouldBe(visible).click();
        enableCheckBoxOfCanHaveEmptyValueCheckBoxAddedParameter.shouldBe(visible);
        return this;
    }

    public NavigatorPage checkParameterIsSelected() {
        boolean isSelected;
        try {
            selectedNewAddedParameter.shouldNot(exist, ofSeconds(3));
            isSelected = true;
        } catch (AssertionError e) {
            isSelected = false;
        }
        if (isSelected) {
            newAddedParameter.click();
        }
        return this;
    }

    @Step("Перенос атрибута {attr} в поле 'Области'")
    public NavigatorPage dragAttributeToAreaField(SelenideElement attr, String valueInArea) {
        attr.doubleClick(usingDefaultMethod());
        areaFieldToDropInColumns.shouldHave(text(valueInArea));
        return this;
    }

    @Step("Заполнить поля")
    public NavigatorPage fillingFields() {
        nameOfAttribute.setValue(String.valueOf(NAME_OF_ATTRIBUTE));
        codeOfAttribute.setValue(String.valueOf(CODE_OF_ATTRIBUTE));
        typeOfDataAttribute.last().should(exist);
        return this;
    }

    @Step("Нажать на кнопку 'Готово'")
    public NavigatorPage clickOnDoneButton() {
        doneButton.click();
        addedAttributeInColumn.shouldBe(visible);
        return this;
    }

    @Step("Нажать на кнопку 'Готово' для закрытия окна конструктора отчета")
    public NavigatorPage clickOnDoneButtonToCloseReportConstructorWindow() {
        doneButtonInReportConstructorWindow.click();
        loadingIndicator.shouldNotBe(visible, ofSeconds(10));
        return this;
    }

    @Step("Сохранить отчет")
    public NavigatorPage saveReport() {
        buttonSaveChangeOfDict.click();
        return this;
    }

    @Step("Проверить что в отчете отображаются элементы и атрибуты тестового справочника")
    public NavigatorPage checkTheReportDisplaysElementsAndAttributesOfTestDict() {
        headerOfReportTable.shouldHave(text(String.valueOf(ATTRIBUTE_IDENTIFIER)))
                .shouldHave(text(String.valueOf(ATTRIBUTE_NAME)))
                .shouldHave(text(String.valueOf(ATTRIBUTE_ORDER)))
                .shouldHave(text(String.valueOf(ATTRIBUTE_PARENT)))
                .shouldHave(text(String.valueOf(ATTRIBUTE_TEST)));

        headerOfReportTable.shouldHave(text(String.valueOf(ATTRIBUTE_ORDER)));
        headerOfReportTable.shouldHave(text(String.valueOf(ATTRIBUTE_PARENT)));
        headerOfReportTable.shouldHave(text(String.valueOf(ATTRIBUTE_TEST)));
        reportTable.shouldHave(text(String.valueOf(DEFAULT_NEW_ELEMENT_NAME)));
        reportTable.shouldHave(text(String.valueOf(SECOND_ELEMENT_ID)));
        reportTable.shouldHave(text(String.valueOf(THIRD_ELEMENT_ID)));
        return this;
    }

    @Step("Нажать на кнопку '+' три раза для добавления трех элементов")
    public NavigatorPage clickOnAddButtonThreeTimesForAddThreeElements() {
        clickAddElementButton();
        clickAddElementButton();
        clickAddElementButton();
        stackOfAddedElements.shouldHave(size(3));
        return this;
    }

    @Step("Нажать кнопку 'Сохранить'")
    public NavigatorPage clickOnSaveButton() {
        buttonSaveChangeOfDict.click();
        loadingIndicator.shouldNotBe(visible, ofSeconds(10));
        refreshOfDictButton.shouldBe(visible).click();
        loadingIndicator.shouldNotBe(visible, ofSeconds(10));
        return this;
    }

    @Step("Выделить ячейку добавленного элемента и нажать кнопку 'Удалить'")
    public NavigatorPage selectCellOfAddedElementAndClickOnDeleteButton() {
        sleep(1000);
        stackOfAddedElements.first().shouldBe(visible).click();
        sleep(1000);
        boolean isDisabled;
        try {
            buttonDeleteElement.shouldNotHave(attribute("disabled"), ofSeconds(2));
            isDisabled = true;
        } catch (AssertionError e) {
            isDisabled = false;
        }
        if (isDisabled) {
            buttonDeleteElement.click();
            buttonConfirmDeleteElement.click();
        } else {
            stackOfAddedElements.first().shouldBe(visible).click();
            buttonDeleteElement.shouldNotHave(attribute("disabled"), ofSeconds(2)).click();
            buttonConfirmDeleteElement.click();
        }
        return this;
    }

    @Step("Сохранить справочник")
    public NavigatorPage saveTheDictionary() {
        buttonSaveChangeOfDict.click();
        loadingIndicator.shouldNotBe(visible, ofSeconds(10));
        refreshOfDictButton.shouldBe(visible).click();
        loadingIndicator.shouldNotBe(visible, ofSeconds(10));
        stackOfAddedElements.shouldHave(size(2));
        return this;
    }

    @Step("Проверить название справочника")
    public NavigatorPage checkNameOfCreatedDict() {
        titleOfCreatedDictionary.shouldBe(visible);
        return this;
    }

    @Step("Проверить название отчета")
    public NavigatorPage checkNameOfCreatedReport() {
        loadingIndicator.shouldNotBe(visible, ofSeconds(10));
        titleOfCreatedReport.shouldBe(visible);
        return this;
    }

    @Step("Вернуться в корневую папку")
    public NavigatorPage backToRootFolder() {
        backToRootFolderButton.click();
        return this;
    }

    @Step("Проверка на наличие созданного тестового справочника и папки и их удаление")
    public NavigatorPage checkAndDeleteCreatedTestDictAndFolder() {
        refreshOfRootFolderButton.shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
        loadingIndicatorInRootFolder.shouldNotBe(visible, ofSeconds(10));
        searchInNavigatorTree(String.valueOf(NAME_OF_FOLDER));
        boolean isExist;
        try {
            resultSearchDict.shouldHave(text(String.valueOf(NAME_OF_FOLDER)));
            isExist = true;
        } catch (AssertionError e) {
            isExist = false;
        }
        if (isExist) {
            backToRootFolder();
            deleteTestFolderFromRootFolder();
            checkAndDeleteCreatedTestDictAndFolder();
        }
        return this;
    }

    @Step("Удаление тестовой папки из корневой папки")
    public NavigatorPage deleteTestFolderFromRootFolder() {
        boolean isExist;
        try {
            createdFolderInRootFolder.shouldBe(visible).click();
            isExist = true;
        } catch (AssertionError e) {
            isExist = false;
        }
        if (isExist) {
            deleteElementFromRootFolderButton.shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
            modalWindowOfDeleteElement.should(exist).shouldHave(text(String.valueOf(DELETING_MODAL_WINDOW)));
            buttonConfirmDeleteElement.click();
            loadingIndicatorInRootFolder.shouldNotBe(visible, ofSeconds(10));
            refreshOfRootFolderButton.shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
            loadingIndicatorInRootFolder.shouldNotBe(visible, ofSeconds(10));
            checkAndDeleteCreatedTestDictAndFolder();
        }
        return this;
    }

    @Step("Возврат на страницу навигации")
    public NavigatorPage backOnNavigatorSearchPage() {
        backToNavigationPageButton.click();
        searchField.should(exist);
        return this;
    }

    @Step("Очистить поле поиска \"Найти объекты\" и ввести значение '{dictCode}'")
    public NavigatorPage searchInNavigatorTree(String dictCode) {
        searchField.shouldBe(visible).clear();
        searchField.shouldBe(visible).setValue(dictCode);
        return this;
    }

    @Step("Открыть найденный в результатах поиска справочник '{dictName}'")
    public NavigatorPage openDictInSearchResult(String dictName) {
        resultSearchDict
                .shouldHave(text(dictName))
                .shouldBe(visible)
                .should(exist)
                .doubleClick();
        return this;
    }

    @Step("Открыть найденный в результатах поиска справочник '{dictName}'")
    public NavigatorPage openDictBP() {
        dictBpInNavigatorSearch.shouldBe(visible).click();
        dictBpInNavigatorSearch.doubleClick();
        return this;
    }

    @Step("Проверка справочника \"DICT_GU\" на наличие созданных госуслуг 'Госуслуга для автотестов' и их удаление")
    public NavigatorPage checkAndDeleteDictGuInForCreatedGu() {
        if (navigatorCdp2Steps.checkCreatedGuInDictionary(SC_OK)) {
            nameOfCreatedGuInDict.should(Condition.exist);
            deleteCreatedGu();
        }
        return this;
    }

    @Step("Проверка справочника \"DICT_GU\" на наличие созданных госуслуг 'Госуслуга для автотестов' и их удаление")
    public NavigatorPage preCheckAndDeleteDictGuInForCreatedGu() {
        if (navigatorCdp2Steps.checkCreatedGuInDictionary(SC_OK)) {
            openNavigatorPageCdp2()
                    .checkVisibleMessageOnNavigatorHomePage()
                    .openNavigatorSearch()
                    .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_GOVERNMENT_SERVICE))
                    .openDictInSearchResult(String.valueOf(DICT_GU))
                    .checkAndDeleteDictGuInForCreatedGu();
        }
        return this;
    }

    @Step("Проверка справочника \"DICT_GF\" на наличие созданных госфункций 'Госфункция для автотестов' и их удаление")
    public NavigatorPage checkAndDeleteDictGfInForCreatedGf() {
        if (navigatorCdp2Steps.checkCreatedGfInDictionary(SC_OK)) {
            nameOfCreatedGfInDict.should(Condition.exist);
            deleteCreatedGf();
        }
        return this;
    }

    @Step("Предварительная проверка справочника \"DICT_GF\" на наличие созданных госфункций 'Госфункция для автотестов' и их удаление")
    public NavigatorPage preCheckAndDeleteDictGfInForCreatedGf() {
        if (navigatorCdp2Steps.checkCreatedGfInDictionary(SC_OK)) {
            openNavigatorPageCdp2()
                    .checkVisibleMessageOnNavigatorHomePage()
                    .openNavigatorSearch()
                    .searchInNavigatorTree(String.valueOf(DICTIONARY_OF_GOVERNMENT_FUNCTION))
                    .openDictInSearchResult(String.valueOf(DICT_GF))
                    .checkAndDeleteDictGfInForCreatedGf();
        }
        return this;
    }

    @Step("Удаление учетной записи нового пользователя")
    public NavigatorPage deleteNewUserAccount(String login) {
        if (navigatorCdp2Steps.checkNewUserLoginInDictionaryUsersHelloMessage(SC_OK, login)) {
            checkAndDeleteDictUsersHelloMessageForExistedNewUser(login)
                    .checkAndDeleteDictNewUsersForExistedNewUser(login)
                    .deleteNewUserFromRolesAndUsersSection(login)
                    .waitAfterDeleteUser();
        }
        return this;
    }


    @Step("Удалить нового пользователя из списка раздела 'Роли и пользователи'")
    public NavigatorPage deleteNewUserFromRolesAndUsersSection(String login) {
        rolesAndUsersRegisterButton.click();
        titleAllRoles.shouldBe(visible);
        searchInUsersListField.setValue(login);
        boolean isNewUserPresent = tableOfUsers.has(text(login));
        if (isNewUserPresent) {
            tableOfUsers.shouldHave(text(login), uiTimeout());
            $("div[title='" + login.toLowerCase() + "']").shouldBe(visible).doubleClick();
            modalWindowOfSelectedUser.shouldHave(text(String.valueOf(NavigatorPageCdp2.HEADER_OF_SELECTED_USER_MODAL_WINDOW)));
            deleteButtonInSelectedUserModalWindow.click();
            buttonConfirmDeleteElement.click();
            modalWindowOfSelectedUser.shouldNotBe(visible);
        } else {
            refreshOfRolesAndUsersSectionButton.click();
            tableOfUsers.shouldHave(text(login));
            $("div[title='" + login.toLowerCase() + "']").shouldBe(visible).doubleClick();
            modalWindowOfSelectedUser.shouldHave(text(String.valueOf(NavigatorPageCdp2.HEADER_OF_SELECTED_USER_MODAL_WINDOW)));
            deleteButtonInSelectedUserModalWindow.click();
            buttonConfirmDeleteElement.click();
            modalWindowOfSelectedUser.shouldNotBe(visible);
        }
        return this;
    }

    @Step("Проверить соответствие значений атрибутов в карточке нового пользователя")
    public NavigatorPage checkMatchingAttributeValuesInNewUserCard(String login) {
        rolesAndUsersRegisterButton.click();
        titleAllRoles.shouldBe(visible);
        searchInUsersListField.setValue(login);
        tableOfUsers.shouldHave(text(login));
        $("div[title='" + login.toLowerCase() + "']").shouldBe(visible).doubleClick();
        modalWindowOfSelectedUser.shouldHave(text(String.valueOf(NavigatorPageCdp2.HEADER_OF_SELECTED_USER_MODAL_WINDOW)));
        usersAttributesTab.click();
        usersAttributesList.shouldHave(text(valuesOfTasksFields.getPatronymicOfNewUser()));
        usersAttributesList.shouldHave(text(valuesOfTasksFields.getCompanyName()));
        closeButtonOfModalWindowOfSelectedUser.click();
        return this;
    }

    @Step("Проверка назначения новому пользователю роли 'Сотрудник ОИВ'")
    public NavigatorPage checkTheAssignmentToNewUserOIVEmployeeRole(String login) {
        rolesAndUsersRegisterButton.click();
        titleAllRoles.shouldBe(visible);
        searchInUsersListField.setValue(login);
        tableOfUsers.shouldHave(text(login));
        $("div[title='" + login.toLowerCase() + "']").shouldBe(visible).doubleClick();
        modalWindowOfSelectedUser.shouldHave(text(String.valueOf(NavigatorPageCdp2.HEADER_OF_SELECTED_USER_MODAL_WINDOW)));
        roleOfSelectedUser.shouldHave(text(String.valueOf(NavigatorPageCdp2.OIV_EMPLOYEE_USER_ROLE)));
        closeButtonOfModalWindowOfSelectedUser.click();
        return this;
    }

    @Step("Проверить наличие пользователя в списке раздела 'Роли и пользователи'")
    public NavigatorPage checkIfUserListedInRolesAndUsersSection(String login) {
        rolesAndUsersRegisterButton.click();
        titleAllRoles.shouldBe(visible);
        searchInUsersListField.setValue(login);
        tableOfUsers.shouldHave(text(login));
        $("div[title='" + login.toLowerCase() + "']").shouldBe(visible);
        return this;
    }

    @Step("Проверка справочника \"Dict_users_helloMessage\" на наличие учетной записи нового пользователя и его удаление")
    public NavigatorPage checkAndDeleteDictUsersHelloMessageForExistedNewUser(String login) {
        if (navigatorCdp2Steps.checkNewUserLoginInDictionaryUsersHelloMessage(SC_OK, login)) {
            searchInNavigatorTree(String.valueOf(DICTIONARY_USERS_HELLOMESSAGE))
                    .openDictInSearchResult(String.valueOf(DICT_USERS_HELLOMESSAGE))
                    .searchAndDeleteAccountRecordFromDictUsersHelloMessage(login)
                    .checkAndDeleteDictUsersHelloMessageForExistedNewUser(login)
                    .closeCurrentDictTabInNavigator();
        }
        return this;
    }

    @Step("Проверка справочника \"dict_new_users\" на наличие учетной записи нового пользователя и его удаление")
    public NavigatorPage checkAndDeleteDictNewUsersForExistedNewUser(String login) {
        if (navigatorCdp2Steps.checkNewUserLoginInDictionaryNewUsers(SC_OK, login)) {
            searchInNavigatorTree(String.valueOf(DICTIONARY_NEW_USERS))
                    .openDictInSearchResult(String.valueOf(DICT_NEW_USERS))
                    .searchAndDeleteAccountRecordFromDictNewUsers(login)
                    .closeCurrentDictTabInNavigator()
                    .checkAndDeleteDictNewUsersForExistedNewUser(login);
        }
        return this;
    }

    @Step("Проверка справочника \"dict_new_users\" на наличие учетной записи нового пользователя, наличие атрибутов и его удаление")
    public NavigatorPage checkAndDeleteDictNewUsersForExistedNewUserAndHavingAttributes(String login) {
        if (navigatorCdp2Steps.checkNewUserLoginInDictionaryUsersHelloMessage(SC_OK, login)) {
            searchInNavigatorTree(String.valueOf(DICTIONARY_NEW_USERS))
                    .openDictInSearchResult(String.valueOf(DICT_NEW_USERS))
                    .checkFilledAttributesOfNewUserAndDeleteFromDictNewUsers(login)
                    .closeCurrentDictTabInNavigator();
        }
        return this;
    }

    @Step("Проверка справочника \"dict_new_users\" на наличие строки с логином учетной записи нового пользователя")
    public NavigatorPage checkingDictNewUsersForRowContainingLoginOfNewUser(String login) {
        if (navigatorCdp2Steps.checkNewUserLoginInDictionaryUsersHelloMessage(SC_OK, login)) {
            searchInNavigatorTree(String.valueOf(DICTIONARY_NEW_USERS))
                    .openDictInSearchResult(String.valueOf(DICT_NEW_USERS))
                    .searchForNewUserAccountInDictNewUsersDirectory(login)
                    .closeCurrentDictTabInNavigator();
        }
        return this;
    }

    @Step("Ожидание после удаления пользователя для появления плашки")
    public NavigatorPage waitAfterDeleteUser() {
        boolean isTextPresent = titleAllRoles
                .has(text("Все пользователи"));
        if (isTextPresent) {
            try {
                titleAllRoles.shouldNotHave(text("Все пользователи"),
                        ofSeconds(80));
            } catch (AssertionError ignored) {
            }
        }
        return this;
    }

    @Step("Удаление созданной госуслуги 'Госуслуга для автотестов' из справочника \"DICT_GU\"")
    public NavigatorPage deleteCreatedGu() {
        while (navigatorCdp2Steps.checkCreatedGuInDictionary(SC_OK)) {
            while (nameOfCreatedGuInDict.exists()) {
                nameOfCreatedGuInDict.click();
                buttonDeleteElement.click();
                buttonConfirmDeleteElement.click();
                buttonSaveChangeOfDict.click();
            }
        }
        nameOfCreatedGuInDict.shouldNot(exist);
        return this;
    }

    @Step("Проверить название заголовка формы 'Добавление/изменение процесса '")
    public NavigatorPage shouldVisibleFormAddingOpp() {
        formAddingOppText.shouldHave(text("Добавление/изменение процесса"));
        return this;
    }

    @Step("Ввести в поле 'Наименование процесса' наименование 'Процесс для автотестов'")
    public NavigatorPage enterNameOfProcess() {
        nameOfProcessField.setValue(valuesOfProcess.getNameOfProcess());
        return this;
    }

    @Step("Ввести в поле 'Наименование задачи' наименование '{taskName}'")
    public NavigatorPage enterNameOfTask(String taskName) {
        nameOfTaskField.setValue(taskName);
        return this;
    }

    @Step("Ввести в поле 'Описание процесса' тестовое значение")
    public NavigatorPage enterDescriptionOfProcess() {
        valueOfDescriptionOfProcess = valuesOfProcess.getDescriptionOfProcess();
        descriptionOfProcessField.setValue(valueOfDescriptionOfProcess);
        return this;
    }

    @Step("Ввести в поле 'Описание задачи' тестовое значение")
    public NavigatorPage enterDescriptionOfTask() {
        valueOfDescriptionOfTask = valuesOfProcess.getDescriptionOfTask();
        descriptionOfTaskField.setValue(valueOfDescriptionOfTask);
        return this;
    }

    @Step("Ввести в поле 'Количество исполнителей' тестовое значение")
    public NavigatorPage enterNumberOfPerformance() {
        numberOfPerformanceField.setValue(valuesOfProcess.getNumberOfPerformance());
        return this;
    }

    @Step("Ввести в поле 'Описание результата' тестовое значение")
    public NavigatorPage enterDescriptionOfResult() {
        valueOfDescriptionOfResult = valuesOfProcess.getDescriptionOfResult();
        descriptionOfResultField.setValue(valueOfDescriptionOfResult);
        return this;
    }

    @Step("Ввести в поле 'Перечень нормативных правовых актов, регулирующих исполнение процесса' тестовое значение")
    public NavigatorPage enterListOfRegulatoryLegalActs() {
        valueOfListOfRegulatoryLegalActs = valuesOfProcess.getListOfRegulatoryLegalActs();
        listOfRegulatoryLegalActsField.setValue(valueOfListOfRegulatoryLegalActs);
        return this;
    }

    @Step("Ввести в поле 'Cроки исполнения процесса (количество дней)' значение '10'")
    public NavigatorPage enterProcessExecutionTime() {
        processExecutionTimeField.setValue(valuesOfProcess.getProcessExecutionTime());
        return this;
    }

    @Step("Ввести в поле 'Планируемая длительность' значение '1'")
    public NavigatorPage enterPlannedDuration() {
        plannedDurationField.setValue(valuesOfProcess.getPlannedDuration());
        return this;
    }

    @Step("Ввести в поле 'Идентификатор версии процесса (схемы из Camunda)*' id деплоя")
    public NavigatorPage enterIdVersionOfProcess() {
        idVersionOfProcessField.setValue(String.valueOf(ModellerPageCdp2.DEPLOY_ID));
        return this;
    }

    @Step("Ввести в поле 'ID задачи на схеме процесса (из Camunda)' значение '{taskId}'")
    public NavigatorPage enterTaskIdInProcessDiagram(String taskId) {
        taskIdInProcessDiagramField.setValue(taskId);
        return this;
    }

    @Step("Ввести в поле 'Код формы задачи' значение '{taskFormCode}'")
    public NavigatorPage enterTaskFormCode(String taskFormCode) {
        taskFormCodeField.setValue(taskFormCode);
        return this;
    }

    @Step("Выбрать в поле 'Связанная ГУ/ГФ' значение 'Госфункция'")
    public NavigatorPage enterAssociatedGuGfField() {
        associatedGuGfField.click();
        chooseAssociatedGuGf.shouldBe(visible).click();
        return this;
    }

    @Step("Выбрать в поле 'Тип назначения исполнителя' значение 'Инициатор запуска'")
    public NavigatorPage enterLaunchInitiatorTypeOfAssignOfPerformer() {
        typeOfAssignOfPerformerField.click();
        launchInitiatorTypeOfAssignOfPerformer.click();
        return this;
    }

    @Step("Выбрать в поле 'Тип назначения исполнителя' значение 'Выбор из списка'")
    public NavigatorPage enterSelectFromListTypeOfAssignOfPerformer() {
        typeOfAssignOfPerformerField.click();
        selectFromListTypeOfAssignOfPerformer.click();
        return this;
    }

    @Step("Выбрать в поле 'Связанная госфункция' созданную госфункцию 'Автогосфункция'")
    public NavigatorPage enterAssociatedGfField() {
        associatedGfField.shouldBe(visible).click();
        searchFieldOfExistedGf.setValue(String.valueOf(NavigatorPageCdp2.EXISTED_GF));
        chooseCreatedGf.click();
        associatedGfField.click();
        return this;
    }

    @Step("Выбрать в поле 'Ответственные организации*' значение 'Главархив Москвы'")
    public NavigatorPage enterResponsibleOrganizationsField() {
        responsibleOrganizationsField.click();
        chooseResponsibleOrganization.click();
        responsibleOrganizationsField.click();
        return this;
    }

    @Step("Выбрать в поле 'Организации запуска' значение 'Главархив Москвы'")
    public NavigatorPage enterLaunchOrganizationField() {
        launchOrganizationField.click();
        chooseLaunchOrganization.click();
        launchOrganizationField.click();
        return this;
    }

    @Step("Выбрать в поле 'Владелец процесса*' тестовые учетные записи с ролями 'Сотрудник ОИВ' и 'Эксплуатирующая организация (ЭО)'")
    public NavigatorPage enterProcessOwnerField() {
        processOwnerField.click();
        searchFieldInOwnerList.setValue(valuesOfProcess.getOperatingOrganizationRoleOwner());
        chooseOperatingOrganizationRoleOwner.click();
        searchFieldInOwnerList.setValue(valuesOfProcess.getEmployeeOfExecutiveAuthorityOwner());
        chooseEmployeeOfExecutiveAuthorityRoleOwner.click();
        processOwnerField.click();
        return this;
    }

    @Step("Выбрать в поле 'Информационная система' значение 'ОАСИ Москомархитектуры'")
    public NavigatorPage enterInformationSystemField() {
        informationSystemField.click();
        chooseInformationSystem.click();
        return this;
    }

    @Step("Выбрать в поле 'Группа объектов*' значение 'Тестовые БП'")
    public NavigatorPage enterObjectGroupField() {
        objectGroupField.click();
        objectGroupSearchField.setValue(String.valueOf(NavigatorPageCdp2.TEST_GROUP_OF_PROCESS));
        chooseObjectGroup.click();
        return this;
    }

    @Step("Выбрать в поле 'Тип доступа' значение 'Доступен всем пользователям платформы'")
    public NavigatorPage enterAccessTypeField() {
        accessTypeField.click();
        chooseAccessType.click();
        return this;
    }

    @Step("Выбрать в поле 'Иконка*' значение 'Автомобиль, салатовый фон'")
    public NavigatorPage enterIconField() {
        iconField.click();
        chooseIcon.click();
        return this;
    }

    @Step("Выбрать в поле 'Статус процесса*' значение 'Активен'")
    public NavigatorPage setStatusOfProcess() {
        statusOfProcessField.click();
        chooseStatusOfProcess.click();
        return this;
    }

    @Step("Активировать чекбокс 'Возможность запускается вручную'")
    public NavigatorPage activateCheckboxOfManualLaunch() {
        manualLaunchOfActionCheckbox.click();
        return this;
    }

    @Step("Активировать чекбокс 'Используется общее правило расчета дедлайнов'")
    public NavigatorPage activateCheckboxOfGeneralRuleForCalculatingDeadlines() {
        useGeneralRuleForCalculatingDeadlinesCheckbox.click();
        return this;
    }

    @Step("Активировать чекбокс 'Шаг является формой запуска возможности'")
    public NavigatorPage activateCheckboxOfStepIsAFormOfOpportunityLaunch() {
        stepIsAFormOfOpportunityLaunchCheckbox.click();
        return this;
    }

    @Step("Нажать на кнопку 'Добавить/изменить процесс' для создания возможности")
    public NavigatorPage clickAddingChangeProcessButton() {
        addOrChangeProcessButton.shouldNotBe(disabled, ofSeconds(10)).click();
        return this;
    }

    @Step("Нажать на кнопку 'Добавить/изменить задачу' для создания первой задачи")
    public NavigatorPage clickAddOrChangeFirstTaskButton() {
        addOrChangeFirstTaskButton.shouldNotBe(disabled, ofSeconds(10));
        addOrChangeFirstTaskButton.click();
        return this;
    }

    @Step("Нажать на кнопку 'Добавить/изменить задачу' для создания второй задачи")
    public NavigatorPage clickAddOrChangeSecondTaskButton() {
        addOrChangeSecondTaskButton.shouldNotBe(disabled, ofSeconds(10));
        addOrChangeSecondTaskButton.click();
        return this;
    }

    @Step("Проверить создание возможности 'Процесс для автотестов' на форме 'Добавление/изменение процесса'")
    public NavigatorPage checkOfCreateAction() {
        selectorOfActions
                .shouldHave(text(valuesOfProcess.getNameOfProcess()))
                .shouldBe(visible);
        checkVersionAndDateOfCreateAction();
        checkAppearanceBlockOfInformationAboutTasksOfProcess();
        return this;
    }

    @Step("Проверить создание первой задачи 'Задача для автотестов №1' на форме 'Добавление/изменение процесса'")
    public NavigatorPage checkOfCreateFirstTask() {
        nameOfFirstCreatedTaskInListOfTasks.shouldBe(visible, ofSeconds(10));
        return this;
    }

    @Step("Проверить создание второй задачи 'Задача для автотестов №2' на форме 'Добавление/изменение процесса'")
    public NavigatorPage checkOfCreateSecondTask() {
        nameOfSecondCreatedTaskInListOfTasks.shouldBe(visible, ofSeconds(10));
        return this;
    }

    @Step("Проверить отображение номера версии и даты создания версии")
    public NavigatorPage checkVersionAndDateOfCreateAction() {
        String actualDate = ZonedDateTime.now(ZoneId.of("Europe/Moscow")).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        versionOfProcess.shouldHave(text(valuesOfProcess.getVersionOfCreatedProcess()));
        creatingDateOfProcess.shouldHave(text(" Дата создания версии: " + actualDate));
        return this;
    }

    @Step("Проверить появление блока 'Информация о задачах процесса'")
    public NavigatorPage checkAppearanceBlockOfInformationAboutTasksOfProcess() {
        informationAboutTasksOfProcessBlock.shouldHave(text(valuesOfProcess.getInformationAboutTasksOfProcess()));
        return this;
    }

    @Step("Проверить появление кнопки 'Завершить публикацию процесса'")
    public NavigatorPage checkExistButtonOfCompleteThePublicationProcess() {
        completeThePublicationProcessButton.should(exist).click();
        return this;
    }

    @Step("Удаление созданной госфункции 'Госфункция для автотестов' из справочника \"DICT_GF\"")
    public NavigatorPage deleteCreatedGf() {
        while (navigatorCdp2Steps.checkCreatedGfInDictionary(SC_OK)) {
            while (nameOfCreatedGfInDict.exists()) {
                nameOfCreatedGfInDict.should(visible, ofSeconds(5)).doubleClick();
                buttonDeleteElement.shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
                buttonConfirmDeleteElement.click();
                buttonSaveChangeOfDict.click();
            }
        }
        nameOfCreatedGfInDict.shouldNot(exist);
        return this;
    }

    @Step("Нажать на кнопку 'Открыть приложение' для перехода на главную страницу")
    public NavigatorPage clickOpenAppButton() {
        String navigatorWindow = WebDriverRunner.getWebDriver().getWindowHandle();
        openMainPageAppButton.click();
        Set<String> allWindows = WebDriverRunner.getWebDriver().getWindowHandles();
        for (String windowHandle : allWindows) {
            if (!windowHandle.equals(navigatorWindow)) {
                WebDriverRunner.getWebDriver().switchTo().window(windowHandle);
                break;
            }
        }
        return this;
    }

    @Step("Проверка наличия созданного деплоя по id в справочнике 'EXTDICT_Definitions'")
    public NavigatorPage checkExistCreatedDeployById() {
        headerHoverOf2Column.hover().click();
        sortByRealIdButton.click();
        searchFieldInColumn.shouldBe(visible).setValue(deployId);
        applyFoundButtonInSearchMenu.click();
        SelenideElement createdProcessInDict = $(byText(deployId));
        createdProcessInDict.should(exist, ofSeconds(5));
        return this;
    }

    @Step("Проверка наличия строк с созданными задачами в справочнике 'DICT_BP_TASKS'")
    public NavigatorPage checkExistCreatedTasks() {
        headerHoverOf2Column.shouldBe(visible);
        headerHoverOf7Column.scrollIntoView("{block: 'nearest', inline: 'center'}");
        headerHoverOf9Column.hover().click();
        sortByTaskButton.click();
        searchFieldInColumn.shouldBe(visible).setValue(valuesOfProcess.getNameOfTask1());
        applyFoundButtonInSearchMenu.click();
        SelenideElement firstCreatedTaskInDict = $(byText(valuesOfProcess.getNameOfTask1()));
        firstCreatedTaskInDict.should(exist, ofSeconds(5));
        headerHoverOf9Column.hover().click();
        sortByTaskButton.click();
        searchFieldInColumn.shouldBe(visible).setValue(valuesOfProcess.getNameOfTask2());
        chooseFoundedElementsInSearchMenu.click();
        applyButtonInSearchMenu.shouldBe(visible).click();
        SelenideElement secondCreatedTaskInDict = $(byText(valuesOfProcess.getNameOfTask2()));
        secondCreatedTaskInDict.should(exist, ofSeconds(5));
        return this;
    }

    @Step("Заполнение обязательных полей и создание процесса \"Процесс для автотестов\" на форме \"Добавление/изменение процесса\"")
    public NavigatorPage createTestProcess() {
        enterNameOfProcess()
                .enterDescriptionOfProcess()
                .enterDescriptionOfResult()
                .enterProcessExecutionTime()
                .enterAssociatedGuGfField()
                .enterAssociatedGfField()
                .enterResponsibleOrganizationsField()
                .enterLaunchOrganizationField()
                .enterProcessOwnerField()
                .enterIdVersionOfProcess()
                .enterInformationSystemField()
                .enterObjectGroupField()
                .enterAccessTypeField()
                .enterIconField()
                .setStatusOfProcess()
                .activateCheckboxOfManualLaunch()
                .clickAddingChangeProcessButton();
        return this;
    }

    @Step("Заполнение полей и создание первой задачи на форме 'Добавление/изменение процесса'")
    public NavigatorPage createFirstTask() {
        enterNameOfTask(valuesOfProcess.getNameOfTask1())
                .enterDescriptionOfTask()
                .enterLaunchInitiatorTypeOfAssignOfPerformer()
                .activateCheckboxOfStepIsAFormOfOpportunityLaunch()
                .enterTaskFormCode(valuesOfProcess.getTaskFormCodeForTask1())
                .clickAddOrChangeFirstTaskButton();
        return this;
    }

    @Step("Заполнение полей и создание второй задачи на форме 'Добавление/изменение процесса'")
    public NavigatorPage createSecondTask() {
        enterNameOfTask(valuesOfProcess.getNameOfTask2())
                .enterDescriptionOfTask()
                .enterNumberOfPerformance()
                .enterSelectFromListTypeOfAssignOfPerformer()
                .enterPlannedDuration()
                .activateCheckboxOfGeneralRuleForCalculatingDeadlines()
                .enterTaskIdInProcessDiagram(valuesOfProcess.getIdInProcessDiagramForTask2())
                .enterTaskFormCode(valuesOfProcess.getTaskFormCodeForTask2())
                .clickAddOrChangeSecondTaskButton();
        return this;
    }

    @Step("Нажать на кнопку 'Добавить элемент'")
    public NavigatorPage clickAddElementButton() {
        addElementButton.shouldNotHave(attribute("disabled"), ofSeconds(5)).click();
        return this;
    }

    @Step("Закрытие текущей вкладки справочника")
    public NavigatorPage closeCurrentDictTabInNavigator() {
        backOnNavigatorSearchPage();
        closeTabButton.last().click();
        return this;
    }

    @Step("Закрытие вкладки 'Роли и Пользователи'")
    public NavigatorPage closeRoleAndUsersTabInNavigator() {
        backOnNavigatorSearchPage();
        closeRoleAndUsersTabButton.click();
        return this;
    }

    @Step("Проверка привязки кода экземпляров задач")
    public NavigatorPage checkTheBindingOfTaskInstanceCode() {
        addElementInTableOfDictOpportunityAutorunTrigger();
        addElementInTableOfDictOpportunityAutorunTrigger();
        checkExistAddedLinesWithCreatedProcessInTableOfDictOpportunityAutorunTrigger();
        return this;
    }

    @Step("Добавление элемента в таблицу справочника 'DICT_OPPORTUNITY_autorun_trigger'")
    public NavigatorPage addElementInTableOfDictOpportunityAutorunTrigger() {
        clickAddElementButton();
        procFieldInAddedElement.shouldBe(visible).doubleClick();
        searchFieldInColumn.shouldBe(visible).setValue(valuesOfProcess.getNameOfProcess());
        processInSearchField.shouldBe(visible).click();
        buttonSaveChangeOfDict.click();
        return this;
    }

    @Step("Проверка наличия добавленных строк с созданными процессами в таблице справочника 'DICT_OPPORTUNITY_autorun_trigger'")
    public NavigatorPage checkExistAddedLinesWithCreatedProcessInTableOfDictOpportunityAutorunTrigger() {
        headerHoverOf2Column.hover().click();
        sortByProcButton.click();
        searchFieldInColumn.shouldBe(visible).setValue(valuesOfProcess.getNameOfProcess());
        applyFoundButtonInSearchMenu.click();
        SelenideElement createdProcessInDict = $(byText(valuesOfProcess.getNameOfProcess()));
        createdProcessInDict.should(exist, ofSeconds(5));
        stackOfCreatedProcess.shouldHave(size(3));
        return this;
    }

    @Step("Проверка наличия двух добавленных записей в таблице справочника 'DICT_ProcessInstances'")
    public NavigatorPage checkExistTwoAddedRecordsInTableOfDictProcessInstances() {
        headerHoverOf5Column.hover().click();
        sortByIdBusinessProcessButton.click();
        searchFieldInColumn.shouldBe(visible).setValue(valuesOfProcess.getNameOfProcess());
        applyFoundButtonInSearchMenu.click();
        SelenideElement createdProcessInDict = $(byText(valuesOfProcess.getNameOfProcess()));
        createdProcessInDict.should(exist, ofSeconds(5));
        stackOfCreatedProcess.shouldHave(size(3));
        String actualDate = ZonedDateTime.now(ZoneId.of("Europe/Moscow")).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        SelenideElement dateOfCreateProcessInDict = $(byText(actualDate));
        dateOfCreateProcessInDict.should(exist, ofSeconds(5));
        String firstGUIDInstanceOfAction = addedGUIDInstanceOfActionInColumn.get(1).getText();
        String secondGUIDInstanceOfAction = addedGUIDInstanceOfActionInColumn.get(2).getText();
        assertNotEquals(firstGUIDInstanceOfAction, secondGUIDInstanceOfAction);
        return this;
    }

    @Step("Проверка наличия добавленных записей о задачах из запущенных возможностей в таблице справочника 'DICT_BP_TASKS'")
    public NavigatorPage checkExistAddedTaskRecordsInTableOfDictBPTasks() {
        headerHoverOf2Column.shouldBe(visible);
        headerHoverOf7Column.scrollIntoView("{block: 'nearest', inline: 'start'}");
        headerHoverOf9Column.hover().click();
        sortByTaskButton.click();
        searchFieldInColumn.shouldBe(visible).setValue(valuesOfProcess.getNameOfBothTask());
        applyFoundButtonInSearchMenu.click();
        usersWhoEndedTaskInColumn.get(0).scrollIntoView("{block: 'nearest', inline: 'start'}");
        SelenideElement firstCreatedTasksInDict = $(byText(valuesOfProcess.getNameOfTask1()));
        firstCreatedTasksInDict.should(exist, ofSeconds(5));
        tasksGUIDInstanceOfActionInColumn.shouldHave(size(6));
        String firstTasksGUIDInstanceOfAction = tasksGUIDInstanceOfActionInColumn.get(0).getText();
        String secondTasksGUIDInstanceOfAction = tasksGUIDInstanceOfActionInColumn.get(2).getText();
        String thirdTasksGUIDInstanceOfAction = tasksGUIDInstanceOfActionInColumn.get(4).getText();
        assertNotEquals(firstTasksGUIDInstanceOfAction, secondTasksGUIDInstanceOfAction);
        assertNotEquals(secondTasksGUIDInstanceOfAction, thirdTasksGUIDInstanceOfAction);
        assertNotEquals(firstTasksGUIDInstanceOfAction, thirdTasksGUIDInstanceOfAction);
        return this;
    }

    @Step("Проверка на наличие добавленных записей из таблицы справочника 'DICT_BP_TASKS' и их удаление")
    public NavigatorPage checkAndDeleteAddedTaskRecordsInTableOfDictBPTasks() {
        headerHoverOf5Column.shouldBe(visible).hover().click();
        sortByTaskDescriptionButton.click();
        searchFieldInColumn.shouldBe(visible).setValue(valuesOfProcess.getDescriptionOfCreatedTask());
        boolean isPresent;
        try {
            descriptionsOfCreatedTasksInDict.shouldHave(CollectionCondition.sizeGreaterThan(0), ofSeconds(3));
            isPresent = true;
        } catch (AssertionError e) {
            isPresent = false;
        }
        if (isPresent) {
            applyFoundButtonInSearchMenu.click();
            descriptionsOfCreatedTasksInDict.first().should(exist, ofSeconds(5));
            deleteCreatedTaskRecordsInTableOfDictBPTasks();
        }
        return this;
    }

    @Step("Удаление добавленных записей задач из справочника 'DICT_BP_TASKS'")
    public NavigatorPage deleteCreatedTaskRecordsInTableOfDictBPTasks() {
        loadingIndicator.shouldNotBe(visible, ofSeconds(10));
        boolean isPresent;
        try {
            cellOfDescriptionOfCreatedTasksInDict.should(visible, ofSeconds(3)).shouldHave(text(valuesOfProcess.getDescriptionOfCreatedTask()));
            isPresent = true;
        } catch (AssertionError e) {
            isPresent = false;
        }
        if (isPresent) {
            if (!canClick(cellOfDescriptionOfCreatedTasksInDict)) {
                checkFiltrationModalWindowStillExist();
            }
            cellOfDescriptionOfCreatedTasksInDict.click();
            buttonDeleteElement.shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
            buttonConfirmDeleteElement.click();
            buttonSaveChangeOfDict.shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
            loadingIndicator.shouldNotBe(visible, ofSeconds(10));
            refreshOfDictButton.shouldBe(visible).shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
            loadingIndicator.shouldNotBe(visible, ofSeconds(10));
            checkAndDeleteAddedTaskRecordsInTableOfDictBPTasks();
        }
        return this;
    }

    @Step("Проверка на наличие добавленных записей из таблицы справочника 'DICT_ProcessInstances' и их удаление")
    public NavigatorPage checkAndDeleteAddedRecordsInTableOfDictProcessInstances() {
        headerHoverOf5Column.shouldBe(visible).hover().click();
        sortByIdBusinessProcessButton.click();
        searchFieldInColumn.shouldBe(visible).setValue(valuesOfProcess.getNameOfProcess());
        boolean isPresent;
        try {
            nameOfCreatedProcessInDict.shouldHave(CollectionCondition.sizeGreaterThan(0), ofSeconds(3));
            isPresent = true;
        } catch (AssertionError e) {
            isPresent = false;
        }
        if (isPresent) {
            applyFoundButtonInSearchMenu.click();
            nameOfCreatedProcessInDict.first().should(exist, ofSeconds(5));
            deleteCreatedProcessRecordsInTableOfDictProcessInstances();
        }
        return this;
    }

    @Step("Поиск и удаление учетной записи из справочника 'Dict_users_helloMessage'")
    public NavigatorPage searchAndDeleteAccountRecordFromDictUsersHelloMessage(String login) {
        headerHoverOf2Column.shouldBe(visible).hover().click();
        sortByLoginButton.click();
        searchFieldInColumn.shouldBe(visible).setValue(login);
        $x("//div[text()='" + login.toLowerCase() + "']").should(exist);
        applyFoundButtonInSearchMenu.click();
        emptySpaceOnLines.click();
        $("div[ref='eContainer'] div[title='" + login.toLowerCase() + "']").should(exist, ofSeconds(5)).click();//newUserLoginInTableOfDict.shouldBe(visible, ofSeconds(5)).click();
        buttonDeleteElement.shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
        buttonConfirmDeleteElement.click();
        buttonSaveChangeOfDict.shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
        loadingIndicator.shouldNotBe(visible, ofSeconds(10));
        refreshOfDictButton.shouldBe(visible).shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
        loadingIndicator.shouldNotBe(visible, ofSeconds(10));
        return this;
    }

    @Step("Поиск и удаление учетной записи из справочника 'dict_new_users'")
    public NavigatorPage searchAndDeleteAccountRecordFromDictNewUsers(String login) {
        headerHoverOf2Column.shouldBe(visible).hover().click();
        sortByLoginButton.click();
        searchFieldInColumn.shouldBe(visible).setValue(login);

        $x("//div[text()='" + login.toLowerCase() + "']").should(exist);
        applyFoundButtonInSearchMenu.click();
        emptySpaceOnLines.click();
        $("div[ref='eContainer'] div[title='" + login.toLowerCase() + "']").should(exist, ofSeconds(5)).click();
        buttonDeleteElement.shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
        buttonConfirmDeleteElement.click();
        buttonSaveChangeOfDict.shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
        loadingIndicator.shouldNotBe(visible, ofSeconds(10));
        refreshOfDictButton.shouldBe(visible).shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
        loadingIndicator.shouldNotBe(visible, ofSeconds(10));
        return this;
    }

    @Step("Проверить заполнение атрибутов учетной записи нового пользователя и его удаление из справочника 'dict_new_users'")
    public NavigatorPage checkFilledAttributesOfNewUserAndDeleteFromDictNewUsers(String login) {
        headerHoverOf2Column.shouldBe(visible).hover().click();
        sortByLoginButton.click();
        searchFieldInColumn.shouldBe(visible).setValue(login);
        $x("//div[text()='" + login.toLowerCase() + "']").should(exist);
        applyFoundButtonInSearchMenu.click();
        emptySpaceOnLines.click();
        $("div[ref='eContainer'] div[title='" + login.toLowerCase() + "']").should(exist, ofSeconds(5));
        loginCellOfDictNewUsers.shouldHave(text(login));
        surnameCellOfDictNewUsers.shouldHave(text(valuesOfTasksFields.getSurnameOfNewUser()), ofSeconds(60));
        nameCellOfDictNewUsers.shouldHave(text(valuesOfTasksFields.getNameOfNewUser()));
        patronymicCellOfDictNewUsers.shouldHave(text(valuesOfTasksFields.getPatronymicOfNewUser()));
        patronymicCellOfDictNewUsers.shouldHave(text(valuesOfTasksFields.getPatronymicOfNewUser())).click();
        patronymicCellOfDictNewUsers.sendKeys(Keys.ARROW_RIGHT, Keys.ARROW_RIGHT, Keys.ARROW_RIGHT, Keys.ARROW_RIGHT, Keys.ARROW_RIGHT);
        organizationCellOfDictNewUsers.shouldHave(text(valuesOfTasksFields.getOrganizationFullName()), ofSeconds(90));
        roleCellOfDictNewUsers.shouldHave(text(String.valueOf(NavigatorPageCdp2.BUSINESS_PROCESS_MANAGER_USER_ROLE)));
        buttonDeleteElement.shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
        buttonConfirmDeleteElement.click();
        buttonSaveChangeOfDict.shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
        loadingIndicator.shouldNotBe(visible, ofSeconds(10));
        refreshOfDictButton.shouldBe(visible).shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
        loadingIndicator.shouldNotBe(visible, ofSeconds(10));
        return this;
    }

    @Step("Поиск учетной записи нового пользователя в справочнике 'dict_new_users'")
    public NavigatorPage searchForNewUserAccountInDictNewUsersDirectory(String login) {
        headerHoverOf2Column.shouldBe(visible).hover().click();
        sortByLoginButton.click();
        searchFieldInColumn.shouldBe(visible).setValue(login);
        $x("//div[text()='" + login.toLowerCase() + "']").should(exist);
        applyFoundButtonInSearchMenu.click();
        emptySpaceOnLines.click();
        $("div[ref='eContainer'] div[title='" + login.toLowerCase() + "']").should(exist, ofSeconds(5));
        return this;
    }

    @Step("Удаление добавленных записей задач из справочника 'DICT_ProcessInstances'")
    public NavigatorPage deleteCreatedProcessRecordsInTableOfDictProcessInstances() {
        loadingIndicator.shouldNotBe(visible, ofSeconds(10));
        boolean isPresent;
        try {
            cellOfDescriptionOfCreatedTasksInDict.should(visible, ofSeconds(3)).shouldHave(text(valuesOfProcess.getNameOfProcess()));
            isPresent = true;
        } catch (AssertionError e) {
            isPresent = false;
        }
        if (isPresent) {
            if (!canClick(cellOfDescriptionOfCreatedTasksInDict)) {
                checkFiltrationModalWindowStillExist();
            }
            cellOfDescriptionOfCreatedTasksInDict.click();
            buttonDeleteElement.shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
            buttonConfirmDeleteElement.click();
            buttonSaveChangeOfDict.shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
            loadingIndicator.shouldNotBe(visible, ofSeconds(10));
            refreshOfDictButton.shouldBe(visible).shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
            loadingIndicator.shouldNotBe(visible, ofSeconds(10));
            checkAndDeleteAddedRecordsInTableOfDictProcessInstances();
        }
        return this;
    }

    @Step("Проверка на наличие добавленных элементов из таблицы справочника 'DICT_OPPORTUNITY_autorun_trigger' и их удаление")
    public NavigatorPage checkAndDeleteAddedElementsInTableOfDictOpportunityAutorunTrigger() {
        headerHoverOf2Column.shouldBe(visible).hover().click();
        sortByProcButton.click();
        searchFieldInColumn.shouldBe(visible).setValue(valuesOfProcess.getNameOfProcess());
        boolean isPresent;
        try {
            nameOfCreatedProcessInDict.shouldHave(CollectionCondition.sizeGreaterThan(0), ofSeconds(3));
            isPresent = true;
        } catch (AssertionError e) {
            isPresent = false;
        }
        if (isPresent) {
            applyFoundButtonInSearchMenu.click();
            nameOfCreatedProcessInDict.first().should(exist, ofSeconds(5));
            deleteCreatedProcessRecordsInTableOfDictOpportunityAutorunTrigger();
        }
        return this;
    }

    @Step("Проверка на наличие добавленных процессов из таблицы справочника 'DICT_BP")
    public NavigatorPage checkAndDeleteAddedProcessInTableOfDictBusinessProcess() {
        headerHoverOf4Column.shouldBe(visible).hover().click();
        sortByNameOfBusinessProcessButton.click();
        searchFieldInColumn.shouldBe(visible).setValue(valuesOfProcess.getNameOfProcess());
        boolean isPresent;
        try {
            nameOfCreatedProcessInDict.shouldHave(CollectionCondition.sizeGreaterThan(0), ofSeconds(3));
            isPresent = true;
        } catch (AssertionError e) {
            isPresent = false;
        }
        if (isPresent) {
            applyFoundButtonInSearchMenu.click();
            nameOfCreatedProcessInDict.first().should(exist, ofSeconds(5));
            deleteCreatedBusinessProcessRecordsInTableOfDictBusinessProcess();
        }
        return this;
    }

    @Step("Удаление добавленных записей бизнес процессов из справочника 'DICT_BP'")
    public NavigatorPage deleteCreatedBusinessProcessRecordsInTableOfDictBusinessProcess() {
        loadingIndicator.shouldNotBe(visible, ofSeconds(10));
        boolean isPresent;
        try {
            cellOfNameOfCreatedBPInDict.should(visible, ofSeconds(3)).shouldHave(text(valuesOfProcess.getNameOfProcess()));
            isPresent = true;
        } catch (AssertionError e) {
            isPresent = false;
        }
        if (isPresent) {
            if (!canClick(cellOfNameOfCreatedBPInDict)) {
                checkFiltrationModalWindowStillExist();
            }
            cellOfNameOfCreatedBPInDict.click();
            buttonDeleteElement.shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
            buttonConfirmDeleteElement.click();
            buttonSaveChangeOfDict.shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
            loadingIndicator.shouldNotBe(visible, ofSeconds(10));
            refreshOfDictButton.shouldBe(visible).shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
            checkAndDeleteAddedProcessInTableOfDictBusinessProcess();
        }
        return this;
    }

    @Step("Удаление добавленных записей задач из справочника 'DICT_OPPORTUNITY_autorun_trigger'")
    public NavigatorPage deleteCreatedProcessRecordsInTableOfDictOpportunityAutorunTrigger() {
        loadingIndicator.shouldNotBe(visible, ofSeconds(10));
        boolean isPresent;
        try {
            cellOfProcOfCreatedProcessInDict.should(visible, ofSeconds(3)).shouldHave(text(valuesOfProcess.getNameOfProcess()));
            isPresent = true;
        } catch (AssertionError e) {
            isPresent = false;
        }
        if (isPresent) {
            if (!canClick(cellOfProcOfCreatedProcessInDict)) {
                checkFiltrationModalWindowStillExist();
            }
            cellOfProcOfCreatedProcessInDict.click();
            buttonDeleteElement.shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
            buttonConfirmDeleteElement.click();
            buttonSaveChangeOfDict.shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
            loadingIndicator.shouldNotBe(visible, ofSeconds(10));
            refreshOfDictButton.shouldBe(visible).shouldNotHave(attribute("disabled"), ofSeconds(10)).click();
            loadingIndicator.shouldNotBe(visible, ofSeconds(10));
            checkAndDeleteAddedElementsInTableOfDictOpportunityAutorunTrigger();
        }
        return this;
    }

    public NavigatorPage checkFiltrationModalWindowStillExist() {
        boolean isExist;
        try {
            filtrationModalWindow.should(visible, ofSeconds(2)).shouldHave(text("Сбросить"));
            isExist = true;
        } catch (AssertionError e) {
            isExist = false;
        }
        if (isExist) {
            cancelButton.click();
        }
        return this;
    }

    public boolean canClick(SelenideElement element) {
        boolean isDisplayed = element.isDisplayed();
        Boolean result = executeJavaScript(
                "const rect = arguments[0].getBoundingClientRect();" +
                        "const centerX = rect.x + rect.width/2;" +
                        "const centerY = rect.y + rect.height/2;" +
                        "const el = document.elementFromPoint(centerX, centerY);" +
                        "return arguments[0] === el || arguments[0].contains(el);",
                element
        );
        return isDisplayed && Boolean.TRUE.equals(result);
    }

    @Step("Ввести в поле 'Найти объекты' название справочника 'FORM_ADDIDNG_REGISTER'")
    public NavigatorPage enterTheDirectoryNameFormAddingRegisterInTheFindObjectsField() {
        enterTheDirectoryNameFormAddingRegisterInTheFindObjectsField.setValue("FORM_ADDIDNG_REGISTER");
        return this;
    }

    @Step("Проверка отображения справочника 'FORM_ADDIDNG_REGISTER'")
    public NavigatorPage checkingTheDisplayOfTheFormAddingRegisterDirectory() {
        checkingTheDisplayOfTheFormAddingRegisterDirectory.shouldHave(text(String.valueOf(ADDING_MODIFYING_REGISTRY)));
        return this;
    }

    @Step("Нажать на справочник 'Добавление/изменение реестра'")
    public NavigatorPage clickOnTheAddModifyRegistryDirectory() {
        clickOnTheAddModifyRegistryDirectory.doubleClick();
        return this;
    }

    @Step("Проверить, что открылся справочник 'Добавление/изменение реестра'")
    public NavigatorPage makeSureThatTheAddModifyRegistryDirectoryIsOpen() {
        makeSureThatTheAddModifyRegistryDirectoryIsOpen.shouldHave(text(String.valueOf(ADDING_MODIFYING_REGISTRY)));
        return this;
    }

    @Step("Ввести в поле 'Введите наименование реестра' наименование реестра 'Реестр для автотестов'")
    public NavigatorPage enterTheRegistryNameRegistryForAutotestsInTheEnterRegistryNameField() {
        enterTheRegistryNameRegistryForAutotestsInTheEnterRegistryNameField.setValue(String.valueOf(REGISTRY_FOR_AUTOMATED_TESTS));
        return this;
    }

    @Step("Ввести в поле 'Введите идентификатор' наименование идентификатор '777'")
    public NavigatorPage enterTheIdentifierNameInTheEnterIdentifierField() {
        enterTheIdentifierNameInTheEnterIdentifierField.setValue("777");
        return this;
    }

    @Step("Нажать на выпадающий список 'Выберите обладателя информации'")
    public NavigatorPage clickOnTheDropDownListSelectTheOwnerOfTheInformation() {
        clickOnTheDropDownListSelectTheOwnerOfTheInformation.click();
        return this;
    }

    @Step("Выбрать из выпадающего списка 'Главархив Москвы'")
    public NavigatorPage selectFromTheDropDownListGlavarchivOfMoscow() {
        selectFromTheDropDownListGlavarchivOfMoscow.click();
        return this;
    }

    @Step("Нажать на выпадающий список 'Выберите ответственного'")
    public NavigatorPage clickOnTheDropDownListSelectResponsiblePerson() {
        clickOnTheDropDownListSelectResponsiblePerson.click();
        return this;
    }

    @Step("Выбрать из выпадающего списка 'админ'")
    public NavigatorPage selectAdminFromTheDropDownList() {
        selectAdminFromTheDropDownList.click();
        return this;
    }

    @Step("Нажать на выпадающий список 'Выберите статус'")
    public NavigatorPage clickOnTheDropDownListSelectStatus() {
        clickOnTheDropDownListSelectStatus.click();
        return this;
    }

    @Step("Выбрать из выпадающего списка 'Активен'")
    public NavigatorPage selectActiveFromTheDropDownList() {
        selectActiveFromTheDropDownList.click();
        return this;
    }

    @Step("Нажать на выпадающий список 'Выберите иконку'")
    public NavigatorPage clickOnTheSelectIconDropDownList() {
        clickOnTheSelectIconDropDownList.click();
        return this;
    }

    @Step("Выбрать из выпадающего списка 'Дрон, персиковый фон'")
    public NavigatorPage selectDronePeachBackgroundFromTheDropDownList() {
        selectDronePeachBackgroundFromTheDropDownList.click();
        return this;
    }

    @Step("Нажать на чек-бокс 'Реестр является системным'")
    public NavigatorPage clickTheCheckboxTheRegistryIsSystem() {
        clickTheCheckboxTheRegistryIsSystem.shouldBe(visible, defaultTimeout()).click();
        return this;
    }

    @Step("Нажать на кнопку 'Добавить/изменить'")
    public NavigatorPage clickOnTheAddEditButton() {
        clickOnTheAddEditButton.shouldBe(visible, longTimeout()).click();
        return this;
    }

    @Step("Проверить отображение кнопки 'Добавить/убрать доступ'")
    public NavigatorPage checkTheDisplayOfTheAddRemoveAccessButton() {
        checkTheDisplayOfTheAddRemoveAccessButton.get(1).shouldBe(visible, longTimeout());
        return this;
    }

    @Step("Ввести в поле 'Найти объекты' название справочника 'DICT_REGISTERS'")
    public NavigatorPage enterTheNameOfTheDirectoryDictRegistersInTheFindObjectsField() {
        enterTheNameOfTheDirectoryDictRegistersInTheFindObjectsField.setValue("DICT_REGISTERS");
        return this;
    }

    @Step("Открыть справочник 'DICT_REGISTERS'")
    public NavigatorPage openTheDictRegistersDirectory() {
        openTheDictRegistersDirectory.doubleClick();
        return this;
    }

    @Step("Проверить, что открылся справочник 'Реестры'")
    public NavigatorPage checkThatTheRegistersDirectoryIsOpen() {
        checkThatTheRegistersDirectoryIsOpen.shouldHave(text(String.valueOf(REGISTRIES)));
        return this;
    }

    @Step("Нажать меню в поле 'Наименование'")
    public NavigatorPage clickTheMenuInTheNameField() {
        clickTheMenuInTheNameField.get(2).click();
        return this;
    }

    @Step("Ввести в поле 'Найти' название реестра 'Реестр для автотестов'")
    public NavigatorPage enterTheRegistryNameAutotestRegistryInTheFindField() {
        enterTheRegistryNameAutotestRegistryInTheFindField.setValue(String.valueOf(REGISTRY_FOR_AUTOMATED_TESTS));
        return this;
    }

    @Step("Нажать на кнопку 'Применить найденные'")
    public NavigatorPage clickOnTheApplyFoundButton() {
        clickOnTheApplyFoundButton.shouldBe(visible, defaultTimeout()).click();
        return this;
    }

    @Step("Нажать на реестр 'Реестр для автотестов'")
    public NavigatorPage clickOnTheRegistryRegistryForAutotests() {
        sleep(3000);
        clickOnTheRegistryRegistryForAutotests.click();
        return this;
    }


    @Step("Нажать на кнопку 'Удалить элемент'")
    public NavigatorPage clickOnTheDeleteItemButton() {
        clickOnTheDeleteItemButton.shouldBe(visible, uiTimeout()).click();
        return this;
    }

    @Step("Проверить, что открылся попап 'Удаление элементов'")
    public NavigatorPage makeSureTheDeleteElementsPopUpOpens() {
        makeSureTheDeleteElementsPopUpOpens.shouldHave(text(String.valueOf(REMOVING_ELEMENTS)), defaultTimeout());
        return this;
    }

    @Step("Нажать на кнопку 'Да, удалить'")
    public NavigatorPage clickOnTheYesDeleteButton() {
        clickOnTheYesDeleteButton.shouldBe(visible, defaultTimeout()).click();
        return this;
    }

    @Step("Нажать на кнопку 'Сохранить'")
    public NavigatorPage clickOnTheYesSaveButton() {
        clickOnTheYesSaveButton.shouldBe(visible, defaultTimeout()).click();
        return this;
    }

    @Step("Проверить уведомление 'Данные сохранены'")
    public NavigatorPage checkTheNotificationDataSaved() {
        checkTheNotificationDataSaved.shouldHave(text(String.valueOf(DATA_SAVED)));
        return this;
    }

    @Step("Нажать на кнопку 'Навигатор'")
    public NavigatorPage clickOnTheNavigatorButton() {
        clickOnTheNavigatorButton.click();
        return this;
    }

    @Step("Нажать на кнопку 'Обновить'")
    public NavigatorPage clickOnTheUpdateButton() {
        clickOnTheUpdateButton.get(3).click();
        ;
        return this;
    }

    @Step("Нажать на кнопку 'Не выбран'")
    public NavigatorPage clickOnTheNotSelectedButton() {
        clickOnTheNotSelectedButton.get(0).click();
        return this;
    }

    @Step("Ввести в поле 'Найти' название 'Реестр для автотестов'")
    public NavigatorPage enterTheNameRegistryForAutotestsInTheFindField() {
        enterTheNameRegistryForAutotestsInTheFindField.setValue("Реестр для автотестов");
        return this;
    }

    @Step("В поиске нажать на реестр 'Реестр для автотестов'")
    public NavigatorPage inTheSearchClickOnTheRegistryRegistryForAutotests() {
        inTheSearchClickOnTheRegistryRegistryForAutotests.click();
        return this;
    }

    @Step("Проверить, что открылся справочник реестры 'Реестры для автотестов'")
    public NavigatorPage checkThatTheRegistryForAutotestsDirectoryIsOpen() {
        checkThatTheRegistryForAutotestsDirectoryIsOpen.shouldHave(text("Реестр для автотестов"));
        return this;
    }

    @Step("Очистить поле 'Введите идентификатор'")
    public NavigatorPage clearTheEnterIdField() {
        clearTheEnterIdField.clear();
        return this;
    }

    @Step("Ввести в поле 'Введите идентификатор' наименование идентификатор '888'")
    public NavigatorPage enterTheIdentifierNameInTheEnterIdentifierField888() {
        enterTheIdentifierNameInTheEnterIdentifierField.setValue("888");
        return this;
    }

    @Step("Нажать второй раз на выпадающий список 'Обладатель информации'")
    public NavigatorPage clickSecondTimeOnTheDropDownListInformationOwner() {
        clickSecondTimeOnTheDropDownListInformationOwner.get(1).click();
        return this;
    }

    @Step("Выбрать наименование 'Московский фонд реновации жилой застройки'")
    public NavigatorPage selectTheNameMoscowResidentialDevelopmentRenovationFund() {
        selectTheNameMoscowResidentialDevelopmentRenovationFund.click();
        return this;
    }

    @Step("Проверить отображение рееестра с индетификатором '888'")
    public NavigatorPage checkTheRegistryDisplayWithId888() {
        checkTheRegistryDisplayWithId888.shouldHave(text("888"), defaultTimeout());
        return this;
    }

    @Step("Проверить отображение рееестра с индетификатором '777'")
    public NavigatorPage checkTheRegistryDisplayWithId777() {
        checkTheRegistryDisplayWithId777.shouldHave(text("777"));
        return this;
    }

    @Step("Нажать повторно кнопку 'Обновить'")
    public NavigatorPage clickTheUpdateButtonAgain() {
        clickTheUpdateButtonAgain.get(4).click();
        return this;
    }

    @Step("Проверить, что реестр 'Реестр для автотестов удалился полностью'")
    public NavigatorPage verifyThatTheRegistryAutotestRegistryHasBeenCompletelyDeleted() {
        verifyThatTheRegistryAutotestRegistryHasBeenCompletelyDeleted.shouldNotHave(text("Реестр для автотестов"));
        return this;
    }
}
