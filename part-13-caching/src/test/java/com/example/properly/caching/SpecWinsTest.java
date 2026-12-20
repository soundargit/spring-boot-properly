package com.example.properly.caching;

import static org.assertj.core.api.Assertions.assertThat;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;

/** With both a spec property and a Caffeine bean, which one does Spring Boot use? */
@SpringBootTest(classes = {CachingApplication.class, SpecWinsTest.Config.class},
        properties = "spring.cache.caffeine.spec=maximumSize=1000")
class SpecWinsTest {

    @TestConfiguration static class Config {
        @Bean Caffeine<Object, Object> caffeine() { return Caffeine.newBuilder().maximumSize(5); }
    }

    @Autowired CacheManager cacheManager;

    @Test
    void theSpecPropertyWins() {
        @SuppressWarnings("unchecked")
        var nativeCache = (com.github.benmanes.caffeine.cache.Cache<Object, Object>)
                cacheManager.getCache("prices").getNativeCache();
        long max = nativeCache.policy().eviction().get().getMaximum();
        System.out.println("=== spec says 1000, Caffeine bean says 5: maximum = " + max);
        assertThat(max).isEqualTo(1000);
    }
}
