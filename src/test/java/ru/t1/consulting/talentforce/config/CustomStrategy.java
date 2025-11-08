package ru.t1.consulting.talentforce.config;

import org.junit.platform.engine.ConfigurationParameters;
import org.junit.platform.engine.support.hierarchical.ParallelExecutionConfiguration;
import org.junit.platform.engine.support.hierarchical.ParallelExecutionConfigurationStrategy;

import java.util.concurrent.ForkJoinPool;
import java.util.function.Predicate;

public class CustomStrategy implements ParallelExecutionConfiguration, ParallelExecutionConfigurationStrategy {

    @Override
    public int getParallelism() {
        return TestConfig.config.numberOfParallel();
    }

    @Override
    public int getMinimumRunnable() {
        return TestConfig.config.numberOfParallel();
    }

    @Override
    public int getMaxPoolSize() {
        return TestConfig.config.numberOfParallel();
    }

    @Override
    public int getCorePoolSize() {
        return TestConfig.config.numberOfParallel();
    }

    @Override
    public int getKeepAliveSeconds() {
        return 600;
    }

    @Override
    public Predicate<? super ForkJoinPool> getSaturatePredicate() {
        return forkJoinPool -> true;
    }

    @Override
    public ParallelExecutionConfiguration createConfiguration(final ConfigurationParameters configurationParameters) {
        return this;
    }
}
