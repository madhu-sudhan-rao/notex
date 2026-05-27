package com.app.notion_be.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.interceptor.CacheErrorHandler;

@Slf4j
public class CustomCacheErrorHandler implements CacheErrorHandler {

    @Override
    public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {
        log.error("Redis Cache GET failed for cache '{}' and key '{}': {}. Falling back to DB.", 
                cache.getName(), key, exception.getMessage());
    }

    @Override
    public void handleCachePutError(RuntimeException exception, Cache cache, Object key, Object value) {
        log.error("Redis Cache PUT failed for cache '{}' and key '{}': {}. Processing request anyway.", 
                cache.getName(), key, exception.getMessage());
    }

    @Override
    public void handleCacheEvictError(RuntimeException exception, Cache cache, Object key) {
        log.error("Redis Cache EVICT failed for cache '{}' and key '{}': {}. Processing request anyway.", 
                cache.getName(), key, exception.getMessage());
    }

    @Override
    public void handleCacheClearError(RuntimeException exception, Cache cache) {
        log.error("Redis Cache CLEAR failed for cache '{}': {}. Processing request anyway.", 
                cache.getName(), exception.getMessage());
    }
}
