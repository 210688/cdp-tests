package api.steps.constructor_form;

import helpers.constructorForm.ObjectDtoFactory;
import helpers.constructorForm.ObjectType;
import io.restassured.response.Response;
import models.constructorForm.SuccessObjectDto;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import static api.steps.constructor_form.BaseSteps.createObjectData;
import static api.steps.constructor_form.BaseSteps.deleteObjects;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static utils.SoftAssertUtils.assertAll;
import static utils.SoftAssertUtils.softAssertions;

public class ObjectSteps {

/*
    public static SuccessObjectDto createObject(ObjectType type) {
        return createObject(type, 200);
    }

    public static SuccessObjectDto createObject(ObjectType type, Consumer<SuccessObjectDto> customizer) {
        return createObject(type, customizer, 200);
    }

    public static SuccessObjectDto createObject(ObjectType type, int expectedStatus) {
        return step("Создание " + type.name().toLowerCase(), () ->
                createObjectData(ObjectDtoFactory.buildFormData(type), expectedStatus)
        );
    }

    public static SuccessObjectDto createObject(ObjectType type, Consumer<SuccessObjectDto> customizer, int expectedStatus) {
        return step("Создание " + type.name().toLowerCase() + " с кастомными данными (ожидается статус " + expectedStatus + ")", () ->
                createObjectData(ObjectDtoFactory.buildFormData(type, customizer), expectedStatus)
        );
    }*/


    /**
     * Массовое удаление объектов
     */
    public static Response bulkDeleteObjects(List<Integer> objectIds) {
        return step("Удаление объектов с ID: " + objectIds, () -> {
            Response response = deleteObjects(objectIds);
            checkStatusCode(response.statusCode(), 200); //TODO вписать номер дефекта он заведен
            return response;
        });
    }

    /**
     * Удаление одного объекта
     */
    public static Response deleteObject(int objectId) {
        return step("Удаление объекта с ID: " + objectId,
                () -> bulkDeleteObjects(Collections.singletonList(objectId))
        );
    }

    /**
     * Проверка успешности операций удаления
     */
    public static void verifyDeletionSuccess(Response response) {
        step("Проверить успешность удаления созданных форм", () -> {
            List<Map<String, Object>> resultList = response.jsonPath().getList("");

            for (Map<String, Object> item : resultList) {
                Object metaObject = item.get("metaObject");
                Object status = item.get("status");

                softAssertions()
                        .assertThat(status)
                        .as("После удаления объектов статус должен быть 'Success' для metaObject: " + metaObject)
                        .isEqualTo("Success");
            }
            assertAll();
        });
    }
}
