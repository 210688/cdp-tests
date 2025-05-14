package api.steps.cdp.form;

import io.restassured.response.Response;
import models.cdp.cdpMain.FormData;

import static authorization.spec.AuthSpec.getAuthCookieForConstructorForm;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;


public class FormRestApi {

    /**
     * Запрос на получение информации о форме Возможности
     *
     * @return информация о форме Возможности
     */

    public static FormData getFormOpportunities() {
        return step("Получить информацию об источнике форма возможностей", () -> {
            Response response = getAuthCookieForConstructorForm()
                    .get("app/cdpmain/repository/api/MetaObjects/FORM_OPPORTUNITIES")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), 200);
            return response.as(FormData.class);
        });
    }

    /**
     * Запрос на получение информации о форме Реестры
     *
     * @return информация о форме Реестры
     */

    public static FormData getFormRegisters() {
        return step("Получить информацию об источнике форма реестров", () -> {
            Response response = getAuthCookieForConstructorForm()
                    .get("app/cdpmain/repository/api/MetaObjects/FORM_REGISTERS")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), 200);
            return response.as(FormData.class);
        });
    }
}