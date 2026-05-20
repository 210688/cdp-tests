package api.steps.constructorForm2;

import models.constructorForm.DeleteMetaObjectStateDto;

import java.util.List;

import static api.steps.constructorForm2.BaseSteps.deleteObjects;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Шаги для удаления тестовых объектов, созданных через Object API.
 */
public final class ObjectDeletionSteps {

    private ObjectDeletionSteps() {
    }

    /**
     * Удалить объекты пачкой.
     *
     * @param objectIds ids объектов для удаления
     * @return список результатов удаления
     */
    public static List<DeleteMetaObjectStateDto> deleteMany(List<Integer> objectIds) {
        return step("Удалить объекты: " + objectIds, () ->
                deleteObjects(objectIds)
        );
    }

    /**
     * Удалить один объект.
     *
     * @param objectId id объекта для удаления
     * @return список результатов удаления
     */
    public static List<DeleteMetaObjectStateDto> deleteOne(int objectId) {
        return step("Удалить объект: " + objectId, () ->
                deleteMany(List.of(objectId))
        );
    }

    /**
     * Проверить, что удаление объектов прошло успешно.
     */
    public static void verifyObjectsDeletedSuccessfully(
            List<DeleteMetaObjectStateDto> deleteResult,
            List<Integer> expectedObjectIds
    ) {
        step("Проверить успешное удаление объектов: " + expectedObjectIds, () -> {

            assertThat(deleteResult)
                    .as("Ответ удаления не должен быть пустым")
                    .isNotEmpty();

            assertThat(deleteResult)
                    .as("Количество удалённых объектов должно совпадать с количеством переданных ids")
                    .hasSize(expectedObjectIds.size());

            List<Integer> actualDeletedIds = deleteResult.stream()
                    .map(DeleteMetaObjectStateDto::getMetaObject)
                    .toList();

            assertThat(actualDeletedIds)
                    .as("В ответе должны быть ids удалённых объектов")
                    .containsExactlyInAnyOrderElementsOf(expectedObjectIds);

            deleteResult.forEach(deletedObject -> {
                assertThat(deletedObject.getStatus())
                        .as("Объект %s должен быть удалён успешно", deletedObject.getMetaObject())
                        .isEqualTo("Success");

                assertThat(deletedObject.getException())
                        .as("У объекта %s exception должен быть null", deletedObject.getMetaObject())
                        .isNull();
            });
        });
    }

    /**
     * Удалить объекты массово и сразу проверить успешность.
     */
    public static void deleteManyAndVerify(List<Integer> objectIds) {
        List<DeleteMetaObjectStateDto> deleteResult = deleteMany(objectIds);
        verifyObjectsDeletedSuccessfully(deleteResult, objectIds);
    }

    /**
     * Удалить один объект и сразу проверить успешность.
     */
    public static void deleteOneAndVerify(int objectId) {
        deleteManyAndVerify(List.of(objectId));
    }
}