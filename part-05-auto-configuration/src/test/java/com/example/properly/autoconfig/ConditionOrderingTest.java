package com.example.properly.autoconfig;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.autoconfig.clock.ClockAutoConfiguration;
import java.time.Clock;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @ConditionalOnMissingBean only sees bean definitions registered so far. Your own
 * configuration is processed before any auto-configuration, so in your code it asks
 * the question too early.
 */
class ConditionOrderingTest {

    record NoClockFallback() { }

    @Configuration(proxyBeanMethods = false)
    static class UserConfig {
        @Bean
        @ConditionalOnMissingBean(Clock.class)
        NoClockFallback noClockFallback() {
            return new NoClockFallback();
        }
    }

    @AutoConfiguration(after = ClockAutoConfiguration.class)
    static class FallbackAutoConfiguration {
        @Bean
        @ConditionalOnMissingBean(Clock.class)
        NoClockFallback noClockFallback() {
            return new NoClockFallback();
        }
    }

    @Test
    void inYourOwnConfigurationItAnswersTooEarly() {
        new ApplicationContextRunner()
                .withUserConfiguration(UserConfig.class)
                .withConfiguration(AutoConfigurations.of(ClockAutoConfiguration.class))
                .run(ctx -> {
                    assertThat(ctx).hasSingleBean(Clock.class);
                    assertThat(ctx).hasSingleBean(NoClockFallback.class);   // "no clock", yet there is one
                });
    }

    @Test
    void inAnAutoConfigurationOrderedAfterItAnswersCorrectly() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(
                        FallbackAutoConfiguration.class, ClockAutoConfiguration.class))
                .run(ctx -> {
                    assertThat(ctx).hasSingleBean(Clock.class);
                    assertThat(ctx).doesNotHaveBean(NoClockFallback.class);
                });
    }
}
