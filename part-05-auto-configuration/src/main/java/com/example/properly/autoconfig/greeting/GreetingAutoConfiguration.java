package com.example.properly.autoconfig.greeting;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * What every auto-configuration in Spring Boot looks like: guarded by a class check
 * (is the library there?), a property (has it been switched off?) and a back-off
 * (has the application defined its own?).
 */
@AutoConfiguration
@ConditionalOnClass(Greeter.class)
@ConditionalOnProperty(prefix = "greeting", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(GreetingProperties.class)
public class GreetingAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public Greeter greeter(GreetingProperties properties) {
        return new Greeter(properties.prefix());
    }
}
