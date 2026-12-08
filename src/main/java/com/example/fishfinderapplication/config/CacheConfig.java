package com.example.fishfinderapplication.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Turns on Spring's @Cacheable support so service calls don't hit external APIs on every request.
 * Caffeine is the cache provider; expiry is set by spring.cache.caffeine.spec in application.properties.
 */
@Configuration
@EnableCaching
public class CacheConfig {
}
