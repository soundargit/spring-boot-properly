package com.example.properly.caching;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;

/** The fix as configuration: one property gives every cache a size limit and a TTL. */
@SpringBootTest(properties = "spring.cache.caffeine.spec=maximumSize=1000,expireAfterWrite=10m")
class SpecTest {

    @Autowired CacheManager cacheManager;
    @Autowired PriceService prices;

    @Test
    void theCacheNowHasALimitAndAnExpiry() {
        for (int i = 0; i < 10_000; i++) {
            prices.price("SKU-" + i);
        }
        @SuppressWarnings("unchecked")
        var nativeCache = (com.github.benmanes.caffeine.cache.Cache<Object, Object>)
                cacheManager.getCache("prices").getNativeCache();
        nativeCache.cleanUp();
        var policy = nativeCache.policy();
        System.out.println("=== with spec: entries after 10,000 SKUs: " + nativeCache.estimatedSize()
                + ", maximum: " + policy.eviction().get().getMaximum()
                + ", expire after write: " + policy.expireAfterWrite().get().getExpiresAfter());
        assertThat(nativeCache.estimatedSize()).isLessThanOrEqualTo(1000);
        assertThat(policy.eviction().get().getMaximum()).isEqualTo(1000);
        assertThat(policy.expireAfterWrite().get().getExpiresAfter()).isEqualTo(Duration.ofMinutes(10));
    }
}
