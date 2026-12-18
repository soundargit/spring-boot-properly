package com.example.properly.config;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.PropertyPlaceholderAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.convert.ApplicationConversionService;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import com.example.properly.looseconfig.LoosePaymentProperties;
import com.example.properly.looseconfig.ValueApiKey;
import com.example.properly.looseconfig.ValueSettings;

/** Small contexts, one way of reading configuration each. Starting one takes milliseconds. */
final class Contexts {

    @Configuration @Import(ValueSettings.class) static class WithValue { }
    @Configuration @Import(ValueApiKey.class) static class WithValueNoDefault { }
    @Configuration @EnableConfigurationProperties(LoosePaymentProperties.class) static class WithLoose { }
    @Configuration @EnableConfigurationProperties(PaymentProperties.class) static class WithStrict { }

    /**
     * Set up like a real Boot application: Boot's conversion service (so "2s" becomes a Duration)
     * and the strict placeholder resolver (so a missing ${...} fails instead of staying literal).
     */
    static ApplicationContextRunner runner(Class<?> config) {
        return new ApplicationContextRunner()
                .withInitializer(ctx -> ctx.getBeanFactory().setConversionService(ApplicationConversionService.getSharedInstance()))
                .withConfiguration(AutoConfigurations.of(PropertyPlaceholderAutoConfiguration.class))
                .withUserConfiguration(config);
    }

    static Throwable root(Throwable t) {
        Throwable r = t;
        while (r.getCause() != null) {
            r = r.getCause();
        }
        return r;
    }

    static void show(String label, Object value) {
        System.out.println("=== " + label + ": " + value);
    }

    private Contexts() { }
}
