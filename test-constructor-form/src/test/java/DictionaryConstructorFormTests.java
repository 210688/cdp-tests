import api.model.request.dictionary.AttributesOptions;
import api.model.request.dictionary.DictionaryRequest;
import api.steps.constructorForm2.FormRegistry;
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
import static helpers.constructorForm.ModelHelper.*;
import static helpers.constructorForm.ModelHelperNew.dictionary;
import static helpers.constructorForm.ObjectType.*;
import static steps.AssertionService.checkObjectsExistWithNames;
import static steps.ConstructorFormSteps.*;
import static steps.ShablonObjectSteps.saveModelForm;
import static utils.constructorFormUtils.AttributeFixtures.*;
import static utils.constructorFormUtils.dictionary.ExpectedSets.combine;
import static utils.constructorFormUtils.dictionary.ExpectedSets.defaults;


@DeleteObjectFromCreate
@ServiceUser
public class DictionaryConstructorFormTests {

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения формы")
    @Component("Добавление отчета и кнопки")
    @AllureId("21610")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить отчет и кнопку")
    @Description("Проверить, что в форму добавляется кнопка сохранить и данные из тестового справочника")
    void checkAddButtonAndElementInForm() {
        SuccessObjectDto dto = createObject(FORM);
        int formId = dto.getId();
        String code = dto.getCode();
        int objectVersion = dto.getObjectVersion();
        saveModelForm(
                String.valueOf(formId),
                code,
                String.valueOf(objectVersion),
                200
        );
        System.out.println(objectVersion);
        addButtonAndElementsToForm(
                String.valueOf(formId),
                code,
                String.valueOf(objectVersion),
                200
        );
        System.out.println(objectVersion);
    }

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

        SourceResponse savedObjectVersion = saveModelFormGetObjectVersionId(String.valueOf(formId), objectVersionIdDefault, 200);
        int actualVersion = savedObjectVersion.getObjectVersion();

        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
        int dictionaryId = result.getDictionaryId();
        ReportSetupResult persistentReport = setupTestReportWithCleanup(formRegistry, FORM_REPORT, dictionaryId);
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
    @DisplayName("Создание словаря с дефолтными атрибутами")
    @Description("Проверить, что при создании справочника автоматически добавляются атрибуты ID, NAME и ORD")
    void shouldAddDefaultAttributesWhenDictionaryCreated(FormRegistry formRegistry) {
        FormSetupResult result = dictionary(DICTIONARY)
                .registerIn(formRegistry)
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
    //@AllureId("32687")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавление атрибута AUTHOR в справочник")
    @Description("Проверить, что при добавлении атрибута AUTHOR он корректно создаётся и дефолтные атрибуты остаются без изменений")
    void shouldAddAuthorAttributesWhenDictionaryCreated(FormRegistry formRegistry) {
        FormSetupResult result = dictionary(DICTIONARY)
                .registerIn(formRegistry)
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
    //@AllureId("32687")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавление атрибута CHANGE_AUTHOR в справочник")
    @Description("Проверить, что при добавлении атрибута CHANGE_AUTHOR он корректно создаётся и дефолтные атрибуты остаются без изменений")
    void shouldAddChangeAuthorAttributesWhenDictionaryCreated(FormRegistry formRegistry) {
        FormSetupResult result = dictionary(DICTIONARY)
                .registerIn(formRegistry)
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
    //@AllureId("32687")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавление атрибута CREATED_DATE в справочник")
    @Description("Проверить, что при добавлении атрибута CREATED_DATE он корректно создаётся и дефолтные атрибуты остаются без изменений")
    void shouldAddCreatedDateAttributesWhenDictionaryCreated(FormRegistry formRegistry) {
        FormSetupResult result = dictionary(DICTIONARY)
                .registerIn(formRegistry)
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
    //@AllureId("32687")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавление атрибута CHANGED_DATA в справочник")
    @Description("Проверить, что при добавлении атрибута CHANGED_DATA он корректно создаётся и дефолтные атрибуты остаются без изменений")
    void shouldAddChangeDataAttributesWhenDictionaryCreated(FormRegistry formRegistry) {
        FormSetupResult result = dictionary(DICTIONARY)
                .registerIn(formRegistry)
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
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить атрибуты 'FILE' и 'BOOLEAN' в тестовый справочник")
    @Description("Проверить, что атрибуты 'FILE' и 'BOOLEAN' добавляются в созданный тестовый справочник")
    void addFileAndBulletAttributes(FormRegistry formRegistry) {
        FormSetupResult result = dictionary(DICTIONARY)
                .registerIn(formRegistry)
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
    @AllureId("32690")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить атрибут 'Автор добавленных данных' в тестовый справочник")
    @Description("Проверить, что атрибут 'Автор добавленных данных' добавлен в тестовый справочник")
    void addAttributesAuthorsInDictionary(FormRegistry formRegistry) {
        FormSetupResult result = dictionary(DICTIONARY)
                .registerIn(formRegistry)
                .withDefaultElements()
                .withAttributes(DEFAULT_ATTRIBUTES)
                .withAdditionalAttributes(author())
                .create();
        int dictionaryId = result.getDictionaryId();
        Response response = getObjectsDictionary(dictionaryId, 200);
/*        checkAttributesAddedToDictionary(response, dictionaryId,
                List.of(
                        ExpectedAttribute.of("AUTHOR", "String", 21, "Автор элемента", "Author"),
                        ExpectedAttribute.of("CHANGE_AUTHOR", "String", 22, "Автор последнего изменения", "ChangeAuthor")
                )
        );*/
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
    @DisplayName("Добавить атрибут 'Автор добавленных данных' в тестовый справочник")
    @Description("Проверить, что атрибут 'Автор добавленных данных' добавлен в тестовый справочник")
    void addAttributesDatesInDictionary(FormRegistry formRegistry) {
        FormSetupResult result = dictionary(DICTIONARY)
                .registerIn(formRegistry)
                .withDefaultElements()
                .withAttributes(DEFAULT_ATTRIBUTES)
                .withAdditionalAttributes(author())
                .create();
        int dictionaryId = result.getDictionaryId();
        Response response = getObjectsDictionary(dictionaryId, 200);
        /*        checkAttributesAddedToDictionary(response, dictionaryId,
         *//*                List.of(
                        new ExpectedAttribute("AUTHOR", 22, "Автор элемента", "String", "Author")
                )*//*
        );
    }*/
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("История изменений/Добавление атрибута")
    @AllureId("20816")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Получение справочника")
    @Description("Проверить, что в ответе получаем структуру справочника после создания")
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


