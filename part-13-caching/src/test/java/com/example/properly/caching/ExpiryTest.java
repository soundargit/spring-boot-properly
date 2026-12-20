package com.example.properly.caching;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/** Time moved by hand: does a cached price ever get reloaded? */
class ExpiryTest {

    static final FakeTicker NO_TTL_CLOCK = new FakeTicker();
    static final FakeTicker TTL_CLOCK = new FakeTicker();

    @Nested
    @SpringBootTest(classes = {CachingApplication.class, NoTtl.Config.class})
    class NoTtl {
        @TestConfiguration static class Config {
            @Bean Caffeine<Object, Object> caffeine() { return Caffeine.newBuilder().ticker(NO_TTL_CLOCK); }
        }

        @Autowired PriceService prices;

        @Test
        void aDayLaterTheSamePriceIsStillServedFromTheCache() {
            prices.resetLoads();
            prices.price("KETTLE");
            NO_TTL_CLOCK.advance(Duration.ofDays(1));
            prices.price("KETTLE");
            NO_TTL_CLOCK.advance(Duration.ofDays(30));
            prices.price("KETTLE");
            System.out.println("=== no TTL: loads after calls at day 0, day 1 and day 31: " + prices.loads());
            assertThat(prices.loads()).isEqualTo(1);
        }
    }

    @Nested
    @SpringBootTest(classes = {CachingApplication.class, WithTtl.Config.class})
    class WithTtl {
        @TestConfiguration static class Config {
            @Bean Caffeine<Object, Object> caffeine() {
                return Caffeine.newBuilder().ticker(TTL_CLOCK)
                        .maximumSize(1000).expireAfterWrite(Duration.ofMinutes(10));
            }
        }

        @Autowired PriceService prices;

        @Test
        void afterTenMinutesThePriceIsLoadedAgain() {
            prices.resetLoads();
            prices.price("KETTLE");                         // load 1
            TTL_CLOCK.advance(Duration.ofMinutes(9));
            prices.price("KETTLE");                         // 9 min: still cached
            int at9 = prices.loads();
            TTL_CLOCK.advance(Duration.ofMinutes(2));
            prices.price("KETTLE");                         // 11 min: expired, load 2
            System.out.println("=== 10-minute TTL: loads at 0 min, 9 min, 11 min -> " + at9 + " then " + prices.loads());
            assertThat(at9).isEqualTo(1);
            assertThat(prices.loads()).isEqualTo(2);
        }
    }
}
