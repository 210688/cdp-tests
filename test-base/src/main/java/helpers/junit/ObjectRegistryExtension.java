package helpers.junit;

import api.steps.constructor_form.FormRegistry;
import io.restassured.response.Response;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static api.steps.constructor_form.ObjectSteps.*;
import static io.qameta.allure.Allure.step;

public class ObjectRegistryExtension implements AfterEachCallback, ParameterResolver {

    private static final Logger logger = LoggerFactory.getLogger(ObjectRegistryExtension.class);
    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(ObjectRegistryExtension.class);
    private static final String REGISTRY_KEY = "formRegistry";

    @Override
    public void afterEach(ExtensionContext context) {
        FormRegistry registry = getRegistry(context);
        List<Integer> formIds = registry.getAll();

        if (formIds.isEmpty()) {
            logger.debug("Нет объектов для удаления после теста: {}", context.getDisplayName());
            return;
        }

        step("Очистка созданных объектов после теста: " + context.getDisplayName(), () -> {
            deleteObjectsSafely(formIds);

        });

        registry.clear();
    }

    private void deleteObjectsSafely(List<Integer> formIds) {
        step("Удаляем объекты пачкой: " + formIds, () -> {
            try {
                Response response = deleteObjects(formIds);
                checkAllStatusesAreSuccessAfterDeletingObjects(response);
                logger.info("Массово удалены объекты с ID: {}", formIds);
            } catch (Exception e) {
                logger.error("Ошибка при массовом удалении объектов, пытаемся удалить по одному", e);
                for (int id : formIds) {
                    step("Удаляем объект с ID: " + id, () -> {
                        Response response = deleteObject(id);
                        checkAllStatusesAreSuccessAfterDeletingObjects(response);
                        logger.info("Удален объект с ID: {}", id);
                    });
                }
            }
        });
    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {

        return parameterContext.getParameter().getType() == FormRegistry.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return getRegistry(extensionContext);
    }

    private FormRegistry getRegistry(ExtensionContext context) {
        return context.getStore(NAMESPACE)
                .getOrComputeIfAbsent(REGISTRY_KEY, key -> new FormRegistry(), FormRegistry.class);
    }
}
