package api.steps.cdp2;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.List;

import static authorization.constructorForm2.spec.AuthorizationSpec.getConstructorForm2ServiceUser;
import static data.endpoints.NavigatorCdp2Endpoint.*;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;

public class NavigatorCdp2Steps {
    public void getListOfNameGuInDictionary(int httpStatusCode, String guName) {
        step("Получение списка наименований госуслуг в справочнике DICT_GU и проверка на наличие в справочнике созданной госуслуги '{guName}'", () -> {
            Response response = getConstructorForm2ServiceUser()
                    .get(DICT_GU.getUrl());
            checkStatusCode(response.statusCode(), httpStatusCode);
            List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");
            assertThat("Ответ содержит 'Госуслуга для автотестов'",
                    allValues, hasItem(guName));
        });
    }

    @Step("Получение списка наименований госфункций в справочнике DICT_GF и проверка на добавление в справочник созданной госфункции '{gfName}'")
    public void getListOfNameGfInDictionary(int httpStatusCode, String gfName) {
        step("Получение списка наименований госфункций в справочнике DICT_GF и проверка на добавление в справочник созданной госфункции '{gfName}'", () -> {
            Response response = getConstructorForm2ServiceUser()
                    .get(DICT_GF.getUrl());
            checkStatusCode(response.statusCode(), httpStatusCode);
            List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");
            assertThat("Ответ содержит 'Госфункция для автотестов'",
                    allValues, hasItem(gfName));
        });
    }

    @Step("Проверка на наличие в списке наименований госуслуг в справочнике DICT_GU созданной госуслуги")
    public boolean checkCreatedGuInDictionary(int httpStatusCode) {
        Response response = getConstructorForm2ServiceUser()
                .get(DICT_GU.getUrl())
                .then()
                .extract().response();
        checkStatusCode(response.statusCode(), httpStatusCode);
        List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");

        return allValues.contains("Госуслуга для автотестов");
    }

    @Step("Проверка отсутствия в списке наименований созданных госуслуг в справочнике DICT_GU")
    public boolean checkGuIsAbsentInDictionary(int httpStatusCode, String gu) {
        Response response = getConstructorForm2ServiceUser()
                .get(DICT_GU.getUrl())
                .then()
                .extract().response();
        checkStatusCode(response.statusCode(), httpStatusCode);
        List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");
        return !allValues.contains(gu);
    }

    @Step("Проверка на наличие в списке наименований госфункций в справочнике DICT_GF созданной госфункции")
    public boolean checkCreatedGfInDictionary(int httpStatusCode) {
        Response response = getConstructorForm2ServiceUser()
                .get(DICT_GF.getUrl());
        checkStatusCode(response.statusCode(), httpStatusCode);
        List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");
        return allValues.contains("Госфункция для автотестов");
    }

    @Step("Проверка на наличие в списке логина нового пользователя в справочнике 'Dict_users_helloMessage'")
    public boolean checkNewUserLoginInDictionaryUsersHelloMessage(int httpStatusCode) {
        Response response = getConstructorForm2ServiceUser()
                .get(DICT_USERS_HELLOMESSAGE.getUrl());
        checkStatusCode(response.statusCode(), httpStatusCode);
        List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");
        return allValues.contains("sudir-test45");
    }

    @Step("Проверка на наличие в списке логина нового пользователя в справочнике 'dict_new_users'")
    public boolean checkNewUserLoginInDictionaryNewUsers(int httpStatusCode) {
        Response response = getConstructorForm2ServiceUser()
                .get(DICT_NEW_USERS.getUrl());
        checkStatusCode(response.statusCode(), httpStatusCode);
        List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");
        return allValues.contains("sudir-test45");
    }


    @Step("Проверка на наличие в списке логина нового пользователя в справочнике 'Dict_reg_users_states'")
    public boolean checkNewUserLoginInDictionary(int httpStatusCode) {
        Response response = getConstructorForm2ServiceUser()
                .get(DICT_REG_USERS_STATES.getUrl());
        checkStatusCode(response.statusCode(), httpStatusCode);
        List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");
        return allValues.contains("sudir-test45");
    }

    @Step("Проверка отсутствия в списке наименований созданных госфункций в справочнике DICT_GU '{gfName}'")
    public boolean checkGfIsAbsentInDictionary(int httpStatusCode, String gfName) {
        Response response = getConstructorForm2ServiceUser()
                .get(DICT_GF.getUrl())
                .then()
                .extract().response();
        checkStatusCode(response.statusCode(), httpStatusCode);
        List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");
        return !allValues.contains(gfName);
    }
}
