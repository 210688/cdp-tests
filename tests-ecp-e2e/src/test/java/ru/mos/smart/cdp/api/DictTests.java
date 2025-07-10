package ru.mos.smart.cdp.api;

import helpers.dictionary.DictionaryHelper;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.dicts.DictionaryAttributes;
import models.cdp.dicts.DictionaryDataResponse;
import models.cdp.dicts.ErrorMessageResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;

import static api.steps.cdp.bus.BusApiSteps.checkErrorMessageDict;
import static api.steps.cdp.bus.BusApiSteps.navigatorDirectoryViaThePOSTMethod;
import static api.steps.cdp.dictionary.DictionarySteps.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static models.cdp.dicts.DictionaryDataResponse.MetaDict;
import static models.cdp.dicts.DictionaryDataResponse.builder;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_OK;
import static utils.ErrorMessage.REQUIRED_REQUEST_BODY_IS_EMPTY;
import static utils.SoftAssertUtils.assertAll;


@Epic("OASI")
@Feature("CDP")
@Story("CATALOGS")
public class DictTests {
    private final DictionaryHelper dictionaryHelper = new DictionaryHelper();

    @Test
    @AllureId("20516")
    @Owner("Soldatov")
    @Layer("api")
    @Component("Справочники")
    @Tags({@Tag("positive"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("platform")})
    @DisplayName("Получить данные из справочника в формате \"JSON\"")
    @Description("Проверить, что в ответе отдаются актуальные данные справочника в формате json")
    void checkJsonSchemaDictsNavigator() {
        DictionaryAttributes[] dictionaryItems = getDictionaryData("checkDictionaryJson", SC_OK);
        checkDictionaryItem(dictionaryItems, 0, "Тестовые данные",
                "guest", getDocumentValue("DICTIONARY_JSON_ID"), 2);
        assertAll();
    }

    @Test
    @AllureId("21195")
    @Owner("Gordienko")
    @Layer("api")
    @Component("Справочники")
    @Tags({@Tag("negative"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("platform")})
    @DisplayName("Получение данных справочника через неподдерживаемый метод POST")
    @Description("Проверить, что при отправке неподдерживаемого метода (POST) приходит сообщение c ошибкой: \"Required request body is missing\"")
    void availabilityOfTheNavigatorDirectoryViaThePOSTMethod() {
        ErrorMessageResponse errorMessageDictResponse = navigatorDirectoryViaThePOSTMethod(SC_BAD_REQUEST);
        checkErrorMessageDict(errorMessageDictResponse, REQUIRED_REQUEST_BODY_IS_EMPTY.content);
    }

    //@Test
    @Flaky
    @AllureId("23156")
    @Owner("Soldatov")
    @Layer("api")
    @Component("Справочники")
    @Tags({@Tag("negative"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("platform"),
            @Tag("flakyTest")})
    @DisplayName("Создание элемента справочника без обязательных полей")
    @Description("Проверить, что при создании элемента справочника, если не заполнены обязательные поля " +
            "в ответе на запрос придет сообщение об ошибке 'Атрибут обязателен к заполнению'")
    void checkErrorIfRequiredFieldsIsNotField() {
        String code = dictionaryHelper.generateRandomCode();
        String name = dictionaryHelper.generateRandomName();
        String system = "TEST";
        String group = "";
        String dictName = "autotest_dictionary_editing";
        dictionaryHelper.createElementDict(code, name, system, group, SC_BAD_REQUEST);
        DictionaryAttributes[] dictionaryItems = dictionaryHelper.getDictionaryItems(dictName);
        checkAttributeRequiredError(dictionaryItems, group);
    }

    //@Test
    @Flaky
    @AllureId("25582")
    @Owner("Soldatov")
    @Layer("api")
    @Component("Справочники")
    @Tags({@Tag("positive"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("flakyTest")})
    @DisplayName("Добавление новой записи в справочник")
    @Description("Проверить, что новая запись после добавления в справочник  успешно удаляется")
    void createAndDeleteDictionaryItem() {
        String code = dictionaryHelper.generateRandomCode();
        String name = dictionaryHelper.generateRandomName();
        String editDict = "autotest_editing";
        dictionaryHelper.createElementDict(code, name, "TEST", "AUTOTEST", SC_OK);
        DictionaryAttributes[] dictionaryItems = dictionaryHelper.getDictionaryItems(editDict);
        checkCreatedElement(dictionaryItems, code, name, "TEST", "AUTOTEST");
        assertAll();
        String createdId = dictionaryHelper.getElementId(dictionaryItems);
        dictionaryHelper.markItemAsDeleted(createdId, code, name, "TEST", "AUTOTEST");
        DictionaryAttributes[] dictionaryItemsAfterDeletion = dictionaryHelper.getDictionaryItems(editDict);
        checkItemsArrayIsEmpty(dictionaryItemsAfterDeletion);
    }

    //@Test
    @Flaky
    @AllureId("24443")
    @Owner("Soldatov")
    @Layer("api")
    @Component("Справочники")
    @Tags({@Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("platform"),
            @Tag("flakyTest")})
    @DisplayName("Пакетный импорт справочников")
    @Description("Проверить, что справочник при пакетном импорте появляется в списках справочников")
    void checkImportDictionariesFromArchive() throws IOException {
        String dictCode = "import_dictionary";
        String filePath = getDocumentValue("BATCH_IMPORT_DICTIONARY_RESPONSE");
        Response importDict = importBatchDictionary(new File(filePath), SC_OK);
        checkKeyValue(importDict, "20241127_1925_dict_autotest_103_complete.json", true);
        Response statusDict = getDictAsCode(dictCode, SC_OK);
        DictionaryDataResponse dataResponse = builder()
                .metaDict(MetaDict.builder()
                        .nick("import_dictionary")
                        .context("SYSTEM")
                        .name("Для импорта справочника")
                        .hierarchyDict(0)
                        .deleted(1)
                        .sysName("autotest")
                        .transfer(0)
                        .build())
                .build();
        deleteStatusByDict(dataResponse, SC_OK);
        checkStatusDict(statusDict, 0);
    }
}