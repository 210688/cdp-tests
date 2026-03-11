package ru.mos.smart.cdp.ui;

import com.codeborne.selenide.FileDownloadMode;
import com.github.javafaker.Faker;
import helpers.junit.annotations.*;
import io.qameta.allure.*;
import models.cdp.dicts.DictionaryData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.testBase.CdpTestBase;

import java.time.Instant;
import java.util.Random;

import static com.codeborne.selenide.Configuration.fileDownload;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static data.enums.Dicts.*;
import static data.enums.Sidebar.REFERENCE_BOOKS;
import static data.enums.Sidebar.SETTINGS;
import static utils.DataUtils.LOCALE_RU;
import static utils.DataUtils.generateRandomFullName;
import static utils.ErrorMessage.*;
import static utils.RandomUtils.getRandomStringText;


@Epic("OASI")
@Feature("CDP")
@Story("CATALOGS")
public class DictTests extends CdpTestBase {
    private final String nickDict = getRandomStringText(5);
    private final String dictionaryName = generateRandomFullName(LOCALE_RU);
    private final String nickDictionary = getRandomStringText(6);

/*    @BeforeEach
    public void setUpTestData() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage
                .checkDictsPageLoad()
                .searchDictCode(DELETE_DICTIONARY_CODE)
                .inputFilterDeleteInStatus()
                .checkDeleteDictionary(DELETE_DICTIONARY)
                .clickOnThePencilButtonInTheDirectory()
                .checkFormCreateDictionary()
                .addStatusUsedDictionary()
                .saveButton()
                .checkDictsPageLoad();
    }*/


    @Test
    @AllureId("20342")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(14)
    @Component("Справочники")
    @Tags({@Tag("catalogs"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("debug"), @Tag("cdp"), @Tag("positive"), @Tag("miss")})
    @DisplayName("Скачать и сохранить справочник в формате JSON")
    @Description("Проверить успешное скачивание и сохранение справочника в формате JSON")
    void checkExportSystemDictionary() {
        fileDownload = FileDownloadMode.FOLDER;
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage
                .checkDictsPageLoad()
                .searchDictCode(DICTIONARY_REFERENCE_FOR_EDITING_CODE)
                .checkSearchDict(DICTIONARY_NAME)
                .goToDict(DICTIONARY_NAME)
                .checkExportDictionary();
    }


    @Test
    @AllureId("20515")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(15)
    @Tags({@Tag("catalogs"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("debug"), @Tag("prod"), @Tag("cdp"), @Tag("positive"),
            @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Поиск системного справочника по \"Коду\"")
    @Description("Проверить поиск системного справочника по коду с отображением результатов")
    void checkSearchSystemDictCode() {
        sidebarPage.clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage
                .checkDictsPageLoad()
                .searchDictCode(DICTIONARY_REFERENCE_FOR_EDITING_CODE)
                .checkSearchDict(DICTIONARY_REFERENCE_FOR_EDITING_CODE);
    }

    @Test
    @AllureId("21254")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(16)
    @Tags({@Tag("catalogs"), @Tag("mdm"), @Tag("stage"), @Tag("debug"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("positive")})
    @Component("Справочники")
    @DisplayName("Поиск системного справочника по \"Наименованию\"")
    @Description("Проверить поиск системного справочника по наименованию с отображением результатов")
    void checkSearchSystemDictName() {
        sidebarPage.clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage
                .checkDictsPageLoad()
                .searchDictName(DICTIONARY_REFERENCE_FOR_EDITING_NAME)
                .checkSearchDict(DICTIONARY_REFERENCE_FOR_EDITING_NAME);
    }

    @Test
    @Comment(description = "Создание любых документов, справочников запрещено на продуктивной среде")
    @OnPreprodAndStageAndLcsOnly
    @AllureId("19922")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(17)
    @Component("Справочники")
    @Tags({@Tag("catalogs"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("positive"),
            @Tag("onlyStageAndPreprod"), @Tag("platform")})
    @DisplayName("Создать и удалить системный справочник")
    @Description("Проверить cоздание и сохранение введенных данных в системном справочнике")
    void checkCreateSystemDictionary() {
        Random random = new Random();
        String randomDictionary = "dict_autotest_" + Instant.now().toEpochMilli() + "_" + random.nextInt(100000);
        DictionaryData dictionaryData = new DictionaryData()
                .setNickDictionary(randomDictionary)
                .setNameDictionary("Для создания справочника через автотест")
                .setSystemName("autotest")
                .setComment("Создание справочника через автотест")
                .setNick("data")
                .setName("Наименование");
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage
                .checkDictsPageLoad()
                .createDictsButton()
                .checkFormCreateDictionary()
                .setNick(dictionaryData.getNickDictionary())
                .setName(dictionaryData.getNameDictionary())
                .setSystem(dictionaryData.getSystemName())
                .setComment(dictionaryData.getComment())
                .setAddAttributeNick("code")
                .setAddAttributeName("Код")
                .setDataType()
                .setRequiredAttribute()
                .saveButton()
                .checkDictsPageLoad()
                .checkSaveDictionary(randomDictionary, dictionaryData.getNameDictionary(), dictionaryData.getSystemName(), "Используется",
                        "Линейный")
                .clickOnThePencilButtonInTheDirectory()
                .checkFormCreateDictionary()
                .addStatusDeleteDictionary()
                .saveButton()
                .checkDictsPageLoad()
                .inputFilterDeleteInStatus()
                .checkDeleteDictionary(TO_CREATE_A_DIRECTORY_VIA_AUTOTEST)
                .checkSearchDict(TO_CREATE_A_DIRECTORY_VIA_AUTOTEST);
    }

    @Test
    @AllureId("21311")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(18)
    @Tags({@Tag("catalogs"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("positive"),
            @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Установить флаг удаления системному справочнику")
    @Description("Проверить, что системному справочнику устанавливается статус 'Удален'. Сам справочник не удаляется")
    void checkDeleteSystemDictionary() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage
                .checkDictsPageLoad()
                .searchDictCode(DELETE_DICTIONARY_CODE)
                .checkSearchDict(DELETE_DICTIONARY)
                .clickOnThePencilButtonInTheDirectory()
                .checkFormCreateDictionary()
                .addStatusDeleteDictionary()
                .saveButton()
                .checkDictsPageLoad()
                .inputFilterDeleteInStatus()
                .checkDeleteDictionary(DELETE_DICTIONARY)
                .clickOnThePencilButtonInTheDirectory()
                .checkFormCreateDictionary()
                .addStatusUsedDictionary()
                .saveButton()
                .checkDictsPageLoad()
                .inputFilterUsedInStatus()
                .searchDictName(DELETE_DICTIONARY)
                .checkSearchDict(DELETE_DICTIONARY);
    }

    @Test
    @AllureId("21314")
    @Owner("Soldatov")
    @Layer("ui")
    @Tags({@Tag("catalogs"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("platform")})
    @UserParameter(19)
    @Component("Справочники")
    @DisplayName("Редактировать данные в справочнике")
    @Description("Проверить, что отредактированные данные в справочнике сохраняются")
    void checkEditSystemDictionary() {
        Faker faker = new Faker();
        String randomName = faker.book().author();
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage
                .checkDictsPageLoad()
                .searchDictCode(DICTIONARY_REFERENCE_FOR_EDITING_CODE)
                .checkSearchDict(DICTIONARY_REFERENCE_FOR_EDITING_CODE)
                .clickOnThePencilButtonInTheDirectory()
                .checkFormCreateDictionary()
                .editSysName(randomName)
                .saveButton()
                .checkDictsPageLoad()
                .checkEditDictionary(randomName);
    }

    @Test
    @AllureId("21196")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(20)
    @Tags({@Tag("negative"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts")})
    @Component("Справочники")
    @DisplayName("Редактирование справочника без обязательного поля \"Код подраздела\"")
    @Description("Проверить, что при редактировании любого справочника, если не заполнить обязательное поле" +
            " \"Код подраздела\", то он не сохранится")
    void editingDirectoryWithoutTheSectionCodeField() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage
                .checkDictsPageLoad()
                .searchDictCode(DICTIONARY_REFERENCE_FOR_EDITING_CODE)
                .checkSearchDict(DICTIONARY_NAME)
                .goToDict(DICTIONARY_NAME)
                .createElement()
                .clearingTheSectionCodeField()
                .clickTheSaveButton()
                .checkErrorMessage(REQUIRED_FIELDS_NOT_FIELDS.content);
    }

    @Test
    @AllureId("21862")
    @Defect({"https://itpm.mos.ru/browse/CDP-1429"})
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(21)
    @Tags({@Tag("negative"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("defect")})
    @Component("Справочники")
    @DisplayName("Редактирование справочника без обязательных полей")
    @Description("Проверить, что при редактировании любого справочника, если не заполнить обязательные поля появляется всплывающее окно с ошибкой" +
            "Не заполнены обязательные поля!")
    void editingDirectoryWithoutTheGroupGrantingAccessField() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage
                .checkDictsPageLoad()
                .searchDictCode(TEST_DIRECTORY_WITHOUT_REQUIRED_FIELDS)
                .checkSearchDict(TEST_DIRECTORY_WITHOUT_REQUIRED_FIELDS)
                .changeDataInTheReferenceCode()
                .clickTheSaveButton()
                .checkErrorMessage(REQUIRED_FIELDS_NOT_FIELDS.content);
    }

    @Test
    @AllureId("21852")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(22)
    @Tags({@Tag("catalogs"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("negative"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Очистить поле поиска справочника в системных справочниках")
    @Description("Проверить, что данные поиска справочника очищаются при нажатии на кнопку \"Очистить поиск\"")
    void clearSearchInSystemDirectories() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage
                .checkDictsPageLoad()
                .searchDictName(DICTIONARY_REFERENCE_FOR_EDITING_NAME)
                .clickOnTheClearSearchButton()
                .checkThatFieldsAreCleared();
    }

    @Test
    @AllureId("21856")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(23)
    @Tags({@Tag("catalogs"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("negative"),
            @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Cоздать справочник с пустыми обязательными полями")
    @Description("Проверить, что при создании справочника с пустыми обязательными полями и нажатии кнопки Сохранить " +
            "появляется всплывающее окно с ошибкой \"Не заполнены обязательные поля.\"")
    void createADirectoryWithEmptyRequiredFields() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage
                .checkDictsPageLoad()
                .createDictsButton()
                .clickTheSaveButton()
                .checkErrorMessage(CAN_NOT_CREATE_DICTIONARY_REQUIRED_FIELD.content);
    }

    @Test
    @AllureId("22665")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(24)
    @Tags({@Tag("catalogs"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("negative"),
            @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Создать справочник без одного обязательного поля \"Ник справочника\"")
    @Description("Проверить, что при сохранении нового справочника без одного обязательного поля \"Ник справочника\"," +
            " выбивает ошибку \"Не заполнены обязательные поля.\"")
    void createADirectoryWithoutOneRequiredFieldDirectoryNickname() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage
                .checkDictsPageLoad()
                .createDictsButton()
                .fillInTheFieldNameOfTheDirectory(dictionaryName)
                .fillInTheNicknameField(nickDictionary)
                .fillInTheNameField()
                .fillInTheDataTypeField()
                .clickTheSaveButton()
                .checkErrorMessage(REQUIRED_FIELDS_NOT_FIELD.content);
    }

    @Test
    @AllureId("21858")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(25)
    @Tags({@Tag("catalogs"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("negative"),
            @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Создать справочник без обязательного поля \"Наименование справочника\"")
    @Description("Проверить, что при сохранении нового справочника без обязательного поля" +
            " \"Наименование справочника\", появляется всплывающее окно с сообщение об ошибки \"Не заполнены обязательные поля.\"")
    void createDirectoryWithoutOneRequiredFieldDirectoryName() {
        sidebarPage.clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage.checkDictsPageLoad()
                .createDictsButton()
                .fillInTheDirectoryNicknameField(nickDict)
                .fillInTheNicknameField(nickDictionary)
                .fillInTheNameField()
                .fillInTheDataTypeField()
                .clickTheSaveButton()
                .checkErrorMessage(REQUIRED_FIELDS_NOT_FIELD.content);
    }

    @Test
    @AllureId("23098")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(26)
    @Component("Справочники")
    @Tags({@Tag("catalogs"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Создать справочник без обязательного поля \"Ник\"")
    @Description("Проверить, что при сохранении нового справочника без обязательного поля \"Ник\"," +
            " при нажатии на кнопку \"Сохранить\" появляется всплывающее сообщение с ошибкой " +
            "\"TypeError: Cannot read properties of undefined (reading 'match')\"")
    void createDirectoryWithoutOneRequiredFieldNick() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage
                .checkDictsPageLoad()
                .createDictsButton()
                .fillInTheDirectoryNicknameField(nickDict)
                .fillInTheFieldNameOfTheDirectory(dictionaryName)
                .fillInTheNameField()
                .fillInTheDataTypeField()
                .clickTheSaveButton()
                .checkErrorMessage("TypeError: Cannot read properties of undefined (reading 'match')");
    }

    @Test
    @AllureId("22944")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(27)
    @Component("Справочники")
    @Tags({@Tag("catalogs"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Создать справочник без одного обязательного поля \"Наименование\"")
    @Description("Проверить, что при сохранении нового справочника без обязательного поля \"Наименование\"," +
            "при нажатии на кнопку \"Сохранить\" появляется всплывающее сообщение с ошибкой \"Не заполнены обязательные поля.\"")
    void createDirectoryWithoutOneRequiredFieldName() {
        sidebarPage.clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage.checkDictsPageLoad()
                .createDictsButton()
                .fillInTheDirectoryNicknameField(nickDict)
                .fillInTheFieldNameOfTheDirectory(dictionaryName)
                .fillInTheNicknameField(nickDictionary)
                .fillInTheDataTypeField()
                .clickTheSaveButton()
                .checkErrorMessage(CAN_NOT_CREATE_DICTIONARY_REQUIRED_FIELD.content);
    }

    @Test
    @AllureId("23148")
    @Owner("Gordienko")
    @Layer("ui")
    @UserParameter(28)
    @Tags({@Tag("catalogs"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("negative"),
            @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Создать справочник без обязательного поля \"Тип данных\"")
    @Description("Проверить, что при сохранении нового справочника без обязательного поля \"Тип данных\"," +
            " при нажатии на кнопку \"Сохранить\" появляется всплывающее сообщение с ошибкой \"Не заполнены обязательные поля.\"")
    void createDirectoryWithoutOneRequiredFieldDataType() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage
                .checkDictsPageLoad()
                .createDictsButton()
                .fillInTheDirectoryNicknameField(nickDict)
                .fillInTheFieldNameOfTheDirectory(dictionaryName)
                .fillInTheNicknameField(nickDictionary)
                .fillInTheNameField()
                .clickTheSaveButton()
                .checkErrorMessage(CAN_NOT_CREATE_DICTIONARY_REQUIRED_FIELD.content);
    }

    @Test
    @AllureId("23103")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(29)
    @Tags({@Tag("catalogs"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("negative"),
            @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Создать справочник с уже существующим \"Ник справочника\"")
    @Description("Проверить, что при нажатии на кнопку Сохранить появляется всплывающее сообщение с ошибкой " +
            "\"Словарь с таким nick уже существует.\"")
    void createDictWithExistingName() {
        final String nicDict = "Actions";
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage
                .checkDictsPageLoad()
                .createDictsButton()
                .fillInTheDirectoryNicknameField(nicDict)
                .clickTheSaveButton()
                .checkErrorMessage(CAN_NOT_CREATE_DICTIONARY_EXISTING_NAME.content);
    }

    @Test
    @AllureId("23104")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(30)
    @Component("Справочники")
    @Tags({@Tag("catalogs"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("negative"),
            @Tag("platform")})
    @DisplayName("Создать справочник c числовым значением в поле \"Ник\"")
    @Description("Проверить, что при вводе в поле \"Ник\" числового значения и при нажатии на кнопку \"Сохранить\" " +
            "появляется всплывающее сообщение с ошибкой \"Невозможно создать ник атрибута справочника, начинающегося с символа 4.\"")
    void createDictionaryWithNumberInTheNick() {
        final String numberNick = "4";
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage
                .checkDictsPageLoad()
                .createDictsButton()
                .fillInTheDirectoryNicknameField(nickDict)
                .fillInTheFieldNameOfTheDirectory(dictionaryName)
                .fillInTheNicknameField(numberNick)
                .fillInTheNameField()
                .clickTheSaveButton()
                .checkErrorMessages(CAN_NOT_CREATE_DICTIONARY_NICK_NUMBER.content);
    }

    @Test
    @OnPreprodAndStageAndLcsOnly
    @Defect({"https://itpm.mos.ru/browse/CDP-1429"})
    @AllureId("23159")
    @Owner("Soldatov")
    @Layer("ui")
    @UserParameter(31)
    @Tags({@Tag("catalogs"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("positive"),
            @Tag("onlyStageAndPreprod"), @Tag("defect")})
    @Component("Справочники")
    @DisplayName("Сохранение справочника с обязательным полем \"Наименование справочника\"")
    @Description("Проверить, что при отсутствие заполнения поля \"Наименование справочника\" получаем ошибку \"Не заполнены обязательные поля\"")
    void checkEditDirectoryNameDict() {
        sidebarPage
                .clickSidebarMenu(SETTINGS)
                .goToSubMenu(SETTINGS, REFERENCE_BOOKS);
        dictPage
                .checkDictsPageLoad()
                .searchDictCode(DICTIONARY_REFERENCE_FOR_EDITING_CODE)
                .checkSearchDict(DICTIONARY_REFERENCE_FOR_EDITING_CODE)
                .clickOnThePencilButtonInTheDirectory()
                .checkFormCreateDictionary()
                .clearFieldNameOfTheDirectory()
                .saveButton()
                .checkError();

    }

    @Test
    @Tag("debug")
    @Component("Справочники")
    @DisplayName("Проверка создания диагностической карты при падении теста")
    @Description("В Аллюр приходит диагностическая карта, в которой показываются скрины если тест упал и конфигурация Selenoid, " +
            "что-бы не искать логи в сборке")
    void shouldFailToCheckScreenshot() {
        open("https://exdsda.ru/");
        $("not-existing-element").click();
    }

    @Test
    @Tag("debug")
    @Component("Справочники")
    @DisplayName("Падение до открытия браузера")
    void failedBeforeBrowser() {
        throw new RuntimeException("fail before open");
    }
}

