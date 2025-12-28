package helpers.constructorForm;

import data.enums.ConstructorFormEnvironmentIds;
import models.constructorForm.SuccessObjectDto;

import java.util.function.Consumer;

import static io.qameta.allure.Allure.step;
import static utils.RandomUtils.randomDigits;

public class ObjectDtoFactory {

    private static final int DEFAULT_FOLDER_ID_FROM_AUTOTEST =
            ConstructorFormEnvironmentIds.getId("DEFAULT_FOLDER_AUTOTEST");

    /** База: данные из enum */
    public static SuccessObjectDto buildFormData(ObjectType type) {
        return step("Формирование данных для " + type.name().toLowerCase(), () -> {
            SuccessObjectDto dto = new SuccessObjectDto()
                    .setObjectType(type.objectType)
                    .setCode(type.code + "_" + randomDigits(4))
                    .setName(type.name)
                    .setParentId(DEFAULT_FOLDER_ID_FROM_AUTOTEST);

            if (type.author != null) {
                dto.setAuthor(type.author);
            }
            return dto;
        });
    }

    /** Перегрузка: данные из enum + возможность переопределить любые поля в тесте */
    public static SuccessObjectDto buildFormData(ObjectType type, Consumer<SuccessObjectDto> customizer) {
        return step("Формирование кастомных данных для " + type.name().toLowerCase(), () -> {
            SuccessObjectDto dto = buildFormData(type);
            customizer.accept(dto);
            return dto;
        });
    }
}
