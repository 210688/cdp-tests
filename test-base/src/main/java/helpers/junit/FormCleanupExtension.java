package helpers.junit;

import helpers.junit.annotations.CleanupDictionaryAfter;
import org.junit.jupiter.api.extension.*;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;

import static data.enums.ConstructorFormEnvironmentIds.getId;
import static steps.constructor_form.DictionarySteps.deleteAllElements;

public class FormCleanupExtension implements ParameterResolver, AfterTestExecutionCallback {

    private static final Logger logger = LoggerFactory.getLogger(FormCleanupExtension.class);
    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(FormCleanupExtension.class);

    private static final String DICTIONARY_ID_KEY = "dictionaryId";
    private static final int HTTP_OK = 200;

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        // Поддерживаем String параметр ТОЛЬКО если тест помечен аннотацией
        if (!parameterContext.getParameter().getType().equals(String.class)) {
            return false;
        }
        Method method = extensionContext.getRequiredTestMethod();
        return method.isAnnotationPresent(CleanupDictionaryAfter.class);
    }

    @Override
    public Object resolveParameter(ParameterContext parameterContext, ExtensionContext context) {
        Method method = context.getRequiredTestMethod();
        CleanupDictionaryAfter annotation = method.getAnnotation(CleanupDictionaryAfter.class);

        // supportsParameter уже гарантирует наличие аннотации, но оставим защиту
        if (annotation == null) {
            throw new ParameterResolutionException(
                    "@CleanupDictionaryAfter отсутствует, но ParameterResolver был вызван"
            );
        }

        String key = annotation.value();
        int id = getId(key);

        context.getStore(NAMESPACE).put(DICTIONARY_ID_KEY, id);

        return String.valueOf(id);
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        Method method = context.getRequiredTestMethod();
        if (!method.isAnnotationPresent(CleanupDictionaryAfter.class)) {
            return;
        }

        Integer dictionaryId = context.getStore(NAMESPACE).get(DICTIONARY_ID_KEY, Integer.class);
        if (dictionaryId == null) {
            logger.warn("DictionaryId не найден в Store, cleanup пропущен");
            return;
        }

        try {
            deleteAllElements(dictionaryId, HTTP_OK);
        } catch (Exception e) {
            logger.warn("Ошибка при удалении элементов справочника {}: {}", dictionaryId, e.getMessage(), e);
        }
    }
}
