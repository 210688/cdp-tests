package api.steps.constructorForm2;

import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;

/**
 * РАБОЧИЕ МЕТОДЫ ДЛЯ УДАЛЕНИЯ ОБЪЕКТОВ
 */
public class ObjectSteps {

    private ObjectSteps() {
        // utility class
    }

    /**
     * Массовое удаление объектов сервисным пользователем.
     */
    public static Response deleteObjectsAsService(List<Integer> objectIds) {
        return step("Удаление объектов с ID: " + objectIds, () -> {
            Response response = BaseSteps.deleteObjectsAsService(objectIds);
            checkStatusCode(response.statusCode(), 200);
            return response;
        });
    }

    /**
     * Удаление одного объекта сервисным пользователем.
     */
    public static Response deleteObjectAsService(int objectId) {
        return step("Удаление объекта с ID: " + objectId,
                () -> deleteObjectsAsService(Collections.singletonList(objectId))
        );
    }

    /**
     * Проверка успешности удаления объектов по ответу API.
     */
    public static void verifyDeletionSuccess(Response response) {
        step("Проверить успешность удаления объектов", () -> {
            List<Map<String, Object>> resultList = response.jsonPath().getList("");
            SoftAssertions softly = new SoftAssertions();

            softly.assertThat(resultList)
                    .as("Ответ удаления должен содержать список результатов")
                    .isNotNull()
                    .isNotEmpty();

            if (resultList != null) {
                for (Map<String, Object> item : resultList) {
                    Object metaObject = item.get("metaObject");
                    Object status = item.get("status");

                    softly.assertThat(status)
                            .as(
                                    "После удаления статус должен быть 'Success' для объекта с ID: %s. fullItem=%s",
                                    metaObject,
                                    item
                            )
                            .isEqualTo("Success");
                }
            }

            softly.assertAll();
        });
    }

    /**
     * Массовое удаление объектов с немедленной проверкой результата.
     */
    public static void deleteObjectsAndVerify(List<Integer> objectIds) {
        step("Удалить объекты и проверить результат: " + objectIds, () -> {
            Response response = deleteObjectsAsService(objectIds);

            try {
                verifyDeletionSuccess(response);
            } catch (AssertionError e) {
                throw new AssertionError(
                        "Ошибка при удалении объектов " + objectIds +
                                ". Response: " + response.asPrettyString(),
                        e
                );
            }
        });
    }

    /**
     * Удаление одного объекта с немедленной проверкой результата.
     */
    public static void deleteObjectAndVerify(int objectId) {
        deleteObjectsAndVerify(Collections.singletonList(objectId));
    }
}
