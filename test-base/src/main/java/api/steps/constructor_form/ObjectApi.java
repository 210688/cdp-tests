package api.steps.constructor_form;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import helpers.constructorForm.ObjectDtoFactory;
import helpers.constructorForm.ObjectType;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.constructorForm.ErrorResponseDto;
import models.constructorForm.SuccessObjectDto;

import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Consumer;

import static api.steps.constructor_form.BaseSteps.createObjectData;
import static helpers.constructorForm.ObjectDtoFactory.buildFormData;
import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;

public class ObjectApi {

    /**
     * Универсальный метод createObject в функциональном стиле
     * @param type Тип объекта
     * @param customizer Лямбда для кастомизации DTO
     * @param expectedStatus Ожидаемый HTTP статус
     * @param <T> Тип возвращаемого объекта (SuccessObjectDto или ErrorResponseDto)
     * @return DTO нужного типа
     */
    @SuppressWarnings("unchecked")
    public static <T> T createObject(ObjectType type, Consumer<SuccessObjectDto> customizer, int expectedStatus) {
        return step("Создание " + type.name().toLowerCase() + " (ожидается статус " + expectedStatus + ")", () -> {

            SuccessObjectDto requestBody = buildFormData(type, customizer);

            String responseBody = createObjectData(requestBody, expectedStatus);

            Map<Predicate<Integer>, Function<String, ?>> deserializers = Map.of(
                    s -> s >= 400, ObjectApi::parseErrorResponse,
                    s -> s < 400, ObjectApi::parseSuccessResponse
            );

            return (T) deserializers.entrySet().stream()
                    .filter(entry -> entry.getKey().test(expectedStatus))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Нет десериализатора для статуса " + expectedStatus))
                    .getValue()
                    .apply(responseBody);
        });
    }

    public static <T> T createObject(ObjectType type) {
        return createObject(type, d -> {}, 200);
    }

    public static <T> T createObject(ObjectType type, Consumer<SuccessObjectDto> customizer) {
        return createObject(type, customizer, 200);
    }

    public static <T> T createObject(ObjectType type, int expectedStatus) {
        return createObject(type, d -> {}, expectedStatus);
    }

    /**
     * Десериализация успешного ответа
     */
    static SuccessObjectDto parseSuccessResponse(String json) {
        try {
            return new ObjectMapper().readValue(json, SuccessObjectDto.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Не удалось десериализовать успешный ответ", e);
        }
    }

    /**
     * Десериализация ошибки
     */
    static ErrorResponseDto parseErrorResponse(String json) {
        try {
            return new ObjectMapper().readValue(json, ErrorResponseDto.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Не удалось десериализовать ошибочный ответ", e);
        }
    }
}
