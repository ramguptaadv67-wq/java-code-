package com.backtest.platform.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Central configuration: registers {@link AppProperties} and shared async executors.
 */
@Configuration
@EnableConfigurationProperties(AppProperties.class)
public class AppConfig {

    /**
     * Task executor used for long-running backtests and optimization runs.
     */
    @Bean(name = "backtestExecutor")
    public Executor backtestExecutor(AppProperties props) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        int threads = props.backtesting().optimizerMaxThreads();
        executor.setCorePoolSize(threads > 0 ? threads : Runtime.getRuntime().availableProcessors());
        executor.setMaxPoolSize(executor.getCorePoolSize() * 2);
        executor.setQueueCapacity(200);
        executor.setThreadNamePrefix("backtest-");
        executor.initialize();
        return executor;
    }
}
