package helpers.junit;

import api.steps.constructor_form.FormRegistry;
import api.steps.constructor_form.ObjectSteps;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

import java.util.List;

import static api.steps.constructor_form.ObjectSteps.*;
import static io.qameta.allure.Allure.step;

public class ObjectRegistryExtension implements AfterEachCallback, ParameterResolver {

    private static final Logger logger = LogManager.getLogger(ObjectRegistryExtension.class);
    private static final Namespace NAMESPACE = Namespace.create(ObjectRegistryExtension.class);
    private static final String REGISTRY_KEY = "formRegistry";

    @Override
    public void afterEach(ExtensionContext context) {
        FormRegistry registry = getRegistry(context);

        if (registry == null || registry.isEmpty()) { // Проверка на Null и пустоту списка
            logger.debug("Нет объектов для удаления после теста: {}", context.getDisplayName());
            return;
        }

        List<Integer> formIds = registry.getAll();
        step("Очистка созданных объектов после теста: " + context.getDisplayName(), () -> performSafeCleanup(formIds));
        registry.clear();
    }

    private void performSafeCleanup(List<Integer> formIds) {
        step("Удаляем объекты пачкой: " + formIds, () -> {
            try {
                Response response = ObjectSteps.bulkDeleteObjects(formIds);
                ObjectSteps.verifyDeletionSuccess(response);
                logger.info("Массово удалены объекты с ID: {}", formIds);
            } catch (Exception e) {
                logger.error("Ошибка при массовом удалении объектов, пытаемся удалить по одному", e);
                deleteObjectsIndividually(formIds);
            }
        });
    }

    private void deleteObjectsIndividually(List<Integer> formIds) {
        for (int id : formIds) {
            step("Удаляем объект с ID: " + id, () -> deleteSingleObject(id));
        }
    }

    private void deleteSingleObject(int id) {
        try {
            Response response = ObjectSteps.deleteObject(id);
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



    /*private void cleanupTestObjects(List<Integer> formIds) {
        step("Удаляем объекты пачкой: " + formIds, () -> {
            if (tryBulkDelete(formIds)) {

            }






            try {
                Response response = bulkDeleteObjects(formIds);
                verifyDeletionSuccess(response);

                logger.info("Массово удалены объекты с ID: {}", formIds);
            } catch (Exception e) {
                logger.error("Ошибка при массовом удалении объектов, пытаемся удалить по одному", e);

                for (int id : formIds) {
                    step("Удаляем объект с ID: " + id, () -> {
                        Response response = deleteObject(id);
                        verifyDeletionSuccess(response);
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
}*/
