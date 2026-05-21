package com.traceability.solicitudes.infrastructure.resilience;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class ResilienceConfig {

    @Bean
    public CircuitBreakerRegistry circuitBreakerRegistry() {
        CircuitBreakerConfig customConfig = CircuitBreakerConfig.custom()
                .failureRateThreshold(50) // Open circuit if 50% requests fail
                .slowCallRateThreshold(50) // Open circuit if 50% calls take too long
                .slowCallDurationThreshold(Duration.ofSeconds(2)) // Slow call defined as > 2s
                .waitDurationInOpenState(Duration.ofSeconds(10)) // Wait 10s before trying again
                .minimumNumberOfCalls(5)
                .slidingWindowSize(10)
                .build();
        
        log.info("🛡️ Programmatic Resilience4j Circuit Breaker Registry successfully configured.");
        return CircuitBreakerRegistry.of(customConfig);
    }

    @Bean
    public CircuitBreaker storageCircuitBreaker(CircuitBreakerRegistry registry) {
        return registry.circuitBreaker("storageService");
    }

    @Bean
    public CircuitBreaker notificationCircuitBreaker(CircuitBreakerRegistry registry) {
        return registry.circuitBreaker("notificationService");
    }

    @Bean
    public RetryRegistry retryRegistry() {
        RetryConfig config = RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofMillis(500)) // 500ms initial wait
                .build();
        return RetryRegistry.of(config);
    }

    @Bean
    public Retry storageRetry(RetryRegistry registry) {
        return registry.retry("storageRetry");
    }
}
