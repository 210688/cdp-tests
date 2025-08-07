package utils.constructorFormUtils;

import static io.qameta.allure.Allure.step;
import static steps.ConstructorFormSteps.getPivotInstanceId;

public class DictionaryHelper {

    public static String getPivotInstanceIdFormCF(String formId, int httpStatusCode) {

        return step(
                "Получить 'instanceId' для формы",
                () -> getPivotInstanceId(formId, httpStatusCode)
        );
    }
}
