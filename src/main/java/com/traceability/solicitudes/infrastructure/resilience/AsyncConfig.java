package com.traceability.solicitudes.infrastructure.resilience;

import java.util.concurrent.Executor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Slf4j
@Configuration
public class AsyncConfig {

    @Value("${async.executor.export.core-pool-size:5}")
    private int exportCore;
    @Value("${async.executor.export.max-pool-size:10}")
    private int exportMax;
    @Value("${async.executor.export.queue-capacity:50}")
    private int exportQueue;
    @Value("${async.executor.export.thread-name-prefix:ExportExecutor-}")
    private String exportPrefix;

    @Value("${async.executor.notification.core-pool-size:3}")
    private int mailCore;
    @Value("${async.executor.notification.max-pool-size:5}")
    private int mailMax;
    @Value("${async.executor.notification.queue-capacity:20}")
    private int mailQueue;
    @Value("${async.executor.notification.thread-name-prefix:MailExecutor-}")
    private String mailPrefix;

    @Bean(name = "exportTaskExecutor")
    public Executor exportTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(exportCore);
        executor.setMaxPoolSize(exportMax);
        executor.setQueueCapacity(exportQueue);
        executor.setThreadNamePrefix(exportPrefix);
        executor.initialize();
        log.info("⚙️  Async export task executor initialized with core pool size: {}", exportCore);
        return executor;
    }

    @Bean(name = "notificationTaskExecutor")
    public Executor notificationTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(mailCore);
        executor.setMaxPoolSize(mailMax);
        executor.setQueueCapacity(mailQueue);
        executor.setThreadNamePrefix(mailPrefix);
        executor.initialize();
        log.info("⚙️  Async notification task executor initialized with core pool size: {}", mailCore);
        return executor;
    }
}
