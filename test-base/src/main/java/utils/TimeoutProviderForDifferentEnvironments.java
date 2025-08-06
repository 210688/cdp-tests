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
    public static final boolean IS_PROD = EnvironmentHelper.isProd();

    /**
     * Таймаут по умолчанию — используется для обычных ожиданий.
     * @return 60 сек для PROD, 30 сек для остальных.
     */
    public static Duration defaultTimeout() {
        return IS_PROD ? Duration.ofSeconds(60) :  Duration.ofSeconds(30);
    }

    /**
     * Таймаут для UI-элементов.
     *
     * @return 90 сек для PROD, 60 сек для остальных.
     */
    public static Duration uiTimeout() {
        return IS_PROD ? Duration.ofSeconds(90) : Duration.ofSeconds(60);
    }

    /**
     * Максимальный таймаут для самых тяжелых операций.
     *
     * @return 120 сек для PROD, 90 сек для остальных.
     */
    public static Duration longTimeout() {
        return IS_PROD ? Duration.ofSeconds(120) : Duration.ofSeconds(90);
    }
}
