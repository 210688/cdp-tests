package utils.constructorFormUtils;

import java.util.UUID;

import static data.enums.ConstructorFormEnvironmentIds.getId;
import static io.qameta.allure.Allure.step;
import static steps.ConstructorFormSteps.getPivotInstanceId;

public class DictionaryHelper {

    public static UUID getPivotInstanceIdForDictionary(String dictionaryKey, int httpStatusCode) {
        Integer dictionaryId = getId(dictionaryKey);
        return step(String.format("Получить 'instanceId' для справочника '%s' с ID: %d", dictionaryKey, dictionaryId),
                () -> getPivotInstanceId(dictionaryId, httpStatusCode));
    }
}
