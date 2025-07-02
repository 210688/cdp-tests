package utils;

import helpers.EnvironmentHelper;

import java.time.Duration;

/**
 * Класс для получения таймаута в зависимости от среды выполнения.
 * <p>
 * Класс позволяет установить различные таймауты для тестов в зависимости от того,
 * на какой среде запущены тесты.
 * </p>
 */
public class TimeoutProviderForDifferentEnvironments {

    // Определяем переменную IS_PROD, которая определяет запущены ли тесты на продуктивной среде
    public static boolean isProd = EnvironmentHelper.isProd();

    /**
     * Получает таймаут в зависимости от текущей среды.
     *
     * @return Таймаут для ожидания в формате Duration:
     *         50 секунд для продуктивной среды, 20 секунд для других сред.
     */
    public static Duration getTimeout() {

        // Возвращаем таймаут: 50 секунд для продуктивной среды, 20 секунд для других сред
        return isProd ? Duration.ofSeconds(50) : Duration.ofSeconds(20);
    }
}
