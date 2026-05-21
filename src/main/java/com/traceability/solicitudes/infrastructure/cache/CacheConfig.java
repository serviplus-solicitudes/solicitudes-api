package com.traceability.solicitudes.infrastructure.cache;

import com.github.ben-manes.caffeine.cache.Caffeine;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Slf4j
@Configuration
public class CacheConfig {

    @Value("${cache.solicitud.ttl:300000}")
    private long solicitudTtl;

    @Value("${cache.metricas.ttl:60000}")
    private long metricasTtl;

    // L1 Cache Manager (Caffeine Local)
    @Bean
    public CacheManager caffeineCacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager("solicitudes", "metricas");
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(solicitudTtl, TimeUnit.MILLISECONDS)
                .maximumSize(500));
        log.info("🚀 Caffeine L1 Cache initialized successfully (Local In-Memory Cache).");
        return cacheManager;
    }

    // L2 Cache Manager (Redis Distributed)
    @Bean
    @Primary
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        try {
            RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                    .entryTtl(Duration.ofMillis(solicitudTtl))
                    .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                    .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()))
                    .disableCachingNullValues();

            RedisCacheManager redisCacheManager = RedisCacheManager.builder(connectionFactory)
                    .cacheDefaults(defaultConfig)
                    .withCacheConfiguration("solicitudes", defaultConfig.entryTtl(Duration.ofMillis(solicitudTtl)))
                    .withCacheConfiguration("metricas", defaultConfig.entryTtl(Duration.ofMillis(metricasTtl)))
                    .build();
            log.info("🚀 Redis L2 Cache Manager initialized successfully (Distributed Caching).");
            return redisCacheManager;
        } catch (Exception e) {
            log.warn("⚠️ Redis unavailable or connection failed. Falling back to Caffeine L1 Local Caching.", e);
            return caffeineCacheManager();
        }
    }
}
