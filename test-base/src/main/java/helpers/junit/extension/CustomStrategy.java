package helpers.junit.extension;

import config.ConfigHelper;
import org.junit.platform.engine.ConfigurationParameters;
import org.junit.platform.engine.support.hierarchical.ParallelExecutionConfiguration;
import org.junit.platform.engine.support.hierarchical.ParallelExecutionConfigurationStrategy;


import java.util.concurrent.ForkJoinPool;
import java.util.function.Predicate;

public class CustomStrategy implements ParallelExecutionConfigurationStrategy {

    private static final int PARALLEL_TESTS_COUNT = ConfigHelper.projectConfig().threads();

    static {
        System.out.println("-=-=-Parallelism:-=-=- " + PARALLEL_TESTS_COUNT);
    }

    @Override
    public ParallelExecutionConfiguration createConfiguration(ConfigurationParameters config) {
        return new ParallelExecutionConfiguration() {
            @Override
            public int getParallelism() {
                return PARALLEL_TESTS_COUNT;
            }

            @Override
            public int getMinimumRunnable() {
                return PARALLEL_TESTS_COUNT;
            }

            @Override
            public int getMaxPoolSize() {
                return PARALLEL_TESTS_COUNT;
            }

            @Override
            public int getCorePoolSize() {
                return PARALLEL_TESTS_COUNT;
            }

            @Override
            public int getKeepAliveSeconds() {
                return 60;
            }

            @Override
            public Predicate<? super ForkJoinPool> getSaturatePredicate() {
                return (ForkJoinPool p) -> true;
            }
        };
    }
}
