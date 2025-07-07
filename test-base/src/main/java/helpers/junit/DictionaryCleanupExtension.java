package helpers.junit;

import helpers.junit.annotations.CleanupDictionaryAfter;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;

import static data.enums.ConstructorFormEnvironmentIds.getId;
import static steps.ConstructorFormSteps.deleteElementInDictionary;

public class DictionaryCleanupExtension implements ParameterResolver, AfterTestExecutionCallback {

    private static final Logger logger = LoggerFactory.getLogger(DictionaryCleanupExtension.class);
    private static final Namespace NAMESPACE = ExtensionContext.Namespace.create(DictionaryCleanupExtension.class);
    private static final String DICTIONARY_ID_KEY = "dictionaryId";

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return parameterContext.getParameter().getType().equals(String.class);
    }

    @Override
    public Object resolveParameter(ParameterContext parameterContext, ExtensionContext context) {
        Method method = context.getRequiredTestMethod();
        CleanupDictionaryAfter annotation = method.getAnnotation(CleanupDictionaryAfter.class);
        if (annotation != null) {
            String key = annotation.value();
            int id = getId(key);
            String idStr = String.valueOf(id);
            context.getStore(NAMESPACE).put(DICTIONARY_ID_KEY, idStr);
            return idStr;
        }
        return null;
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        Method method = context.getRequiredTestMethod();
        if (method.isAnnotationPresent(CleanupDictionaryAfter.class)) {
            String dictionaryId = context.getStore(NAMESPACE).get(DICTIONARY_ID_KEY, String.class);
            if (dictionaryId != null) {
                try {
                    deleteElementInDictionary(dictionaryId, 200);
                } catch (Exception e) {
                    logger.info("Ошибка при удалении элементов: " + e.getMessage());
                }
            }
        }
    }
}
