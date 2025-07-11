package pages.cdp2;

import api.steps.cdp2.NavigatorCdp2Steps;
import com.codeborne.selenide.SelenideElement;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;


import java.util.List;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static config.ConfigHelper.getFormAddingGuUrlCdp2;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FormAddingGuPage {

    public NavigatorCdp2Steps navigatorCdp2Steps = new NavigatorCdp2Steps();

    private static final SelenideElement
            formAddingGuText = $(".bs-text-ex__h3"),
            guNameField = $("input[placeholder='Укажите наименование']"),
            agencyOfGuField = $(byText("Укажите орган")),
            statusOfGuField = $(byText("Укажите статус госуслуги")),
            chooseStatusOfGuField = $(byText("Активен")),
            filledFieldAgencyOfGu = $("a[text()='Правительство Москвы']"),
            chooseAgencyOfGuField = $(byText("Правительство Москвы")),
            legalBasisOfGuField = $("textarea[placeholder='Укажите правовые основания']"),
            resultProvisionOfGuField = $("textarea[placeholder='Укажите наименование результата']"),
            requestProvisionApplicantOfGuField = $("textarea[placeholder='Укажите требования']"),
            serviceProvisionPeriodOfGuField = $("input[placeholder='Укажите срок']"),
            requiredListOfDocumentsOfGuField = $("textarea[placeholder='Укажите перечень документов']"),
            amountOfFeeChargedToTheApplicantOfGuField = $("textarea[placeholder='Укажите размер платы']"),
            otherRequirementsOfGuField = $("textarea[placeholder='Укажите иные требования']"),
            selectorOfGu = $("a.selector-parameters-item__value.selector-parameters-combo__value"),
            selectCreateGu = $("div[title='Госуслуга для автотестов']"),
            addOrChangeButton = $(byText("Добавить/изменить")),
            listOfGroundsForRefusalAcceptDocumentsOfGuField = $$("textarea[placeholder='Укажите перечень оснований']").first(),
            listOfGroundsForSuspensionOfProvisionOrRefusalPublicServicesOfGuField = $$("textarea[placeholder='Укажите перечень оснований']").last(),
            circleApplicantsOfGuField = $("textarea[placeholder='Укажите круг заявителей']");

    String valueOfnameOfGu = "Госуслуга для автотестов";
    String valueOfbasisOfGuField = "Правовое основание для тестовой госуслуги";
    String newValueOfbasisOfGuField = "Тестовое основание для тестовой госуслуги";
    String valueOfresultProvision = "Тестовый результат";
    String valueOfCircleOfApplicants = "Тестовый круг";
    String newValueOfCircleOfApplicants = "Новый тестовый круг";
    String valueOfRequestProvisionApplicant = "Тестовое требование";
    String valueOFListOfGroundsForRefusalAcceptDocuments = "Тестовый перечень для отказа";
    String valueOFListOfGroundsForSuspensionOfProvisionOrRefusalPublicServices = "Тестовый перечень для приостановления или отказа";
    String valueOFAmountOfFeeChargedToTheApplicant = "Тестовый размер платы 500";
    String valueOFOtherRequirements = "Иные тестовые требования";
    String valueOFServiceProvisionPeriod = "2";
    String valueOFRequiredListOfDocuments = "Тестовый перечень";



    static String token;


    @Step("Открыть страницу \"Добавление/изменение ГУ\"")
    public FormAddingGuPage openFormAddingGuPage() {
        open(getFormAddingGuUrlCdp2());
        return this;
    }

    @Step("Проверить название заголовка формы 'Добавление/изменение ГУ'")
    public FormAddingGuPage shouldVisibleFormAddingGu() {
        formAddingGuText.shouldHave(text("Добавление/изменение ГУ"));
        return this;
    }

    @Step("Ввести в поле \"Наименование государственной услуги\" наименование \"Госуслуга для автотестов\"")
    public FormAddingGuPage enterNameGu() {
        guNameField.setValue(valueOfnameOfGu);
        return this;
    }

    @Step("Выбрать в поле \"Наименование органа, предоставляющего государственную услугу\" значение \"Правительство Москвы\"")
    public FormAddingGuPage enterAgencyOfGuField() {
        agencyOfGuField.click();
        chooseAgencyOfGuField.click();
        //filledFieldAgencyOfGu.shouldBe(visible);
        return this;
    }

    @Step("Ввести в поле \"Правовые основания для предоставления государственной услуги\" основание \"Правовое основание для тестовой госуслуги\"")
    public FormAddingGuPage enterLegalBasisOfGuField(String value) {
        legalBasisOfGuField.setValue(value);
        return this;
    }

    @Step("Ввести в поле \"Результат предоставления государственной услуги\" результат \"Тестовый результат\"")
    public FormAddingGuPage enterResultProvisionOfGuField() {
        resultProvisionOfGuField.setValue(valueOfresultProvision);
        return this;
    }

    @Step("Ввести в поле \"Круг заявителей\" результат \"Тестовый круг\"")
    public FormAddingGuPage enterCircleOfApplicants(String value) {
        circleApplicantsOfGuField.setValue(value);
        return this;
    }

    @Step("Ввести в поле \"Требование предоставления заявителю государственной услуги\" результат \"Тестовое требование\"")
    public FormAddingGuPage enterRequestProvisionApplicant() {
        requestProvisionApplicantOfGuField.setValue(valueOfRequestProvisionApplicant);
        return this;
    }

    @Step("Ввести в поле \"Перечень оснований для отказа в приеме документов, необходимых для предоставления государственной услуги\" результат \"Тестовый перечень для отказа\"")
    public FormAddingGuPage enterListOfGroundsForRefusalAcceptDocuments() {
        listOfGroundsForRefusalAcceptDocumentsOfGuField.setValue(valueOFListOfGroundsForRefusalAcceptDocuments);
        return this;
    }

    @Step("Ввести в поле \"Перечень оснований для приостановления предоставления государственной услуги или отказа в предоставлении государственной услуги\" результат \"Тестовый перечень для приостановления или отказа\"")
    public FormAddingGuPage enterListOfGroundsForSuspensionOfProvisionOrRefusalPublicServices() {
        listOfGroundsForSuspensionOfProvisionOrRefusalPublicServicesOfGuField.setValue(valueOFListOfGroundsForSuspensionOfProvisionOrRefusalPublicServices);
        return this;
    }

    @Step("Ввести в поле \"Размер платы, взимаемой с заявителя при предоставлении государственной услуги, и способы ее взимания\" результат \"Тестовый размер платы 500\"")
    public FormAddingGuPage enterAmountOfFeeChargedToTheApplicant() {
        amountOfFeeChargedToTheApplicantOfGuField.setValue(valueOFAmountOfFeeChargedToTheApplicant);
        return this;
    }

    @Step("Ввести в поле \"Иные требования к предоставлению государственной услуги\" результат \"Иные тестовые требования\"")
    public FormAddingGuPage enterOtherRequirements() {
        otherRequirementsOfGuField.setValue(valueOFOtherRequirements);
        return this;
    }

    @Step("Ввести в поле \"Срок предоставления государственной услуги\" срок в днях \"2\"")
    public FormAddingGuPage enterServiceProvisionPeriod() {
        serviceProvisionPeriodOfGuField.setValue(valueOFServiceProvisionPeriod);
        return this;
    }

    @Step("Ввести в поле \"Перечень документов, необходимых для предоставления государственной услуги\" результат \"Тестовый перечень\"")
    public FormAddingGuPage enterRequiredListOfDocuments() {
        requiredListOfDocumentsOfGuField.setValue(valueOFRequiredListOfDocuments);
        return this;
    }

    @Step("Выбрать в поле \"Статус госуслуги\" значение \"Активен\"")
    public FormAddingGuPage enterStatusOfGuField() {
        statusOfGuField.click();
        chooseStatusOfGuField.click();
        return this;
    }

    @Step("Нажать на кнопку \"Добавить/изменить\" для создания госуслуги")
    public FormAddingGuPage clickAddingChangeGuButton() {
        addOrChangeButton.click();
        return this;
    }
    @Step("Заполнение полей и создание госуслуги \"Госуслуга для автотестов\" на форме \"Добавление/изменение ГУ\"")
    public FormAddingGuPage createTestGu() {
        enterNameGu()
                .enterAgencyOfGuField()
                .enterLegalBasisOfGuField(valueOfbasisOfGuField)
                .enterResultProvisionOfGuField()
                .enterCircleOfApplicants(valueOfCircleOfApplicants)
                .enterRequestProvisionApplicant()
                .enterServiceProvisionPeriod()
                .enterRequiredListOfDocuments()
                .enterListOfGroundsForRefusalAcceptDocuments()
                .enterListOfGroundsForSuspensionOfProvisionOrRefusalPublicServices()
                .enterAmountOfFeeChargedToTheApplicant()
                .enterOtherRequirements()
                .enterStatusOfGuField()
                .clickAddingChangeGuButton();
        return this;
    }

    @Step("Проверить создание госуслуги \"Госуслуга для автотестов\" на форме \"Добавление/изменение ГУ\"")
    public FormAddingGuPage checkOfCreateGu() {
        selectorOfGu
                .shouldHave(text("Госуслуга для автотестов"))
                .shouldBe(visible);
        return this;
    }

/*    @Step("Получение bearer токена для авторизации в swagger")
    public FormAddingGuPage getBearerToken() {
        token = executeJavaScript("return window.localStorage.getItem('access_token');");
        if (token == null || token.isEmpty()) {
            throw new RuntimeException("Токен не найден!");
        }
        return this;
    }

    @Step("Получение списка наименований госуслуг в справочнике DICT_GU и проверка на добавление в справочник созданной госуслуги")
    public FormAddingGuPage getListOfNameGuInDictionary(int httpStatusCode) {
        return step("Получение списка наименований госуслуг в справочнике DICT_GU и проверка на добавление в справочник созданной госуслуги", () -> {
            Response response = RestAssured.given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("https://newsmart-stage.mos.ru/dictionaries/v1/163/values?attributes=NAME");

            checkStatusCode(response.statusCode(), httpStatusCode);
            List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");

            // Проверяем наличие нужного наименования
            assertThat("Ответ содержит 'Госуслуга для автотестов'",
                    allValues, hasItem("Госуслуга для автотестов"));
            return this;});
    }
    @Step("Проверка на наличие в списке наименований госуслуг в справочнике DICT_GU созданной госуслуги")
    public boolean checkCreatedGuInDictionary(int httpStatusCode) {
            Response response = RestAssured.given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("https://newsmart-stage.mos.ru/dictionaries/v1/163/values?attributes=NAME");

            checkStatusCode(response.statusCode(), httpStatusCode);
            List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");

            return allValues.contains("Госуслуга для автотестов");
    }*/
/*@Step("Получение списка наименований госуслуг в справочнике DICT_GU и проверка на добавление в справочник созданной госуслуги")
public FormAddingGuPage getListOfNameGuInDictionary() {
    navigatorCdp2Steps.getListOfNameGuInDictionary();
    return this;
}*/
    @Step("Получение списка наименований госуслуг в справочнике DICT_GU и проверка на добавление в справочник созданной госуслуги")
public FormAddingGuPage getListOfNameGuInDictionary() {
        navigatorCdp2Steps
                .getBearerToken()
                .getListOfNameGuInDictionary(SC_OK);
    return this;
}


    @Step("Выбор в выпадающем списке созданную госуслугу \"Госуслуга для автотестов\" на форме \"Добавление/изменение ГУ\"")
    public FormAddingGuPage chooseOfCreatedGu() {
        selectorOfGu.click();
        selectCreateGu.click();
        return this;
    }
    @Step("Редактирование полей созданной госуслуги \"Госуслуга для автотестов\" на форме \"Добавление/изменение ГУ\"")
    public FormAddingGuPage changeOfCreatedGuFields() {
        enterLegalBasisOfGuField(newValueOfbasisOfGuField)
                .enterCircleOfApplicants(newValueOfCircleOfApplicants)
                .clickAddingChangeGuButton()
                .checkOfCreateGu();
        return this;
    }
}
