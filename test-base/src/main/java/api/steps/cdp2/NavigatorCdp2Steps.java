package api.steps.cdp2;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.List;

import static authorization.spec.AuthSpec.givenServiceUserCdpV2;
import static data.endpoints.NavigatorCdp2Endpoint.DICT_GF;
import static data.endpoints.NavigatorCdp2Endpoint.DICT_GU;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;

public class NavigatorCdp2Steps {
    public void getListOfNameGuInDictionary() {
        step("Получение списка наименований госуслуг в справочнике DICT_GU и проверка на добавление в справочник созданной госуслуги", () -> {
            Response response = givenServiceUserCdpV2()
                    .get(DICT_GU.getUrl());
            checkStatusCode(response.statusCode(), 200);
            List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");
            assertThat("Ответ содержит 'Госуслуга для автотестов'",
                    allValues, hasItem("Госуслуга для автотестов"));
        });
    }

    @Step("Получение списка наименований госфункций в справочнике DICT_GF и проверка на добавление в справочник созданной госфункции")
    public void getListOfNameGfInDictionary() {
        step("Получение списка наименований госфункций в справочнике DICT_GF и проверка на добавление в справочник созданной госфункции", () -> {
            Response response = givenServiceUserCdpV2()
                    .get(DICT_GF.getUrl());
            checkStatusCode(response.statusCode(), 200);
            List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");
            assertThat("Ответ содержит 'Госфункция для автотестов'",
                    allValues, hasItem("Госфункция для автотестов"));
        });
    }

    @Step("Проверка на наличие в списке наименований госуслуг в справочнике DICT_GU созданной госуслуги")
    public boolean checkCreatedGuInDictionary() {
        Response response = givenServiceUserCdpV2()
                .get(DICT_GU.getUrl())
                .then()
                .extract().response();
        checkStatusCode(response.statusCode(), 200);
        List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");

        return allValues.contains("Госуслуга для автотестов");
    }

    @Step("Проверка отсутствия в списке наименований созданных госуслуг в справочнике DICT_GU")
    public boolean checkGuIsAbsentInDictionary() {
        Response response = givenServiceUserCdpV2()
                .get(DICT_GU.getUrl())
                .then()
                .extract().response();
        checkStatusCode(response.statusCode(), 200);
        List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");
        return !allValues.contains("Госуслуга для автотестов");
    }

    @Step("Проверка на наличие в списке наименований госфункций в справочнике DICT_GF созданной госфункции")
    public boolean checkCreatedGfInDictionary() {
        Response response = givenServiceUserCdpV2()
                .get(DICT_GF.getUrl());
        checkStatusCode(response.statusCode(), 200);
        List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");

        return allValues.contains("Госфункция для автотестов");
    }

    @Step("Проверка отсутствия в списке наименований созданных госфункций в справочнике DICT_GU")
    public boolean checkGfIsAbsentInDictionary() {
        Response response = givenServiceUserCdpV2()
                .get(DICT_GF.getUrl())
                .then()
                .extract().response();
        checkStatusCode(response.statusCode(), 200);
        List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");
        return !allValues.contains("Госфункция для автотестов");
    }
}
