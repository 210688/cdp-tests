package api.steps.constructorForm2;

import io.restassured.response.Response;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static utils.SoftAssertUtils.assertAll;
import static utils.SoftAssertUtils.softAssertions;

/**
 * РАБОЧИЕ МЕТОДЫ ДЛЯ УДАЛЕНИЯ ОБЪЕКТОВ
 */
public class ObjectSteps {

    /**
     * Массовое удаление объектов сервисным пользователем
     */
    public static Response deleteObjectsAsService(List<Integer> objectIds) {
        return step("Удаление объектов с ID: " + objectIds, () -> {
            Response response = BaseSteps.deleteObjectsAsService(objectIds);
            checkStatusCode(response.statusCode(), 200);
            return response;
        });
    }

    /**
     * Удаление одного объекта сервисным пользователем
     */
    public static Response deleteObjectAsService(int objectId) {
        return step("Удаление объекта с ID: " + objectId,
                () -> deleteObjectsAsService(Collections.singletonList(objectId))
        );
    }

    /**
     * Проверить успешность операций удаления
     */
    public static void verifyDeletionSuccess(Response response) {
        step("Проверить успешность удаления созданных форм", () -> {
            List<Map<String, Object>> resultList = response.jsonPath().getList("");

            for (Map<String, Object> item : resultList) {
                Object metaObject = item.get("metaObject");
                Object status = item.get("status");

                softAssertions()
                        .assertThat(status)
                        .as("После удаления объектов статус должен быть 'Success' для формы с ID: " + metaObject)
                        .isEqualTo("Success");
            }
            assertAll();
        });
    }
}
