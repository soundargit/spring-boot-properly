package com.example.properly.caching;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;

/** Problem 1: what you get when you add @EnableCaching and nothing else (Caffeine on the classpath). */
@SpringBootTest
class DefaultCacheTest {

    @Autowired CacheManager cacheManager;
    @Autowired PriceService prices;

    @Test
    void tenThousandSkusTenThousandEntriesKept() {
        for (int i = 0; i < 10_000; i++) {
            prices.price("SKU-" + i);
        }
        @SuppressWarnings("unchecked")
        var nativeCache = (com.github.benmanes.caffeine.cache.Cache<Object, Object>)
                cacheManager.getCache("prices").getNativeCache();
        nativeCache.cleanUp();
        var policy = nativeCache.policy();
        System.out.println("=== default cache manager: " + cacheManager.getClass().getSimpleName());
        System.out.println("=== entries after 10,000 different SKUs: " + nativeCache.estimatedSize());
        System.out.println("=== size limit: " + policy.eviction().isPresent()
                + ", expiry after write: " + policy.expireAfterWrite().isPresent()
                + ", expiry after access: " + policy.expireAfterAccess().isPresent());
        assertThat(cacheManager.getClass().getSimpleName()).isEqualTo("CaffeineCacheManager");
        assertThat(nativeCache.estimatedSize()).isEqualTo(10_000);
        assertThat(policy.eviction()).isEmpty();
        assertThat(policy.expireAfterWrite()).isEmpty();
    }
}
