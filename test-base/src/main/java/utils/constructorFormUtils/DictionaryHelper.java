package utils.constructorFormUtils;

import static io.qameta.allure.Allure.step;

public class DictionaryHelper {

    public static String getPivotInstanceId(String formId, int httpStatusCode) {
        return step(
                "Получить 'instanceId' для формы",
                () -> getPivotInstanceId(formId, 200)
        );
    }
}