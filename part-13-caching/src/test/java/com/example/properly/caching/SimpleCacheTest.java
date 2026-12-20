package com.example.properly.caching;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.ConcurrentMap;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;

/** Without Caffeine (or with spring.cache.type=simple), Boot falls back to a plain ConcurrentHashMap. */
@SpringBootTest(properties = "spring.cache.type=simple")
class SimpleCacheTest {

    @Autowired CacheManager cacheManager;
    @Autowired PriceService prices;

    @Test
    void theSimpleCacheIsAMapThatOnlyGrows() {
        for (int i = 0; i < 10_000; i++) {
            prices.price("SKU-" + i);
        }
        ConcurrentMap<?, ?> map = (ConcurrentMap<?, ?>) cacheManager.getCache("prices").getNativeCache();
        System.out.println("=== simple cache manager: " + cacheManager.getClass().getSimpleName()
                + ", native cache: " + map.getClass().getSimpleName() + ", entries: " + map.size());
        assertThat(cacheManager.getClass().getSimpleName()).isEqualTo("ConcurrentMapCacheManager");
        assertThat(map).hasSize(10_000);
    }
}
