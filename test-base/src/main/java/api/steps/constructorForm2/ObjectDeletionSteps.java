package api.steps.constructorForm2;

import io.restassured.response.Response;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static api.steps.constructorForm2.BaseSteps.deleteObjects;
import static io.qameta.allure.Allure.step;
import static utils.SoftAssertUtils.softAssertions;

/**
 * Шаги для удаления тестовых объектов (словарей/форм/отчетов), созданных через Object API.
 */
public final class ObjectDeletionSteps {

    private ObjectDeletionSteps() {
    }

    /**
     * Удалить объекты пачкой.
     *
     * @param objectIds ids объектов для удаления
     * @return HTTP response
     */
    public static Response deleteMany(List<Integer> objectIds) {
        return step("Удалить объекты: " + objectIds, () -> {
            Response response = deleteObjects(objectIds);

            int statusCode = response.statusCode();
            if (statusCode != 200) {
                throw new AssertionError("Не удалось выполнить массовое удаление. Статус=" + statusCode
                        + " ids=" + objectIds);
            }

            return response;
        });
    }

    /**
     * Удалить один объект.
     */
    public static Response deleteOne(int objectId) {
        return step("Удалить объект: " + objectId, () ->
                deleteMany(Collections.singletonList(objectId))
        );
    }

    /**
     * Проверить, что удаление прошло успешно.
     * В теле ответа ожидается JSON array, где у каждого элемента status == "Success".
     */
    public static void assertDeletedSuccessfully(Response response) {
        step("Проверить успешность удаления объектов", () -> {

            Object root = response.jsonPath().get();
            if (!(root instanceof List<?>)) {
                throw new AssertionError(
                        "Неожиданный формат ответа. Ожидаемый массив JSON. Исходный текст: " + response.asString()
                );
            }

            List<Map<String, Object>> resultList = response.jsonPath().getList("");

            if (resultList.isEmpty()) {
                throw new AssertionError("Удаление вернуло пустой список. Тело ответа: " + response.asString());
            }

            var softly = softAssertions();

            for (Map<String, Object> item : resultList) {
                Object metaObject = item.get("metaObject");
                Object status = item.get("status");

                softly.assertThat(status)
                        .as("metaObject=%s должен иметь статус 'Success', но был '%s'. Item=%s",
                                metaObject, status, item)
                        .isEqualTo("Success");
            }
            softly.assertAll();
        });
    }

    /**
     * Удалить объекты массово и сразу проверить успешность.
     * Удобно для в cleanup.
     */
    public static void deleteManyAndAssert(List<Integer> objectIds) {
        Response response = deleteMany(objectIds);
        assertDeletedSuccessfully(response);
    }
}
