package helpers.junit.extension;

import api.steps.constructorForm2.FormRegistry;
import api.steps.constructorForm2.ObjectSteps;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

import java.util.List;

import static io.qameta.allure.Allure.step;

/**
 * РАБОЧИЙ Extension ДЛЯ УДАЛЕНИЯ ОБЪЕКТОВ
 */

public class ObjectRegistryExtension implements AfterEachCallback, ParameterResolver {

    private static final Logger logger = LogManager.getLogger(ObjectRegistryExtension.class);
    private static final Namespace NAMESPACE = Namespace.create(ObjectRegistryExtension.class);
    private static final String REGISTRY_KEY = "formRegistry";

    @Override
    public void afterEach(ExtensionContext context) {
        FormRegistry registry = getRegistry(context);

        if (registry == null || registry.isEmpty()) {
            logger.debug("Нет объектов для удаления после теста: {}", context.getDisplayName());
            return;
        }

        List<Integer> formIds = registry.getAll();

        step("Очистка созданных объектов после теста: " + context.getDisplayName(),
                () -> cleanupObjects(formIds)
        );

        registry.clear();
    }

    private void cleanupObjects(List<Integer> formIds) {
        step("Удаление объектов с ID: " + formIds, () -> {
            try {
                Response response = ObjectSteps.deleteObjectsAsService(formIds);
                ObjectSteps.verifyDeletionSuccess(response);
                logger.info("Удалены объекты с ID: {}", formIds);
            } catch (Exception e) {
                logger.error("Ошибка при массовом удалении объектов, пытаемся удалить по одному", e);
                cleanupObjectsOneByOne(formIds);
            }
        });
    }

    private void cleanupObjectsOneByOne(List<Integer> formIds) {
        for (int id : formIds) {
            step("Удаление объекта с ID: " + id, () -> cleanupObject(id));
        }
    }

    private void cleanupObject(int id) {
        try {
            Response response = ObjectSteps.deleteObjectAsService(id);
            ObjectSteps.verifyDeletionSuccess(response);
            logger.info("Удален объект с ID: {}", id);
        } catch (Exception e) {
            logger.error("Критическая ошибка при удалении объекта с ID: {}", id, e);
        }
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

