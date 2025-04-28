package api.steps.cdp.form;

import io.restassured.response.Response;
import ru.mos.smart.api.CheckStatus;
import ru.mos.smart.models.cdpMain.FormData;

import static io.qameta.allure.Allure.step;
import static ru.mos.smart.api.AuthorizationRequestToken.getRequestTokenLcs;

public class FormRestApi {

    static CheckStatus checkStatus = new CheckStatus();


    /**
     * Запрос на получение информации о форме Возможности
     *
     * @return информация о форме Возможности
     */

    public static FormData getFormOpportunities() {
        return step("Получить информацию об источнике форма возможностей", () -> {
            Response response = getRequestTokenLcs()
                    .get("app/cdpmain/repository/api/MetaObjects/FORM_OPPORTUNITIES")
                    .then()
                    .extract().response();
            checkStatus.checkResponseCode(response.statusCode(), 200);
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
            Response response = getRequestTokenLcs()
                    .get("app/cdpmain/repository/api/MetaObjects/FORM_REGISTERS")
                    .then()
                    .extract().response();
            checkStatus.checkResponseCode(response.statusCode(), 200);
            return response.as(FormData.class);
        });
    }
}