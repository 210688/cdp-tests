package api.steps.cdp2;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import pages.cdp2.FormAddingGuPage;

import java.util.List;

import static authorization.spec.AuthSpec.givenServiceUserCdpV2;
import static com.codeborne.selenide.Selenide.executeJavaScript;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;

public class NavigatorCdp2Steps {
    static String token;

/*    @Step("Получение bearer токена для авторизации в swagger")
    public NavigatorCdp2Steps getBearerToken() {
        token = executeJavaScript("return window.localStorage.getItem('access_token');");
        if (token == null || token.isEmpty()) {
            throw new RuntimeException("Токен не найден!");
        }
        return this;
    }

    @Step("Получение списка наименований госуслуг в справочнике DICT_GU и проверка на добавление в справочник созданной госуслуги")
    public NavigatorCdp2Steps getListOfNameGuInDictionary(int httpStatusCode) {
        return step("Получение списка наименований госуслуг в справочнике DICT_GU и проверка на добавление в справочник созданной госуслуги", () -> {
            Response response = RestAssured.given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("https://newsmart-stage.mos.ru/dictionaries/v1/163/values?attributes=NAME");

            checkStatusCode(response.statusCode(), httpStatusCode);
            List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");

            assertThat("Ответ содержит 'Госуслуга для автотестов'",
                    allValues, hasItem("Госуслуга для автотестов"));
            return this;});
    }
    @Step("Получение списка наименований госфункций в справочнике DICT_GF и проверка на добавление в справочник созданной госфункции")
    public NavigatorCdp2Steps getListOfNameGfInDictionary(int httpStatusCode) {
        return step("Получение списка наименований госфункций в справочнике DICT_GF и проверка на добавление в справочник созданной госфункции", () -> {
            Response response = RestAssured.given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("https://newsmart-stage.mos.ru/dictionaries/v1/164/values?attributes=NAME");

            checkStatusCode(response.statusCode(), httpStatusCode);
            List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");

            assertThat("Ответ содержит 'Госфункция для автотестов'",
                    allValues, hasItem("Госфункция для автотестов"));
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
    }
    @Step("Проверка на наличие в списке наименований госфункций в справочнике DICT_GF созданной госфункции")
    public boolean checkCreatedGfInDictionary(int httpStatusCode) {
        Response response = RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("https://newsmart-stage.mos.ru/dictionaries/v1/164/values?attributes=NAME");

        checkStatusCode(response.statusCode(), httpStatusCode);
        List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");

        return allValues.contains("Госфункция для автотестов");
    }*/
    public FormAddingGuPage getListOfNameGuInDictionary() {
        return step("Получение списка наименований госуслуг в справочнике DICT_GU и проверка на добавление в справочник созданной госуслуги", () -> {
            Response response = givenServiceUserCdpV2()
                    .get("https://newsmart-stage.mos.ru/dictionaries/v1/163/values?attributes=NAME");
            checkStatusCode(response.statusCode(), 200);
            List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");
            //List<String> allValues = response.jsonPath().getList("elements");



            assertThat("Ответ содержит 'Госуслуга для автотестов'",
                    allValues, hasItem("Госуслуга для автотестов"));
            return response.as(FormAddingGuPage.class);});
    }
    @Step("Проверка на наличие в списке наименований госуслуг в справочнике DICT_GU созданной госуслуги")
    public boolean checkCreatedGuInDictionary() {
        Response response = givenServiceUserCdpV2()
                .get("/dictionaries/v1/163/values?attributes=NAME")
                .then()
                .extract().response();
        checkStatusCode(response.statusCode(), 200);
        List<String> allValues = response.jsonPath().getList("elements.collect { it.values }.flatten()");

        return allValues.contains("Госуслуга для автотестов");
    }
}
