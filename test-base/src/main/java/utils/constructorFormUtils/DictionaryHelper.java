package utils.constructorFormUtils;

import static data.enums.ConstructorFormEnvironmentIds.getId;
import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static steps.ConstructorFormSteps.getPivotInstanceId;

public class DictionaryHelper {

    public static String getPivotInstanceIdFormCF(String formKey, int httpStatusCode) {
        Integer id = getId(formKey);
        String formId = String.valueOf(id);

        return step(
                format("Получить 'instanceId' для формы '%s' с ID: %s", formKey, formId),
                () -> getPivotInstanceId(formId, httpStatusCode)
        );
    }
}
