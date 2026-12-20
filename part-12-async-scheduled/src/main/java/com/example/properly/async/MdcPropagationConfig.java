package com.example.properly.async;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;

/** The fix, switched on by a property so the tests can compare. Boot applies a TaskDecorator bean to its executor. */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty("demo.propagate-mdc")
class MdcPropagationConfig {

    @Bean
    TaskDecorator mdcTaskDecorator() {
        return new MdcTaskDecorator();
    }
}
