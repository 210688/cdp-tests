package utils;

import helpers.EnvironmentHelper;

import java.time.Duration;

import static java.time.Duration.ofSeconds;

/**
 * Класс для получения таймаута в зависимости от среды выполнения.
 * <p>
 * Класс позволяет установить различные таймауты для тестов в зависимости от того,
 * на какой среде запущены тесты.
 * </p>
 */
public class TimeoutProviderForDifferentEnvironments {

    // Определяем переменную IS_PROD, которая определяет запущены ли тесты на продуктивной среде
    public static final boolean IS_STAGE = EnvironmentHelper.isStage();
    public static final boolean IS_PREPROD = EnvironmentHelper.isPreprod();
    public static final boolean IS_PREPROD_CDP2 = EnvironmentHelper.isPreprodCdpV2();
    public static final boolean IS_PROD = EnvironmentHelper.isProd();
    public static final boolean IS_PROD_CDP2 = EnvironmentHelper.isProdCdpV2();

    /**
     * Таймаут по умолчанию — используется для обычных ожиданий.
     *
     * @return 60 сек для PROD, 30 сек для остальных.
     */
    public static Duration defaultTimeout() {
        return ofSeconds((IS_STAGE || IS_PREPROD || IS_PREPROD_CDP2) ? 30 : 60);
    }

    /**
     * Таймаут для UI-элементов.
     *
     * @return 90 сек для PROD, 60 сек для остальных.
     */
    public static Duration uiTimeout() {
        return ofSeconds((IS_PROD || IS_PROD_CDP2) ? 90 : 60);
    }

    /**
     * Максимальный таймаут для самых тяжелых операций.
     *
     * @return 120 сек для PROD, 90 сек для остальных.
     */
    public static Duration longTimeout() {
        return ofSeconds((IS_PROD || IS_PROD_CDP2) ? 120 : 90);
    }


    public static Duration  longestTimeout() {
        return ofSeconds((IS_PROD || IS_PROD_CDP2) ? 400 : 60);
    }
}
