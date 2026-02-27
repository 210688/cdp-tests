package helpers.junit.extension;

import api.steps.constructorForm2.FormRegistry;
import api.steps.constructorForm2.ObjectDeletionSteps;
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
import static org.junit.jupiter.api.extension.ExtensionContext.Namespace.create;

/**
 * JUnit5 extension: собирает ID созданных тестовых объектов (словари/формы/отчеты) и удаляет их после каждого теста.
 * В тесты внедряется через параметр FormRegistry:
 * test(FormRegistry registry) { ... registry.register(id); ... }
 */
public class CreatedObjectsCleanupExtension implements AfterEachCallback, ParameterResolver {

    private static final Logger logger = LogManager.getLogger(CreatedObjectsCleanupExtension.class);

    private static final Namespace NAMESPACE =
            create(CreatedObjectsCleanupExtension.class);

    private static final String REGISTRY_STORE_KEY = "createdObjectsRegistry";

    @Override
    public void afterEach(ExtensionContext context) {
        FormRegistry registry = getOrCreateRegistry(context);

        if (registry.isEmpty()) {
            logger.debug("Нет объектов для удаления после теста: {}", context.getDisplayName());
            return;
        }

        List<Integer> objectIds = registry.getAll().stream().distinct().toList();

        step("Очистка созданных объектов после теста: " + context.getDisplayName(),
                () -> cleanupObjectsSafely(objectIds));
        registry.clear();
    }

    private void cleanupObjectsSafely(List<Integer> objectIds) {
        step("Удаляем объекты пачкой: " + objectIds, () -> {
            try {
                ObjectDeletionSteps.deleteManyAndAssert(objectIds);
                logger.info("Массово удалены объекты с ID: {}", objectIds);
            } catch (AssertionError ae) {
                logger.error("Массовое удаление ошибка. Переходим на удаление по одному.", ae);
                deleteIndividually(objectIds);
            } catch (Exception e) {
                logger.error("Ошибка при массовом удалении объектов. Переходим на удаление по одному.", e);
                deleteIndividually(objectIds);
            }
        });
    }

    private void deleteIndividually(List<Integer> objectIds) {
        for (int id : objectIds) {
            step("Удаляем объект по одному: " + id, () -> deleteSingleSafely(id));
        }
    }

    private void deleteSingleSafely(int id) {
        try {
            Response response = ObjectDeletionSteps.deleteOne(id);
            ObjectDeletionSteps.assertDeletedSuccessfully(response);
            logger.info("Удален объект с ID: {}", id);
        } catch (AssertionError ae) {
            logger.error("Не удалось удалить объект с ID: {} (assertion).", id, ae);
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
        return getOrCreateRegistry(extensionContext);
    }

    private FormRegistry getOrCreateRegistry(ExtensionContext context) {
        return context.getStore(NAMESPACE)
                .getOrComputeIfAbsent(REGISTRY_STORE_KEY, key -> new FormRegistry(), FormRegistry.class);
    }
}

