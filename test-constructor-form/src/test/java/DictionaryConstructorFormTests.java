import api.model.request.dictionary.AttributesOptions;
import api.model.request.dictionary.DictionaryRequest;
import api.steps.constructorForm2.FormRegistry;
import helpers.constructorForm.ModelHelper;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.DeleteObjectFromCreate;
import helpers.junit.annotations.Layer;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.FormSetupResult;
import models.constructorForm.ReportSetupResult;
import models.constructorForm.SourceResponse;
import models.constructorForm.SuccessObjectDto;
import models.constructorForm.objectForm.ServerModelResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.constructorFormUtils.dictionary.ExpectedAttrs;

import java.util.List;

import static api.steps.constructorForm2.ObjectApi.createObject;
import static api.steps.constructorForm2.dictionary.DictionaryAssertions.checkAttributesAddedToDictionary;
import static api.steps.constructorForm2.dictionary.DictionaryAssertions.checkDefaultDictionaryStructureRegression;
import static api.steps.constructorForm2.dictionary.DictionarySteps.getDictionaryStructure;
import static data.enums.constructorForm2.DataKey.DICTIONARY_ID;
import static helpers.constructorForm.DataValueProviderConstructorForm2.intValue;
import static helpers.constructorForm.ModelHelper.DEFAULT_ATTRIBUTES;
import static helpers.constructorForm.ModelHelper.dictionary;
import static helpers.constructorForm.ObjectType.*;
import static steps.AssertionService.checkObjectsExistWithNames;
import static steps.ConstructorFormSteps.*;
import static utils.constructorFormUtils.AttributeFixtures.*;
import static utils.constructorFormUtils.dictionary.ExpectedSets.combine;
import static utils.constructorFormUtils.dictionary.ExpectedSets.defaults;


@DeleteObjectFromCreate
@ServiceUser
public class DictionaryConstructorFormTests {

/*    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения формы")
    @Component("Добавление отчета и кнопки")
    @AllureId("21610")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить отчет и кнопку в форму")
    @Description("Проверить, что форма содержит кнопку сохранения и данные из тестового справочника")
    void checkAddButtonAndElementInForm(FormRegistry registry) {
        SuccessObjectDto dto = createObject(FORM);
        int formId = dto.getId();
        registry.register(formId);
        String code = dto.getCode();
        int objectVersion = dto.getObjectVersion();

        SuccessObjectDto updatedDto = saveModelForm(
                String.valueOf(formId),
                code,
                String.valueOf(objectVersion),
                200
        );
        int newObjectVersion = updatedDto.getObjectVersion();

        addButtonAndElementsToForm(
                String.valueOf(formId),
                code,
                String.valueOf(newObjectVersion),
                200
        );
    }*/

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения формы")
    @AllureId("21608")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить источники")
    @Description("Проверить, что к форме добавлены новые источники данных (отчет и справочник)")
    void addSource(FormRegistry formRegistry) {

        SuccessObjectDto createdForm = createObject(FORM);
        int formId = createdForm.getId();
        formRegistry.register(formId);

        SourceResponse objectVersionIdDefault = new SourceResponse()
                .setCardSourceId(null)
                .setOptions(null)
                .setObjectVersion(0);

        SourceResponse savedObjectVersion =
                saveModelFormGetObjectVersionId(String.valueOf(formId), objectVersionIdDefault, 200);

        int actualVersion = savedObjectVersion.getObjectVersion();

        FormSetupResult result = ModelHelper.dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .create();

        int dictionaryId = result.getDictionaryId();

        ReportSetupResult persistentReport =
                ModelHelper.report(FORM_REPORT)
                        .registerForCleanup(formRegistry)
                        .forDictionary(dictionaryId)
                        .create();

        int reportId = persistentReport.getReportId();

        saveModelFormAddFromDictionaryAndReport(
                String.valueOf(formId),
                String.valueOf(dictionaryId),
                String.valueOf(reportId),
                String.valueOf(actualVersion),
                200
        );
        ServerModelResponse listResponse = getListObjectForm(String.valueOf(formId), 200);
        checkObjectsExistWithNames(listResponse,
                "Справочник для добавления на форму",
                "Отчёт для добавления на форму",
                2);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("История изменений/Добавление атрибута")
    @AllureId("32687")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Создать словарь с атрибутами по умолчанию")
    @Description("Проверить, что при создании словаря добавляются атрибуты по умолчанию ID, NAME и ORD")
    void shouldAddDefaultAttributesWhenDictionaryCreated(FormRegistry formRegistry) {
        FormSetupResult result = dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .withDefaultElements()
                .withAttributes(DEFAULT_ATTRIBUTES)
                .create();
        int dictionaryId = result.getDictionaryId();
        Response response = getObjectsDictionary(dictionaryId, 200);
        checkAttributesAddedToDictionary(response, dictionaryId, defaults());
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("История изменений/Добавление атрибута")
    @AllureId("32690")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить атрибут AUTHOR в тестовый справочник")
    @Description("Проверить корректное создание атрибута AUTHOR и неизменность дефолтных атрибутов")
    void shouldAddAuthorAttributesWhenDictionaryCreated(FormRegistry formRegistry) {
        FormSetupResult result = dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .withDefaultElements()
                .withAttributes(DEFAULT_ATTRIBUTES)
                .withAdditionalAttributes(author())
                .create();
        int dictionaryId = result.getDictionaryId();
        Response response = getObjectsDictionary(dictionaryId, 200);
        checkAttributesAddedToDictionary(
                response,
                dictionaryId,
                combine(List.of(
                        defaults(),
                        List.of(ExpectedAttrs.author())
                ))
        );
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("История изменений/Добавление атрибута")
    @AllureId("33256")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавление атрибута CHANGE_AUTHOR в справочник")
    @Description("Проверить, что при добавлении атрибута CHANGE_AUTHOR он корректно создаётся и дефолтные атрибуты остаются без изменений")
    void shouldAddChangeAuthorAttributesWhenDictionaryCreated(FormRegistry formRegistry) {
        FormSetupResult result = dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .withDefaultElements()
                .withAttributes(DEFAULT_ATTRIBUTES)
                .withAdditionalAttributes(changeAuthor())
                .create();
        int dictionaryId = result.getDictionaryId();
        Response response = getObjectsDictionary(dictionaryId, 200);
        checkAttributesAddedToDictionary(
                response,
                dictionaryId,
                combine(List.of(
                        defaults(),
                        List.of(ExpectedAttrs.changeAuthor())
                ))
        );
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("История изменений/Добавление атрибута")
    @AllureId("33259")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("debug")})
    @DisplayName("Добавление атрибута CREATED_DATE в справочник")
    @Description("Проверить, что при добавлении атрибута CREATED_DATE он корректно создаётся и дефолтные атрибуты остаются без изменений")
    void shouldAddCreatedDateAttributesWhenDictionaryCreated(FormRegistry formRegistry) {
        FormSetupResult result = dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .withDefaultElements()
                .withAttributes(DEFAULT_ATTRIBUTES)
                .withAdditionalAttributes(createdDate())
                .create();
        int dictionaryId = result.getDictionaryId();
        Response response = getObjectsDictionary(dictionaryId, 200);
        checkAttributesAddedToDictionary(
                response,
                dictionaryId,
                combine(List.of(
                        defaults(),
                        List.of(ExpectedAttrs.createdDate())
                ))
        );
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("История изменений/Добавление атрибута")
    @AllureId("33257")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("debug")})
    @DisplayName("Добавление атрибута CHANGED_DATA в справочник")
    @Description("Проверить, что при добавлении атрибута CHANGED_DATA он корректно создаётся и дефолтные атрибуты остаются без изменений")
    void shouldAddChangeDataAttributesWhenDictionaryCreated(FormRegistry formRegistry) {
        FormSetupResult result = dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .withDefaultElements()
                .withAttributes(DEFAULT_ATTRIBUTES)
                .withAdditionalAttributes(changedData())
                .create();
        int dictionaryId = result.getDictionaryId();
        Response response = getObjectsDictionary(dictionaryId, 200);
        checkAttributesAddedToDictionary(
                response,
                dictionaryId,
                combine(List.of(
                        defaults(),
                        List.of(ExpectedAttrs.changedData())
                ))
        );
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("История изменений/Добавление атрибута")
    @AllureId("32688")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("debug")})
    @DisplayName("Добавить атрибуты FILE и BOOLEAN в тестовый справочник")
    @Description("Проверить успешное добавление атрибутов FILE и BOOLEAN в тестовый справочник")
    void shouldAddFileAndBooleanAttributesWhenDictionaryCreated(FormRegistry formRegistry) {
        FormSetupResult result = dictionary(DICTIONARY)
                .registerForCleanup(formRegistry)
                .withDefaultElements()
                .withAttributes(DEFAULT_ATTRIBUTES)
                .withAdditionalAttributes(file(), bool())
                .create();
        int dictionaryId = result.getDictionaryId();
        Response response = getObjectsDictionary(dictionaryId, 200);
        checkAttributesAddedToDictionary(response, dictionaryId, defaults());
    }


    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("История изменений/Добавление атрибута")
    @AllureId("20816")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2"), @Tag("debug")})
    @DisplayName("Получить структуру справочника после создания")
    @Description("Проверить, получение структуры справочника после создания")
    void getDictionaryInstanceByRequest() {
        int dictionaryId = intValue(DICTIONARY_ID);
        DictionaryRequest request =
                DictionaryRequest.builder()
                        .dictionaryId(dictionaryId)
                        .limit(1001)
                        .attributesOptions(
                                AttributesOptions.builder()
                                        .loadAllAttributes(true)
                                        .build()
                        )
                        .build();

        Response response = getDictionaryStructure(request, 200);
        checkDefaultDictionaryStructureRegression(response, dictionaryId);
    }
}


